import java.nio.file.*;
import java.util.*;

public class FeinTest {
    public static void main(String[] args) throws Exception {
        Path dir=Files.createTempDirectory("FeinTest");
        Path file=dir.resolve("filter.bits");
        dir.toFile().deleteOnExit();
        file.toFile().deleteOnExit();
        var cache=new LilaCache(file,1_000_000,9699690);
        for (int w:new int[]{210,2310,30,30030,510510,9699690}) {
            for (int pack:new int[]{1,6,30}) {
                var rad=new PaarRad(w,pack);
                for (long n:new long[]{20,Math.max(20,w-13),536870910L,999999900001L}) {
                    var start=LilaLong.of(n);
                    var expected=new ArrayList<LilaLong>();
                    var got=new ArrayList<LilaLong>();
                    LilaFenster.count(start,100000,expected::add);
                    int count=rad.count(start,100000,cache,got::add);
                    if (count!=expected.size() || !got.equals(expected)) throw new AssertionError(w+"/"+pack+" bei "+n);
                }
            }
        }
        System.out.println("Alle 18 Rad- und Tabellenkombinationen OK");
    }
}
