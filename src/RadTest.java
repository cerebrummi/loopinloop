import java.nio.file.*;
import java.util.*;

public class RadTest {
    public static void main(String[] args) throws Exception {
        Path dir=Files.createTempDirectory("LilaRad");
        dir.toFile().deleteOnExit();
        int[] primes=new FensterLabor(1_000_000).filterKopie();
        for (int w:new int[]{30,210,2310}) {
            Path f=dir.resolve(w+".bits");
            f.toFile().deleteOnExit();
            new LilaCache(f,1_000_000,w);
            var cache=new LilaCache(f,1_000_000,w);
            int[] k={2};
            cache.visit(1_000_000,p->{if (p!=primes[k[0]++]) throw new AssertionError();});
            if (k[0]!=primes.length || cache.created || cache.primes!=primes.length) throw new AssertionError();
            var rad=new PaarRad(w);
            if (rad.size()!=(w==30?3:w==210?15:135)) throw new AssertionError();
            for (int i=0;i<w+3;i++) {
                long n=i<w?12+i:new long[]{999999900001L, 999999999L, 536870910L}[i-w];
                int width=i<w?1+i%97:100000;
                var start=LilaLong.of(n);
                var a=new ArrayList<LilaLong>();
                var b=new ArrayList<LilaLong>();
                int x=LilaFenster.count(start,width,a::add);
                int y=rad.count(start,width,cache,b::add);
                if (x!=y || !a.equals(b)) throw new AssertionError(w+" bei "+n);
            }
            System.out.println(w+"er OK");
        }
    }
}
