package id.syirkahfund.domain.pengajuan;

import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pengguna.AccountOfficer;
import id.syirkahfund.domain.validasi.HasilValidasi;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Hasil analisis kelayakan oleh AO: laba terverifikasi, skor 5C, usulan plafon dan nisbah (dasar VR-24, VR-25, VR-30).
 * <p>
 * Estimasi bagi hasil bank memakai nisbah × dasar: revenue sharing → pendapatan rata-rata usaha,
 * profit-loss sharing → laba bersih terverifikasi. Ini proyeksi untuk analisis; bagi hasil sebenarnya
 * dihitung dari laporan realisasi bulanan.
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

    /** plafon usulan / tenor, dibulatkan ke bawah (sisa pembulatan masuk setoran terakhir). */
    public Money angsuranPokok(Pengajuan p) {
        return Money.of(plafonUsulan.getNilai().divide(BigDecimal.valueOf(p.getTenorBulan()), 0, RoundingMode.DOWN));
    }

    /** nisbah bank × dasar (RS: pendapatan rata-rata usaha; PLS: laba bersih terverifikasi). */
    public Money estimasiBagiHasilBank(Pengajuan p) {
        Money dasar = metodeUsulan == JenisMetodeBagiHasil.PROFIT_LOSS_SHARING
                ? labaBersihTerverifikasi
                : p.getUsaha().getPendapatanRataRata();
        return nisbahUsulan.untukBank(dasar);
    }

    /** angsuran pokok + estimasi bagi hasil bank. */
    public Money estimasiAngsuranBulanan(Pengajuan p) {
        return angsuranPokok(p).tambah(estimasiBagiHasilBank(p));
    }

    /**
     * (angsuranPokok + estimasiBagiHasilBank) / labaBersihTerverifikasi, pecahan scale 4.
     *
     * @throws IllegalStateException jika laba terverifikasi ≤ 0 (rasio tidak terdefinisi; VR-24 melaporkannya)
     */
    public BigDecimal rasioAngsuran(Pengajuan p) {
        if (labaBersihTerverifikasi.isNegatif() || labaBersihTerverifikasi.isNol()) {
            throw new IllegalStateException("Rasio angsuran tidak bisa dihitung: laba terverifikasi "
                    + labaBersihTerverifikasi.format() + ".");
        }
        return estimasiAngsuranBulanan(p).rasioTerhadap(labaBersihTerverifikasi);
    }

    /** Σ nilai likuidasi jaminan / plafon usulan, pecahan scale 4. */
    public BigDecimal coverageJaminan(Pengajuan p) {
        return p.totalNilaiLikuidasi().rasioTerhadap(plafonUsulan);
    }

    public Rekomendasi getRekomendasi() {
        return skor.rekomendasi();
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
