import java.nio.file.*;
import java.util.*;

public final class LilaHolesLabor {
    static final int LIMIT=1_000_000;
    static final int[] RAD={6,30,210,2310,30030};
    static int gcd(int a,int b){while(b!=0){int t=a%b;a=b;b=t;}return a;}
    static int[] reference(int n){
        int distinct=0,total=0,least=0;
        for(int p=2;p<=n/p;p++)if(n%p==0){
            if(least==0)least=p;distinct++;
            do{n/=p;total++;}while(n%p==0);
        }
        if(n>1){if(least==0)least=n;distinct++;total++;}
        return new int[]{distinct,total,least};
    }
    static int inverse(int a,int p){
        long t=0,u=1;int r=p,s=a%p;
        while(s!=0){int q=r/s,z=r%s;r=s;s=z;long v=t-q*u;t=u;u=v;}
        if(r!=1)throw new AssertionError("inverse");
        return (int)Math.floorMod(t,(long)p);
    }
    public static void main(String[] args)throws Exception{
        int limit=args.length==0?LIMIT:Integer.parseInt(args[0]);
        if(limit<30030||limit>LIMIT)throw new IllegalArgumentException("limit");
        BitSet composite=new BitSet(limit+1);
        for(int p=2;p<=limit/p;p++)if(!composite.get(p))for(int j=p*p;j<=limit;j+=p)composite.set(j);
        int[] primes=java.util.stream.IntStream.rangeClosed(2,limit).filter(p->!composite.get(p)).toArray();
        Path out=Files.createTempDirectory(Path.of("messungen"),"LilaHolesLabor-");
        try(var summary=Files.newBufferedWriter(out.resolve("Summary.csv"));
            var births=Files.newBufferedWriter(out.resolve("Births.csv"))){
            summary.write("wheel,residue,candidates,primes,semiprimes,squares,multiple_distinct,squarefree,mobius_positive,mobius_negative,liouville_positive,liouville_negative\n");
            births.write("wheel,residue,prime,first_divisible,first_composite_divisible,first_least_factor,composite_hits\n");
            for(int w:RAD){
                long checked=0;
                for(int r=1;r<w;r++)if(gcd(r,w)==1&&r<=limit){
                    int len=(limit-r)/w+1;
                    int[] remaining=new int[len],least=new int[len];
                    byte[] distinct=new byte[len],total=new byte[len];
                    for(int i=0;i<len;i++)remaining[i]=r+i*w;
                    for(int p:primes){
                        if(p>limit/p)break;
                        if(w%p==0)continue;
                        int k=(int)Math.floorMod(-(long)r*inverse(w,p),(long)p);
                        for(int i=k;i<len;i+=p)if(remaining[i]%p==0){
                            if(least[i]==0)least[i]=p;distinct[i]++;
                            do{remaining[i]/=p;total[i]++;}while(remaining[i]%p==0);
                        }
                    }
                    long pc=0,semi=0,squares=0,multi=0,sf=0,mp=0,mn=0,lp=0,ln=0;
                    TreeMap<Integer,long[]> events=new TreeMap<>();
                    for(int i=0;i<len;i++){
                        int n=r+i*w;
                        if(remaining[i]>1){int p=remaining[i];if(least[i]==0)least[i]=p;distinct[i]++;total[i]++;}
                        int[] ref=reference(n);
                        if(ref[0]!=distinct[i]||ref[1]!=total[i]||ref[2]!=least[i])throw new AssertionError("factor "+n);
                        checked++;
                        if(total[i]==1)pc++;
                        if(total[i]==2){semi++;if(distinct[i]==1)squares++;}
                        if(distinct[i]>1)multi++;
                        if(distinct[i]==total[i]){sf++;if((distinct[i]&1)==0)mp++;else mn++;}
                        if((total[i]&1)==0)lp++;else ln++;
                        // Record each distinct factor, including residual large factors.
                        int v=n;
                        for(int p:primes){
                            if(p>v/p)break;
                            if(v%p==0){event(events,p,n,least[i],total[i]);do{v/=p;}while(v%p==0);}
                        }
                        if(v>1)event(events,v,n,least[i],total[i]);
                    }
                    summary.write(w+","+r+","+len+","+pc+","+semi+","+squares+","+multi+","+sf+","+mp+","+mn+","+lp+","+ln+"\n");
                    for(var e:events.entrySet()){long[] a=e.getValue();if(a[3]==0)continue;births.write(w+","+r+","+e.getKey()+","+a[0]+","+a[1]+","+a[2]+","+a[3]+"\n");}
                }
                summary.flush();births.flush();System.out.println("PASS wheel "+w+" checked "+checked);
            }
        }
        Files.writeString(out.resolve("Bericht.txt"),"PASS. Limit "+limit+". All reduced residue classes through 13#. Includes 1 as squarefree with mu=lambda=1. Zero in birth columns means absent within finite range. Births distinguish first divisible, first composite divisible, and first composite with least factor p. Independent trial division checks all factor counts. Prime-only event rows omitted. Single worker.\n");
        System.out.println(out.toAbsolutePath());
    }
    static void event(Map<Integer,long[]> events,int p,int n,int least,int total){
        long[] a=events.computeIfAbsent(p,k->new long[4]);
        if(a[0]==0)a[0]=n;
        if(total>=2){if(a[1]==0)a[1]=n;if(least==p&&a[2]==0)a[2]=n;a[3]++;}
    }
}
