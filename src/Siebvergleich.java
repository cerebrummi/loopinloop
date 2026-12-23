import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.time.*;
import java.io.*;
import java.util.regex.*;
import static java.nio.file.StandardOpenOption.*;

/** Ein Messpunkt pro Prozess. Keine parallelen Wettläufe zwischen Programmen. */
public class Siebvergleich {
    static final Path BASIS=Path.of("messungen");
    static final Path PAUSE=BASIS.resolve("PAUSE");
    static final Map<Long,Long> SOLL=Map.of(
        100_000_000L,5761455L, 1_000_000_000L,50847534L, 10_000_000_000L,455052511L,
        100_000_000_000L,4118054813L, 1_000_000_000_000L,37607912018L);
    static final String KOPF="Grenze;Threads;Programm;Runde;Anzahl;Gesamt_s;Intern_s;Start_UTC";
    static volatile Process aktiv;
    static Instant ende;
    static Path nativ;
    static Path ordner;
    static final List<String> programme=new ArrayList<>(List.of("LILA","UngeradeByte","UngeradeBit"));

    record Lauf(long grenze,int threads,String name,int runde) {
        String id(){return grenze+"-"+threads+"-"+name+"-"+runde;}
    }

    static void speichern(Path datei,String text) throws IOException {
        Path tmp=datei.resolveSibling(datei.getFileName()+".tmp");
        Files.writeString(tmp,text,CREATE,TRUNCATE_EXISTING);
        try { Files.move(tmp,datei,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING); }
        catch(AtomicMoveNotSupportedException e) { Files.move(tmp,datei,StandardCopyOption.REPLACE_EXISTING); }
    }

    static boolean stopp(){
        return Files.exists(PAUSE) || !Instant.now().isBefore(ende);
    }

    static String messen(Lauf l) throws Exception {
        List<String> cmd;
        if(l.name.equals("primesieve")) {
            cmd=List.of(nativ.toString(),""+l.grenze,"--count=1","--threads="+l.threads,"--quiet","--time");
        } else {
            String java=Path.of(System.getProperty("java.home"),"bin",File.separatorChar=='\\'?"java.exe":"java").toString();
            cmd=List.of(java,"-Xmx128m","-XX:ActiveProcessorCount="+l.threads,"-cp",
                System.getProperty("java.class.path"),"Vergleichssiebe",l.name,""+l.grenze,""+l.threads);
        }
        ProcessBuilder pb=new ProcessBuilder(cmd).redirectError(ProcessBuilder.Redirect.INHERIT);
        Instant start=Instant.now();
        long t=System.nanoTime();
        Process p=pb.start();
        aktiv=p;
        try {
            while(!p.waitFor(250,TimeUnit.MILLISECONDS)) {
                if(stopp()) return null;
            }
            double sek=(System.nanoTime()-t)/1e9;
            String out=new String(p.getInputStream().readAllBytes(),java.nio.charset.StandardCharsets.UTF_8).trim();
            Matcher m=Pattern.compile("Seconds:\\s*([0-9.Ee+\\-]+)\\s+([0-9]+)").matcher(out);
            if(p.exitValue()!=0 || !m.matches()) throw new IOException("Fehler bei "+l.id()+" Ausgabe "+out);
            double innen=Double.parseDouble(m.group(1));
            long count=Long.parseLong(m.group(2));
            if(count!=SOLL.get(l.grenze)) throw new AssertionError(l.id()+" falscher Wert "+count);
            System.out.printf(Locale.ROOT,"  %,d Primzahlen in %.4f s%n",count,sek);
            return String.format(Locale.ROOT,"%d;%d;%s;%d;%d;%.9f;%.9f;%s",l.grenze,l.threads,l.name,l.runde,count,sek,innen,start);
        } finally {
            if(p.isAlive()) p.destroyForcibly().waitFor();
            aktiv=null;
        }
    }

    static List<Lauf> plan(String profil,int max) {
        long[] grenzen=switch(profil) {
            case "kurz" -> new long[]{100_000_000L};
            case "probe" -> new long[]{1_000_000_000L};
            case "standard" -> new long[]{1_000_000_000L,10_000_000_000L,100_000_000_000L};
            case "lang" -> new long[]{1_000_000_000L,10_000_000_000L,100_000_000_000L,1_000_000_000_000L};
            default -> throw new IllegalArgumentException("kurz, probe, standard oder lang");
        };
        List<Lauf> liste=new ArrayList<>();
        for(long g:grenzen) for(int t: max==1?new int[]{1}:new int[]{1,max}) {
            if(g==1_000_000_000_000L && t!=max) continue;
            int runden=profil.equals("kurz")?1:programme.size();
            for(int r=0;r<runden;r++) for(int i=0;i<programme.size();i++)
                liste.add(new Lauf(g,t,programme.get((i+r)%programme.size()),r+1));
        }
        return liste;
    }

