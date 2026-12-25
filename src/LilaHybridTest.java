import java.math.BigInteger;
import java.util.Random;

public final class LilaHybridTest {
    private static final BigInteger LIMIT=BigInteger.ONE.shiftLeft(96);
    private static void check(LilaHybrid h, BigInteger expected) {
        if(!h.decimal().value().equals(expected)||!h.consistent())
            throw new AssertionError("Mismatch: "+expected);
        for(int i=0;i<LilaLatisses.size();i++){
            int p=LilaLatisses.prime(i);
            if(h.mod(p)!=expected.mod(BigInteger.valueOf(p)).longValueExact())
                throw new AssertionError("Residue mismatch");
        }
    }
    private static void expect(BigInteger n, java.util.function.Supplier<LilaHybrid> op) {
        boolean valid=n.signum()>=0&&n.compareTo(LIMIT)<0;
        LilaHybrid result;
        try { result=op.get(); }
        catch(ArithmeticException e){if(valid)throw e;return;}
        if(!valid)throw new AssertionError("Missing range check");
        check(result,n);
    }
    public static void main(String[] args){
        Random random=new Random(20261225L);
        BigInteger[] edges={BigInteger.ZERO,BigInteger.ONE,BigInteger.ONE.shiftLeft(32).subtract(BigInteger.ONE),BigInteger.ONE.shiftLeft(32),BigInteger.ONE.shiftLeft(64),LIMIT.subtract(BigInteger.ONE)};
        for(int i=0;i<100000+edges.length*edges.length;i++){
            BigInteger a=i<36?edges[i/6]:new BigInteger(96,random);
            BigInteger b=i<36?edges[i%6]:new BigInteger(i%3==0?96: i%3==1?32:48,random);
            if(i>=36&&i%3==2)a=new BigInteger(48,random);
            LilaHybrid x=LilaHybrid.from(a),y=LilaHybrid.from(b);
            check(x,a);check(y,b);
            expect(a.add(b),()->x.add(y));
            expect(a.subtract(b),()->x.subtract(y));
            expect(a.multiply(b),()->x.multiply(y));
            long divisor=1+random.nextInt(Integer.MAX_VALUE-1);
            check(x.divide(divisor),a.divide(BigInteger.valueOf(divisor)));
            long p=(1L<<47)+random.nextInt(Integer.MAX_VALUE);
            if(x.mod(p)!=a.mod(BigInteger.valueOf(p)).longValueExact())throw new AssertionError("Fallback");
            if(Integer.signum(x.compareTo(y))!=Integer.signum(a.compareTo(b)))throw new AssertionError("Order");
            int[] copy=x.residues();copy[0]^=1;check(x,a);
        }
        try { LilaHybrid.from(BigInteger.ZERO).divide(0);throw new AssertionError("Zero divisor"); }catch(ArithmeticException expected){}
        try { LilaHybrid.from(BigInteger.ZERO).mod(0);throw new AssertionError("Zero modulus"); }catch(ArithmeticException expected){}
        System.out.println("PASS: 100000 randomized pairs + 36 boundary pairs; checked arithmetic, CRT consistency, ordering, defensive copy and modulo.");
    }
}
