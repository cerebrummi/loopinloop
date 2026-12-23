import java.io.*;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.*;

public final class LilaSerie {
    private static final int[] EXPECTED={53,71,68,61,66,53,67,60,51,57};
    private static final LilaLong TWO=LilaLong.of(2);
    private record Row(int id, LilaLong from, LilaLong to, int pairs, long ms) {}
    private static long ms(long t) { return (System.nanoTime()-t)/1_000_000; }

    private static Row run(Path dir,LilaCache cache,LilaLong top,int id,int width) throws IOException {
        var from=id==10 ? top.subtract(LilaLong.of(width-1)) : top.divide(10).multiply(id);
        var to=from.add(LilaLong.of(width-1));
        var dst=dir.resolve("Paare-"+width+"-"+id+".csv");
        var tmp=dir.resolve(dst.getFileName()+".part");
        int count;
        long t=System.nanoTime();
        try (var writer=Files.newBufferedWriter(tmp)) {
            writer.write("p;p_plus_2\n");
            count=LilaFenster.count(from,width,p->{
                try { writer.write(p+";"+p.add(TWO)+"\n"); }
                catch (IOException e) { throw new UncheckedIOException(e); }
            },cache::visit);
        }
        if (top.equals(LilaLong.MAX) && width==100_000 && count!=EXPECTED[id-1])
            throw new IllegalStateException("Kontrollzahl falsch in Fenster "+id);
        Files.move(tmp,dst);
        System.out.printf("Breite %d, Fenster %d fertig, %d Paare%n",width,id,count);
        return new Row(id,from,to,count,ms(t));
    }

    static void series(Path dir,LilaCache cache,long setup,LilaLong top,int[] widths) throws Exception {
        Path report=dir.resolve("Bericht.txt"), csv=dir.resolve("Fenster.csv");
        Files.writeString(report,"LILA - getrennte Stichproben bis "+top+"\nJava "+Runtime.version()
            +" | "+System.getProperty("os.name")+" | 8 Threads\nFilter bis "+top.sqrt()
            +" | "+cache.primes+" Primzahlen | "+(cache.created?"neu erstellt und geprüft":"wiederverwendet und geprüft")
            +" | "+setup+" ms\nZeiten je Stufe inkl. lokaler Paardateien, ohne Filteraufbau und ZIP.\n"
            +"Fenster verschiedener Breiten überlappen sich. Summen nicht addieren.\n");
        Files.writeString(csv,"Breite;Fenster;Von;Bis;Paare;Fenster_ms;Stufe_ms\n");
        try (var pool=Executors.newFixedThreadPool(8)) {
            int[] previous=new int[10];
            for (int width : widths) {
                long t=System.nanoTime();
                List<Future<Row>> jobs=new ArrayList<>();
                for (int i=1;i<=10;i++) {
                    int id=i;
                    jobs.add(pool.submit(()->run(dir,cache,top,id,width)));
                }
                List<Row> rows=new ArrayList<>();
                for (var job : jobs) rows.add(job.get());
                long elapsed=ms(t);
                int sum=0;
                for (var r : rows) {
                    if (r.pairs<previous[r.id-1]) throw new IllegalStateException("Paarzahl gesunken");
                    previous[r.id-1]=r.pairs;
                    sum+=r.pairs;
                    Files.writeString(csv,width+";"+r.id+";"+r.from+";"+r.to+";"+r.pairs+";"+r.ms+";"+elapsed+"\n",
                        StandardOpenOption.APPEND);
                }
                String line="10 x "+width+" Zahlen | "+sum+" Paare | "+elapsed+" ms\n";
                System.out.print(line);
                Files.writeString(report,line,StandardOpenOption.APPEND);
            }
        }
        var tmp=dir.resolve("Serie.zip.part");
        try (var z=new ZipOutputStream(Files.newOutputStream(tmp))) {
            for (Path p : List.of(report,csv)) {
                z.putNextEntry(new ZipEntry(p.getFileName().toString()));
                Files.copy(p,z);
                z.closeEntry();
            }
        }
        System.out.println("Zum Hochladen: "+Files.move(tmp,dir.resolve("Serie.zip")).toAbsolutePath());
    }

    public static void main(String[] args) throws Exception {
        boolean test=args.length==1 && args[0].equals("test");
        if (!test && args.length!=0) throw new IllegalArgumentException("Optionales Argument: test");
        long limit=test?1_000_000:LilaCache.MAX;
        var root=Files.createDirectories(Path.of("messungen"));
        var file=root.resolve("LILA30-v1-"+limit+".bits");
        System.out.println("Filterdatei aufbauen oder pruefen: "+file);
        long t=System.nanoTime();
        var cache=new LilaCache(file,limit);
        long setup=ms(t);
        System.out.println((cache.created?"Aufbau":"Wiederverwendung")+" und Pruefung: "+setup+" ms");
        Path dir=Files.createTempDirectory(root,"Serie-"+Instant.now().toString().replace(':','-')+"-");
        series(dir,cache,setup,LilaLong.of(limit).multiply(limit),
            test?new int[]{1000,10000,100000,1000000}:new int[]{100000,1000000,10000000,100000000});
    }
}
