import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import static java.math.BigInteger.valueOf;

public final class LilaTwinMaximumTest {
    static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    static boolean prime(int x) {
        for (int p = 2; p * p <= x; p++) if (x % p == 0) return false;
        return x > 1;
    }

    static LilaTwinMaximumLabor small(int top) {
        return new LilaTwinMaximumLabor(valueOf(top), new int[]{2, 3}, new int[]{top % 2, top % 3});
    }

    static void run(LilaTwinMaximumLabor lab) throws Exception {
        for (int top = 50; top <= 500; top++) {
            for (int distance : new int[]{13, 26, 39}) {
                List<Long> expected = new ArrayList<>();
                for (int x = top - distance; x < top - distance + 13; x++)
                    if (x + 2 < top && prime(x) && prime(x + 2)) expected.add((long)top - x);
                check(small(top).scan(distance, 13, 3).distances().equals(expected));
            }
        }
        // (71,73) crosses the boundary at 72. At top=73 its right partner is excluded.
        check(small(100).scan(30, 2, 3).distances().equals(List.of(29L)));
        check(small(73).scan(3, 3, 3).distances().isEmpty());
        Path dir = Files.createTempDirectory("maximum-test-");
        try {
            var toy = small(1000);
            for (boolean replay : new boolean[]{false, false, true})
                check(toy.search(dir, 20, 3, 3, 2, replay) == 119);
            Path multiple = Files.createDirectory(dir.resolve("multiple"));
            try {
                check(small(100).search(multiple, 10, 5, 3, 3, false) == 29);
            } finally {
                try (var files = Files.list(multiple)) {
                    for (Path child : files.toList()) Files.delete(child);
                }
                Files.delete(multiple);
            }
            Path file = dir.resolve("window-60.csv");
            Files.writeString(file, "damage", StandardOpenOption.APPEND);
            try {
                toy.window(dir, 60, 20, 3, false);
                throw new AssertionError("Corrupt checkpoint accepted");
            } catch (IllegalStateException expected) { }
        } finally {
            try (var files = Files.list(dir)) {
                for (Path file : files.toList()) Files.delete(file);
            }
            Files.delete(dir);
        }
        for (long d : new long[]{100_000, 100_000_000, 100_100_000}) {
            BigInteger start = lab.top.subtract(valueOf(d));
            var cursor = new LilaTwinPeriodenWanderer(LilaTwinFaltungen.of(997), start);
            var bits = lab.filter(d, 100_000, 997);
            for (int j = bits.nextSetBit(0); j >= 0; j = bits.nextSetBit(j + 1)) {
                check(cursor.address().equals(start.add(valueOf(j))));
                cursor.advance();
            }
            check(cursor.address().compareTo(start.add(valueOf(Math.min(d - 2, 100_000)))) >= 0);
            LilaTwinTiefenExpedition.validate(start, lab.filter(d, 512, 10_000_000), 512, lab.primes, 10_000_000);
        }
        check(lab.scan(1000, 1000, 10_000_000).distances().isEmpty());
        System.out.println("PASS: 1353 reference windows, boundaries, fallback, resume, replay, corruption, 2000-digit filters");
    }
}
