import java.util.*;
import java.nio.file.*;
import java.io.*;

public class LilaCacheTest {
    public static void main(String[] args) throws Exception {
        Path dir=Files.createTempDirectory("LilaTest");
        Path file=dir.resolve("test.bits");
        try {
            var a=new LilaCache(file,1_000_000);
            var b=new LilaCache(file,1_000_000);
            if (!a.created || b.created || b.primes!=78498) throw new AssertionError();
            var primes=new FensterLabor(1_000_000).filterKopie();
            int[] k={2};
            b.visit(1_000_000,p->{if (p!=primes[k[0]++]) throw new AssertionError();});
            if (k[0]!=primes.length) throw new AssertionError();
            for (long start : new long[]{0,5,121,999_999,241_590_000_000L,999_999_900_001L}) {
                List<LilaLong> x=new ArrayList<>(),y=new ArrayList<>();
                LilaFenster.count(LilaLong.of(start),100000,x::add);
                LilaFenster.count(LilaLong.of(start),100000,y::add,b::visit);
                if (!x.equals(y)) throw new AssertionError("Fenster "+start);
            }
            // Separates Testfile, da Windows gemappte Dateien gesperrt halten kann.
            byte[] data=Files.readAllBytes(file);
            data[18]^=1;
            var bad=Files.write(dir.resolve("bad.bits"),data);
            try { new LilaCache(bad,1_000_000); throw new AssertionError(); }
            catch (IOException expected) { if (!expected.getMessage().contains("beschaedigt")) throw expected; }
            System.out.println("Cache OK");
        } finally {
            dir.toFile().deleteOnExit();
            for (String f : List.of("test.bits","bad.bits")) dir.resolve(f).toFile().deleteOnExit();
        }
    }
}
