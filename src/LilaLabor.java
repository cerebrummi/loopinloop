import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.IntToLongFunction;

public final class LilaLabor {
    static final int N=4096, REPEATS=32;
    static final int[] P={5,7,11,13,17,19,23,29,31,37,41,43,47,53,59,61,67,71,73};
    static volatile long sink;
    record Case(String name, IntToLongFunction op){}
    record Result(long nanos,long checksum){}
    static Result run(ExecutorService pool,int threads,Case c,int repeats) throws Exception {
        CountDownLatch ready=new CountDownLatch(threads), start=new CountDownLatch(1);
        List<Future<Long>> jobs=new ArrayList<>();
        for(int t=0;t<threads;t++){
            final int id=t;
            jobs.add(pool.submit(()->{
                ready.countDown(); start.await();
                long sum=0;
                for(int r=0;r<repeats;r++) for(int i=id;i<N;i+=threads) sum+=c.op.applyAsLong(i);
                return sum;
            }));
        }
        ready.await(); long begin=System.nanoTime(); start.countDown();
        long sum=0; for(var f:jobs)sum+=f.get();
        long elapsed=System.nanoTime()-begin; sink=sum;
        return new Result(elapsed,sum);
    }
    public static void main(String[] args) throws Exception {
        int max=args.length==0?17:Integer.parseInt(args[0]);
        if(max<1||max>256)throw new IllegalArgumentException("Threads must be 1..256");
        Random rng=new Random(2026);
        BigInteger[] big=new BigInteger[N]; LilaLong[] old=new LilaLong[N];
        LilaDecimal[] dec=new LilaDecimal[N]; LilaPrimorial[] pri=new LilaPrimorial[N];
        BigInteger limit=BigInteger.TEN.pow(20);
        for(int i=0;i<N;i++){
            big[i]=new BigInteger(67,rng).mod(limit);
            old[i]=LilaLong.parse(big[i].toString()); dec[i]=LilaDecimal.from(big[i]); pri[i]=LilaPrimorial.from(dec[i]);
        }
        List<Case> cases=List.of(
            new Case("BigInteger",i->{long s=0;for(int p:P)s+=big[i].mod(BigInteger.valueOf(p)).longValueExact();return s;}),
            new Case("LilaLong",i->{long s=0;for(int p:P)s+=old[i].mod(p);return s;}),
            new Case("LilaDecimal",i->{long s=0;for(int p:P)s+=dec[i].mod(p);return s;}),
            new Case("LilaPrimorial",i->{long s=0;for(int p:P)s+=pri[i].mod(p);return s;}),
            new Case("DecimalToPrimorial",i->{var x=LilaPrimorial.from(dec[i]);long s=0;for(int p:P)s+=x.mod(p);return s;})
        );
        long expected=0;for(int i=0;i<N;i++)expected+=cases.get(0).op.applyAsLong(i);
        var csv=new StringBuilder("threads,method,trial,operations,nanoseconds,operations_per_second,checksum\n");
        var levels=new TreeSet<Integer>();for(int t:new int[]{1,2,4,8,12,max})if(t<=max)levels.add(t);
        Path dir=Path.of("messungen","LilaLabor-"+System.currentTimeMillis());Files.createDirectories(dir);
        StringBuilder report=new StringBuilder("Java: "+System.getProperty("java.version")+"\nAvailable processors: "+Runtime.getRuntime().availableProcessors()+"\nSeed: 2026; addresses: "+N+"; primes: "+Arrays.toString(P)+"\n");
        for(int t:levels){
            ExecutorService pool=Executors.newFixedThreadPool(t);
            try{
                for(Case c:cases)for(int w=0;w<3;w++)if(run(pool,t,c,8).checksum()!=expected*8)throw new AssertionError(c.name);
                for(int trial=1;trial<=5;trial++){
                    for(int j=0;j<cases.size();j++){
                        Case c=cases.get((j+trial-1)%cases.size());
                        Result r=run(pool,t,c,REPEATS);
                        if(r.checksum()!=expected*REPEATS)throw new AssertionError(c.name);
                        long ops=(long)N*REPEATS*P.length;
                        double rate=ops*1e9/r.nanos();
                        csv.append(String.format(Locale.ROOT,"%d,%s,%d,%d,%d,%.3f,%d%n",t,c.name,trial,ops,r.nanos(),rate,r.checksum()));
                        String line=String.format(Locale.ROOT,"%2d threads %-20s trial %d: %,.0f mod/s%n",t,c.name,trial,rate);
                        System.out.print(line);report.append(line);
                    }
                }
            }finally{pool.shutdownNow();}
            Files.writeString(dir.resolve("Vergleich.csv"),csv);
            Files.writeString(dir.resolve("Bericht.txt"),report);
        }
        System.out.println("PASS: checksums agree; results in "+dir);
    }
}
