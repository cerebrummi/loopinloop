import java.math.BigInteger;

/** Mutable, worker-local residue register. Represents a position modulo 79#. */
public final class LilaResidue {
    private static final int[] P={2,3,5,7,11,13,17,19,23,29,31,37,41,43,47,53,59,61,67,71,73,79};
    private final byte[] r=new byte[P.length];
    private long mask;
    public LilaResidue(LilaDecimal x){
        for(int i=0;i<P.length;i++){r[i]=(byte)x.mod(P[i]);if(r[i]==0)mask|=1L<<i;}
    }
    public int size(){return P.length;}
    public int prime(int i){return P[i];}
    public int residue(int i){return r[i];}
    public long hitMask(){return mask;}
    public boolean isL(){return mask==0;}
    public boolean isLThrough(int p){
        long m=0;for(int i=0;i<P.length&&P[i]<=p;i++)m|=1L<<i;
        return (mask&m)==0;
    }
    /** Immutable prepared step; only changed registers are listed. */
    public static final class Step {
        private final int[] index,delta;
        private Step(BigInteger n){
            int count=0;int[] ix=new int[P.length],d=new int[P.length];
            for(int i=0;i<P.length;i++){
                int v=n.mod(BigInteger.valueOf(P[i])).intValue();
                if(v!=0){ix[count]=i;d[count++]=v;}
            }
            index=java.util.Arrays.copyOf(ix,count);delta=java.util.Arrays.copyOf(d,count);
        }
        public int changedRegisters(){return index.length;}
    }
    public static Step prepare(long n){return new Step(BigInteger.valueOf(n));}
    public static Step prepare(LilaDecimal n){return new Step(n.value());}
    public static Step primorialStep(int p){
        BigInteger n=BigInteger.ONE;boolean found=false;
        for(int q:P){n=n.multiply(BigInteger.valueOf(q));if(q==p){found=true;break;}}
        if(!found)throw new IllegalArgumentException("Unsupported prime");
        return new Step(n);
    }
    public void advance(Step s){
        for(int j=0;j<s.index.length;j++){
            int i=s.index[j],v=r[i]+s.delta[j];
            if(v>=P[i])v-=P[i];
            r[i]=(byte)v;
            long bit=1L<<i;
            if(v==0)mask|=bit;else mask&=~bit;
        }
    }
}
