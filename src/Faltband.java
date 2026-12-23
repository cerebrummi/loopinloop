import java.math.BigInteger;
import java.awt.*;
import java.util.Arrays;
import javax.swing.*;

public class Faltband {
    // Jede Stufe teilt sich das vorige Muster mit allen ihren Kopien.
    private static class Muster {
        final Muster kleiner;
        final int p;
        final BigInteger breite;

        Muster(Muster kleiner, int p) {
            this.kleiner = kleiner;
            this.p = p;
            breite = kleiner == null ? BigInteger.ONE :
                kleiner.breite.multiply(BigInteger.valueOf(p));
        }

        // Adresse 1 ist der feste Ursprung. Nur das gewünschte Fenster belegen.
        void auffalten(BigInteger start, byte[] ziel, int anzahl) {
            if (kleiner == null) {
                Arrays.fill(ziel, 0, anzahl, (byte) 1);
                return;
            }
            int teil = kleiner.breite.min(BigInteger.valueOf(anzahl)).intValueExact();
            kleiner.auffalten(start, ziel, teil);
            // Ein voller Umlauf ab beliebiger Adresse wiederholt sich.
            while (teil < anzahl) {
                int kopie = Math.min(teil, anzahl - teil);
                System.arraycopy(ziel, 0, ziel, teil, kopie);
                teil += kopie;
            }
            int rest = start.mod(BigInteger.valueOf(p)).intValue();
            int erster = (p - rest) % p;
            for (long i = erster; i < anzahl; i += p) ziel[(int)i] = 0;
        }
    }

    private Muster band = new Muster(null, 1);
    // Bei Breite 1 verweist der Kopf wieder auf das einzige L.
    private BigInteger kopf = BigInteger.ZERO;

    public BigInteger breite() { return band.breite; }

    public byte[] fenster(BigInteger versatz, int anzahl) {
        if (anzahl < 0 || anzahl > 10000000) throw new IllegalArgumentException("Fenstergröße");
        byte[] daten = new byte[anzahl];
        if (anzahl > 0) band.auffalten(kopf.add(versatz).add(BigInteger.ONE), daten, anzahl);
        return daten;
    }

    public int weiter() {
        boolean lebt = fenster(BigInteger.ZERO, 1)[0] == 1;
        kopf = kopf.add(BigInteger.ONE).mod(breite()); // S
        if (!lebt) return 0;
        int p = 2;
        while (!breite().gcd(BigInteger.valueOf(p)).equals(BigInteger.ONE)) p++;
        // X und F als gemeinsame Anweisung. Die Ausführung erfolgt beim Lesen.
        band = new Muster(band, p);
        // Nach der Vergrößerung ist die nächste absolute Adresse p+1.
        kopf = BigInteger.valueOf(p).mod(breite());
        return p;
    }

    static void pruefe(boolean ok, String ort) {
        if (!ok) throw new AssertionError(ort);
    }

    static void test() {
        Faltband f = new Faltband();
        byte[] roh = {1};
        long stellen = 0;
        for (int n=1; n<=19; n++) {
            if (n>1) {
                boolean aktiv = roh[0]==1;
                byte alt = roh[0];
                System.arraycopy(roh,1,roh,0,roh.length-1);
                roh[roh.length-1] = alt;
                if (aktiv) {
                    int w = roh.length;
                    roh = Arrays.copyOf(roh,w*n);
                    for (int j=1; j<n; j++) System.arraycopy(roh,0,roh,j*w,w);
                    for (int j=n-1; j<roh.length; j+=n) roh[j]=0;
                }
                pruefe(f.weiter()==(aktiv?n:0),"Filter "+n);
            }
            pruefe(f.breite().intValueExact()==roh.length,"Breite "+n);
            pruefe(Arrays.equals(roh,f.fenster(BigInteger.ZERO,roh.length)),"Band "+n);
            byte[] rand=f.fenster(BigInteger.valueOf(roh.length-1),250);
            for (int j=0;j<rand.length;j++)
                pruefe(rand[j]==roh[(roh.length-1+j)%roh.length],"Rand "+n);
            stellen+=roh.length;
        }
        System.out.println("Stufen 1 bis 19 vollständig gleich. Geprüfte Bandstellen "+stellen);
        java.util.Random zufall=new java.util.Random(42);
        for(int n=20;n<=101;n++) {
            boolean prim=true;
            for(int d=2;d<n;d++) if(n%d==0) prim=false;
            pruefe(f.weiter()==(prim?n:0),"Steuerung "+n);
            if(n!=29 && n!=101) continue;
            BigInteger w=f.breite();
            BigInteger soll=BigInteger.ONE;
            for(int a=2;a<=n;a++){
                boolean istPrim=true;
                for(int d=2;d<a;d++) if(a%d==0) istPrim=false;
                if(istPrim) soll=soll.multiply(BigInteger.valueOf(a));
            }
            pruefe(w.equals(soll),"Breite "+n);
            for(int i=0;i<100;i++){
                BigInteger v=i==0?w.subtract(BigInteger.ONE):new BigInteger(w.bitLength()+3,zufall);
                byte[] b=f.fenster(v,257);
                for(int j=0;j<b.length;j++){
                    BigInteger adr=v.add(BigInteger.valueOf(n+1+j));
                    pruefe((b[j]==1)==adr.gcd(w).equals(BigInteger.ONE),"Fenster "+n);
                }
            }
            System.out.println("Stufe "+n+"   Breite "+w+"   100 Fenster mit je 257 Stellen OK");
        }
        System.out.println("Alle Tests bestanden.");
    }

