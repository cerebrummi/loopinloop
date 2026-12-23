/** Worker-owned slices of a shared remainder band; unsigned 32-bit primes. */
public final class LilaRestband {
    private final int[] primes,rest,delta;
    public LilaRestband(int[] primes){
        this.primes=primes;rest=new int[primes.length];delta=new int[primes.length];
    }
    public void initialize(LilaLong first,long step,int from,int to){
        for(int i=from;i<to;i++){
            long p=Integer.toUnsignedLong(primes[i]);
            rest[i]=(int)first.mod(p);delta[i]=(int)(step%p);
        }
    }
    public long remainder(int i){return Integer.toUnsignedLong(rest[i]);}
    public void advance(int i){
        long p=Integer.toUnsignedLong(primes[i]);
        long r=remainder(i)+Integer.toUnsignedLong(delta[i]);
        rest[i]=(int)(r>=p?r-p:r);
    }
}
