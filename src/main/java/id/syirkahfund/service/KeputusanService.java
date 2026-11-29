package id.syirkahfund.service;

import id.syirkahfund.domain.common.AksesDitolakException;
import id.syirkahfund.domain.pengajuan.KeputusanKomite;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.pengguna.Aksi;
import id.syirkahfund.domain.pengguna.AnggotaKomite;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.KatalogAturan;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.MatriksWewenang;
import id.syirkahfund.domain.validasi.TingkatWewenang;
import id.syirkahfund.repository.PengajuanRepository;

import java.time.Clock;
import java.util.List;
import java.util.Objects;

/**
 * Keputusan komite atas pengajuan DIANALISIS sesuai matriks wewenang (VR-40, VR-41).
 */
public class KeputusanService {

    private final PengajuanRepository pengajuanRepo;
    private final AuthService auth;
    private final KatalogAturan katalog;
    private final MatriksWewenang matriks;
    private final KonteksFactory konteksFactory;
    private final Clock clock;

    public KeputusanService(PengajuanRepository pengajuanRepo, AuthService auth, KatalogAturan katalog,
                            MatriksWewenang matriks, KonteksFactory konteksFactory, Clock clock) {
        this.pengajuanRepo = Objects.requireNonNull(pengajuanRepo, "pengajuanRepo");
        this.auth = Objects.requireNonNull(auth, "auth");
        this.katalog = Objects.requireNonNull(katalog, "katalog");
        this.matriks = Objects.requireNonNull(matriks, "matriks");
        this.konteksFactory = Objects.requireNonNull(konteksFactory, "konteksFactory");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** Pengajuan DIANALISIS yang belum diputuskan oleh anggota komite yang login. */
    public List<Pengajuan> antreanKomite() {
        auth.wajibBoleh(Aksi.PUTUSKAN);
        String saya = auth.getPenggunaAktif().getId();
        return pengajuanRepo.cariByStatus(StatusPengajuan.DIANALISIS).stream()
                .filter(p -> p.getDaftarKeputusan().stream().noneMatch(k -> k.getPemutus().getId().equals(saya)))
                .toList();
    }

    /**
     * Mencatat keputusan anggota komite yang login. ERROR (mis. VR-40 pemutus = AO) → tidak ada yang berubah.
     * Setelah SETUJU, jika matriks wewenang belum terpenuhi hasil berisi ESKALASI VR-41 yang menyebut
     * persetujuan yang masih kurang (hanya informasi, tidak disimpan ke pengajuan).
     */
    public HasilValidasi putuskan(String id, KeputusanKomite k) {
        Objects.requireNonNull(k, "k");
        auth.wajibBoleh(Aksi.PUTUSKAN);
        AnggotaKomite saya = auth.penggunaAktifSebagai(AnggotaKomite.class);
        if (!saya.getId().equals(k.getPemutus().getId())) {
            throw new AksesDitolakException("Keputusan harus atas nama anggota komite yang login.");
        }
        Pengajuan p = cari(id);
        KonteksValidasi konteks = konteksFactory.buat();
        HasilValidasi hasil = katalog.untukKeputusan().jalankan(p, konteks);
        if (hasil.adaError()) {
            return hasil;
        }
        p.tambahKeputusan(k, matriks);
        if (p.getStatus() == StatusPengajuan.DIANALISIS) {
            hasil = hasil.gabung(katalog.untukWewenang().jalankan(p, konteks));
        }
        pengajuanRepo.simpan(p);
        return hasil;
    }

    /** Tingkat wewenang yang belum terpenuhi untuk pengajuan ini; null jika sudah terpenuhi. */
    public TingkatWewenang persetujuanKurang(String id) {
        Pengajuan p = cari(id);
        TingkatWewenang t = p.tingkatWewenang(matriks);
        return t.terpenuhi(p.getDaftarKeputusan()) ? null : t;
    }

    private Pengajuan cari(String id) {
        return pengajuanRepo.cariById(id)
                .orElseThrow(() -> new IllegalArgumentException("Pengajuan " + id + " tidak ditemukan."));
    }
}
