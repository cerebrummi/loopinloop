import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import java.io.*;

public final class LilaNumberLabor {
    static final int N=8192;
    static final BigInteger LIMIT=BigInteger.ONE.shiftLeft(96);
    static final String[] TYPES={"BigInteger","LilaDecimal","LilaLazy"};
    static volatile Object sink;
    static BigInteger checked(BigInteger x){
        if(x.signum()<0||x.bitLength()>96)throw new ArithmeticException("range");
        return x;
    }
    static Object calc(int type,int op,Object a,Object b,long m,BigInteger q){
        return switch(type){
            case 0 -> {BigInteger x=(BigInteger)a,y=(BigInteger)b;yield switch(op){
                case 0 -> checked(x.add(y));case 1 -> checked(x.subtract(y));
                case 2 -> checked(x.multiply(q));case 3 -> checked(x.divide(q));
                case 4 -> x.sqrt().longValueExact();case 5 -> x.compareTo(y);
                case 6 -> x.mod(q).longValueExact();
                case 7 -> checked(x.add(q)).mod(q).longValueExact();
                default -> throw new AssertionError();};}
            case 1 -> {LilaDecimal x=(LilaDecimal)a,y=(LilaDecimal)b;yield switch(op){
                case 0 -> x.add(y);case 1 -> x.subtract(y);case 2 -> x.multiply(m);
                case 3 -> x.divide(m);case 4 -> x.sqrt();case 5 -> x.compareTo(y);
                case 6 -> x.mod(m);case 7 -> x.add(LilaDecimal.of(m)).mod(m);
                default -> throw new AssertionError();};}
            case 2 -> {LilaLazy x=(LilaLazy)a,y=(LilaLazy)b;yield switch(op){
                case 0 -> x.add(y);case 1 -> x.subtract(y);case 2 -> x.multiply(m);
                case 3 -> x.divide(m);case 4 -> x.sqrt();case 5 -> x.compareTo(y);
                case 6 -> x.mod(m);case 7 -> x.add(LilaLazy.of(m)).mod(m);
                default -> throw new AssertionError();};}
            default -> throw new AssertionError();
        };
    }
    static Object canonical(Object x){
        if(x instanceof LilaDecimal d)return d.value();
        if(x instanceof LilaLazy l)return l.value();
        return x;
    }
    static Object convert(int t,BigInteger x){return t==0?x:t==1?LilaDecimal.from(x):LilaLazy.from(x);}
    static void run(PrintWriter csv,int op,int bits,Random rng){
        Object[][] a=new Object[3][N],b=new Object[3][N],result=new Object[3][N];
        long[] m=new long[N];BigInteger[] q=new BigInteger[N];
        for(int i=0;i<N;i++){
            int w=op==2?48:95;
            BigInteger x=new BigInteger(w,rng),y=new BigInteger(w,rng);
            if(op==1&&x.compareTo(y)<0){BigInteger z=x;x=y;y=z;}
            if(op==6)x=i==0?BigInteger.ZERO:i==1?LIMIT.subtract(BigInteger.ONE):new BigInteger(96,rng);
            m[i]=(rng.nextLong()&(-1L >>> (64-bits)))|(1L<<(bits-1));
            q[i]=BigInteger.valueOf(m[i]);
            for(int t=0;t<3;t++){a[t][i]=convert(t,x);b[t][i]=convert(t,y);}
        }
        for(int i=0;i<N;i++){
            Object ref=canonical(calc(0,op,a[0][i],b[0][i],m[i],q[i]));
            for(int t=1;t<3;t++)if(!ref.equals(canonical(calc(t,op,a[t][i],b[t][i],m[i],q[i]))))throw new AssertionError("op="+op+" bits="+bits+" i="+i);
        }
        for(int trial=-4;trial<7;trial++)for(int k=0;k<3;k++){
            int t=Math.floorMod(k+trial,3);
            long start=System.nanoTime();
            for(int i=0;i<N;i++)result[t][i]=calc(t,op,a[t][i],b[t][i],m[i],q[i]);
            long elapsed=System.nanoTime()-start;
            sink=result[t];
            if(trial>=0)csv.printf(Locale.ROOT,"%d,%d,%s,%d,%d,%d%n",op,bits,TYPES[t],trial+1,N,elapsed);
        }
        csv.flush();if(csv.checkError())throw new UncheckedIOException(new IOException("CSV"));
    }
    public static void main(String[] args)throws Exception{
        int fork=Integer.parseInt(args[0]);
        Path out=Files.createTempDirectory(Files.createDirectories(Path.of("messungen")),"LilaNumberLabor-");
        Path status=out.resolve("Status.txt");Files.writeString(status,"RUNNING\n");
        try{
            Random rng=new Random(20261225L);
            try(PrintWriter csv=new PrintWriter(Files.newBufferedWriter(out.resolve("Vergleich.csv")))){
                csv.println("operation,bits,type,trial,operations,elapsed_ns");
                for(int op=0;op<8;op++)if(op!=6){run(csv,op,op==7?16:32,rng);System.out.println("PASS operation "+op);}
                for(int bits=1;bits<=63;bits++){run(csv,6,bits,rng);System.out.println("PASS modulo "+bits);}
            }
            Files.writeString(out.resolve("Bericht.txt"),"Fork "+fork+"; Java "+System.getProperty("java.version")+"; seed 20261225; single worker; 4 warmups, 7 rotated trials. Operations: 0 add, 1 subtract, 2 multiply, 3 divide, 4 sqrt, 5 compare, 6 modulo, 7 add then modulo. Preconstructed inputs; result arrays and boxing included; BigInteger range checked on arithmetic results. Valid operands only; multiplication uses 48-bit addresses and 32-bit multipliers. No retained heap measurement. Random addresses, not sieve workload.\n");
            Files.writeString(status,"PASS\n");
        }catch(Throwable e){Files.writeString(status,"FAIL: "+e+"\n");throw e;}
        System.out.println(out.toAbsolutePath());
    }
}
