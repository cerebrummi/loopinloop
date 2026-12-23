/** Compact remainder band for ascending unsigned prime arrays. */
public final class LilaRestbandCompact {
    private final int[] primes,rest,delta;
    private final long step;
    private static int prefix(int[] p,long step){
        if(step<0||step>0xffffffffL)throw new IllegalArgumentException("step");
        int a=0,b=p.length;
        while(a<b){int m=a+(b-a)/2;if(Integer.toUnsignedLong(p[m])<=step)a=m+1;else b=m;}
        return a;
    }
    public static long bytes(int[] p,long step){return 4L*(p.length+(long)prefix(p,step));}
    public LilaRestbandCompact(int[] p,long step){
        this.primes=p;this.step=step;rest=new int[p.length];delta=new int[prefix(p,step)];
    }
    public void initialize(LilaLong first,int from,int to){
        for(int i=from;i<to;i++){
            long p=Integer.toUnsignedLong(primes[i]);rest[i]=(int)first.mod(p);
            if(i<delta.length)delta[i]=(int)(step%p);
        }
    }
    public long remainder(int i){return Integer.toUnsignedLong(rest[i]);}
    public void advance(int i){
        long p=Integer.toUnsignedLong(primes[i]);
        long r=remainder(i)+(i<delta.length?Integer.toUnsignedLong(delta[i]):step);
        rest[i]=(int)(r>=p?r-p:r);
    }
}
