package id.syirkahfund.ui;

import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.pengguna.Peran;
import id.syirkahfund.ui.SesiSementara.BarisRingkasanPembiayaan;
import id.syirkahfund.ui.komponen.ValidationPanel;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Dashboard utama berbasis peran (Nasabah, Account Officer, Komite, Admin) dengan tata letak Bento Grid.
 * Controller tipis: mengambil data dari service (atau fallback {@link SesiSementara} bila service masih TODO)
 * dan merender ke komponen UI tanpa logika bisnis.
 */
public class DashboardController implements LayarController {

    private static final List<String> TAHAP_ALUR = List.of(
            "1. Pengajuan",
            "2. Verifikasi AO",
            "3. Keputusan Komite",
            "4. Akad & Pencairan",
            "5. Aktif & Bagi Hasil"
    );

    @FXML
    private Label userNameLabel;

    @FXML
    private Label userRoleBadge;

    @FXML
    private Label pageTitleLabel;

    @FXML
    private Label pageSubtitleLabel;

    @FXML
    private Button primaryActionButton;

    @FXML
    private HBox stepperBox;

    @FXML
    private VBox navContainer;

    @FXML
    private ValidationPanel validationPanel;

    @FXML
    private Label card1AkadBadge;

    @FXML
    private Label card1ValueLabel;

    @FXML
    private Label card1MetaLabel;

    @FXML
    private Label card2ValueLabel;

    @FXML
    private Label card2MetaLabel;

    @FXML
    private Label card3ValueLabel;

    @FXML
    private Label card3MetaLabel;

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
    private Label detailStatusBadge;

    @FXML
    private Label detailKodeLabel;

    @FXML
    private Label detailAkadLabel;

    @FXML
    private Label detailPlafonLabel;

    @FXML
    private Label detailTenorLabel;

    @FXML
    private Label detailCatatanLabel;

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

        summaryTable.setFixedCellSize(48);
        summaryTable.prefHeightProperty().bind(
                Bindings.size(summaryTable.getItems()).multiply(48).add(42)
        );
        summaryTable.minHeightProperty().bind(summaryTable.prefHeightProperty());

