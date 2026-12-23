import java.io.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;
import java.util.zip.*;
import static java.nio.charset.StandardCharsets.UTF_8;
import static java.nio.file.StandardOpenOption.APPEND;

public class PrimeGapLauf {
    record Filter(String name,BiConsumer<Long,LongConsumer> source) {}
    record Result(LilaLong from,LilaLong to,int count,String hash) {}
    static final byte[] HEADER="p;p_plus_2\n".getBytes(UTF_8);
    static final LilaLong TWO=LilaLong.of(2);

    static Filter race(Path dir,List<RadVergleich.Window> refs,Filter a,Filter b) throws Exception {
        Filter[] filters={a,b};
        long[][] times=new long[2][4];
        var csv=dir.resolve("Vergleich.csv");
        Files.writeString(csv,"Runde;Position;Verfahren;Zeit_ns;Listen_OK\n");
        try (var pool=Executors.newFixedThreadPool(8)) {
            for (int r=0;r<4;r++) for (int pos=0;pos<2;pos++) {
                int i=(r+pos)%2;
                Filter f=filters[i];
                var jobs=new ArrayList<Future<List<LilaLong>>>();
                long t=System.nanoTime();
                for (var w:refs) jobs.add(pool.submit(()->{
                    var found=new ArrayList<LilaLong>(w.count());
                    LilaFenster.count(w.start(),w.width(),found::add,f.source);
                    return found;
                }));
                for (var job:jobs) job.get();
                times[i][r]=System.nanoTime()-t;
                for (int j=0;j<refs.size();j++) {
                    var x=jobs.get(j).get();
                    if (x.size()!=refs.get(j).count() || !RadVergleich.digest(x).equals(refs.get(j).hash()))
                        throw new AssertionError("Liste "+(j+1)+" bei "+f.name);
                }
                System.out.println(f.name+" Runde "+(r+1)+" OK, "+times[i][r]/1e6+" ms");
                Files.writeString(csv,(r+1)+";"+(pos+1)+";"+f.name+";"+times[i][r]+";ja\n",APPEND);
            }
        }
        long[] scores=new long[2];
        for (int i=0;i<2;i++) {
            Arrays.sort(times[i]);
            scores[i]=times[i][1]+times[i][2];
            Files.writeString(dir.resolve("Bericht.txt"),filters[i].name+" Median "+scores[i]/2e6+" ms\n",APPEND);
        }
        return filters[scores[0]<=scores[1]?0:1];
    }

    // Zehn Referenzlagen und sechs zusätzliche Zwischenlagen.
    static LilaLong start(int id,LilaLong top,long width) {
        if (id==10) return top.subtract(LilaLong.of(width-1));
        return top.divide(20).multiply(id<=9 ? 2L*id : 2L*(id-10)+1);
    }

