import java.nio.file.*;
import java.util.*;

public class MatrixTest {
    public static void main(String[] args) throws Exception {
        Path dir=Files.createTempDirectory("MatrixTest");
        dir.toFile().deleteOnExit();
        int[] wheels={2310,30030,510510,9699690};
        int[] sizes={135,1485,22275,378675};
        int limit=10_000_000;
        // Unabhängiges kleines Sieb einschließlich der zweiten 9699690er-Periode.
        BitSet reference=new BitSet(limit+1);
        reference.set(5,limit+1);
        for (int p=2;p*p<=limit;p++) for (int j=p*p;j<=limit;j+=p) reference.clear(j);
        var caches=new ArrayList<LilaCache>();
        for (int w:wheels) {
            Path file=dir.resolve(w+".bits");
            file.toFile().deleteOnExit();
            new LilaCache(file,limit,w);
            var cache=new LilaCache(file,limit,w);
            BitSet got=new BitSet();
            cache.visit(limit,p->got.set((int)p));
            if (!reference.equals(got) || cache.created || cache.primes!=got.cardinality()+2)
                throw new AssertionError("Filter "+w);
            caches.add(cache);
        }
        for (int i=0;i<wheels.length;i++) {
            var r=new PaarRad(wheels[i]);
            if (r.size()!=sizes[i]) throw new AssertionError("Restklassen");
            for (long n:new long[]{20, wheels[i]-99, 536870910L, 999999900001L}) {
                var start=LilaLong.of(n);
                var expected=new ArrayList<LilaLong>();
                LilaFenster.count(start,100000,expected::add);
                for (var c:caches) {
                    var found=new ArrayList<LilaLong>();
                    int count=r.count(start,100000,c,found::add);
                    if (count!=expected.size() || !found.equals(expected))
                        throw new AssertionError(c.wheel+"/"+wheels[i]+" bei "+n);
                }
            }
        }
        System.out.println("16 Kombinationen OK");
    }
}
