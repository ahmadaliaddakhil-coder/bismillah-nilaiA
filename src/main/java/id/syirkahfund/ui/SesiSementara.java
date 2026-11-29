package id.syirkahfund.ui;

import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.pengguna.Peran;

import java.util.List;

/**
 * Penyimpan sesi UI (pengguna aktif) dan baris ringkasan tabel. Data dummy hanya dipakai sebagai fallback
 * lama di layar AO/Komite; login memakai {@code AuthService} asli dengan akun dari {@code DataDemo}.
 */
public final class SesiSementara {

    private static Pengguna penggunaAktif;

    private SesiSementara() {
    }

    public static void setPenggunaAktif(Pengguna pengguna) {
        penggunaAktif = pengguna;
    }

    public static Pengguna getPenggunaAktif() {
        return penggunaAktif;
    }

    public static void logout() {
        penggunaAktif = null;
    }

    /** Data ringkas untuk tabel dan kartu Bento dashboard sebelum service antrean/repo diimplementasi. */
    public record BarisRingkasanPembiayaan(
            String kode,
            String namaNasabahUsaha,
            String jenisAkad,
            String plafonFormatted,
            String tenor,
            String status,
            String infoNisbah,
            String porsiModalAtauSisaPokok,
            String rincianModal,
            String infoBagiHasilAtauJatuhTempo,
            String jadwalLaporan,
            String catatan
    ) {
    }

    public static List<BarisRingkasanPembiayaan> dataDummyUntukPeran(Peran peran) {
        return switch (peran) {
            case NASABAH -> List.of(
                    new BarisRingkasanPembiayaan(
                            "PGJ-2026-001",
                            "Siti Aminah — Dapur Bu Siti",
                            "MUSYARAKAH",
                            "Rp60.000.000",
                            "24 bln",
                            "DRAFT",
                            "Revenue Sharing • Nisbah Bank 3% : Nasabah 97%",
                            "Rp20.000.000",
                            "Modal Sendiri 25% • Bank Rp60.000.000 (75%)",
                            "Menunggu Pengajuan",
                            "Laporan usaha bulanan aktif setelah pencairan",
                            "Modal sendiri Rp20.000.000 (25%), jaminan BPKB Mobil (taksasi Rp90.000.000)."
                    )
            );
            case ACCOUNT_OFFICER -> List.of(
                    new BarisRingkasanPembiayaan(
                            "PGJ-2026-001",
                            "Siti Aminah — Dapur Bu Siti",
                            "MUSYARAKAH",
                            "Rp60.000.000",
                            "24 bln",
                            "DIAJUKAN",
                            "Revenue Sharing • Nisbah Usulan Bank 3%",
                            "Rp20.000.000",
                            "Porsi Nasabah 25% • Porsi Bank Rp60.000.000",
                            "Tahap Verifikasi",
                            "Periksa kelengkapan usaha, NPWP, dan skor 5C",
                            "Menunggu verifikasi dokumen & analisis kelayakan 5C oleh Account Officer."
                    ),
                    new BarisRingkasanPembiayaan(
                            "PGJ-2026-002",
                            "Hendra Wijaya — Konveksi Jaya",
                            "MUDHARABAH",
                            "Rp40.000.000",
                            "18 bln",
                            "DIVERIFIKASI",
                            "Profit-Loss Sharing • Nisbah Bank 35% : Nasabah 65%",
                            "Rp0 (100% Bank)",
                            "Akad Mudharabah • Modal penuh dari bank",
                            "Siap Analisis 5C",
                            "Hitung rasio angsuran dan coverage jaminan",
                            "Dokumen terverifikasi. Siap dianalisis rasio angsuran dan coverage jaminan."
                    )
            );
            case KOMITE -> List.of(
                    new BarisRingkasanPembiayaan(
                            "PGJ-2026-001",
                            "Siti Aminah — Dapur Bu Siti",
                            "MUSYARAKAH",
                            "Rp60.000.000",
                            "24 bln",
                            "DIANALISIS",
                            "Revenue Sharing • Nisbah Bank 3% : Nasabah 97%",
                            "Rp20.000.000",
                            "Porsi Nasabah 25% • Coverage Jaminan 90%",
                            "Butuh 1 Komite",
                            "Plafon ≤ Rp100 jt (Matriks Wewenang)",
                            "Skor 5C: 19/25. Warning VR-24 (40,5%) & VR-25 (90%) sudah dijustifikasi AO."
                    )
            );
            case ADMIN -> List.of(
                    new BarisRingkasanPembiayaan(
                            "PGJ-2026-001",
                            "Siti Aminah — Dapur Bu Siti",
                            "MUSYARAKAH",
                            "Rp60.000.000",
                            "24 bln",
                            "DISETUJUI",
                            "Revenue Sharing • Nisbah Bank 3% : Nasabah 97%",
                            "Rp60.000.000",
                            "Modal Bank Rp60 jt • Modal Nasabah Rp20 jt",
                            "Siap Tanda Tangan Akad",
                            "Lanjutkan pembuatan akad dan pencairan dana",
                            "Disetujui Komite. Siap pembuatan akad dan pencairan pembiayaan."
                    ),
                    new BarisRingkasanPembiayaan(
                            "PMB-2026-001",
                            "Rahmat Hidayat — Toko Berkah",
                            "MUDHARABAH",
                            "Rp25.000.000",
                            "12 bln",
                            "AKTIF",
                            "Revenue Sharing • Nisbah Bank 8% : Nasabah 92%",
                            "Rp18.750.000",
                            "Sisa Pokok berjalan dari Rp25.000.000",
                            "Rp2.683.333",
                            "Batas laporan tgl 10 bulan berikutnya (Kol 1)",
                            "Kolektibilitas Kol 1 (Lancar). Setoran bulan ke-3 tepat waktu."
                    )
            );
        };
    }
}
