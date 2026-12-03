package id.syirkahfund.ui.komponen;

import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.common.ValidasiGagalException;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * Panel hasil validasi L1–L6 dan pesan domain, tampil langsung di layar (tanpa popup).
 * Setiap temuan diberi judul dalam bahasa sehari-hari; kode aturan (mis. VR-24) tetap ditampilkan kecil
 * sebagai rujukan. Item {@code WARNING} dapat diberi kolom justifikasi AO.
 */
public class ValidationPanel extends VBox {

    private static final int PANJANG_MIN_JUSTIFIKASI = 20;

    private BiConsumer<Pelanggaran, String> onJustifikasi;

    public ValidationPanel() {
        getStyleClass().add("validation-panel");
        bersihkan();
    }

    /** Mendaftarkan callback saat pengguna menyimpan justifikasi pada item {@code WARNING}. */
    public void setOnJustifikasi(BiConsumer<Pelanggaran, String> onJustifikasi) {
        this.onJustifikasi = onJustifikasi;
    }

    /** Menghapus seluruh pesan dan menyembunyikan panel. */
    public void bersihkan() {
        getChildren().clear();
        setVisible(false);
        setManaged(false);
    }

    /** Menampilkan seluruh pelanggaran dari {@link HasilValidasi}. */
    public void tampilkanHasil(HasilValidasi hasil) {
        if (hasil == null || hasil.semua().isEmpty()) {
            bersihkan();
            return;
        }
        tampilkanDaftarPelanggaran(hasil.semua());
    }

    /** Menampilkan contoh {@link HasilValidasi} dengan 3 tingkat keparahan (ERROR, WARNING, ESKALASI). */
    public void tampilkanContohTigaKeparahan() {
        tampilkanHasil(contohTigaKeparahan());
    }

    /** Membuat contoh {@link HasilValidasi} domain dengan 3 keparahan untuk pratinjau/demo. */
    public static HasilValidasi contohTigaKeparahan() {
        return new HasilValidasi(List.of(
                new Pelanggaran("VR-27", LevelValidasi.L3_KELAYAKAN, TingkatKeparahan.ERROR, "npwp",
                        "NPWP wajib diisi untuk plafon di atas Rp50.000.000 (plafon diminta Rp60.000.000)."),
                new Pelanggaran("VR-24", LevelValidasi.L3_KELAYAKAN, TingkatKeparahan.WARNING, "rasioAngsuran",
                        "Rasio angsuran 40,5% di atas batas normal 40%; wajib justifikasi AO."),
                new Pelanggaran("VR-35", LevelValidasi.L4_SYARIAH, TingkatKeparahan.ESKALASI, "nisbahBank",
                        "Nisbah bank 25% di luar rentang kebijakan 2%–20%; memerlukan eskalasi Kepala Cabang.")
        ));
    }

    /** Menampilkan daftar pelanggaran, diurutkan apa adanya dari pipeline. */
    public void tampilkanDaftarPelanggaran(List<Pelanggaran> daftar) {
        getChildren().clear();
        if (daftar == null || daftar.isEmpty()) {
            bersihkan();
            return;
        }

        if (daftar.size() > 1) {
            Label header = new Label(daftar.size() + " hal perlu diperhatikan");
            header.getStyleClass().add("section-title");
            getChildren().add(header);
        }
        for (Pelanggaran p : daftar) {
            getChildren().add(buatKartuPelanggaran(p));
        }
        tampilkanPanel();
    }

    /** Menampilkan exception domain; bila {@link ValidasiGagalException}, merender rinciannya. */
    public void tampilkanException(DomainException ex) {
        if (ex instanceof ValidasiGagalException vge) {
            tampilkanHasil(vge.getHasil());
            return;
        }
        tampilkanError("VALIDASI", ex.getMessage());
    }

    /** Menampilkan satu pesan error input atau aturan bisnis. */
    public void tampilkanError(String kode, String pesan) {
        String rujukan = kode != null && kode.matches("VR-\\d+") ? kode : null;
        tampilkanSatu("Belum bisa diproses", rujukan, pesan, "validation-item-error");
    }

    /** Menampilkan pesan informasi. */
    public void tampilkanInfo(String judul, String pesan) {
        tampilkanSatu(judul, null, pesan, "validation-item-info");
    }

