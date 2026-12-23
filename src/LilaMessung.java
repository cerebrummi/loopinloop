import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.zip.*;

/** Zehn getrennte Stichproben. Keine Hochrechnung auf den Zwischenraum. */
public final class LilaMessung {
    private static final int WIDTH = 100_000;
    // Unabhängige Kontrollzählung mit SymPy isprime, siehe LILALONG.md.
    private static final int[] EXPECTED = {53,71,68,61,66,53,67,60,51,57};
    private static final LilaLong UNIT = LilaLong.parse("10000000000000000000");
    private static final LilaLong TWO = LilaLong.of(2);
    private record Row(int id, LilaLong start, LilaLong end, List<LilaLong> pairs, long ms) {}

    private static Row run(int id) {
        LilaLong start = id == 10 ? LilaLong.MAX.subtract(LilaLong.of(WIDTH-1)) : UNIT.multiply(id);
        LilaLong end = start.add(LilaLong.of(WIDTH-1));
        List<LilaLong> pairs = new ArrayList<>();
        long t = System.nanoTime();
        int n = LilaFenster.count(start,WIDTH,pairs::add);
        long ms = (System.nanoTime()-t)/1_000_000;
        if (n != pairs.size() || n != EXPECTED[id-1])
            throw new IllegalStateException("Fenster "+id+" abweichende Paarzahl "+n);
        LilaLong prev = null;
        for (var p : pairs) {
            if (p.compareTo(start)<0 || p.add(TWO).compareTo(end)>0 ||
                (prev!=null && prev.compareTo(p)>=0) || p.mod(6)!=5)
                throw new IllegalStateException("Ungültige Paarfolge in Fenster "+id);
            prev = p;
        }
        System.out.printf("Fenster %d fertig, %d Paare, %d ms%n",id,n,ms);
        return new Row(id,start,end,pairs,ms);
    }

    private static void save(Path dir, List<Row> rows, Instant began, long elapsed, int threads) throws Exception {
        var report = new StringBuilder("LILA 1 - Zehn getrennte Stichproben zwischen 10^19 und 10^20\n")
            .append("Nur vollständig enthaltene Paare. Die Lücken wurden nicht untersucht.\n")
            .append("Start UTC ").append(began).append("\nJava ").append(Runtime.version())
            .append(" | ").append(System.getProperty("os.name")).append(" | Threads ").append(threads)
            .append(" | Gesamtzeit ").append(elapsed).append(" ms\n\n");
        var windows = new StringBuilder("Fenster;Von;Bis;Breite;Paare;Soll;Dauer_ms\n");
        var pairs = new StringBuilder("Fenster;p;p_plus_2\n");
        int total = 0;
        for (Row r : rows) {
            int n = r.pairs.size();
            total += n;
            windows.append(r.id+";"+r.start+";"+r.end+";"+WIDTH+";"+n+";"+EXPECTED[r.id-1]+";"+r.ms+"\n");
            report.append(r.id+".  "+r.start+" bis "+r.end+"   "+n+" Paare   "+r.ms+" ms\n");
            for (var p : r.pairs) pairs.append(r.id+";"+p+";"+p.add(TWO)+"\n");
        }
        report.append("\nInsgesamt "+total+" Paare in "+(rows.size()*WIDTH)+" Zahlen. Alle Kontrollzahlen stimmen.\n")
              .append("CSV in Excel über Daten > Aus Text/CSV importieren. Große Zahlen als Text laden.\n");
        for (Row r : rows) {
            report.append("\nFenster "+r.id+"\n");
            for (var p : r.pairs) report.append(p+"   "+p.add(TWO)+"\n");
        }
        String[] files = {"Bericht.txt","Fenster.csv","Paare.csv"};
        Files.writeString(dir.resolve(files[0]),report);
        Files.writeString(dir.resolve(files[1]),windows);
        Files.writeString(dir.resolve(files[2]),pairs);
        Path tmp = dir.resolve("LILA.zip.tmp");
        try (var zip = new ZipOutputStream(Files.newOutputStream(tmp))) {
            for (String file : files) {
                zip.putNextEntry(new ZipEntry(file));
                Files.copy(dir.resolve(file),zip);
                zip.closeEntry();
            }
        }
        Files.move(tmp,dir.resolve("LILA.zip"));
        System.out.println("Fertig. "+total+" Paare. Zum Hochladen: "+dir.resolve("LILA.zip"));
    }

    public static void main(String[] args) throws Exception {
        int threads = args.length==0 ? 8 : Integer.parseInt(args[0]);
        if (threads<1 || threads>10) throw new IllegalArgumentException("1 bis 10 Threads");
        Path root = Files.createDirectories(Path.of("messungen"));
        Path dir = Files.createTempDirectory(root,"LILA-"+Instant.now().toString().replace(':','-')+"-");
        Instant began = Instant.now();
        long t = System.nanoTime();
        System.out.println("10 Fenster mit je 100000 Zahlen, "+threads+" Threads. Bitte warten.");
        List<Row> rows = new ArrayList<>();
        try (var pool = Executors.newFixedThreadPool(threads)) {
            List<Future<Row>> jobs = new ArrayList<>();
            for (int i=1;i<=10;i++) {
                int id=i;
                jobs.add(pool.submit(() -> run(id)));
            }
            for (var job : jobs) rows.add(job.get());
        }
        save(dir,rows,began,(System.nanoTime()-t)/1_000_000,threads);
    }
}
