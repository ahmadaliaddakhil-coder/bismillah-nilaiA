package id.syirkahfund.service;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.HasilBagi;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;
import id.syirkahfund.domain.pembiayaan.PembagianKerugian;
import id.syirkahfund.domain.validasi.KatalogAturan;
import id.syirkahfund.repository.PembiayaanRepository;

import java.time.Clock;
import java.util.Objects;

/**
 * Laporan usaha bulanan → bagi hasil dari realisasi, serta pencatatan kerugian sesuai jenis akad.
 * Dikerjakan di TOLERAN-41.
 */
public class BagiHasilService {

    private final PembiayaanRepository pembiayaanRepo;
    private final AuthService auth;
    private final KatalogAturan katalog;
    private final KonteksFactory konteksFactory;
    private final Clock clock;

    public BagiHasilService(PembiayaanRepository pembiayaanRepo, AuthService auth, KatalogAturan katalog,
                            KonteksFactory konteksFactory, Clock clock) {
        this.pembiayaanRepo = Objects.requireNonNull(pembiayaanRepo, "pembiayaanRepo");
        this.auth = Objects.requireNonNull(auth, "auth");
        this.katalog = Objects.requireNonNull(katalog, "katalog");
        this.konteksFactory = Objects.requireNonNull(konteksFactory, "konteksFactory");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** @throws id.syirkahfund.domain.common.ValidasiGagalException jika ada ERROR */
    public HasilBagi kirimLaporan(String idPembiayaan, LaporanUsaha l) {
        throw new UnsupportedOperationException("TODO TOLERAN-41");
    }

    public PembagianKerugian catatKerugian(String idPembiayaan, Money rugi, boolean lalai) {
        throw new UnsupportedOperationException("TODO TOLERAN-41");
    }
}
