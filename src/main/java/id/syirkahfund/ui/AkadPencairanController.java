package id.syirkahfund.ui;

import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pengajuan.Akad;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.pengguna.Peran;
import id.syirkahfund.ui.komponen.ValidationPanel;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;
import java.util.Optional;

/**
 * Layar Akad &amp; Pencairan (naskah demo 1.9–1.10). Nasabah menandatangani akad miliknya; Admin menandatangani
 * atas nama bank lalu mencairkan. Controller tipis: hanya memanggil {@code AkadService}.
 */
public class AkadPencairanController implements LayarController {

    @FXML private Label userNameLabel;
    @FXML private Label petunjukLabel;
    @FXML private ValidationPanel validationPanel;

    @FXML private TableView<Pengajuan> pengajuanTable;
    @FXML private TableColumn<Pengajuan, String> colNasabah;
    @FXML private TableColumn<Pengajuan, String> colAkad;
    @FXML private TableColumn<Pengajuan, String> colPlafon;
    @FXML private TableColumn<Pengajuan, String> colTenor;
    @FXML private TableColumn<Pengajuan, String> colStatus;

    @FXML private Label akadJudulLabel;
    @FXML private Label nomorAkadLabel;
    @FXML private Label nisbahLabel;
    @FXML private Label ttdLabel;
    @FXML private Button tandaTanganButton;
    @FXML private Button cairkanButton;

    private SceneManager sceneManager;
    private AppServices services;
    private Pengguna penggunaAktif;

    @FXML
    private void initialize() {
        colNasabah.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNasabah().getNama() + " — " + c.getValue().getUsaha().getNama()));
        colAkad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJenisAkad().name()));
        colPlafon.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPlafonDiminta().format()));
        colTenor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTenorBulan() + " bln"));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));
        pengajuanTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, lama, baru) -> renderAkad(baru));
    }

    @Override
    public void aturKonteks(SceneManager sceneManager, AppServices services) {
        this.sceneManager = sceneManager;
        this.services = services;
        this.penggunaAktif = services.authService().getPenggunaAktif();
        if (penggunaAktif == null) {
            sceneManager.tampilkan("login.fxml");
            return;
        }
        userNameLabel.setText(penggunaAktif.getNama());

        boolean admin = penggunaAktif.getPeran() == Peran.ADMIN;
        tandaTanganButton.setText(admin ? "Tanda Tangan Bank" : "Tanda Tangan Nasabah");
        cairkanButton.setVisible(admin);
        cairkanButton.setManaged(admin);
        petunjukLabel.setText(admin
                ? "Tanda tangani akad atas nama bank setelah nasabah menandatangani, lalu cairkan dana menjadi pembiayaan AKTIF."
                : "Periksa isi akad lalu tanda tangani. Dana dicairkan admin bank setelah bank ikut menandatangani.");
        muatDaftar();
    }

    private void muatDaftar() {
        try {
            List<Pengajuan> daftar = services.akadService().pengajuanSiapAkad();
            pengajuanTable.setItems(FXCollections.observableArrayList(daftar));
            if (!daftar.isEmpty()) {
                pengajuanTable.getSelectionModel().selectFirst();
            } else {
                renderAkad(null);
            }
        } catch (DomainException e) {
            validationPanel.tampilkanException(e);
        }
    }

    private void renderAkad(Pengajuan p) {
        boolean ada = p != null;
        tandaTanganButton.setDisable(!ada);
        cairkanButton.setDisable(!ada);
        if (!ada) {
            akadJudulLabel.setText("Detail Akad");
            nomorAkadLabel.setText("-");
            nisbahLabel.setText("-");
            ttdLabel.setText("-");
            return;
        }
        akadJudulLabel.setText("Akad " + p.getJenisAkad().name() + " — " + p.getNasabah().getNama());
        Optional<Akad> akad = services.akadService().akadUntuk(p.getId());
        if (akad.isEmpty()) {
            nomorAkadLabel.setText("Belum dibuat (dibuat otomatis saat tanda tangan pertama)");
            nisbahLabel.setText("-");
            ttdLabel.setText("Nasabah: belum • Bank: belum");
            return;
        }
        Akad a = akad.get();
        nomorAkadLabel.setText(a.getNomor());
        nisbahLabel.setText("Bank:Nasabah " + a.getNisbah() + " • " + a.getMetode().name()
                + " • Plafon " + a.getPlafon().format() + " / " + a.getTenorBulan() + " bln");
        ttdLabel.setText("Nasabah: " + (a.isTtdNasabah() ? "sudah" : "belum")
                + " • Bank: " + (a.isTtdBank() ? "sudah" : "belum")
                + (a.isSah() ? " • SAH (" + a.getTanggalTtd() + ")" : ""));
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
            validationPanel.tampilkanInfo("Akad Ditandatangani",
                    pihak + " menandatangani akad " + akad.getNomor() + "."
                            + (akad.isSah() ? " Akad SAH dan siap dicairkan admin."
                            : " Menunggu tanda tangan " + (akad.isTtdNasabah() ? "bank." : "nasabah.")));
            pengajuanTable.refresh();
            renderAkad(p);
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
            validationPanel.tampilkanError("VR-39", "Akad belum dibuat dan ditandatangani nasabah dan bank.");
            return;
        }
        try {
            Pembiayaan pembiayaan = services.akadService().cairkan(akad.get().getNomor());
            validationPanel.tampilkanInfo("Dana Dicairkan",
                    "Pembiayaan " + pembiayaan.getJenisAkad().name() + " " + pembiayaan.getStatus().name()
                            + ": modal bank " + pembiayaan.getModalBank().format() + ", jadwal "
                            + pembiayaan.getJadwal().size() + " bulan, angsuran pokok "
                            + pembiayaan.angsuranPokokBulanan().format() + "/bulan.");
            muatDaftar();
        } catch (DomainException e) {
            validationPanel.tampilkanException(e);
        }
    }

    @FXML
    private void handleKembali() {
        sceneManager.tampilkan("dashboard.fxml");
    }
}
