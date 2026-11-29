package id.syirkahfund.domain.nasabah;

import id.syirkahfund.domain.common.Money;

import java.time.LocalDate;
import java.time.Period;
import java.util.Objects;
import java.util.UUID;

/**
 * Usaha milik nasabah yang dibiayai, beserta kinerja keuangan rata-rata per bulan.
 */
public class Usaha {

    private final String id;
    private final String nama;
    private final KategoriUsaha kategori;
    private final BentukUsaha bentuk;
    private final String nib;
    private final LocalDate tanggalMulai;
    private final StatusTempatUsaha statusTempat;
    private final LocalDate tanggalAkhirSewa;
    private final int jumlahKaryawan;
    private final Money pendapatanRataRata;
    private final Money hppRataRata;
    private final Money biayaOperasionalRataRata;

    /**
     * @param nib              boleh null (opsional, VR-06)
     * @param tanggalAkhirSewa boleh null kecuali statusTempat = SEWA (VR-13)
     */
    public Usaha(String nama, KategoriUsaha kategori, BentukUsaha bentuk, String nib, LocalDate tanggalMulai,
                 StatusTempatUsaha statusTempat, LocalDate tanggalAkhirSewa, int jumlahKaryawan,
                 Money pendapatanRataRata, Money hppRataRata, Money biayaOperasionalRataRata) {
        this.id = UUID.randomUUID().toString();
        this.nama = Objects.requireNonNull(nama, "nama");
        this.kategori = Objects.requireNonNull(kategori, "kategori");
        this.bentuk = Objects.requireNonNull(bentuk, "bentuk");
        this.nib = nib;
        this.tanggalMulai = Objects.requireNonNull(tanggalMulai, "tanggalMulai");
        this.statusTempat = Objects.requireNonNull(statusTempat, "statusTempat");
        this.tanggalAkhirSewa = tanggalAkhirSewa;
        this.jumlahKaryawan = jumlahKaryawan;
        this.pendapatanRataRata = Objects.requireNonNull(pendapatanRataRata, "pendapatanRataRata");
        this.hppRataRata = Objects.requireNonNull(hppRataRata, "hppRataRata");
        this.biayaOperasionalRataRata = Objects.requireNonNull(biayaOperasionalRataRata, "biayaOperasionalRataRata");
    }

    /** Pendapatan − HPP − biaya operasional (rata-rata per bulan). */
    public Money labaBersihRataRata() {
        return pendapatanRataRata.kurang(hppRataRata).kurang(biayaOperasionalRataRata);
    }

    /** Lama usaha dalam bulan penuh sejak tanggal mulai (Period.between); negatif jika mulai di masa depan. */
    public int lamaUsahaBulan(LocalDate per) {
        return (int) Period.between(tanggalMulai, per).toTotalMonths();
    }

    /**
     * Sisa masa sewa dalam bulan penuh (VR-28). Untuk tempat bukan SEWA → {@link Integer#MAX_VALUE};
     * SEWA tanpa tanggal akhir → 0 (VR-13 yang melaporkannya).
     */
    public int sisaSewaBulan(LocalDate per) {
        if (statusTempat != StatusTempatUsaha.SEWA) {
            return Integer.MAX_VALUE;
        }
        if (tanggalAkhirSewa == null) {
            return 0;
        }
        return (int) Period.between(per, tanggalAkhirSewa).toTotalMonths();
    }

    /** Syarat syariah: hanya usaha halal yang boleh dibiayai (VR-32). */
    public boolean isHalal() {
        return kategori.isHalal();
    }

    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public KategoriUsaha getKategori() {
        return kategori;
    }

    public BentukUsaha getBentuk() {
        return bentuk;
    }

    public String getNib() {
        return nib;
    }

    public LocalDate getTanggalMulai() {
        return tanggalMulai;
    }

    public StatusTempatUsaha getStatusTempat() {
        return statusTempat;
    }

    public LocalDate getTanggalAkhirSewa() {
        return tanggalAkhirSewa;
    }

    public int getJumlahKaryawan() {
        return jumlahKaryawan;
    }

    public Money getPendapatanRataRata() {
        return pendapatanRataRata;
    }

    public Money getHppRataRata() {
        return hppRataRata;
    }

    public Money getBiayaOperasionalRataRata() {
        return biayaOperasionalRataRata;
    }
}
