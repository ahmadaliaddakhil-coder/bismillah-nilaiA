package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pembiayaan.LaporanPembiayaan;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.PembiayaanFactory;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.MatriksWewenang;
import id.syirkahfund.repository.inmemory.InMemoryPembiayaanRepository;
import id.syirkahfund.repository.inmemory.InMemoryPengajuanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.YearMonth;

import static id.syirkahfund.DataUji.rp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TOLERAN-50: VR-43 s.d. VR-45. */
class AturanL6PemantauanTest {

    private static Pembiayaan pembiayaan() {
        return new PembiayaanFactory(DataUji.JAM).buatDari(DataUji.akadSah(JenisAkad.MUSYARAKAH, rp(60_000_000),
                rp(20_000_000), Nisbah.bankPersen("3"), JenisMetodeBagiHasil.REVENUE_SHARING, 24));
    }

    private static LaporanUsaha laporan(YearMonth periode, long pendapatan, LocalDate kirim) {
        return new LaporanUsaha(periode, rp(pendapatan), rp(0), rp(0), "B", kirim, DataUji.siti());
    }

    private static KonteksValidasi pada(LocalDate tanggal) {
        return new KonteksValidasi(tanggal, null, MatriksWewenang.standar(), new InMemoryPengajuanRepository(),
                new InMemoryPembiayaanRepository());
    }

    @ParameterizedTest
    @CsvSource({"2026-12-10, true", "2026-12-11, false"})
    void vr43LaporanPalingLambatTanggal10BulanBerikutnya(LocalDate kirim, boolean lulus) {
        LaporanPembiayaan lp = new LaporanPembiayaan(pembiayaan(), laporan(YearMonth.of(2026, 11), 45_000_000, kirim));
        assertEquals(lulus, new VR43BatasWaktuLaporan().periksa(lp, pada(kirim)).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"22500000, true", "22499999, false"})
    void vr44PendapatanTurunLebihDari50Persen(long pendapatan, boolean lulus) {
        Pembiayaan p = pembiayaan();
        p.hitungBagiHasil(laporan(YearMonth.of(2026, 11), 40_000_000, LocalDate.of(2026, 12, 5)));
        p.hitungBagiHasil(laporan(YearMonth.of(2026, 12), 45_000_000, LocalDate.of(2027, 1, 5)));
        p.hitungBagiHasil(laporan(YearMonth.of(2027, 1), 50_000_000, LocalDate.of(2027, 2, 5)));
        // rata-rata 3 bulan = 45 jt → batas 22,5 jt
        LaporanPembiayaan lp = new LaporanPembiayaan(p,
                laporan(YearMonth.of(2027, 2), pendapatan, LocalDate.of(2027, 3, 5)));
        assertEquals(lulus, new VR44PenurunanPendapatan().periksa(lp, pada(LocalDate.of(2027, 3, 5))).isEmpty());
    }

    @Test
    void vr44TanpaLaporanSebelumnyaLulus() {
        LaporanPembiayaan lp = new LaporanPembiayaan(pembiayaan(),
                laporan(YearMonth.of(2026, 11), 0, DataUji.HARI_INI));
        assertTrue(new VR44PenurunanPendapatan().periksa(lp, pada(DataUji.HARI_INI)).isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"2026-12-27, true", "2026-12-28, false"})
    void vr45KolektibilitasDuaKeAtasBermasalah(LocalDate per, boolean lulus) {
        // jatuh tempo pertama 27-12-2026
        assertEquals(lulus, new VR45Kolektibilitas().periksa(pembiayaan(), pada(per)).isEmpty());
    }
}
