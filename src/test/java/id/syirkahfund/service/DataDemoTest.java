package id.syirkahfund.service;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.JadwalSetoran;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.Setoran;
import id.syirkahfund.domain.pembiayaan.StatusPembiayaan;
import id.syirkahfund.domain.pengajuan.HasilKeputusan;
import id.syirkahfund.domain.pengajuan.KeputusanKomite;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.pengguna.AnggotaKomite;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TOLERAN-47: setiap kasus demo bisa dimainkan berurutan lewat service tanpa input data panjang. */
class DataDemoTest {

    private Aplikasi app;

    @BeforeEach
    void muat() {
        app = new Aplikasi();
        new DataDemo(app.penggunaRepo, app.pengajuanRepo, app.pembiayaanRepo, app.jam).muat();
        app.pemantauan.perbaruiKolektibilitas();
    }

    private static List<String> kode(HasilValidasi h) {
        return h.semua().stream().map(Pelanggaran::getKodeAturan).toList();
    }

    private Pengajuan satuPengajuanMilik(String username, String password) {
        app.auth.login(username, password);
        List<Pengajuan> milik = app.pengajuan.milikSaya();
        assertEquals(1, milik.size());
        return milik.get(0);
    }

    @Test
    void semuaAkunDemoBisaLogin() {
        assertEquals(9, app.penggunaRepo.semua().size());
        for (Map.Entry<String, String> akun : DataDemo.AKUN.entrySet()) {
            assertDoesNotThrow(() -> app.auth.login(akun.getKey(), akun.getValue()), akun.getKey());
        }
    }

    @Test
    void kasus1BuSitiTanggalLahirSalahLaluNpwpKosongLaluLulus() {
        assertEquals(List.of("VR-09"), kode(app.nasabah.simpanNasabah(DataDemo.sitiSalahKetikTanggalLahir())));

        Pengajuan p = satuPengajuanMilik("siti", "siti123");
        assertEquals(List.of("VR-27"), kode(app.pengajuan.ajukan(p.getId())));
        assertEquals(StatusPengajuan.DRAFT, p.getStatus());

        Nasabah siti = (Nasabah) app.auth.getPenggunaAktif();
        siti.perbaruiNpwp("12.345.678.9-012.345");
        app.nasabah.simpanNasabah(siti);
        assertTrue(app.pengajuan.ajukan(p.getId()).semua().isEmpty());
        assertEquals(StatusPengajuan.DIAJUKAN, p.getStatus());
    }

    @Test
    void kasus2MinumanKerasDitolakOtomatis() {
        Pengajuan p = satuPengajuanMilik("joko", "joko123");
        assertEquals(List.of("VR-32"), kode(app.pengajuan.ajukan(p.getId())));
        assertEquals(StatusPengajuan.DITOLAK, p.getStatus());
    }

    @Test
    void kasus3Plafon300JutaButuhKepalaCabang() {
        Pengajuan p = app.pengajuanRepo.cariByStatus(StatusPengajuan.DIANALISIS).get(0);
        assertEquals("Hendra Gunawan", p.getNasabah().getNama());
        for (String[] akun : new String[][]{{"budi", "komite123"}, {"dewi", "komite123"}, {"kacab", "kacab123"}}) {
            assertEquals(StatusPengajuan.DIANALISIS, p.getStatus());
            AnggotaKomite k = (AnggotaKomite) app.auth.login(akun[0], akun[1]);
            HasilValidasi h = app.keputusan.putuskan(p.getId(), new KeputusanKomite(k,
                    LocalDate.now(app.jam).atTime(10, 0), HasilKeputusan.SETUJU, null, null, null,
                    "Usaha katering besar dengan jaminan SHM yang memadai."));
            assertEquals(akun[0].equals("kacab") ? List.of() : List.of("VR-41"), kode(h));
        }
        assertEquals(StatusPengajuan.DISETUJUI, p.getStatus());
    }

    @Test
    void kasus4PembiayaanBuAniBermasalahKarenaTunggakan() {
        List<Pembiayaan> aktif = app.pembiayaanRepo.cariAktif();
        assertEquals(1, aktif.size());
        Pembiayaan ani = aktif.get(0);
        assertEquals(StatusPembiayaan.BERMASALAH, ani.getStatus());
        assertEquals(2, ani.kolektibilitas(LocalDate.now(app.jam)).getKode());
        assertEquals(List.of("VR-45"), app.pemantauan.daftarPeringatan().stream()
                .map(Pelanggaran::getKodeAturan).toList());
    }

    @Test
    void kasus4BuAniBayarAngsuranPertamaKembaliAktif() {
        Pembiayaan ani = app.pembiayaanRepo.cariAktif().get(0);
        app.auth.login("ani", "ani123");
        JadwalSetoran pertama = ani.getJadwal().get(0);
        app.pembayaran.bayar(ani.getId(), new Setoran(LocalDate.now(app.jam), YearMonth.from(pertama.getJatuhTempo()),
                pertama.getPokok(), Money.NOL, Money.NOL, "TRF-ANI-1"));
        assertEquals(StatusPembiayaan.AKTIF, ani.getStatus());
        assertEquals(0, ani.hariTunggakan(LocalDate.now(app.jam)));
    }
}
