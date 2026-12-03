package id.syirkahfund.ui.komponen;

import id.syirkahfund.domain.pengguna.AnggotaKomite;
import id.syirkahfund.domain.pengguna.JabatanKomite;
import id.syirkahfund.domain.pengguna.Pengguna;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Locale;

/**
 * Helper tampilan: mengubah nama enum dan status menjadi teks yang ramah pengguna, memberi kelas warna
 * status, dan membuat indikator progres 5 tahap. Murni presentasi, tanpa aturan bisnis.
 */
public final class Tampilan {

    /** Lima tahap alur pembiayaan, dipakai indikator progres per baris. */
    public static final List<String> TAHAP = List.of(
            "Pengajuan", "Analisis AO", "Keputusan komite", "Akad & pencairan", "Berjalan");

    private Tampilan() {
    }

    /** {@code PERALATAN_USAHA} → {@code Peralatan usaha}. */
    public static String rapi(Enum<?> nilai) {
        return nilai == null ? "-" : rapi(nilai.name());
    }

    /** {@code PERALATAN_USAHA} → {@code Peralatan usaha}. */
    public static String rapi(String namaEnum) {
        if (namaEnum == null || namaEnum.isBlank()) {
            return "-";
        }
        String teks = namaEnum.replace('_', ' ').toLowerCase(Locale.ROOT);
        return Character.toUpperCase(teks.charAt(0)) + teks.substring(1);
    }

    /** Converter ComboBox agar pilihan enum tampil sebagai teks rapi. */
    public static <E extends Enum<E>> StringConverter<E> konverterEnum() {
        return new StringConverter<>() {
            @Override
            public String toString(E e) {
                return e == null ? "" : rapi(e);
            }

            @Override
            public E fromString(String s) {
                return null;
            }
        };
    }

    /** Memasang converter enum ke ComboBox. */
    public static <E extends Enum<E>> void pasangKonverter(ComboBox<E> combo) {
        combo.setConverter(konverterEnum());
    }

    /** Label status untuk pengguna, mis. {@code DIANALISIS} → {@code Menunggu komite}. */
    public static String status(String status) {
        if (status == null) {
            return "-";
        }
        return switch (status) {
            case "DRAFT" -> "Draft";
            case "DIAJUKAN" -> "Menunggu verifikasi";
            case "DIVERIFIKASI" -> "Menunggu analisis";
            case "DIANALISIS" -> "Menunggu komite";
            case "DISETUJUI" -> "Disetujui";
            case "AKAD_DITANDATANGANI" -> "Akad sah";
            case "DITOLAK" -> "Ditolak";
            case "DIBATALKAN" -> "Dibatalkan";
            case "AKTIF" -> "Aktif";
            case "BERMASALAH" -> "Menunggak";
            case "LUNAS" -> "Lunas";
            case "MACET" -> "Macet";
            default -> rapi(status);
        };
    }

    /** Kelas CSS warna status. */
    public static String kelasStatus(String status) {
        if (status == null) {
            return "badge-neutral";
        }
        return switch (status) {
            case "DISETUJUI", "AKAD_DITANDATANGANI", "AKTIF", "LUNAS" -> "badge-success";
            case "DIAJUKAN", "DIVERIFIKASI", "DIANALISIS" -> "badge-info";
            case "BERMASALAH" -> "badge-warning";
            case "DITOLAK", "DIBATALKAN", "MACET" -> "badge-error";
            default -> "badge-neutral";
        };
    }

    /** Pill status siap pakai. */
    public static Label badgeStatus(String status) {
        Label badge = new Label(status(status));
        badge.getStyleClass().addAll("badge", kelasStatus(status));
        badge.setMinWidth(Region.USE_PREF_SIZE);
        return badge;
    }

    /** Mengatur ulang teks dan warna label badge yang sudah ada. */
    public static void aturBadge(Label badge, String status) {
        badge.setText(status(status));
        badge.getStyleClass().setAll("label", "badge", kelasStatus(status));
    }

    /** Indeks tahap 0–4 dari status pengajuan/pembiayaan. */
    public static int tahap(String status) {
        if (status == null) {
            return 0;
        }
        return switch (status) {
            case "DIAJUKAN", "DIVERIFIKASI" -> 1;
            case "DIANALISIS" -> 2;
            case "DISETUJUI", "AKAD_DITANDATANGANI" -> 3;
            case "AKTIF", "BERMASALAH", "LUNAS", "MACET" -> 4;
            default -> 0;
        };
    }

    /** Indikator progres: 5 segmen, segmen sampai tahap aktif terisi hijau. */
    public static HBox progres(int tahapAktif) {
        HBox box = new HBox(4);
        for (int i = 0; i < TAHAP.size(); i++) {
            Region seg = new Region();
            seg.getStyleClass().add("progress-seg");
            if (i <= tahapAktif) {
                seg.getStyleClass().add("progress-seg-done");
            }
            box.getChildren().add(seg);
        }
        return box;
    }

    /** Nama peran untuk ditampilkan di app bar. */
    public static String peran(Pengguna pengguna) {
        if (pengguna == null) {
            return "";
        }
        if (pengguna instanceof AnggotaKomite komite && komite.getJabatan() == JabatanKomite.KEPALA_CABANG) {
            return "Kepala Cabang";
        }
        return switch (pengguna.getPeran()) {
            case NASABAH -> "Nasabah";
            case ACCOUNT_OFFICER -> "Account Officer";
            case KOMITE -> "Anggota Komite";
            case ADMIN -> "Admin Bank";
        };
    }
}
