import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.*;
import static java.nio.file.StandardOpenOption.APPEND;

public class FeinVergleich {
    record Case(RadVergleich.Variant v,int threads,boolean split) {
        String label() {
            return v.name()+" Tabelle "+(v.rad()==null?"ohne":v.rad().pack)+" | "+threads+" Threads";
        }
    }

    private static ArrayList<LilaLong> part(RadVergleich.Variant v,LilaLong a,int width) {
        var list=new ArrayList<LilaLong>();
        if (v.rad()==null) LilaFenster.count(a,width,list::add,v.cache()::visit);
        else v.rad().count(a,width,v.cache(),list::add);
        return list;
    }

    static long measure(Case c,List<RadVergleich.Window> windows,ExecutorService pool) throws Exception {
        List<Future<List<LilaLong>>> jobs=new ArrayList<>();
        long t=System.nanoTime();
        for (var w:windows) {
            if (!c.split) jobs.add(pool.submit(()->RadVergleich.run(c.v,w)));
            else {
                // Die linken Seiten vor und ab cut bilden disjunkte Mengen.
                int cut=w.width()/2;
                jobs.add(pool.submit(()->part(c.v,w.start(),cut+2)));
                jobs.add(pool.submit(()->part(c.v,w.start().add(LilaLong.of(cut)),w.width()-cut)));
            }
        }
        for (var job:jobs) job.get();
        long elapsed=System.nanoTime()-t;
        int k=0;
        for (var w:windows) {
            var found=jobs.get(k++).get();
            if (c.split) found.addAll(jobs.get(k++).get());
            if (found.size()!=w.count() || !RadVergleich.digest(found).equals(w.hash()))
                throw new AssertionError("Liste falsch bei "+w.start()+" "+c.label());
        }
        return elapsed;
    }

    static Case compare(List<Case> cases,List<RadVergleich.Window> windows,Path dir) throws Exception {
        int n=cases.size();
        String phase=cases.getFirst().split?"Threads":"Raeder";
        var csv=dir.resolve("Zeiten.csv");
        var report=dir.resolve("Bericht.txt");
        long[][] times=new long[n][4];
        try (var eight=Executors.newFixedThreadPool(8);var sixteen=Executors.newFixedThreadPool(16)) {
            for (int r=0;r<4;r++) for (int pos=0;pos<n;pos++) {
                int i=(pos+(n==2?r:r*5))%n;
                Case c=cases.get(i);
                System.out.printf("%s %d/4 (%d/%d) %s%n",phase,r+1,pos+1,n,c.label());
                long ns=measure(c,windows,c.threads==8?eight:sixteen);
                times[i][r]=ns;
                var rad=c.v.rad();
                Files.writeString(csv,phase+";"+(r+1)+";"+(pos+1)+";"+c.v.name().replace('/',';')+";"+
                    (rad==null?0:rad.pack)+";"+(rad==null?0:rad.indexBytes())+";"+c.threads+";"+ns+";ja\n",APPEND);
                System.out.println(ns/1_000_000+" ms, alle 10 Listen stimmen");
            }
        }
        int best=0;
        double min=Double.MAX_VALUE;
        for (int i=0;i<n;i++) {
            Arrays.sort(times[i]);
            double median=(times[i][1]+times[i][2])/2e6;
            if (median<min) { best=i; min=median; }
            Files.writeString(report,phase+" "+cases.get(i).label()+" Median "+median+" ms\n",APPEND);
        }
        String result=phase+" Sieger: "+cases.get(best).label()+"\n";
        System.out.print(result);
        Files.writeString(report,result,APPEND);
        return cases.get(best);
    }

    public static void main(String[] args) throws Exception {
        boolean test=args.length==1 && "test".equals(args[0]);
        if (!test && args.length!=0) throw new IllegalArgumentException();
        var windows=RadVergleich.windows(test);
        var root=Files.createDirectories(Path.of("messungen"));
        var dir=Files.createTempDirectory(root,test?"FeinTest-":"Fein-");
        long limit=test?1_000_000:LilaCache.MAX;
        var cache=new LilaCache(root.resolve("LILA9699690-v1-"+limit+".bits"),limit,9699690);
        Files.writeString(dir.resolve("Bericht.txt"),"LILA | "+Runtime.version()+" | "+System.getProperty("os.name")
            +" | 10 x "+windows.getFirst().width()+" | "+windows.stream().mapToInt(RadVergleich.Window::count).sum()
            +" Paare | Filter 9699690 | "+(cache.created?"neu":"wiederverwendet")+"\nRaeder: 10 Aufgaben. Threads: 20 Teilaufgaben.\n");
        Files.writeString(dir.resolve("Zeiten.csv"),"Phase;Runde;Position;Filterrad;Paarrad;Packung;Index_Bytes;Threads;Zeit_ns;SHA256_OK\n");
        var cases=new ArrayList<Case>();
        for (int pack:new int[]{1,6,30}) {
            for (int wheel:new int[]{210,2310,30,30030,510510,9699690}) {
                cases.add(new Case(new RadVergleich.Variant(cache,new PaarRad(wheel,pack)),8,false));
            }
        }
        cases.add(new Case(new RadVergleich.Variant(cache,null),8,false));
        var winner=compare(cases,windows,dir).v;
        compare(List.of(new Case(winner,8,true),new Case(winner,16,true)),windows,dir);
        var tmp=dir.resolve("Fein.zip.part");
        try (var z=new ZipOutputStream(Files.newOutputStream(tmp))) {
            for (String file:List.of("Bericht.txt","Zeiten.csv")) {
                z.putNextEntry(new ZipEntry(file));
                Files.copy(dir.resolve(file),z);
                z.closeEntry();
            }
        }
        System.out.println("Zum Hochladen: "+Files.move(tmp,dir.resolve("Fein.zip")).toAbsolutePath());
    }
}
