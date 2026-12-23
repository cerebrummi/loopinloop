import java.math.BigInteger;
import java.util.Random;
public final class LilaPrimorialTest {
    static void check(boolean b){if(!b)throw new AssertionError();}
    static void fails(Runnable r){try{r.run();}catch(ArithmeticException e){return;}throw new AssertionError("Expected arithmetic exception");}
    public static void main(String[] args){
        BigInteger limit=BigInteger.ONE.shiftLeft(96);
        var zero=LilaPrimorial.parse("0"); var one=LilaPrimorial.parse("1");
        var max=LilaPrimorial.from(limit.subtract(BigInteger.ONE));
        fails(()->max.add(one)); fails(()->zero.subtract(one)); fails(()->LilaPrimorial.from(limit));
        var n=LilaPrimorial.parse("1000");
        check(n.digit(0)==4 && n.digit(1)==1 && n.digit(2)==5 && n.digit(3)==4);
        Random rng=new Random(2026);
        for(int i=0;i<100000;i++){
            BigInteger a=new BigInteger(96,rng), b=new BigInteger(96,rng);
            var x=LilaPrimorial.from(LilaDecimal.from(a)); var y=LilaPrimorial.from(b);
            check(x.decimal().value().equals(a));
            check(LilaPrimorial.from(x.decimal()).equals(x));
            check(Integer.signum(x.compareTo(y))==Integer.signum(a.compareTo(b)));
            BigInteger s=a.add(b);
            if(s.compareTo(limit)>=0) fails(()->x.add(y)); else check(x.add(y).value().equals(s));
            if(a.compareTo(b)<0) fails(()->x.subtract(y)); else check(x.subtract(y).value().equals(a.subtract(b)));
            for(long p:new long[]{2,3,5,6,7,11,13,17,19,23,29,31,37,41,43,47,53,59,61,67,71,73,79,97,9999999967L})
                check(x.mod(p)==a.mod(BigInteger.valueOf(p)).longValueExact());
            long p=1+rng.nextLong(10000000000L);
            check(x.divide(p).multiply(p).add(LilaPrimorial.from(BigInteger.valueOf(x.mod(p)))).equals(x));
        }
        System.out.println("PASS: 100000 primorial and conversion cases");
    }
}
