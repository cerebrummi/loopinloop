import java.io.*;
import java.nio.*;
import java.nio.channels.FileChannel;
import java.nio.file.*;
import java.util.function.LongConsumer;
import java.util.zip.CRC32C;

/** Eine Datei je Filtergrenze und Rad. Die alte 30er-Datei bleibt lesbar. */
final class LilaCache {
    static final long MAX = 10_000_000_000L;
    private static final long MAGIC = 0x4c494c4133300001L;
    private final ByteBuffer bits;
    private final long limit;
    final int wheel;
    private final int[] residues;
    private final int stride;
    final boolean created;
    final long primes;

    static int lastPrime(int wheel) {
        return switch(wheel) {
            case 30 -> 5;
            case 210 -> 7;
            case 2310 -> 11;
            case 30030 -> 13;
            case 510510 -> 17;
            case 9699690 -> 19;
            default -> throw new IllegalArgumentException("Unbekannte Periode");
        };
    }
    private static final int[] FACTORS={5,7,11,13,17,19};

    static boolean unit(int n,int m) {
        while (m!=0) { int r=n%m; n=m; m=r; }
        return n==1;
    }

    LilaCache(Path file,long limit) throws IOException { this(file,limit,30); }

    LilaCache(Path file,long limit,int wheel) throws IOException {
        if (limit<30 || limit>MAX)
            throw new IllegalArgumentException("Filtergrenze oder Rad");
        lastPrime(wheel);
        this.limit=limit;
        this.wheel=wheel;
        residues=java.util.stream.IntStream.range(1,wheel).filter(i->unit(i,wheel)).toArray();
        stride=residues.length/8;
        long magic=wheel==30 ? MAGIC : MAGIC ^ ((long)wheel<<16);
        int length=Math.toIntExact((limit/wheel+1)*stride);
        created=Files.notExists(file);
        if (created) {
            Path tmp=Files.createTempFile(file.toAbsolutePath().getParent(),"lila-", ".part");
            try {
                build(tmp,length/stride,magic);
                Files.move(tmp,file);
            } finally { Files.deleteIfExists(tmp); }
        }
        try (FileChannel ch=FileChannel.open(file,StandardOpenOption.READ)) {
            if (ch.size()!=length+28L) throw new IOException("Falsche Dateilaenge: "+file);
            ByteBuffer data=ch.map(FileChannel.MapMode.READ_ONLY,0,ch.size());
            if (data.getLong()!=magic || data.getLong()!=limit)
                throw new IOException("Unpassendes Dateiformat: "+file);
            bits=data.slice(16,length);
            CRC32C crc=new CRC32C();
            crc.update(data.slice(0,length+24));
            primes=data.getLong(16+length);
            if ((int)crc.getValue()!=data.getInt(length+24) || (limit==MAX && primes!=455_052_511L))
                throw new IOException("Filterdatei beschaedigt: "+file);
        }
    }

    private void build(Path tmp,int groups,long magic) throws IOException {
        int base=(int)LilaLong.of(limit).sqrt();
        FensterLabor lila=new FensterLabor(base);
        boolean[] small=new boolean[base+1];
        for (int p : lila.filterKopie()) small[p]=true;
        long count=2;
        for (int p:FACTORS) if (p<=lastPrime(wheel)) count++;
        int batch=Math.max(1,FensterLabor.BLOCK/wheel);
        CRC32C crc=new CRC32C();
        try (var out=new DataOutputStream(new java.util.zip.CheckedOutputStream(
                new BufferedOutputStream(Files.newOutputStream(tmp)),crc))) {
            out.writeLong(magic);
            out.writeLong(limit);
            for (int g=0;g<groups;g+=batch) {
                int n=Math.min(batch,groups-g);
                long origin=(long)wheel*g;
                // Das größte Rad umfasst mehrere aufeinanderfolgende Siebfenster.
                int offset0=0;
                byte[] segment=lila.fenster(origin+1,Math.min(wheel*n,FensterLabor.BLOCK));
                byte[] packed=new byte[n*stride];
                for (int j=0;j<n;j++) {
                    for (int b=0;b<residues.length;b++) {
                        int offset=wheel*j+residues[b];
                        long p=origin+offset;
                        if (p>limit) break;
                        if (offset>offset0+segment.length) {
                            offset0+=segment.length;
                            segment=lila.fenster(origin+offset0+1,Math.min(wheel*n-offset0,FensterLabor.BLOCK));
                        }
                        if (p<=base ? small[(int)p] : segment[offset-offset0-1]==0) {
                            packed[j*stride+(b>>>3)] |= (byte)(1<<(b&7));
                            count++;
                        }
                    }
                }
                out.write(packed);
                if (limit==MAX && g%Math.max(batch,groups/10/batch*batch)==0) System.out.println("Filteraufbau "+wheel+"er "+100L*g/groups+" %");
            }
            if (limit==MAX && count!=455_052_511L) throw new IOException("Filteranzahl falsch: "+count);
            out.writeLong(count);
            out.writeInt((int)crc.getValue());
        }
    }

    // Nur Lesezugriff für das Verdichten des geprüften 19#-Filters.
    ByteBuffer source19(long expectedLimit) {
        if (wheel!=9699690 || limit!=expectedLimit) throw new IllegalArgumentException();
        return bits.asReadOnlyBuffer();
    }

    void visit(long end,LongConsumer use) {
        if (end>limit) throw new IllegalArgumentException("Filter fehlen");
        for (int p:FACTORS) if (p<=lastPrime(wheel) && p<=end) use.accept(p);
        var view=bits.duplicate();
        for (long origin=0;origin<=end;origin+=wheel) {
            for (int j=0;j<stride;j++) {
                int mask=view.get()&255;
                while (mask!=0) {
                    long p=origin+residues[j*8+Integer.numberOfTrailingZeros(mask)];
                    if (p>end) return;
                    use.accept(p);
                    mask &= mask-1;
                }
            }
        }
    }
}
