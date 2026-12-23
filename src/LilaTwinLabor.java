import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;
import static java.nio.file.StandardOpenOption.APPEND;

/** Fixed-window complete sieve comparison, with independent archived digest. */
public final class LilaTwinLabor {
    static final String[] METHODS={"Six","TwinGap19","TwinStep79"};
    static final int[] THREADS={1,2,4,8,12,17};
    static void strike(BitSet b,int n,long d,long p){
        if(d>=6L*n)return;
        while(d%6!=0)d+=p;
        for(long j=d/6;j<n;j+=p)b.set((int)j);
    }
    static BitSet prefilter(LilaLong first,int n,int mode,LilaTwinGap w,LilaTwinStep t){
        BitSet b=new BitSet(n);
        if(mode==0||n==0)return b;
        b.set(0,n);
        int phase=(int)first.mod(LilaTwinGap.PERIOD),rank=w.rankAtOrAfter(phase);
        long offset;
        if(rank==w.size()){rank=0;offset=(long)LilaTwinGap.PERIOD+w.residue(0)-phase;}
        else offset=w.residue(rank)-phase;
        if(offset>=6L*n)return b;
        int[] r=mode==2?t.registers(LilaDecimal.parse(first.add(LilaLong.of(offset)).toString())):null;
        while(offset<6L*n){
            if(mode==1||t.survives(r,79))b.clear((int)(offset/6));
            int gap=w.gap(rank);
            if(mode==2)t.advance(r,gap);
            offset+=gap;
            if(++rank==w.size())rank=0;
        }
        return b;
    }
    record Run(List<LilaLong> pairs,long pre,long strike,long total){}
    static Run run(RadVergleich.Window window,int mode,int threads,int[] primes,int count,LilaTwinGap w,LilaTwinStep t,ExecutorService pool)throws Exception{
        long begin=System.nanoTime();
        int skip=(int)(5-window.start().mod(6));
        int n=LilaFenster.slots(window.width(),skip);
        LilaLong first=window.start().add(LilaLong.of(skip));
        BitSet out=prefilter(first,n,mode,w,t);
        long pre=System.nanoTime()-begin, tick=System.nanoTime();
        int cutoff=mode==0?3:mode==1?19:79;
        var jobs=new ArrayList<Future<BitSet>>();
        for(int k=0;k<threads;k++){
            int a=(int)((long)count*k/threads),z=(int)((long)count*(k+1)/threads);
            jobs.add(pool.submit(()->{
                BitSet b=new BitSet(n);
                for(int i=a;i<z;i++){
                    long p=Integer.toUnsignedLong(primes[i]);
                    if(p<=cutoff)continue;
                    long d=p-first.mod(p);if(d==p)d=0;
                    strike(b,n,d,p);strike(b,n,d<2?d+p-2:d-2,p);
                }
                return b;
            }));
        }
        for(var j:jobs)out.or(j.get());
        long strike=System.nanoTime()-tick;
        var pairs=new ArrayList<LilaLong>();
        for(int j=out.nextClearBit(0);j<n;j=out.nextClearBit(j+1))pairs.add(first.add(LilaLong.of(6L*j)));
        return new Run(pairs,pre,strike,System.nanoTime()-begin);
    }
    static void verify(RadVergleich.Window w,List<LilaLong> pairs)throws Exception{
        if(pairs.size()!=w.count()||!RadVergleich.digest(pairs).equals(w.hash()))throw new AssertionError("Archived reference mismatch");
    }
    public static void main(String[] args)throws Exception{
        var refs=RadVergleich.windows(false);
        var target=LilaLong.parse("10000000000000000000");
        var window=refs.stream().min(Comparator.comparing(w->w.start().value().subtract(target.value()).abs())).orElseThrow();
        long limit=window.start().add(LilaLong.of(window.width()-1)).sqrt();
        if(window.start().compareTo(LilaLong.of(limit))<=0||limit>0xffffffffL)throw new IllegalArgumentException("Unsupported reference range");
        Path root=Path.of("messungen");
        long max=LilaCache.MAX;
        Path cache=root.resolve("LILA9699690-v1-"+max+".bits"),gap=root.resolve("PrimeGap-v1-"+max+".bits");
        if(!Files.isRegularFile(cache)||!Files.isRegularFile(gap))throw new java.io.IOException("Existing prime filter files required");
        var source=new LilaCache(cache,max,9699690);
        var pg=new LilaPrimeGap(gap,source,max);
        var w=LilaTwinGap.load(Path.of("Silo","TwinGap","LilaTwinGap-19-v1.bin"));
        var t=LilaTwinStep.load(Path.of("Silo","TwinStep","LilaTwinStep-19-79-v1.bin"),w);
        System.out.println("Reference: "+window.start()+" width "+window.width()+" pairs "+window.count());
        var baseline=new ArrayList<LilaLong>();
        LilaFenster.count(window.start(),window.width(),baseline::add,pg::visit);
        verify(window,baseline);
        System.out.println("PASS: existing LilaFenster against archived SHA-256");
        // Decode once, outside measured runs. Unsigned int covers this reference's sqrt.
        int[] count={0};pg.visit(limit,p->count[0]++);
        int[] primes=new int[count[0]];int[] pos={0};
        pg.visit(limit,p->primes[pos[0]++]=(int)p);
        Path dir=Files.createTempDirectory(root,"LilaTwinLabor-");
        Path csv=dir.resolve("Vergleich.csv");
        Files.writeString(csv,"threads,method,trial,prefilter_ns,strike_merge_ns,total_ns,pairs,sha256\n");
        Files.writeString(dir.resolve("Bericht.txt"),"Java "+Runtime.version()+" | "+System.getProperty("os.name")+"\nStart "+window.start()+" width "+window.width()+"\nArchived SHA256 "+window.hash()+"\nDecoded primes "+count[0]+"; shared array bytes "+4L*count[0]+"\nSetup and validation excluded from timings. Six is the same parallel kernel without Silo prefilter.\n");
        for(int threads:THREADS)try(var pool=Executors.newFixedThreadPool(threads)){
            for(int mode=0;mode<3;mode++)verify(window,run(window,mode,threads,primes,count[0],w,t,pool).pairs());
            for(int trial=0;trial<3;trial++)for(int k=0;k<3;k++){
                int mode=(trial+k)%3;
                var r=run(window,mode,threads,primes,count[0],w,t,pool);
                if(!r.pairs().equals(baseline))throw new AssertionError("Pair list mismatch");
                verify(window,r.pairs());
                Files.writeString(csv,threads+","+METHODS[mode]+","+(trial+1)+","+r.pre()+","+r.strike()+","+r.total()+","+r.pairs().size()+","+window.hash()+"\n",APPEND);
                System.out.printf(Locale.ROOT,"%d %s trial %d: %.3f s PASS%n",threads,METHODS[mode],trial+1,r.total()/1e9);
            }
        }
        System.out.println("PASS: all 54 measured lists match archived reference and LilaFenster");
        System.out.println(dir.toAbsolutePath());
    }
}
