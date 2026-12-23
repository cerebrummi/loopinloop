import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static java.nio.file.StandardOpenOption.APPEND;

public final class LilaAdressLabor {
    static final String[] METHODS={"LilaLong","LilaDecimal","BigInteger"};
    record Run(List<LilaLong> pairs,long nanos){}
    static Run run(RadVergleich.Window w,int[] primes,int mode,int threads,ExecutorService pool)throws Exception{
        long begin=System.nanoTime();
        int skip=(int)(5-w.start().mod(6));
        int n=LilaFenster.slots(w.width(),skip);
        LilaLong first=w.start().add(LilaLong.of(skip));
        LilaDecimal decimal=LilaDecimal.parse(first.toString());
        BigInteger big=first.value();
        var jobs=new ArrayList<Future<BitSet>>();
        for(int k=0;k<threads;k++){
            int a=(int)((long)primes.length*k/threads),z=(int)((long)primes.length*(k+1)/threads);
            jobs.add(pool.submit(()->{
                BitSet b=new BitSet(n);
                for(int i=a;i<z;i++){
                    long p=Integer.toUnsignedLong(primes[i]);
                    long rem=switch(mode){
                        case 0->first.mod(p);
                        case 1->decimal.mod(p);
                        case 2->big.mod(BigInteger.valueOf(p)).longValueExact();
                        default->throw new AssertionError();
                    };
                    long d=rem==0?0:p-rem;
                    LilaTwinLabor.strike(b,n,d,p);
                    LilaTwinLabor.strike(b,n,d<2?d+p-2:d-2,p);
                }
                return b;
            }));
        }
        BitSet out=new BitSet(n);
        for(var j:jobs)out.or(j.get());
        var pairs=new ArrayList<LilaLong>();
        for(int j=out.nextClearBit(0);j<n;j=out.nextClearBit(j+1))pairs.add(first.add(LilaLong.of(6L*j)));
        return new Run(pairs,System.nanoTime()-begin);
    }
    public static void main(String[] args)throws Exception{
        var target=LilaLong.parse("10000000000000000000");
        var w=RadVergleich.windows(false).stream().filter(x->x.start().equals(target)).findFirst().orElseThrow();
        long limit=w.start().add(LilaLong.of(w.width()-1)).sqrt();
        if(limit>0xffffffffL||w.start().compareTo(LilaLong.of(limit))<=0)throw new IllegalArgumentException("Unsupported window");
        Path root=Path.of("messungen");long max=LilaCache.MAX;
        Path cache=root.resolve("LILA9699690-v1-"+max+".bits"),gap=root.resolve("PrimeGap-v1-"+max+".bits");
        if(!Files.isRegularFile(cache)||!Files.isRegularFile(gap))throw new java.io.IOException("Existing prime files required");
        var pg=new LilaPrimeGap(gap,new LilaCache(cache,max,9699690),max);
        int[] count={0};pg.visit(limit,p->count[0]++);
        int[] primes=new int[count[0]];int[] pos={0};pg.visit(limit,p->primes[pos[0]++]=(int)p);
        var baseline=new ArrayList<LilaLong>();
        LilaFenster.count(w.start(),w.width(),baseline::add,pg::visit);
        LilaTwinLabor.verify(w,baseline);
        // Verify every remainder, outside timed runs.
        LilaLong first=w.start().add(LilaLong.of(5-w.start().mod(6)));
        var dec=LilaDecimal.parse(first.toString());var big=first.value();
        for(int raw:primes){
            long p=Integer.toUnsignedLong(raw),expected=big.mod(BigInteger.valueOf(p)).longValueExact();
            if(first.mod(p)!=expected||dec.mod(p)!=expected)throw new AssertionError("Remainder mismatch: "+p);
        }
        System.out.println("PASS: every prime remainder agrees with BigInteger");
        Path dir=Files.createTempDirectory(root,"LilaAdressLabor-"),csv=dir.resolve("Vergleich.csv");
        Files.writeString(csv,"threads,method,trial,total_ns,pairs,sha256\n");
        Files.writeString(dir.resolve("Bericht.txt"),"Java "+Runtime.version()+" | "+System.getProperty("os.name")+"\nStart "+w.start()+" width "+w.width()+"\nPrimes "+primes.length+"\nArchived SHA256 "+w.hash()+"\nIdentical Six marking kernel; only remainder arithmetic varies. Setup and verification excluded. BigInteger modulus objects constructed per prime.\n");
        for(int threads:LilaTwinLabor.THREADS)try(var pool=Executors.newFixedThreadPool(threads)){
            for(int mode=0;mode<3;mode++)if(!run(w,primes,mode,threads,pool).pairs().equals(baseline))throw new AssertionError("Warmup mismatch");
            for(int trial=0;trial<3;trial++)for(int k=0;k<3;k++){
                int mode=(trial+k)%3;
                var r=run(w,primes,mode,threads,pool);
                if(!r.pairs().equals(baseline))throw new AssertionError("List mismatch");
                LilaTwinLabor.verify(w,r.pairs());
                Files.writeString(csv,threads+","+METHODS[mode]+","+(trial+1)+","+r.nanos()+","+r.pairs().size()+","+w.hash()+"\n",APPEND);
                System.out.printf(Locale.ROOT,"%d %s trial %d: %.3f s PASS%n",threads,METHODS[mode],trial+1,r.nanos()/1e9);
            }
        }
        System.out.println("PASS: all 54 address arithmetic sieve runs");
        System.out.println(dir.toAbsolutePath());
    }
}
