import java.math.BigInteger;
import java.util.Random;
public final class LilaTwinPeriodenWanderer {
    private static final BigInteger ONE=BigInteger.ONE;
    private final LilaTwinFaltungen wheel;
    private BigInteger base,residue;
    public LilaTwinPeriodenWanderer(LilaTwinFaltungen wheel,BigInteger start){
        if(start.signum()<0)throw new IllegalArgumentException("Negative start");
        this.wheel=wheel;
        BigInteger[] qr=start.divideAndRemainder(wheel.period);
        base=qr[0].multiply(wheel.period);
        normalize(wheel.next(qr[1]));
    }
    private void normalize(BigInteger r){
        if(r.compareTo(wheel.period)>=0){base=base.add(wheel.period);r=r.subtract(wheel.period);}
        residue=r;
    }
    public BigInteger address(){return base.add(residue);}
    public BigInteger residue(){return residue;}
    public void advance(){normalize(wheel.next(residue.add(ONE)));}
    static void check(boolean b){if(!b)throw new AssertionError();}
    public static void main(String[] args){
        Random rng=new Random(20261225);
        int checks=0;
        try {
            new LilaTwinPeriodenWanderer(LilaTwinFaltungen.of(3),ONE.negate());
            throw new AssertionError("Negative start accepted");
        } catch(IllegalArgumentException expected) { /* expected */ }
        for(int p:new int[]{3,5,7,11,13,19,47,97}){
            var w=LilaTwinFaltungen.of(p);
            for(int exp:new int[]{0,20,100,1000}){
                BigInteger base=BigInteger.TEN.pow(exp).divide(w.period).multiply(w.period);
                for(int j=0;j<32;j++){
                    BigInteger start=base.add(j<8?w.period.subtract(BigInteger.valueOf(j+1)).max(BigInteger.ZERO):new BigInteger(w.period.bitLength(),rng).mod(w.period));
                    var cursor=new LilaTwinPeriodenWanderer(w,start);
                    BigInteger expected=w.next(start);
                    for(int i=0;i<64;i++){
                        check(cursor.address().equals(expected));
                        check(cursor.residue().equals(expected.mod(w.period)));
                        cursor.advance();expected=w.next(expected.add(ONE));checks++;
                    }
                }
            }
        }
        System.out.println("PASS: "+checks+" cursor checks");
    }
}
