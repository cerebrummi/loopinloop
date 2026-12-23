import java.util.*;
import java.nio.file.*;
import java.util.concurrent.*;
import java.math.BigInteger;

/** Compare exact wheel unfolding, not primality testing. */
public final class LilaFaltLabor {
    static final int N=1_000_000;
    static final int[] UPPER={23,29,31,37,41,43,47,53,59,61,67,71,73,79};
    static final BigInteger START=BigInteger.TEN.pow(19).add(BigInteger.valueOf(12345));
    static final long PERIOD=FaltRad.of(19).period;
    static final long BASE=START.mod(BigInteger.valueOf(PERIOD)).longValueExact();
    static final LilaResidue.Step[] STEPS=new LilaResidue.Step[256];
    static {for(int i=0;i<STEPS.length;i++)STEPS[i]=LilaResidue.prepare(i);}
    static BitSet run(int from,int to,int target,String method){
        BitSet bits=new BitSet(to-from);
        FaltRad lower=FaltRad.of(19);
        LilaDecimal start=LilaDecimal.from(START.add(BigInteger.valueOf(from)));
        if(method.equals("Direct")){
            int[] primes={2,3,5,7,11,13,17,19,23,29,31,37,41,43,47,53,59,61,67,71,73,79};
            int[] rem=new int[primes.length];
            for(int i=0;i<primes.length;i++)rem[i]=(int)start.mod(primes[i]);
            for(int j=0;j<to-from;j++){
                boolean live=true;
                for(int i=0;i<primes.length&&primes[i]<=target;i++){
                    if((rem[i]+j)%primes[i]==0){live=false;break;}
                }
                if(live)bits.set(j);
            }
            return bits;
        }
        if(method.equals("FaltModulo")){
            int[] rem=new int[UPPER.length];
            for(int i=0;i<UPPER.length;i++)rem[i]=(int)start.mod(UPPER[i]);
            for(long x=lower.nextL(BASE+from);x<BASE+to;x=lower.nextL(x+1)){
                int j=(int)(x-BASE-from);boolean live=true;
                for(int i=0;i<UPPER.length&&UPPER[i]<=target;i++)if((rem[i]+j)%UPPER[i]==0){live=false;break;}
                if(live)bits.set(j);
            }
            return bits;
        }
        // Only upper registers are active; gap increments are prepared once.
        int count=0;while(count<UPPER.length&&UPPER[count]<=target)count++;
        int[] r=new int[count];for(int i=0;i<count;i++)r[i]=(int)start.mod(UPPER[i]);
        int[][] delta=new int[256][count];
        for(int g=0;g<256;g++)for(int i=0;i<count;i++)delta[g][i]=g%UPPER[i];
        LilaResidue full=method.equals("FaltResidue")?new LilaResidue(start):null;
        int previous=0;
        for(long x=lower.nextL(BASE+from);x<BASE+to;x=lower.nextL(x+1)){
            int j=(int)(x-BASE-from),gap=j-previous;boolean live=true;
            if(full!=null){
                full.advance(gap<256?STEPS[gap]:LilaResidue.prepare(gap));
                live=full.isLThrough(target);
            }else{
                for(int i=0;i<count;i++){
                    int p=UPPER[i],v=r[i]+(gap<256?delta[gap][i]:gap%p);
                    if(v>=p)v-=p;r[i]=v;if(v==0)live=false;
                }
            }
            if(live)bits.set(j);previous=j;
        }
        return bits;
    }
    static void test(){
        for(int target:new int[]{23,29,47,79}){
            BitSet expected=run(0,20000,target,"Direct");
            for(String m:new String[]{"FaltModulo","FaltResidue","FaltActive"})
                if(!expected.equals(run(0,20000,target,m)))throw new AssertionError(m);
            for(int j=0;j<20000;j++){
                BigInteger x=START.add(BigInteger.valueOf(j));boolean live=true;
                for(int p:new int[]{2,3,5,7,11,13,17,19,23,29,31,37,41,43,47,53,59,61,67,71,73,79})
                    if(p<=target&&x.mod(BigInteger.valueOf(p)).signum()==0){live=false;break;}
                if(expected.get(j)!=live)throw new AssertionError("Reference "+j);
            }
        }
        System.out.println("PASS: exact wheel masks against BigInteger");
    }
    public static void main(String[] args)throws Exception{
        test();if(args.length>0&&args[0].equals("test"))return;
        int max=args.length==0?17:Integer.parseInt(args[0]);if(max<1||max>256)throw new IllegalArgumentException("threads");
        var levels=new TreeSet<Integer>();for(int t:new int[]{1,2,4,8,12,max})if(t<=max)levels.add(t);
        Path dir=Path.of("messungen","LilaFaltLabor-"+System.currentTimeMillis());Files.createDirectories(dir);
        StringBuilder csv=new StringBuilder("target,threads,method,trial,positions,nanoseconds,positions_per_second,live\n");
        String[] methods={"Direct","FaltModulo","FaltResidue","FaltActive"};
        for(int target:new int[]{23,29,47,79}){
            BitSet expected=run(0,N,target,"Direct");
            for(int threads:levels){
                var pool=Executors.newFixedThreadPool(threads);
                try{
                    for(int trial=-1;trial<=3;trial++)for(int k=0;k<methods.length;k++){
                        String method=methods[Math.floorMod(k+trial,methods.length)];
                        long begin=System.nanoTime();var jobs=new ArrayList<Future<BitSet>>();
                        for(int t=0;t<threads;t++){int from=N*t/threads,to=N*(t+1)/threads;jobs.add(pool.submit(()->run(from,to,target,method)));}
                        var results=new ArrayList<BitSet>();for(var job:jobs)results.add(job.get());
                        long ns=System.nanoTime()-begin;int live=0;
                        for(int t=0;t<threads;t++){int from=N*t/threads,to=N*(t+1)/threads;BitSet b=results.get(t);if(!b.equals(expected.get(from,to)))throw new AssertionError(method);live+=b.cardinality();}
                        if(trial>0){String line=String.format(Locale.ROOT,"%d,%d,%s,%d,%d,%d,%.3f,%d%n",target,threads,method,trial,N,ns,N*1e9/ns,live);csv.append(line);System.out.print(line);}
                    }
                }finally{pool.shutdownNow();}
                Files.writeString(dir.resolve("Vergleich.csv"),csv);
            }
        }
        System.out.println("PASS: all measured masks agree; "+dir);
    }
}
