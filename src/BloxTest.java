import java.nio.file.*;
import java.util.*;

public class BloxTest {
    public static void main(String[] args) throws Exception {
        Path dir=Files.createTempDirectory("BloxTest");
        dir.toFile().deleteOnExit();
        int max=10_000_000;
        var source=new LilaCache(dir.resolve("old"),max,BloxRad.BASE);
        dir.resolve("old").toFile().deleteOnExit();
        for (long w:new long[]{BloxRad.W23,BloxRad.W29}) {
            Path file=dir.resolve(w+".bits");
            file.toFile().deleteOnExit();
            new BloxRad(file,source,w,max);
            var rad=new BloxRad(file,source,w,max);
            if (rad.created) throw new AssertionError();
            for (var reader:List.of(rad.gaps(16).reader(),rad.gaps(8).reader(),rad.gaps(4).reader(),rad.fold())) {
                for (long end:new long[]{4,23,29,1000,9699691,max}) {
                    var a=new BitSet();
                    var b=new BitSet();
                    source.visit(end,p->a.set((int)p));
                    long[] last={0};
                    reader.visit(end,p->{
                        if (p<=last[0] || p>end) throw new AssertionError();
                        b.set((int)p); last[0]=p;
                    });
                    if (!a.equals(b)) throw new AssertionError("Filter "+w);
                }
            }
            for (long split:new long[]{1L<<31,1L<<32,w,10_000_000_000L-1000}) {
                List<Long> got=new ArrayList<>(),expected=new ArrayList<>();
                BloxRad.unfold(w,split-1000,split+1000,(x,i)->got.add(x));
                for (long x=split-1000;x<=split+1000;x++) {
                    long a=x,b=w;
                    while (b>0) { long r=a%b; a=b; b=r; }
                    if (a==1) expected.add(x);
                }
                if (!got.equals(expected)) throw new AssertionError("Grenze "+split);
            }
        }
        var g=new BloxRad.Gaps(2,8);
        g.accept(509,0);
        if (Byte.toUnsignedInt(g.bytes[0])!=255) throw new AssertionError();
        try { g.accept(1021,0); throw new AssertionError(); }
        catch (ArithmeticException expected) { }
        System.out.println("BLOX Selbsttest OK");
    }
}
