import java.util.Arrays;
import java.util.ArrayList;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/** Referenzimplementierungen für den Vergleich. Bereich 0 bis 10^12. */
final class Vergleichssiebe {
    private static final int ZAHLEN = 1 << 19;
    private static final int UNGERADE = ZAHLEN / 2;

    private static int[] basis(long bis) {
        int n=(int)Math.sqrt(bis);
        boolean[] markiert=new boolean[n+1];
        for (int p=2;p*p<=n;p++)
            if (!markiert[p]) for(int i=p*p;i<=n;i+=p) markiert[i]=true;
        return java.util.stream.IntStream.rangeClosed(3,n).filter(i->!markiert[i]).toArray();
    }

    // Beide Varianten speichern nur ungerade Zahlen. 2 wird separat gezählt.
    static long zaehle(long bis,int threads,boolean bits) throws Exception {
        if(bis<2) return 0;
        int[] prim=basis(bis);
        AtomicLong cursor=new AtomicLong(3);
        ExecutorService pool=Executors.newFixedThreadPool(threads);
        ArrayList<Future<Long>> jobs=new ArrayList<>();
        try {
            for(int t=0;t<threads;t++) jobs.add(pool.submit(()-> {
                long sum=0;
                long[] maske=bits ? new long[UNGERADE/64] : null;
                byte[] feld=bits ? null : new byte[UNGERADE];
                for(long lo=cursor.getAndAdd(ZAHLEN);lo<=bis;lo=cursor.getAndAdd(ZAHLEN)) {
                    long hi=Math.min(bis,lo+ZAHLEN-1);
                    int n=(int)((hi-lo)/2)+1;
                    int woerter=(n+63)/64;
                    if(bits) Arrays.fill(maske,0,woerter,0L);
                    else Arrays.fill(feld,0,n,(byte)0);
                    for(int p:prim) {
                        long quadrat=(long)p*p;
                        if(quadrat>hi) break;
                        long start=Math.max(quadrat,((lo+p-1)/p)*p);
                        if((start&1)==0) start+=p;
                        int k=(int)((start-lo)/2);
                        if(bits) {
                            for(;k<n;k+=p) maske[k>>>6] |= 1L << (k&63);
                        } else {
                            for(;k<n;k+=p) feld[k]=1;
                        }
                    }
                    int weg=0;
                    if(bits) {
                        for(int i=0;i<woerter;i++) weg+=Long.bitCount(maske[i]);
                    } else {
                        for(int i=0;i<n;i++) weg+=feld[i];
                    }
                    sum+=n-weg;
                }
                return sum;
            }));
            long anzahl=1;
            for(Future<Long> job:jobs) anzahl+=job.get();
            return anzahl;
        } finally {pool.shutdownNow();}
    }

    public static void main(String[] args) throws Exception {
        String art=args[0];
        long bis=Long.parseLong(args[1]);
        int threads=Integer.parseInt(args[2]);
        if(bis<2||bis>1_000_000_000_000L||threads<1||threads>16) throw new IllegalArgumentException();
        long t=System.nanoTime();
        long anzahl=switch(art) {
            case "LILA" -> new FensterLabor((int)Math.ceil(Math.sqrt(bis))).zaehle(bis,threads);
            case "UngeradeByte" -> zaehle(bis,threads,false);
            case "UngeradeBit" -> zaehle(bis,threads,true);
            default -> throw new IllegalArgumentException(art);
        };
        long dauer=System.nanoTime()-t;
        System.out.println("Seconds: "+dauer/1e9);
        System.out.println(anzahl);
    }
}
