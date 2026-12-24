import java.math.BigInteger;
import java.util.*;
import java.nio.file.*;
public final class LilaConversionBoardLabor {
    static final int N=100000;
    static volatile long sink;
    static void equal(int[] a,int[] b){if(!Arrays.equals(a,b))throw new AssertionError("Mismatch");}
    static void test(LilaConversionBoard b,int[] d,int[] r){
        equal(d,b.garner(r,false));equal(d,b.garner(r,true));equal(r,b.horner(d));
    }
    public static void main(String[] args)throws Exception{
        long start=System.nanoTime();var b=new LilaConversionBoard();long init=System.nanoTime()-start;
        Random rng=new Random(20261224);
        int[][] d=new int[N][],r=new int[N][];
        for(int i=0;i<N;i++){
            var x=new BigInteger(96,rng);d[i]=LilaLatisses.digits(x);r[i]=LilaLatisses.residues(x);test(b,d[i],r[i]);
            int[] arbitrary=new int[LilaLatisses.size()];
            for(int j=0;j<arbitrary.length;j++)arbitrary[j]=rng.nextInt(LilaLatisses.prime(j));
            test(b,LilaLatisses.garner(arbitrary),arbitrary);
        }
        for(var x:new BigInteger[]{BigInteger.ZERO,LilaLatisses.LIMIT.subtract(BigInteger.ONE)})test(b,LilaLatisses.digits(x),LilaLatisses.residues(x));
        System.out.println("PASS: 200000 random cases plus boundaries");
        String[] names={"Garner","GarnerFull","GarnerCompact","Horner","HornerBoard"};
        StringBuilder csv=new StringBuilder("method,trial,operations,elapsed_ns,checksum\n");
        for(int t=-2;t<7;t++)for(int k=0;k<names.length;k++){
            int m=Math.floorMod(k+t,names.length);long sum=0;start=System.nanoTime();
            for(int i=0;i<N;i++){
                int[] z=switch(m){case 0->LilaLatisses.garner(r[i]);case 1->b.garner(r[i],false);case 2->b.garner(r[i],true);case 3->LilaLatisses.toResidues(d[i]);default->b.horner(d[i]);};
                for(int v:z)sum+=v;
            }
            long ns=System.nanoTime()-start;sink=sum;
            if(t>=0){csv.append(names[m]+","+(t+1)+","+N+","+ns+","+sum+"\n");System.out.println(names[m]+" "+ns/1e6+" ms");}
        }
        Path out=Files.createTempDirectory(Path.of("messungen"),"LilaConversionBoardLabor-");
        Files.writeString(out.resolve("Vergleich.csv"),csv);
        Files.writeString(out.resolve("Bericht.txt"),"PASS\n"+b.payload()+"\nInitialization ns: "+init+"\nJava "+System.getProperty("java.version")+" | "+System.getProperty("os.name")+"\nSingle worker, 2 warmups, 7 rotated trials, seed 20261224. Payload excludes object overhead.\n");
        System.out.println(out.toAbsolutePath());
    }
}