    static JPanel ansicht(boolean testen) {
        JPanel rahmen=new JPanel(new BorderLayout());
        JPanel leiste=new JPanel();
        JSpinner stufe=new JSpinner(new SpinnerNumberModel(7,1,101,1));
        JTextField versatz=new JTextField("0",15);
        JButton lesen=new JButton("Auffalten");
        JButton weiter=new JButton("Nächste Runde");
        leiste.add(new JLabel("Stufe")); leiste.add(stufe);
        leiste.add(new JLabel("Versatz ab Kopf")); leiste.add(versatz);
        leiste.add(lesen); leiste.add(weiter);
        JTextArea aus=new JTextArea(23,78);
        aus.setFont(new Font(Font.MONOSPACED,Font.PLAIN,15));
        aus.setBackground(new Color(247,249,245));
        aus.setForeground(new Color(18,55,67));
        aus.setMargin(new Insets(16,18,16,18));
        aus.setEditable(false);
        lesen.addActionListener(e -> {
            try {
                stufe.commitEdit();
                int n=(int)stufe.getValue();
                BigInteger v=new BigInteger(versatz.getText().trim());
                Faltband f=new Faltband();
                for(int j=2;j<=n;j++) f.weiter();
                BigInteger start=v.add(BigInteger.valueOf(n+1));
                StringBuilder s=new StringBuilder("CP  /  Runde "+n+"     Breite "+f.breite()
                    +"\nErste angezeigte Adresse "+start+"\n\n");
                s.append("     60 Stellen in Zehnergruppen, jeweils nach dem Filter\n");
                java.util.List<Muster> stapel=new java.util.ArrayList<>();
                for(Muster m=f.band;m!=null;m=m.kleiner) stapel.add(0,m);
                byte[] zeile=new byte[60];
                for(Muster m:stapel) {
                    m.auffalten(start,zeile,60);
                    s.append(String.format("%4s ",m.p==1?"L":"F"+m.p));
                    for(int j=0;j<60;j++){
                        if(j%10==0) s.append(' ');
                        s.append(zeile[j]==1?'L':'M');
                    }
                    s.append('\n');
                }
                s.append("\nDie letzte Zeile ist das fertige Fenster. Alle Zeilen sind\nauf dieselben Zahlen ausgerichtet. Versatz 0 beginnt bei CP[1].");
                aus.setText(s.toString()); aus.setCaretPosition(0);
            } catch(NumberFormatException | java.text.ParseException ex) {
                aus.setText("Bitte eine ganze Zahl eingeben.");
            }
        });
        weiter.addActionListener(e -> {
            if(stufe.getNextValue()!=null) stufe.setValue(stufe.getNextValue());
            lesen.doClick();
        });
        versatz.addActionListener(e->lesen.doClick());
        rahmen.add(leiste,BorderLayout.NORTH);
        rahmen.add(new JScrollPane(aus),BorderLayout.CENTER);
        lesen.doClick();
        if (testen) {
            pruefe(aus.getText().contains("Breite 210"), "Start");
            weiter.doClick();
            pruefe(aus.getText().contains("Runde 8"),"Weiter");
            stufe.setValue(101);
            versatz.setText("100000000000000000000000");
            lesen.doClick();
            pruefe(aus.getText().contains("F101"),"Großes Fenster");
            versatz.setText("xyz"); lesen.doClick();
            pruefe(aus.getText().contains("ganze Zahl"),"Eingabe");
        }
        return rahmen;
    }

    static void anzeigen() {
        JFrame rahmen=new JFrame("LILA   |   CP auffalten");
        rahmen.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        rahmen.setContentPane(ansicht(false));
        rahmen.pack(); rahmen.setLocationRelativeTo(null);
        rahmen.setVisible(true);
    }

    public static void main(String[] args) throws Exception {
        if(args.length>0 && args[0].equals("test")) {
            SwingUtilities.invokeAndWait(() -> ansicht(true));
            System.out.println("Swing-Komponenten und Bedienung ohne Bildschirm OK");
            test();
        }
        else SwingUtilities.invokeLater(Faltband::anzeigen);
    }
}
