import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import java.io.*;

public final class LilaLazyLabor {
    static final int N=16384;
    static final BigInteger MAX=BigInteger.ONE.shiftLeft(96).subtract(BigInteger.ONE);
    static volatile long sink;
    interface Op { LilaLazy run(); }
    static void check(BigInteger expected,Op op){
        boolean valid=expected.signum()>=0&&expected.compareTo(MAX)<=0;
        try{
            LilaLazy actual=op.run();
            if(!valid||!actual.value().equals(expected))throw new AssertionError("Arithmetic mismatch");
        }catch(ArithmeticException e){if(valid)throw new AssertionError("Unexpected overflow",e);}
    }
    static void arithmetic(BigInteger a,BigInteger b,long m){
        LilaLazy x=LilaLazy.from(a),y=LilaLazy.from(b);
        check(a.add(b),()->x.add(y));check(a.subtract(b),()->x.subtract(y));
        check(a.multiply(BigInteger.valueOf(m)),()->x.multiply(m));
        check(a.divide(BigInteger.valueOf(m)),()->x.divide(m));
        if(x.sqrt()!=a.sqrt().longValueExact()||Integer.signum(x.compareTo(y))!=Integer.signum(a.compareTo(b)))throw new AssertionError("sqrt/order");
        if(!LilaLazy.parse(x.toString()).equals(x))throw new AssertionError("parse");
    }
    static long bench(int method,LilaLazy[] x,BigInteger[] a,long[] p,BigInteger[] q){
        long sum=0;
        for(int i=0;i<x.length;i++){
            long r=switch(method){
                case 0 -> x[i].mod(p[i]);
                case 1 -> x[i].modReference(p[i]);
                case 2 -> a[i].mod(q[i]).longValueExact();
                default -> throw new AssertionError();
            };
            sum=31*sum+r;
        }
        sink=sum;return sum;
    }
    public static void main(String[] args)throws Exception{
        Path out=Files.createTempDirectory(Files.createDirectories(Path.of("messungen")),"LilaLazyLabor-");
        Path status=out.resolve("Status.txt");Files.writeString(status,"RUNNING\n");
        try{
            Random rng=new Random(20261225L);
            BigInteger[] edge={BigInteger.ZERO,BigInteger.ONE,BigInteger.ONE.shiftLeft(32).subtract(BigInteger.ONE),BigInteger.ONE.shiftLeft(32),BigInteger.ONE.shiftLeft(64),MAX};
            for(BigInteger a:edge)for(BigInteger b:edge)for(long m:new long[]{1,2,Long.MAX_VALUE})arithmetic(a,b,m);
            for(int i=0;i<100000;i++)arithmetic(new BigInteger(i%2==0?96:48,rng),new BigInteger(i%2==0?96:48,rng),1+rng.nextInt(Integer.MAX_VALUE));
            LilaLazy[] x=new LilaLazy[N];BigInteger[] a=new BigInteger[N];
            for(int i=0;i<N;i++){a[i]=i<edge.length?edge[i]:new BigInteger(96,rng);x[i]=LilaLazy.from(a[i]);}
            String[] names={"Adaptive","Reference","BigInteger"};
            try(PrintWriter csv=new PrintWriter(Files.newBufferedWriter(out.resolve("Vergleich.csv")))){
                csv.println("bits,method,trial,operations,elapsed_ns,checksum");
                for(int bits:new int[]{16,32,33,40,48,49,56,63}){
                    long[] p=new long[N];BigInteger[] q=new BigInteger[N];
                    for(int i=0;i<N;i++){
                        p[i]=(rng.nextLong()&(-1L >>> (64-bits)))|(1L<<(bits-1));
                        q[i]=BigInteger.valueOf(p[i]);
                        long ref=a[i].mod(q[i]).longValueExact();
                        if(x[i].mod(p[i])!=ref||x[i].modReference(p[i])!=ref)throw new AssertionError("mod "+bits);
                    }
                    long ref=bench(2,x,a,p,q);
                    for(int t=-4;t<7;t++)for(int k=0;k<3;k++){
                        int m=Math.floorMod(k+t,3);long start=System.nanoTime(),sum=bench(m,x,a,p,q),ns=System.nanoTime()-start;
                        if(sum!=ref)throw new AssertionError("checksum");
                        if(t>=0)csv.printf(Locale.ROOT,"%d,%s,%d,%d,%d,%d%n",bits,names[m],t+1,N,ns,sum);
                    }
                    System.out.println("PASS "+bits+" bits");
                }
                csv.flush();if(csv.checkError())throw new IOException("CSV");
            }
            Files.writeString(out.resolve("Bericht.txt"),"PASS: 100108 arithmetic cases; 131072 modulus cases per implementation. Single worker, 4 warmups, 7 rotated trials, preconstructed operands including BigInteger, seed 20261225. Random full-range addresses, not sieve workload. Java "+System.getProperty("java.version")+"\n");
            Files.writeString(status,"PASS\n");
        }catch(Throwable e){Files.writeString(status,"FAIL: "+e+"\n");throw e;}
        System.out.println(out.toAbsolutePath());
    }
}
