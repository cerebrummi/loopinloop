import java.math.BigInteger;

/** Exakte LILA-Adresse im geschlossenen Intervall [0, 10^20]. */
public record LilaLong(long high, int low) implements Comparable<LilaLong> {
    private static final int SHIFT = 29;
    private static final int BASE = 1 << SHIFT;
    private static final BigInteger LIMIT = BigInteger.TEN.pow(20);
    private static final long TOP = LIMIT.shiftRight(SHIFT).longValueExact();
    public static final LilaLong MAX = from(LIMIT);

    public LilaLong {
        if (high < 0 || low < 0 || low >= BASE ||
            high > TOP ||
            (high == TOP && low > (LIMIT.intValue() & (BASE-1))))
            throw new ArithmeticException("Adresse außerhalb 0 bis 10^20");
    }

    private static LilaLong from(BigInteger n) {
        return new LilaLong(n.shiftRight(SHIFT).longValueExact(), n.intValue() & (BASE-1));
    }

    public static LilaLong parse(String s) { return from(new BigInteger(s)); }
    public static LilaLong of(long n) { return new LilaLong(n >> SHIFT, (int)n & (BASE-1)); }
    public BigInteger value() { return BigInteger.valueOf(high).shiftLeft(SHIFT).add(BigInteger.valueOf(low)); }
    public long longValueExact() { return value().longValueExact(); }
    public long sqrt() { return value().sqrt().longValueExact(); }
    public LilaLong add(LilaLong b) {
        int sum = low + b.low;
        return new LilaLong(high + b.high + (sum >> SHIFT), sum & (BASE-1));
    }
    public LilaLong subtract(LilaLong b) {
        int diff = low - b.low;
        return new LilaLong(high - b.high + (diff >> SHIFT), diff & (BASE-1));
    }
    public LilaLong multiply(long b) { return from(value().multiply(BigInteger.valueOf(b))); }
    public LilaLong divide(long b) {
        if (b <= 0) throw new ArithmeticException("Divisor muss positiv sein");
        return from(value().divide(BigInteger.valueOf(b)));
    }

    /** Für alle Siebprimzahlen bleibt (high % p) * 2^29 + low unter 2^63. */
    public long mod(long p) {
        if (p <= 0) throw new ArithmeticException("Modul muss positiv sein");
        if (p > 10_000_000_000L) return value().mod(BigInteger.valueOf(p)).longValueExact();
        return (((high % p) << SHIFT) + low) % p;
    }
    @Override public int compareTo(LilaLong b) {
        return high == b.high ? Integer.compare(low, b.low) : Long.compare(high, b.high);
    }
    @Override public String toString() { return value().toString(); }
}
