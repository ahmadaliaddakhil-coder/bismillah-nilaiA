package id.syirkahfund.domain.common;

import id.syirkahfund.domain.pengguna.JenisKelamin;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Value object Nomor Induk Kependudukan 16 digit beserta informasi yang tersirat di dalamnya.
 * <p>
 * Struktur: digit 1–6 kode wilayah, digit 7–12 tanggal lahir DDMMYY (DD + 40 untuk perempuan),
 * digit 13–16 nomor urut. Abad tahun lahir: YY ≤ {@value #BATAS_ABAD_2000} → 20YY, selain itu 19YY.
 */
public final class Nik {

    /** Dua digit tahun tertinggi yang dibaca sebagai 20YY (domain tidak boleh membaca jam sistem). */
    static final int BATAS_ABAD_2000 = 30;
    private static final int TAMBAHAN_PEREMPUAN = 40;

    private final String nilai;

    /**
     * @throws ValidasiGagalException berisi pelanggaran VR-01 jika bukan 16 digit angka, kode wilayah 000000,
     *                                atau tanggal lahir tersirat tidak ada di kalender
     */
    public Nik(String nilai) {
        Objects.requireNonNull(nilai, "nilai");
        periksaFormat(nilai).ifPresent(pesan -> {
            throw new ValidasiGagalException(new HasilValidasi(List.of(new Pelanggaran(
                    "VR-01", LevelValidasi.L1_FORMAT, TingkatKeparahan.ERROR, "nik", pesan))));
        });
        this.nilai = nilai.trim();
    }

    /**
     * Pemeriksaan format VR-01 tanpa membuat objek (dipakai konstruktor dan aturan VR01FormatNik).
     *
     * @return pesan kesalahan, atau kosong jika format sah
     */
    public static Optional<String> periksaFormat(String nilai) {
        String bersih = nilai == null ? "" : nilai.trim();
        if (!bersih.matches("\\d{16}")) {
            return Optional.of("NIK \"" + bersih + "\" harus 16 digit angka (saat ini " + bersih.length()
                    + " karakter).");
        }
        if (bersih.startsWith("000000")) {
            return Optional.of("Kode wilayah NIK (6 digit pertama) tidak boleh 000000.");
        }
        try {
            tanggalDari(bersih);
        } catch (DateTimeException e) {
            return Optional.of("Tanggal lahir di NIK (digit 7–12: " + bersih.substring(6, 12)
                    + ") bukan tanggal yang sah.");
        }
        return Optional.empty();
    }

    /** Digit 1–6. */
    public String kodeWilayah() {
        return nilai.substring(0, 6);
    }

    /** Dari digit 7–12 (DDMMYY); DD dikurangi 40 jika lebih dari 40. */
    public LocalDate tanggalLahirTersirat() {
        return tanggalDari(nilai);
    }

    private static LocalDate tanggalDari(String nik) {
        int hari = Integer.parseInt(nik.substring(6, 8));
        if (hari > TAMBAHAN_PEREMPUAN) {
            hari -= TAMBAHAN_PEREMPUAN;
        }
        int bulan = Integer.parseInt(nik.substring(8, 10));
        int yy = Integer.parseInt(nik.substring(10, 12));
        int tahun = yy <= BATAS_ABAD_2000 ? 2000 + yy : 1900 + yy;
        return LocalDate.of(tahun, bulan, hari);
    }

    /** PEREMPUAN jika digit hari (7–8) lebih dari 40. */
    public JenisKelamin jenisKelaminTersirat() {
        return hariMentah() > TAMBAHAN_PEREMPUAN ? JenisKelamin.PEREMPUAN : JenisKelamin.LAKI_LAKI;
    }

    public String getNilai() {
        return nilai;
    }

    private int hariMentah() {
        return Integer.parseInt(nilai.substring(6, 8));
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        return o instanceof Nik lain && nilai.equals(lain.nilai);
    }

    @Override
    public int hashCode() {
        return nilai.hashCode();
    }

    @Override
    public String toString() {
        return nilai;
    }
}
