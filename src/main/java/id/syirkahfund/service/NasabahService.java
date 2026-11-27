package id.syirkahfund.service;

import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.KatalogAturan;
import id.syirkahfund.repository.PenggunaRepository;

import java.time.Clock;
import java.util.Objects;

/**
 * Pendaftaran nasabah dan usahanya (Form 1–2) setelah lolos validasi.
 * Dikerjakan di TOLERAN-39.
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

    public HasilValidasi simpanNasabah(Nasabah n) {
        throw new UnsupportedOperationException("TODO TOLERAN-39");
    }

    public HasilValidasi simpanUsaha(String idNasabah, Usaha u) {
        throw new UnsupportedOperationException("TODO TOLERAN-39");
    }
}
