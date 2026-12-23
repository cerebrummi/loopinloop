import java.io.*;
import java.nio.*;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.function.LongConsumer;
import java.util.zip.CRC32C;

/** Eine Datei pro Filtergrenze. Jedes Datenbyte beschreibt 30 aufeinanderfolgende Zahlen. */
final class LilaCache {
    static final long MAX = 10_000_000_000L;
    private static final long MAGIC = 0x4c494c4133300001L; // LILA30, Format 1
    private static final int[] R = {1,7,11,13,17,19,23,29};
    private static final int GROUPS = 16384;
    private final ByteBuffer bits;
    private final long limit;
    final boolean created;
    final long primes;

    LilaCache(Path file, long limit) throws IOException {
        if (limit < 30 || limit > MAX) throw new IllegalArgumentException("Filtergrenze");
        this.limit = limit;
        int length = (int)(limit / 30 + 1);
        created = Files.notExists(file);
        if (created) {
            Path tmp = Files.createTempFile(file.toAbsolutePath().getParent(),"lila30-", ".part");
            try {
                build(tmp,limit,length);
                Files.move(tmp,file);
            } finally { Files.deleteIfExists(tmp); }
        }
        try (FileChannel ch = FileChannel.open(file,StandardOpenOption.READ)) {
            if (ch.size() != length + 28L) throw new IOException("Falsche Dateilaenge: "+file);
            ByteBuffer data = ch.map(FileChannel.MapMode.READ_ONLY,0,ch.size());
            if (data.getLong()!=MAGIC || data.getLong()!=limit)
                throw new IOException("Unpassendes Dateiformat: "+file);
            bits = data.slice(16,length);
            CRC32C crc = new CRC32C();
            crc.update(data.slice(0,length+24));
            primes = data.getLong(16+length);
            if ((int)crc.getValue()!=data.getInt(length+24) || (limit==MAX && primes!=455_052_511L))
                throw new IOException("Filterdatei beschaedigt: "+file);
        }
    }

    private static void build(Path tmp,long limit,int length) throws IOException {
        int base = (int)LilaLong.of(limit).sqrt();
        FensterLabor lila = new FensterLabor(base);
        boolean[] small = new boolean[base+1];
        for (int p : lila.filterKopie()) small[p]=true;
        long count=3; // 2, 3 und 5
        CRC32C crc = new CRC32C();
        try (var out = new DataOutputStream(new java.util.zip.CheckedOutputStream(
                new BufferedOutputStream(Files.newOutputStream(tmp)),crc))) {
            out.writeLong(MAGIC);
            out.writeLong(limit);
            for (int g=0;g<length;g+=GROUPS) {
                int n = Math.min(GROUPS,length-g);
                long origin=30L*g;
                byte[] segment=lila.fenster(origin+1,30*n);
                byte[] packed=new byte[n];
                for (int j=0;j<n;j++) {
                    int mask=0;
                    for (int b=0;b<8;b++) {
                        int offset=30*j+R[b];
                        long p=origin+offset;
                        if (p<=limit && (p<=base ? small[(int)p] : segment[offset-1]==0))
                            mask |= 1<<b;
                    }
                    packed[j]=(byte)mask;
                    count+=Integer.bitCount(mask);
                }
                out.write(packed);
                if (limit==MAX && g%(GROUPS*2048)==0) System.out.println("Filteraufbau "+100L*g/length+" %");
            }
            if (limit==MAX && count!=455_052_511L) throw new IOException("Filteranzahl falsch: "+count);
            out.writeLong(count);
            out.writeInt((int)crc.getValue());
        }
    }

    // Eigene Cursor pro Aufruf, kein gemeinsamer veränderlicher Positionszeiger.
    void visit(long end, LongConsumer use) {
        if (end>limit) throw new IllegalArgumentException("Filter fehlen");
        if (end>=5) use.accept(5);
        var view = bits.duplicate();
        for (int g=0;g<=end/30;g++) {
            int mask=view.get(g)&255;
            while (mask!=0) {
                long p=30L*g+R[Integer.numberOfTrailingZeros(mask)];
                if (p>end) return;
                use.accept(p);
                mask &= mask-1;
            }
        }
    }
}
