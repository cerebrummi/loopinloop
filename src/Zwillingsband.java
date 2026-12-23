import java.util.Arrays;
import java.util.function.LongConsumer;

/** Ein gesetztes Bit schließt das Paar um die Mitte 6k aus. */
final class Zwillingsband {
    static final int BLOCK=1<<19; // 64 KiB für 524288 Mitten
    static final long MAX=100_000_000_000_000L;
    static final int RAD=5*7*11*13*17;
    private static final long[] VORLAGE=vorlage();
    private final int[] filter;
    private final long grenze;

    static long letzteMitte(long bis) { return bis<7?0:(bis-1)/6; }

    private static long[] vorlage() {
        // 64 Wiederholungen, damit auch der Wortanfang wieder stimmt.
        long[] maske=new long[RAD];
        for(int p:new int[]{5,7,11,13,17}) {
            int r=(p%6==1?(p-1):(p+1))/6;
            for(int start:new int[]{r,p-r})
                for(int k=start;k<64*RAD;k+=p) maske[k>>>6]|=1L<<(k&63);
        }
        return maske;
    }

    Zwillingsband(long bis) {
        if(bis<0 || bis>MAX) throw new IllegalArgumentException("Grenze");
        grenze=bis;
        int wurzel=(int)Math.sqrt(bis);
        // Die Filterfolge stammt aus LILA. Kleine Filter bis 17 sind in der Vorlage.
        int stufe=Math.max(2,(int)Math.ceil(Math.sqrt(wurzel)));
        FensterLabor lila=new FensterLabor(stufe);
        int[] liste=new int[1024];
        int n=0;
        // Das aktuelle CP markiert frühere Primzahlen selbst als M.
        // Die bereits am Kopf ausgegebenen Filter separat übernehmen.
        for(int p:lila.filterKopie()) if(p>17) liste[n++]=p;
        for(int anfang=Math.max(19,stufe+1);anfang<=wurzel;anfang+=FensterLabor.BLOCK) {
            byte[] block=lila.fenster(anfang,Math.min(FensterLabor.BLOCK,wurzel-anfang+1));
            for(int j=0;j<block.length;j++) if(block[j]==0) {
                if(n==liste.length) liste=Arrays.copyOf(liste,2*n);
                liste[n++]=anfang+j;
            }
        }
        filter=Arrays.copyOf(liste,n);
    }

    record Fund(long anzahl,long letzteLinkeSeite) {}
    static final class Puffer {
        final long[] feld=new long[BLOCK/64];
        final int[] rechts,links;
        Puffer(int n){rechts=new int[n];links=new int[n];}
    }
    Puffer puffer(){return new Puffer(filter.length);}

    // Ab dem ersten Produkt >= p². So bleibt die Primzahl p selbst erhalten.
    static int abstand(long erster,long start,int p) {
        return erster>=start ? Math.toIntExact(erster-start) : (int)((p-(start-erster)%p)%p);
    }

    // Halboffenes Intervall der Indizes k, ohne den Sonderfall (3,5).
    Fund bereich(long von,long bis,Puffer b,LongConsumer ausgabe) throws InterruptedException {
        if(von<1 || bis<von || bis>letzteMitte(grenze)+1) throw new IllegalArgumentException();
        long sum=0,letzter=0;
        int aktiv=0;
        long[] feld=b.feld;
        for(long start=von;start<bis;start+=BLOCK) {
            if(Thread.interrupted()) throw new InterruptedException();
            int len=(int)Math.min(BLOCK,bis-start);
            int w=(len+63)/64;
            // Phase der ersten Mitte. Die Vorlage ist auch bei beliebigem Start zyklisch.
            int offset=(int)(start%RAD);
            int rest=offset&63;
            int wort=offset>>>6;
            for(int i=0;i<w;i++){
                feld[i]=feldVorlage(wort+i,rest);
            }
            // Die Vorlage schließt auch 5,7,11,13,17 selbst aus.
            if(start<=3) for(long k=start;k<=3 && k<bis;k++) feld[0]&=~(1L<<(k-start));
            long max=6*(start+len-1)+1;
            while(aktiv<filter.length) {
                int p=filter[aktiv];
                long quadrat=(long)p*p;
                if(quadrat>max) break;
                b.rechts[aktiv]=abstand((quadrat-1)/6,start,p);
                int zusatz=p%6==1?4:2;
                b.links[aktiv]=abstand(((long)p*(p+zusatz)+1)/6,start,p);
                aktiv++;
            }
            for(int i=0;i<aktiv;i++) {
                int p=filter[i], j=b.rechts[i];
                for(;j<len;j+=p) feld[j>>>6]|=1L<<(j&63);
                b.rechts[i]=j-len;
                j=b.links[i];
                for(;j<len;j+=p) feld[j>>>6]|=1L<<(j&63);
                b.links[i]=j-len;
            }
            if((len&63)!=0) feld[w-1]|=-1L<<(len&63);
            for(int i=0;i<w;i++) {
                long frei=~feld[i];
                sum+=Long.bitCount(frei);
                if(frei!=0) {
                    long basis=start+64L*i;
                    letzter=6*(basis+63-Long.numberOfLeadingZeros(frei))-1;
                    if(ausgabe!=null) while(frei!=0) {
                        ausgabe.accept(6*(basis+Long.numberOfTrailingZeros(frei))-1);
                        frei&=frei-1;
                    }
                }
            }
        }
        return new Fund(sum,letzter);
    }

    static long feldVorlage(int i,int r) {
        return r==0 ? VORLAGE[i] : (VORLAGE[i]>>>r)|(VORLAGE[i+1]<<(64-r));
    }
}
