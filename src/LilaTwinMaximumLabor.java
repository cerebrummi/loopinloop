import java.math.BigInteger;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static java.math.BigInteger.*;

/** Forward scans of adjacent blocks below 10^2000. All distances refer to the left partner. */
public final class LilaTwinMaximumLabor {
    static final BigInteger TOP = TEN.pow(2000);
    static final int WIDTH = 100_000, WINDOWS = 1000, LIMIT = 10_000_000;
    static final Path DIR = Path.of("messungen", "LilaTwinMaximumLabor-v1");
    final int[] primes, residues;
    final BigInteger top;

    LilaTwinMaximumLabor(BigInteger top, int[] primes, int[] residues) {
        this.top = top;
        this.primes = primes;
        this.residues = residues;
    }

    static LilaTwinMaximumLabor init() throws Exception {
        LilaTwinExpedition2000.initSilo();
        int[] ps = LilaTwinExpedition2000.primes;
        if (!Arrays.equals(ps, LilaTwinTiefenExpedition.primes(LIMIT)))
            throw new IllegalStateException("Silo prime list mismatch");
        int[] rs = new int[ps.length];
        for (int i = 0; i < ps.length; i++) {
            rs[i] = 10 * LilaTwinExpedition2000.residues[i] % ps[i];
            if (rs[i] != TOP.mod(valueOf(ps[i])).intValueExact())
                throw new IllegalStateException("Silo residue mismatch at " + ps[i]);
        }
        return new LilaTwinMaximumLabor(TOP, ps, rs);
    }

    // Left positions [top-distance, top-distance+width). Only the global upper
    // boundary clips the right partner. Both partners must exceed all sieve primes.
    BitSet filter(long distance, int width, int limit) {
        if (width <= 0 || distance < width || top.subtract(valueOf(distance)).compareTo(valueOf(limit)) <= 0)
            throw new IllegalArgumentException("Invalid window or sieve depth");
        BitSet live = new BitSet(width);
        live.set(0, (int)Math.min(width, Math.max(0, distance - 2)));
        for (int i = 0; i < primes.length && primes[i] <= limit; i++) {
            int p = primes[i];
            int r = Math.floorMod(residues[i] - distance, p);
            LilaTwinTiefenExpedition.strike(live, width, p, r);
        }
        return live;
    }

    record Result(int candidates, int leftRejected, int rightRejected, List<Long> distances) {
        String csv(long distance, int width) {
            StringBuilder s = new StringBuilder("distance,width,candidates,left_rejected,right_rejected,pairs\n");
            s.append(distance).append(',').append(width).append(',').append(candidates).append(',')
                .append(leftRejected).append(',').append(rightRejected).append(',').append(distances.size()).append('\n');
            for (long d : distances) s.append("PAIR,").append(d).append('\n');
            return s.toString();
        }
    }

    Result scan(long distance, int width, int limit) {
        BitSet live = filter(distance, width, limit);
        List<Long> pairs = new ArrayList<>();
        int left = 0, right = 0;
        for (int j = live.nextSetBit(0); j >= 0; j = live.nextSetBit(j + 1)) {
            if (Thread.currentThread().isInterrupted()) throw new CancellationException();
            BigInteger x = top.subtract(valueOf(distance - j));
            if (!x.isProbablePrime(128)) left++;
            else if (!x.add(TWO).isProbablePrime(128)) right++;
            else pairs.add(distance - j);
        }
        return new Result(live.cardinality(), left, right, List.copyOf(pairs));
    }

    static String seal(String body) throws Exception {
        byte[] bytes = body.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return body + "# SHA256 " + HexFormat.of().formatHex(LilaTwinExpedition2000.digest(bytes, bytes.length)) + "\n";
    }

    Result read(Path file, long distance, int width) throws Exception {
        String raw = Files.readString(file);
        int footer = raw.lastIndexOf("# SHA256 ");
        if (footer < 0 || !seal(raw.substring(0, footer)).equals(raw))
            throw new IllegalStateException("Checkpoint checksum mismatch: " + file);
        var lines = raw.lines().toList();
        String[] counts = lines.get(1).split(",");
        List<Long> pairs = new ArrayList<>();
        long previous = distance + 1;
        for (int i = 2; i < lines.size() - 1; i++) {
            long d = Long.parseLong(lines.get(i).substring(5));
            if (d >= previous || d <= distance - width || d <= 2) throw new IllegalStateException("Invalid pair");
            pairs.add(d);
            previous = d;
        }
        Result r = new Result(Integer.parseInt(counts[2]), Integer.parseInt(counts[3]),
            Integer.parseInt(counts[4]), List.copyOf(pairs));
        if (r.leftRejected < 0 || r.rightRejected < 0 || r.candidates > width ||
            r.candidates != (long)r.leftRejected + r.rightRejected + pairs.size() ||
            !r.csv(distance, width).equals(raw.substring(0, footer)))
            throw new IllegalStateException("Invalid checkpoint: " + file);
        return r;
    }

