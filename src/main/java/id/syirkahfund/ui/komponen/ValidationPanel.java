package id.syirkahfund.ui.komponen;

import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.common.ValidasiGagalException;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Komponen panel validasi terstruktur untuk menampilkan hasil validasi L1-L6
 * atau pesan kesalahan domain secara langsung di dalam layar tanpa popup Alert generik.
 */
public class ValidationPanel extends VBox {

    public ValidationPanel() {
        getStyleClass().add("validation-panel");
        bersihkan();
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
            String infoJustifikasi = p.getJustifikasi() != null && !p.getJustifikasi().isBlank()
                    ? "Justifikasi AO: " + p.getJustifikasi()
                    : "Wajib justifikasi AO minimal 20 karakter sebelum dikirim ke komite.";
            Label lblJustifikasi = new Label(infoJustifikasi);
            lblJustifikasi.getStyleClass().add("helper-text");
            lblJustifikasi.setWrapText(true);
            item.getChildren().add(lblJustifikasi);
        }
        return item;
    }

    private VBox buatItem(String judul, String pesan, String styleClass) {
        VBox box = new VBox(3);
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
