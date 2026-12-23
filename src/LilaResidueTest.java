import java.math.BigInteger;
import java.util.Random;
public final class LilaResidueTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    static void verify(LilaResidue r,BigInteger x){
        long mask=0;
        for(int i=0;i<r.size();i++){
            int v=x.mod(BigInteger.valueOf(r.prime(i))).intValue();
            check(r.residue(i)==v);
            if(v==0)mask|=1L<<i;
            check(r.isLThrough(r.prime(i))==(mask==0));
        }
        check(r.hitMask()==mask);check(r.isL()==(mask==0));
    }
    public static void main(String[] args){
        Random rng=new Random(2026);
        for(int trial=0;trial<1000;trial++){
            BigInteger x=new BigInteger(96,rng);
            var r=new LilaResidue(LilaDecimal.from(x));verify(r,x);
            for(int j=0;j<100;j++){
                long d=rng.nextLong();r.advance(LilaResidue.prepare(d));x=x.add(BigInteger.valueOf(d));verify(r,x);
            }
        }
        var r=new LilaResidue(LilaDecimal.of(1001));
        BigInteger x=BigInteger.valueOf(1001),step=BigInteger.ONE;
        for(int i=0;i<r.size();i++){
            int p=r.prime(i);step=step.multiply(BigInteger.valueOf(p));
            var s=LilaResidue.primorialStep(p);check(s.changedRegisters()==r.size()-i-1);
            r.advance(s);x=x.add(step);verify(r,x);
        }
        var zero=new LilaResidue(LilaDecimal.ZERO);
        zero.advance(LilaResidue.prepare(LilaDecimal.MAX));verify(zero,LilaDecimal.MAX.value());
        System.out.println("PASS: 100000 residue advances and primorial boundary tests");
    }
}
