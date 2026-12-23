import java.util.BitSet;

/** Implicit periodic wheel: each generation references its predecessor. */
public final class FaltRad {
    private static final int[] PRIMES = {3,5,7,11,13,17,19,23,29,31,37,41,43,47};
    public final long period;
    public final int prime;
    private final FaltRad parent;

    private FaltRad(int prime, FaltRad parent) {
        this.prime = prime;
        this.parent = parent;
        period = parent == null ? 6 : Math.multiplyExact(parent.period, prime);
    }

    public static FaltRad of(int prime) {
        FaltRad wheel = null;
        for (int p : PRIMES) {
            wheel = new FaltRad(p, wheel);
            if (p == prime) return wheel;
        }
        throw new IllegalArgumentException("Unsupported wheel prime: " + prime);
    }

    /** L means coprime to the period, not necessarily prime. */
    public boolean isL(long position) {
        if (parent == null) {
            long r = Math.floorMod(position, 6);
            return r == 1 || r == 5;
        }
        return position % prime != 0 && parent.isL(position);
    }

    /** First L at or after position; throws if the result exceeds long. */
    public long nextL(long position) {
        if (parent == null) {
            int r = Math.floorMod(position, 6);
            return Math.addExact(position, switch (r) {
                case 0, 4 -> 1;
                case 1, 5 -> 0;
                case 2 -> 3;
                case 3 -> 2;
                default -> throw new AssertionError();
            });
        }
        long x = parent.nextL(position);
        while (x % prime == 0) x = parent.nextL(Math.addExact(x, 1));
        return x;
    }

    /** Bit i is set exactly when start+i is L. No full period allocated. */
    public BitSet unfold(long start, int length) {
        if (length < 0) throw new IllegalArgumentException("Negative length");
        BitSet bits = new BitSet(length);
        if (length == 0) return bits;
        long end = Math.addExact(start, length - 1L);
        // Scan only predecessor L positions; avoid searching beyond long range.
        for (int i = 0; i < length;) {
            long x;
            try { x = nextL(start + i); }
            catch (ArithmeticException overflow) { break; }
            if (x > end) break;
            int offset = Math.toIntExact(x - start);
            bits.set(offset);
            i = offset + 1;
        }
        return bits;
    }
}
