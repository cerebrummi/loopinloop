import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static java.nio.file.StandardOpenOption.APPEND;

public final class LilaRestbandLabor {
    static final int WIDTH=100000000, WINDOWS=8;
    // Multiple of six, with four-number overlap. First candidate shifts by STEP.
    static final long STEP=WIDTH-4L;
    static final String[] METHODS={"LilaLong","LilaDecimal","LilaRestband"};
    static final LilaLong START=LilaLong.parse("10000000000000000000");
    record Run(List<List<LilaLong>> lists,long init,long[] times,long total){}
    static Run run(int mode,int threads,int[] primes,ExecutorService pool)throws Exception{
        long begin=System.nanoTime();
        LilaRestband band=mode==2?new LilaRestband(primes):null;
        LilaLong first=START.add(LilaLong.of(5-START.mod(6)));
        if(band!=null){
            var jobs=new ArrayList<Future<?>>();
            for(int k=0;k<threads;k++){
                int a=(int)((long)primes.length*k/threads),z=(int)((long)primes.length*(k+1)/threads);
                jobs.add(pool.submit(()->band.initialize(first,STEP,a,z)));
            }
            for(var j:jobs)j.get();
        }
        long init=System.nanoTime()-begin;
        var lists=new ArrayList<List<LilaLong>>();
        long[] times=new long[WINDOWS];
        for(int window=0;window<WINDOWS;window++){
            long tick=System.nanoTime();
            LilaLong start=START.add(LilaLong.of(STEP*window));
            LilaLong f=first.add(LilaLong.of(STEP*window));
            int n=LilaFenster.slots(WIDTH,(int)(5-start.mod(6)));
            long limit=start.add(LilaLong.of(WIDTH-1)).sqrt();
            LilaDecimal dec=mode==1?LilaDecimal.parse(f.toString()):null;
            boolean advance=window+1<WINDOWS;
            var jobs=new ArrayList<Future<BitSet>>();
            for(int k=0;k<threads;k++){
                int a=(int)((long)primes.length*k/threads),z=(int)((long)primes.length*(k+1)/threads);
                jobs.add(pool.submit(()->{
                    BitSet b=new BitSet(n);
                    for(int i=a;i<z;i++){
                        long p=Integer.toUnsignedLong(primes[i]);
                        if(p<=limit){
                            long r=mode==2?band.remainder(i):mode==1?dec.mod(p):f.mod(p);
                            long d=r==0?0:p-r;
                            LilaTwinLabor.strike(b,n,d,p);
                            LilaTwinLabor.strike(b,n,d<2?d+p-2:d-2,p);
                        }
                        if(band!=null&&advance)band.advance(i);
                    }
                    return b;
                }));
            }
            BitSet out=new BitSet(n);
            for(var j:jobs)out.or(j.get());
            var pairs=new ArrayList<LilaLong>();
            // Assign each pair to the window containing its left endpoint in
            // [start,start+STEP), except the last window which owns its full tail.
            for(int j=out.nextClearBit(0);j<n;j=out.nextClearBit(j+1)){
                LilaLong x=f.add(LilaLong.of(6L*j));
                if(!advance||x.compareTo(start.add(LilaLong.of(STEP)))<0)pairs.add(x);
            }
            lists.add(pairs);times[window]=System.nanoTime()-tick;
        }
        return new Run(lists,init,times,System.nanoTime()-begin);
    }
    public static void main(String[] args)throws Exception{
        LilaRestbandTest.main(args);
        Path root=Path.of("messungen");long max=LilaCache.MAX;
        Path cache=root.resolve("LILA9699690-v1-"+max+".bits"),gap=root.resolve("PrimeGap-v1-"+max+".bits");
        if(!Files.isRegularFile(cache)||!Files.isRegularFile(gap))throw new java.io.IOException("Existing prime files required");
        var pg=new LilaPrimeGap(gap,new LilaCache(cache,max,9699690),max);
        long limit=START.add(LilaLong.of(STEP*(WINDOWS-1)+WIDTH-1)).sqrt();
        if(limit>0xffffffffL)throw new IllegalArgumentException("Prime range");
        int[] count={0};pg.visit(limit,p->count[0]++);
        int[] primes=new int[count[0]];int[] pos={0};pg.visit(limit,p->primes[pos[0]++]=(int)p);
        var ref=new ArrayList<List<LilaLong>>();
        for(int i=0;i<WINDOWS;i++){
            var start=START.add(LilaLong.of(STEP*i));
            var pairs=new ArrayList<LilaLong>();
            LilaFenster.count(start,WIDTH,pairs::add,pg::visit);
            if(i==0){
                var archived=RadVergleich.windows(false).stream().filter(w->w.start().equals(START)).findFirst().orElseThrow();
                LilaTwinLabor.verify(archived,pairs);
            }
            if(i+1<WINDOWS)pairs.removeIf(p->p.compareTo(start.add(LilaLong.of(STEP)))>=0);
            ref.add(pairs);
        }
        Path dir=Files.createTempDirectory(root,"LilaRestbandLabor-"),csv=dir.resolve("Vergleich.csv");
        Files.writeString(csv,"threads,method,trial,init_ns,total_ns,window,window_ns,pairs,sha256\n");
        Files.writeString(dir.resolve("Bericht.txt"),"Java "+Runtime.version()+" | "+System.getProperty("os.name")+"\nStart "+START+" width "+WIDTH+" step "+STEP+" windows "+WINDOWS+"\nPrimes "+primes.length+"; band bytes "+8L*primes.length+"\nFour-number overlap preserves six-grid phase; ownership by left endpoint prevents duplicates. Initialization includes allocation; setup and reference validation excluded.\n");
        for(int threads:LilaTwinLabor.THREADS)try(var pool=Executors.newFixedThreadPool(threads)){
            for(int mode=0;mode<3;mode++)if(!run(mode,threads,primes,pool).lists().equals(ref))throw new AssertionError("Warmup mismatch");
            for(int trial=0;trial<3;trial++)for(int k=0;k<3;k++){
                int mode=(trial+k)%3;
                var r=run(mode,threads,primes,pool);
                if(!r.lists().equals(ref))throw new AssertionError("List mismatch");
                for(int i=0;i<WINDOWS;i++)Files.writeString(csv,threads+","+METHODS[mode]+","+(trial+1)+","+r.init()+","+r.total()+","+(i+1)+","+r.times()[i]+","+r.lists().get(i).size()+","+RadVergleich.digest(r.lists().get(i))+"\n",APPEND);
                System.out.printf(Locale.ROOT,"%d %s trial %d: %.3f s PASS%n",threads,METHODS[mode],trial+1,r.total()/1e9);
            }
        }
        System.out.println("PASS: all 54 series, 432 measured windows");
        System.out.println(dir.toAbsolutePath());
    }
}