    static void auswertung(List<String> rows) throws IOException {
        StringBuilder csv=new StringBuilder(KOPF+"\n");
        Map<String,List<Double>> gruppen=new LinkedHashMap<>();
        for(String row:rows) {
            csv.append(row).append('\n');
            String[] z=row.split(";");
            gruppen.computeIfAbsent(z[0]+";"+z[1]+";"+z[2], k->new ArrayList<>()).add(Double.parseDouble(z[5]));
        }
        speichern(ordner.resolve("messwerte.csv"),csv.toString());
        StringBuilder med=new StringBuilder("Grenze;Threads;Programm;Laeufe;Median_Gesamt_s;Min_s;Max_s\n");
        for(var e:gruppen.entrySet()) {
            List<Double> a=e.getValue();
            Collections.sort(a);
            int k=a.size();
            double mitte=(a.get((k-1)/2)+a.get(k/2))/2;
            med.append(String.format(Locale.ROOT,"%s;%d;%.6f;%.6f;%.6f%n",e.getKey(),k,mitte,a.get(0),a.get(k-1)));
        }
        speichern(ordner.resolve("vergleich.csv"),med.toString());
    }

    static void start(String[] args) throws Exception {
        String profil=args.length==0?"standard":args[0];
        int max=args.length>1?Integer.parseInt(args[1]):4;
        if(max<1||max>16||args.length>3) throw new IllegalArgumentException("Erlaubt sind 1 bis 16 Threads.");
        String version="ohne";
        if(args.length==3) {
            nativ=Path.of(args[2]).toRealPath();
            Process p=new ProcessBuilder(nativ.toString(),"--version").redirectErrorStream(true).start();
            if(!p.waitFor(10,TimeUnit.SECONDS)) {p.destroyForcibly();throw new IOException("Versionsabfrage abgebrochen");}
            version=new String(p.getInputStream().readAllBytes()).lines().findFirst().orElse("");
            if(p.exitValue()!=0||!version.startsWith("primesieve ")) throw new IOException("primesieve nicht erkannt");
            programme.add("primesieve");
        }
        List<Lauf> liste=plan(profil,max);
        ordner=BASIS.resolve(profil+"-"+max+"t-"+programme.size()+"programme");
        Path daten=ordner.resolve("punkte");
        Files.createDirectories(daten);
        Path info=ordner.resolve("system.txt");
        String meta="LILA Vergleich 1\n"+System.getProperty("os.name")+" "+System.getProperty("os.arch")+
            "\nJava "+System.getProperty("java.runtime.version")+"\nLogische Prozessoren "+Runtime.getRuntime().availableProcessors()+
            "\nprimesieve "+version+"\nProfil "+profil+", maximal "+max+" Threads\n";
        if(Files.exists(info)&&!Files.readString(info).equals(meta))
            throw new IOException("Umgebung geändert. Bitte den bisherigen Messordner umbenennen.");
        speichern(info,meta);
        Path frist=ordner.resolve("ende.txt");
        if(!Files.exists(frist)) speichern(frist,Instant.now().plus(Duration.ofDays(21)).toString());
        ende=Instant.parse(Files.readString(frist).trim());
        System.out.println(meta+"Ordner "+ordner+"  Ende spätestens "+ende);
        List<String> rows=new ArrayList<>();
        for(Lauf l:liste) {
            Path punkt=daten.resolve(l.id()+".txt");
            String row;
            if(Files.exists(punkt)) {
                row=Files.readString(punkt).trim();
                if(!row.startsWith(l.grenze+";"+l.threads+";"+l.name+";"+l.runde+";"+SOLL.get(l.grenze)+";"))
                    throw new IOException("Prüfe "+punkt);
            } else {
                if(stopp()) break;
                System.out.printf("[%d/%d] %s%n",rows.size()+1,liste.size(),l.id());
                row=messen(l);
                if(row==null) break;
                speichern(punkt,row+"\n");
            }
            rows.add(row);
            auswertung(rows);
        }
        System.out.println(rows.size()+" von "+liste.size()+" Messungen abgeschlossen.");
        if(rows.size()==liste.size()) System.out.println("Fertig. Ergebnisse in "+ordner);
        else System.out.println(Files.exists(PAUSE)?"Pausiert. Zum Fortsetzen dieselbe Auswahl starten.":"21 Tage erreicht.");
    }

    public static void main(String[] args) throws Exception {
        Files.createDirectories(BASIS);
        Runtime.getRuntime().addShutdownHook(new Thread(()->{
            Process p=aktiv;
            if(p!=null&&p.isAlive()) p.destroyForcibly();
        }));
        try(FileChannel c=FileChannel.open(BASIS.resolve("lauf.lock"),CREATE,WRITE);
            var lock=c.tryLock()) {
            if(lock==null) throw new IOException("Es läuft bereits ein Vergleich.");
            Files.deleteIfExists(PAUSE);
            start(args);
        }
    }
}
