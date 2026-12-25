import java.math.BigInteger;
import java.util.*;
import java.nio.file.*;

public final class LilaTwinTiefenExpedition {
    static final BigInteger TWO=BigInteger.TWO;
    static final int WIDTH=100000;
    static final int[] LIMITS={997,5000,10000,100000,1000000,5000000,10000000};
    static int[] primes(int limit){
        BitSet composite=new BitSet(limit+1);
        for(int p=2;p<=limit/p;p++)if(!composite.get(p))
            for(int j=p*p;j<=limit;j+=p)composite.set(j);
        return java.util.stream.IntStream.rangeClosed(2,limit).filter(p->!composite.get(p)).toArray();
    }
    static void strike(BitSet live,int width,int p,int residue){
        int first=(p-residue)%p;
        for(int j=first;j<width;j+=p)live.clear(j);
        int second=(p-(residue+2)%p)%p;
        for(int j=second;j<width;j+=p)live.clear(j);
    }
    static void check(boolean b){if(!b)throw new AssertionError();}
    static void validate(BigInteger start,BitSet live,int width,int[] primes,int limit){
        // Independent per-candidate modular reference on a small window.
        for(int j=0;j<width;j++){
            BigInteger x=start.add(BigInteger.valueOf(j));
            boolean ok=true;
            for(int p:primes){
                if(p>limit)break;
                int r=x.mod(BigInteger.valueOf(p)).intValueExact();
                if(r==0||(r+2)%p==0){ok=false;break;}
            }
            check(live.get(j)==ok);
        }
    }
    public static void main(String[] args)throws Exception{
        int[] ps=primes(10000000);
        check(ps.length==664579);
        Path root=Path.of("messungen");Files.createDirectories(root);
        Path dir=Files.createTempDirectory(root,"LilaTwinTiefenExpedition-");
        Files.writeString(dir.resolve("Status.txt"),"RUNNING\n");
        try(var csv=Files.newBufferedWriter(dir.resolve("Faltungen.csv"))){
            csv.write("digits,limit,prime_count,width,candidates,stage_ns,cumulative_ns,primality_ns,probable_pairs\n");
            for(int digits:new int[]{100,250,500,1000,2000}){
                BigInteger start=BigInteger.TEN.pow(digits-1);
                BitSet live=new BitSet(WIDTH);live.set(0,WIDTH);
                BitSet sample=new BitSet(128);sample.set(0,128);
                int k=0;long total=0;List<BigInteger> reference=null;
                for(int limit:LIMITS){
                    long tick=System.nanoTime();
                    while(k<ps.length&&ps[k]<=limit){
                        int p=ps[k++],r=start.mod(BigInteger.valueOf(p)).intValueExact();
                        strike(live,WIDTH,p,r);
                    }
                    long ns=System.nanoTime()-tick;total+=ns;
                    sample=live.get(0,128);
                    validate(start,sample,128,ps,limit);
                    if(limit==997){
                        var w=LilaTwinFaltungen.of(997);
                        var cursor=new LilaTwinPeriodenWanderer(w,start);
                        for(int j=live.nextSetBit(0);j>=0;j=live.nextSetBit(j+1)){
                            check(cursor.address().equals(start.add(BigInteger.valueOf(j))));cursor.advance();
                        }
                        check(cursor.address().compareTo(start.add(BigInteger.valueOf(WIDTH)))>=0);
                    }
                    tick=System.nanoTime();List<BigInteger> pairs=new ArrayList<>();
                    for(int j=live.nextSetBit(0);j>=0;j=live.nextSetBit(j+1)){
                        BigInteger x=start.add(BigInteger.valueOf(j));
                        if(x.isProbablePrime(128)&&x.add(TWO).isProbablePrime(128))pairs.add(x);
                    }
                    long primeNs=System.nanoTime()-tick;
                    if(reference==null)reference=pairs;else check(reference.equals(pairs));
                    csv.write(digits+","+limit+","+k+","+WIDTH+","+live.cardinality()+","+ns+","+total+","+primeNs+","+pairs.size()+"\n");csv.flush();
                    System.out.println("digits="+digits+" limit="+limit+" candidates="+live.cardinality()+" pairs="+pairs.size()+" PASS");
                }
                try(var out=Files.newBufferedWriter(dir.resolve("ProbableTwins-"+digits+".csv"))){
                    out.write("left,right\n");for(BigInteger x:reference)out.write(x+","+x.add(TWO)+"\n");
                }
            }
        }
        Files.writeString(dir.resolve("Bericht.txt"),"Java "+Runtime.version()+"\nSingle worker, one fixed 100000-position window per digit size. Incremental segmented twin sieve: nested surviving sets, not full genealogical rank storage. Prime generation excluded from timings. Each stage checked on first 128 positions by independent modular oracle; 997 stage checked over full window against existing cursor. Probable pair lists identical across depths. Certainty 128; no certificates. One exploratory timing per configuration, not a benchmark.\n");
        Files.writeString(dir.resolve("Status.txt"),"PASS\n");System.out.println("PASS: "+dir);
    }
}
