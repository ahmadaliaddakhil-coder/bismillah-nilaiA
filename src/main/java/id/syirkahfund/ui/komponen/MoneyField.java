package id.syirkahfund.ui.komponen;

import id.syirkahfund.domain.common.Money;
import javafx.geometry.Pos;
import javafx.scene.control.TextField;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Komponen input uang rupiah terformat (contoh tampilan: {@code Rp60.000.000}).
 * Menggunakan {@link BigDecimal} dan {@link Money}, tanpa {@code double} atau {@code float}.
 */
public class MoneyField extends TextField {

    private static final DecimalFormat FORMAT_RUPIAH;

    static {
        DecimalFormatSymbols simbol = new DecimalFormatSymbols(Locale.forLanguageTag("id-ID"));
        simbol.setGroupingSeparator('.');
        simbol.setDecimalSeparator(',');
        FORMAT_RUPIAH = new DecimalFormat("'Rp'#,##0", simbol);
    }

    private BigDecimal nilai = BigDecimal.ZERO;

    public MoneyField() {
        setAlignment(Pos.CENTER_RIGHT);
        setPromptText("Rp0");
        getStyleClass().add("money-value");

        focusedProperty().addListener((obs, lama, fokus) -> {
            if (fokus) {
                if (nilai.compareTo(BigDecimal.ZERO) == 0 && (getText() == null || getText().isBlank())) {
                    setText("");
                } else {
                    setText(nilai.toPlainString());
                }
            } else {
                sinkronkanDariTeks();
            }
        });
    }

    /** Mengatur nilai awal menggunakan {@link Money}. */
    public void setMoney(Money money) {
        if (money == null) {
            setNilai(BigDecimal.ZERO);
        } else {
            setNilai(money.getNilai());
        }
    }

    /** Mengatur nilai awal menggunakan {@link BigDecimal} (dibulatkan ke rupiah utuh). */
    public void setNilai(BigDecimal nilaiBaru) {
        getStyleClass().remove("field-error");
        if (nilaiBaru == null) {
            this.nilai = BigDecimal.ZERO;
            setText("");
            return;
        }
        this.nilai = nilaiBaru.setScale(0, RoundingMode.HALF_UP);
        setText(FORMAT_RUPIAH.format(this.nilai));
    }

    /** Mengambil nilai numerik sebagai {@link BigDecimal} (rupiah utuh). */
    public BigDecimal getNilaiBigDecimal() {
        if (isFocused()) {
            sinkronkanDariTeks();
        }
        return nilai;
    }

    /**
     * Mengambil nilai sebagai {@link Money}.
     *
     * @throws UnsupportedOperationException bila {@code Money.of(BigDecimal)} (TOLERAN-18) belum diimplementasi
     */
    public Money getMoney() {
        return Money.of(getNilaiBigDecimal());
    }

    /** Memeriksa apakah teks input saat ini merupakan angka rupiah yang valid (≥ 0). */
    public boolean isInputValid() {
        return sinkronkanDariTeks();
    }

    private boolean sinkronkanDariTeks() {
        getStyleClass().remove("field-error");
        String teks = getText() == null ? "" : getText().trim();
        if (teks.isEmpty()) {
            this.nilai = BigDecimal.ZERO;
            return true;
        }

        String bersih = teks
                .replace("Rp", "")
                .replace("rp", "")
                .replace(".", "")
                .replace(" ", "")
                .trim();

        try {
            BigDecimal parsed = new BigDecimal(bersih).setScale(0, RoundingMode.HALF_UP);
            if (parsed.compareTo(BigDecimal.ZERO) < 0) {
                getStyleClass().add("field-error");
                return false;
            }
            this.nilai = parsed;
            setText(FORMAT_RUPIAH.format(this.nilai));
            return true;
        } catch (NumberFormatException ex) {
            getStyleClass().add("field-error");
            return false;
        }
    }
}
