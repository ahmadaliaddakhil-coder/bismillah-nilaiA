package id.syirkahfund.service;

import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.KatalogAturan;
import id.syirkahfund.repository.PengajuanRepository;
import id.syirkahfund.service.dto.FormPengajuan;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

/**
 * Alur pengajuan oleh nasabah: simpan draft, ajukan (validasi L1–L4, screening syariah), batalkan.
 * Dikerjakan di TOLERAN-39.
 */
public class PengajuanService {

    private final PengajuanRepository pengajuanRepo;
    private final AuthService auth;
    private final KatalogAturan katalog;
    private final KonteksFactory konteksFactory;
    private final Clock clock;

    public PengajuanService(PengajuanRepository pengajuanRepo, AuthService auth, KatalogAturan katalog,
                            KonteksFactory konteksFactory, Clock clock) {
        this.pengajuanRepo = Objects.requireNonNull(pengajuanRepo, "pengajuanRepo");
        this.auth = Objects.requireNonNull(auth, "auth");
        this.katalog = Objects.requireNonNull(katalog, "katalog");
        this.konteksFactory = Objects.requireNonNull(konteksFactory, "konteksFactory");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /**
     * Usaha dicari dari {@code getDaftarUsaha()} nasabah yang sedang login berdasarkan {@code form.idUsaha()};
     * jika tidak ditemukan → IllegalArgumentException (usaha bukan milik nasabah ini).
     */
    public Pengajuan simpanDraft(FormPengajuan form) {
        throw new UnsupportedOperationException("TODO TOLERAN-39");
    }

    /** ERROR di L1–L3 → tetap DRAFT; gagal VR-32/VR-33 → DITOLAK otomatis. */
    public HasilValidasi ajukan(String idPengajuan) {
        throw new UnsupportedOperationException("TODO TOLERAN-39");
    }

    public void batalkan(String idPengajuan) {
        throw new UnsupportedOperationException("TODO TOLERAN-39");
    }

    public List<Pengajuan> milikSaya() {
        throw new UnsupportedOperationException("TODO TOLERAN-39");
    }
}
