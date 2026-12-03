package id.syirkahfund.ui;

import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pengajuan.Akad;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.pengguna.Peran;
import id.syirkahfund.ui.komponen.AppBar;
import id.syirkahfund.ui.komponen.Tampilan;
import id.syirkahfund.ui.komponen.ValidationPanel;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.Optional;

/**
 * Layar Akad &amp; Pencairan (naskah demo 1.9–1.10). Nasabah menandatangani akad miliknya; Admin menandatangani
 * atas nama bank lalu mencairkan. Hanya tombol untuk langkah berikutnya yang ditampilkan.
 * Controller tipis: hanya memanggil {@code AkadService}.
 */
public class AkadPencairanController implements LayarController, PilihItem {

    private static final int TINGGI_BARIS = 44;

    @FXML private AppBar appBar;
    @FXML private Label judulLabel;
    @FXML private Label petunjukLabel;
    @FXML private ValidationPanel validationPanel;

    @FXML private TableView<Pengajuan> pengajuanTable;
    @FXML private TableColumn<Pengajuan, String> colNasabah;
    @FXML private TableColumn<Pengajuan, String> colAkad;
    @FXML private TableColumn<Pengajuan, String> colPlafon;
    @FXML private TableColumn<Pengajuan, String> colStatus;

    @FXML private VBox detailCard;
    @FXML private Label akadJudulLabel;
    @FXML private Label nomorAkadLabel;
    @FXML private Label plafonLabel;
    @FXML private Label nisbahLabel;
    @FXML private Label ttdNasabahBadge;
    @FXML private Label ttdBankBadge;
    @FXML private Label langkahLabel;
    @FXML private Button tandaTanganButton;
    @FXML private Button cairkanButton;

    private AppServices services;
    private Pengguna penggunaAktif;

