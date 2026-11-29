package id.syirkahfund.ui.komponen;

import javafx.geometry.Pos;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Komponen input persentase terformat (contoh: {@code 3%} atau {@code 40,5%}).
 * Mengonversi ke pecahan {@link BigDecimal} scale 4 sesuai konvensi domain (40% = {@code 0.4000}).
 */
public class PercentField extends TextField {

    private static final BigDecimal SERATUS = new BigDecimal("100");
    private static final DecimalFormat FORMAT_PERSEN;

    static {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols(Locale.forLanguageTag("id-ID"));
        simbol.setDecimalSeparator(',');
        FORMAT_PERSEN = new DecimalFormat("0.##'%'", simbol);
    }

    private BigDecimal persen = BigDecimal.ZERO;

    public PercentField() {
        setAlignment(Pos.CENTER_RIGHT);
        setPromptText("0%");

        focusedProperty().addListener((obs, lama, fokus) -> {
            if (fokus) {
                if (persen.compareTo(BigDecimal.ZERO) == 0 && (getText() == null || getText().isBlank())) {
                    setText("");
                } else {
                    setText(persen.stripTrailingZeros().toPlainString().replace('.', ','));
                }
            } else {
                sinkronkanDariTeks();
            }
        });
    }

    /** Mengatur nilai dari angka persen (mis. {@code 3} untuk 3%). */
    public void setPersen(BigDecimal persenBaru) {
        getStyleClass().remove("field-error");
        if (persenBaru == null) {
            this.persen = BigDecimal.ZERO;
            setText("");
            return;
        }
        this.persen = persenBaru.setScale(2, RoundingMode.HALF_UP);
        setText(FORMAT_PERSEN.format(this.persen));
    }

    /** Mengatur nilai dari pecahan domain scale 4 (mis. {@code 0.4000} menjadi {@code 40%}). */
    public void setPecahan(BigDecimal pecahan) {
        if (pecahan == null) {
            setPersen(null);
            return;
        }
        setPersen(pecahan.multiply(SERATUS));
    }

    /** Mengambil nilai persen (mis. {@code 40.50} untuk 40,5%). */
    public BigDecimal getPersen() {
        if (isFocused()) {
            sinkronkanDariTeks();
        }
        return persen;
    }

    /** Mengambil nilai pecahan scale 4 untuk domain (mis. {@code 0.0300} untuk 3%). */
    public BigDecimal getPecahan() {
        return getPersen().divide(SERATUS, 4, RoundingMode.HALF_UP);
    }

    /** Memeriksa apakah input berada pada rentang 0–100%. */
    public boolean isInputValid() {
        return sinkronkanDariTeks();
    }

    private boolean sinkronkanDariTeks() {
        getStyleClass().remove("field-error");
        String teks = getText() == null ? "" : getText().trim();
        if (teks.isEmpty()) {
            this.persen = BigDecimal.ZERO;
            return true;
        }

        String bersih = teks
                .replace("%", "")
                .replace(" ", "")
                .replace(",", ".")
                .trim();

        try {
            BigDecimal parsed = new BigDecimal(bersih).setScale(2, RoundingMode.HALF_UP);
            if (parsed.compareTo(BigDecimal.ZERO) < 0 || parsed.compareTo(SERATUS) > 0) {
                getStyleClass().add("field-error");
                return false;
            }
            this.persen = parsed;
            setText(FORMAT_PERSEN.format(this.persen));
            return true;
        } catch (NumberFormatException ex) {
            getStyleClass().add("field-error");
            return false;
        }
    }
}
