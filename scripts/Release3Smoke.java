import com.esoislamerpothe.app.core.quran.QuranSearch;
import com.esoislamerpothe.app.core.zakat.ZakatEstimate;
import java.math.BigDecimal;

public class Release3Smoke {
    static void check(boolean condition) { if (!condition) throw new AssertionError("Check failed"); }
    static void rejects(Runnable fn) {
        try { fn.run(); throw new AssertionError("Invalid input accepted"); }
        catch (IllegalArgumentException expected) {}
    }
    public static void main(String[] args) {
        check(ZakatEstimate.parse("১২৩৪.৫০").equals(new BigDecimal("1234.50")));
        check(ZakatEstimate.parse(" ").equals(BigDecimal.ZERO));
        rejects(() -> ZakatEstimate.parse("-1"));
        rejects(() -> ZakatEstimate.parse("1e4"));
        rejects(() -> ZakatEstimate.parse("1.234"));
        rejects(() -> ZakatEstimate.parse("1000000000000000"));
        rejects(() -> ZakatEstimate.parse("abc"));
        BigDecimal net = ZakatEstimate.net(new BigDecimal("500000"), new BigDecimal("100000"));
        check(net.compareTo(new BigDecimal("400000")) == 0);
        check(ZakatEstimate.estimate(net, new BigDecimal("400000"), true).equals(new BigDecimal("10000.00")));
        check(ZakatEstimate.estimate(net, new BigDecimal("400001"), true).equals(new BigDecimal("0.00")));
        check(ZakatEstimate.estimate(net, new BigDecimal("300000"), false).equals(new BigDecimal("0.00")));
        check(ZakatEstimate.net(BigDecimal.ONE, BigDecimal.TEN).equals(BigDecimal.ZERO));
        rejects(() -> ZakatEstimate.estimate(net, BigDecimal.ZERO, true));
        check(ZakatEstimate.estimate(new BigDecimal("100.20"), BigDecimal.ONE, true).equals(new BigDecimal("2.51")));
        check(QuranSearch.normalize("ٱلْحَمْدُ").equals("الحمد"));
        check(QuranSearch.normalize("  اللَّهُ  ").equals("الله"));
        check(QuranSearch.normalize("  বাংলা   অনুবাদ ").equals("বাংলা অনুবাদ"));
        check(QuranSearch.normalize("দয়া").equals(java.text.Normalizer.normalize("দয়া", java.text.Normalizer.Form.NFC)));
        check(QuranSearch.normalize("সালাত").contains(QuranSearch.normalize("সালা")));
        System.out.println("PASS: RC3 Zakat numeric parsing, threshold, confirmation, debt and rounding; Arabic/Bengali search normalization");
    }
}
