package id.syirkahfund.service;

import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.MatriksWewenang;
import id.syirkahfund.repository.PembiayaanRepository;
import id.syirkahfund.repository.PengajuanRepository;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Satu-satunya tempat service membuat KonteksValidasi: tanggal dari Clock, pengguna aktif dari AuthService,
 * matriks wewenang, dan kedua repository. Dibuat sekali di Main lalu dioper ke service yang menjalankan validasi.
 */
public class KonteksFactory {

    private final AuthService auth;
    private final MatriksWewenang matriks;
    private final PengajuanRepository pengajuanRepo;
    private final PembiayaanRepository pembiayaanRepo;
    private final Clock clock;

    public KonteksFactory(AuthService auth, MatriksWewenang matriks, PengajuanRepository pengajuanRepo,
                          PembiayaanRepository pembiayaanRepo, Clock clock) {
        this.auth = Objects.requireNonNull(auth, "auth");
        this.matriks = Objects.requireNonNull(matriks, "matriks");
        this.pengajuanRepo = Objects.requireNonNull(pengajuanRepo, "pengajuanRepo");
        this.pembiayaanRepo = Objects.requireNonNull(pembiayaanRepo, "pembiayaanRepo");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Konteks untuk pengguna yang sedang login, tanggal hari ini menurut Clock.
     * Untuk proses sistem tanpa login (PemantauanService), pengguna di konteks bernilai null.
     */
    public KonteksValidasi buat() {
        return new KonteksValidasi(LocalDate.now(clock), auth.getPenggunaAktif(), matriks, pengajuanRepo,
                pembiayaanRepo);
    }
}
