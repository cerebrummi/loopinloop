import java.nio.file.*;
import java.util.*;
import java.util.stream.IntStream;

public final class LilaPOSAll {
 static boolean prime(int p){if(p<2)return false;for(int d=2;d<=p/d;d++)if(p%d==0)return false;return true;}
 static int gcd(int a,int b){while(b!=0){int t=a%b;a=b;b=t;}return a;}
 static int inv(int a,int m){long t=0,u=1;int r=m,s=a%m;while(s!=0){int q=r/s,z=r%s;r=s;s=z;long v=t-q*u;t=u;u=v;}if(r!=1)throw new AssertionError();return (int)Math.floorMod(t,(long)m);}
 static long birth(int r,int p,int inverse,int w){long m=(long)r*inverse%w;return p*(m==0?w:m==1?w+1L:m);}
 static long direct(int r,int p,int w){long n=r;while(n<=p||n%p!=0)n+=w;return n;}
 static String signature(int r,int[] ps,int k,int w){StringBuilder s=new StringBuilder();for(int i=0;i<=k;i++)for(int j=0;j<i;j++)s.append(Long.compare(direct(r,ps[i],w),direct(r,ps[j],w))+1);return s.toString();}
 static void check(boolean b,String msg){if(!b)throw new AssertionError(msg);}
 public static void main(String[] args)throws Exception{
 int max=args.length==0?223092870:Integer.parseInt(args[0]);
 check(max>=6&&max<=223092870,"wheel limit");
 Files.createDirectories(Path.of("messungen"));
 Path out=Files.createTempDirectory(Path.of("messungen"),"LilaPOSAll-");
 Files.writeString(out.resolve("Status.txt"),"RUNNING\n");
 System.out.println(out.toAbsolutePath());
 Thread watchdog=new Thread(()->{try{Thread.sleep(165*60*1000L);Runtime.getRuntime().halt(124);}catch(InterruptedException ignored){}});
 watchdog.setDaemon(true);watchdog.start();
 try(var csv=Files.newBufferedWriter(out.resolve("Refinement.csv"));var last=Files.newBufferedWriter(out.resolve("LastFamilies.csv"))){
 csv.write("wheel,bound,prime_count,distinct_L,distinct_M,distinct_all,shared_orders,unresolved,colliding_pairs,elapsed_ms\n");
 last.write("wheel,bound,family,residue,gcd\n");
 int w=6;
 for(int q:new int[]{1,5,7,11,13,17,19,23}){
 if((long)w*q>max)break;w*=q;final int wheel=w;
 int[] ps=IntStream.rangeClosed(2,283).filter(p->prime(p)&&wheel%p!=0).toArray();
 int[] iv=Arrays.stream(ps).map(p->inv(p,wheel)).toArray();
 int[] active=new int[w],family=new int[w];long[] keys=new long[w];
 for(int i=0;i<w;i++)active[i]=i;
 BitSet isL=new BitSet(w);for(int i=1;i<w;i++)if(gcd(i,w)==1)isL.set(i);
 int size=w,solL=0,solM=0,prev=0;
 for(int k=0;k<ps.length;k++){
 long start=System.nanoTime();final int kk=k,nn=size;
 IntStream.range(0,nn).parallel().forEach(i->{int r=active[i],rank=0;long n=birth(r,ps[kk],iv[kk],wheel);
 for(int j=0;j<kk;j++){long b=birth(r,ps[j],iv[j],wheel);rank+=n>b?2:n==b?1:0;}
 long group=(long)family[i]*(2*kk+1)+rank;check(group<=0xffffffffL,"key overflow");
 keys[i]=((group<<32)|(r&0xffffffffL))^Long.MIN_VALUE;});
 Arrays.parallelSort(keys,0,size);
 int rem=0,groups=0,dl=0,dm=0,shared=0;long pairs=0;
 for(int i=0;i<size;){int j=i+1;while(j<size&&(keys[j]>>>32)==(keys[i]>>>32))j++;
 int n=j-i;boolean l=false,m=false;for(int t=i;t<j;t++){if(isL.get((int)keys[t]))l=true;else m=true;}
 if(n==1){if(l)solL++;else solM++;}else{
 if(l)dl++;if(m)dm++;if(l&&m)shared++;
 for(int t=i;t<j;t++){active[rem]=(int)keys[t];family[rem++]=groups;}
 groups++;pairs+=(long)n*(n-1)/2;
 }i=j;}
 size=rem;dl+=solL;dm+=solM;int distinct=dl+dm-shared;
 check(distinct==solL+solM+groups&&distinct>=prev&&solL+solM+size==w,"partition");prev=distinct;
 if(w<=2310){Map<String,Integer> ref=new HashMap<>();for(int r=0;r<w;r++){check(birth(r,ps[k],iv[k],w)==direct(r,ps[k],w),"birth");ref.merge(signature(r,ps,k,w),isL.get(r)?1:2,(a,b)->a|b);}
 int rl=0,rm=0,rs=0;for(int v:ref.values()){if((v&1)!=0)rl++;if((v&2)!=0)rm++;if(v==3)rs++;}
 check(ref.size()==distinct&&rl==dl&&rm==dm&&rs==shared,"independent orders");}
 csv.write(w+","+ps[k]+","+(k+1)+","+dl+","+dm+","+distinct+","+shared+","+size+","+pairs+","+(System.nanoTime()-start)/1000000+"\n");csv.flush();
 if(size<=1000){for(int i=0;i<size;i++)last.write(w+","+ps[k]+","+family[i]+","+active[i]+","+gcd(active[i],w)+"\n");last.flush();}
 System.out.println(w+" p="+ps[k]+" unresolved="+size+" shared="+shared);
 if(size==2){check(active[0]==0&&active[1]==w/2&&groups==1,"terminal pair");break;}
 }
 check(size==2,"bound exhausted");
 }
 }
 Files.writeString(out.resolve("Status.txt"),"PASS\n");
 }
}
