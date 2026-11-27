package id.syirkahfund.domain.validasi;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.JenisAkad;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Parameter kebijakan produk per jenis akad (AGENTS.md bagian 8); satu-satunya sumber angka batas aturan VR.
 * Semua rasio berupa pecahan BigDecimal scale 4 (40% = 0.4000).
 * Dikerjakan di TOLERAN-23.
 */
public final class KebijakanProduk {

    /**
     * Rentang tertutup [min, maks] berupa pecahan, dipakai untuk rentang nisbah bank.
     * Pengganti tipe {@code Range} di class diagram yang tidak didefinisikan.
     */
    public record Rentang(BigDecimal min, BigDecimal maks) {
        public Rentang {
            Objects.requireNonNull(min, "min");
            Objects.requireNonNull(maks, "maks");
        }
    }

    private final JenisAkad jenisAkad;
    private final Money plafonMin;
    private final Money plafonMaks;
    private final int tenorMin;
    private final int tenorMaks;
    private final int usiaMinimal;
    private final int usiaMinimalMenikah;
    private final int usiaMaksJatuhTempo;
    private final int lamaUsahaNormal;
    private final int lamaUsahaMinimal;
    private final BigDecimal rasioAngsuranNormal;
    private final BigDecimal rasioAngsuranMaks;
    private final BigDecimal coverageNormal;
    private final BigDecimal coverageMinimal;
    private final BigDecimal kelipatanPlafonNormal;
    private final BigDecimal kelipatanPlafonMaks;
    private final BigDecimal porsiModalNasabahMin;
    private final Rentang rentangNisbahRs;
    private final Rentang rentangNisbahPls;
    private final Money batasWajibNpwp;
    private final int masaBerlakuPenilaianBulan;

    private KebijakanProduk(JenisAkad jenisAkad, Money plafonMin, Money plafonMaks, int tenorMin, int tenorMaks,
                            int usiaMinimal, int usiaMinimalMenikah, int usiaMaksJatuhTempo, int lamaUsahaNormal,
                            int lamaUsahaMinimal, BigDecimal rasioAngsuranNormal, BigDecimal rasioAngsuranMaks,
                            BigDecimal coverageNormal, BigDecimal coverageMinimal, BigDecimal kelipatanPlafonNormal,
                            BigDecimal kelipatanPlafonMaks, BigDecimal porsiModalNasabahMin, Rentang rentangNisbahRs,
                            Rentang rentangNisbahPls, Money batasWajibNpwp, int masaBerlakuPenilaianBulan) {
        this.jenisAkad = jenisAkad;
        this.plafonMin = plafonMin;
        this.plafonMaks = plafonMaks;
        this.tenorMin = tenorMin;
        this.tenorMaks = tenorMaks;
        this.usiaMinimal = usiaMinimal;
        this.usiaMinimalMenikah = usiaMinimalMenikah;
        this.usiaMaksJatuhTempo = usiaMaksJatuhTempo;
        this.lamaUsahaNormal = lamaUsahaNormal;
        this.lamaUsahaMinimal = lamaUsahaMinimal;
        this.rasioAngsuranNormal = rasioAngsuranNormal;
        this.rasioAngsuranMaks = rasioAngsuranMaks;
        this.coverageNormal = coverageNormal;
        this.coverageMinimal = coverageMinimal;
        this.kelipatanPlafonNormal = kelipatanPlafonNormal;
        this.kelipatanPlafonMaks = kelipatanPlafonMaks;
        this.porsiModalNasabahMin = porsiModalNasabahMin;
        this.rentangNisbahRs = rentangNisbahRs;
        this.rentangNisbahPls = rentangNisbahPls;
        this.batasWajibNpwp = batasWajibNpwp;
        this.masaBerlakuPenilaianBulan = masaBerlakuPenilaianBulan;
    }

    /** Kebijakan untuk jenis akad (angka dari tabel AGENTS.md bagian 8). */
    public static KebijakanProduk untuk(JenisAkad jenis) {
        throw new UnsupportedOperationException("TODO TOLERAN-23");
    }

    public JenisAkad getJenisAkad() {
        return jenisAkad;
    }

    public Money getPlafonMin() {
        return plafonMin;
    }

    public Money getPlafonMaks() {
        return plafonMaks;
    }

    public int getTenorMin() {
        return tenorMin;
    }

    public int getTenorMaks() {
        return tenorMaks;
    }

    public int getUsiaMinimal() {
        return usiaMinimal;
    }

    public int getUsiaMinimalMenikah() {
        return usiaMinimalMenikah;
    }

    public int getUsiaMaksJatuhTempo() {
        return usiaMaksJatuhTempo;
    }

    public int getLamaUsahaNormal() {
        return lamaUsahaNormal;
    }

    public int getLamaUsahaMinimal() {
        return lamaUsahaMinimal;
    }

    public BigDecimal getRasioAngsuranNormal() {
        return rasioAngsuranNormal;
    }

    public BigDecimal getRasioAngsuranMaks() {
        return rasioAngsuranMaks;
    }

    public BigDecimal getCoverageNormal() {
        return coverageNormal;
    }

    public BigDecimal getCoverageMinimal() {
        return coverageMinimal;
    }

    public BigDecimal getKelipatanPlafonNormal() {
        return kelipatanPlafonNormal;
    }

    public BigDecimal getKelipatanPlafonMaks() {
        return kelipatanPlafonMaks;
    }

    public BigDecimal getPorsiModalNasabahMin() {
        return porsiModalNasabahMin;
    }

    public Rentang getRentangNisbahRs() {
        return rentangNisbahRs;
    }

    public Rentang getRentangNisbahPls() {
        return rentangNisbahPls;
    }

    public Money getBatasWajibNpwp() {
        return batasWajibNpwp;
    }

    public int getMasaBerlakuPenilaianBulan() {
        return masaBerlakuPenilaianBulan;
    }
}
