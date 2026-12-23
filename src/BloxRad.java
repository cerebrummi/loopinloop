import java.io.*;
import java.nio.*;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.function.LongConsumer;
import java.util.zip.*;

/** 23# und 29# als gefilterte Kopien der 19#-Restklassen. */
final class BloxRad {
    static final int BASE=9_699_690;
    static final long W23=23L*BASE, W29=29L*W23;
    static final int[] R=java.util.stream.IntStream.range(1,BASE)
            .filter(i->LilaCache.unit(i,BASE)).toArray();
    private static final long MAGIC=0x424c4f5800000001L;
    final long wheel,limit;
    final int size;
    final ByteBuffer bits;
    final boolean created;

    interface Reader { void visit(long end,LongConsumer output); }
    interface Step { void accept(long position,int sourceIndex); }

    static boolean keep(long x,long w) {
        return x%23!=0 && (w==W23 || x%29!=0);
    }

    // Der 19#-Index bis 10^10 bleibt unter 2^31. Die Position selbst benötigt long.
    static void unfold(long w,long from,long end,Step step) {
        for (long block=from/BASE;block<=end/BASE;block++) {
            long origin=block*BASE;
            int base=Math.toIntExact(block*R.length);
            for (int j=0;j<R.length;j++) {
                long x=origin+R[j];
                if (x>end) return;
                if (x>=from && keep(x,w)) step.accept(x,base+j);
            }
        }
    }

    private static final class Pack implements Step {
        final ByteBuffer src;
        final DataOutputStream out;
        int n,mask;
        long count;
        Pack(ByteBuffer src,DataOutputStream out,int included) {
            this.src=src; this.out=out; count=included;
        }
        public void accept(long x,int k) {
            if ((src.get(k>>>3)&(1<<(k&7)))!=0) {
                mask|=1<<(n&7);
                count++;
            }
            if ((++n&7)==0) flushByte();
        }
        void flushByte() {
            try { out.writeByte(mask); mask=0; }
            catch(IOException e) { throw new UncheckedIOException(e); }
        }
    }

    BloxRad(Path file,LilaCache source,long w,long max) throws IOException {
        if ((w!=W23 && w!=W29) || max<30 || max>LilaCache.MAX) throw new IllegalArgumentException();
        wheel=w; limit=max;
        int full=w==W23?36_495_360:1_021_870_080;
        if (max>=w) size=full;
        else {
            int[] n={0};
            unfold(w,1,max,(x,k)->n[0]++);
            size=n[0];
        }
        created=Files.notExists(file);
        if (created) {
            Path tmp=Files.createTempFile(file.toAbsolutePath().getParent(),"blox-",".part");
            try {
                CRC32C crc=new CRC32C();
                try (var out=new DataOutputStream(new CheckedOutputStream(
                        new BufferedOutputStream(Files.newOutputStream(tmp),1<<20),crc))) {
                    out.writeLong(MAGIC); out.writeLong(w); out.writeLong(max);
                    var p=new Pack(source.source19(max),out,w==W23?9:10);
                    unfold(w,1,max,p);
                    if ((p.n&7)!=0) p.flushByte();
                    if (p.count!=source.primes) throw new IOException("Filteranzahl falsch");
                    out.writeInt(p.n);
                    out.writeLong(p.count);
                    out.writeInt((int)crc.getValue());
                }
                Files.move(tmp,file);
            } finally { Files.deleteIfExists(tmp); }
        }
        try (var ch=FileChannel.open(file,StandardOpenOption.READ)) {
            int len=Math.toIntExact(ch.size());
            if (len<41) throw new IOException("Zu kurze Datei "+file);
            var map=ch.map(FileChannel.MapMode.READ_ONLY,0,len);
            CRC32C crc=new CRC32C();
            crc.update(map.slice(0,len-4));
            if (map.getLong()!=MAGIC || map.getLong()!=w || map.getLong()!=max ||
                map.getLong(len-12)!=source.primes || map.getInt(len-4)!=(int)crc.getValue() ||
                (map.getInt(len-16)+7L)/8!=len-40) throw new IOException("Filterdatei ungueltig "+file);
            bits=map.slice(24,len-40);
        }
    }

