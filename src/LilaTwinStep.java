import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.CRC32C;

/** Validated persistent transitions for the 19# twin wheel. */
public final class LilaTwinStep {
    private static final int[] P={23,29,31,37,41,43,47,53,59,61,67,71,73,79};
    private static final int MAGIC=0x4c545331;
    private final byte[][] table;
    private LilaTwinStep(byte[][] t){table=t;}
    public int size(){return P.length;}
    public int prime(int i){return P[i];}
    public int delta(int gap,int i){
        if(gap<=0||gap%6!=0||gap/6>=table.length||table[gap/6]==null)throw new IllegalArgumentException("Unknown gap");
        return table[gap/6][i];
    }
    public static LilaTwinStep generate(LilaTwinGap w){
        byte[][] t=new byte[256][];
        for(int i=0;i<w.size();i++){
            int d=w.gap(i),k=d/6;
            if(t[k]==null){t[k]=new byte[P.length];for(int j=0;j<P.length;j++)t[k][j]=(byte)(d%P[j]);}
        }
        return new LilaTwinStep(t);
    }
    private byte[] payload()throws IOException{
        var b=new ByteArrayOutputStream();
        try(var out=new DataOutputStream(b)){
            out.writeInt(LilaTwinGap.PERIOD);out.writeInt(P.length);
            for(int p:P)out.writeInt(p);
            for(int k=1;k<table.length;k++)if(table[k]!=null){out.writeByte(k);out.write(table[k]);}
        }
        return b.toByteArray();
    }
    public void save(Path path)throws IOException{
        byte[] b=payload();var crc=new CRC32C();crc.update(b);
        Path parent=path.toAbsolutePath().getParent();Files.createDirectories(parent);
        Path tmp=Files.createTempFile(parent,"twinstep-",".tmp");
        try{
            try(var out=new DataOutputStream(Files.newOutputStream(tmp))){out.writeInt(MAGIC);out.writeInt(1);out.writeLong(crc.getValue());out.write(b);}
            Files.move(tmp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
        }finally{Files.deleteIfExists(tmp);}
    }
    public static LilaTwinStep load(Path path,LilaTwinGap w)throws IOException{
        var expected=generate(w);byte[] b=expected.payload();
        if(Files.size(path)!=16L+b.length)throw new IOException("Invalid transition size");
        try(var in=new DataInputStream(Files.newInputStream(path))){
            if(in.readInt()!=MAGIC||in.readInt()!=1)throw new IOException("Invalid transition header");
            long checksum=in.readLong();byte[] actual=in.readNBytes(b.length);
            var crc=new CRC32C();crc.update(actual);
            if(checksum!=crc.getValue()||!Arrays.equals(b,actual)||in.read()!=-1)throw new IOException("Invalid transition data");
        }
        return expected;
    }
    public static LilaTwinStep open(Path path,LilaTwinGap w)throws IOException{
        if(!Files.exists(path))generate(w).save(path);
        return load(path,w);
    }
    public int[] registers(LilaDecimal x){
        int[] r=new int[P.length];for(int i=0;i<P.length;i++)r[i]=(int)x.mod(P[i]);return r;
    }
    public void advance(int[] r,int gap){
        if(r.length!=P.length)throw new IllegalArgumentException("Register count");
        if(gap<=0||gap%6!=0||gap/6>=table.length||table[gap/6]==null)throw new IllegalArgumentException("Unknown gap");
        byte[] d=table[gap/6];
        for(int i=0;i<P.length;i++){int v=r[i]+d[i];r[i]=v>=P[i]?v-P[i]:v;}
    }
    public boolean survives(int[] r,int through){
        if(r.length!=P.length)throw new IllegalArgumentException("Register count");
        for(int i=0;i<P.length&&P[i]<=through;i++)if(r[i]==0||r[i]==P[i]-2)return false;
        return true;
    }
}
