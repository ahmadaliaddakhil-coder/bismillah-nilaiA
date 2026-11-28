package id.syirkahfund.ui;

import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.pengguna.Peran;
import id.syirkahfund.ui.SesiSementara.BarisRingkasanPembiayaan;
import id.syirkahfund.ui.komponen.ValidationPanel;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Dashboard utama berbasis peran (Nasabah, Account Officer, Komite, Admin).
 * Controller tipis: mengambil data dari service (atau fallback {@link SesiSementara} bila service masih TODO)
 * dan merender ke tabel serta {@link ValidationPanel}.
 */
public class DashboardController implements LayarController {

    @FXML
    private Label userNameLabel;

    @FXML
    private Label userRoleBadge;

    @FXML
    private Label pageTitleLabel;

    @FXML
    private Label pageSubtitleLabel;

    @FXML
    private VBox navContainer;

    @FXML
    private ValidationPanel validationPanel;

    @FXML
    private TableView<BarisRingkasanPembiayaan> summaryTable;

    @FXML
    private TableColumn<BarisRingkasanPembiayaan, String> colKode;

    @FXML
    private TableColumn<BarisRingkasanPembiayaan, String> colNasabah;

    @FXML
    private TableColumn<BarisRingkasanPembiayaan, String> colAkad;

    @FXML
    private TableColumn<BarisRingkasanPembiayaan, String> colPlafon;

    @FXML
    private TableColumn<BarisRingkasanPembiayaan, String> colTenor;

    @FXML
    private TableColumn<BarisRingkasanPembiayaan, String> colStatus;

    @FXML
    private Label detailTitleLabel;

    @FXML
    private Label detailInfoLabel;

    private SceneManager sceneManager;
    private AppServices services;
    private Pengguna penggunaAktif;

