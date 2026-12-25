import java.math.BigInteger;
import java.util.Random;

/** Implicit folded twin wheel. Candidates, not primality certificates. */
public final class LilaTwinFaltungen {
    private static final BigInteger ONE=BigInteger.ONE,TWO=BigInteger.TWO,SIX=BigInteger.valueOf(6);
    private static final int[] PRIMES=java.util.stream.IntStream.rangeClosed(3,997).filter(p->{for(int d=2;d*d<=p;d++)if(p%d==0)return false;return true;}).toArray();
    private final LilaTwinFaltungen parent;
    private final BigInteger prime;
    public final BigInteger period,count;
    private LilaTwinFaltungen(int p,LilaTwinFaltungen parent){
        this.parent=parent;prime=BigInteger.valueOf(p);
        period=parent==null?SIX:parent.period.multiply(prime);
        count=parent==null?ONE:parent.count.multiply(prime.subtract(TWO));
    }
    public static LilaTwinFaltungen of(int last){
        LilaTwinFaltungen w=null;
        for(int p:PRIMES){w=new LilaTwinFaltungen(p,w);if(p==last)return w;}
        throw new IllegalArgumentException("Unsupported prime");
    }
    public boolean isCandidate(BigInteger x){
        if(x.signum()<0)throw new IllegalArgumentException("Negative address");
        return parent==null?x.mod(SIX).intValue()==5:
            x.mod(prime).signum()!=0 && x.add(TWO).mod(prime).signum()!=0 && parent.isCandidate(x);
    }
    /** Least candidate >= x; visits only candidates of predecessor wheels. */
    public BigInteger next(BigInteger x){
        if(x.signum()<0)throw new IllegalArgumentException("Negative address");
        if(parent==null)return x.add(BigInteger.valueOf(5-x.mod(SIX).intValue()));
        BigInteger r=parent.next(x);
        while(r.mod(prime).signum()==0 || r.add(TWO).mod(prime).signum()==0)
            r=parent.next(r.add(ONE));
        return r;
    }
    private static void check(boolean b){if(!b)throw new AssertionError();}
    private static boolean oracle(BigInteger x,BigInteger p){
        return x.gcd(p).equals(ONE)&&x.add(TWO).gcd(p).equals(ONE);
    }
    public static void main(String[] args){
        for(int p:new int[]{3,5,7,11,13}){
            var w=of(p);int n=w.period.intValueExact(),count=0;
            BigInteger next=w.next(BigInteger.ZERO);
            for(int i=0;i<2*n;i++){
                BigInteger x=BigInteger.valueOf(i);
                boolean expected=oracle(x,w.period);
                check(w.isCandidate(x)==expected);
                check(next.equals(x)==expected);
                if(expected){count++;next=w.next(x.add(ONE));}
            }
            check(BigInteger.valueOf(count).equals(w.count.multiply(TWO)));
        }
        Random rng=new Random(20261225);
        for(int p:new int[]{19,29,47,79,97}){
            var w=of(p);
            var g=new LilaTwinGenealogy(p);
            check(w.period.equals(g.period())&&w.count.equals(g.count()));
            for(int i=0;i<2000;i++){
                BigInteger x=BigInteger.TEN.pow(100).add(new BigInteger(320,rng));
                BigInteger expected=x;
                while(!oracle(expected,w.period))expected=expected.add(ONE);
                check(w.next(x).equals(expected));
                check(w.next(x.add(w.period)).equals(expected.add(w.period)));
                check(w.isCandidate(expected));
                check(g.residue(g.rank(expected.mod(w.period))).equals(expected.mod(w.period)));
            }
            System.out.println("p="+p+" period="+w.period+" candidates="+w.count+" PASS");
        }
        System.out.println("PASS: exhaustive small periods and 10000 large-address successor tests");
    }
}
