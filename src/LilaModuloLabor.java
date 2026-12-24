import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;

public final class LilaModuloLabor {
    static final int N=4096, Q=64, D=LilaLatisses.size();
    static volatile long sink;
    static final class Board {
        final long q;
        final long[] weights=new long[D];
        final long[][] products=new long[D][];
        Board(long q){
            if(q<=0||q>=(1L<<48))throw new IllegalArgumentException("modulus");
            this.q=q;long w=1%q;
            for(int i=0;i<D;i++){
                weights[i]=w;int p=LilaLatisses.prime(i);
                products[i]=new long[p];
                for(int d=0;d<p;d++)products[i][d]=w*d;
                w=w*p%q;
            }
        }
        long horner(int[] d){long r=0;for(int i=D-1;i>=0;i--)r=(r*LilaLatisses.prime(i)+d[i])%q;return r;}
        long weights(int[] d){long r=0;for(int i=0;i<D;i++)r+=weights[i]*d[i];return r%q;}
        long table(int[] d){long r=0;for(int i=0;i<D;i++)r+=products[i][d[i]];return r%q;}
    }
    static long native16(LilaDecimal x,long q){
        long r=0;
        for(int s=48;s>=0;s-=16)r=Long.remainderUnsigned((r<<16)|((x.high()>>>s)&65535),q);
        for(int s=16;s>=0;s-=16)r=Long.remainderUnsigned((r<<16)|((x.low()>>>s)&65535),q);
        return r;
    }
    static long calc(int m,LilaDecimal x,int[] d,Board b){
        return switch(m){case 0->x.mod(b.q);case 1->native16(x,b.q);case 2->b.horner(d);case 3->b.weights(d);default->b.table(d);};
    }
    public static void main(String[] args)throws Exception{
        Random rng=new Random(20261224);
        LilaDecimal[] x=new LilaDecimal[N];int[][] d=new int[N][];
        for(int i=0;i<N;i++){BigInteger n=i==0?BigInteger.ZERO:i==1?LilaLatisses.LIMIT.subtract(BigInteger.ONE):new BigInteger(96,rng);x[i]=LilaDecimal.from(n);d[i]=LilaLatisses.digits(n);}
        String[] names={"Decimal","Native16","PrimorialHorner","ModuloWeights","ModuloBoard"};
        StringBuilder csv=new StringBuilder("bits,method,trial,operations,elapsed_ns,checksum\n"), report=new StringBuilder();
        for(int bits:new int[]{16,32,48}){
            Board[] boards=new Board[Q];long start=System.nanoTime();
            for(int j=0;j<Q;j++)boards[j]=new Board(BigInteger.probablePrime(bits,rng).longValueExact());
            long init=System.nanoTime()-start;
            for(int i=0;i<N;i++)for(Board b:boards){
                long expected=x[i].value().mod(BigInteger.valueOf(b.q)).longValueExact();
                for(int m=0;m<names.length;m++)if(calc(m,x[i],d[i],b)!=expected)throw new AssertionError(names[m]+" "+bits+" "+i);
            }
            report.append("PASS "+bits+" bits; board generation ns: "+init+"\n");
            for(int t=-4;t<7;t++)for(int k=0;k<names.length;k++){
                int m=Math.floorMod(k+t,names.length);long sum=0;start=System.nanoTime();
                for(int i=0;i<N;i++)for(Board b:boards)sum+=calc(m,x[i],d[i],b);
                long elapsed=System.nanoTime()-start;sink=sum;
                if(t>=0){csv.append(bits+","+names[m]+","+(t+1)+","+(N*Q)+","+elapsed+","+sum+"\n");System.out.println(bits+" "+names[m]+" "+elapsed/1e6+" ms");}
            }
        }
        int digits=0;for(int i=0;i<D;i++)digits+=LilaLatisses.prime(i);
        report.append("Weight payload per modulus: "+8*D+" bytes\nProduct payload per modulus: "+8*digits+" bytes\n");
        report.append("Single worker, 4 warmups, 7 rotated trials, 4096 addresses, 64 probable primes per bit group, seed 20261224. Preconverted inputs; excludes board generation and conversion. Checksums wrap modulo 2^64. Java "+System.getProperty("java.version")+"\n");
        Path out=Files.createTempDirectory(Path.of("messungen"),"LilaModuloLabor-");
        Files.writeString(out.resolve("Vergleich.csv"),csv);Files.writeString(out.resolve("Bericht.txt"),report);
        System.out.println("PASS "+out.toAbsolutePath());
    }
}
