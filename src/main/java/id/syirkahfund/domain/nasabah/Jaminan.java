package id.syirkahfund.domain.nasabah;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.TransisiStatusTidakSahException;
import id.syirkahfund.domain.common.ValidasiGagalException;
import id.syirkahfund.domain.pembiayaan.PembagianKerugian;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Jaminan untuk mitigasi penyimpangan; hanya dieksekusi bila komite memutuskan nasabah lalai (VR-36).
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
        return nilaiPasar.kali(jenis.getFaktorLikuidasi());
    }

    /** true jika tanggal penilaian lebih lama dari batasBulan sebelum {@code per} (VR-31). */
    public boolean isPenilaianKedaluwarsa(LocalDate per, int batasBulan) {
        return tanggalPenilaian.plusMonths(batasBulan).isBefore(per);
    }

    /** Pengikatan dilepas (mis. pembiayaan lunas atau pengajuan batal/ditolak). */
    public void lepas() {
        pastikanDiikat("dilepas");
        status = StatusJaminan.DILEPAS;
    }

    /**
     * Eksekusi jaminan; hanya sah jika alasan menyatakan nasabah lalai (VR-36).
     *
     * @throws ValidasiGagalException berisi ERROR VR-36 jika komite tidak memutuskan nasabah lalai
     */
    public void eksekusi(PembagianKerugian alasan) {
        Objects.requireNonNull(alasan, "alasan");
        pastikanDiikat("dieksekusi");
        if (!alasan.isNasabahLalai()) {
            throw new ValidasiGagalException(new HasilValidasi(List.of(new Pelanggaran("VR-36",
                    LevelValidasi.L4_SYARIAH, TingkatKeparahan.ERROR, "jaminan",
                    "Jaminan " + nomorDokumen + " hanya boleh dieksekusi jika komite memutuskan nasabah lalai."))));
        }
        status = StatusJaminan.DIEKSEKUSI;
    }

    public boolean isDiikat() {
        return status == StatusJaminan.DIIKAT;
    }

    private void pastikanDiikat(String aksi) {
        if (status != StatusJaminan.DIIKAT) {
            throw new TransisiStatusTidakSahException("Jaminan " + nomorDokumen + " berstatus " + status
                    + " sehingga tidak bisa " + aksi + ".");
        }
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
