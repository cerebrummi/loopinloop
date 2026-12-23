import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.*;
import java.security.MessageDigest;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.StandardOpenOption.APPEND;

public class RadVergleich {
    record Variant(LilaCache cache, PaarRad rad) {
        String name() { return cache.wheel+"/"+(rad==null?6:cache.wheel); }
    }
    record Window(LilaLong start,int width,int count,String hash) {}
    static String digest(List<LilaLong> pairs) throws Exception {
        var md=MessageDigest.getInstance("SHA-256");
        md.update("p;p_plus_2\n".getBytes(UTF_8));
        var two=LilaLong.of(2);
        for (var p:pairs) md.update((p+";"+p.add(two)+"\n").getBytes(UTF_8));
        return HexFormat.of().formatHex(md.digest());
    }

    static List<Window> windows(boolean test) throws Exception {
        List<Window> windows=new ArrayList<>();
        if (test) {
            for (int i=1;i<=10;i++) {
                var start=LilaLong.of(i*100_000_000_000L-99999);
                var a=new ArrayList<LilaLong>();
                LilaFenster.count(start,100000,a::add);
                windows.add(new Window(start,100000,a.size(),digest(a)));
            }
        } else {
            for (String line:Files.readAllLines(Path.of("daten","primzwillinge","Fenster.csv"))) {
                String[] r=line.split(";");
                if (r[0].equals("100000000"))
                    windows.add(new Window(LilaLong.parse(r[2]),100000000,Integer.parseInt(r[4]),r[6]));
            }
        }
        if (windows.size()!=10) throw new IllegalStateException("Zehn Referenzfenster fehlen");
        return windows;
    }

    static List<LilaLong> run(Variant v,Window w) {
        var pairs=new ArrayList<LilaLong>(w.count);
        int n=v.rad==null ? LilaFenster.count(w.start,w.width,pairs::add,v.cache::visit)
                          : v.rad.count(w.start,w.width,v.cache,pairs::add);
        if (n!=w.count || n!=pairs.size()) throw new AssertionError(v.name()+" bei "+w.start+" Anzahl "+n);
        return pairs;
    }

    public static void main(String[] args) throws Exception {
        boolean test=args.length==1 && "test".equals(args[0]);
        if (!test && args.length!=0) throw new IllegalArgumentException();
        var windows=windows(test);
        var root=Files.createDirectories(Path.of("messungen"));
        var dir=Files.createTempDirectory(root,test?"RadTest-":"Rad-");
        var report=dir.resolve("Bericht.txt");
        var csv=dir.resolve("Zeiten.csv");
        int total=windows.stream().mapToInt(Window::count).sum();
        Files.writeString(report,"LILA Radvergleich | "+Runtime.version()+" | "+System.getProperty("os.name")
            +" | 8 Threads | 10 x "+windows.getFirst().width+" Zahlen | "+total+" Paare je Durchlauf\n");
        Files.writeString(csv,"Runde;Position;Filterrad;Paarrad;Paare;Zeit_ns;SHA256_OK\n");
        long limit=test?1_000_000:LilaCache.MAX;
        var variants=new ArrayList<Variant>();
        for (int wheel:new int[]{30,210,2310}) {
            Path file=root.resolve("LILA"+wheel+"-v1-"+limit+".bits");
            long t=System.nanoTime();
            var cache=new LilaCache(file,limit,wheel);
            String line=wheel+"er Filter | "+Files.size(file)+" Bytes | "+(cache.created?"Aufbau + ":"")
                +"Pruefung "+(System.nanoTime()-t)/1000000+" ms\n";
            System.out.print(line);
            Files.writeString(report,line,APPEND);
            if (wheel==30) variants.add(new Variant(cache,null));
            variants.add(new Variant(cache,new PaarRad(wheel)));
        }
        long[][] times=new long[4][4];
        try (var pool=Executors.newFixedThreadPool(8)) {
            for (int round=0;round<4;round++) for (int pos=0;pos<4;pos++) {
                int i=(round+pos)%4;
                var v=variants.get(i);
                System.out.println("Runde "+(round+1)+"/4, Filter/Paar "+v.name());
                var jobs=new ArrayList<Future<List<LilaLong>>>();
                long t=System.nanoTime();
                for (Window w:windows) jobs.add(pool.submit(()->run(v,w)));
                for (var job:jobs) job.get();
                long elapsed=System.nanoTime()-t;
                for (int j=0;j<10;j++)
                    if (!digest(jobs.get(j).get()).equals(windows.get(j).hash))
                        throw new AssertionError("Pruefsumme falsch, Fenster "+(j+1)+" bei "+v.name());
                times[i][round]=elapsed;
                Files.writeString(csv,(round+1)+";"+(pos+1)+";"+v.name().replace('/',';')+";"+total+";"+elapsed+";ja\n",APPEND);
                System.out.println(elapsed/1000000+" ms, alle 10 Listen stimmen");
            }
        }
        for (int i=0;i<4;i++) {
            Arrays.sort(times[i]);
            double median=(times[i][1]+times[i][2])/2e6;
            String line=variants.get(i).name()+" Median "+median+" ms\n";
            System.out.print(line);
            Files.writeString(report,line,APPEND);
        }
        Path tmp=dir.resolve("Rad.zip.part");
        try (var zip=new ZipOutputStream(Files.newOutputStream(tmp))) {
            for (Path f:List.of(report,csv)) {
                zip.putNextEntry(new ZipEntry(f.getFileName().toString()));
                Files.copy(f,zip);
                zip.closeEntry();
            }
        }
        System.out.println("Zum Hochladen: "+Files.move(tmp,dir.resolve("Rad.zip")).toAbsolutePath());
    }
}
