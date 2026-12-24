import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;

public final class LilaBloxLabor {
    static final int[] P={2,3,5,7,11,13,17,19,23,29};
    static volatile long sink;
    static int inverse(long p,int q){for(int i=1;i<q;i++)if((p%q)*i%q==1)return i;throw new AssertionError();}
    static long[] lift(long[] parent,long period,int q,boolean twin,int mode){
        int inv=inverse(period,q);
        int[] forbidden=new int[q],second=new int[q];
        for(int r=0;r<q;r++){forbidden[r]=Math.floorMod(-r*inv,q);second[r]=Math.floorMod(-(r+2)*inv,q);}
        long[] out=new long[Math.multiplyExact(parent.length,q-(twin?2:1))];
        int n=0;
        for(int k=0;k<q;k++)for(long r:parent){
            long x=r+k*period;
            boolean keep=switch(mode){
                case 0->x%q!=0&&(!twin||(x+2)%q!=0);
                case 1->{int a=(int)(r%q);yield k!=forbidden[a]&&(!twin||k!=second[a]);}
                default->throw new IllegalArgumentException();
            };
            if(keep)out[n++]=x;
        }
        if(n!=out.length)throw new AssertionError("count");
        return out;
    }
    static void holes(StringBuilder csv,int r,int width){
        int[] least=new int[width];
        int max=6*(width-1)+r;
        for(int p=2;p<=max/p;p++){
            boolean prime=true;for(int d=2;d<=p/d;d++)if(p%d==0){prime=false;break;}
            if(!prime||p==2||p==3)continue;
            int k=Math.floorMod(-r*inverse(6,p),p);
            for(int i=k;i<width;i+=p)if(6L*i+r!=p&&least[i]==0)least[i]=p;
        }
        Set<Integer> seen=new HashSet<>();
        for(int i=0;i<width;i++){
            int x=6*i+r,p=least[i],ref=0;
            for(int d=2;d<=x/d;d++)if(x%d==0){ref=d;break;}
            if(p!=ref)throw new AssertionError("hole "+x);
            if(p!=0&&seen.add(p))csv.append(r+","+i+","+x+","+p+"\n");
        }
    }
    public static void main(String[] args)throws Exception{
        Path out=Files.createTempDirectory(Path.of("messungen"),"LilaBloxLabor-");
        StringBuilder csv=new StringBuilder("prime,twin,method,trial,entries,elapsed_ns\n");
        for(boolean twin:new boolean[]{false,true}){
            long[] parent=twin?new long[]{5}:new long[]{1,5};long period=6;
            for(int q:new int[]{5,7,11,13,17,19}){
                long[] ref=lift(parent,period,q,twin,0);
                if(!Arrays.equals(ref,lift(parent,period,q,twin,1)))throw new AssertionError("lift");
                for(long r:ref)for(int p:P){if(p>q)break;if(r%p==0||(twin&&(r+2)%p==0))throw new AssertionError("unit");}
                for(int t=-2;t<5;t++)for(int j=0;j<2;j++){
                    int m=Math.floorMod(t+j,2);long start=System.nanoTime();long[] a=lift(parent,period,q,twin,m);long elapsed=System.nanoTime()-start;
                    if(!Arrays.equals(a,ref))throw new AssertionError("mismatch");sink=a.length;
                    if(t>=0)csv.append(q+","+twin+","+(m==0?"Direct":"ForbiddenIndex")+","+(t+1)+","+a.length+","+elapsed+"\n");
                }
                parent=ref;period*=q;System.out.println("PASS "+q+" twin="+twin+" count="+ref.length);
            }
        }
        StringBuilder holes=new StringBuilder("envelope,index,composite,least_prime_first_seen\n");
        holes(holes,5,10000);holes(holes,7,10000);
        Files.writeString(out.resolve("Vergleich.csv"),csv);
        Files.writeString(out.resolve("Holes.csv"),holes);
        Files.writeString(out.resolve("Bericht.txt"),"PASS. Canonical residues, full lifts through 19#, single worker, 2 warmups, 5 trials. Holes: first occurrence of least prime factor in each envelope; not first occurrence of any prime factor. Independent trial division checks all 20000 positions. Timings include allocation and table construction.\n");
        System.out.println(out.toAbsolutePath());
    }
}
