import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static java.nio.file.StandardOpenOption.APPEND;

public final class LilaRestbandCompactLabor {
    static final int WIDTH=100000000, WINDOWS=128;
    // Multiple of six, with four-number overlap. First candidate shifts by STEP.
    static final long STEP=WIDTH-4L;
    static final String[] METHODS={"LilaLong","LilaRestband","LilaRestbandCompact","LilaDecimal"};
    static final LilaLong START=LilaLong.parse("10000000000000000000");
    record Run(List<List<LilaLong>> lists,long init,long[] times,long total){}
    static Run run(int windows,int mode,int threads,int[] primes,ExecutorService pool)throws Exception{
        long begin=System.nanoTime();
        LilaRestband band=mode==1?new LilaRestband(primes):null;
        LilaRestbandCompact compact=mode==2?new LilaRestbandCompact(primes,STEP):null;
        LilaLong first=START.add(LilaLong.of(5-START.mod(6)));
        if(band!=null||compact!=null){
            var jobs=new ArrayList<Future<?>>();
            for(int k=0;k<threads;k++){
                int a=(int)((long)primes.length*k/threads),z=(int)((long)primes.length*(k+1)/threads);
                jobs.add(pool.submit(()->{if(band!=null)band.initialize(first,STEP,a,z);else compact.initialize(first,a,z);}));
            }
            for(var j:jobs)j.get();
        }
        long init=System.nanoTime()-begin;
        var lists=new ArrayList<List<LilaLong>>();
        long[] times=new long[windows];
        for(int window=0;window<windows;window++){
            long tick=System.nanoTime();
            LilaLong start=START.add(LilaLong.of(STEP*window));
            LilaLong f=first.add(LilaLong.of(STEP*window));
            int n=LilaFenster.slots(WIDTH,(int)(5-start.mod(6)));
            long limit=start.add(LilaLong.of(WIDTH-1)).sqrt();
            LilaDecimal dec=mode==3?LilaDecimal.parse(f.toString()):null;
            boolean advance=window+1<windows;
            var jobs=new ArrayList<Future<BitSet>>();
            for(int k=0;k<threads;k++){
                int a=(int)((long)primes.length*k/threads),z=(int)((long)primes.length*(k+1)/threads);
                jobs.add(pool.submit(()->{
                    BitSet b=new BitSet(n);
                    for(int i=a;i<z;i++){
                        long p=Integer.toUnsignedLong(primes[i]);
                        if(p<=limit){
                            long r=mode==2?compact.remainder(i):mode==1?band.remainder(i):mode==3?dec.mod(p):f.mod(p);
                            long d=r==0?0:p-r;
                            LilaTwinLabor.strike(b,n,d,p);
                            LilaTwinLabor.strike(b,n,d<2?d+p-2:d-2,p);
                        }
                        if(band!=null&&advance)band.advance(i);
                        if(compact!=null&&advance)compact.advance(i);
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
        LilaRestbandCompactTest.main(args);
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
        Path dir=Files.createTempDirectory(root,"LilaRestbandCompactLabor-"),csv=dir.resolve("Vergleich.csv");
        Files.writeString(csv,"windows,threads,method,trial,init_ns,total_ns,window,window_ns,pairs,sha256\n");
        Files.writeString(dir.resolve("Bericht.txt"),"Java "+Runtime.version()+" | "+System.getProperty("os.name")+"\nStart "+START+" width "+WIDTH+" step "+STEP+" windows "+WINDOWS+"\nPrimes "+primes.length+"; full band bytes "+8L*primes.length+"; compact band bytes "+LilaRestbandCompact.bytes(primes,STEP)+"\nFour-number overlap preserves six-grid phase; ownership by left endpoint prevents duplicates. Initialization includes allocation; setup and reference validation excluded.\n");
        for(int windows:new int[]{8,32,128})for(int threads:new int[]{1,8,17})try(var pool=Executors.newFixedThreadPool(threads)){
            var expected=new ArrayList<>(ref.subList(0,windows));
            if(windows<WINDOWS){var tail=new ArrayList<LilaLong>();LilaFenster.count(START.add(LilaLong.of(STEP*(windows-1))),WIDTH,tail::add,pg::visit);expected.set(windows-1,tail);}
            for(int mode=0;mode<METHODS.length;mode++)if(!run(windows,mode,threads,primes,pool).lists().equals(expected))throw new AssertionError("Warmup mismatch");
            for(int trial=0;trial<3;trial++)for(int k=0;k<METHODS.length;k++){
                int mode=(trial+k)%METHODS.length;
                var r=run(windows,mode,threads,primes,pool);
                if(!r.lists().equals(expected))throw new AssertionError("List mismatch");
                for(int i=0;i<windows;i++)Files.writeString(csv,windows+","+threads+","+METHODS[mode]+","+(trial+1)+","+r.init()+","+r.total()+","+(i+1)+","+r.times()[i]+","+r.lists().get(i).size()+","+RadVergleich.digest(r.lists().get(i))+"\n",APPEND);
                System.out.printf(Locale.ROOT,"%d windows, %d workers, %s trial %d: %.3f s PASS%n",windows,threads,METHODS[mode],trial+1,r.total()/1e9);
            }
        }
        System.out.println("PASS: all 108 series, 6048 measured windows");
        System.out.println(dir.toAbsolutePath());
    }
}
