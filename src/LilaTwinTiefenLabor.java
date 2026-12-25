import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
public final class LilaTwinTiefenLabor {
    static final BigInteger ONE=BigInteger.ONE,TWO=BigInteger.TWO;
    static final int WIDTH=100000;
    record Result(int candidates,int left,List<BigInteger> pairs,long ns){}
    static Result search(LilaTwinFaltungen w,BigInteger start){
        long t=System.nanoTime();
        BigInteger end=start.add(BigInteger.valueOf(WIDTH));
        var cursor=new LilaTwinPeriodenWanderer(w,start);
        int candidates=0,left=0;List<BigInteger> pairs=new ArrayList<>();
        for(BigInteger x=cursor.address();x.compareTo(end)<0;x=cursor.address()){
            candidates++;
            if(x.isProbablePrime(128)){left++;if(x.add(TWO).isProbablePrime(128))pairs.add(x);}
            cursor.advance();
        }
        return new Result(candidates,left,pairs,System.nanoTime()-t);
    }
    static void validate(LilaTwinFaltungen w,BigInteger start){
        BigInteger end=start.add(BigInteger.valueOf(WIDTH));
        var cursor=new LilaTwinPeriodenWanderer(w,start);
        BigInteger next=cursor.address();
        for(BigInteger x=start;x.compareTo(end)<0;x=x.add(ONE)){
            boolean ok=x.gcd(w.period).equals(ONE)&&x.add(TWO).gcd(w.period).equals(ONE);
            if(ok!=x.equals(next))throw new AssertionError("Candidate mismatch");
            if(ok){cursor.advance();next=cursor.address();}
        }
    }
    public static void main(String[] args)throws Exception{
        int[] ps={19,47,97,199,499,997};
        var wheels=new LilaTwinFaltungen[ps.length];
        for(int i=0;i<ps.length;i++)wheels[i]=LilaTwinFaltungen.of(ps[i]);
        Path root=Path.of("messungen");Files.createDirectories(root);
        Path dir=Files.createTempDirectory(root,"LilaTwinTiefenLabor-");
        Files.writeString(dir.resolve("Status.txt"),"RUNNING\n");
        try(var csv=Files.newBufferedWriter(dir.resolve("Vergleich.csv"));var pairs=Files.newBufferedWriter(dir.resolve("ProbableTwins.csv"))){
            csv.write("prime,exponent,trial,width,candidates,probable_left,pairs,elapsed_ns\n");
            pairs.write("exponent,left,right\n");
            for(int exp:new int[]{20,99}){
                BigInteger start=BigInteger.TEN.pow(exp);
                List<BigInteger> reference=null;
                for(int i=0;i<ps.length;i++){
                    validate(wheels[i],start);
                    Result r=search(wheels[i],start);
                    if(reference==null)reference=r.pairs();
                    else if(!reference.equals(r.pairs()))throw new AssertionError("Pair mismatch");
                }
                for(BigInteger x:reference)pairs.write(exp+","+x+","+x.add(TWO)+"\n");
                pairs.flush();
                for(int t=0;t<3;t++)for(int j=0;j<ps.length;j++){
                    int i=(j+t)%ps.length;Result r=search(wheels[i],start);
                    if(!reference.equals(r.pairs()))throw new AssertionError("Pair mismatch");
                    csv.write(ps[i]+","+exp+","+(t+1)+","+WIDTH+","+r.candidates()+","+r.left()+","+r.pairs().size()+","+r.ns()+"\n");
                    csv.flush();System.out.println("p="+ps[i]+" exponent="+exp+" trial="+(t+1)+" PASS");
                }
            }
        }
        Files.writeString(dir.resolve("Bericht.txt"),"Java "+Runtime.version()+"\nSingle worker; six wheel depths; two fixed windows of 100000 left positions; right partner may lie outside window. One validation and warmup search, three rotated timed searches. Independent exhaustive gcd candidate validation; probable twin lists compared across depths. Wheel construction excluded; cursor setup and primality tests included. Certainty 128, no certificates. No retained heap measurement.\n");
        Files.writeString(dir.resolve("Status.txt"),"PASS\n");System.out.println("PASS: "+dir);
    }
}
