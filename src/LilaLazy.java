import java.math.BigInteger;

/** Unsigned 96-bit integer, with checked arithmetic. All field bits are used. */
public record LilaLazy(long high, int low) implements Comparable<LilaLazy> {
    public static final LilaLazy ZERO = new LilaLazy(0, 0);
    public static final LilaLazy MAX = new LilaLazy(-1L, -1);
    private static final long MASK = 0xffffffffL;
    public static LilaLazy from(BigInteger n) {
        if (n.signum() < 0 || n.bitLength() > 96) throw new ArithmeticException("Outside unsigned 96-bit range");
        return new LilaLazy(n.shiftRight(32).longValue(), n.intValue());
    }
    public static LilaLazy parse(String s) { return from(new BigInteger(s)); }
    public static LilaLazy of(long n) {
        if (n < 0) throw new ArithmeticException("Negative value");
        return new LilaLazy(n >>> 32, (int)n);
    }
    public BigInteger value() {
        return BigInteger.valueOf(high >>> 1).shiftLeft(1).add(BigInteger.valueOf(high & 1)).shiftLeft(32).add(BigInteger.valueOf(low & MASK));
    }
    public long longValueExact() { return value().longValueExact(); }
    public LilaLazy add(LilaLazy b) {
        long s = (low & MASK) + (b.low & MASK);
        long h = high + b.high;
        if (Long.compareUnsigned(h, high) < 0) throw new ArithmeticException("Overflow");
        if ((s >>> 32) != 0 && ++h == 0) throw new ArithmeticException("Overflow");
        return new LilaLazy(h, (int)s);
    }
    public LilaLazy subtract(LilaLazy b) {
        if (compareTo(b) < 0) throw new ArithmeticException("Underflow");
        long d = (low & MASK) - (b.low & MASK);
        return new LilaLazy(high - b.high - (d < 0 ? 1 : 0), (int)d);
    }
    public LilaLazy multiply(long b) {
        if (b < 0) throw new ArithmeticException("Negative multiplier");
        return from(value().multiply(BigInteger.valueOf(b)));
    }
    public LilaLazy divide(long b) {
        if (b <= 0) throw new ArithmeticException("Nonpositive divisor");
        return from(value().divide(BigInteger.valueOf(b)));
    }
    public long sqrt() { return value().sqrt().longValueExact(); }
    /** Exact remainder using unsigned Horner reduction with adaptive limb widths. */
    public long mod(long p) {
        if (p <= 0) throw new ArithmeticException("Nonpositive modulus");
        if (p <= (1L << 32)) return modReference(p);
        int width = Long.numberOfLeadingZeros(p - 1);
        long r = 0;
        for (int end = 96; end > 0;) {
            int k = Math.min(width, end);
            int shift = end - k;
            long bits;
            if (shift >= 32) bits = high >>> (shift - 32);
            else {
                bits = Integer.toUnsignedLong(low) >>> shift;
                if (end > 32) bits |= high << (32 - shift);
            }
            bits &= (1L << k) - 1;
            r = Long.remainderUnsigned((r << k) | bits, p);
            end = shift;
        }
        return r;
    }
    /** Previous implementation, retained for reproducible comparisons. */
    long modReference(long p) {
        if (p <= 0) throw new ArithmeticException("Nonpositive modulus");
        if (p > (1L << 32)) {
            if (p > (1L << 48)) return value().mod(BigInteger.valueOf(p)).longValueExact();
            long r = 0;
            for (int s = 48; s >= 0; s -= 16)
                r = Long.remainderUnsigned((r << 16) | ((high >>> s) & 0xffffL), p);
            for (int s = 16; s >= 0; s -= 16)
                r = Long.remainderUnsigned((r << 16) | ((low >>> s) & 0xffffL), p);
            return r;
        }
        long r = (high >>> 32) % p;
        r = Long.remainderUnsigned((r << 32) | (high & MASK), p);
        return Long.remainderUnsigned((r << 32) | (low & MASK), p);
    }
    @Override public int compareTo(LilaLazy b) {
        int c = Long.compareUnsigned(high, b.high);
        return c != 0 ? c : Integer.compareUnsigned(low, b.low);
    }
    @Override public String toString() { return value().toString(); }
}
