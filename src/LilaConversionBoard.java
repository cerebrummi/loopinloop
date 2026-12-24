import java.math.BigInteger;
public final class LilaConversionBoard {
    private static final int N=LilaLatisses.size();
    private final byte[][][] full=new byte[N][N][], compact=new byte[N][N][];
    private long fullBytes,compactBytes,hornerBytes;
    public LilaConversionBoard(){
        for(int j=0;j<N;j++){
            int q=LilaLatisses.prime(j);
            for(int i=0;i<j;i++){
                int p=LilaLatisses.prime(i);
                int inv=BigInteger.valueOf(p).modInverse(BigInteger.valueOf(q)).intValueExact();
                full[i][j]=new byte[p*q]; compact[i][j]=new byte[p+q-1];
                fullBytes+=p*q;compactBytes+=p+q-1;
                for(int a=0;a<p;a++)for(int b=0;b<q;b++)full[i][j][a*q+b]=(byte)Math.floorMod((b-a)*inv,q);
                for(int d=1-p;d<q;d++)compact[i][j][d+p-1]=(byte)Math.floorMod(d*inv,q);
            }
        }
    }
    private final byte[][][] h=new byte[N][N][];
    {
        for(int j=0;j<N;j++)for(int i=0;i<=j;i++){
            int q=LilaLatisses.prime(j),p=LilaLatisses.prime(i);
            h[j][i]=new byte[q*p];
            hornerBytes+=q*p;
            for(int r=0;r<q;r++)for(int d=0;d<p;d++)h[j][i][r*p+d]=(byte)((r*p+d)%q);
        }
    }
    private static void check(int[] a){
        if(a.length!=N)throw new IllegalArgumentException("Coordinate count");
        for(int i=0;i<N;i++)if(a[i]<0||a[i]>=LilaLatisses.prime(i))throw new IllegalArgumentException("Coordinate "+i);
    }
    public int[] garner(int[] r,boolean small){
        check(r);int[] d=r.clone();
        for(int i=0;i<N;i++)for(int j=i+1;j<N;j++)
            d[j]=small?compact[i][j][d[j]-d[i]+LilaLatisses.prime(i)-1]:full[i][j][d[i]*LilaLatisses.prime(j)+d[j]];
        return d;
    }
    public int[] horner(int[] d){
        check(d);int[] r=new int[N];
        for(int j=0;j<N;j++)for(int i=j;i>=0;i--)r[j]=h[j][i][r[j]*LilaLatisses.prime(i)+d[i]];
        return r;
    }
    public String payload(){return "Full Garner bytes: "+fullBytes+"\nCompact Garner bytes: "+compactBytes+"\nHorner bytes: "+hornerBytes;}
}
