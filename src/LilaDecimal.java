import java.math.BigInteger;

/** Unsigned 96-bit integer, with checked arithmetic. All field bits are used. */
public record LilaDecimal(long high, int low) implements Comparable<LilaDecimal> {
    public static final LilaDecimal ZERO = new LilaDecimal(0, 0);
    public static final LilaDecimal MAX = new LilaDecimal(-1L, -1);
    private static final long MASK = 0xffffffffL;
    public static LilaDecimal from(BigInteger n) {
        if (n.signum() < 0 || n.bitLength() > 96) throw new ArithmeticException("Outside unsigned 96-bit range");
        return new LilaDecimal(n.shiftRight(32).longValue(), n.intValue());
    }
    public static LilaDecimal parse(String s) { return from(new BigInteger(s)); }
    public static LilaDecimal of(long n) {
        if (n < 0) throw new ArithmeticException("Negative value");
        return new LilaDecimal(n >>> 32, (int)n);
    }
    public BigInteger value() {
        return BigInteger.valueOf(high >>> 1).shiftLeft(1).add(BigInteger.valueOf(high & 1)).shiftLeft(32).add(BigInteger.valueOf(low & MASK));
    }
    public long longValueExact() { return value().longValueExact(); }
    public LilaDecimal add(LilaDecimal b) {
        long s = (low & MASK) + (b.low & MASK);
        long h = high + b.high;
        if (Long.compareUnsigned(h, high) < 0) throw new ArithmeticException("Overflow");
        if ((s >>> 32) != 0 && ++h == 0) throw new ArithmeticException("Overflow");
        return new LilaDecimal(h, (int)s);
    }
    public LilaDecimal subtract(LilaDecimal b) {
        if (compareTo(b) < 0) throw new ArithmeticException("Underflow");
        long d = (low & MASK) - (b.low & MASK);
        return new LilaDecimal(high - b.high - (d < 0 ? 1 : 0), (int)d);
    }
    public LilaDecimal multiply(long b) {
        if (b < 0) throw new ArithmeticException("Negative multiplier");
        return from(value().multiply(BigInteger.valueOf(b)));
    }
    public LilaDecimal divide(long b) {
        if (b <= 0) throw new ArithmeticException("Nonpositive divisor");
        return from(value().divide(BigInteger.valueOf(b)));
    }
    public long sqrt() { return value().sqrt().longValueExact(); }
    /** Native unsigned Horner reduction for moduli up to 2^32; exact fallback otherwise. */
    public long mod(long p) {
        if (p <= 0) throw new ArithmeticException("Nonpositive modulus");
        if (p > (1L << 32)) return value().mod(BigInteger.valueOf(p)).longValueExact();
        long r = (high >>> 32) % p;
        r = Long.remainderUnsigned((r << 32) | (high & MASK), p);
        return Long.remainderUnsigned((r << 32) | (low & MASK), p);
    }
    @Override public int compareTo(LilaDecimal b) {
        int c = Long.compareUnsigned(high, b.high);
        return c != 0 ? c : Integer.compareUnsigned(low, b.low);
    }
    @Override public String toString() { return value().toString(); }
}
