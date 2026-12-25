import java.math.BigInteger;
import java.util.Objects;

/** Immutable checked unsigned 96-bit integer with synchronized CRT registers. */
public final class LilaHybrid implements Comparable<LilaHybrid> {
    private final LilaDecimal decimal;
    private final int[] residues;
    private LilaHybrid(LilaDecimal decimal, int[] residues) {
        this.decimal = decimal;
        this.residues = residues;
    }
    public static LilaHybrid from(LilaDecimal x) {
        Objects.requireNonNull(x);
        return new LilaHybrid(x, LilaLatisses.residues(x.value()));
    }
    public static LilaHybrid from(BigInteger x) { return from(LilaDecimal.from(x)); }
    public LilaDecimal decimal() { return decimal; }
    public int[] residues() { return residues.clone(); }
    public LilaHybrid add(LilaHybrid b) {
        LilaDecimal x = decimal.add(b.decimal);
        int[] r = new int[residues.length];
        for (int i=0;i<r.length;i++) r[i]=(residues[i]+b.residues[i])%LilaLatisses.prime(i);
        return new LilaHybrid(x,r);
    }
    public LilaHybrid subtract(LilaHybrid b) {
        LilaDecimal x = decimal.subtract(b.decimal);
        int[] r = new int[residues.length];
        for (int i=0;i<r.length;i++) r[i]=Math.floorMod(residues[i]-b.residues[i],LilaLatisses.prime(i));
        return new LilaHybrid(x,r);
    }
    public LilaHybrid multiply(LilaHybrid b) {
        // Exact overflow check before accepting modular coordinates.
        LilaDecimal x = LilaDecimal.from(decimal.value().multiply(b.decimal.value()));
        return new LilaHybrid(x,LilaLatisses.multiply(residues,b.residues));
    }
    public LilaHybrid divide(long b) { return from(decimal.divide(b)); }
    public long mod(long p) {
        if(p<=0) throw new ArithmeticException("Nonpositive modulus");
        for(int i=0;i<residues.length;i++) if(p==LilaLatisses.prime(i)) return residues[i];
        return decimal.mod(p);
    }
    public boolean consistent() {
        return decimal.value().equals(LilaLatisses.value(LilaLatisses.garner(residues)));
    }
    @Override public int compareTo(LilaHybrid b) { return decimal.compareTo(b.decimal); }
    @Override public boolean equals(Object b) { return b instanceof LilaHybrid h && decimal.equals(h.decimal); }
    @Override public int hashCode() { return decimal.hashCode(); }
    @Override public String toString() { return decimal.toString(); }
}
