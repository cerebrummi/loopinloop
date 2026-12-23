import java.math.BigInteger;
import java.util.Random;

public final class LilaDecimalTest {
    static final BigInteger LIMIT = BigInteger.ONE.shiftLeft(96);
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    static void fails(Runnable r) { try { r.run(); } catch (ArithmeticException expected) { return; } throw new AssertionError("Expected arithmetic exception"); }
    public static void main(String[] args) {
        check(LilaDecimal.MAX.value().equals(LIMIT.subtract(BigInteger.ONE)));
        fails(() -> LilaDecimal.MAX.add(LilaDecimal.of(1)));
        fails(() -> LilaDecimal.ZERO.subtract(LilaDecimal.of(1)));
        fails(() -> LilaDecimal.from(LIMIT));
        fails(() -> LilaDecimal.parse("-1"));
        fails(() -> LilaDecimal.MAX.longValueExact());
        fails(() -> LilaDecimal.ZERO.divide(0));
        fails(() -> LilaDecimal.ZERO.mod(0));
        check(LilaDecimal.MAX.sqrt() == (1L << 48)-1);
        for (int bit=0; bit<96; bit++) {
            BigInteger n=BigInteger.ONE.shiftLeft(bit);
            check(LilaDecimal.from(n).value().equals(n));
            check(LilaDecimal.from(n.subtract(BigInteger.ONE)).add(LilaDecimal.of(1)).value().equals(n));
        }
        Random rng = new Random(2026);
        for (int i=0;i<100000;i++) {
            BigInteger a=new BigInteger(96,rng), b=new BigInteger(96,rng);
            LilaDecimal x=LilaDecimal.from(a), y=LilaDecimal.from(b);
            check(x.value().equals(a));
            check(LilaDecimal.parse(x.toString()).equals(x));
            check(Integer.signum(x.compareTo(y))==Integer.signum(a.compareTo(b)));
            BigInteger sum=a.add(b);
            if(sum.bitLength()>96) fails(() -> x.add(y)); else check(x.add(y).value().equals(sum));
            if(a.compareTo(b)<0) fails(() -> x.subtract(y)); else check(x.subtract(y).value().equals(a.subtract(b)));
            long p=1+rng.nextLong(10_000_000_000L);
            for(long q:new long[]{p,1,2,3,31,2147483647L,4294967295L,4294967296L,4294967297L,Long.MAX_VALUE})
                check(x.mod(q)==a.mod(BigInteger.valueOf(q)).longValueExact());
            check(x.divide(p).value().equals(a.divide(BigInteger.valueOf(p))));
            check(x.divide(p).multiply(p).add(LilaDecimal.of(x.mod(p))).equals(x));
        }
        System.out.println("PASS: 100000 randomized cases and boundary tests");
    }
}
