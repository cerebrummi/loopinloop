import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import java.io.*;

public final class LilaWideModuloLabor {
    static final int N=4096, Q=16;
    static final int[] WIDTHS={1,2,3,4,8};
    static volatile long sink;
    // Both arguments are in [0,p); their unsigned sum is below 2^64.
    static long addMod(long a,long b,long p){
        long s=a+b;
        return Long.compareUnsigned(s,p)>=0?s-p:s;
    }
    static final class Board {
        final long p;
        final int width;
        final long[] table;
        Board(long p,int width){
            this.p=p;this.width=width;
            table=new long[1<<(width-1)];
            long two64=Long.remainderUnsigned(-1L,p);
            two64=addMod(two64,1%p,p);
            for(int j=1;j<table.length;j++)table[j]=addMod(table[j-1],two64,p);
        }
        long mod(LilaLazy x){
            long r=0;
            for(int end=96;end>0;){
                int k=Math.min(width,end),shift=end-k;
                long bits;
                if(shift>=32)bits=x.high() >>> (shift-32);
                else{
                    bits=Integer.toUnsignedLong(x.low()) >>> shift;
                    if(end>32)bits|=x.high() << (32-shift);
                }
                bits&=(1L<<k)-1;
                int top=(int)(r >>> (64-k));
                long low=(r<<k)|bits;
                r=addMod(Long.remainderUnsigned(low,p),table[top],p);
                end=shift;
            }
            return r;
        }
    }
    static long run(int method,LilaLazy[] x,BigInteger[] a,long[] p,BigInteger[] q,int reuse,boolean verify){
        long sum=0;
        for(int j=0;j<p.length;j++){
            for(int start=0;start<x.length;start+=reuse){
                Board b=method>=2?new Board(p[j],WIDTHS[method-2]):null;
                for(int i=start;i<Math.min(start+reuse,x.length);i++){
                    long r=method==0?x[i].mod(p[j]):method==1?a[i].mod(q[j]).longValueExact():b.mod(x[i]);
                    if(verify&&r!=a[i].mod(q[j]).longValueExact())throw new AssertionError("method "+method+" index "+i);
                    sum=31*sum+r;
                }
            }
        }
        sink=sum;return sum;
    }
    public static void main(String[] args)throws Exception{
        Path out=Files.createTempDirectory(Files.createDirectories(Path.of("messungen")),"LilaWideModuloLabor-");
        Path status=out.resolve("Status.txt");Files.writeString(status,"RUNNING\n");
        try{
            Random rng=new Random(20261225L);
            LilaLazy[] x=new LilaLazy[N];BigInteger[] a=new BigInteger[N];
            for(int i=0;i<N;i++){a[i]=i==0?BigInteger.ZERO:i==1?BigInteger.ONE.shiftLeft(96).subtract(BigInteger.ONE):new BigInteger(96,rng);x[i]=LilaLazy.from(a[i]);}
            String[] names={"Adaptive","BigInteger","Board1","Board2","Board3","Board4","Board8"};
            try(PrintWriter csv=new PrintWriter(Files.newBufferedWriter(out.resolve("Vergleich.csv")))){
                csv.println("bits,reuse,method,trial,operations,elapsed_ns,checksum");
                for(int bits:new int[]{49,56,63}){
                    long[] p=new long[Q];BigInteger[] q=new BigInteger[Q];
                    for(int j=0;j<Q;j++){
                        p[j]=j==0?1L<<(bits-1):j==1?(-1L >>> (64-bits)):(rng.nextLong()&(-1L >>> (64-bits)))|(1L<<(bits-1));
                        q[j]=BigInteger.valueOf(p[j]);
                    }
                    for(int reuse:new int[]{1,16,256,4096}){
                        long ref=run(1,x,a,p,q,reuse,true);
                        for(int m=0;m<names.length;m++)if(run(m,x,a,p,q,reuse,true)!=ref)throw new AssertionError("checksum");
                        for(int t=-3;t<7;t++)for(int k=0;k<names.length;k++){
                            int m=Math.floorMod(k+t,names.length);
                            long start=System.nanoTime(),sum=run(m,x,a,p,q,reuse,false),ns=System.nanoTime()-start;
                            if(sum!=ref)throw new AssertionError("checksum");
                            if(t>=0)csv.printf(Locale.ROOT,"%d,%d,%s,%d,%d,%d,%d%n",bits,reuse,names[m],t+1,N*Q,ns,sum);
                        }
                        csv.flush();if(csv.checkError())throw new IOException("CSV");
                        System.out.println("PASS "+bits+" bits / reuse "+reuse);
                    }
                }
            }
            Files.writeString(out.resolve("Bericht.txt"),"Single worker; 4096 unsigned 96-bit addresses; 16 positive divisors per bit group; seed 20261225; 3 warmups and 7 rotated trials. Board construction included for every reuse group. BigInteger operands preconstructed. Table payload for widths 1,2,3,4,8: 8,16,32,64,1024 bytes. No retained heap measurement. Java "+System.getProperty("java.version")+"\n");
            Files.writeString(status,"PASS\n");
        }catch(Throwable e){Files.writeString(status,"FAIL: "+e+"\n");throw e;}
        System.out.println(out.toAbsolutePath());
    }
}
