import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static java.nio.file.StandardOpenOption.APPEND;

public final class LilaDauerLabor {
    static final int WIDTH=100000000, WINDOWS=2048;
    // Multiple of six, with four-number overlap. First candidate shifts by STEP.
    static final long STEP=WIDTH-4L;
    static final String[] METHODS={"LilaLong","LilaRestband","LilaRestbandCompact","LilaDecimal","LilaPrimorial"};
    static final LilaLong START=LilaLong.parse("10000000000000000000");
    record Run(List<String> lists,long init,long[] times,long total){}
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
        var lists=new ArrayList<String>();
        long[] times=new long[windows];
        for(int window=0;window<windows;window++){
            long tick=System.nanoTime();
            LilaLong start=START.add(LilaLong.of(STEP*window));
            LilaLong f=first.add(LilaLong.of(STEP*window));
            int n=LilaFenster.slots(WIDTH,(int)(5-start.mod(6)));
            long limit=start.add(LilaLong.of(WIDTH-1)).sqrt();
            LilaDecimal dec=mode==3?LilaDecimal.parse(f.toString()):null;
            LilaPrimorial prim=mode==4?LilaPrimorial.parse(f.toString()):null;
            boolean advance=window+1<windows;
            var jobs=new ArrayList<Future<BitSet>>();
            for(int k=0;k<threads;k++){
                int a=(int)((long)primes.length*k/threads),z=(int)((long)primes.length*(k+1)/threads);
                jobs.add(pool.submit(()->{
                    BitSet b=new BitSet(n);
                    for(int i=a;i<z;i++){
                        long p=Integer.toUnsignedLong(primes[i]);
                        if(p<=limit){
                            long r=mode==2?compact.remainder(i):mode==1?band.remainder(i):mode==3?dec.mod(p):mode==4?prim.mod(p):f.mod(p);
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
            times[window]=System.nanoTime()-tick;
            lists.add(pairs.size()+","+RadVergleich.digest(pairs));
        }
        return new Run(lists,init,times,init+Arrays.stream(times).sum());
    }
    public static void main(String[] args)throws Exception{
        boolean test=args.length==1&&args[0].equals("test");
        if(args.length!=0&&!test)throw new IllegalArgumentException("Use test or no arguments");
        long started=System.nanoTime();
        long hard=TimeUnit.HOURS.toNanos(8),soft=TimeUnit.MINUTES.toNanos(450);
        Thread watchdog=new Thread(()->{
            try{Thread.sleep(TimeUnit.HOURS.toMillis(8));}catch(InterruptedException e){return;}
            System.err.println("Hard eight-hour limit reached; incomplete series discarded.");
            Runtime.getRuntime().halt(124);
        },"duration-watchdog");
        watchdog.setDaemon(true);watchdog.start();
        LilaRestbandCompactTest.main(args);
        LilaPrimorialTest.main(args);
        int[] lengths=test?new int[]{2}:new int[]{128,512,2048};
        int maxWindows=lengths[lengths.length-1],threads=test?2:17,trials=test?1:3;
        Path root=Path.of("messungen");long max=LilaCache.MAX;
        Path cache=root.resolve("LILA9699690-v1-"+max+".bits"),gap=root.resolve("PrimeGap-v1-"+max+".bits");
        if(!Files.isRegularFile(cache)||!Files.isRegularFile(gap))throw new java.io.IOException("Existing prime files required");
        var pg=new LilaPrimeGap(gap,new LilaCache(cache,max,9699690),max);
        long limit=START.add(LilaLong.of(STEP*(maxWindows-1)+WIDTH-1)).sqrt();
        if(limit>0xffffffffL)throw new IllegalArgumentException("Prime range");
        int[] count={0};pg.visit(limit,p->count[0]++);
        int[] primes=new int[count[0]];int[] pos={0};pg.visit(limit,p->primes[pos[0]++]=(int)p);
        Path dir=Files.createTempDirectory(root,test?"LilaDauerTest-":"LilaDauerLabor-");
        Files.writeString(dir.resolve("Bericht.txt"),"Java "+Runtime.version()+" | "+System.getProperty("os.name")+"\nStart "+START+" width "+WIDTH+" step "+STEP+"\nPrimes "+primes.length+"; threads "+threads+"; test "+test+"\nDigest verification per window; total is sum of initialization and timed window phases, excludes hashing. Eight-hour hard limit, 450-minute soft limit.\n");
        System.out.println(dir.toAbsolutePath());
        var ref=new ArrayList<String>();var tails=new HashMap<Integer,String>();
        for(int i=0;i<maxWindows;i++){
            if(System.nanoTime()-started>=soft){System.out.println("TIME LIMIT during reference preparation");return;}
            var start=START.add(LilaLong.of(STEP*i));var pairs=new ArrayList<LilaLong>();
            LilaFenster.count(start,WIDTH,pairs::add,pg::visit);
            if(i==0){var archived=RadVergleich.windows(false).stream().filter(w->w.start().equals(START)).findFirst().orElseThrow();LilaTwinLabor.verify(archived,pairs);}
            for(int n:lengths)if(i+1==n)tails.put(n,pairs.size()+","+RadVergleich.digest(pairs));
            pairs.removeIf(p->p.compareTo(start.add(LilaLong.of(STEP)))>=0);
            ref.add(pairs.size()+","+RadVergleich.digest(pairs));
            if((i+1)%128==0)System.out.println("Reference windows: "+(i+1));
        }
        try(var pool=Executors.newFixedThreadPool(threads)){
            for(int mode=0;mode<METHODS.length;mode++){
                var warm=run(2,mode,threads,primes,pool);
                if(!warm.lists().get(0).equals(ref.get(0)))throw new AssertionError("Warmup mismatch");
            }
            for(int windows:lengths){
                var expected=new ArrayList<>(ref.subList(0,windows));expected.set(windows-1,tails.get(windows));
                for(int trial=0;trial<trials;trial++)for(int k=0;k<METHODS.length;k++){
                    if(System.nanoTime()-started>=soft){System.out.println("TIME LIMIT: completed series retained");return;}
                    int mode=(trial+k)%METHODS.length;
                    var result=run(windows,mode,threads,primes,pool);
                    if(!result.lists().equals(expected))throw new AssertionError("Digest mismatch");
                    StringBuilder csv=new StringBuilder("windows,threads,method,trial,init_ns,total_ns,window,window_ns,pairs,sha256\n");
                    for(int i=0;i<windows;i++)csv.append(windows+","+threads+","+METHODS[mode]+","+(trial+1)+","+result.init()+","+result.total()+","+(i+1)+","+result.times()[i]+","+result.lists().get(i)+"\n");
                    Path dest=dir.resolve(windows+"-"+METHODS[mode]+"-"+(trial+1)+".csv");
                    Path tmp=dir.resolve(dest.getFileName()+".part");
                    Files.writeString(tmp,csv);
                    Files.move(tmp,dest,StandardCopyOption.ATOMIC_MOVE);
                    System.out.printf(Locale.ROOT,"%d windows %s trial %d %.3f s PASS%n",windows,METHODS[mode],trial+1,result.total()/1e9);
                }
            }
        }
        System.out.println(test?"PASS: short duration test":"PASS: all 45 duration series");
    }
}
