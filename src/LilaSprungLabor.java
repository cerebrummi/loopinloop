import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public final class LilaSprungLabor {
    static final int[] P={2,3,5,7,11,13,17,19,23,29,31,37,41,43,47,53,59,61,67,71,73,79};
    static final int N=65536;
    static final BigInteger PERIOD=primorial(79), LIMIT=BigInteger.ONE.shiftLeft(96);
    static volatile long sink;
    static BigInteger primorial(int p){BigInteger x=BigInteger.ONE;for(int q:P)if(q<=p)x=x.multiply(BigInteger.valueOf(q));return x;}
    record Result(long nanos,long checksum){}
    static long mask(BigInteger x){long m=0;for(int i=0;i<P.length;i++)if(x.mod(BigInteger.valueOf(P[i])).signum()==0)m|=1L<<i;return m;}
    static Result run(ExecutorService pool,int threads,String method,BigInteger step,int prime,int n) throws Exception {
        var ready=new CountDownLatch(threads);var start=new CountDownLatch(1);
        var jobs=new ArrayList<Future<Long>>();
        for(int t=0;t<threads;t++){
            final int from=n*t/threads,to=n*(t+1)/threads;
            jobs.add(pool.submit(()->{
                BigInteger initial=BigInteger.valueOf(1001).add(step.multiply(BigInteger.valueOf(from)));
                boolean absolute=!method.equals("ResidueCyclic")&&!method.equals("BigIntegerCyclic");
                LilaDecimal d=absolute?LilaDecimal.from(initial):null;
                LilaDecimal delta=absolute?LilaDecimal.from(step):null;
                LilaPrimorial p=method.equals("Primorial")?LilaPrimorial.from(d):null;
                LilaPrimorial pd=method.equals("Primorial")?LilaPrimorial.from(delta):null;
                LilaResidue r=new LilaResidue(LilaDecimal.from(initial.mod(PERIOD).mod(LIMIT)));
                // For cyclic starts outside 96 bits, construct the state by advancing from 1001.
                if(!absolute){r=new LilaResidue(LilaDecimal.of(1001));var jump=prime==0?LilaResidue.prepare(1):LilaResidue.primorialStep(prime);for(int i=0;i<from;i++)r.advance(jump);}
                var jump=prime==0?LilaResidue.prepare(1):LilaResidue.primorialStep(prime);
                BigInteger b=initial;
                ready.countDown();start.await();
                long sum=0;
                for(int j=from;j<to;j++){
                    long m=0;
                    switch(method){
                        case "Decimal" -> {for(int i=0;i<P.length;i++)if(d.mod(P[i])==0)m|=1L<<i;if(j+1<to)d=d.add(delta);}
                        case "Primorial" -> {for(int i=0;i<P.length;i++)if(p.mod(P[i])==0)m|=1L<<i;if(j+1<to)p=p.add(pd);}
                        case "Hybrid" -> {m=r.hitMask();if(j+1<to){r.advance(jump);d=d.add(delta);}}
                        case "Residue", "ResidueCyclic" -> {m=r.hitMask();r.advance(jump);}
                        case "BigInteger", "BigIntegerCyclic" -> {m=mask(b);b=b.add(step);}
                        default -> throw new AssertionError(method);
                    }
                    sum+=m;
                }
                return sum;
            }));
        }
        // Avoid hanging indefinitely if worker initialization fails.
        if(!ready.await(60,TimeUnit.SECONDS)){start.countDown();for(var f:jobs)if(f.isDone())f.get();throw new IllegalStateException("Worker initialization timeout");}
        long begin=System.nanoTime();start.countDown();long sum=0;
        for(var f:jobs)sum+=f.get();long ns=System.nanoTime()-begin;sink=sum;return new Result(ns,sum);
    }
    public static void main(String[] args)throws Exception{
        int max=args.length==0?17:Integer.parseInt(args[0]);if(max<1||max>256)throw new IllegalArgumentException("threads 1..256");
        var levels=new TreeSet<Integer>();for(int t:new int[]{1,2,4,8,12,max})if(t<=max)levels.add(t);
        Path dir=Path.of("messungen","LilaSprungLabor-"+System.currentTimeMillis());Files.createDirectories(dir);
        var csv=new StringBuilder("prime,step,mode,threads,method,trial,positions,nanoseconds,positions_per_second,checksum\n");
        var report=new StringBuilder("Java: "+System.getProperty("java.version")+"\nProcessors: "+Runtime.getRuntime().availableProcessors()+"\n");
        for(int prime:new int[]{0,2,3,5,7,19,29,47,73,79}){
            BigInteger step=primorial(prime);
            boolean absolute=BigInteger.valueOf(1001).add(step.multiply(BigInteger.valueOf(N-1))).compareTo(LIMIT)<0;
            String mode=absolute?"absolute":"cyclic";
            String[] methods=absolute?new String[]{"BigInteger","Decimal","Primorial","Hybrid","Residue"}:new String[]{"BigIntegerCyclic","ResidueCyclic"};
            long expected=0;BigInteger x=BigInteger.valueOf(1001);for(int i=0;i<N;i++){expected+=mask(x);x=x.add(step);}
            for(int t:levels){
                var pool=Executors.newFixedThreadPool(t);
                try{
                    for(String m:methods)for(int w=0;w<2;w++)if(run(pool,t,m,step,prime,N).checksum()!=expected)throw new AssertionError(m);
                    for(int trial=1;trial<=3;trial++)for(int k=0;k<methods.length;k++){
                        String m=methods[(k+trial-1)%methods.length];Result r=run(pool,t,m,step,prime,N);
                        if(r.checksum()!=expected)throw new AssertionError(m);
                        double rate=N*1e9/r.nanos();
                        csv.append(String.format(Locale.ROOT,"%d,%s,%s,%d,%s,%d,%d,%d,%.3f,%d%n",prime,step,mode,t,m,trial,N,r.nanos(),rate,r.checksum()));
                        String line=String.format(Locale.ROOT,"%s step=%s threads=%d %-18s trial=%d %,.0f positions/s%n",mode,step,t,m,trial,rate);
                        System.out.print(line);report.append(line);
                    }
                }finally{pool.shutdownNow();}
                Files.writeString(dir.resolve("Vergleich.csv"),csv);Files.writeString(dir.resolve("Bericht.txt"),report);
            }
        }
        System.out.println("PASS: all transition checksums agree; "+dir);
    }
}
