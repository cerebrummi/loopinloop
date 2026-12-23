import java.io.*;
import java.nio.*;
import java.nio.file.*;
import java.util.*;

public class PrimeGapTest {
    public static void main(String[] args) throws Exception {
        var bytes=new ByteArrayOutputStream();
        var out=new DataOutputStream(bytes);
        long prev=3;
        for (int i=0;i<8194;i++) {
            long x=prev+(i==0?6_469_693_230L:i%2==0?510:512);
            LilaPrimeGap.encode(out,i,prev,x);
            prev=x;
        }
        var b=ByteBuffer.wrap(bytes.toByteArray());
        prev=3;
        for (int i=0;i<8194;i++) {
            long x=LilaPrimeGap.decode(b,i,prev);
            if (x-prev!=(i==0?6_469_693_230L:i%2==0?510:512)) throw new AssertionError();
            prev=x;
        }
        if (b.hasRemaining()) throw new AssertionError();
        for (long width:new long[]{1_000_000_000L,10_000_000_000L})
            for (int s=0;s<6;s++) {
                long n=LilaFenster.slots(width,s);
                long right=s+6*(n-1)+2;
                if (right>=width || right+6<width) throw new AssertionError();
            }
        var refs=RadVergleich.windows(false);
        for (int i=1;i<=10;i++) {
            var w=refs.get(i-1);
            if (!w.start().equals(PrimeGapLauf.start(i,LilaLong.MAX,w.width()))) throw new AssertionError();
        }
        var dir=Files.createTempDirectory("LilaGapTest");
        dir.toFile().deleteOnExit();
        for (String file:List.of("src.bits","gap.bits","bad.bits")) dir.resolve(file).toFile().deleteOnExit();
        var src=new LilaCache(dir.resolve("src.bits"),1000000,9699690);
        Path file=dir.resolve("gap.bits");
        new LilaPrimeGap(file,src,1000000);
        var gap=new LilaPrimeGap(file,src,1000000);
        gap.verify(src);
        for (long end:new long[]{0,5,11,100,999983,1000000}) {
            List<Long> a=new ArrayList<>(),c=new ArrayList<>();
            src.visit(end,a::add);
            gap.visit(end,c::add);
            if (!a.equals(c)) throw new AssertionError();
        }
        byte[] bad=Files.readAllBytes(file);
        bad[500]^=1;
        var broken=Files.write(dir.resolve("bad.bits"),bad);
        try { new LilaPrimeGap(broken,src,1000000); throw new AssertionError(); }
        catch (IOException expected) { if (!expected.getMessage().contains("Pruefung")) throw expected; }
        System.out.println("PrimeGap Selbsttest OK");
    }
}
