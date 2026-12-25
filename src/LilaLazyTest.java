import java.math.BigInteger;
import java.util.Random;
import java.nio.file.*;

public final class LilaLazyTest {
    public static void main(String[] args) throws Exception {
        Path dir=Files.createTempDirectory(Files.createDirectories(Path.of("messungen")), "LilaLazyTest-");
        Path status=dir.resolve("Status.txt");
        Files.writeString(status,"RUNNING\n");
        try {
            Random rng=new Random(20261225L);
            long[] moduli={1,2,3,79,(1L<<32)-1,1L<<32,(1L<<32)+1,(1L<<48)-1,1L<<48,(1L<<48)+1,Long.MAX_VALUE};
            BigInteger max=BigInteger.ONE.shiftLeft(96).subtract(BigInteger.ONE);
            long checks=0;
            for(int i=0;i<100000;i++){
                BigInteger n=i==0?BigInteger.ZERO:i==1?max:new BigInteger(96,rng);
                LilaLazy x=LilaLazy.from(n);
                if(!x.value().equals(n))throw new AssertionError("round trip");
                for(long p:moduli){
                    if(x.mod(p)!=n.mod(BigInteger.valueOf(p)).longValueExact())throw new AssertionError("mod "+p);
                    checks++;
                }
                long p=1+(rng.nextLong()&0x3fffffffffffffffL);
                if(x.mod(p)!=n.mod(BigInteger.valueOf(p)).longValueExact())throw new AssertionError("random mod");
                checks++;
            }
            for(long p:new long[]{0,-1,Long.MIN_VALUE}){
                try{LilaLazy.MAX.mod(p);throw new AssertionError("invalid modulus accepted");}
                catch(ArithmeticException expected){}
            }
            String report="PASS: "+checks+" remainder checks; 100000 round trips; invalid moduli rejected. Java "+System.getProperty("java.version")+"\n";
            Files.writeString(dir.resolve("Bericht.txt"),report);
            Files.writeString(status,"PASS\n");
            System.out.print(report);
        }catch(Throwable e){Files.writeString(status,"FAIL: "+e+"\n");throw e;}
    }
}
