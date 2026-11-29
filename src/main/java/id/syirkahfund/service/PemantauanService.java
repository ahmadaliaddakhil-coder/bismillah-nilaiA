package id.syirkahfund.service;

import id.syirkahfund.domain.pembiayaan.LaporanPembiayaan;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.StatusPembiayaan;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.KatalogAturan;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.repository.PembiayaanRepository;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Pemantauan pembiayaan aktif (L6): kolektibilitas (VR-45), keterlambatan laporan (VR-43), dan penurunan
 * pendapatan (VR-44). Proses sistem: tidak membutuhkan login.
 */
public class PemantauanService {

    private final PembiayaanRepository pembiayaanRepo;
    private final KatalogAturan katalog;
    private final KonteksFactory konteksFactory;
    private final Clock clock;

    public PemantauanService(PembiayaanRepository pembiayaanRepo, KatalogAturan katalog,
                             KonteksFactory konteksFactory, Clock clock) {
        this.pembiayaanRepo = Objects.requireNonNull(pembiayaanRepo, "pembiayaanRepo");
        this.katalog = Objects.requireNonNull(katalog, "katalog");
        this.konteksFactory = Objects.requireNonNull(konteksFactory, "konteksFactory");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** VR-45: Kol ≥ 2 → AKTIF menjadi BERMASALAH; tunggakan tertutup → BERMASALAH kembali AKTIF (AC-12). */
    public void perbaruiKolektibilitas() {
        KonteksValidasi konteks = konteksFactory.buat();
        for (Pembiayaan p : pembiayaanRepo.cariAktif()) {
            boolean bermasalah = !katalog.untukPemantauan().jalankan(p, konteks).semua().isEmpty();
            if (bermasalah && p.getStatus() == StatusPembiayaan.AKTIF) {
                p.tandaiBermasalah();
                pembiayaanRepo.simpan(p);
            } else if (!bermasalah && p.getStatus() == StatusPembiayaan.BERMASALAH) {
                p.pulihkan();
                pembiayaanRepo.simpan(p);
            }
        }
    }

    /** Pratinjau validasi laporan tanpa menyimpan apa pun (Form 7 sebelum kirim). */
    public HasilValidasi periksaLaporan(String idPembiayaan, LaporanUsaha l) {
        Pembiayaan p = pembiayaanRepo.cariById(idPembiayaan)
                .orElseThrow(() -> new IllegalArgumentException("Pembiayaan " + idPembiayaan + " tidak ditemukan."));
        return katalog.untukLaporan().jalankan(new LaporanPembiayaan(p, l), konteksFactory.buat());
    }

    /** Peringatan kolektibilitas semua pembiayaan yang belum ditutup, per hari ini menurut Clock. */
    public List<Pelanggaran> daftarPeringatan() {
        KonteksValidasi konteks = konteksFactory.buat();
        List<Pelanggaran> hasil = new ArrayList<>();
        for (Pembiayaan p : pembiayaanRepo.cariAktif()) {
            hasil.addAll(katalog.untukPemantauan().jalankan(p, konteks).semua());
        }
        return hasil;
    }
}
