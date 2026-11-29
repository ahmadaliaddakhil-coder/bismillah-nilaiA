package id.syirkahfund.domain.pengguna;

import id.syirkahfund.DataUji;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PenggunaTest {

    private static Set<Aksi> yangBoleh(Pengguna p) {
        Set<Aksi> boleh = EnumSet.noneOf(Aksi.class);
        for (Aksi a : Aksi.values()) {
            if (p.bolehMelakukan(a)) {
                boleh.add(a);
            }
        }
        return boleh;
    }

    @Test
    void nasabahHanyaBolehAjukanInputLaporanBayarTandaTangan() {
        assertEquals(EnumSet.of(Aksi.AJUKAN, Aksi.INPUT_LAPORAN, Aksi.BAYAR, Aksi.TANDA_TANGAN),
                yangBoleh(DataUji.siti()));
    }

    @Test
    void aoTidakBolehPutuskan() {
        AccountOfficer ao = DataUji.ao();
        assertFalse(ao.bolehMelakukan(Aksi.PUTUSKAN));
        assertEquals(EnumSet.of(Aksi.VERIFIKASI, Aksi.ANALISIS, Aksi.INPUT_LAPORAN, Aksi.BAYAR), yangBoleh(ao));
    }

    @Test
    void komiteTidakBolehAjukanDanHanyaBolehPutuskan() {
        for (AnggotaKomite k : List.of(DataUji.komite("budi"), DataUji.kepalaCabang())) {
            assertFalse(k.bolehMelakukan(Aksi.AJUKAN));
            assertEquals(EnumSet.of(Aksi.PUTUSKAN), yangBoleh(k));
        }
    }

    @Test
    void adminHanyaCairkanDanTutup() {
        assertEquals(EnumSet.of(Aksi.CAIRKAN, Aksi.TUTUP), yangBoleh(DataUji.admin()));
    }

    @ParameterizedTest
    @EnumSource(Aksi.class)
    void setiapAksiPunyaMinimalSatuPeran(Aksi aksi) {
        assertTrue(List.of(DataUji.siti(), DataUji.ao(), DataUji.komite("x"), DataUji.admin()).stream()
                .anyMatch(p -> p.bolehMelakukan(aksi)));
    }

    @ParameterizedTest
    @CsvSource({"abcde, false", "abcdef, true", "ab cde, true"})
    void passwordBaruMinimalEnamKarakter(String password, boolean diterima) {
        if (diterima) {
            assertEquals(Pengguna.hashPassword(password), Pengguna.hashPasswordBaru(password));
        } else {
            IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                    () -> Pengguna.hashPasswordBaru(password));
            assertTrue(e.getMessage().contains("minimal 6 karakter"), e.getMessage());
        }
    }

    @Test
    void passwordBaruKosongDitolak() {
        assertThrows(IllegalArgumentException.class, () -> Pengguna.hashPasswordBaru(null));
        assertThrows(IllegalArgumentException.class, () -> Pengguna.hashPasswordBaru(""));
    }

    @Test
    void cekPasswordMembandingkanHash() {
        Nasabah siti = DataUji.siti();
        assertTrue(siti.cekPassword("siti123"));
        assertFalse(siti.cekPassword("salah"));
        assertFalse(siti.cekPassword(null));
        assertNotEquals("siti123", Pengguna.hashPassword("siti123"));
        assertEquals(64, Pengguna.hashPassword("siti123").length());
    }

    @Test
    void usiaDihitungDalamTahunPenuh() {
        Nasabah siti = DataUji.siti(); // lahir 14-03-1985
        assertEquals(41, siti.usiaPada(DataUji.HARI_INI));
        assertEquals(40, siti.usiaPada(LocalDate.of(2026, 3, 13)));
        assertEquals(41, siti.usiaPada(LocalDate.of(2026, 3, 14)));
    }

    @Test
    void tambahDanCariUsaha() {
        Nasabah siti = DataUji.siti();
        var usaha = DataUji.usahaSiti();
        siti.tambahUsaha(usaha);
        assertEquals(1, siti.getDaftarUsaha().size());
        assertTrue(siti.cariUsaha(usaha.getId()).isPresent());
        assertTrue(siti.cariUsaha("tidak-ada").isEmpty());
        assertTrue(siti.isMenikah());
    }

    @Test
    void peranSesuaiKelas() {
        assertEquals(Peran.NASABAH, DataUji.siti().getPeran());
        assertEquals(Peran.ACCOUNT_OFFICER, DataUji.ao().getPeran());
        assertEquals(Peran.KOMITE, DataUji.kepalaCabang().getPeran());
        assertEquals(Peran.ADMIN, DataUji.admin().getPeran());
    }
}
