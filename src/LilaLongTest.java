import java.math.BigInteger;
import java.util.*;

public final class LilaLongTest {
    static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
    static void rejected(Runnable op) {
        try { op.run(); } catch (ArithmeticException expected) { return; }
        throw new AssertionError("Überlauf nicht erkannt");
    }
    public static void main(String[] args) {
        var max = LilaLong.MAX;
        var one = LilaLong.of(1);
        check(max.sqrt() == 10_000_000_000L);
        check(max.subtract(one).sqrt() == 9_999_999_999L);
        check(LilaLong.of(10_000_000_000L).multiply(10_000_000_000L).equals(max));
        rejected(() -> max.add(one));
        rejected(() -> max.multiply(2));
        rejected(() -> LilaLong.of(0).subtract(one));
        rejected(() -> max.longValueExact());
        rejected(() -> LilaLong.parse("100000000000000000001"));
        rejected(() -> LilaFenster.count(max, 2, null));
        Random rng = new Random(17);
        for (int i=0; i<10000; i++) {
            var n = new BigInteger(67,rng).mod(BigInteger.TEN.pow(20));
            var x = LilaLong.parse(n.toString());
            long p = rng.nextLong(1,10_000_000_001L);
            check(x.value().equals(n));
            check(x.mod(p) == n.mod(BigInteger.valueOf(p)).longValueExact());
            check(x.divide(p).multiply(p).add(LilaLong.of(x.mod(p))).equals(x));
            check(max.subtract(x).add(x).equals(max));
        }
        for (int start=0; start<150; start++) {
            for (int width=1; width<=45; width++) {
                List<LilaLong> expected = new ArrayList<>(), actual = new ArrayList<>();
                for (int i=start; i+2<start+width; i++)
                    if (Zwillinge.prim(i) && Zwillinge.prim(i+2)) expected.add(LilaLong.of(i));
                check(LilaFenster.count(LilaLong.of(start),width,actual::add)==expected.size());
                check(actual.equals(expected));
            }
        }
        check(LilaFenster.count(one,1_000_000,null)==8169);
        if (args.length>0 && args[0].equals("hoch")) {
            List<LilaLong> found = new ArrayList<>();
            check(LilaFenster.count(max.subtract(LilaLong.of(99999)),100000,found::add)==57);
            check(found.getLast().equals(LilaLong.parse("99999999999999997739")));
        }
        System.out.println("OK");
    }
}
