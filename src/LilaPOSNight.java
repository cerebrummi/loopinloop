import java.nio.file.*;
import java.util.*;
public final class LilaPOSNight {
 static boolean prime(int p){if(p<2)return false;for(int d=2;d<=p/d;d++)if(p%d==0)return false;return true;}
 static int inv(int a,int m){long t=0,u=1;int r=m,s=a%m;while(s!=0){int q=r/s,z=r%s;r=s;s=z;long v=t-q*u;t=u;u=v;}if(r!=1)throw new AssertionError();return (int)Math.floorMod(t,(long)m);}
 static long birth(int r,int p,int inv,int w){long m=(long)r*inv%w;return p*(m==1?w+1L:m);}
 public static void main(String[] args)throws Exception{
 int max=args.length==0?223092870:Integer.parseInt(args[0]);
 Path out=Files.createTempDirectory(Path.of("messungen"),"LilaPOSNight-");
 System.out.println(out.toAbsolutePath());
 Files.writeString(out.resolve("Status.txt"),"RUNNING\n");
 Thread watchdog=new Thread(()->{try{Thread.sleep(165*60*1000L);System.err.println("Time limit; completed rows retained.");Runtime.getRuntime().halt(124);}catch(InterruptedException ignored){}});
 watchdog.setDaemon(true);watchdog.start();
 int[] residues={1,5};int w=6;
 try(var csv=Files.newBufferedWriter(out.resolve("Refinement.csv"));var last=Files.newBufferedWriter(out.resolve("LastPairs.csv"))){
 csv.write("wheel,bound,prime_count,envelopes,distinct_orders,unresolved,largest_family,colliding_pairs,elapsed_ms\n");
 last.write("wheel,bound,residue_a,residue_b\n");
 for(int q:new int[]{0,5,7,11,13,17,19,23}){
 if(q!=0){if((long)w*q>max)break;int[] next=new int[Math.multiplyExact(residues.length,q-1)];int n=0;for(int k=0;k<q;k++)for(int r:residues){int x=r+k*w;if(x%q!=0)next[n++]=x;}if(n!=next.length)throw new AssertionError("lift");residues=next;w*=q;}
 final int wheel=w;
 int[] ps=java.util.stream.IntStream.rangeClosed(2,283).filter(p->prime(p)&&wheel%p!=0).toArray();
 int[] iv=Arrays.stream(ps).map(p->inv(p,wheel)).toArray();
 int[] active=residues.clone(),family=new int[active.length];int size=active.length,resolved=0,previous=1;
 long[] keys=new long[size];
 for(int k=0;k<ps.length&&size>0;k++){
 long start=System.nanoTime();final int kk=k,ww=w,nn=size;
 java.util.stream.IntStream.range(0,nn).parallel().forEach(i->{
 int r=active[i],rank=0;long n=birth(r,ps[kk],iv[kk],ww);
 for(int j=0;j<kk;j++){long b=birth(r,ps[j],iv[j],ww);rank+=n>b?2:n==b?1:0;}
 // Within an existing weak order, rank uniquely identifies the insertion slot, including ties.
 long group=(long)family[i]*(2*kk+1)+rank;
 if(group>0xffffffffL)throw new AssertionError("key overflow");
 keys[i]=((group<<32)|(r&0xffffffffL))^Long.MIN_VALUE;
 });
 Arrays.parallelSort(keys,0,size);
 int groups=0,remaining=0,largest=1;long pairs=0;
 for(int i=0;i<size;){int j=i+1;long key=keys[i]>>>32;while(j<size&&(keys[j]>>>32)==key)j++;
 int n=j-i;groups++;largest=Math.max(largest,n);pairs+=(long)n*(n-1)/2;
 if(n==1)resolved++;else{for(int t=i;t<j;t++){active[remaining]=(int)keys[t];family[remaining++]=groups-1;}if(n==2&&size<=100)last.write(w+","+ps[k]+","+(int)keys[i]+","+(int)keys[i+1]+"\n");}
 i=j;}
 size=remaining;int distinct=resolved+groups; // groups includes newly resolved singletons: subtract them using old resolved count below
 distinct=resolved; // count unresolved groups independently
 for(int i=0;i<size;i++)if(i==0||family[i]!=family[i-1])distinct++;
 if(distinct<previous||resolved+size!=residues.length)throw new AssertionError("partition");previous=distinct;
 csv.write(w+","+ps[k]+","+(k+1)+","+residues.length+","+distinct+","+size+","+largest+","+pairs+","+(System.nanoTime()-start)/1000000+"\n");csv.flush();last.flush();
 System.out.println(w+" p="+ps[k]+" unresolved="+size);
 if(size==0){int expected=switch(w){case 6->7;case 30->17;case 210->31;case 2310->43;case 30030->59;case 510510->71;case 9699690->89;default->0;};if(expected!=0&&expected!=ps[k])throw new AssertionError("baseline");break;}
 }
 }
 }
 Files.writeString(out.resolve("Status.txt"),"PASS: completed requested stages; inspect final unresolved counts. Known bounds checked when reached.\n");
 }
}
