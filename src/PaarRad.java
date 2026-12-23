import java.util.*;
import java.util.function.Consumer;

/** Ein Bit pro zulässiger linker Seite. Nur Fenster oberhalb der Radprimzahlen. */
final class PaarRad {
    final int wheel;
    private final int last;
    private final int[] residues, index;

    final int pack;

    PaarRad(int w) { this(w,1); }

    PaarRad(int w,int pack) {
        this.pack=pack;
        last=LilaCache.lastPrime(w);
        wheel=w;
        residues=java.util.stream.IntStream.range(0,w)
            .filter(i->LilaCache.unit(i,w) && LilaCache.unit(i+2,w)).toArray();
        index=new int[switch(pack) {
            case 1 -> w;
            case 6 -> w/6;
            case 30 -> w/30*3;
            default -> throw new IllegalArgumentException("Packung");
        }];
        Arrays.fill(index,-1);
        for (int i=0;i<residues.length;i++) index[slot(residues[i])]=i;
    }

    // Nur für linke Seiten 6k-1. Modulo 30 bleiben 11, 17 und 29.
    private int slot(int r) {
        if (pack==1) return r;
        if (pack==6) return r/6;
        return switch(r%30) {
            case 11 -> r/30*3;
            case 17 -> r/30*3+1;
            case 29 -> r/30*3+2;
            default -> -1;
        };
    }

    int indexBytes() { return index.length*Integer.BYTES; }
    int size() { return residues.length; }

    private void strike(BitSet out,int phase,int width,long p,long delta) {
        if (delta>=width-2) return;
        // phase + delta beschreibt die linke Seite, auch beim Treffer rechts.
        while ((phase+delta)%6!=5) delta+=p;
        for (long x=phase+delta;x<phase+width-2;x+=6*p) {
            int s=slot((int)x%wheel);
            if (s<0) continue;
            int rank=index[s];
            if (rank>=0) out.set((int)x/wheel*size()+rank);
        }
    }

    int count(LilaLong start,int width,LilaCache cache,Consumer<LilaLong> emit) {
        if (width<1 || width>LilaFenster.MAX_WIDTH || start.compareTo(LilaLong.of(last))<=0)
            throw new IllegalArgumentException("Fenster ausserhalb des Messbereichs");
        long limit=start.add(LilaLong.of(width-1)).sqrt();
        int phase=(int)start.mod(wheel);
        int stop=phase+width-2;
        if (width<3) return 0;
        int groups=(stop+wheel-1)/wheel;
        var out=new BitSet(groups*size());
        cache.visit(limit,p->{
            if (p<=last) return;
            long d=p-start.mod(p);
            if (d==p) d=0;
            if (d>=width) return;
            if (start.high()==0 && start.low()+d==p) d+=p;
            strike(out,phase,width,p,d);
            strike(out,phase,width,p,d<2?d+p-2:d-2);
        });
        int count=0;
        for (int j=out.nextClearBit(0);j<groups*size();j=out.nextClearBit(j+1)) {
            int x=j/size()*wheel+residues[j%size()];
            if (x>=phase && x<stop) {
                count++;
                if (emit!=null) emit.accept(start.add(LilaLong.of(x-phase)));
            }
        }
        return count;
    }
}
