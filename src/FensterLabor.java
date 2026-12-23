import java.util.Arrays;
import java.util.ArrayList;
import java.util.Locale;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

/** Eigenständiges Experiment für das reguläre CP. Adressen beginnen bei 1. */
public final class FensterLabor {
    static final int BLOCK = 1 << 19; // 524288 Stellen je Lesepuffer
    static final int MAX = 1_000_000;
    private final int[] filter;
    private final int stufe;

    // Die Aufrufer geben immer nur ein tatsächlich angefordertes Teilstück frei.
    // 0 = L, 1 = M. Sobald eine ganze Periode vorliegt, kann sie kopiert werden.
    static void entfalten(int[] liste, int anzahl, long start, byte[] band, int laenge) {
        if (start < 1 || laenge < 1 || laenge > band.length ||
            start > Long.MAX_VALUE - (laenge - 1)) throw new IllegalArgumentException();
        band[0] = 0;
        int bereit = 1;
        for (int i=0; i<anzahl; i++) {
            int p = liste[i];
            int ziel = (int)Math.min(laenge, (long)bereit * p);
            while (bereit < ziel) {
                int n = Math.min(bereit, ziel-bereit);
                System.arraycopy(band,0,band,bereit,n); // X
                bereit += n;
            }
            int erster = (int)((p - start % p) % p);
            for (int j=erster; j<ziel; j+=p) band[j]=1; // F
        }
        // Ist das Fenster größer als die letzte Periode, diese zyklisch fortsetzen.
        while (bereit < laenge) {
            int n=Math.min(bereit, laenge-bereit);
            System.arraycopy(band,0,band,bereit,n);
            bereit+=n;
        }
    }

    public FensterLabor(int ziel) {
        if (ziel < 1 || ziel > MAX) throw new IllegalArgumentException("Stufe 1 bis 1000000");
        stufe=ziel;
        int[] liste=new int[16];
        int n=1, k=0;
        byte[] blick=new byte[Math.min(BLOCK,ziel)];
        while (n<ziel) {
            // Der Anfangsschritt liest allein die 2. Danach ist der Blick bis n² sicher.
            int ende=(int)Math.min(ziel,Math.min((long)n+BLOCK, n==1 ? 2L : (long)n*n));
            entfalten(liste,k,n+1L,blick,ende-n);
            int alt=n;
            while (n<ende) {
                boolean lebt=blick[n-alt]==0;
                n++; // S. Nur im sicheren Abschnitt bleiben spätere L gültig.
                if (lebt) {
                    if (liste.length==k) liste=Arrays.copyOf(liste,2*k);
                    liste[k++]=n; // X und F für die folgenden Fenster vormerken
                }
            }
        }
        filter=Arrays.copyOf(liste,k);
    }

    int[] filterKopie() { return filter.clone(); }

    public byte[] fenster(long adresse, int laenge) {
        if (laenge<1 || laenge>BLOCK) throw new IllegalArgumentException("Fenster 1 bis "+BLOCK);
        byte[] b=new byte[laenge];
        entfalten(filter,filter.length,adresse,b,laenge);
        return b;
    }

    // Nur vollständige Auszählung bis oberhalb der Stufe, höchstens bis n².
    public long zaehle(long bis,int threads) throws Exception {
        if (bis<stufe || bis>(long)stufe*stufe || threads<1 || threads>64)
            throw new IllegalArgumentException("Grenze oder Threadzahl ungültig");
        AtomicLong cursor=new AtomicLong(stufe+1L);
        ExecutorService pool=Executors.newFixedThreadPool(threads);
        ArrayList<Future<Long>> jobs=new ArrayList<>();
        try {
            for(int t=0;t<threads;t++) jobs.add(pool.submit(() -> {
                byte[] b=new byte[BLOCK];
                long frei=0;
                for(long pos=cursor.getAndAdd(BLOCK); pos<=bis; pos=cursor.getAndAdd(BLOCK)) {
                    if(Thread.interrupted()) throw new InterruptedException();
                    int len=(int)Math.min(BLOCK,bis-pos+1);
                    entfalten(filter,filter.length,pos,b,len);
                    int m=0;
                    for(int i=0;i<len;i++) m+=b[i];
                    frei+=len-m;
                }
                return frei;
            }));
            long sum=filter.length;
            for(Future<Long> job:jobs) sum+=job.get();
            return sum;
        } finally {pool.shutdownNow();}
    }

    static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    static void tests() throws Exception {
        Faltband original=new Faltband();
        for(int n=1;n<=19;n++) {
            if(n>1) original.weiter();
            FensterLabor f=new FensterLabor(n);
            int w=original.breite().intValueExact();
            for(int off=0;off<w+173;off+=BLOCK) {
                int len=Math.min(BLOCK,w+173-off);
                byte[] a=original.fenster(java.math.BigInteger.valueOf(off),len);
                byte[] b=f.fenster(n+1L+off,len);
                for(int i=0;i<len;i++) if(a[i]+b[i]!=1) throw new AssertionError(n+" "+off+" "+i+" "+a[i]+" "+b[i]);
            }
        }
        FensterLabor gross=new FensterLabor(MAX);
        check(gross.filter.length==78498 && gross.filter[78497]==999983);
        // Unabhängiger Vergleich durch Probeteilung am Ende der Q-Zone
        long start=1_000_000_000_000L-1023;
        byte[] ende=gross.fenster(start,1024);
        for(int j=0;j<ende.length;j++) {
            long x=start+j;
            boolean prim=true;
            for(long d=2;d*d<=x;d++) if(x%d==0) {prim=false;break;}
            check((ende[j]==0)==prim);
        }
        for(int t:new int[]{1,2,4,8}) check(gross.zaehle(100_000_000,t)==5761455);
        System.out.println("OK: CP 1 bis 19, Stufe 1000000, letzte 1024 Stellen bis 10^12, Zählung bis 10^8");
    }

    public static void main(String[] args) throws Exception {
        tests();
        if(args.length>0 && args[0].equals("test")) return;
        int runden=3;
        int[] pools=args.length==0 ? new int[]{1,2,4,8} :
            Arrays.stream(args).mapToInt(Integer::parseInt).toArray();
        long t0=System.nanoTime();
        FensterLabor gross=new FensterLabor(MAX);
        System.out.printf(Locale.ROOT,"Aufbau 1000000 nach Tests %.3f ms, %d Filter, %d Byte int-Nutzdaten%n",
             (System.nanoTime()-t0)/1e6,gross.filter.length,gross.filter.length*4);
        FensterLabor f=new FensterLabor(31623);
        long[][] zeit=new long[pools.length][runden];
        for(int r=0;r<runden;r++) for(int j=0;j<pools.length;j++) {
            int i=(j+r)%pools.length;
            t0=System.nanoTime();
            long count=f.zaehle(1_000_000_000L,pools[i]);
            zeit[i][r]=System.nanoTime()-t0;
            check(count==50847534);
            System.out.printf(Locale.ROOT,"Lauf %d   Threads %d   %.3f s   %d Primzahlen%n",r+1,pools[i],zeit[i][r]/1e9,count);
        }
        for(int i=0;i<pools.length;i++) {
            Arrays.sort(zeit[i]);
            System.out.printf(Locale.ROOT,"Median %d Threads %.3f s%n",pools[i],zeit[i][1]/1e9);
        }
    }
}
