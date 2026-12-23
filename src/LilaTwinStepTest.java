import java.math.BigInteger;
import java.nio.file.*;
public final class LilaTwinStepTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args)throws Exception{
        var w=LilaTwinGap.open(Path.of("Silo","TwinGap","LilaTwinGap-19-v1.bin"));
        Path path=Path.of("Silo","TwinStep","LilaTwinStep-19-79-v1.bin");
        var t=LilaTwinStep.open(path,w);
        BigInteger base=new BigInteger("10000000000000000000");
        BigInteger period=BigInteger.valueOf(LilaTwinGap.PERIOD);
        BigInteger x=base.divide(period).multiply(period).add(BigInteger.valueOf(w.residue(0)));
        int[] r=t.registers(LilaDecimal.from(x));
        int live=0;
        for(int i=0;i<w.size();i++){
            boolean expected=true;
            for(int j=0;j<t.size();j++){
                int p=t.prime(j),v=x.mod(BigInteger.valueOf(p)).intValue();
                check(r[j]==v);check(t.delta(w.gap(i),j)==w.gap(i)%p);
                expected&=v!=0&&v!=p-2;
                check(t.survives(r,p)==expected);
            }
            if(expected)live++;
            t.advance(r,w.gap(i));x=x.add(BigInteger.valueOf(w.gap(i)));
        }
        check(java.util.Arrays.equals(r,t.registers(LilaDecimal.from(x))));
        Path tmp=Files.createTempFile("twinstep-test-",".bin");
        try{
            t.save(tmp);LilaTwinStep.load(tmp,w);
            byte[] b=Files.readAllBytes(tmp);b[b.length-1]^=1;Files.write(tmp,b);
            try{LilaTwinStep.load(tmp,w);throw new AssertionError("Corruption accepted");}catch(java.io.IOException expected){}
        }finally{Files.deleteIfExists(tmp);}
        System.out.println("PASS: all cyclic twin transitions, prefix masks and corruption test");
        System.out.println("Candidates through 79: "+live+"; bytes: "+Files.size(path));
    }
}
