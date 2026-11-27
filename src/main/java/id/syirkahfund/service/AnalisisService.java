package id.syirkahfund.service;

import id.syirkahfund.domain.pengajuan.HasilAnalisis;
import id.syirkahfund.domain.pengajuan.HasilVerifikasi;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.KatalogAturan;
import id.syirkahfund.repository.PengajuanRepository;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

/**
 * Pekerjaan AO: antrean, verifikasi, analisis kelayakan, justifikasi WARNING, dan kirim ke komite.
 * Dikerjakan di TOLERAN-40.
 */
public class AnalisisService {

    private final PengajuanRepository pengajuanRepo;
    private final AuthService auth;
    private final KatalogAturan katalog;
    private final KonteksFactory konteksFactory;
    private final Clock clock;

    public AnalisisService(PengajuanRepository pengajuanRepo, AuthService auth, KatalogAturan katalog,
                           KonteksFactory konteksFactory, Clock clock) {
        this.pengajuanRepo = Objects.requireNonNull(pengajuanRepo, "pengajuanRepo");
        this.auth = Objects.requireNonNull(auth, "auth");
        this.katalog = Objects.requireNonNull(katalog, "katalog");
        this.konteksFactory = Objects.requireNonNull(konteksFactory, "konteksFactory");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public List<Pengajuan> antreanAo() {
        throw new UnsupportedOperationException("TODO TOLERAN-40");
    }

    public void verifikasi(String id, HasilVerifikasi h) {
        throw new UnsupportedOperationException("TODO TOLERAN-40");
    }

    public void kembalikanKeDraft(String id, String catatan) {
        throw new UnsupportedOperationException("TODO TOLERAN-40");
    }

    public HasilValidasi pratinjauAnalisis(String id, HasilAnalisis h) {
        throw new UnsupportedOperationException("TODO TOLERAN-40");
    }

    public void beriJustifikasi(String id, String kodeAturan, String teks) {
        throw new UnsupportedOperationException("TODO TOLERAN-40");
    }

    /** Ditolak (ERROR VR-42) jika masih ada WARNING tanpa justifikasi. */
    public HasilValidasi kirimKeKomite(String id) {
        throw new UnsupportedOperationException("TODO TOLERAN-40");
    }
}
