package id.syirkahfund.service;

import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.PembiayaanFactory;
import id.syirkahfund.domain.pengajuan.Akad;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.repository.PembiayaanRepository;
import id.syirkahfund.repository.PengajuanRepository;

import java.time.Clock;
import java.util.Objects;

/**
 * Pembuatan dan penandatanganan akad, lalu pencairan dana menjadi Pembiayaan lewat PembiayaanFactory.
 * Dikerjakan di TOLERAN-40.
 */
public class AkadService {

    private final PengajuanRepository pengajuanRepo;
    private final PembiayaanRepository pembiayaanRepo;
    private final PembiayaanFactory factory;
    private final AuthService auth;
    private final KonteksFactory konteksFactory;
    private final Clock clock;

    public AkadService(PengajuanRepository pengajuanRepo, PembiayaanRepository pembiayaanRepo,
                       PembiayaanFactory factory, AuthService auth, KonteksFactory konteksFactory, Clock clock) {
        this.pengajuanRepo = Objects.requireNonNull(pengajuanRepo, "pengajuanRepo");
        this.pembiayaanRepo = Objects.requireNonNull(pembiayaanRepo, "pembiayaanRepo");
        this.factory = Objects.requireNonNull(factory, "factory");
        this.auth = Objects.requireNonNull(auth, "auth");
        this.konteksFactory = Objects.requireNonNull(konteksFactory, "konteksFactory");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** @throws id.syirkahfund.domain.common.ValidasiGagalException jika ada ERROR */
    public Akad buatAkad(String idPengajuan) {
        throw new UnsupportedOperationException("TODO TOLERAN-40");
    }

    public void tandaTangan(String nomorAkad, Pengguna oleh) {
        throw new UnsupportedOperationException("TODO TOLERAN-40");
    }

    /** @throws id.syirkahfund.domain.common.ValidasiGagalException jika ada ERROR */
    public Pembiayaan cairkan(String nomorAkad) {
        throw new UnsupportedOperationException("TODO TOLERAN-40");
    }
}
