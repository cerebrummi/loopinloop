import java.nio.file.*;
import java.util.*;
public final class LilaPOSLabor {
 record Event(int p,long n){}
 static int gcd(int a,int b){while(b!=0){int t=a%b;a=b;b=t;}return a;}
 static int inv(int a,int m){long t=0,u=1;int r=m,s=a%m;while(s!=0){int q=r/s,z=r%s;r=s;s=z;long v=t-q*u;t=u;u=v;}if(r!=1)throw new AssertionError();return (int)Math.floorMod(t,(long)m);}
 static boolean prime(int p){if(p<2)return false;for(int d=2;d<=p/d;d++)if(p%d==0)return false;return true;}
 static String signature(int[] ps,int[] inverses,int w,int r,int count){
 Event[] es=new Event[count];
 for(int i=0;i<count;i++){long m=(long)r*inverses[i]%w;if(m<=1)m+=w;es[i]=new Event(ps[i],ps[i]*m);}
 Arrays.sort(es,Comparator.comparingLong(Event::n).thenComparingInt(Event::p));
 StringBuilder s=new StringBuilder();long last=-1;
 for(Event e:es){s.append(e.n()==last?'=':';').append(e.p());last=e.n();}
 return s.toString();
 }
 public static void main(String[] args)throws Exception{
 int max=args.length==0?283:Integer.parseInt(args[0]);
 if(max<17||max>10000)throw new IllegalArgumentException("bound");
 Path out=Files.createTempDirectory(Path.of("messungen"),"LilaPOSLabor-");
 try(var csv=Files.newBufferedWriter(out.resolve("Fingerprint.csv"));var summary=Files.newBufferedWriter(out.resolve("Summary.csv"))){
 csv.write("wheel,bound,prime_count,envelopes,distinct_orders,largest_family,colliding_pairs\n");
 summary.write("wheel,first_unique_bound,previous_bound,previous_distinct,checked_bound\n");
 for(int w:new int[]{6,30,210,2310,30030}){
 int[] rs=java.util.stream.IntStream.range(1,w).filter(r->gcd(r,w)==1).toArray();
 int[] ps=java.util.stream.IntStream.rangeClosed(2,max).filter(p->prime(p)&&w%p!=0).toArray();
 int[] inverses=Arrays.stream(ps).map(p->inv(p,w)).toArray();
 int prev=0,previousDistinct=1,found=0;
 for(int k=1;k<=ps.length;k++){
 Map<String,Integer> groups=new HashMap<>();
 for(int r:rs)groups.merge(signature(ps,inverses,w,r,k),1,Integer::sum);
 int distinct=groups.size(),largest=0;long pairs=0;
 for(int n:groups.values()){largest=Math.max(largest,n);pairs+=(long)n*(n-1)/2;}
 if(distinct<previousDistinct)throw new AssertionError("partition coarsened");
 csv.write(w+","+ps[k-1]+","+k+","+rs.length+","+distinct+","+largest+","+pairs+"\n");
 if(distinct==rs.length){found=ps[k-1];break;}
 prev=ps[k-1];previousDistinct=distinct;
 }
 // Independent direct scan verifies every birth at the decisive bound (or final bound).
 int bound=found==0?max:found;
 for(int r:rs)for(int i=0;i<ps.length&&ps[i]<=bound;i++){
 int p=ps[i];long n=r;while(n<=p||n%p!=0)n+=w;
 long m=(long)r*inverses[i]%w;if(m<=1)m+=w;
 if(n!=p*m)throw new AssertionError("birth mismatch");
 }
 summary.write(w+","+found+","+prev+","+previousDistinct+","+bound+"\n");
 System.out.println("PASS "+w+" first unique bound "+found);
 }
 }
 Files.writeString(out.resolve("Bericht.txt"),"PASS. Exact weak orders with ties. Zero means no unique bound found within sample. All eligible prime prefixes tested until uniqueness. Independent direct birth checks at decisive bound. Single worker.\n");
 System.out.println(out.toAbsolutePath());
 }
}
