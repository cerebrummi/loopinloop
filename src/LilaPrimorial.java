import java.math.BigInteger;
import java.util.Arrays;

/** Immutable mixed-radix address in the unsigned 96-bit domain. */
public final class LilaPrimorial implements Comparable<LilaPrimorial> {
    private static final int[] BASE = {6,5,7,11,13,17,19,23,29,31,37,41,43,47,53,59,61,67,71,73,79};
    private static final BigInteger LIMIT = BigInteger.ONE.shiftLeft(96);
    private final byte[] digits;
    private LilaPrimorial(byte[] digits) { this.digits = digits; }
    public static LilaPrimorial from(BigInteger n) {
        if(n.signum()<0 || n.compareTo(LIMIT)>=0) throw new ArithmeticException("Outside unsigned 96-bit range");
        byte[] d=new byte[BASE.length];
        for(int i=0;i<d.length;i++){
            var qr=n.divideAndRemainder(BigInteger.valueOf(BASE[i]));
            d[i]=qr[1].byteValueExact(); n=qr[0];
        }
        if(n.signum()!=0) throw new AssertionError("Insufficient radix capacity");
        return new LilaPrimorial(d);
    }
    public static LilaPrimorial from(LilaDecimal n){return from(n.value());}
    public static LilaPrimorial parse(String s){return from(new BigInteger(s));}
    public BigInteger value(){
        BigInteger n=BigInteger.ZERO;
        for(int i=digits.length-1;i>=0;i--) n=n.multiply(BigInteger.valueOf(BASE[i])).add(BigInteger.valueOf(digits[i]));
        return n;
    }
    public LilaDecimal decimal(){return LilaDecimal.from(value());}
    public int digit(int i){return digits[i];}
    public int digitCount(){return digits.length;}
    private static final LilaPrimorial MAX=from(LIMIT.subtract(BigInteger.ONE));
    public LilaPrimorial add(LilaPrimorial b){
        byte[] d=new byte[BASE.length]; int carry=0;
        for(int i=0;i<d.length;i++){
            int s=digits[i]+b.digits[i]+carry;
            d[i]=(byte)(s%BASE[i]); carry=s/BASE[i];
        }
        LilaPrimorial result=new LilaPrimorial(d);
        if(carry!=0 || result.compareTo(MAX)>0) throw new ArithmeticException("Overflow");
        return result;
    }
    public LilaPrimorial subtract(LilaPrimorial b){
        byte[] d=new byte[BASE.length]; int borrow=0;
        for(int i=0;i<d.length;i++){
            int s=digits[i]-b.digits[i]-borrow;
            borrow=s<0?1:0; d[i]=(byte)(s+borrow*BASE[i]);
        }
        if(borrow!=0) throw new ArithmeticException("Underflow");
        return new LilaPrimorial(d);
    }
    /** For wheel primes, ignore all digits above the corresponding radix. */
    public long mod(long p){
        if(p<=0) throw new ArithmeticException("Nonpositive modulus");
        int top=-1;
        if(p==2 || p==3 || p==6) top=0;
        else for(int i=1;i<BASE.length;i++) if(p==BASE[i]) {top=i;break;}
        if(top<0) return decimal().mod(p);
        long r=0;
        for(int i=top;i>=0;i--) r=(r*BASE[i]+digits[i])%p;
        return r;
    }
    public LilaPrimorial multiply(long b){return from(decimal().multiply(b));}
    public LilaPrimorial divide(long b){return from(decimal().divide(b));}
    @Override public int compareTo(LilaPrimorial b){
        for(int i=digits.length-1;i>=0;i--) if(digits[i]!=b.digits[i]) return Integer.compare(digits[i],b.digits[i]);
        return 0;
    }
    @Override public boolean equals(Object o){return o instanceof LilaPrimorial b && Arrays.equals(digits,b.digits);}
    @Override public int hashCode(){return Arrays.hashCode(digits);}
    @Override public String toString(){return value().toString();}
}
