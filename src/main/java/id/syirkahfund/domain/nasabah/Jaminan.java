package id.syirkahfund.domain.nasabah;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.PembagianKerugian;

import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

/**
 * Jaminan untuk mitigasi penyimpangan; hanya dieksekusi bila komite memutuskan nasabah lalai (VR-36).
 * Dikerjakan di TOLERAN-25.
 */
public class Jaminan {

    private final String id;
    private final JenisJaminan jenis;
    private final String nomorDokumen;
    private final String atasNama;
    private final HubunganPemilik hubunganPemilik;
    private final Money nilaiPasar;
    private final LocalDate tanggalPenilaian;
    private StatusJaminan status;

    /** Jaminan baru berstatus DIIKAT. */
    public Jaminan(JenisJaminan jenis, String nomorDokumen, String atasNama, HubunganPemilik hubunganPemilik,
                   Money nilaiPasar, LocalDate tanggalPenilaian) {
        this.id = UUID.randomUUID().toString();
        this.jenis = Objects.requireNonNull(jenis, "jenis");
        this.nomorDokumen = Objects.requireNonNull(nomorDokumen, "nomorDokumen");
        this.atasNama = Objects.requireNonNull(atasNama, "atasNama");
        this.hubunganPemilik = Objects.requireNonNull(hubunganPemilik, "hubunganPemilik");
        this.nilaiPasar = Objects.requireNonNull(nilaiPasar, "nilaiPasar");
        this.tanggalPenilaian = Objects.requireNonNull(tanggalPenilaian, "tanggalPenilaian");
        this.status = StatusJaminan.DIIKAT;
    }

    /** nilaiPasar × faktor likuidasi jenis jaminan. */
    public Money nilaiLikuidasi() {
        throw new UnsupportedOperationException("TODO TOLERAN-25");
    }

    public boolean isPenilaianKedaluwarsa(LocalDate per, int batasBulan) {
        throw new UnsupportedOperationException("TODO TOLERAN-25");
    }

    public void lepas() {
        throw new UnsupportedOperationException("TODO TOLERAN-25");
    }

    /** Eksekusi jaminan; hanya sah jika alasan menyatakan nasabah lalai (VR-36). */
    public void eksekusi(PembagianKerugian alasan) {
        throw new UnsupportedOperationException("TODO TOLERAN-25");
    }

    public String getId() {
        return id;
    }

    public JenisJaminan getJenis() {
        return jenis;
    }

    public String getNomorDokumen() {
        return nomorDokumen;
    }

    public String getAtasNama() {
        return atasNama;
    }

    public HubunganPemilik getHubunganPemilik() {
        return hubunganPemilik;
    }

    public Money getNilaiPasar() {
        return nilaiPasar;
    }

    public LocalDate getTanggalPenilaian() {
        return tanggalPenilaian;
    }

    public StatusJaminan getStatus() {
        return status;
    }
}