        summaryTable.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            renderBarisTerpilih(baru);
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
                primaryActionButton.setText("+ Ajukan Pembiayaan Baru");
            }
            case ACCOUNT_OFFICER -> {
                pageTitleLabel.setText("Antrean Kerja Account Officer");
                pageSubtitleLabel.setText("Verifikasi kelengkapan usaha dan lakukan analisis kelayakan 5C sebelum diteruskan ke komite.");
                primaryActionButton.setText("Buka Verifikasi & Analisis");
            }
            case KOMITE -> {
                pageTitleLabel.setText("Antrean Keputusan Komite");
                pageSubtitleLabel.setText("Tinjau hasil analisis AO, justifikasi warning, dan putuskan persetujuan sesuai matriks wewenang.");
                primaryActionButton.setText("Tinjau Keputusan Komite");
            }
            case ADMIN -> {
                pageTitleLabel.setText("Operasional & Pencairan Admin");
                pageSubtitleLabel.setText("Kelola penandatanganan akad, pencairan pembiayaan aktif, dan pemantauan kolektibilitas.");
                primaryActionButton.setText("Proses Akad & Pencairan");
            }
        }
    }

    private void bangunMenuPerPeran(Peran peran) {
        navContainer.getChildren().clear();

        navContainer.getChildren().add(buatTombolNav("Beranda", true, () -> {
            validationPanel.bersihkan();
            muatDataDashboard();
        }));

        switch (peran) {
            case NASABAH -> {
                navContainer.getChildren().add(buatTombolNav("Profil & Usaha (Form 1-2)", false,
                        () -> tampilkanInfoForm("TOLERAN-42", "Form Profil Nasabah & Data Usaha akan dibuka pada tahap TOLERAN-42.")));
                navContainer.getChildren().add(buatTombolNav("Ajukan Pembiayaan (Form 3-4)", false,
                        () -> tampilkanInfoForm("TOLERAN-43", "Form Pengajuan Pembiayaan (Mudharabah/Musyarakah) & Jaminan akan dibuka pada tahap TOLERAN-43.")));
                navContainer.getChildren().add(buatTombolNav("Laporan & Setoran (Form 7-8)", false,
                        () -> tampilkanInfoForm("TOLERAN-46", "Form Laporan Usaha Bulanan & Setoran akan dibuka pada tahap TOLERAN-46.")));
            }
            case ACCOUNT_OFFICER -> {
                navContainer.getChildren().add(buatTombolNav("Verifikasi & Analisis (Form 5)", false,
                        () -> tampilkanInfoForm("TOLERAN-44", "Form Verifikasi & Analisis AO beserta justifikasi warning akan dibuka pada tahap TOLERAN-44.")));
                navContainer.getChildren().add(buatTombolNav("Input Laporan / Setoran", false,
                        () -> tampilkanInfoForm("TOLERAN-46", "Form input laporan & setoran atas nama nasabah akan dibuka pada tahap TOLERAN-46.")));
            }
            case KOMITE -> navContainer.getChildren().add(buatTombolNav("Keputusan Komite (Form 6)", false,
                    () -> tampilkanInfoForm("TOLERAN-45", "Form Keputusan Komite & Matriks Wewenang akan dibuka pada tahap TOLERAN-45.")));
            case ADMIN -> {
                navContainer.getChildren().add(buatTombolNav("Akad & Pencairan", false,
                        () -> tampilkanInfoForm("TOLERAN-48", "Modul Pembuatan Akad, Tanda Tangan & Pencairan akan diintegrasikan pada tahap TOLERAN-48.")));
                navContainer.getChildren().add(buatTombolNav("Catatan Kerugian (Form 9)", false,
                        () -> tampilkanInfoForm("TOLERAN-51", "Form Catatan Kerugian & Keputusan Kelalaian akan dibuka pada tahap TOLERAN-51.")));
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
            renderBarisTerpilih(null);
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
                        "Tujuan: " + p.getTujuan().name(),
                        p.getModalNasabah().format(),
                        "Modal nasabah sesuai akad " + p.getJenisAkad().name(),
                        p.getStatus().name(),
                        "Tenor " + p.getTenorBulan() + " bulan",
                        "Pengajuan " + p.getJenisAkad().name() + " untuk " + p.getUsaha().getNama()
                ))
                .toList();
    }

    private void renderBarisTerpilih(BarisRingkasanPembiayaan baris) {
        if (baris == null) {
            renderStepper(-1);
            card1AkadBadge.setText("-");
            card1ValueLabel.setText("Rp0");
            card1MetaLabel.setText("Belum ada pengajuan atau pembiayaan terpilih.");
            card2ValueLabel.setText("Rp0");
            card2MetaLabel.setText("-");
            card3ValueLabel.setText("-");
            card3MetaLabel.setText("-");

            detailTitleLabel.setText("Belum ada item dipilih");
            detailStatusBadge.setText("-");
            detailStatusBadge.getStyleClass().setAll("badge", "badge-neutral");
            detailKodeLabel.setText("-");
            detailAkadLabel.setText("-");
            detailPlafonLabel.setText("-");
            detailTenorLabel.setText("-");
            detailCatatanLabel.setText("Pilih salah satu baris pada tabel di atas untuk melihat rincian.");
            return;
        }

        renderStepper(tahapDariStatus(baris.status()));

        card1AkadBadge.setText(baris.jenisAkad());
        card1ValueLabel.setText(baris.plafonFormatted());
        card1MetaLabel.setText(baris.infoNisbah());

        card2ValueLabel.setText(baris.porsiModalAtauSisaPokok());
        card2MetaLabel.setText(baris.rincianModal());

        card3ValueLabel.setText(baris.infoBagiHasilAtauJatuhTempo());
        card3MetaLabel.setText(baris.jadwalLaporan());

        detailTitleLabel.setText(baris.namaNasabahUsaha());
        detailStatusBadge.setText(baris.status());
        detailStatusBadge.getStyleClass().setAll("badge", kelasBadgeStatus(baris.status()));
        detailKodeLabel.setText(baris.kode());
        detailAkadLabel.setText(baris.jenisAkad());
        detailPlafonLabel.setText(baris.plafonFormatted());
        detailTenorLabel.setText(baris.tenor());
        detailCatatanLabel.setText(baris.catatan());
    }

    private void renderStepper(int tahapAktif) {
        stepperBox.getChildren().clear();
        for (int i = 0; i < TAHAP_ALUR.size(); i++) {
            HBox pill = new HBox();
            HBox.setHgrow(pill, Priority.ALWAYS);
            pill.setMaxWidth(Double.MAX_VALUE);

            Label lbl = new Label(TAHAP_ALUR.get(i));
            if (tahapAktif >= 0 && i < tahapAktif) {
                pill.getStyleClass().add("step-item-done");
                lbl.getStyleClass().add("step-text-done");
            } else if (i == tahapAktif) {
                pill.getStyleClass().add("step-item-active");
                lbl.getStyleClass().add("step-text-active");
            } else {
                pill.getStyleClass().add("step-item");
                lbl.getStyleClass().add("step-text-pending");
            }
            pill.getChildren().add(lbl);
            stepperBox.getChildren().add(pill);
        }
    }

    private static int tahapDariStatus(String status) {
        return switch (status) {
            case "DRAFT", "DIAJUKAN" -> 0;
            case "DIVERIFIKASI", "DIANALISIS" -> 1;
            case "DISETUJUI" -> 2;
            case "AKAD_DITANDATANGANI" -> 3;
            case "AKTIF", "BERMASALAH", "LUNAS", "MACET" -> 4;
            default -> 0;
        };
    }

    private void tampilkanInfoForm(String kodeIssue, String pesan) {
        validationPanel.tampilkanInfo("Navigasi Modul • " + kodeIssue, pesan);
    }

    @FXML
    private void handlePrimaryAction() {
        switch (penggunaAktif.getPeran()) {
            case NASABAH -> tampilkanInfoForm("TOLERAN-42 / TOLERAN-43",
                    "Alur pengajuan baru (Form 1–4) akan dibuka langsung dari tombol ini pada tahap TOLERAN-42 & TOLERAN-43.");
            case ACCOUNT_OFFICER -> tampilkanInfoForm("TOLERAN-44",
                    "Form Verifikasi & Analisis AO (Form 5) beserta justifikasi warning akan dibuka pada tahap TOLERAN-44.");
            case KOMITE -> tampilkanInfoForm("TOLERAN-45",
                    "Form Keputusan Komite & Matriks Wewenang (Form 6) akan dibuka pada tahap TOLERAN-45.");
            case ADMIN -> tampilkanInfoForm("TOLERAN-48",
                    "Modul Akad & Pencairan Pembiayaan akan diintegrasikan pada tahap TOLERAN-48.");
        }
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
            case "DRAFT" -> "badge-info";
            default -> "badge-neutral";
        };
    }
}
