import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import java.io.*;

public final class LilaPartnerLabor {
    static final int N=256, W=64;
    static final long STEP=30030;
    static final String[] METHODS={"Decimal","Native16","PrimorialWeights","RemainderBand"};
    static volatile long sink;
    static LilaDecimal[] starts=new LilaDecimal[N];
    static long[] primes=new long[W];
    static long run(int method,int count,int windows,long[] oracle,boolean verify){
        long[][] weights=null;
        if(method==2){
            weights=new long[count][LilaLatisses.size()];
            for(int j=0;j<count;j++){
                long w=1;
                for(int d=0;d<weights[j].length;d++){
                    weights[j][d]=w;w=w*LilaLatisses.prime(d)%primes[j];
                }
            }
        }
        long[] rest=new long[count],delta=new long[count];
        if(method==3)for(int j=0;j<count;j++)delta[j]=STEP%primes[j];
        long sum=0;int index=0;
        for(LilaDecimal first:starts){
            LilaDecimal x=first;
            if(method==3)for(int j=0;j<count;j++)rest[j]=LilaModuloLabor.native16(x,primes[j]);
            for(int t=0;t<windows;t++){
                int[] digits=method==2?LilaLatisses.digits(x.value()):null;
                for(int j=0;j<count;j++){
                    long q=primes[j],r;
                    switch(method){
                        case 0 -> r=x.mod(q);
                        case 1 -> r=LilaModuloLabor.native16(x,q);
                        case 2 -> {long s=0;for(int d=0;d<digits.length;d++)s+=digits[d]*weights[j][d];r=s%q;}
                        case 3 -> {r=rest[j];long next=r+delta[j];rest[j]=next>=q?next-q:next;}
                        default -> throw new AssertionError();
                    }
                    if(verify&&r!=oracle[index])throw new AssertionError(METHODS[method]+" "+index);
                    index++;sum=31*sum+r;
                }
                if(method!=3&&t+1<windows)x=x.add(LilaDecimal.of(STEP));
            }
        }
        sink=sum;return sum;
    }
    static long[] oracle(int count,int windows){
        long[] a=new long[N*count*windows];int i=0;
        for(LilaDecimal first:starts){
            BigInteger x=first.value();
            for(int t=0;t<windows;t++){
                for(int j=0;j<count;j++)a[i++]=x.mod(BigInteger.valueOf(primes[j])).longValueExact();
                x=x.add(BigInteger.valueOf(STEP));
            }
        }
        return a;
    }
    public static void main(String[] args)throws Exception{
        Path out=Files.createTempDirectory(Files.createDirectories(Path.of("messungen")),"LilaPartnerLabor-");
        Path status=out.resolve("Status.txt");Files.writeString(status,"RUNNING\n");
        try{
            Random rng=new Random(20261225L);
            BigInteger wheel=BigInteger.valueOf(STEP),max=BigInteger.ONE.shiftLeft(96).subtract(BigInteger.ONE);
            for(int i=0;i<N;i++){
                BigInteger x=i==0?max.subtract(BigInteger.valueOf(STEP*64)):new BigInteger(96,rng).mod(max.subtract(BigInteger.valueOf(STEP*65)));
                while(!x.gcd(wheel).equals(BigInteger.ONE)||!x.add(BigInteger.TWO).gcd(wheel).equals(BigInteger.ONE))x=x.subtract(BigInteger.ONE);
                starts[i]=LilaDecimal.from(x);
            }
            StringBuilder report=new StringBuilder("Java "+System.getProperty("java.version")+" | "+System.getProperty("os.name")+"\n256 twin-admissible starts modulo 30030; stride 30030; 96-bit addresses; seed 20261225. Single worker. Preparation and conversion included; input generation and oracle excluded. RemainderBand is a new long-based prototype, not LilaRestbandCompact. No full sieve or retained heap measurement.\n");
            try(PrintWriter csv=new PrintWriter(Files.newBufferedWriter(out.resolve("Vergleich.csv")))){
                csv.println("bits,divisors,windows,method,trial,operations,elapsed_ns,checksum");
                for(int bits:new int[]{16,32,48}){
                    for(int j=0;j<W;j++)primes[j]=BigInteger.probablePrime(bits,rng).longValueExact();
                    for(int count:new int[]{1,8,64})for(int windows:new int[]{1,8,64}){
                        long[] expected=oracle(count,windows);
                        long ref=run(0,count,windows,expected,true);
                        for(int m=1;m<METHODS.length;m++)if(run(m,count,windows,expected,true)!=ref)throw new AssertionError("checksum");
                        for(int t=-3;t<7;t++)for(int k=0;k<METHODS.length;k++){
                            int m=Math.floorMod(k+t,METHODS.length);
                            long start=System.nanoTime(),sum=run(m,count,windows,null,false),ns=System.nanoTime()-start;
                            if(sum!=ref)throw new AssertionError("checksum");
                            if(t>=0)csv.printf(Locale.ROOT,"%d,%d,%d,%s,%d,%d,%d,%d%n",bits,count,windows,METHODS[m],t+1,expected.length,ns,sum);
                        }
                        csv.flush();if(csv.checkError())throw new IOException("CSV");
                        System.out.println("PASS "+bits+" bits / "+count+" divisors / "+windows+" windows");
                    }
                }
            }
            Files.writeString(out.resolve("Bericht.txt"),report);
            Files.writeString(status,"PASS\n");
        }catch(Throwable e){Files.writeString(status,"FAIL: "+e+"\n");throw e;}
        System.out.println(out.toAbsolutePath());
    }
}
