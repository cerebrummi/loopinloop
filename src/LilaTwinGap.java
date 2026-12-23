import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.CRC32C;

/** Persistent cyclic twin-wheel gaps, in units of six. */
public final class LilaTwinGap {
    public static final int PERIOD=9699690, COUNT=378675;
    private static final int MAGIC=0x4c544731, VERSION=1;
    private static final int[] P={5,7,11,13,17,19};
    private final int[] residues;
    private final byte[] gaps;
    private LilaTwinGap(int[] r,byte[] g){residues=r;gaps=g;}
    private static boolean admissible(int x){
        if(x%6!=5)return false;
        for(int p:P)if(x%p==0||(x+2)%p==0)return false;
        return true;
    }
    public int size(){return residues.length;}
    public int residue(int i){return residues[i];}
    public int gap(int i){return 6*Byte.toUnsignedInt(gaps[i]);}
    public int rankAtOrAfter(int phase){
        if(phase<0||phase>=PERIOD)throw new IllegalArgumentException("phase");
        int i=Arrays.binarySearch(residues,phase);return i>=0?i:-i-1;
    }
    public static LilaTwinGap generate(){
        int[] r=new int[COUNT];int n=0;
        for(int x=5;x<PERIOD;x+=6)if(admissible(x))r[n++]=x;
        if(n!=COUNT)throw new AssertionError("count "+n);
        byte[] g=new byte[n];
        for(int i=0;i<n;i++){
            int d=(i+1<n?r[i+1]:r[0]+PERIOD)-r[i];
            if(d%6!=0||d/6>255||d<=0)throw new AssertionError("gap "+d);
            g[i]=(byte)(d/6);
        }
        return new LilaTwinGap(r,g);
    }
    private static long crc(byte[] b){var c=new CRC32C();c.update(b);return c.getValue();}
    public void save(Path path)throws IOException{
        Path parent=path.toAbsolutePath().getParent();Files.createDirectories(parent);
        Path tmp=Files.createTempFile(parent,"twingap-",".tmp");
        try{
            try(var out=new DataOutputStream(new BufferedOutputStream(Files.newOutputStream(tmp)))){
                out.writeInt(MAGIC);out.writeInt(VERSION);out.writeInt(PERIOD);out.writeInt(COUNT);
                out.writeInt(residues[0]);out.writeLong(crc(gaps));out.write(gaps);
            }
            Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        }finally{Files.deleteIfExists(tmp);}
    }
    public static LilaTwinGap load(Path path)throws IOException{
        try(var in=new DataInputStream(new BufferedInputStream(Files.newInputStream(path)))){
            if(in.readInt()!=MAGIC||in.readInt()!=VERSION||in.readInt()!=PERIOD||in.readInt()!=COUNT)throw new IOException("Invalid twin wheel header");
            int first=in.readInt();long checksum=in.readLong();byte[] g=in.readNBytes(COUNT);
            if(g.length!=COUNT||in.read()!=-1||crc(g)!=checksum)throw new IOException("Invalid twin wheel payload");
            int[] r=new int[COUNT];long x=first;
            for(int i=0;i<COUNT;i++){
                if(x<0||x>=PERIOD||!admissible((int)x)||g[i]==0)throw new IOException("Invalid residue or gap");
                r[i]=(int)x;x+=6*Byte.toUnsignedInt(g[i]);
            }
            if(x!=first+PERIOD)throw new IOException("Invalid cyclic period");
            return new LilaTwinGap(r,g);
        }
    }
    public static LilaTwinGap open(Path path)throws IOException{
        if(Files.exists(path))return load(path);
        var w=generate();w.save(path);return load(path);
    }
}
