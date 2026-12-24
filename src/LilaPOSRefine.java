import java.nio.file.*;
import java.util.*;
public final class LilaPOSRefine {
 static boolean prime(int p){if(p<2)return false;for(int d=2;d<=p/d;d++)if(p%d==0)return false;return true;}
 static int inv(int a,int m){long t=0,u=1;int r=m,s=a%m;while(s!=0){int q=r/s,z=r%s;r=s;s=z;long v=t-q*u;t=u;u=v;}if(r!=1)throw new AssertionError();return (int)Math.floorMod(t,(long)m);}
 static long birth(int r,int p,int inv,int w){long m=(long)r*inv%w;return p*(m==1?w+1L:m);}
 record Key(int parent,String comparisons){}
 public static void main(String[] args)throws Exception{
 int maxWheel=args.length==0?9699690:Integer.parseInt(args[0]);
 Path out=Files.createTempDirectory(Path.of("messungen"),"LilaPOSRefine-");
 int[] residues={1,5};int w=6;
 try(var csv=Files.newBufferedWriter(out.resolve("Refinement.csv"))){
 csv.write("wheel,bound,prime_count,envelopes,distinct_orders,unresolved,largest_family,colliding_pairs\n");
 for(int q:new int[]{0,5,7,11,13,17,19}){
 if(q!=0){if((long)w*q>maxWheel)break;int[] next=new int[Math.multiplyExact(residues.length,q-1)];int n=0;for(int k=0;k<q;k++)for(int r:residues){int x=r+k*w;if(x%q!=0)next[n++]=x;}if(n!=next.length)throw new AssertionError("lift");residues=next;w*=q;}
 final int wheel=w;
 int[] ps=java.util.stream.IntStream.rangeClosed(2,283).filter(p->prime(p)&&wheel%p!=0).toArray();
 int[] iv=Arrays.stream(ps).map(p->inv(p,wheel)).toArray();
 int[] active=residues.clone(),family=new int[active.length];int size=active.length,resolved=0,previous=1;
 for(int k=0;k<ps.length&&size>0;k++){
 Map<Key,Integer> ids=new HashMap<>();int[] group=new int[size],counts=new int[size];
 for(int i=0;i<size;i++){int r=active[i];long n=birth(r,ps[k],iv[k],w);StringBuilder s=new StringBuilder(k);for(int j=0;j<k;j++)s.append((char)('1'+Long.compare(n,birth(r,ps[j],iv[j],w))));Key key=new Key(family[i],s.toString());Integer id=ids.get(key);if(id==null){id=ids.size();ids.put(key,id);}group[i]=id;counts[id]++;}
 int distinct=resolved+ids.size(),largest=1,remaining=0;long pairs=0;
 for(int j=0;j<ids.size();j++){int n=counts[j];largest=Math.max(largest,n);pairs+=(long)n*(n-1)/2;}
 for(int i=0;i<size;i++)if(counts[group[i]]>1){active[remaining]=active[i];family[remaining++]=group[i];}else resolved++;
 size=remaining;if(distinct<previous||resolved+size!=residues.length)throw new AssertionError("partition");previous=distinct;
 csv.write(w+","+ps[k]+","+(k+1)+","+residues.length+","+distinct+","+size+","+largest+","+pairs+"\n");csv.flush();
 System.out.println(w+" p="+ps[k]+" unresolved="+size);
 if(size==0){int expected=switch(w){case 6->7;case 30->17;case 210->31;case 2310->43;case 30030->59;default->0;};if(expected!=0&&expected!=ps[k])throw new AssertionError("baseline");break;}
 }
 }
 }
 Files.writeString(out.resolve("Bericht.txt"),"PASS: partition invariants and known fingerprint bounds where reached. Exact comparison strings, not hash-only equality. Single worker. Unresolved final rows mean bound 283 insufficient.\n");
 System.out.println(out.toAbsolutePath());
 }
}
