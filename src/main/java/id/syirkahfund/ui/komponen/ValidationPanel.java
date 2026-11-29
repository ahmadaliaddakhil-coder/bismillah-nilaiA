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
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.function.BiConsumer;

/**
 * Komponen panel validasi terstruktur untuk menampilkan hasil validasi L1-L6
 * atau pesan kesalahan domain secara langsung di dalam layar tanpa popup Alert generik.
 * Menyediakan kolom input justifikasi langsung untuk pelanggaran bertingkat {@code WARNING}.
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
                new Pelanggaran(
                        "VR-27",
                        LevelValidasi.L3_KELAYAKAN,
                        TingkatKeparahan.ERROR,
                        "npwp",
                        "NPWP wajib diisi untuk plafon di atas Rp50.000.000 (plafon diminta Rp60.000.000)."
                ),
                new Pelanggaran(
                        "VR-24",
                        LevelValidasi.L3_KELAYAKAN,
                        TingkatKeparahan.WARNING,
                        "rasioAngsuran",
                        "Rasio angsuran 40,5% di atas batas normal 40%; wajib justifikasi AO."
                ),
                new Pelanggaran(
                        "VR-35",
                        LevelValidasi.L4_SYARIAH,
                        TingkatKeparahan.ESKALASI,
                        "nisbahBank",
                        "Nisbah bank 25% di luar rentang kebijakan 2%–20%; memerlukan eskalasi Kepala Cabang."
                )
        ));
    }

    /** Menampilkan daftar pelanggaran terstruktur per tingkat keparahan. */
    public void tampilkanDaftarPelanggaran(List<Pelanggaran> daftar) {
        getChildren().clear();
        if (daftar == null || daftar.isEmpty()) {
            bersihkan();
            return;
        }

        Label header = new Label("Hasil Pemeriksaan Validasi (" + daftar.size() + " temuan)");
        header.getStyleClass().add("section-title");
        getChildren().add(header);

        for (Pelanggaran p : daftar) {
            getChildren().add(buatKartuPelanggaran(p));
        }
        tampilkanPanel();
    }

    /** Menampilkan exception domain secara ramah; bila {@link ValidasiGagalException}, merender rinciannya. */
    public void tampilkanException(DomainException ex) {
        if (ex instanceof ValidasiGagalException vge) {
            tampilkanHasil(vge.getHasil());
            return;
        }
        tampilkanError("VALIDASI", ex.getMessage());
    }

    /** Menampilkan satu pesan error input atau aturan bisnis. */
    public void tampilkanError(String kode, String pesan) {
        getChildren().clear();
        VBox item = buatItem(kode, pesan, "validation-item-error");
        getChildren().add(item);
        tampilkanPanel();
    }

    /** Menampilkan pesan informasi atau konfirmasi aksi yang berhasil. */
    public void tampilkanInfo(String judul, String pesan) {
        getChildren().clear();
        VBox item = buatItem(judul, pesan, "validation-item-eskalasi");
        getChildren().add(item);
        tampilkanPanel();
    }

    private VBox buatKartuPelanggaran(Pelanggaran p) {
        String styleClass = switch (p.getKeparahan()) {
            case ERROR -> "validation-item-error";
            case WARNING -> "validation-item-warning";
            case ESKALASI -> "validation-item-eskalasi";
        };

        String judul = String.format("[%s • %s • %s]%s",
                p.getKodeAturan(),
                p.getLevel().name(),
                p.getKeparahan().name(),
                p.getField() != null && !p.getField().isBlank() ? " Field: " + p.getField() : "");

        VBox item = buatItem(judul, p.getPesan(), styleClass);

        if (p.getKeparahan() == TingkatKeparahan.WARNING) {
            if (onJustifikasi != null) {
                tambahkanPanelJustifikasi(item, p);
            } else if (p.getJustifikasi() != null && !p.getJustifikasi().isBlank()) {
                // Layar tanpa input justifikasi (mis. komite/pemantauan): tampilkan justifikasi yang sudah ada saja.
                Label tersimpan = new Label("Justifikasi AO: " + p.getJustifikasi());
                tersimpan.getStyleClass().add("helper-text");
                tersimpan.setWrapText(true);
                item.getChildren().add(tersimpan);
            }
        }
        return item;
    }

    private void tambahkanPanelJustifikasi(VBox item, Pelanggaran p) {
        boolean sudahDijustifikasi = p.getJustifikasi() != null && !p.getJustifikasi().isBlank();
        Label statusJustifikasi = new Label(sudahDijustifikasi
                ? "Justifikasi AO tersimpan: " + p.getJustifikasi()
                : "Wajib justifikasi AO minimal " + PANJANG_MIN_JUSTIFIKASI + " karakter sebelum dikirim ke komite.");
        statusJustifikasi.getStyleClass().add("helper-text");
        statusJustifikasi.setWrapText(true);
        item.getChildren().add(statusJustifikasi);

        TextField inputJustifikasi = new TextField(sudahDijustifikasi ? p.getJustifikasi() : "");
        inputJustifikasi.setPromptText("Tulis alasan mitigasi risiko (min. 20 karakter)...");
        HBox.setHgrow(inputJustifikasi, Priority.ALWAYS);

        Button btnSimpan = new Button("Simpan Justifikasi");
        btnSimpan.getStyleClass().add("btn-secondary");
        btnSimpan.setOnAction(e -> {
            inputJustifikasi.getStyleClass().remove("field-error");
            String teks = inputJustifikasi.getText() == null ? "" : inputJustifikasi.getText().trim();
            if (teks.length() < PANJANG_MIN_JUSTIFIKASI) {
                inputJustifikasi.getStyleClass().add("field-error");
                statusJustifikasi.setText("Justifikasi terlalu singkat (" + teks.length()
                        + "/" + PANJANG_MIN_JUSTIFIKASI + " karakter).");
                return;
            }
            if (onJustifikasi != null) {
                onJustifikasi.accept(p, teks);
            }
            statusJustifikasi.setText("Justifikasi AO tersimpan: " + teks);
        });

        HBox barisInput = new HBox(8, inputJustifikasi, btnSimpan);
        barisInput.setAlignment(Pos.CENTER_LEFT);
        item.getChildren().add(barisInput);
    }

    private VBox buatItem(String judul, String pesan, String styleClass) {
        VBox box = new VBox(4);
        box.getStyleClass().add(styleClass);

        Label lblJudul = new Label(judul);
        lblJudul.getStyleClass().add("form-label");
        lblJudul.setWrapText(true);

        Label lblPesan = new Label(pesan);
        lblPesan.setWrapText(true);

        box.getChildren().addAll(lblJudul, lblPesan);
        return box;
    }

    private void tampilkanPanel() {
        setVisible(true);
        setManaged(true);
    }
}
