package id.syirkahfund.ui;

import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Dashboard utama berbasis peran (Nasabah, Account Officer, Komite, Admin) dengan tata letak Bento Grid.
 * Controller tipis: mengambil data dari service dan merender ke komponen UI tanpa logika bisnis.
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
        return services.authService().getPenggunaAktif();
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
                        () -> sceneManager.tampilkan("form-nasabah-usaha.fxml")));
                navContainer.getChildren().add(buatTombolNav("Ajukan Pembiayaan (Form 3-4)", false,
                        () -> sceneManager.tampilkan("form-pengajuan-jaminan.fxml")));
                navContainer.getChildren().add(buatTombolNav("Akad Saya (Tanda Tangan)", false,
                        () -> sceneManager.tampilkan("akad-pencairan.fxml")));
                navContainer.getChildren().add(buatTombolNav("Laporan & Setoran (Form 7-8)", false,
                        () -> sceneManager.tampilkan("pembiayaan.fxml")));
            }
            case ACCOUNT_OFFICER -> {
                navContainer.getChildren().add(buatTombolNav("Verifikasi & Analisis (Form 5)", false,
                        () -> sceneManager.tampilkan("form-analisis-ao.fxml")));
                navContainer.getChildren().add(buatTombolNav("Pemantauan, Laporan & Setoran", false,
                        () -> sceneManager.tampilkan("pembiayaan.fxml")));
            }
            case KOMITE -> navContainer.getChildren().add(buatTombolNav("Keputusan Komite (Form 6)", false,
                    () -> sceneManager.tampilkan("form-keputusan-komite.fxml")));
            case ADMIN -> {
                navContainer.getChildren().add(buatTombolNav("Akad & Pencairan", false,
                        () -> sceneManager.tampilkan("akad-pencairan.fxml")));
                navContainer.getChildren().add(buatTombolNav("Pemantauan Pembiayaan", false,
                        () -> sceneManager.tampilkan("pembiayaan.fxml")));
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
        List<BarisRingkasanPembiayaan> baris = new ArrayList<>();
        try {
            switch (penggunaAktif.getPeran()) {
                case NASABAH -> {
                    baris.addAll(konversiPengajuan(services.pengajuanService().milikSaya()));
                    baris.addAll(konversiPembiayaan(services.akadService().daftarPembiayaan()));
                }
                case ACCOUNT_OFFICER -> {
                    baris.addAll(konversiPengajuan(services.analisisService().antreanAo()));
                    baris.addAll(konversiPembiayaan(services.akadService().daftarPembiayaan()));
                }
                case KOMITE -> baris.addAll(konversiPengajuan(services.keputusanService().antreanKomite()));
                case ADMIN -> {
                    baris.addAll(konversiPengajuan(services.akadService().pengajuanSiapAkad()));
                    baris.addAll(konversiPembiayaan(services.akadService().daftarPembiayaan()));
                }
            }
        } catch (DomainException e) {
            validationPanel.tampilkanException(e);
        }

        summaryTable.setItems(FXCollections.observableArrayList(baris));
        if (!baris.isEmpty()) {
            summaryTable.getSelectionModel().selectFirst();
        } else {
            renderBarisTerpilih(null);
        }
    }

    private List<BarisRingkasanPembiayaan> konversiPembiayaan(List<Pembiayaan> daftar) {
        LocalDate hariIni = LocalDate.now(services.clock());
        return daftar.stream()
                .map(p -> {
                    Pengajuan asal = p.getAkad().getPengajuan();
                    return new BarisRingkasanPembiayaan(
                            p.getAkad().getNomor(),
                            asal.getNasabah().getNama() + " — " + asal.getUsaha().getNama(),
                            p.getJenisAkad().name(),
                            p.getModalBank().format(),
                            p.getAkad().getTenorBulan() + " bln",
                            p.getStatus().name(),
                            p.getMetode().getNama() + " • Nisbah bank:nasabah " + p.getNisbah(),
                            p.getSisaPokok().format(),
                            "Sisa pokok dari modal bank " + p.getModalBank().format(),
                            "Kol " + p.kolektibilitas(hariIni).getKode(),
                            "Tunggakan " + p.hariTunggakan(hariIni) + " hari",
                            "Pembiayaan " + p.getStatus().name() + ", kolektibilitas "
                                    + p.kolektibilitas(hariIni).name().replace('_', ' ') + "."
                    );
                })
                .toList();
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
            case NASABAH -> sceneManager.tampilkan("form-pengajuan-jaminan.fxml");
            case ACCOUNT_OFFICER -> sceneManager.tampilkan("form-analisis-ao.fxml");
            case KOMITE -> sceneManager.tampilkan("form-keputusan-komite.fxml");
            case ADMIN -> sceneManager.tampilkan("akad-pencairan.fxml");
        }
    }

    @FXML
    private void handlePratinjauValidasi() {
        validationPanel.tampilkanContohTigaKeparahan();
    }

    @FXML
    private void handleLogout() {
        services.authService().logout();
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
