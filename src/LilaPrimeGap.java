import java.io.*;
import java.nio.*;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.function.LongConsumer;
import java.util.zip.*;

/** Die ersten zwei Primzahlen sind bereits im 6er-Fenster berücksichtigt. */
final class LilaPrimeGap {
    private static final long MAGIC=0x4c494c4150470001L;
    static final int BLOCK=4096;
    private final long limit;
    private final int count;
    private final ByteBuffer gaps;
    final boolean created;

    static void encode(DataOutputStream out,int i,long previous,long p) throws IOException {
        if (p<=previous || (p&1)==0) throw new IOException("Filterreihenfolge");
        if (i%BLOCK==0) out.writeLong(p);
        else {
            long half=(p-previous)/2;
            if (half<=255) out.writeByte((int)half);
            else { out.writeByte(0); out.writeLong(p); }
        }
    }

    static long decode(ByteBuffer data,int i,long p) {
        if (i%BLOCK==0) return data.getLong();
        int half=Byte.toUnsignedInt(data.get());
        return half==0?data.getLong():p+2L*half;
    }

    LilaPrimeGap(Path file,LilaCache source,long max) throws IOException {
        limit=max;
        count=Math.toIntExact(source.primes-2);
        created=Files.notExists(file);
        if (created) {
            Path tmp=Files.createTempFile(file.toAbsolutePath().getParent(),"gap-", ".part");
            try {
                CRC32C check=new CRC32C();
                try (var out=new DataOutputStream(new CheckedOutputStream(
                        new BufferedOutputStream(Files.newOutputStream(tmp),1<<20),check))) {
                    out.writeLong(MAGIC); out.writeLong(limit); out.writeInt(count);
                    class Writer implements LongConsumer {
                        long previous=3;
                        int index;
                        public void accept(long p) {
                            try { encode(out,index++,previous,p); }
                            catch(IOException ex) { throw new UncheckedIOException(ex); }
                            previous=p;
                        }
                    }
                    var writer=new Writer();
                    source.visit(limit,writer);
                    if (writer.index!=count) throw new IOException("Filteranzahl");
                    out.writeInt((int)check.getValue());
                }
                Files.move(tmp,file);
            } finally { Files.deleteIfExists(tmp); }
        }
        try (var ch=FileChannel.open(file,StandardOpenOption.READ)) {
            int length=Math.toIntExact(ch.size());
            if (length<24+count) throw new IOException("Filterdatei zu kurz");
            var data=ch.map(FileChannel.MapMode.READ_ONLY,0,length);
            CRC32C check=new CRC32C();
            check.update(data.slice(0,length-4));
            if (data.getLong()!=MAGIC || data.getLong()!=limit || data.getInt()!=count ||
                data.getInt(length-4)!=(int)check.getValue()) throw new IOException("Pruefung fehlgeschlagen: "+file);
            gaps=data.slice(20,length-24);
        }
        if (created) verify(source);
    }

    void verify(LilaCache source) throws IOException {
        var b=gaps.duplicate();
        class Check implements LongConsumer {
            int i;
            long p;
            public void accept(long expected) {
                p=decode(b,i++,p);
                if (p!=expected) throw new IllegalStateException("Abweichung bei Filter "+i);
            }
        }
        var c=new Check();
        source.visit(limit,c);
        if (c.i!=count || b.hasRemaining()) throw new IOException("Unvollstaendige Filterfolge");
    }

    void visit(long end,LongConsumer action) {
        if (end>limit) throw new IllegalArgumentException("Filter fehlen");
        var data=gaps.duplicate();
        long p=3;
        for (int i=0;i<count;i++) {
            p=decode(data,i,p);
            if (p>end) return;
            action.accept(p);
        }
    }
}
