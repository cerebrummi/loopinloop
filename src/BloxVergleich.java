import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.*;
import static java.nio.file.StandardOpenOption.APPEND;

public class BloxVergleich {
    static long ms(long t) { return (System.nanoTime()-t)/1_000_000; }

    static void bench(Path dir,List<RadVergleich.Window> windows,ExecutorService pool,
                      long wheel,String name,BloxRad.Reader reader,long setup) throws Exception {
        long[] times=new long[4];
        for (int round=0;round<4;round++) {
            System.out.printf("%d %s Runde %d/4%n",wheel,name,round+1);
            List<Future<List<LilaLong>>> jobs=new ArrayList<>();
            long t=System.nanoTime();
            for (var w:windows) jobs.add(pool.submit(()->{
                List<LilaLong> pairs=new ArrayList<>(w.count());
                int n=LilaFenster.count(w.start(),w.width(),pairs::add,reader::visit);
                if (n!=w.count() || pairs.size()!=n) throw new AssertionError("Paarzahl bei "+w.start());
                return pairs;
            }));
            for (var job:jobs) job.get();
            times[round]=System.nanoTime()-t;
            for (int i=0;i<jobs.size();i++)
                if (!RadVergleich.digest(jobs.get(i).get()).equals(windows.get(i).hash()))
                    throw new AssertionError("Liste bei "+windows.get(i).start());
            Files.writeString(dir.resolve("Zeiten.csv"),wheel+";"+name+";"+(round+1)+";"+setup+";"+times[round]+";ja\n",APPEND);
        }
        Arrays.sort(times);
        String line=wheel+" "+name+" | Tabelle "+setup+" ms | Median "+(times[1]+times[2])/2e6+" ms\n";
        System.out.print(line);
        Files.writeString(dir.resolve("Bericht.txt"),line,APPEND);
    }

    static void variant(Path dir,List<RadVergleich.Window> windows,ExecutorService pool,
                        BloxRad rad,int mode,String name) throws Exception {
        System.out.println("Vorbereitung "+name+" fuer "+rad.wheel);
        long t=System.nanoTime();
        var table=mode==0?new BloxRad.Table(rad.fold(),0):rad.gaps(mode);
        long setup=ms(t);
        Files.writeString(dir.resolve("Bericht.txt"),name+" Zusatzdaten: "+table.bytes()+" Bytes\n",APPEND);
        bench(dir,windows,pool,rad.wheel,name,table.reader(),setup);
    }

    public static void main(String[] args) throws Exception {
        boolean test=args.length==1 && "test".equals(args[0]);
        if (!test && args.length!=0) throw new IllegalArgumentException();
        var windows=RadVergleich.windows(test);
        long max=test?1_000_000:LilaCache.MAX;
        var root=Files.createDirectories(Path.of("messungen"));
        var dir=Files.createTempDirectory(root,test?"BloxTest-":"Blox-");
        Path report=dir.resolve("Bericht.txt"),csv=dir.resolve("Zeiten.csv");
        Files.writeString(report,"BLOX | "+Runtime.version()+" | "+System.getProperty("os.name")
            +" | 8 Threads | Paarrad 6 | 10 x "+windows.getFirst().width()
            +" Zahlen | "+windows.stream().mapToInt(RadVergleich.Window::count).sum()+" Paare\n");
        Files.writeString(csv,"Filter;Verfahren;Runde;Tabelle_ms;Zeit_ns;SHA256_OK\n");
        long start=System.nanoTime();
        Path original=root.resolve("LILA9699690-v1-"+max+".bits");
        var source=new LilaCache(original,max,BloxRad.BASE);
        Files.writeString(report,"19# "+Files.size(original)+" Bytes, Vorbereitung "+ms(start)+" ms\n",APPEND);
        try (var pool=Executors.newFixedThreadPool(8)) {
            bench(dir,windows,pool,BloxRad.BASE,"Kontrolle",source::visit,0);
            for (long wheel:new long[]{BloxRad.W23,BloxRad.W29}) {
                long t=System.nanoTime();
                Path file=root.resolve("BLOX-"+wheel+"-v1-"+max+".bits");
                System.out.println("Filter "+file+" vorbereiten");
                var rad=new BloxRad(file,source,wheel,max);
                Files.writeString(report,wheel+" "+Files.size(file)+" Bytes, "+
                    (rad.created?"Aufbau + ":"")+"Pruefung "+ms(t)+" ms\n",APPEND);
                variant(dir,windows,pool,rad,16,"LilaShort");
                variant(dir,windows,pool,rad,8,"LilaByte");
                variant(dir,windows,pool,rad,4,"LilaGap");
                variant(dir,windows,pool,rad,0,"LilaFold");
            }
        }
        Path tmp=dir.resolve("Blox.zip.part");
        try (var zip=new ZipOutputStream(Files.newOutputStream(tmp))) {
            for (var file:List.of(report,csv)) {
                zip.putNextEntry(new ZipEntry(file.getFileName().toString()));
                Files.copy(file,zip);
                zip.closeEntry();
            }
        }
        System.out.println("Zum Hochladen: "+Files.move(tmp,dir.resolve("Blox.zip")).toAbsolutePath());
    }
}
