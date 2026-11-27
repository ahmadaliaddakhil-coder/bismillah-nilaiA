package id.syirkahfund.domain.pengajuan;

import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pengguna.AccountOfficer;
import id.syirkahfund.domain.validasi.HasilValidasi;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Hasil analisis kelayakan oleh AO: laba terverifikasi, skor 5C, usulan plafon dan nisbah (dasar VR-24, VR-25, VR-30).
 * Dikerjakan di TOLERAN-30.
 */
public class HasilAnalisis {

    private final AccountOfficer analis;
    private final Money labaBersihTerverifikasi;
    private final Skor5C skor;
    private final Money plafonUsulan;
    private final Nisbah nisbahUsulan;
    private final JenisMetodeBagiHasil metodeUsulan;
    private HasilValidasi hasilValidasi;

    public HasilAnalisis(AccountOfficer analis, Money labaBersihTerverifikasi, Skor5C skor, Money plafonUsulan,
                         Nisbah nisbahUsulan, JenisMetodeBagiHasil metodeUsulan) {
        this.analis = Objects.requireNonNull(analis, "analis");
        this.labaBersihTerverifikasi = Objects.requireNonNull(labaBersihTerverifikasi, "labaBersihTerverifikasi");
        this.skor = Objects.requireNonNull(skor, "skor");
        this.plafonUsulan = Objects.requireNonNull(plafonUsulan, "plafonUsulan");
        this.nisbahUsulan = Objects.requireNonNull(nisbahUsulan, "nisbahUsulan");
        this.metodeUsulan = Objects.requireNonNull(metodeUsulan, "metodeUsulan");
    }

    /** angsuran pokok + estimasi bagi hasil bank. */
    public Money estimasiAngsuranBulanan(Pengajuan p) {
        throw new UnsupportedOperationException("TODO TOLERAN-30");
    }

    /** (angsuranPokok + estimasiBagiHasilBank) / labaBersihTerverifikasi, pecahan scale 4. */
    public BigDecimal rasioAngsuran(Pengajuan p) {
        throw new UnsupportedOperationException("TODO TOLERAN-30");
    }

    /** Σ nilai likuidasi jaminan / plafon, pecahan scale 4. */
    public BigDecimal coverageJaminan(Pengajuan p) {
        throw new UnsupportedOperationException("TODO TOLERAN-30");
    }

    public Rekomendasi getRekomendasi() {
        throw new UnsupportedOperationException("TODO TOLERAN-30");
    }

    /** Menyimpan hasil validasi analisis terbaru (dipanggil AnalisisService setelah pipeline dijalankan). */
    public void catatHasilValidasi(HasilValidasi hasil) {
        this.hasilValidasi = Objects.requireNonNull(hasil, "hasil");
    }

    public AccountOfficer getAnalis() {
        return analis;
    }

    public Money getLabaBersihTerverifikasi() {
        return labaBersihTerverifikasi;
    }

    public Skor5C getSkor() {
        return skor;
    }

    public Money getPlafonUsulan() {
        return plafonUsulan;
    }

    public Nisbah getNisbahUsulan() {
        return nisbahUsulan;
    }

    public JenisMetodeBagiHasil getMetodeUsulan() {
        return metodeUsulan;
    }

    public HasilValidasi getHasilValidasi() {
        return hasilValidasi;
    }
}
