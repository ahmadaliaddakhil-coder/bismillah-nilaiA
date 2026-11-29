package id.syirkahfund.service;

import id.syirkahfund.domain.common.AksesDitolakException;
import id.syirkahfund.domain.common.Nik;
import id.syirkahfund.domain.common.NomorTelepon;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pengajuan.Akad;
import id.syirkahfund.domain.pengajuan.HasilKeputusan;
import id.syirkahfund.domain.pengajuan.KeputusanKomite;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.pengguna.AnggotaKomite;
import id.syirkahfund.domain.pengguna.JenisKelamin;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.pengguna.StatusPerkawinan;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** TOLERAN-48: method service yang dipakai layar Form 1 (NPWP), Akad &amp; Pencairan, dan Form 7–8. */
class IntegrasiLayarTest {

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

    private Pengajuan pengajuanHendraDisetujui() {
        Pengajuan p = app.pengajuanRepo.cariByStatus(StatusPengajuan.DIANALISIS).get(0);
        for (String[] akun : new String[][]{{"budi", "komite123"}, {"dewi", "komite123"}, {"kacab", "kacab123"}}) {
            AnggotaKomite k = (AnggotaKomite) app.auth.login(akun[0], akun[1]);
            app.keputusan.putuskan(p.getId(), new KeputusanKomite(k, LocalDate.now(app.jam).atTime(10, 0),
                    HasilKeputusan.SETUJU, null, null, null, "Usaha katering besar dengan jaminan SHM memadai."));
        }
        assertEquals(StatusPengajuan.DISETUJUI, p.getStatus());
        return p;
    }

    @Test
    void npwpFormatSalahDitolakDanNpwpLamaTetap() {
        Nasabah siti = (Nasabah) app.auth.login("siti", "siti123");
        assertEquals(List.of("VR-05"), kode(app.nasabah.perbaruiNpwp("12345")));
        assertNull(siti.getNpwp());
    }

    @Test
    void npwpValidTersimpanLaluPengajuanBisaDiajukan() {
        app.auth.login("siti", "siti123");
        assertTrue(app.nasabah.perbaruiNpwp("12.345.678.9-012.345").semua().isEmpty());
        Pengajuan p = app.pengajuan.milikSaya().get(0);
        assertTrue(app.pengajuan.ajukan(p.getId()).semua().isEmpty());
        assertEquals(StatusPengajuan.DIAJUKAN, p.getStatus());
    }

    @Test
    void perbaruiNpwpHanyaUntukNasabah() {
        app.auth.login("rina", "ao123");
        assertThrows(AksesDitolakException.class, () -> app.nasabah.perbaruiNpwp("12.345.678.9-012.345"));
    }

    @Test
    void pendaftaranDenganUsernameYangSudahAdaDitolak() {
        Nasabah kembar = new Nasabah("siti", Pengguna.hashPassword("rahasia1"), new Nik("3273015403850002"),
                "Siti Aminah", "Bandung", LocalDate.of(1985, 3, 14), JenisKelamin.PEREMPUAN,
                StatusPerkawinan.MENIKAH, 2, "Jl. Cihampelas No. 12, Bandung", "Jl. Cihampelas No. 12, Bandung",
                new NomorTelepon("081234567890"), null, null);
        int sebelum = app.penggunaRepo.semua().size();
        assertThrows(AksesDitolakException.class, () -> app.nasabah.simpanNasabah(kembar));
        assertEquals(sebelum, app.penggunaRepo.semua().size());
    }

    @Test
    void pengajuanSiapAkadSesuaiPeranDanHilangSetelahCair() {
        Pengajuan hendra = pengajuanHendraDisetujui();

        app.auth.login("admin", "admin123");
        assertEquals(List.of(hendra), app.akad.pengajuanSiapAkad());   // Bu Ani sudah cair, tidak tampil
        app.auth.login("siti", "siti123");
        assertTrue(app.akad.pengajuanSiapAkad().isEmpty());

        Nasabah n = (Nasabah) app.auth.login("hendra", "hendra123");
        assertEquals(List.of(hendra), app.akad.pengajuanSiapAkad());
        Akad akad = app.akad.buatAkad(hendra.getId());
        app.akad.tandaTangan(akad.getNomor(), n);

        Pengguna admin = app.auth.login("admin", "admin123");
        app.akad.tandaTangan(akad.getNomor(), admin);
        Pembiayaan cair = app.akad.cairkan(akad.getNomor());

        assertTrue(app.akad.pengajuanSiapAkad().isEmpty());
        assertEquals(2, app.akad.daftarPembiayaan().size());
        assertTrue(app.akad.daftarPembiayaan().contains(cair));
    }

    @Test
    void pengajuanSiapAkadDitolakUntukAo() {
        app.auth.login("rina", "ao123");
        assertThrows(AksesDitolakException.class, () -> app.akad.pengajuanSiapAkad());
    }

    @Test
    void daftarPembiayaanNasabahHanyaMiliknyaPetugasSemua() {
        app.auth.login("ani", "ani123");
        assertEquals(1, app.akad.daftarPembiayaan().size());
        app.auth.login("siti", "siti123");
        assertTrue(app.akad.daftarPembiayaan().isEmpty());
        app.auth.login("rina", "ao123");
        assertEquals(1, app.akad.daftarPembiayaan().size());
        app.auth.logout();
        assertThrows(AksesDitolakException.class, () -> app.akad.daftarPembiayaan());
    }
}
