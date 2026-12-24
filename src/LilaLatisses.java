import java.math.BigInteger;
import java.util.Arrays;

/** Prime-based mixed radix and residue coordinates for unsigned 96-bit addresses. */
public final class LilaLatisses {
    private static final int[] P={2,3,5,7,11,13,17,19,23,29,31,37,41,43,47,53,59,61,67,71,73,79};
    public static final BigInteger LIMIT=BigInteger.ONE.shiftLeft(96);
    private static final int[][] INV=new int[P.length][P.length];
    static {
        for(int j=0;j<P.length;j++) for(int i=0;i<j;i++)
            INV[i][j]=BigInteger.valueOf(P[i]).modInverse(BigInteger.valueOf(P[j])).intValueExact();
    }
    private LilaLatisses(){}
    public static int size(){return P.length;}
    public static int prime(int i){return P[i];}
    private static void check(int[] a){
        if(a.length!=P.length) throw new IllegalArgumentException("Coordinate count");
        for(int i=0;i<P.length;i++) if(a[i]<0||a[i]>=P[i]) throw new IllegalArgumentException("Coordinate "+i);
    }
    private static void range(BigInteger x){
        if(x.signum()<0||x.compareTo(LIMIT)>=0) throw new ArithmeticException("Outside unsigned 96-bit range");
    }
    public static int[] digits(BigInteger x){
        range(x); int[] d=new int[P.length];
        for(int i=0;i<P.length;i++){var qr=x.divideAndRemainder(BigInteger.valueOf(P[i]));d[i]=qr[1].intValueExact();x=qr[0];}
        return d;
    }
    public static BigInteger value(int[] d){
        check(d); BigInteger x=BigInteger.ZERO;
        for(int i=P.length-1;i>=0;i--) x=x.multiply(BigInteger.valueOf(P[i])).add(BigInteger.valueOf(d[i]));
        range(x); return x;
    }
    public static int[] residues(BigInteger x){
        range(x); int[] r=new int[P.length];
        for(int i=0;i<P.length;i++) r[i]=x.mod(BigInteger.valueOf(P[i])).intValueExact();
        return r;
    }
    /** Garner triangular conversion, no BigInteger arithmetic in the kernel. */
    public static int[] garner(int[] r){
        check(r); int[] d=r.clone();
        for(int i=0;i<P.length;i++) for(int j=i+1;j<P.length;j++)
            d[j]=Math.floorMod((d[j]-d[i])*INV[i][j],P[j]);
        return d;
    }
    /** Mixed-radix Horner evaluation separately modulo each prime. */
    public static int[] toResidues(int[] d){
        check(d); int[] r=new int[P.length];
        for(int j=0;j<P.length;j++) for(int i=j;i>=0;i--) r[j]=(r[j]*P[i]+d[i])%P[j];
        return r;
    }
    /** Ring multiplication modulo the full primorial, including zero residues. */
    public static int[] multiply(int[] a,int[] b){
        check(a);check(b);int[] r=new int[P.length];
        for(int i=0;i<P.length;i++) r[i]=a[i]*b[i]%P[i];
        return r;
    }
    public static String dotted(int[] d){
        check(d);int i=d.length-1;while(i>0&&d[i]==0)i--;
        StringBuilder s=new StringBuilder();for(;i>=0;i--){if(s.length()>0)s.append('.');s.append(d[i]);}return s.toString();
    }
}
