import java.math.BigInteger;
import java.util.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;

public final class LilaLatissesLabor {
    static final int N=100000;
    static volatile long sink;
    static void require(boolean b){if(!b)throw new AssertionError("Mismatch");}
    static void test(BigInteger x){
        int[] d=LilaLatisses.digits(x),r=LilaLatisses.residues(x);
        require(Arrays.equals(d,LilaLatisses.garner(r)));
        require(Arrays.equals(r,LilaLatisses.toResidues(d)));
        require(x.equals(LilaLatisses.value(d)));
    }
    public static void main(String[] args)throws Exception{
        Random random=new Random(20261224);
        test(BigInteger.ZERO);test(LilaLatisses.LIMIT.subtract(BigInteger.ONE));
        BigInteger p=BigInteger.ONE;
        for(int i=0;i<LilaLatisses.size();i++){
            p=p.multiply(BigInteger.valueOf(LilaLatisses.prime(i)));
            for(int k=-1;k<=1;k++){BigInteger x=p.add(BigInteger.valueOf(k));if(x.compareTo(LilaLatisses.LIMIT)<0)test(x);}
        }
        require(LilaLatisses.dotted(LilaLatisses.digits(BigInteger.valueOf(419))).equals("1.6.4.2.1"));
        BigInteger[] x=new BigInteger[N];int[][] d=new int[N][],r=new int[N][];
        BigInteger modulus=p;
        for(int i=0;i<N;i++){
            x[i]=new BigInteger(96,random);test(x[i]);d[i]=LilaLatisses.digits(x[i]);r[i]=LilaLatisses.residues(x[i]);
            BigInteger y=new BigInteger(96,random);
            int[] product=LilaLatisses.multiply(r[i],LilaLatisses.residues(y));
            BigInteger expected=x[i].multiply(y).mod(modulus);
            for(int j=0;j<product.length;j++)require(product[j]==expected.mod(BigInteger.valueOf(LilaLatisses.prime(j))).intValueExact());
        }
        System.out.println("PASS: "+N+" random conversion and multiplication cases plus boundaries");
        Path out=Files.createTempDirectory(Path.of("messungen"),"LilaLatissesLabor-");
        StringBuilder csv=new StringBuilder("method,trial,operations,elapsed_ns,checksum\n");
        String[] methods={"Garner","Horner","BigIntegerToDigits","BigIntegerToResidues"};
        for(int trial=0;trial<=5;trial++)for(int k=0;k<methods.length;k++){
            int m=(k+trial)%methods.length;long sum=0,start=System.nanoTime();
            for(int i=0;i<N;i++){
                int[] z=switch(m){case 0->LilaLatisses.garner(r[i]);case 1->LilaLatisses.toResidues(d[i]);case 2->LilaLatisses.digits(x[i]);default->LilaLatisses.residues(x[i]);};
                for(int v:z)sum+=v;
            }
            long elapsed=System.nanoTime()-start;sink=sum;
            if(trial>0){csv.append(methods[m]+","+trial+","+N+","+elapsed+","+sum+"\n");System.out.printf(Locale.ROOT,"%s trial %d: %.3f ms%n",methods[m],trial,elapsed/1e6);}
        }
        Files.writeString(out.resolve("Vergleich.csv"),csv,StandardCharsets.UTF_8);
        Files.writeString(out.resolve("Bericht.txt"),"Java "+System.getProperty("java.version")+" | "+System.getProperty("os.name")+"\nSingle worker; seed 20261224; 100000 addresses; one warmup, five rotated trials. PASS\n");
        System.out.println(out.toAbsolutePath());
    }
}
