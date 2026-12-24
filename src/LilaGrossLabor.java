import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

public final class LilaGrossLabor {
    static final int D=LilaLatisses.size(), N=64;
    static final long STEP=99999996L;
    static final BigInteger LIMIT=LilaLatisses.LIMIT;
    static final String[] METHODS={"BigInteger","Decimal","Native16","PrimorialHorner","ModuloWeights","ModuloBoard","Restband","RestbandCompact"};
    static volatile long sink;
    static final class Data {
        final BigInteger[] x=new BigInteger[N];
        final LilaDecimal[] dec=new LilaDecimal[N];
        final int[][] digits=new int[N][];
        Data(String kind){
            Random rng=new Random(20261224);
            BigInteger start=BigInteger.TEN.pow(19), period=BigInteger.ONE;
            for(int i=0;i<D-1;i++)period=period.multiply(BigInteger.valueOf(LilaLatisses.prime(i)));
            for(int i=0;i<N;i++){
                BigInteger v=switch(kind){
                    case "Random96"->new BigInteger(96,rng);
                    case "PrimorialBoundary"->period.multiply(BigInteger.valueOf(i%2+1)).add(BigInteger.valueOf(i-32)).mod(LIMIT);
                    case "Windows"->start.add(BigInteger.valueOf(i*STEP));
                    default->start.add(BigInteger.valueOf(i*100000L));
                };
                if(kind.equals("L")||kind.equals("Twin")){
                    while(!admissible(v,kind.equals("Twin")))v=v.add(BigInteger.ONE);
                }
                x[i]=v;dec[i]=LilaDecimal.from(v);digits[i]=LilaLatisses.digits(v);
            }
        }
    }
    static boolean admissible(BigInteger x,boolean twin){
        for(int i=0;i<8;i++){int p=LilaLatisses.prime(i),r=x.mod(BigInteger.valueOf(p)).intValue();if(r==0||(twin&&(r+2)%p==0))return false;}return true;
    }
    static final class Tables {
        final long[] q,w,products;
        final int[] offsets=new int[D];
        final int stride;
        Tables(long[] q,boolean product){
            this.q=q;int s=0;for(int i=0;i<D;i++){offsets[i]=s;s+=LilaLatisses.prime(i);}stride=s;
            w=new long[Math.multiplyExact(q.length,D)];
            products=product?new long[Math.multiplyExact(q.length,s)]:null;
            for(int j=0;j<q.length;j++){
                long r=1;
                for(int i=0;i<D;i++){
                    w[j*D+i]=r;
                    int p=LilaLatisses.prime(i);
                    if(product)for(int d=0;d<p;d++)products[j*s+offsets[i]+d]=r*d;
                    r=r*p%q[j];
                }
            }
        }
        long calc(int m,Data a,int i,int j){
            long p=q[j];int[] d=a.digits[i];
            return switch(m){
                case 0->a.x[i].mod(BigInteger.valueOf(p)).longValueExact();
                case 1->a.dec[i].mod(p);
                case 2->LilaModuloLabor.native16(a.dec[i],p);
                case 3->{long r=0;for(int k=D-1;k>=0;k--)r=(r*LilaLatisses.prime(k)+d[k])%p;yield r;}
                case 4->{long r=0;for(int k=0;k<D;k++)r+=w[j*D+k]*d[k];yield r%p;}
                case 5->{long r=0;for(int k=0;k<D;k++)r+=products[j*stride+offsets[k]+d[k]];yield r%p;}
                default->throw new IllegalArgumentException();
            };
        }
    }
    // Deterministic consecutive primes, verified by trial division using a small sieve.
    static int[] smallPrimes(){
        int n=1<<24;BitSet composite=new BitSet(n+1);
        for(int p=2;p*p<=n;p++)if(!composite.get(p))for(int j=p*p;j<=n;j+=p)composite.set(j);
        return java.util.stream.IntStream.rangeClosed(2,n).filter(p->!composite.get(p)).toArray();
    }
    static boolean prime(long x,int[] small){
        for(int p:small){if((long)p*p>x)return true;if(x%p==0)return x==p;}return true;
    }
    static long[] moduli(int bits,int count,int[] small){
        long[] q=new long[count];
        if(bits==16){int k=0;for(int p:small)if(p>=32768&&p<65536&&k<count)q[k++]=p;if(k!=count)throw new IllegalArgumentException("16-bit count");return q;}
        // Spread deterministic probable primes across the bit range; no primality claim needed for remainder tests.
        TreeSet<Long> set=new TreeSet<>();
        long v=(1L<<(bits-1))+1;
        while(set.size()<count){v=BigInteger.valueOf(v).nextProbablePrime().longValueExact();if(v>=(1L<<bits))throw new AssertionError("range");set.add(v);}
        int i=0;for(long p:set)q[i++]=p;return q;
    }
    static long run(Tables b,Data a,int m,int from,int to,boolean verify){
        long sum=0;
        for(int j=from;j<to;j++){
            long p=b.q[j],r=0,delta=0;
            if(m>=6){r=LilaModuloLabor.native16(a.dec[0],p);delta=m==7&&p>STEP?STEP:STEP%p;}
            for(int i=0;i<N;i++){
                long z=m>=6?r:b.calc(m,a,i,j);
                if(verify&&z!=b.calc(0,a,i,j))throw new AssertionError(METHODS[m]+" "+i+" "+j);
                sum+=z;
                if(m>=6){r+=delta;if(r>=p)r-=p;}
            }
        }
        return sum;
    }
    static long parallel(ExecutorService pool,int workers,Tables b,Data a,int m,boolean verify)throws Exception{
        List<Future<Long>> jobs=new ArrayList<>();
        for(int k=0;k<workers;k++){int from=(int)((long)b.q.length*k/workers),to=(int)((long)b.q.length*(k+1)/workers);jobs.add(pool.submit(()->run(b,a,m,from,to,verify)));}
        long sum=0;for(var f:jobs)sum+=f.get();return sum;
    }
    public static void main(String[] args)throws Exception{
        boolean smoke=args.length>0&&args[0].equals("test");
        Path out=Files.createTempDirectory(Path.of("messungen"),"LilaGrossLabor-");
        Path csv=out.resolve("Vergleich.csv"),report=out.resolve("Bericht.txt");
        Files.writeString(csv,"bits,moduli,candidates,workers,method,trial,operations,elapsed_ns,checksum\n");
        Files.writeString(report,"Java "+System.getProperty("java.version")+" | "+System.getProperty("os.name")+"\nPreconverted addresses; prime-major traversal; restband variants local scalar recurrences, not persistent array implementations. L/Twin filter through 19. Product table limited to 16384 moduli. No full sieve.\n");
        int[] small=smallPrimes();
        ExecutorService pool=Executors.newFixedThreadPool(17);
        try{
            for(int bits:new int[]{16,32,48})for(int count:smoke?new int[]{64}:bits==16?new int[]{64,1024}:new int[]{64,1024,16384,262144,1048576}){
                long[] q=moduli(bits,count,small);long start=System.nanoTime();Tables b=new Tables(q,count<=16384);
                Files.writeString(report,"bits="+bits+" count="+count+" table_init_ns="+(System.nanoTime()-start)+" weight_bytes="+8L*b.w.length+" product_bytes="+(b.products==null?0:8L*b.products.length)+"\n",StandardOpenOption.APPEND);
                for(String kind:new String[]{"Random96","L","Twin","PrimorialBoundary","Windows"}){
                    Data a=new Data(kind);
                    int max=kind.equals("Windows")?8:6;
                    List<Integer> methods=new ArrayList<>();
                    for(int m=0;m<max;m++)if(m!=5||b.products!=null)methods.add(m);
                    // Exhaustive independent reference checks for every measured input.
                    for(int m:methods)parallel(pool,17,b,a,m,true);
                    for(int workers:smoke?new int[]{1}:new int[]{1,8,17}){
                        for(int t=-2;t<(smoke?1:3);t++)for(int k=0;k<methods.size();k++){
                            int m=methods.get(Math.floorMod(k+t,methods.size()));
                            start=System.nanoTime();long sum=parallel(pool,workers,b,a,m,false);long ns=System.nanoTime()-start;sink=sum;
                            if(t>=0)Files.writeString(csv,bits+","+count+","+kind+","+workers+","+METHODS[m]+","+(t+1)+","+(N*(long)count)+","+ns+","+sum+"\n",StandardOpenOption.APPEND);
                        }
                    }
                    System.out.println("PASS "+bits+" "+count+" "+kind);
                }
            }
            Files.writeString(report,"PASS\n",StandardOpenOption.APPEND);
        }finally{pool.shutdownNow();}
        System.out.println(out.toAbsolutePath());
    }
}
