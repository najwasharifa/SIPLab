package siplab.util;

import java.text.NumberFormat;
import java.util.Locale;

public final class Rupiah {
    private Rupiah() {
    }

    public static String format(long nilai) {
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.forLanguageTag("id-ID"));
        return "Rp" + nf.format(nilai);
    }
}