    void small(long end,LongConsumer output) {
        if (end>limit) throw new IllegalArgumentException();
        for (int p:new int[]{5,7,11,13,17,19,23,29})
            if (p<=end && (p<29 || wheel==W29)) output.accept(p);
    }

    static void emit(ByteBuffer b,int i,long x,LongConsumer out) {
        if ((b.get(i>>>3)&(1<<(i&7)))!=0) out.accept(x);
    }

    Reader fold() {
        return (end,out)->{
            small(end,out);
            var b=bits.duplicate();
            int[] i={0};
            unfold(wheel,1,end,(x,k)->emit(b,i[0]++,x,out));
        };
    }

    // Halbe Lücken der L-Spalten. Nach jeder Periode startet die Dekodierung neu.
    static final class Gaps implements Step {
        final byte[] bytes;
        final short[] shorts;
        final long[] anchors;
        final int[] escapeStart;
        byte[] extra=new byte[1024];
        int n,used;
        long previous=-1;
        static final int BLOCK=4096;

        Gaps(int size,int mode) {
            shorts=mode==16?new short[size]:null;
            bytes=mode==8?new byte[size]:mode==4?new byte[(size+1)/2]:null;
            anchors=mode==4?new long[(size+BLOCK-1)/BLOCK]:null;
            escapeStart=mode==4?new int[anchors.length]:null;
        }
        public void accept(long x,int ignored) {
            long diff=x-previous;
            if (diff<=0 || (diff&1)!=0 || diff>131070) throw new ArithmeticException("Abstand "+diff);
            int half=(int)(diff/2);
            if (shorts!=null) shorts[n]=(short)half;
            else if (half>255) throw new ArithmeticException("Byte-Ueberlauf "+diff);
            else if (anchors==null) bytes[n]=(byte)half;
            else {
                if (n%BLOCK==0) { anchors[n/BLOCK]=previous; escapeStart[n/BLOCK]=used; }
                if (half>15) {
                    if (used==extra.length) extra=java.util.Arrays.copyOf(extra,used*2);
                    extra[used++]=(byte)half;
                } else bytes[n>>>1]|=(byte)(half<<((n&1)*4));
            }
            previous=x;
            n++;
        }
        long payload() {
            if (shorts!=null) return 2L*n;
            return bytes.length+(anchors==null?0L:12L*anchors.length+used);
        }
    }

    record Table(Reader reader,long bytes) {}

    Table gaps(int mode) {
        if (mode!=4 && mode!=8 && mode!=16) throw new IllegalArgumentException();
        var g=new Gaps(size,mode);
        unfold(wheel,1,Math.min(wheel,limit),g);
        if (g.n!=size) throw new AssertionError("Radgroesse");
        Reader reader=(end,out)->{
            small(end,out);
            var b=bits.duplicate();
            int bit=0;
            for (long origin=0;origin<end;origin+=wheel) {
                long x=origin-1;
                int e=0;
                for (int j=0;j<size;j++) {
                    int h;
                    if (mode==16) h=Short.toUnsignedInt(g.shorts[j]);
                    else if (mode==8) h=Byte.toUnsignedInt(g.bytes[j]);
                    else {
                        if (j%Gaps.BLOCK==0) {
                            x=origin+g.anchors[j/Gaps.BLOCK];
                            e=g.escapeStart[j/Gaps.BLOCK];
                        }
                        h=(g.bytes[j>>>1]>>>((j&1)*4))&15;
                        if (h==0) h=Byte.toUnsignedInt(g.extra[e++]);
                    }
                    x+=2L*h;
                    if (x>end) return;
                    emit(b,bit++,x,out);
                }
            }
        };
        return new Table(reader,g.payload());
    }
}
