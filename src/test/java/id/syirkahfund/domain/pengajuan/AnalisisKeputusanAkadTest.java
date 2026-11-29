package id.syirkahfund.domain.pengajuan;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.AksesDitolakException;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.common.TransisiStatusTidakSahException;
import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pengguna.AccountOfficer;
import id.syirkahfund.domain.pengguna.AnggotaKomite;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.MatriksWewenang;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static id.syirkahfund.DataUji.rp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalisisKeputusanAkadTest {

    private static final LocalDateTime WAKTU = LocalDateTime.of(2026, 11, 27, 10, 0);
    private final MatriksWewenang matriks = MatriksWewenang.standar();

    private Nasabah siti;
    private AccountOfficer ao;
    private Pengajuan p;
    private HasilAnalisis analisis;

    @BeforeEach
    void sampaiDianalisis() {
        siti = DataUji.siti();
        ao = DataUji.ao();
        p = DataUji.pengajuanSiti(siti, DataUji.usahaSiti());
        p.ajukan(siti);
        p.catatVerifikasi(DataUji.verifikasiLengkap(ao));
        analisis = DataUji.analisisSiti(ao);
        analisis.catatHasilValidasi(HasilValidasi.lulus());
        p.catatAnalisis(analisis);
    }

    private static KeputusanKomite keputusan(AnggotaKomite a, HasilKeputusan h) {
        return new KeputusanKomite(a, WAKTU, h, null, null, null, "Alasan keputusan komite yang cukup panjang.");
    }

    @Test
    void rasioAngsuranBuSiti40Koma5Persen() {
        // (2.500.000 + 3% × 45.000.000) / 9.500.000
        assertEquals(rp(2_500_000), analisis.angsuranPokok(p));
        assertEquals(rp(1_350_000), analisis.estimasiBagiHasilBank(p));
        assertEquals(rp(3_850_000), analisis.estimasiAngsuranBulanan(p));
        assertEquals(new BigDecimal("0.4053"), analisis.rasioAngsuran(p));
    }

    @Test
    void coverageBuSiti90Persen() {
        assertEquals(new BigDecimal("0.9000"), analisis.coverageJaminan(p));
    }

    @Test
    void profitLossSharingMemakaiLabaTerverifikasi() {
        HasilAnalisis pls = new HasilAnalisis(ao, rp(9_500_000), DataUji.skorSiti(), rp(60_000_000),
                Nisbah.bankPersen("40"), JenisMetodeBagiHasil.PROFIT_LOSS_SHARING);
        assertEquals(rp(3_800_000), pls.estimasiBagiHasilBank(p));
    }

    @Test
    void rasioTidakTerdefinisiJikaLabaNol() {
        HasilAnalisis rugi = new HasilAnalisis(ao, rp(0), DataUji.skorSiti(), rp(60_000_000),
                Nisbah.bankPersen("3"), JenisMetodeBagiHasil.REVENUE_SHARING);
        assertThrows(IllegalStateException.class, () -> rugi.rasioAngsuran(p));
    }

    @ParameterizedTest
    @CsvSource({
            "4,4,4,3,4, 19, LAYAK",
            "4,4,4,3,3, 18, LAYAK",
            "4,4,3,3,3, 17, LAYAK_DENGAN_CATATAN",
            "3,3,3,3,3, 15, LAYAK_DENGAN_CATATAN",
            "3,3,3,3,2, 14, TIDAK_LAYAK",
            "5,5,5,5,1, 21, TIDAK_LAYAK"
    })
    void rekomendasiSkor5C(int a, int b, int c, int d, int e, int total, Rekomendasi r) {
        Skor5C s = new Skor5C(a, b, c, d, e, Map.of());
        assertEquals(total, s.total());
        assertEquals(r, s.rekomendasi());
    }

    @Test
    void skorDiLuar1Sampai5Ditolak() {
        assertThrows(IllegalArgumentException.class, () -> new Skor5C(0, 4, 4, 4, 4, Map.of()));
        assertThrows(IllegalArgumentException.class, () -> new Skor5C(4, 4, 4, 4, 6, Map.of()));
    }

    @Test
    void satuTolakLangsungDitolak() {
        p.tambahKeputusan(keputusan(DataUji.komite("budi"), HasilKeputusan.TOLAK), matriks);
        assertEquals(StatusPengajuan.DITOLAK, p.getStatus());
    }

    @Test
    void plafon60JutaCukupSatuPersetujuan() {
        p.tambahKeputusan(keputusan(DataUji.komite("budi"), HasilKeputusan.SETUJU), matriks);
        assertEquals(StatusPengajuan.DISETUJUI, p.getStatus());
    }

    @Test
    void revisiKembaliKeDraftDanMenghapusKeputusan() {
        p.tambahKeputusan(keputusan(DataUji.komite("budi"), HasilKeputusan.REVISI), matriks);
        assertEquals(StatusPengajuan.DRAFT, p.getStatus());
        assertTrue(p.getDaftarKeputusan().isEmpty());
    }

    @Test
    void eskalasiMembuatSatuPersetujuanBelumCukup() {
        Pengajuan p2 = DataUji.pengajuanSiti(siti, DataUji.usahaSiti());
        p2.ajukan(siti);
        p2.catatVerifikasi(DataUji.verifikasiLengkap(ao));
        HasilAnalisis a = DataUji.analisisSiti(ao);
        a.catatHasilValidasi(new HasilValidasi(List.of(new Pelanggaran("VR-35", LevelValidasi.L4_SYARIAH,
                TingkatKeparahan.ESKALASI, "nisbah", "Nisbah di luar rentang"))));
        p2.catatAnalisis(a);

        p2.tambahKeputusan(keputusan(DataUji.komite("budi"), HasilKeputusan.SETUJU), matriks);
        assertEquals(StatusPengajuan.DIANALISIS, p2.getStatus());
        assertTrue(p2.tingkatWewenang(matriks).isPerluKepalaCabang());
        p2.tambahKeputusan(keputusan(DataUji.kepalaCabang(), HasilKeputusan.SETUJU), matriks);
        assertEquals(StatusPengajuan.DISETUJUI, p2.getStatus());
    }

    @Test
    void pemutusSamaTidakBolehDuaKali() {
        Pengajuan besar = DataUji.pengajuan(siti, DataUji.usahaSiti(), rp(200_000_000),
                TujuanPenggunaan.PERALATAN_USAHA);
        besar.ajukan(siti);
        besar.catatVerifikasi(DataUji.verifikasiLengkap(ao));
        HasilAnalisis a = new HasilAnalisis(ao, rp(30_000_000), DataUji.skorSiti(), rp(200_000_000),
                Nisbah.bankPersen("3"), JenisMetodeBagiHasil.REVENUE_SHARING);
        a.catatHasilValidasi(HasilValidasi.lulus());
        besar.catatAnalisis(a);
        AnggotaKomite budi = DataUji.komite("budi");
        besar.tambahKeputusan(keputusan(budi, HasilKeputusan.SETUJU), matriks);
        assertEquals(StatusPengajuan.DIANALISIS, besar.getStatus());
        assertThrows(AksesDitolakException.class,
                () -> besar.tambahKeputusan(keputusan(budi, HasilKeputusan.SETUJU), matriks));
    }

    @Test
    void akadDariPengajuanDisetujuiDanSahSetelahDuaTandaTangan() {
        assertThrows(TransisiStatusTidakSahException.class, () -> Akad.dariPengajuan(p));
        p.tambahKeputusan(new KeputusanKomite(DataUji.komite("budi"), WAKTU, HasilKeputusan.SETUJU,
                rp(55_000_000), Nisbah.bankPersen("4"), null, "Disetujui dengan plafon diturunkan."), matriks);

        Akad akad = Akad.dariPengajuan(p);
        assertEquals(JenisAkad.MUSYARAKAH, akad.getJenisAkad());
        assertEquals(rp(55_000_000), akad.getPlafon());
        assertEquals(Nisbah.bankPersen("4"), akad.getNisbah());
        assertEquals(JenisMetodeBagiHasil.REVENUE_SHARING, akad.getMetode());
        assertEquals(rp(20_000_000), akad.getModalNasabah());
        assertTrue(akad.getNomor().startsWith("AKD-"));

        akad.tandaTanganNasabah(LocalDate.of(2026, 11, 28));
        assertFalse(akad.isSah());
        assertEquals(StatusPengajuan.DISETUJUI, p.getStatus());
        assertThrows(TransisiStatusTidakSahException.class, () -> akad.tandaTanganNasabah(LocalDate.of(2026, 11, 28)));

        akad.tandaTanganBank(LocalDate.of(2026, 11, 29));
        assertTrue(akad.isSah());
        assertEquals(LocalDate.of(2026, 11, 29), akad.getTanggalTtd());
        assertEquals(StatusPengajuan.AKAD_DITANDATANGANI, p.getStatus());
    }
}