    Result window(Path dir, long distance, int width, int limit, boolean verify) throws Exception {
        Path file = dir.resolve("window-" + distance + ".csv");
        if (verify) {
            Result saved = read(file, distance, width);
            if (!saved.equals(scan(distance, width, limit))) throw new IllegalStateException("Mismatch: " + file);
            return saved;
        }
        if (Files.exists(file)) return read(file, distance, width);
        Result r = scan(distance, width, limit);
        LilaTwinExpedition2000.atomic(file, seal(r.csv(distance, width)));
        if (top.equals(TOP) && !r.distances.isEmpty()) System.out.println("Probable pair distances: " + r.distances);
        return r;
    }

    long search(Path dir, int width, int windows, int limit, int workers, boolean verify) throws Exception {
        long block = Math.multiplyExact((long)width, windows);
        try (var pool = Executors.newFixedThreadPool(workers)) {
            for (long far = block; ; far = Math.addExact(far, block)) {
                var tasks = new ArrayList<Future<Result>>();
                for (int i = 0; i < windows; i++) {
                    long distance = far - (long)i * width;
                    tasks.add(pool.submit(() -> window(dir, distance, width, limit, verify)));
                }
                long best = Long.MAX_VALUE;
                int done = 0;
                try {
                    for (var task : tasks) {
                        for (long d : task.get().distances) best = Math.min(best, d);
                        if (++done % 10 == 0) System.out.printf("Block distance %d: %d/%d%n", far, done, windows);
                    }
                } catch (Exception e) {
                    pool.shutdownNow();
                    throw e;
                }
                if (best != Long.MAX_VALUE) return best;
            }
        }
    }

    static String certificateScript(long d) {
        return """
            default(parisizemax, 2000000000);
            default(threadsizemax, 512000000);
            {
              p = 10^2000 - %d;
              q = p + 2;
              cp = primecert(p);
              cq = primecert(q);
              if (!primecertisvalid(cp) || !primecertisvalid(cq), error("Invalid certificate"));
              write("Maximum-left-%d.cert", cp);
              write("Maximum-right-%d.cert", cq);
              print("Both certificates valid for left distance %d");
            }
            """.formatted(d, d, d, d);
    }

    public static void main(String[] args) throws Exception {
        boolean verify = Arrays.equals(args, new String[]{"--verify"});
        boolean test = Arrays.equals(args, new String[]{"--test"});
        if (args.length != 0 && !verify && !test) throw new IllegalArgumentException("Expected --test or --verify");
        if (test) {
            LilaTwinMaximumTest.run(init());
            return;
        }
        Files.createDirectories(DIR);
        try (var channel = FileChannel.open(DIR.resolve("run.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             var lock = channel.tryLock()) {
            if (lock == null) throw new IllegalStateException("Maximum search already running");
            LilaTwinExpedition2000.atomic(DIR.resolve("Status.txt"), verify ? "VERIFYING\n" : "RUNNING\n");
            var lab = init();
            long d = lab.search(DIR, WIDTH, WINDOWS, LIMIT, 17, verify);
            BigInteger p = TOP.subtract(valueOf(d));
            String summary = "left_distance,left,right\n" + d + "," + p + "," + p.add(TWO) + "\n";
            Path csv = DIR.resolve("ProbableMaximum.csv");
            if (verify && !Files.readString(csv).equals(summary)) throw new IllegalStateException("Maximum mismatch");
            if (!verify) LilaTwinExpedition2000.atomic(csv, summary);
            LilaTwinExpedition2000.atomic(DIR.resolve("prove.gp"), certificateScript(d));
            String status = (verify ? "REPLAY PASS" : "SCAN COMPLETE") + " - probable pair only. Left = 10^2000 - " + d
                + ", right = 10^2000 - " + (d - 2) + ". Java " + Runtime.version() + "\n";
            LilaTwinExpedition2000.atomic(DIR.resolve("Status.txt"), status);
            System.out.print(status);
        }
    }
}