    @FXML
    private void initialize() {
        colKode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().kode()));
        colNasabah.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().namaNasabahUsaha()));
        colAkad.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().jenisAkad()));
        colPlafon.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().plafonFormatted()));
        colTenor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().tenor()));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().status()));

        colPlafon.getStyleClass().add("table-column-right");
        colStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String status, boolean empty) {
                super.updateItem(status, empty);
                if (empty || status == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    Label badge = new Label(status);
                    badge.getStyleClass().addAll("badge", kelasBadgeStatus(status));
                    setGraphic(badge);
                    setText(null);
                }
            }
        });

        summaryTable.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            tampilkanDetailBaris(baru);
        });
    }

    @Override
    public void aturKonteks(SceneManager sceneManager, AppServices services) {
        this.sceneManager = sceneManager;
        this.services = services;
        this.penggunaAktif = ambilPenggunaAktif();

        if (penggunaAktif == null) {
            sceneManager.tampilkan("login.fxml");
            return;
        }

        renderHeaderPengguna();
        bangunMenuPerPeran(penggunaAktif.getPeran());
        muatDataDashboard();
    }

    private Pengguna ambilPenggunaAktif() {
        try {
            Pengguna p = services.authService().getPenggunaAktif();
            return p != null ? p : SesiSementara.getPenggunaAktif();
        } catch (UnsupportedOperationException e) {
            return SesiSementara.getPenggunaAktif();
        }
    }

    private void renderHeaderPengguna() {
        userNameLabel.setText(penggunaAktif.getNama());
        userRoleBadge.setText(formatPeran(penggunaAktif.getPeran()));

        switch (penggunaAktif.getPeran()) {
            case NASABAH -> {
                pageTitleLabel.setText("Beranda Nasabah");
                pageSubtitleLabel.setText("Pantau status pengajuan modal usaha dan jadwal setoran bagi hasil Anda.");
            }
            case ACCOUNT_OFFICER -> {
                pageTitleLabel.setText("Antrean Kerja Account Officer");
                pageSubtitleLabel.setText("Verifikasi kelengkapan usaha dan lakukan analisis kelayakan 5C sebelum diteruskan ke komite.");
            }
            case KOMITE -> {
                pageTitleLabel.setText("Antrean Keputusan Komite");
                pageSubtitleLabel.setText("Tinjau hasil analisis AO, justifikasi warning, dan putuskan persetujuan sesuai matriks wewenang.");
            }
            case ADMIN -> {
                pageTitleLabel.setText("Operasional & Pencairan Admin");
                pageSubtitleLabel.setText("Kelola penandatanganan akad, pencairan pembiayaan aktif, dan pemantauan kolektibilitas.");
            }
        }
    }

    private void bangunMenuPerPeran(Peran peran) {
        navContainer.getChildren().clear();

        Button btnBeranda = buatTombolNav("Beranda", true, () -> {
            validationPanel.bersihkan();
            muatDataDashboard();
        });
        navContainer.getChildren().add(btnBeranda);

        switch (peran) {
            case NASABAH -> {
                navContainer.getChildren().add(buatTombolNav("Profil & Usaha (Form 1-2)", false,
                        () -> tampilkanInfoForm("TOLERAN-42", "Form Profil Nasabah & Data Usaha akan dibuka pada tahap TOLERAN-42.")));
                navContainer.getChildren().add(buatTombolNav("Ajukan Pembiayaan (Form 3)", false,
                        () -> tampilkanInfoForm("TOLERAN-42", "Form Pengajuan Pembiayaan (Mudharabah/Musyarakah) akan dibuka pada tahap TOLERAN-42.")));
                navContainer.getChildren().add(buatTombolNav("Laporan & Setoran (Form 8-9)", false,
                        () -> tampilkanInfoForm("TOLERAN-45", "Form Laporan Usaha Bulanan & Setoran akan dibuka pada tahap TOLERAN-45.")));
            }
            case ACCOUNT_OFFICER -> {
                navContainer.getChildren().add(buatTombolNav("Verifikasi & Analisis (Form 4-5)", false,
                        () -> tampilkanInfoForm("TOLERAN-43", "Form Verifikasi & Analisis AO beserta justifikasi warning akan dibuka pada tahap TOLERAN-43.")));
                navContainer.getChildren().add(buatTombolNav("Input Laporan / Setoran", false,
                        () -> tampilkanInfoForm("TOLERAN-45", "Form input laporan & setoran atas nama nasabah akan dibuka pada tahap TOLERAN-45.")));
            }
            case KOMITE -> navContainer.getChildren().add(buatTombolNav("Keputusan Komite (Form 6)", false,
                    () -> tampilkanInfoForm("TOLERAN-44", "Form Keputusan Komite & Matriks Wewenang akan dibuka pada tahap TOLERAN-44.")));
            case ADMIN -> {
                navContainer.getChildren().add(buatTombolNav("Akad & Pencairan (Form 7)", false,
                        () -> tampilkanInfoForm("TOLERAN-44", "Form Pembuatan Akad, Tanda Tangan & Pencairan akan dibuka pada tahap TOLERAN-44.")));
                navContainer.getChildren().add(buatTombolNav("Pemantauan Kolektibilitas", false,
                        () -> tampilkanInfoForm("TOLERAN-45", "Layar Pemantauan Pembiayaan & Peringatan L6 akan dibuka pada tahap TOLERAN-45.")));
            }
        }
    }

    private Button buatTombolNav(String teks, boolean aktif, Runnable aksi) {
        Button btn = new Button(teks);
        btn.getStyleClass().add("nav-button");
        if (aktif) {
            btn.getStyleClass().add("nav-button-active");
        }
        btn.setOnAction(e -> aksi.run());
        return btn;
    }

    private void muatDataDashboard() {
        List<BarisRingkasanPembiayaan> baris;
        try {
            baris = switch (penggunaAktif.getPeran()) {
                case NASABAH -> konversiPengajuan(services.pengajuanService().milikSaya());
                case ACCOUNT_OFFICER -> konversiPengajuan(services.analisisService().antreanAo());
                case KOMITE -> konversiPengajuan(services.keputusanService().antreanKomite());
                case ADMIN -> SesiSementara.dataDummyUntukPeran(Peran.ADMIN);
            };
        } catch (UnsupportedOperationException stubEx) {
            baris = SesiSementara.dataDummyUntukPeran(penggunaAktif.getPeran());
        }

        summaryTable.setItems(FXCollections.observableArrayList(baris));
        if (!baris.isEmpty()) {
            summaryTable.getSelectionModel().selectFirst();
        } else {
            tampilkanDetailBaris(null);
        }
    }

    private List<BarisRingkasanPembiayaan> konversiPengajuan(List<Pengajuan> daftar) {
        if (daftar == null || daftar.isEmpty()) {
            return List.of();
        }
        return daftar.stream()
                .map(p -> new BarisRingkasanPembiayaan(
                        p.getId(),
                        p.getNasabah().getNama() + " — " + p.getUsaha().getNama(),
                        p.getJenisAkad().name(),
                        p.getPlafonDiminta().format(),
                        p.getTenorBulan() + " bln",
                        p.getStatus().name(),
                        "Tujuan: " + p.getTujuan().name()
                ))
                .toList();
    }

    private void tampilkanDetailBaris(BarisRingkasanPembiayaan baris) {
        if (baris == null) {
            detailTitleLabel.setText("Belum ada item dipilih");
            detailInfoLabel.setText("Pilih salah satu baris pada tabel di atas untuk melihat ringkasan data.");
            return;
        }
        detailTitleLabel.setText(baris.kode() + " • " + baris.namaNasabahUsaha());
        detailInfoLabel.setText(String.format("Akad: %s  |  Plafon: %s  |  Tenor: %s  |  Status: %s%nCatatan: %s",
                baris.jenisAkad(), baris.plafonFormatted(), baris.tenor(), baris.status(), baris.catatan()));
    }

    private void tampilkanInfoForm(String kodeIssue, String pesan) {
        validationPanel.tampilkanInfo("Navigasi Modul • " + kodeIssue, pesan);
    }

    @FXML
    private void handlePratinjauValidasi() {
        validationPanel.tampilkanContohTigaKeparahan();
    }

    @FXML
    private void handleLogout() {
        try {
            services.authService().logout();
        } catch (UnsupportedOperationException ignored) {
            // Abaikan bila AuthService masih stub TODO.
        }
        SesiSementara.logout();
        sceneManager.tampilkan("login.fxml");
    }

    private static String formatPeran(Peran peran) {
        return switch (peran) {
            case NASABAH -> "Nasabah";
            case ACCOUNT_OFFICER -> "Account Officer";
            case KOMITE -> "Anggota Komite";
            case ADMIN -> "Admin Bank";
        };
    }

    private static String kelasBadgeStatus(String status) {
        return switch (status) {
            case "DISETUJUI", "AKAD_DITANDATANGANI", "AKTIF", "LUNAS" -> "badge-success";
            case "DIAJUKAN", "DIVERIFIKASI", "DIANALISIS", "BERMASALAH" -> "badge-warning";
            case "DITOLAK", "DIBATALKAN", "MACET" -> "badge-error";
            default -> "badge-neutral";
        };
    }
}