    static Result window(Path dir,Filter filter,LilaLong top,int id,long width,Result previous) throws Exception {
        var from=start(id,top,width);
        var to=from.add(LilaLong.of(width-1));
        if (previous!=null && (from.compareTo(previous.from)>0 || to.compareTo(previous.to)<0))
            throw new AssertionError("Fenstergrenzen "+id);
        String name="Paare-"+width+"-"+id;
        Path tmp=dir.resolve(name+".zip.part");
        var all=MessageDigest.getInstance("SHA-256");
        var subset=MessageDigest.getInstance("SHA-256");
        subset.update(HEADER);
        int[] counts=new int[2];
        int n;
        try (var z=new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(tmp),1<<18))) {
            z.setLevel(Deflater.BEST_SPEED);
            z.putNextEntry(new ZipEntry(name+".csv"));
            var output=new BufferedOutputStream(new DigestOutputStream(z,all),1<<16);
            output.write(HEADER);
            n=LilaFenster.wide(from,width,p->{
                var q=p.add(TWO);
                byte[] row=(p+";"+q+"\n").getBytes(UTF_8);
                try { output.write(row); }
                catch (IOException e) { throw new UncheckedIOException(e); }
                counts[0]++;
                if (previous!=null && p.compareTo(previous.from)>=0 && q.compareTo(previous.to)<=0) {
                    subset.update(row);
                    counts[1]++;
                }
            },filter.source);
            output.flush();
            z.closeEntry();
            z.putNextEntry(new ZipEntry("LICENSE"));
            Files.copy(Path.of("LICENSE"),z);
            z.closeEntry();
        }
        if (n!=counts[0] || (previous!=null && (counts[1]!=previous.count ||
            !HexFormat.of().formatHex(subset.digest()).equals(previous.hash))))
            throw new AssertionError("Teilfenster "+id+" stimmt nicht");
        Files.move(tmp,dir.resolve(name+".zip"));
        System.out.println("Fenster "+id+" fertig: "+n+" Paare");
        return new Result(from,to,n,HexFormat.of().formatHex(all.digest()));
    }

    public static void main(String[] args) throws Exception {
        boolean test=args.length==1 && "test".equals(args[0]);
        if (!test && args.length!=0) throw new IllegalArgumentException();
        List<RadVergleich.Window> refs;
        if (test) {
            refs=new ArrayList<>();
            for (int id=1;id<=10;id++) {
                var a=start(id,LilaLong.of(1_000_000_000_000L),100000);
                var pairs=new ArrayList<LilaLong>();
                LilaFenster.count(a,100000,pairs::add);
                refs.add(new RadVergleich.Window(a,100000,pairs.size(),RadVergleich.digest(pairs)));
            }
        } else refs=RadVergleich.windows(false);
        var root=Files.createDirectories(Path.of("messungen"));
        if (!Files.isRegularFile(Path.of("LICENSE"))) throw new IOException("LICENSE fehlt");
        if (!test && Files.getFileStore(root).getUsableSpace()<8_000_000_000L)
            throw new IOException("Bitte mindestens 8 GB Speicherplatz freihalten");
        var dir=Files.createTempDirectory(root,test?"GapTest-":"PrimeGap-");
        var report=dir.resolve("Bericht.txt");
        long max=test?1_000_000:LilaCache.MAX;
        long t=System.nanoTime();
        var source=new LilaCache(root.resolve("LILA9699690-v1-"+max+".bits"),max,9699690);
        long old=System.nanoTime()-t;
        t=System.nanoTime();
        var file=root.resolve("PrimeGap-v1-"+max+".bits");
        System.out.println("LilaPrimeGap vorbereiten");
        var gap=new LilaPrimeGap(file,source,max);
        long setup=System.nanoTime()-t;
        Files.writeString(report,"Java "+Runtime.version()+" | "+System.getProperty("os.name")+"\n19# Vorbereitung "+old/1e6+
            " ms\nPrimeGap "+(gap.created?"neu":"wiederverwendet")+" "+Files.size(file)+" Bytes, Vorbereitung "+
            setup/1e6+" ms\nVergleich mit 8 Threads, ohne CSV-Export\n");
        var winner=race(dir,refs,new Filter("19#",source::visit),new Filter("LilaPrimeGap",gap::visit));
        System.out.println("Sieger: "+winner.name);
        Files.writeString(report,"Sieger "+winner.name+" | 16 Fenster mit 16 Threads inklusive ZIP-Export\n",APPEND);
        var csv=dir.resolve("Fenster.csv");
        Files.writeString(csv,"Breite;Fenster;Von;Bis;Paare;SHA256_CSV;Teilfenster_OK\n");
        var top=LilaLong.of(max).multiply(max);
        Result[] previous=new Result[16];
        for (int i=0;i<10;i++) {
            var w=refs.get(i);
            previous[i]=new Result(w.start(),w.start().add(LilaLong.of(w.width()-1)),w.count(),w.hash());
        }
        try (var pool=Executors.newFixedThreadPool(16)) {
            for (long width:test?new long[]{200000,1000000}:new long[]{1_000_000_000L,10_000_000_000L}) {
                System.out.println("16 Fenster mit je "+width+" Zahlen");
                long begin=System.nanoTime();
                var jobs=new ArrayList<Future<Result>>();
                for (int i=0;i<16;i++) {
                    int id=i+1;
                    Result ref=previous[i];
                    jobs.add(pool.submit(()->window(dir,winner,top,id,width,ref)));
                }
                long total=0;
                for (int i=0;i<16;i++) {
                    var x=jobs.get(i).get();
                    total+=x.count;
                    Files.writeString(csv,width+";"+(i+1)+";"+x.from+";"+x.to+";"+x.count+";"+x.hash+";"+
                        (previous[i]==null?"ohne Referenz":"ja")+"\n",APPEND);
                    previous[i]=x;
                }
                String line="16 x "+width+" Zahlen | "+total+" Paare | "+(System.nanoTime()-begin)/1e9+" s\n";
                System.out.print(line);
                Files.writeString(report,line,APPEND);
            }
        }
        var tmp=dir.resolve("PrimeGap.zip.part");
        try (var z=new ZipOutputStream(Files.newOutputStream(tmp))) {
            for (String name:List.of("Bericht.txt","Vergleich.csv","Fenster.csv")) {
                z.putNextEntry(new ZipEntry(name));
                Files.copy(dir.resolve(name),z);
                z.closeEntry();
            }
        }
        System.out.println("Zum Hochladen: "+Files.move(tmp,dir.resolve("PrimeGap.zip")).toAbsolutePath());
    }
}
