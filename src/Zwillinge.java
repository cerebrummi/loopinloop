import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.time.*;
import static java.nio.file.StandardOpenOption.*;

public class Zwillinge {
    static final long[] SOLL={0,2,8,35,205,1224,8169,58980,440312,3424506,27412679,224376048,1870585220,15834664872L,135780321665L};
    static final Path BASIS=Path.of("messungen");
    static final Path PAUSE=BASIS.resolve("PAUSE");
    static long grenze(int e) {
        if(e<1 || e>14) throw new IllegalArgumentException("Exponent 1 bis 14");
        long n=1;
        while(e-->0) n*=10;
        return n;
    }

    // Fortschritt wird nur nach vollständig ausgewerteten, zusammenhängenden Bereichen gesichert.
    static void lauf(int exponent,int threads) throws Exception {
        if(threads<1 || threads>16) throw new IllegalArgumentException("1 bis 16 Threads");
        long n=grenze(exponent);
        Path dir=BASIS.resolve("zwillinge-10hoch"+exponent);
        Files.createDirectories(dir);
        Path stand=dir.resolve("stand.csv");
        long stop=Zwillingsband.letzteMitte(n)+1;
        long pos=1,sum=1,last=3; // (3,5) liegt außerhalb der Sechserreihe
        Instant ende=Instant.now().plus(Duration.ofDays(21));
        double zeit=0;
        if(Files.exists(stand)) {
            String[] z=Files.readAllLines(stand).get(1).split(";");
            if(Long.parseLong(z[0])!=n) throw new IllegalStateException("Zielgrenze stimmt nicht");
            pos=Long.parseLong(z[1]); sum=Long.parseLong(z[2]);last=Long.parseLong(z[3]);
            ende=Instant.parse(z[5]);zeit=Double.parseDouble(z[6]);
            if(pos<1||pos>stop||sum<1||sum>pos||last<3||last>=6*pos) throw new IllegalStateException("Prüfpunkt ungültig");
        }
        System.out.printf("Java %s, Ziel 10^%d, %d Threads, nächstes k %d%n",Runtime.version(),exponent,threads,pos);
        long t=System.nanoTime();
        Zwillingsband sieb=new Zwillingsband(n);
        ExecutorService pool=Executors.newFixedThreadPool(threads);
        ThreadLocal<Zwillingsband.Puffer> puffer=ThreadLocal.withInitial(sieb::puffer);
        long schritt=Math.max(1,Math.min(96L*Zwillingsband.BLOCK,(stop-1+threads-1)/threads));
        long meldung=0;
        try {
            while(pos<stop) {
                if(Files.exists(PAUSE)||!Instant.now().isBefore(ende)) {
                    System.out.println(Files.exists(PAUSE)?"Pausiert. Zum Fortsetzen dasselbe Ziel wählen.":"Zeitlimit erreicht.");
                    return;
                }
                List<Future<Zwillingsband.Fund>> jobs=new ArrayList<>();
                long rand=pos;
                for(int i=0;i<threads && rand<stop;i++) {
                    long links=rand,rechts=Math.min(stop,links+schritt);
                    jobs.add(pool.submit(()->sieb.bereich(links,rechts,puffer.get(),null)));
                    rand=rechts;
                }
                for(var job:jobs) {
                    var r=job.get();
                    sum+=r.anzahl();
                    if(r.anzahl()>0) last=r.letzteLinkeSeite();
                }
                pos=rand;
                if(pos==stop&&sum!=SOLL[exponent]) throw new AssertionError("Falsche Anzahl "+sum);
                long jetzt=System.nanoTime();
                if(pos==stop || jetzt-meldung>=5_000_000_000L || meldung==0 || Files.exists(PAUSE)) {
                    zeit+=(jetzt-t)/1e9;
                    t=jetzt;
                    meldung=jetzt;
                    String csv="Ziel;Naechstes_k;Paare;Letztes_p;Letztes_p_plus_2;Frist_UTC;Laufzeit_s;Threads_zuletzt\n"+
                        n+";"+pos+";"+sum+";"+last+";"+(last+2)+";"+ende+";"+zeit+";"+threads+"\n";
                    Siebvergleich.speichern(stand,csv);
                    System.out.printf(Locale.GERMANY,"%.4f %%   %,d Paare   zuletzt (%,d, %,d)   %.2f s%n",
                        100.0*(pos-1)/(stop-1),sum,last,last+2,zeit);
                }
            }
        } finally {pool.shutdownNow();}
        if(sum!=SOLL[exponent]) throw new AssertionError("Referenzwert verfehlt");
        System.out.println("OEIS A007508 stimmt. "+stand);
    }

    static boolean prim(long n) {
        if(n<2) return false;
        for(long i=2;i*i<=n;i++) if(n%i==0) return false;
        return true;
    }

    static void test() throws Exception {
        for(int e=1;e<=10;e++){
            long n=grenze(e);
            var z=new Zwillingsband(n);
            var r=z.bereich(1,Zwillingsband.letzteMitte(n)+1,z.puffer(),null);
            if(1+r.anzahl()!=SOLL[e]) throw new AssertionError(e+" "+r);
        }
        var z=new Zwillingsband(Zwillingsband.MAX);
        var b=z.puffer();
        for(long k:new long[]{1,2,3,121,85082,524288,1000000000L,Zwillingsband.letzteMitte(Zwillingsband.MAX)-40}) {
            List<Long> soll=new ArrayList<>(),ist=new ArrayList<>();
            for(long i=k;i<k+41;i++) if(prim(6*i-1)&&prim(6*i+1)) soll.add(6*i-1);
            var r=z.bereich(k,k+41,b,ist::add);
            if(!ist.equals(soll)||ist.size()!=r.anzahl()||r.letzteLinkeSeite()!=(ist.isEmpty()?0L:ist.get(ist.size()-1)))
                throw new AssertionError("Fenster "+k);
        }
        // Unabhängige vollständige Referenz um Wort-, Puffer- und Auftragsgrenzen.
        int max=7000000;
        boolean[] m=new boolean[max+1];
        for(int p=2;p*p<=max;p++) if(!m[p]) for(int i=p*p;i<=max;i+=p)m[i]=true;
        List<Long> soll=new ArrayList<>(),ist=new ArrayList<>();
        for(int i=5;i<=max-2;i+=6) if(!m[i]&&!m[i+2]) soll.add((long)i);
        long pos=1;
        for(long ende:new long[]{2,65,1234,1000003,Zwillingsband.letzteMitte(max)+1}){
            z.bereich(pos,ende,b,ist::add);
            pos=ende;
        }
        if(!ist.equals(soll)) throw new AssertionError("Liste");
        System.out.println("OK: 10^1 bis 10^10, Paarliste bis 7000000, Stichproben bis 10^14");
    }

    public static void main(String[] args) throws Exception {
        if(args.length==1 && args[0].equals("test")) {test();return;}
        Files.createDirectories(BASIS);
        try(FileChannel c=FileChannel.open(BASIS.resolve("lauf.lock"),CREATE,WRITE);
            var lock=c.tryLock()) {
            if(lock==null) throw new IllegalStateException("Es läuft bereits eine Messung.");
            Files.deleteIfExists(PAUSE);
            lauf(args.length>0?Integer.parseInt(args[0]):10,args.length>1?Integer.parseInt(args[1]):16);
        }
    }
}
