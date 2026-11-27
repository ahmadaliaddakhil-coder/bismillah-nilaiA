package id.syirkahfund.service;

import id.syirkahfund.domain.pembiayaan.LaporanUsaha;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.KatalogAturan;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.repository.PembiayaanRepository;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

/**
 * Pemantauan pembiayaan aktif (L6): kolektibilitas, keterlambatan laporan, dan penurunan pendapatan.
 * Dikerjakan di TOLERAN-50.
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

    public void perbaruiKolektibilitas() {
        throw new UnsupportedOperationException("TODO TOLERAN-50");
    }

    public HasilValidasi periksaLaporan(String idPembiayaan, LaporanUsaha l) {
        throw new UnsupportedOperationException("TODO TOLERAN-50");
    }

    public List<Pelanggaran> daftarPeringatan() {
        throw new UnsupportedOperationException("TODO TOLERAN-50");
    }
}
