package id.syirkahfund.service;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.common.AksesDitolakException;
import id.syirkahfund.domain.nasabah.KategoriUsaha;
import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.RincianPenggunaanDana;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.pengajuan.TujuanPenggunaan;
import id.syirkahfund.domain.pengguna.Aksi;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.service.dto.FormPengajuan;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static id.syirkahfund.DataUji.rp;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TOLERAN-39: AuthService, NasabahService, PengajuanService. */
class LayananNasabahTest {

    private Aplikasi app;
    private Nasabah siti;
    private Usaha usaha;

    @BeforeEach
    void siapkan() {
        app = new Aplikasi();
        siti = DataUji.siti();
        assertFalse(app.nasabah.simpanNasabah(siti).adaError());
        app.auth.login("siti", "siti123");
        usaha = DataUji.usahaSiti();
        assertFalse(app.nasabah.simpanUsaha(siti.getId(), usaha).adaError());
    }

    private FormPengajuan formSiti(Usaha u, TujuanPenggunaan tujuan) {
        return new FormPengajuan(u.getId(), JenisAkad.MUSYARAKAH, rp(60_000_000), 24, tujuan,
                List.of(new RincianPenggunaanDana("Peralatan dapur", rp(35_000_000)),
                        new RincianPenggunaanDana("Renovasi", rp(25_000_000))),
                rp(20_000_000), "Tabungan pribadi", rp(45_000_000), List.of(DataUji.jaminanSiti()));
    }

    private static List<String> kode(HasilValidasi h) {
        return h.semua().stream().map(Pelanggaran::getKodeAturan).toList();
    }

    @Test
    void loginBenarDanSalah() {
        app.auth.logout();
        assertNull(app.auth.getPenggunaAktif());
        assertThrows(AksesDitolakException.class, () -> app.auth.login("siti", "salah"));
        assertThrows(AksesDitolakException.class, () -> app.auth.login("tidak-ada", "x"));
        assertSame(siti, app.auth.login(" SITI ", "siti123"));
    }

    @Test
    void wajibBolehMenolakAksiDiLuarPeran() {
        app.auth.wajibBoleh(Aksi.AJUKAN);
        assertThrows(AksesDitolakException.class, () -> app.auth.wajibBoleh(Aksi.PUTUSKAN));
        app.auth.logout();
        assertThrows(AksesDitolakException.class, () -> app.auth.wajibBoleh(Aksi.AJUKAN));
    }

    @Test
    void simpanNasabahDenganErrorVr09TidakTersimpan() {
        app.auth.logout();
        Nasabah salah = DataUji.siti(LocalDate.of(1985, 3, 15), null);
        HasilValidasi hasil = app.nasabah.simpanNasabah(salah);
        assertEquals(List.of("VR-09"), kode(hasil));
        assertTrue(app.penggunaRepo.cariById(salah.getId()).isEmpty());
    }

    @Test
    void simpanUsahaHanyaUntukDiriSendiri() {
        assertEquals(1, siti.getDaftarUsaha().size());
        Nasabah lain = DataUji.siti();
        assertThrows(AksesDitolakException.class, () -> app.nasabah.simpanUsaha(lain.getId(), DataUji.usahaSiti()));
    }

    @Test
    void simpanDraftMemakaiUsahaMilikNasabah() {
        Pengajuan p = app.pengajuan.simpanDraft(formSiti(usaha, TujuanPenggunaan.PERALATAN_USAHA));
        assertEquals(StatusPengajuan.DRAFT, p.getStatus());
        assertSame(usaha, p.getUsaha());
        assertThrows(IllegalArgumentException.class,
                () -> app.pengajuan.simpanDraft(formSiti(DataUji.usahaSiti(), TujuanPenggunaan.PERALATAN_USAHA)));
    }

    @Test
    void ajukanDenganErrorTetapDraftLaluLulusSetelahNpwpDilengkapi() {
        Pengajuan p = app.pengajuan.simpanDraft(formSiti(usaha, TujuanPenggunaan.PERALATAN_USAHA));
        HasilValidasi hasil = app.pengajuan.ajukan(p.getId());
        assertEquals(List.of("VR-27"), kode(hasil));
        assertEquals(StatusPengajuan.DRAFT, p.getStatus());
        assertEquals(1, p.getRiwayat().size());
        assertNull(p.getHasilValidasiTerakhir());

        siti.perbaruiNpwp("12.345.678.9-012.345");
        assertFalse(app.nasabah.simpanNasabah(siti).adaError());
        hasil = app.pengajuan.ajukan(p.getId());
        assertTrue(hasil.semua().isEmpty(), hasil.toString());
        assertEquals(StatusPengajuan.DIAJUKAN, p.getStatus());
    }

    @Test
    void ac08UsahaMinumanKerasLangsungDitolakDenganAlasanDiRiwayat() {
        siti.perbaruiNpwp("123456789012345");
        Usaha haram = DataUji.usaha(KategoriUsaha.MINUMAN_KERAS);
        app.nasabah.simpanUsaha(siti.getId(), haram);
        Pengajuan p = app.pengajuan.simpanDraft(formSiti(haram, TujuanPenggunaan.PERALATAN_USAHA));

        HasilValidasi hasil = app.pengajuan.ajukan(p.getId());

        assertEquals(List.of("VR-32"), kode(hasil));
        assertEquals(StatusPengajuan.DITOLAK, p.getStatus());
        assertTrue(p.getRiwayat().get(p.getRiwayat().size() - 1).getCatatan().contains("VR-32"));
    }

    @Test
    void tujuanKonsumtifDitolakOtomatis() {
        siti.perbaruiNpwp("123456789012345");
        Pengajuan p = app.pengajuan.simpanDraft(formSiti(usaha, TujuanPenggunaan.KONSUMTIF));
        assertEquals(List.of("VR-33"), kode(app.pengajuan.ajukan(p.getId())));
        assertEquals(StatusPengajuan.DITOLAK, p.getStatus());
    }

    @Test
    void nasabahHanyaMelihatDanMembatalkanPengajuanMiliknya() {
        Pengajuan milikSiti = app.pengajuan.simpanDraft(formSiti(usaha, TujuanPenggunaan.PERALATAN_USAHA));

        Nasabah budi = new Nasabah("budi", DataUji.hash("budi123"), siti.getNik(), "Budi Santoso", "Bandung",
                siti.getTanggalLahir(), siti.getJenisKelamin(), siti.getStatusPerkawinan(), 0, "A", "A",
                siti.getTelepon(), null, null);
        app.daftarDanLogin(budi, "budi123");
        assertTrue(app.pengajuan.milikSaya().isEmpty());
        assertThrows(IllegalArgumentException.class, () -> app.pengajuan.ajukan(milikSiti.getId()));
        assertThrows(IllegalArgumentException.class, () -> app.pengajuan.batalkan(milikSiti.getId()));

        app.auth.login("siti", "siti123");
        assertEquals(List.of(milikSiti), app.pengajuan.milikSaya());
        app.pengajuan.batalkan(milikSiti.getId());
        assertEquals(StatusPengajuan.DIBATALKAN, milikSiti.getStatus());
    }

    @Test
    void aoTidakBolehMengajukan() {
        app.daftarDanLogin(DataUji.ao(), "ao123");
        assertThrows(AksesDitolakException.class,
                () -> app.pengajuan.simpanDraft(formSiti(usaha, TujuanPenggunaan.PERALATAN_USAHA)));
        assertTrue(app.pengajuanRepo.semua().isEmpty());
    }
}
