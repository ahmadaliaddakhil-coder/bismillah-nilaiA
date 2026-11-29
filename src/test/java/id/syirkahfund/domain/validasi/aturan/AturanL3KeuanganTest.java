package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.nasabah.BentukUsaha;
import id.syirkahfund.domain.nasabah.KategoriUsaha;
import id.syirkahfund.domain.nasabah.StatusTempatUsaha;
import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.TujuanPenggunaan;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;

import static id.syirkahfund.DataUji.rp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TOLERAN-34: VR-22 s.d. VR-26 (aturan keuangan). */
class AturanL3KeuanganTest {

    private final KonteksValidasi k = DataUji.konteks(null);

    private static String hasil(List<Pelanggaran> p) {
        return p.isEmpty() ? "LULUS" : p.get(0).getKeparahan().name();
    }

    /** Pengajuan Bu Siti (tenor 24, likuidasi 54 jt) dengan analisis RS nisbah 0% agar rasio = pokok / laba. */
    private static Pengajuan denganPlafonUsulan(long plafonUsulan) {
        return DataUji.denganAnalisis(DataUji.pengajuanSiti(DataUji.siti(), DataUji.usahaSiti()),
                DataUji.analisis(rp(10_000_000), rp(plafonUsulan), "0", JenisMetodeBagiHasil.REVENUE_SHARING,
                        DataUji.skorSiti()));
    }

    @Test
    void vr22LabaRataRataHarusPositif() {
        assertTrue(new VR22LabaUsahaPositif().periksa(DataUji.usahaSiti(), k).isEmpty());
        Usaha impas = new Usaha("U", KategoriUsaha.KULINER, BentukUsaha.PERORANGAN, null, LocalDate.of(2020, 1, 1),
                StatusTempatUsaha.MILIK_SENDIRI, null, 0, rp(10), rp(6), rp(4));
        assertEquals("ERROR", hasil(new VR22LabaUsahaPositif().periksa(impas, k)));
    }

    @ParameterizedTest
    @CsvSource({"135000000, LULUS", "135004500, WARNING", "225000000, WARNING", "225004500, ERROR"})
    // 3,0000× / 3,0001× / 5,0000× / 5,0001× pendapatan 45 jt (rasio scale 4)
    void vr23KelipatanPlafonTerhadapPendapatan45Juta(long plafon, String harapan) {
        Pengajuan p = DataUji.pengajuan(DataUji.siti(), DataUji.usahaSiti(), JenisAkad.MUSYARAKAH, rp(plafon), 24,
                rp(60_000_000), TujuanPenggunaan.PERALATAN_USAHA, List.of());
        assertEquals(harapan, hasil(new VR23KelipatanPlafon().periksa(p, k)));
    }

    @ParameterizedTest(name = "rasio {0}% → {2}")
    @CsvSource({
            "40.00, 96000000, LULUS",
            "40.01, 96024000, WARNING",
            "50.00, 120000000, WARNING",
            "50.01, 120024000, ERROR"
    })
    void vr24RasioAngsuranDiKeduaSisiBatas(String persen, long plafonUsulan, String harapan) {
        // angsuran pokok = plafon / 24, laba 10 jt, nisbah 0% → rasio = plafon / 240 jt
        assertEquals(harapan, hasil(new VR24RasioAngsuran().periksa(denganPlafonUsulan(plafonUsulan), k)));
    }

    @ParameterizedTest(name = "coverage {0}% → {2}")
    @CsvSource({
            "100.00, 54000000, LULUS",
            "99.99, 54005401, WARNING",
            "80.00, 67500000, WARNING",
            "79.99, 67508439, ERROR"
    })
    void vr25CoverageDiKeduaSisiBatas(String persen, long plafonUsulan, String harapan) {
        // likuidasi BPKB mobil Bu Siti 54 jt
        assertEquals(harapan, hasil(new VR25CoverageJaminan().periksa(denganPlafonUsulan(plafonUsulan), k)));
    }

    @ParameterizedTest
    @CsvSource({"19987502, ERROR", "20000000, LULUS"})
    void vr26PorsiModalNasabahMusyarakah(long modal, String harapan) {
        // 19.987.502 / (19.987.502 + 80.000.000) = 19,99%; 20 jt / 100 jt = 20%
        Pengajuan p = DataUji.pengajuan(DataUji.siti(), DataUji.usahaSiti(), JenisAkad.MUSYARAKAH, rp(80_000_000),
                24, rp(modal), TujuanPenggunaan.PERALATAN_USAHA, List.of());
        assertEquals(harapan, hasil(new VR26PorsiModalNasabah().periksa(p, k)));
    }

    @Test
    void vr26TidakBerlakuUntukMudharabah() {
        Pengajuan p = DataUji.pengajuan(DataUji.siti(), DataUji.usahaSiti(), JenisAkad.MUDHARABAH, rp(80_000_000),
                24, Money.NOL, TujuanPenggunaan.PERALATAN_USAHA, List.of());
        assertTrue(new VR26PorsiModalNasabah().periksa(p, k).isEmpty());
    }

    @Test
    void buSitiWarningDiVr24DanVr25() {
        Pengajuan p = DataUji.denganAnalisis(DataUji.pengajuanSiti(DataUji.siti(), DataUji.usahaSiti()),
                DataUji.analisisSiti(DataUji.ao()));
        Pelanggaran rasio = new VR24RasioAngsuran().periksa(p, k).get(0);
        Pelanggaran coverage = new VR25CoverageJaminan().periksa(p, k).get(0);

        assertEquals("WARNING", rasio.getKeparahan().name());
        assertEquals("Rasio angsuran 40,53% (Rp3.850.000 / Rp9.500.000) di atas batas normal 40%; wajib justifikasi AO.",
                rasio.getPesan());
        assertEquals("WARNING", coverage.getKeparahan().name());
        assertTrue(coverage.getPesan().startsWith("Coverage jaminan 90%"), coverage.getPesan());
        assertTrue(new VR26PorsiModalNasabah().periksa(p, k).isEmpty()); // porsi 25%
    }

    @Test
    void tanpaAnalisisAturanAnalisisLulus() {
        Pengajuan p = DataUji.pengajuanSiti(DataUji.siti(), DataUji.usahaSiti());
        assertTrue(new VR24RasioAngsuran().periksa(p, k).isEmpty());
        assertTrue(new VR25CoverageJaminan().periksa(p, k).isEmpty());
    }
}
