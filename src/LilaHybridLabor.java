import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import java.io.*;

public final class LilaHybridLabor {
    static final int N=100000;
    static final String[] OPS={"add","subtract","multiply","divide","mod79","mod48","advance"};
    static volatile long sink;
    static LilaDecimal[] a=new LilaDecimal[N],b=new LilaDecimal[N];
    static LilaHybrid[] h=new LilaHybrid[N],k=new LilaHybrid[N];
    static final LilaDecimal STEP=LilaDecimal.of(99999996);
    static final LilaHybrid HSTEP=LilaHybrid.from(STEP);
    static final long Q=281474976710597L;
    static long run(int op,boolean hybrid,boolean verify){
        long sum=0;
        LilaDecimal d=a[0]; LilaHybrid z=h[0];
        for(int i=0;i<N;i++){
            LilaDecimal out=null; long v=0;
            if(hybrid){
                switch(op){
                    case 0 -> out=h[i].add(k[i]).decimal();
                    case 1 -> out=h[i].subtract(k[i]).decimal();
                    case 2 -> out=h[i].multiply(k[i]).decimal();
                    case 3 -> out=h[i].divide(79).decimal();
                    case 4 -> v=h[i].mod(79);
                    case 5 -> v=h[i].mod(Q);
                    case 6 -> {z=z.add(HSTEP);out=z.decimal();}
                }
            }else{
                switch(op){
                    case 0 -> out=a[i].add(b[i]);
                    case 1 -> out=a[i].subtract(b[i]);
                    case 2 -> out=a[i].multiply(b[i].longValueExact());
                    case 3 -> out=a[i].divide(79);
                    case 4 -> v=a[i].mod(79);
                    case 5 -> v=a[i].mod(Q);
                    case 6 -> {d=d.add(STEP);out=d;}
                }
            }
            if(verify){
                BigInteger x=a[i].value(),y=b[i].value();
                BigInteger expected=switch(op){
                    case 0 -> x.add(y);case 1 -> x.subtract(y);case 2 -> x.multiply(y);
                    case 3 -> x.divide(BigInteger.valueOf(79));
                    case 4 -> x.mod(BigInteger.valueOf(79));case 5 -> x.mod(BigInteger.valueOf(Q));
                    case 6 -> a[0].value().add(STEP.value().multiply(BigInteger.valueOf(i+1)));
                    default -> throw new AssertionError();
                };
                if(!expected.equals(out==null?BigInteger.valueOf(v):out.value()))throw new AssertionError("Mismatch "+op+" "+i);
            }
            sum=31*sum+(out==null?v:out.high()^Integer.toUnsignedLong(out.low()));
        }
        sink=sum;return sum;
    }
    public static void main(String[] args)throws Exception{
        Path dir=Files.createTempDirectory(Files.createDirectories(Path.of("messungen")),"LilaHybridLabor-");
        Path status=dir.resolve("Status.txt");
        Files.writeString(status,"RUNNING\n");
        try{
            Random rng=new Random(20261225L);
            for(int i=0;i<N;i++){
                a[i]=LilaDecimal.from(new BigInteger(48,rng).setBit(47));
                b[i]=LilaDecimal.from(new BigInteger(47,rng));
                h[i]=LilaHybrid.from(a[i]);k[i]=LilaHybrid.from(b[i]);
            }
            try(PrintWriter w=new PrintWriter(Files.newBufferedWriter(dir.resolve("Vergleich.csv")))){
                w.println("operation,method,trial,operations,elapsed_ns,checksum");
                for(int op=0;op<OPS.length;op++){
                    long ref=run(op,false,true);
                    if(run(op,true,true)!=ref)throw new AssertionError("Checksum");
                    for(int t=-3;t<7;t++)for(int j=0;j<2;j++){
                        boolean hybrid=((j+t)&1)!=0;
                        long start=System.nanoTime();long result=run(op,hybrid,false);long ns=System.nanoTime()-start;
                        if(result!=ref)throw new AssertionError("Checksum");
                        if(t>=0)w.printf(Locale.ROOT,"%s,%s,%d,%d,%d,%d%n",OPS[op],hybrid?"Hybrid":"Decimal",t+1,N,ns,result);
                    }
                    w.flush();if(w.checkError())throw new IOException("CSV write failed");
                    System.out.println("PASS "+OPS[op]);
                }
            }
            Files.writeString(dir.resolve("Bericht.txt"),"Java "+System.getProperty("java.version")+" | "+System.getProperty("os.name")+"\nSingle worker; seed 20261225; 100000 operations per trial; 3 warmups; 7 rotated trials. Preconstructed operands; 48-bit by 47-bit inputs; exact arithmetic; allocation included. No retained heap measurement.\n");
            Files.writeString(status,"PASS\n");
        }catch(Throwable e){Files.writeString(status,"FAIL: "+e+"\n");throw e;}
        System.out.println(dir);
    }
}
