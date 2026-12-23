import java.nio.file.*;
import java.util.*;
public final class LilaTwinGapTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    static int gcd(int a,int b){while(b!=0){int t=a%b;a=b;b=t;}return a;}
    public static void main(String[] args)throws Exception{
        Path path=Path.of("Silo","TwinGap","LilaTwinGap-19-v1.bin");
        long begin=System.nanoTime();var w=LilaTwinGap.open(path);
        System.out.printf(Locale.ROOT,"Open: %.3f ms%n",(System.nanoTime()-begin)/1e6);
        int n=0,sum=0,max=0;
        for(int x=0;x<LilaTwinGap.PERIOD;x++){
            boolean expected=gcd(x,LilaTwinGap.PERIOD)==1&&gcd(x+2,LilaTwinGap.PERIOD)==1;
            if(expected){check(w.residue(n)==x);sum+=w.gap(n);max=Math.max(max,w.gap(n));n++;}
        }
        check(n==w.size()&&sum==LilaTwinGap.PERIOD);
        var pair=new PaarRad(LilaTwinGap.PERIOD,30);check(pair.size()==n);
        Path tmp=Files.createTempDirectory("lilatwingap-test");
        try{
            Path copy=tmp.resolve("wheel.bin");w.save(copy);var loaded=LilaTwinGap.load(copy);
            for(int i=0;i<n;i++){check(w.residue(i)==loaded.residue(i));check(w.gap(i)==loaded.gap(i));check(w.rankAtOrAfter(w.residue(i))==i);}
            byte[] data=Files.readAllBytes(copy);data[data.length-1]^=1;Files.write(copy,data);
            try{LilaTwinGap.load(copy);throw new AssertionError("Corruption accepted");}catch(java.io.IOException expected){}
        }finally{Files.deleteIfExists(tmp.resolve("wheel.bin"));Files.deleteIfExists(tmp);}
        System.out.println("PASS: exhaustive twin wheel, PaarRad count, roundtrip and corruption test");
        System.out.println("Candidates: "+n+"; max gap: "+max+"; bytes: "+Files.size(path));
    }
}
