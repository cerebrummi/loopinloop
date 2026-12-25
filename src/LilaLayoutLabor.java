import java.math.BigInteger;
import java.nio.file.*;
import java.util.*;
import java.io.*;
public final class LilaLayoutLabor {
    static final int N=65536;
    static final long MASK=0xffffffffL;
    static final BigInteger MAX=BigInteger.ONE.shiftLeft(96).subtract(BigInteger.ONE);
    static volatile Object sink;
    record Triple(int hi,int mid,int lo) implements Comparable<Triple>{
        static Triple from(BigInteger x){
            if(x.signum()<0||x.bitLength()>96)throw new ArithmeticException();
            return new Triple(x.shiftRight(64).intValue(),x.shiftRight(32).intValue(),x.intValue());
        }
        BigInteger value(){return BigInteger.valueOf(hi&MASK).shiftLeft(32).add(BigInteger.valueOf(mid&MASK)).shiftLeft(32).add(BigInteger.valueOf(lo&MASK));}
        Triple add(Triple b){
            long l=(lo&MASK)+(b.lo&MASK),m=(mid&MASK)+(b.mid&MASK)+(l>>>32),h=(hi&MASK)+(b.hi&MASK)+(m>>>32);
            if(h>MASK)throw new ArithmeticException("overflow");
            return new Triple((int)h,(int)m,(int)l);
        }
        Triple subtract(Triple b){
            long l=(lo&MASK)-(b.lo&MASK),m=(mid&MASK)-(b.mid&MASK)+(l>>32),h=(hi&MASK)-(b.hi&MASK)+(m>>32);
            if(h<0)throw new ArithmeticException("underflow");
            return new Triple((int)h,(int)m,(int)l);
        }
        public int compareTo(Triple b){int c=Integer.compareUnsigned(hi,b.hi);if(c==0)c=Integer.compareUnsigned(mid,b.mid);return c==0?Integer.compareUnsigned(lo,b.lo):c;}
        long mod(long p){return remainder(hi,mid,lo,p);}
    }
    static long remainder(int hi,int mid,int lo,long p){
        if(p<=0)throw new ArithmeticException();
        if(p<=1L<<32){
            long r=(hi&MASK)%p;
            r=Long.remainderUnsigned((r<<32)|(mid&MASK),p);
            return Long.remainderUnsigned((r<<32)|(lo&MASK),p);
        }
        int width=Long.numberOfLeadingZeros(p-1);long r=0;
        for(int end=96;end>0;){
            int k=Math.min(width,end),s=end-k,off=s&31;
            long v=(s>=64?hi:s>=32?mid:lo)&MASK;
            v>>>=off;
            if(off+k>32)v|=((s>=32?hi:mid)&MASK)<<(32-off);
            r=Long.remainderUnsigned((r<<k)|(v&((1L<<k)-1)),p);end=s;
        }
        return r;
    }
    static void check(BigInteger a,BigInteger b,long p){
        Triple x=Triple.from(a),y=Triple.from(b);LilaLazy z=LilaLazy.from(a);
        if(!x.value().equals(a)||x.mod(p)!=a.mod(BigInteger.valueOf(p)).longValueExact()||z.mod(p)!=x.mod(p)||Integer.signum(x.compareTo(y))!=Integer.signum(a.compareTo(b)))throw new AssertionError("conversion/mod/order");
        for(boolean add:new boolean[]{true,false}){
            BigInteger ref=add?a.add(b):a.subtract(b);
            boolean valid=ref.signum()>=0&&ref.bitLength()<=96;
            try{Triple t=add?x.add(y):x.subtract(y);if(!valid||!t.value().equals(ref))throw new AssertionError("arithmetic");}
            catch(ArithmeticException e){if(valid)throw new AssertionError(e);}
        }
    }
    static void bench(PrintWriter csv,LilaLazy[] a,LilaLazy[] b,Triple[] x,Triple[] y,int[] hi,int[] mid,int[] lo,long[] p,int op,int bits){
        Object[] out=new Object[N];long[] nums=new long[N];
        int methods=op==3?3:2;
        for(int trial=-4;trial<7;trial++)for(int k=0;k<methods;k++){
            int t=Math.floorMod(k+trial,methods);long start=System.nanoTime();
            for(int i=0;i<N;i++){
                switch(op){
                    case 0 -> out[i]=t==0?a[i].add(b[i]):x[i].add(y[i]);
                    case 1 -> out[i]=t==0?a[i].subtract(b[i]):x[i].subtract(y[i]);
                    case 2 -> nums[i]=t==0?a[i].compareTo(b[i]):x[i].compareTo(y[i]);
                    case 3 -> nums[i]=t==0?a[i].mod(p[i]):t==1?x[i].mod(p[i]):remainder(hi[i],mid[i],lo[i],p[i]);
                    case 4 -> out[i]=t==0?a[i].add(LilaLazy.of(30030)):x[i].add(new Triple(0,0,30030));
                    default -> throw new AssertionError();
                }
            }
            long ns=System.nanoTime()-start;sink=(op==2||op==3)?nums:out;
            for(int i=0;i<N;i++){
                if(op==3){if(nums[i]!=a[i].value().mod(BigInteger.valueOf(p[i])).longValueExact())throw new AssertionError("bench mod");}
                else if(op==2){if(Integer.signum((int)nums[i])!=Integer.signum(a[i].value().compareTo(b[i].value())))throw new AssertionError("bench compare");}
                else {BigInteger expected=op==0?a[i].value().add(b[i].value()):op==1?a[i].value().subtract(b[i].value()):a[i].value().add(BigInteger.valueOf(30030));BigInteger actual=t==0?((LilaLazy)out[i]).value():((Triple)out[i]).value();if(!actual.equals(expected))throw new AssertionError("bench arithmetic");}
            }
            if(trial>=0)csv.printf(Locale.ROOT,"%d,%d,%s,%d,%d,%d%n",op,bits,new String[]{"LongInt","ThreeInt","ThreeArrays"}[t],trial+1,N,ns);
        }
        csv.flush();if(csv.checkError())throw new UncheckedIOException(new IOException("CSV"));
    }
    public static void main(String[] args)throws Exception{
        Path out=Files.createTempDirectory(Files.createDirectories(Path.of("messungen")),"LilaLayoutLabor-");
        Path status=out.resolve("Status.txt");Files.writeString(status,"RUNNING\n");
        try{
            Random rng=new Random(20261225L);
            BigInteger[] edge={BigInteger.ZERO,BigInteger.ONE,BigInteger.ONE.shiftLeft(32).subtract(BigInteger.ONE),BigInteger.ONE.shiftLeft(32),BigInteger.ONE.shiftLeft(64).subtract(BigInteger.ONE),BigInteger.ONE.shiftLeft(64),MAX};
            for(BigInteger a:edge)for(BigInteger b:edge)for(long p:new long[]{1,2,0xffffffffL,1L<<32,(1L<<32)+1,1L<<48,Long.MAX_VALUE})check(a,b,p);
            for(int i=0;i<100000;i++)check(new BigInteger(96,rng),new BigInteger(96,rng),1+(rng.nextLong()&Long.MAX_VALUE-1));
            LilaLazy[] a=new LilaLazy[N],b=new LilaLazy[N];Triple[] x=new Triple[N],y=new Triple[N];int[] hi=new int[N],mid=new int[N],lo=new int[N];long[] p=new long[N];
            for(int i=0;i<N;i++){BigInteger u=new BigInteger(95,rng),v=new BigInteger(95,rng);if(u.compareTo(v)<0){BigInteger z=u;u=v;v=z;}a[i]=LilaLazy.from(u);b[i]=LilaLazy.from(v);x[i]=Triple.from(u);y[i]=Triple.from(v);hi[i]=x[i].hi;mid[i]=x[i].mid;lo[i]=x[i].lo;}
            try(PrintWriter csv=new PrintWriter(Files.newBufferedWriter(out.resolve("Vergleich.csv")))){
                csv.println("operation,bits,layout,trial,operations,elapsed_ns");
                for(int op:new int[]{0,1,2,4}){bench(csv,a,b,x,y,hi,mid,lo,p,op,0);System.out.println("PASS operation "+op);}
                for(int bits=1;bits<=63;bits++){
                    for(int i=0;i<N;i++)p[i]=(rng.nextLong()&(-1L>>>(64-bits)))|(1L<<(bits-1));
                    bench(csv,a,b,x,y,hi,mid,lo,p,3,bits);System.out.println("PASS modulo "+bits);
                }
            }
            Files.writeString(out.resolve("Bericht.txt"),"Java "+System.getProperty("java.version")+"; seed 20261225; 4 warmups, 7 rotated trials; single worker; op 0 add, 1 subtract, 2 compare, 3 modulo, 4 advance. ThreeArrays only modulo. Both object layouts use adaptive unsigned Horner; extraction differs. Benchmark inputs 95-bit, independent boundary and random 96-bit checks. Result storage included, oracle outside timing. No object size measurement.\n");
            Files.writeString(status,"PASS\n");
        }catch(Throwable e){Files.writeString(status,"FAIL: "+e+"\n");throw e;}
        System.out.println(out.toAbsolutePath());
    }
}
