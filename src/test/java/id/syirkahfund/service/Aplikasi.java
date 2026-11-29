package id.syirkahfund.service;

import id.syirkahfund.DataUji;
import id.syirkahfund.domain.pembiayaan.DanaSosial;
import id.syirkahfund.domain.pembiayaan.PembiayaanFactory;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.validasi.KatalogAturan;
import id.syirkahfund.domain.validasi.MatriksWewenang;
import id.syirkahfund.repository.inmemory.InMemoryPembiayaanRepository;
import id.syirkahfund.repository.inmemory.InMemoryPengajuanRepository;
import id.syirkahfund.repository.inmemory.InMemoryPenggunaRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** Perakitan semua service dengan repository in-memory, sama seperti yang akan dilakukan Main (TOLERAN-27). */
final class Aplikasi {

    /** Clock yang tanggalnya bisa dimajukan di test (mis. untuk tunggakan). */
    static final class JamUji extends Clock {
        private LocalDate tanggal;

        JamUji(LocalDate tanggal) {
            this.tanggal = tanggal;
        }

        void setel(LocalDate baru) {
            this.tanggal = baru;
        }

        @Override
        public ZoneId getZone() {
            return DataUji.ZONA;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return tanggal.atStartOfDay(DataUji.ZONA).toInstant();
        }
    }

    final JamUji jam = new JamUji(DataUji.HARI_INI);
    final InMemoryPenggunaRepository penggunaRepo = new InMemoryPenggunaRepository();
    final InMemoryPengajuanRepository pengajuanRepo = new InMemoryPengajuanRepository();
    final InMemoryPembiayaanRepository pembiayaanRepo = new InMemoryPembiayaanRepository();
    final KatalogAturan katalog = new KatalogAturan();
    final MatriksWewenang matriks = MatriksWewenang.standar();
    final DanaSosial danaSosial = new DanaSosial();
    final AuthService auth = new AuthService(penggunaRepo);
    final KonteksFactory konteks = new KonteksFactory(auth, matriks, pengajuanRepo, pembiayaanRepo, jam);
    final NasabahService nasabah = new NasabahService(penggunaRepo, auth, katalog, konteks, jam);
    final PengajuanService pengajuan = new PengajuanService(pengajuanRepo, auth, katalog, konteks, jam);
    final AnalisisService analisis = new AnalisisService(pengajuanRepo, auth, katalog, konteks, jam);
    final KeputusanService keputusan = new KeputusanService(pengajuanRepo, auth, katalog, matriks, konteks, jam);
    final AkadService akad = new AkadService(pengajuanRepo, pembiayaanRepo, new PembiayaanFactory(jam), auth,
            katalog, konteks, jam);
    final BagiHasilService bagiHasil = new BagiHasilService(pembiayaanRepo, auth, katalog, konteks, jam);
    final PembayaranService pembayaran = new PembayaranService(pembiayaanRepo, auth, katalog, konteks, danaSosial,
            jam);
    final PemantauanService pemantauan = new PemantauanService(pembiayaanRepo, katalog, konteks, jam);

    /** Simpan pengguna (tanpa validasi) lalu login sebagai dia; password sesuai DataUji. */
    <T extends Pengguna> T daftarDanLogin(T p, String password) {
        penggunaRepo.simpan(p);
        auth.login(p.getUsername(), password);
        return p;
    }

    void loginSebagai(Pengguna p, String password) {
        if (penggunaRepo.cariById(p.getId()).isEmpty()) {
            penggunaRepo.simpan(p);
        }
        auth.login(p.getUsername(), password);
    }
}