    /** Menampilkan konfirmasi bahwa aksi berhasil. */
    public void tampilkanSukses(String judul, String pesan) {
        tampilkanSatu(judul, null, pesan, "validation-item-sukses");
    }

    private void tampilkanSatu(String judul, String kode, String pesan, String kelas) {
        getChildren().setAll(buatItem(judul, kode, pesan, kelas));
        tampilkanPanel();
    }

    private VBox buatKartuPelanggaran(Pelanggaran p) {
        String kelas = switch (p.getKeparahan()) {
            case ERROR -> "validation-item-error";
            case WARNING -> "validation-item-warning";
            case ESKALASI -> "validation-item-eskalasi";
        };
        String judul = switch (p.getKeparahan()) {
            case ERROR -> "Perlu diperbaiki";
            case WARNING -> onJustifikasi != null ? "Perlu justifikasi AO" : "Peringatan";
            case ESKALASI -> "Perlu persetujuan Kepala Cabang";
        };
        String kode = p.getKodeAturan() + " · " + namaLevel(p.getLevel());

        VBox item = buatItem(judul, kode, p.getPesan(), kelas);

        if (p.getKeparahan() == TingkatKeparahan.WARNING) {
            boolean ada = p.getJustifikasi() != null && !p.getJustifikasi().isBlank();
            if (onJustifikasi != null) {
                tambahkanPanelJustifikasi(item, p);
            } else if (ada) {
                Label tersimpan = new Label("Justifikasi AO: " + p.getJustifikasi());
                tersimpan.getStyleClass().add("helper-text");
                tersimpan.setWrapText(true);
                item.getChildren().add(tersimpan);
            }
        }
        return item;
    }

    private void tambahkanPanelJustifikasi(VBox item, Pelanggaran p) {
        boolean sudah = p.getJustifikasi() != null && !p.getJustifikasi().isBlank();
        Label status = new Label(sudah
                ? "Tersimpan: " + p.getJustifikasi()
                : "Tulis alasan mitigasi minimal " + PANJANG_MIN_JUSTIFIKASI + " karakter sebelum dikirim ke komite.");
        status.getStyleClass().add("helper-text");
        status.setWrapText(true);

        TextField input = new TextField(sudah ? p.getJustifikasi() : "");
        input.setPromptText("Alasan mitigasi risiko");
        HBox.setHgrow(input, Priority.ALWAYS);

        Button simpan = new Button("Simpan");
        simpan.getStyleClass().add("btn-secondary");
        simpan.setOnAction(e -> {
            input.getStyleClass().remove("field-error");
            String teks = input.getText() == null ? "" : input.getText().trim();
            if (teks.length() < PANJANG_MIN_JUSTIFIKASI) {
                input.getStyleClass().add("field-error");
                status.setText("Terlalu singkat (" + teks.length() + "/" + PANJANG_MIN_JUSTIFIKASI + " karakter).");
                return;
            }
            if (onJustifikasi != null) {
                onJustifikasi.accept(p, teks);
            }
            status.setText("Tersimpan: " + teks);
        });

        HBox baris = new HBox(10, input, simpan);
        baris.setAlignment(Pos.CENTER_LEFT);
        item.getChildren().addAll(baris, status);
    }

    private VBox buatItem(String judul, String kode, String pesan, String kelas) {
        Label lblJudul = new Label(judul);
        lblJudul.getStyleClass().add("validation-title");

        HBox kepala = new HBox(10, lblJudul);
        kepala.setAlignment(Pos.CENTER_LEFT);
        if (kode != null) {
            Region spasi = new Region();
            HBox.setHgrow(spasi, Priority.ALWAYS);
            Label lblKode = new Label(kode);
            lblKode.getStyleClass().add("validation-code");
            kepala.getChildren().addAll(spasi, lblKode);
        }

        Label lblPesan = new Label(pesan);
        lblPesan.getStyleClass().add("validation-message");
        lblPesan.setWrapText(true);

        VBox box = new VBox(kepala, lblPesan);
        box.getStyleClass().addAll("validation-item", kelas);
        return box;
    }

    private static String namaLevel(LevelValidasi level) {
        String nama = level.name();
        int pemisah = nama.indexOf('_');
        return Tampilan.rapi(pemisah >= 0 ? nama.substring(pemisah + 1) : nama);
    }

    private void tampilkanPanel() {
        setVisible(true);
        setManaged(true);
    }
}
