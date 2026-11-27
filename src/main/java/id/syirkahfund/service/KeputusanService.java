package id.syirkahfund.service;

import id.syirkahfund.domain.pengajuan.KeputusanKomite;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.MatriksWewenang;
import id.syirkahfund.domain.validasi.TingkatWewenang;
import id.syirkahfund.repository.PengajuanRepository;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

/**
 * Keputusan komite atas pengajuan DIANALISIS sesuai matriks wewenang (VR-40, VR-41).
 * Dikerjakan di TOLERAN-40.
 */
public class KeputusanService {

    private final PengajuanRepository pengajuanRepo;
    private final AuthService auth;
    private final MatriksWewenang matriks;
    private final KonteksFactory konteksFactory;
    private final Clock clock;

    public KeputusanService(PengajuanRepository pengajuanRepo, AuthService auth, MatriksWewenang matriks,
                            KonteksFactory konteksFactory, Clock clock) {
        this.pengajuanRepo = Objects.requireNonNull(pengajuanRepo, "pengajuanRepo");
        this.auth = Objects.requireNonNull(auth, "auth");
        this.matriks = Objects.requireNonNull(matriks, "matriks");
        this.konteksFactory = Objects.requireNonNull(konteksFactory, "konteksFactory");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public List<Pengajuan> antreanKomite() {
        throw new UnsupportedOperationException("TODO TOLERAN-40");
    }

    public HasilValidasi putuskan(String id, KeputusanKomite k) {
        throw new UnsupportedOperationException("TODO TOLERAN-40");
    }

    /** Tingkat wewenang yang belum terpenuhi untuk pengajuan ini. */
    public TingkatWewenang persetujuanKurang(String id) {
        throw new UnsupportedOperationException("TODO TOLERAN-40");
    }
}
