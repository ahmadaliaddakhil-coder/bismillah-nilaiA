package id.syirkahfund.domain.pengajuan;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.common.AksesDitolakException;
import id.syirkahfund.domain.common.TransisiStatusTidakSahException;
import id.syirkahfund.domain.common.ValidasiGagalException;
import id.syirkahfund.domain.pengguna.AccountOfficer;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static id.syirkahfund.DataUji.rp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PengajuanTest {

    private Nasabah siti;
    private AccountOfficer ao;
    private Pengajuan p;

    @BeforeEach
    void siapkan() {
        siti = DataUji.siti();
        ao = DataUji.ao();
        p = DataUji.pengajuanSiti(siti, DataUji.usahaSiti());
    }

    @ParameterizedTest
    @CsvSource({
            "DRAFT, DIAJUKAN, true",
            "DRAFT, DIVERIFIKASI, false",
            "DRAFT, DIBATALKAN, true",
            "DIAJUKAN, DIVERIFIKASI, true",
            "DIAJUKAN, DRAFT, true",
            "DIAJUKAN, DITOLAK, true",
            "DIAJUKAN, DIANALISIS, false",
            "DIVERIFIKASI, DIANALISIS, true",
            "DIVERIFIKASI, DIBATALKAN, false",
            "DIANALISIS, DISETUJUI, true",
            "DIANALISIS, DRAFT, true",
            "DISETUJUI, AKAD_DITANDATANGANI, true",
            "DISETUJUI, DITOLAK, false",
            "DITOLAK, DRAFT, false",
            "AKAD_DITANDATANGANI, DRAFT, false"
    })
    void tabelTransisiStatus(StatusPengajuan dari, StatusPengajuan ke, boolean sah) {
        assertEquals(sah, dari.bisaPindahKe(ke));
    }

    @Test
    void statusAkhir() {
        assertTrue(StatusPengajuan.DITOLAK.isAkhir());
        assertTrue(StatusPengajuan.DIBATALKAN.isAkhir());
        assertTrue(StatusPengajuan.AKAD_DITANDATANGANI.isAkhir());
        assertFalse(StatusPengajuan.DISETUJUI.isAkhir());
    }

    @Test
    void pengajuanBaruDraftDenganRiwayatAwal() {
        assertEquals(StatusPengajuan.DRAFT, p.getStatus());
        assertEquals(1, p.getRiwayat().size());
        assertNull(p.getRiwayat().get(0).getDari());
        assertEquals(DataUji.HARI_INI, p.getTanggalPengajuan());
    }

    @Test
    void transisiTidakSahMelemparExceptionDanStatusTetap() {
        assertThrows(TransisiStatusTidakSahException.class, () -> p.catatVerifikasi(DataUji.verifikasiLengkap(ao)));
        assertEquals(StatusPengajuan.DRAFT, p.getStatus());
        assertEquals(1, p.getRiwayat().size());
    }

    @Test
    void setiapPerubahanStatusTercatatDenganPenggunaDanWaktu() {
        p.ajukan(siti);
        p.catatVerifikasi(DataUji.verifikasiLengkap(ao));

        List<RiwayatStatus<StatusPengajuan>> r = p.getRiwayat();
        assertEquals(3, r.size());
        assertEquals(StatusPengajuan.DRAFT, r.get(1).getDari());
        assertEquals(StatusPengajuan.DIAJUKAN, r.get(1).getKe());
        assertSame(siti, r.get(1).getOleh());
        assertSame(ao, r.get(2).getOleh());
        assertEquals(LocalDateTime.of(2026, 11, 27, 0, 0), r.get(2).getWaktu());
        assertEquals(StatusPengajuan.DIVERIFIKASI, p.getStatus());
    }

    @Test
    void hanyaNasabahPemilikYangBolehMengajukanDanMembatalkan() {
        Nasabah lain = DataUji.siti();
        assertThrows(AksesDitolakException.class, () -> p.ajukan(lain));
        assertThrows(AksesDitolakException.class, () -> p.batalkan(lain));
        p.batalkan(siti);
        assertEquals(StatusPengajuan.DIBATALKAN, p.getStatus());
    }

    @Test
    void verifikasiTidakLengkapKembaliKeDraft() {
        p.ajukan(siti);
        p.catatVerifikasi(new HasilVerifikasi(ao, DataUji.HARI_INI, "Foto KTP buram", false));
        assertEquals(StatusPengajuan.DRAFT, p.getStatus());
        assertTrue(p.getRiwayat().get(2).getCatatan().contains("Foto KTP buram"));
    }

    @Test
    void kembalikanKeDraftWajibCatatan() {
        p.ajukan(siti);
        assertThrows(IllegalArgumentException.class, () -> p.kembalikanKeDraft(ao, " "));
        p.kembalikanKeDraft(ao, "Slip gaji belum diunggah");
        assertEquals(StatusPengajuan.DRAFT, p.getStatus());
    }

    @Test
    void tolakOtomatisMencatatAlasanDiRiwayat() {
        p.ajukan(siti);
        p.tolakOtomatis("VR-32 usaha tidak halal");
        assertEquals(StatusPengajuan.DITOLAK, p.getStatus());
        RiwayatStatus<StatusPengajuan> terakhir = p.getRiwayat().get(p.getRiwayat().size() - 1);
        assertNull(terakhir.getOleh());
        assertTrue(terakhir.getCatatan().contains("VR-32"));
    }

    @Test
    void analisisDenganWarningTanpaJustifikasiDitolak() {
        p.ajukan(siti);
        p.catatVerifikasi(DataUji.verifikasiLengkap(ao));
        HasilAnalisis a = DataUji.analisisSiti(ao);
        Pelanggaran w = new Pelanggaran("VR-24", LevelValidasi.L3_KELAYAKAN, TingkatKeparahan.WARNING, "rasio",
                "Rasio angsuran 40,53% di atas batas normal 40%");
        a.catatHasilValidasi(new HasilValidasi(List.of(w)));

        assertThrows(ValidasiGagalException.class, () -> p.catatAnalisis(a));
        assertEquals(StatusPengajuan.DIVERIFIKASI, p.getStatus());

        w.beriJustifikasi("Ada kontrak katering kantor yang menambah omzet.", ao);
        p.catatAnalisis(a);
        assertEquals(StatusPengajuan.DIANALISIS, p.getStatus());
    }

    @Test
    void totalLikuidasiRincianDanJatuhTempo() {
        assertEquals(rp(54_000_000), p.totalNilaiLikuidasi());
        assertEquals(rp(60_000_000), p.totalRincianDana());
        assertEquals(LocalDate.of(2028, 11, 27), p.tanggalJatuhTempo(DataUji.HARI_INI));
    }
}
