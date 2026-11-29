package id.syirkahfund.domain.validasi;

import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.JenisAkad;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * Parameter kebijakan produk per jenis akad (AGENTS.md bagian 8); satu-satunya sumber angka batas aturan VR.
 * Semua rasio berupa pecahan BigDecimal scale 4 (40% = 0.4000). Angka ini kebijakan simulasi, bukan ketentuan
 * regulator.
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

        /** min ≤ nilai ≤ maks. */
        public boolean memuat(BigDecimal nilai) {
            return nilai.compareTo(min) >= 0 && nilai.compareTo(maks) <= 0;
        }
    }

    private static final Map<JenisAkad, KebijakanProduk> DAFTAR = new EnumMap<>(JenisAkad.class);

    /** Laporan usaha bulanan paling lambat tanggal ini pada bulan berikutnya (VR-43). */
    private static final int TANGGAL_BATAS_LAPORAN = 10;
    /** Pendapatan turun lebih dari pecahan ini dibanding rata-rata → WARNING (VR-44). */
    private static final BigDecimal BATAS_PENURUNAN_PENDAPATAN = new BigDecimal("0.5000");
    /** Jumlah laporan terakhir yang dirata-rata untuk VR-44. */
    private static final int BULAN_RATA_RATA_PENDAPATAN = 3;
    /** Usaha baru boleh dimulai setelah nasabah berusia ini (VR-10). */
    private static final int USIA_MINIMAL_MULAI_USAHA = 17;

    static {
        Rentang nisbahRs = new Rentang(pecahan("0.02"), pecahan("0.20"));
        Rentang nisbahPls = new Rentang(pecahan("0.20"), pecahan("0.60"));
        DAFTAR.put(JenisAkad.MUDHARABAH, new KebijakanProduk(JenisAkad.MUDHARABAH,
                Money.of(5_000_000), Money.of(250_000_000), 6, 24,
                21, 18, 60, 24, 12,
                pecahan("0.40"), pecahan("0.50"), pecahan("1.00"), pecahan("0.80"),
                pecahan("3"), pecahan("5"), pecahan("0"),
                nisbahRs, nisbahPls, Money.of(50_000_000), 12));
        KebijakanProduk musyarakah = new KebijakanProduk(JenisAkad.MUSYARAKAH,
                Money.of(10_000_000), Money.of(500_000_000), 6, 36,
                21, 18, 60, 24, 12,
                pecahan("0.40"), pecahan("0.50"), pecahan("1.00"), pecahan("0.80"),
                pecahan("3"), pecahan("5"), pecahan("0.20"),
                nisbahRs, nisbahPls, Money.of(50_000_000), 12);
        DAFTAR.put(JenisAkad.MUSYARAKAH, musyarakah);
        // Musyarakah mutanaqisah (opsional, TOLERAN-56) memakai parameter musyarakah.
        DAFTAR.put(JenisAkad.MUSYARAKAH_MUTANAQISAH, musyarakah);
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

    /**
     * Parameter yang sama untuk semua akad (usia, lama usaha, masa penilaian jaminan, batas laporan); dipakai
     * aturan yang objeknya belum terikat jenis akad (Nasabah, Usaha, Jaminan, Laporan).
     */
    public static KebijakanProduk umum() {
        return untuk(JenisAkad.MUDHARABAH);
    }

    /** Kebijakan untuk jenis akad (angka dari tabel AGENTS.md bagian 8). */
    public static KebijakanProduk untuk(JenisAkad jenis) {
        return DAFTAR.get(Objects.requireNonNull(jenis, "jenis"));
    }

    private static BigDecimal pecahan(String nilai) {
        return new BigDecimal(nilai).setScale(4);
    }

    /** Rentang nisbah bank sesuai metode bagi hasil (VR-35). */
    public Rentang rentangNisbah(JenisMetodeBagiHasil metode) {
        return metode == JenisMetodeBagiHasil.PROFIT_LOSS_SHARING ? rentangNisbahPls : rentangNisbahRs;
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

    public int getTanggalBatasLaporan() {
        return TANGGAL_BATAS_LAPORAN;
    }

    public BigDecimal getBatasPenurunanPendapatan() {
        return BATAS_PENURUNAN_PENDAPATAN;
    }

    public int getBulanRataRataPendapatan() {
        return BULAN_RATA_RATA_PENDAPATAN;
    }

    public int getUsiaMinimalMulaiUsaha() {
        return USIA_MINIMAL_MULAI_USAHA;
    }
}
