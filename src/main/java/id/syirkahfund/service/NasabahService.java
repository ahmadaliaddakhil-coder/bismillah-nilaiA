package id.syirkahfund.service;

import id.syirkahfund.domain.common.AksesDitolakException;
import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.pengguna.Aksi;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.KatalogAturan;
import id.syirkahfund.repository.PenggunaRepository;

import java.time.Clock;
import java.util.Objects;

/**
 * Pendaftaran nasabah dan usahanya (Form 1–2) setelah lolos validasi. Data hanya disimpan jika tidak ada ERROR.
 */
public class NasabahService {

    private final PenggunaRepository penggunaRepo;
    private final AuthService auth;
    private final KatalogAturan katalog;
    private final KonteksFactory konteksFactory;
    private final Clock clock;

    public NasabahService(PenggunaRepository penggunaRepo, AuthService auth, KatalogAturan katalog,
                          KonteksFactory konteksFactory, Clock clock) {
        this.penggunaRepo = Objects.requireNonNull(penggunaRepo, "penggunaRepo");
        this.auth = Objects.requireNonNull(auth, "auth");
        this.katalog = Objects.requireNonNull(katalog, "katalog");
        this.konteksFactory = Objects.requireNonNull(konteksFactory, "konteksFactory");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Form 1: validasi lalu simpan (atau perbarui) nasabah. Pendaftaran boleh tanpa login; jika sudah login
     * sebagai nasabah, hanya data milik sendiri yang boleh diubah.
     */
    public HasilValidasi simpanNasabah(Nasabah n) {
        Objects.requireNonNull(n, "n");
        Pengguna aktif = auth.getPenggunaAktif();
        if (aktif instanceof Nasabah && !aktif.getId().equals(n.getId())) {
            throw new AksesDitolakException("Nasabah hanya boleh mengubah datanya sendiri.");
        }
        HasilValidasi hasil = katalog.untukNasabah().jalankan(n, konteksFactory.buat());
        if (!hasil.adaError()) {
            penggunaRepo.cariByUsername(n.getUsername())
                    .filter(lain -> !lain.getId().equals(n.getId()))
                    .ifPresent(lain -> {
                        throw new AksesDitolakException("Username " + n.getUsername() + " sudah dipakai.");
                    });
            penggunaRepo.simpan(n);
        }
        return hasil;
    }

    /** Form 2: nasabah pemilik menambahkan usaha setelah lolos validasi. */
    public HasilValidasi simpanUsaha(String idNasabah, Usaha u) {
        Objects.requireNonNull(u, "u");
        auth.wajibBoleh(Aksi.AJUKAN);
        Nasabah aktif = auth.penggunaAktifSebagai(Nasabah.class);
        if (!aktif.getId().equals(idNasabah)) {
            throw new AksesDitolakException("Nasabah hanya boleh menambah usaha miliknya sendiri.");
        }
        Nasabah nasabah = penggunaRepo.cariById(idNasabah)
                .filter(Nasabah.class::isInstance)
                .map(Nasabah.class::cast)
                .orElseThrow(() -> new IllegalArgumentException("Nasabah " + idNasabah + " tidak ditemukan."));
        HasilValidasi hasil = katalog.untukUsaha().jalankan(u, konteksFactory.buat());
        if (!hasil.adaError()) {
            nasabah.tambahUsaha(u);
            penggunaRepo.simpan(nasabah);
        }
        return hasil;
    }

    /**
     * Form 1 untuk nasabah yang login: melengkapi/memperbarui NPWP lalu memvalidasi ulang data nasabah.
     * Jika ada ERROR, NPWP dikembalikan ke nilai lama (data tidak berubah).
     */
    public HasilValidasi perbaruiNpwp(String npwpBaru) {
        Nasabah aktif = auth.penggunaAktifSebagai(Nasabah.class);
        String npwpLama = aktif.getNpwp();
        aktif.perbaruiNpwp(npwpBaru);
        HasilValidasi hasil = katalog.untukNasabah().jalankan(aktif, konteksFactory.buat());
        if (hasil.adaError()) {
            aktif.perbaruiNpwp(npwpLama);
        } else {
            penggunaRepo.simpan(aktif);
        }
        return hasil;
    }
}
