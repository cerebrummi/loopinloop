import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
public final class LilaTwinPeriodenWandererLabor {
    static final int N=4096;
    static volatile BigInteger sink;
    static BigInteger[] run(LilaTwinFaltungen w,BigInteger start,int mode){
        BigInteger[] out=new BigInteger[N];
        if(mode==0){
            BigInteger x=start;
            for(int i=0;i<N;i++){out[i]=w.next(x);x=out[i].add(BigInteger.ONE);}
        }else{
            var cursor=new LilaTwinPeriodenWanderer(w,start);
            for(int i=0;i<N;i++){out[i]=cursor.address();if(i+1<N)cursor.advance();}
        }
        sink=out[N-1];return out;
    }
    public static void main(String[] args)throws Exception{
        LilaTwinPeriodenWanderer.main(args);
        Path root=Path.of("messungen");Files.createDirectories(root);
        Path dir=Files.createTempDirectory(root,"LilaTwinPeriodenWandererLabor-");
        Files.writeString(dir.resolve("Status.txt"),"RUNNING\n");
        try(var csv=Files.newBufferedWriter(dir.resolve("Vergleich.csv"))){
            csv.write("prime,exponent,method,trial,operations,elapsed_ns\n");
            for(int p:new int[]{19,47,97}){
                var w=LilaTwinFaltungen.of(p);
                for(int exp:new int[]{20,50,100,1000}){
                    BigInteger start=BigInteger.TEN.pow(exp).divide(w.period).multiply(w.period).add(w.period).subtract(BigInteger.valueOf(100));
                    if(!Arrays.equals(run(w,start,0),run(w,start,1)))throw new AssertionError();
                    for(int t=0;t<3;t++)for(int j=0;j<2;j++)run(w,start,(j+t)%2);
                    for(int t=0;t<7;t++)for(int j=0;j<2;j++){
                        int mode=(j+t)%2;long tick=System.nanoTime();run(w,start,mode);long ns=System.nanoTime()-tick;
                        csv.write(p+","+exp+","+(mode==0?"Absolute":"LocalCursor")+","+(t+1)+","+N+","+ns+"\n");
                    }
                    csv.flush();System.out.println("p="+p+" exponent="+exp+" PASS");
                }
            }
        }
        Files.writeString(dir.resolve("Bericht.txt"),"Java "+Runtime.version()+"\nSingle worker; 4096 absolute addresses per trial; 3 warmups, 7 rotated trials. Both methods return identical arrays before timing. Starts 100 positions before a period boundary. Setup, address reconstruction and array allocation included. No primality testing or retained heap measurement.\n");
        Files.writeString(dir.resolve("Status.txt"),"PASS\n");
        System.out.println("PASS: "+dir);
    }
}
