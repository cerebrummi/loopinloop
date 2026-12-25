import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import java.io.*;

public final class LilaTwinFaltungenLabor {
    static final BigInteger ONE=BigInteger.ONE,TWO=BigInteger.TWO;
    static final int N=256,TRIALS=3;
    static volatile BigInteger sink;
    static void check(boolean b){if(!b)throw new AssertionError();}
    static BigInteger rank(Random r,BigInteger n){
        BigInteger k;do{k=new BigInteger(n.bitLength(),r);}while(k.compareTo(n)>=0);return k;
    }
    static BigInteger[] run(int mode,LilaTwinFaltungen w,LilaTwinGenealogy g,BigInteger[] starts,BigInteger[] ranks){
        BigInteger[] out=new BigInteger[N];
        BigInteger x=starts[0];
        for(int i=0;i<N;i++){
            out[i]=switch(mode){
                case 0 -> w.next(starts[i]);
                case 1 -> w.next(x);
                case 2 -> g.address(starts[i].divide(w.period),ranks[i]);
                default -> throw new AssertionError();
            };
            x=out[i].add(ONE);
        }
        sink=out[N-1];return out;
    }
    static boolean admissible(BigInteger x,BigInteger p){
        return x.gcd(p).equals(ONE)&&x.add(TWO).gcd(p).equals(ONE);
    }
    public static void main(String[] args)throws Exception{
        Path root=Path.of("messungen");Files.createDirectories(root);
        Path dir=Files.createTempDirectory(root,"LilaTwinFaltungenLabor-");
        Files.writeString(dir.resolve("Status.txt"),"RUNNING\n");
        Random rng=new Random(20261225);
        String[] names={"RandomSuccessor","SequentialSuccessor","GenealogicalAccess"};
        try(var csv=Files.newBufferedWriter(dir.resolve("Vergleich.csv"))){
            csv.write("prime,address_exponent,method,trial,operations,elapsed_ns\n");
            for(int p:new int[]{19,47,97}){
                var w=LilaTwinFaltungen.of(p);var g=new LilaTwinGenealogy(p);
                for(int exp:new int[]{20,50,100,1000}){
                    BigInteger base=BigInteger.TEN.pow(exp);
                    BigInteger[] starts=new BigInteger[N],ranks=new BigInteger[N];
                    for(int i=0;i<N;i++){starts[i]=base.add(new BigInteger(base.bitLength()-1,rng));ranks[i]=rank(rng,g.count());}
                    for(int mode=0;mode<3;mode++){
                        var out=run(mode,w,g,starts,ranks);
                        for(int i=0;i<N;i++){
                            check(admissible(out[i],w.period));
                            if(mode==2){
                                check(out[i].divide(w.period).equals(starts[i].divide(w.period)));
                                check(g.rank(out[i].mod(w.period)).equals(ranks[i]));
                            }else{
                                BigInteger x=mode==0?starts[i]:i==0?starts[0]:out[i-1].add(ONE);
                                while(!admissible(x,w.period))x=x.add(ONE);
                                check(x.equals(out[i]));
                            }
                        }
                    }
                    for(int t=0;t<TRIALS;t++)for(int j=0;j<3;j++){
                        int mode=(j+t)%3;long tick=System.nanoTime();
                        run(mode,w,g,starts,ranks);long elapsed=System.nanoTime()-tick;
                        csv.write(p+","+exp+","+names[mode]+","+(t+1)+","+N+","+elapsed+"\n");
                    }
                    csv.flush();System.out.println("p="+p+" exponent="+exp+" PASS");
                }
            }
        }
        int[] ps={3,5,7,11,13,17,19,23,29,31,37,41,43,47,53,59,61,67,71,73,79,83,89,97};
        int checks=0;
        for(int i=1;i<ps.length;i++){
            var parent=new LilaTwinGenealogy(ps[i-1]);var child=new LilaTwinGenealogy(ps[i]);
            BigInteger radix=BigInteger.valueOf(ps[i]-2);
            for(int j=0;j<128;j++){
                BigInteger k=rank(rng,parent.count()),r=parent.residue(k);
                Set<BigInteger> seen=new HashSet<>();
                for(int d=0;d<ps[i]-2;d++){
                    BigInteger cr=child.residue(k.multiply(radix).add(BigInteger.valueOf(d)));
                    check(cr.mod(parent.period()).equals(r));check(admissible(cr,child.period()));check(seen.add(cr));checks++;
                }
                for(int d=0;d<ps[i];d++){
                    BigInteger x=r.add(parent.period().multiply(BigInteger.valueOf(d)));
                    check(seen.contains(x)==admissible(x,child.period()));
                }
            }
        }
        var w=LilaTwinFaltungen.of(97);
        BigInteger x=BigInteger.TEN.pow(99),end=BigInteger.TEN.pow(100);
        int examined=0,left=0,found=0;long tick=System.nanoTime();
        try(var out=Files.newBufferedWriter(dir.resolve("ProbableTwins.csv"))){
            out.write("left,right,certainty\n");
            while(examined<100000 && found<3){
                x=w.next(x);if(x.add(TWO).compareTo(end)>=0)break;
                examined++;
                if(x.isProbablePrime(128)){
                    left++;
                    if(x.add(TWO).isProbablePrime(128)){
                        found++;out.write(x+","+x.add(TWO)+",128\n");out.flush();
                    }
                }
                x=x.add(ONE);
            }
        }
        long elapsed=System.nanoTime()-tick;
        Files.writeString(dir.resolve("Bericht.txt"),"Java "+Runtime.version()+"\nSeed 20261225; single worker; 256 operations per trial; one validation run and three rotated timed trials.\nMethods perform different tasks, not interchangeable benchmarks.\nAddress exponents 20,50,100,1000; wheel primes 19,47,97.\nGenealogical child checks "+checks+"\n100-digit search from 10^99, wheel 97#, limit 100000 candidates or 3 probable pairs.\nExamined "+examined+"; probable left "+left+"; probable pairs "+found+"; elapsed_ns "+elapsed+"\nProbable primality only, not certificates. Retained heap not measured.\n");
        Files.writeString(dir.resolve("Status.txt"),"PASS\n");
        System.out.println("PASS: "+dir+"; probable pairs="+found+"; candidates="+examined);
    }
}
