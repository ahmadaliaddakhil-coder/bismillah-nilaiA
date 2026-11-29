package id.syirkahfund.domain.common;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NomorTeleponTest {

    @ParameterizedTest
    @CsvSource({
            "0812345678, 0812345678, +62812345678",            // 10 digit (batas bawah)
            "0812345678901, 0812345678901, +62812345678901",   // 13 digit (batas atas)
            "+6281234567890, 081234567890, +6281234567890",
            "'0812-3456-7890', 081234567890, +6281234567890",
            "'+62 812 3456 7890', 081234567890, +6281234567890"
    })
    void nomorSahDinormalisasi(String masukan, String lokal, String internasional) {
        NomorTelepon n = new NomorTelepon(masukan);
        assertEquals(lokal, n.getNilai());
        assertEquals(internasional, n.formatInternasional());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "081234567",        // 9 digit
            "08123456789012",   // 14 digit
            "0712345678",       // bukan 08
            "+6271234567890",   // bukan +628
            "62812345678",      // tanpa +
            "08123abc90",
            ""
    })
    void nomorTidakSahTidakBisaDibuat(String masukan) {
        assertThrows(ValidasiGagalException.class, () -> new NomorTelepon(masukan));
    }

    @Test
    void bentukLokalDanInternasionalSama() {
        NomorTelepon a = new NomorTelepon("081234567890");
        NomorTelepon b = new NomorTelepon("+6281234567890");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals("081234567890", a.toString());
    }
}
