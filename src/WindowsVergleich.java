import java.io.*;
import java.net.*;
import java.nio.file.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;

/** Optionales, fest versioniertes Windows-x64-Referenzprogramm. */
public class WindowsVergleich {
    static final String ZIP="primesieve-13.0-win-x64.zip";
    static final String URL="https://github.com/kimwalisch/primesieve/releases/download/v13.0/"+ZIP;
    static final String SHA="e7118227e9b84e2b3c4bbbbb7001c797e631162bbc62c42b0c748437b5eb6de0";

    static void pruefen(byte[] data) throws Exception {
        String digest=HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(data));
        if(!SHA.equals(digest)) throw new IOException("SHA-256 stimmt nicht. Start verweigert. Quelle "+URL);
    }

    static Path auspacken(byte[] data,Path basis) throws Exception {
        Path exe=null;
        try(ZipInputStream zip=new ZipInputStream(new ByteArrayInputStream(data))) {
            for(ZipEntry e;(e=zip.getNextEntry())!=null;) {
                Path ziel=basis.resolve(e.getName()).normalize();
                if(!ziel.startsWith(basis)) throw new IOException("Unzulässiger Archivpfad");
                if(e.isDirectory()) continue;
                Files.createDirectories(ziel.getParent());
                Files.copy(zip,ziel);
                if(ziel.getFileName().toString().equalsIgnoreCase("primesieve.exe")) exe=ziel;
            }
        }
        if(exe==null) throw new IOException("primesieve.exe fehlt");
        return exe;
    }

    public static void main(String[] args) throws Exception {
        if(args.length!=3 || !args[2].equals("mit-primesieve")) throw new IllegalArgumentException();
        if(!System.getProperty("os.name").startsWith("Windows") ||
           !Set.of("amd64","x86_64").contains(System.getProperty("os.arch")))
            throw new IOException("Diese Referenz benötigt Windows und Java für x64.");
        Path cache=Path.of("messungen",ZIP);
        Files.createDirectories(cache.getParent());
        byte[] daten;
        if(Files.exists(cache)) {
            daten=Files.readAllBytes(cache);
            pruefen(daten);
        } else {
            System.out.println("Lade "+URL);
            URLConnection con=URI.create(URL).toURL().openConnection();
            con.setConnectTimeout(15000);
            con.setReadTimeout(30000);
            try(InputStream in=con.getInputStream()) { daten=in.readNBytes(1_000_000); }
            pruefen(daten);
            Files.write(cache,daten,StandardOpenOption.CREATE_NEW);
        }
        System.out.println("primesieve 13.0: SHA-256 geprüft.");
        Path temp=Files.createTempDirectory("lila-ref-");
        try {
            Path exe=auspacken(daten,temp);
            Siebvergleich.main(new String[]{args[0],args[1],exe.toString()});
        } finally {
            try(var pfade=Files.walk(temp)) {
                for(Path p:pfade.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(p);
            }
        }
    }
}
