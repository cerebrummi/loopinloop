import java.math.BigInteger;
import java.util.Random;
public final class LilaRestbandTest {
    public static void main(String[] args){
        int[] p={5,7,19,79,2147483647,(int)4294967291L};
        var random=new Random(2026);
        for(int k=0;k<1000;k++){
            BigInteger x=new BigInteger(66,random);
            long step=random.nextLong(1,1000000000);
            var b=new LilaRestband(p);
            b.initialize(LilaLong.parse(x.toString()),step,0,p.length);
            for(int j=0;j<100;j++){
                for(int i=0;i<p.length;i++){
                    long expected=x.mod(BigInteger.valueOf(Integer.toUnsignedLong(p[i]))).longValueExact();
                    if(b.remainder(i)!=expected)throw new AssertionError("Remainder mismatch");
                    b.advance(i);
                }
                x=x.add(BigInteger.valueOf(step));
            }
        }
        System.out.println("PASS: 600000 remainder checks including unsigned boundaries");
    }
}
