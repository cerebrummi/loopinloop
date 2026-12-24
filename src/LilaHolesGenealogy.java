import java.nio.file.*;
import java.util.*;
import java.io.*;

public final class LilaHolesGenealogy {
    static final int[] W={6,30,210,2310,30030};
    static final int MAX=283;
    static int gcd(int a,int b){while(b!=0){int t=a%b;a=b;b=t;}return a;}
    static int inverse(int a,int m){
        long t=0,u=1;int r=m,s=a%m;
        while(s!=0){int q=r/s,z=r%s;r=s;s=z;long v=t-q*u;t=u;u=v;}
        if(r!=1)throw new AssertionError("inverse");
        return (int)Math.floorMod(t,(long)m);
    }
    static long birth(int w,int r,int p,int inv){
        long m=(long)r*inv%w;
        if(m<=1)m+=w;
        return p*m;
    }
    record Event(int p,long n){}
    static final Comparator<Event> ORDER=Comparator.comparingLong(Event::n).thenComparingInt(Event::p);
    public static void main(String[] args)throws Exception{
        int max=args.length==0?MAX:Integer.parseInt(args[0]);
        if(max<17||max>MAX)throw new IllegalArgumentException("prime bound");
        int[] primes=java.util.stream.IntStream.rangeClosed(5,max).filter(p->{for(int d=2;d<=p/d;d++)if(p%d==0)return false;return true;}).toArray();
        Path out=Files.createTempDirectory(Path.of("messungen"),"LilaHolesGenealogy-");
        long checks=0;
        try(var events=Files.newBufferedWriter(out.resolve("Orders.csv"));
            var links=Files.newBufferedWriter(out.resolve("Inheritance.csv"));
            var stats=Files.newBufferedWriter(out.resolve("Summary.csv"))){
            events.write("wheel,residue,rank,prime,first_composite,tie_size\n");
            links.write("parent_wheel,parent_residue,child_wheel,child_residue,common_primes,unchanged_births,delayed_births,inversions,comparable_pairs,parent_ties,child_ties\n");
            stats.write("wheel,envelopes,distinct_weak_orders,prime_count\n");
            Map<Integer,List<Event>> parents=null;
            int pw=0;
            for(int w:W){
                int[] ps=Arrays.stream(primes).filter(p->w%p!=0).toArray();
                int[] inv=Arrays.stream(ps).map(p->inverse(p,w)).toArray();
                Map<Integer,List<Event>> current=new HashMap<>();
                Set<String> signatures=new HashSet<>();
                for(int r=1;r<w;r++)if(gcd(r,w)==1){
                    List<Event> es=new ArrayList<>();
                    for(int i=0;i<ps.length;i++){
                        int p=ps[i];long n=birth(w,r,p,inv[i]);
                        // Independent search through successive multiples, not modular inversion.
                        long ref=r;while(ref<=p||ref%p!=0)ref+=w;
                        if(n!=ref)throw new AssertionError("birth "+w+" "+r+" "+p);
                        checks++;es.add(new Event(p,n));
                    }
                    es.sort(ORDER);current.put(r,es);
                    StringBuilder sig=new StringBuilder();
                    for(int i=0;i<es.size();){
                        int j=i+1;while(j<es.size()&&es.get(j).n()==es.get(i).n())j++;
                        for(int k=i;k<j;k++){Event e=es.get(k);events.write(w+","+r+","+(i+1)+","+e.p()+","+e.n()+","+(j-i)+"\n");sig.append(e.p()).append(',');}
                        sig.append(';');i=j;
                    }
                    signatures.add(sig.toString());
                    if(parents!=null){
                        Map<Integer,Long> old=new HashMap<>();
                        for(Event e:parents.get(r%pw))old.put(e.p(),e.n());
                        int same=0,delay=0;long inversions=0,comparable=0,pt=0,ct=0;
                        for(int i=0;i<es.size();i++){
                            Event a=es.get(i);long x=old.get(a.p());
                            if(a.n()<x)throw new AssertionError("earlier child");
                            if(a.n()==x)same++;else delay++;
                            for(int j=i+1;j<es.size();j++){
                                Event b=es.get(j);long y=old.get(b.p());
                                boolean t1=x==y,t2=a.n()==b.n();
                                if(t1)pt++;if(t2)ct++;
                                if(!t1&&!t2){comparable++;if(x>y)inversions++;}
                            }
                        }
                        links.write(pw+","+(r%pw)+","+w+","+r+","+es.size()+","+same+","+delay+","+inversions+","+comparable+","+pt+","+ct+"\n");
                    }
                }
                stats.write(w+","+current.size()+","+signatures.size()+","+ps.length+"\n");
                parents=current;pw=w;System.out.println("PASS "+w+" envelopes="+current.size()+" distinct orders="+signatures.size());
            }
        }
        Files.writeString(out.resolve("Bericht.txt"),"PASS. Prime bound "+max+". Independent birth checks "+checks+". Canonical positive residue classes; composite births only, not prime activation. Ties share competition rank. Inversions exclude ties in either order. Orders compared on common surviving primes. Distinct orders refer only to finite prime sample.\n");
        System.out.println(out.toAbsolutePath());
    }
}
