import java.math.BigInteger;
import java.nio.file.*;
import java.nio.channels.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class LilaTwinExpedition2000 {
    static final BigInteger START=BigInteger.TEN.pow(1999), TWO=BigInteger.TWO;
    static final int WIDTH=100000, WINDOWS=1000, WORKERS=17, LIMIT=10000000;
    static final Path DIR=Path.of("messungen","LilaTwinExpedition2000-v1");
    static final String HEADER="left,right";
    static int[] primes, residues;
    static final AtomicInteger completed=new AtomicInteger();
    static void check(boolean b){if(!b)throw new AssertionError();}
    static BitSet filter(int index,int width,int limit){
        BitSet live=new BitSet(width);live.set(0,width);
        long offset=(long)index*WIDTH;
        for(int i=0;i<primes.length&&primes[i]<=limit;i++){
            int p=primes[i],r=(int)((residues[i]+offset)%p);
            LilaTwinTiefenExpedition.strike(live,width,p,r);
        }
        return live;
    }
    static void test(){
        check(primes.length==664579);
        for(int index:new int[]{0,1,999}){
            BigInteger start=START.add(BigInteger.valueOf((long)index*WIDTH));
            BitSet live=filter(index,WIDTH,997);
            var cursor=new LilaTwinPeriodenWanderer(LilaTwinFaltungen.of(997),start);
            for(int j=live.nextSetBit(0);j>=0;j=live.nextSetBit(j+1)){
                check(cursor.address().equals(start.add(BigInteger.valueOf(j))));cursor.advance();
            }
            check(cursor.address().compareTo(start.add(BigInteger.valueOf(WIDTH)))>=0);
            LilaTwinTiefenExpedition.validate(start,filter(index,128,LIMIT),128,primes,LIMIT);
        }
        System.out.println("Reference checks PASS");
    }
    static Path file(int i){return DIR.resolve(String.format("window-%04d.csv",i));}
    static void atomic(Path dest,String value)throws Exception{
        Path tmp=dest.resolveSibling(dest.getFileName()+".tmp");
        Files.writeString(tmp,value);
        try(var ch=FileChannel.open(tmp,StandardOpenOption.WRITE)){ch.force(true);}
        Files.move(tmp,dest,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
    }
    static void validateFile(int index)throws Exception{
        var lines=Files.readAllLines(file(index));
        check(lines.size()>=2&&lines.get(0).equals(HEADER));
        BigInteger start=START.add(BigInteger.valueOf((long)index*WIDTH)),end=start.add(BigInteger.valueOf(WIDTH)),prev=start.subtract(BigInteger.ONE);
        for(int j=1;j<lines.size()-1;j++){
            String[] a=lines.get(j).split(",",-1);check(a.length==2);
            BigInteger x=new BigInteger(a[0]),y=new BigInteger(a[1]);
            check(x.compareTo(start)>=0&&x.compareTo(end)<0&&x.compareTo(prev)>0&&y.equals(x.add(TWO)));
            check(x.isProbablePrime(128)&&y.isProbablePrime(128));prev=x;
        }
        check(lines.getLast().equals("# COMPLETE "+index+" "+(lines.size()-2)));
    }
    static void runWindow(int index)throws Exception{
        if(Files.exists(file(index))){validateFile(index);completed.incrementAndGet();return;}
        BigInteger start=START.add(BigInteger.valueOf((long)index*WIDTH));
        BitSet live=filter(index,WIDTH,LIMIT);
        StringBuilder out=new StringBuilder(HEADER+"\n");int pairs=0;
        for(int j=live.nextSetBit(0);j>=0;j=live.nextSetBit(j+1)){
            BigInteger x=start.add(BigInteger.valueOf(j)),y=x.add(TWO);
            if(x.isProbablePrime(128)&&y.isProbablePrime(128)){
                out.append(x).append(',').append(y).append('\n');pairs++;
                atomic(DIR.resolve("found-"+index+"-"+j+".csv"),HEADER+"\n"+x+","+y+"\n");
                System.out.println("FOUND probable twin: offset "+((long)index*WIDTH+j));
            }
        }
        out.append("# COMPLETE ").append(index).append(' ').append(pairs).append('\n');
        atomic(file(index),out.toString());
        System.out.println("Window "+index+" candidates="+live.cardinality()+" pairs="+pairs+" completed="+completed.incrementAndGet()+"/"+WINDOWS);
    }
    public static void main(String[] args)throws Exception{
        Files.createDirectories(DIR);
        try(var channel=FileChannel.open(DIR.resolve("run.lock"),StandardOpenOption.CREATE,StandardOpenOption.WRITE);
            var lock=channel.tryLock()){
            if(lock==null)throw new IllegalStateException("Expedition already running");
            atomic(DIR.resolve("Status.txt"),"RUNNING\n");
            primes=LilaTwinTiefenExpedition.primes(LIMIT);residues=new int[primes.length];
            for(int i=0;i<primes.length;i++)residues[i]=START.mod(BigInteger.valueOf(primes[i])).intValueExact();
            test();
            if(args.length==1&&args[0].equals("--test")){System.out.println("TEST PASS");return;}
            atomic(DIR.resolve("Bericht.txt"),"Start 10^1999; 1000 windows of 100000 left endpoints; 17 workers; primes <=10000000; certainty 128; probable primes only. Completed windows are atomic CSV files with completion footer. Right endpoint may exceed window. Java "+Runtime.version()+"\n");
            try(var pool=Executors.newFixedThreadPool(WORKERS)){
                var tasks=new ArrayList<Future<?>>();
                for(int i=0;i<WINDOWS;i++){final int index=i;tasks.add(pool.submit(()->{runWindow(index);return null;}));}
                for(var f:tasks)f.get();
            }
            check(completed.get()==WINDOWS);
            StringBuilder all=new StringBuilder(HEADER+"\n");
            for(int i=0;i<WINDOWS;i++){
                var lines=Files.readAllLines(file(i));
                for(int j=1;j<lines.size()-1;j++)all.append(lines.get(j)).append('\n');
            }
            atomic(DIR.resolve("ProbableTwins.csv"),all.toString());
            atomic(DIR.resolve("Status.txt"),"PASS\n");
            System.out.println("PASS: "+DIR);
        }
    }
}
