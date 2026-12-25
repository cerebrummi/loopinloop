import java.math.BigInteger;
import java.util.Arrays;
import java.util.Random;

/** Implicit twin-candidate genealogy. No expanded primorial wheel. */
public final class LilaTwinGenealogy {
    private static final BigInteger TWO=BigInteger.TWO;
    private static final int[] Q={5,7,11,13,17,19,23,29,31,37,41,43,47,53,59,61,67,71,73,79,83,89,97};
    private final BigInteger[] periods, counts;
    private final int[] inverse;
    public LilaTwinGenealogy(int last) {
        int n=0;
        while(n<Q.length && Q[n]<=last)n++;
        if(last!=3 && (n==0 || Q[n-1]!=last))throw new IllegalArgumentException("Unsupported prime");
        periods=new BigInteger[n+1]; counts=new BigInteger[n+1]; inverse=new int[n];
        periods[0]=BigInteger.valueOf(6); counts[0]=BigInteger.ONE;
        for(int i=0;i<n;i++){
            BigInteger q=BigInteger.valueOf(Q[i]);
            inverse[i]=periods[i].modInverse(q).intValueExact();
            periods[i+1]=periods[i].multiply(q);
            counts[i+1]=counts[i].multiply(q.subtract(TWO));
        }
    }
    public BigInteger period(){return periods[periods.length-1];}
    public BigInteger count(){return counts[counts.length-1];}
    /** Genealogical rank, not numerical order. Each parent has q-2 children. */
    public BigInteger residue(BigInteger rank){
        if(rank.signum()<0 || rank.compareTo(count())>=0)throw new IllegalArgumentException("Rank");
        int[] digits=new int[inverse.length];
        for(int i=digits.length-1;i>=0;i--){
            BigInteger[] qr=rank.divideAndRemainder(BigInteger.valueOf(Q[i]-2));
            rank=qr[0];digits[i]=qr[1].intValueExact();
        }
        BigInteger r=BigInteger.valueOf(5);
        for(int i=0;i<digits.length;i++){
            int q=Q[i], a=r.mod(BigInteger.valueOf(q)).intValueExact();
            int f=Math.floorMod(-a*inverse[i],q);
            int g=Math.floorMod(-(a+2)*inverse[i],q);
            int k=digits[i];
            if(k>=Math.min(f,g))k++;
            if(k>=Math.max(f,g))k++;
            r=r.add(periods[i].multiply(BigInteger.valueOf(k)));
        }
        return r;
    }
    /** Inverse of residue(): recover the genealogical rank. */
    public BigInteger rank(BigInteger r){
        if(r.signum()<0 || r.compareTo(period())>=0)throw new IllegalArgumentException("Residue");
        int[] digits=new int[inverse.length];
        for(int i=digits.length-1;i>=0;i--){
            BigInteger[] qr=r.divideAndRemainder(periods[i]);
            int k=qr[0].intValueExact(),q=Q[i];r=qr[1];
            int a=r.mod(BigInteger.valueOf(q)).intValueExact();
            int f=Math.floorMod(-a*inverse[i],q),g=Math.floorMod(-(a+2)*inverse[i],q);
            if(k==f || k==g)throw new IllegalArgumentException("Excluded residue");
            digits[i]=k-(k>f?1:0)-(k>g?1:0);
        }
        if(!r.equals(BigInteger.valueOf(5)))throw new IllegalArgumentException("Excluded base residue");
        BigInteger rank=BigInteger.ZERO;
        for(int i=0;i<digits.length;i++)rank=rank.multiply(BigInteger.valueOf(Q[i]-2)).add(BigInteger.valueOf(digits[i]));
        return rank;
    }
    public BigInteger address(BigInteger block,BigInteger rank){
        if(block.signum()<0)throw new IllegalArgumentException("Block");
        return block.multiply(period()).add(residue(rank));
    }
    private static void check(boolean ok){if(!ok)throw new AssertionError();}
    public static void main(String[] args){
        for(int p:new int[]{3,5,7,11,13}){
            var w=new LilaTwinGenealogy(p);
            int n=w.period().intValueExact();
            boolean[] seen=new boolean[n];
            for(int j=0;j<w.count().intValueExact();j++){
                BigInteger k=BigInteger.valueOf(j),r=w.residue(k);
                int x=r.intValueExact();
                check(!seen[x]);seen[x]=true;
                check(w.rank(r).equals(k));
            }
            for(int x=0;x<n;x++){
                BigInteger r=BigInteger.valueOf(x);
                check(seen[x]==(r.gcd(w.period()).equals(BigInteger.ONE)&&r.add(TWO).gcd(w.period()).equals(BigInteger.ONE)));
            }
        }
        var random=new Random(20261225);
        for(int p:new int[]{19,29,47,79,97}){
            var w=new LilaTwinGenealogy(p);
            for(int i=0;i<20000;i++){
                BigInteger k;
                do{k=new BigInteger(w.count().bitLength(),random);}while(k.compareTo(w.count())>=0);
                if(i==0)k=BigInteger.ZERO;
                if(i==1)k=w.count().subtract(BigInteger.ONE);
                BigInteger r=w.residue(k);
                check(w.rank(r).equals(k));
                BigInteger x=w.address(BigInteger.TEN.pow(100),k);
                check(x.gcd(w.period()).equals(BigInteger.ONE));
                check(x.add(TWO).gcd(w.period()).equals(BigInteger.ONE));
                check(x.mod(w.period()).equals(r));
            }
            System.out.println("p="+p+" period="+w.period()+" candidates="+w.count());
        }
        System.out.println("PASS: exhaustive small wheels and 100000 large-wheel round trips");
    }
}
