import java.nio.file.*;
import java.util.zip.*;
import java.io.*;

class Grenztest {
    public static void main(String[] args) throws Exception {
        int max=2*FensterLabor.BLOCK+7;
        boolean[] composite=new boolean[max+1];
        for(int p=2;p*p<=max;p++) if(!composite[p])
            for(int j=p*p;j<=max;j+=p) composite[j]=true;
        long count=0;
        for(int i=2;i<=max;i++){
            if(!composite[i])count++;
            if(i<=24 || i==49 || i==121 || i==65536 || Math.abs(i-FensterLabor.BLOCK)<6 ||
                Math.abs(i-2*FensterLabor.BLOCK)<6 || i==max){
                for(boolean bit:new boolean[]{false,true})
                    if(Vergleichssiebe.zaehle(i,2,bit)!=count) throw new AssertionError(i);
                if(new FensterLabor((int)Math.ceil(Math.sqrt(i))).zaehle(i,2)!=count)
                    throw new AssertionError(i);
            }
        }
        try {
            WindowsVergleich.pruefen(new byte[]{1,2,3});
            throw new AssertionError("Falscher Hash akzeptiert");
        } catch(IOException erwartet) {}
        Path temp=Files.createTempDirectory("lila-test");
        ByteArrayOutputStream data=new ByteArrayOutputStream();
        try(ZipOutputStream zip=new ZipOutputStream(data)){
            zip.putNextEntry(new ZipEntry("bin/primesieve.exe"));
            zip.write(42);
        }
        Path datei=WindowsVergleich.auspacken(data.toByteArray(),temp);
        if(Files.readAllBytes(datei)[0]!=42)throw new AssertionError();
        Files.delete(datei);
        Files.delete(datei.getParent());
        Files.delete(temp);
        System.out.println("OK: kleine Zahlen, Quadrate, Fenstergrenzen, Hash-Ablehnung und ZIP-Pfad");
    }
}
