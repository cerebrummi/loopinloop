import java.util.Random;

public final class FaltRadTest {
    static long gcd(long a, long b) {
        a = Math.floorMod(a,b);
        while (a != 0) { long r=b%a; b=a; a=r; }
        return b;
    }
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    public static void main(String[] args) {
        Random random = new Random(2026);
        for (int p : new int[]{3,5,7,11,13,17,19,23,29,31,37,41,43,47}) {
            FaltRad w = FaltRad.of(p);
            long count = 0;
            if (p <= 19) {
                var bits = w.unfold(0, Math.toIntExact(w.period));
                long next = w.nextL(0);
                for (long x=0; x<w.period; x++) {
                    boolean expected = gcd(x,w.period)==1;
                    check(w.isL(x)==expected);
                    check(bits.get((int)x)==expected);
                    check((x==next)==expected);
                    if (expected) { count++; next=w.nextL(x+1); }
                }
                check(next==w.period+1);
            }
            for (int i=0;i<100;i++) {
                long start=random.nextLong(-w.period,w.period);
                var bits=w.unfold(start,1000);
                for(int j=0;j<1000;j++) check(bits.get(j)==(gcd(start+j,w.period)==1));
                long expected=start;
                while(gcd(expected,w.period)!=1) expected++;
                check(w.nextL(start)==expected);
            }
            check(w.unfold(0,0).isEmpty());
            System.out.println(p+"# OK; period="+w.period+"; exhaustive L count="+count);
        }
        FaltRad w=FaltRad.of(47);
        var edge=w.unfold(Long.MAX_VALUE-999,1000);
        for(int i=0;i<1000;i++) check(edge.get(i)==(gcd(Long.MAX_VALUE-999+i,w.period)==1));
        System.out.println("PASS");
    }
}