    @FXML
    private void initialize() {
        colNasabah.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNasabah().getNama() + " · " + c.getValue().getUsaha().getNama()));
        colAkad.setCellValueFactory(c -> new SimpleStringProperty(Tampilan.rapi(c.getValue().getJenisAkad())));
        colPlafon.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPlafonDiminta().format()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(Tampilan.status(c.getValue().getStatus().name())));
        colPlafon.getStyleClass().add("table-column-right");

        pengajuanTable.setFixedCellSize(TINGGI_BARIS);
        pengajuanTable.prefHeightProperty().bind(Bindings.max(2, Bindings.size(pengajuanTable.getItems()))
                .multiply(TINGGI_BARIS).add(52));
        pengajuanTable.minHeightProperty().bind(pengajuanTable.prefHeightProperty());
        pengajuanTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, lama, baru) -> renderAkad(baru));
    }

    @Override
    public void aturKonteks(SceneManager sceneManager, AppServices services) {
        this.services = services;
        this.penggunaAktif = services.authService().getPenggunaAktif();
        if (penggunaAktif == null) {
            sceneManager.tampilkan("login.fxml");
            return;
        }
        appBar.pasang(sceneManager, services);

        boolean admin = penggunaAktif.getPeran() == Peran.ADMIN;
        judulLabel.setText(admin ? "Akad dan pencairan" : "Akad");
        petunjukLabel.setText(admin
                ? "Akad sah setelah nasabah dan bank menandatangani. Setelah sah, cairkan dana agar pembiayaan aktif."
                : "Periksa isi akad lalu tanda tangani. Dana dicairkan bank setelah bank ikut menandatangani.");
        muatDaftar(null);
    }

    @Override
    public void pilih(String id) {
        pengajuanTable.getItems().stream().filter(p -> p.getId().equals(id)).findFirst()
                .ifPresent(p -> pengajuanTable.getSelectionModel().select(p));
    }

    private void muatDaftar(String idTerpilih) {
        try {
            List<Pengajuan> daftar = services.akadService().pengajuanSiapAkad();
            pengajuanTable.setItems(FXCollections.observableArrayList(daftar));
            Pengajuan pilih = daftar.stream().filter(p -> p.getId().equals(idTerpilih)).findFirst()
                    .orElse(daftar.isEmpty() ? null : daftar.get(0));
            if (pilih != null) {
                pengajuanTable.getSelectionModel().select(pilih);
            }
            renderAkad(pilih);
        } catch (DomainException e) {
            validationPanel.tampilkanException(e);
        }
    }

    private void renderAkad(Pengajuan p) {
        detailCard.setVisible(p != null);
        detailCard.setManaged(p != null);
        if (p == null) {
            return;
        }
        akadJudulLabel.setText("Akad " + Tampilan.rapi(p.getJenisAkad()) + " · " + p.getNasabah().getNama());
        Optional<Akad> akad = services.akadService().akadUntuk(p.getId());

        boolean ttdNasabah = akad.map(Akad::isTtdNasabah).orElse(false);
        boolean ttdBank = akad.map(Akad::isTtdBank).orElse(false);
        boolean sah = akad.map(Akad::isSah).orElse(false);

        if (akad.isPresent()) {
            Akad a = akad.get();
            nomorAkadLabel.setText(a.getNomor());
            plafonLabel.setText(a.getPlafon().format() + " · " + a.getTenorBulan() + " bln");
            nisbahLabel.setText(a.getNisbah() + " · " + Tampilan.rapi(a.getMetode()).toLowerCase());
        } else {
            nomorAkadLabel.setText("Dibuat saat tanda tangan pertama");
            plafonLabel.setText(p.getPlafonDiminta().format() + " · " + p.getTenorBulan() + " bln");
            nisbahLabel.setText("Sesuai keputusan komite");
        }
        aturTtd(ttdNasabahBadge, "Nasabah", ttdNasabah);
        aturTtd(ttdBankBadge, "Bank", ttdBank);

        boolean admin = penggunaAktif.getPeran() == Peran.ADMIN;
        boolean bisaTtd = admin ? !ttdBank : !ttdNasabah;
        boolean bisaCair = admin && sah;
        tampil(tandaTanganButton, bisaTtd);
        tampil(cairkanButton, bisaCair);
        tandaTanganButton.setText(admin ? "Tanda tangani atas nama bank" : "Tanda tangani akad");

        if (sah) {
            String tanggal = akad.get().getTanggalTtd().toString();
            langkahLabel.setText(admin ? "Akad sah sejak " + tanggal + ". Langkah berikutnya: cairkan dana."
                    : "Akad sah sejak " + tanggal + ". Dana akan dicairkan oleh bank.");
        } else if (!bisaTtd) {
            langkahLabel.setText("Tanda tangan Anda tersimpan. Menunggu tanda tangan "
                    + (admin ? "nasabah." : "bank."));
        } else {
            langkahLabel.setText("");
        }
    }

    private static void aturTtd(Label badge, String pihak, boolean sudah) {
        badge.setText(pihak + (sudah ? " · sudah" : " · belum"));
        badge.getStyleClass().setAll("label", "badge", sudah ? "badge-success" : "badge-neutral");
    }

    private static void tampil(Button tombol, boolean tampil) {
        tombol.setVisible(tampil);
        tombol.setManaged(tampil);
    }

    @FXML
    private void handleTandaTangan() {
        Pengajuan p = pengajuanTable.getSelectionModel().getSelectedItem();
        if (p == null) {
            return;
        }
        validationPanel.bersihkan();
        try {
            Akad akad = services.akadService().buatAkad(p.getId());
            services.akadService().tandaTangan(akad.getNomor(), penggunaAktif);
            String pihak = penggunaAktif instanceof Nasabah ? "Nasabah" : "Bank";
            validationPanel.tampilkanSukses("Akad ditandatangani",
                    pihak + " menandatangani akad " + akad.getNomor() + "."
                            + (akad.isSah() ? " Akad sah dan siap dicairkan."
                            : " Menunggu tanda tangan " + (akad.isTtdNasabah() ? "bank." : "nasabah.")));
            muatDaftar(p.getId());
        } catch (DomainException e) {
            validationPanel.tampilkanException(e);
        }
    }

    @FXML
    private void handleCairkan() {
        Pengajuan p = pengajuanTable.getSelectionModel().getSelectedItem();
        if (p == null) {
            return;
        }
        validationPanel.bersihkan();
        Optional<Akad> akad = services.akadService().akadUntuk(p.getId());
        if (akad.isEmpty()) {
            validationPanel.tampilkanError("VR-39", "Akad belum ditandatangani nasabah dan bank.");
            return;
        }
        try {
            Pembiayaan pembiayaan = services.akadService().cairkan(akad.get().getNomor());
            validationPanel.tampilkanSukses("Dana dicairkan",
                    "Pembiayaan " + Tampilan.rapi(pembiayaan.getJenisAkad()) + " untuk " + p.getNasabah().getNama()
                            + " sekarang aktif: modal bank " + pembiayaan.getModalBank().format() + ", "
                            + pembiayaan.getJadwal().size() + " kali setoran, angsuran pokok "
                            + pembiayaan.angsuranPokokBulanan().format() + " per bulan.");
            muatDaftar(null);
        } catch (DomainException e) {
            validationPanel.tampilkanException(e);
        }
    }
}
