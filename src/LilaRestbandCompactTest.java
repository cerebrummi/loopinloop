import java.math.BigInteger;
import java.util.Random;
public final class LilaRestbandCompactTest {
    public static void main(String[] args){
        LilaRestbandTest.main(args);
        int[] p={5,7,19,79,2147483647,(int)4294967291L};
        var random=new Random(2026);
        for(int k=0;k<1000;k++){
            BigInteger x=new BigInteger(66,random);
            long step=k<8?new long[]{0,4,5,7,79,2147483647L,4294967291L,4294967295L}[k]:random.nextLong(0,4294967296L);
            var b=new LilaRestbandCompact(p,step);
            b.initialize(LilaLong.parse(x.toString()),0,p.length);
            for(int j=0;j<100;j++){
                for(int i=0;i<p.length;i++){
                    if(b.remainder(i)!=x.mod(BigInteger.valueOf(Integer.toUnsignedLong(p[i]))).longValueExact())throw new AssertionError("Compact remainder mismatch");
                    b.advance(i);
                }
                x=x.add(BigInteger.valueOf(step));
            }
        }
        System.out.println("PASS: 600000 compact remainder checks");
    }
}
