import java.util.BitSet;
import java.util.function.Consumer;

/** Exaktes, geschlossenes Fenster. Ein Bit je linke Seite 6k-1. */
public final class LilaFenster {
    public static final int MAX_WIDTH = 100_000_000;
    private static final LilaLong FIVE = LilaLong.of(5);

    // Abstand vom ersten Seitenwert bis zum ersten Vielfachen in dieser Sechserreihe.
    private static void strike(BitSet out, int length, long delta, long p, long smallStart) {
        if (delta >= 6L*length) return;
        while (delta % 6 != 0) delta += p;
        long j = delta / 6;
        if (smallStart + delta == p) j += p; // p selbst bleibt erhalten
        for (; j < length; j += p) out.set((int) j);
    }

    /** Gibt jeweils die kleinere Primzahl eines ganz enthaltenen Paars aus. */
    public static int count(LilaLong start, int width, Consumer<LilaLong> emit) {
        return count(start,width,emit,null);
    }

    static int count(LilaLong start, int width, Consumer<LilaLong> emit,
                     java.util.function.BiConsumer<Long,java.util.function.LongConsumer> source) {
        if (width > MAX_WIDTH) throw new IllegalArgumentException("Fensterbreite");
        return wide(start,width,emit,source);
    }

    static int slots(long width,int skip) {
        if (width<1 || width>10_000_000_000L || skip<0 || skip>5)
            throw new IllegalArgumentException("Fensterbreite oder Versatz");
        return width<skip+3 ? 0 : Math.toIntExact((width-skip-3)/6+1);
    }

    static int wide(LilaLong start,long width,Consumer<LilaLong> emit,
                    java.util.function.BiConsumer<Long,java.util.function.LongConsumer> source) {
        int skip=(int)(5-start.mod(6));
        int length=slots(width,skip);
        if (source==null && width>MAX_WIDTH) throw new IllegalArgumentException("Filterquelle fehlt");
        LilaLong end = start.add(LilaLong.of(width - 1));
        int total = 0;
        if (start.compareTo(LilaLong.of(3)) <= 0 && end.compareTo(FIVE) >= 0) {
            total++;
            if (emit != null) emit.accept(LilaLong.of(3));
        }
        if (length==0) return total;
        LilaLong first = start.add(LilaLong.of(skip));
        BitSet out = new BitSet(length);
        long limit = end.sqrt();
        // Oberhalb der Filtergrenze kann keine Seite selbst ein Filter sein.
        long small = first.compareTo(LilaLong.of(limit)) <= 0 ? first.longValueExact() : limit + 1;
        if (source != null) {
            source.accept(limit, p -> filter(first,small,length,out,p));
        } else {
            int base = (int)LilaLong.of(limit).sqrt();
            FensterLabor lila = new FensterLabor(Math.max(2, base));
            for (int p : lila.filterKopie()) {
                if (p >= 5) filter(first, small, length, out, p);
            }
            for (long a = Math.max(5, base + 1); a <= limit; a += FensterLabor.BLOCK) {
                int size = (int)Math.min(FensterLabor.BLOCK, limit - a + 1);
                byte[] segment = lila.fenster(a, size);
                for (int i = 0; i < size; i++)
                    if (segment[i] == 0) filter(first, small, length, out, a + i);
            }
        }
        if (emit != null)
            for (int i = out.nextClearBit(0); i < length; i = out.nextClearBit(i + 1))
                emit.accept(first.add(LilaLong.of(6L*i)));
        return total + length - out.cardinality();
    }

    private static void filter(LilaLong first, long small, int length, BitSet out, long p) {
        long d = p - first.mod(p);
        if (d == p) d = 0;
        strike(out, length, d, p, small);
        strike(out, length, d < 2 ? d + p - 2 : d - 2, p, small + 2);
    }

    public static void main(String[] args) {
        LilaLong start = LilaLong.parse(args[0]);
        int width = Integer.parseInt(args[1]);
        int n = count(start, width, p -> System.out.println(p + "  " + p.add(LilaLong.of(2))));
        System.out.println("Paare im Fenster = " + n);
    }
}
