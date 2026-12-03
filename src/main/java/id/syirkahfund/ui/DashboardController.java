package id.syirkahfund.ui;

import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pengajuan.Akad;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.pengguna.Peran;
import id.syirkahfund.ui.komponen.AppBar;
import id.syirkahfund.ui.komponen.Tampilan;
import id.syirkahfund.ui.komponen.ValidationPanel;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Beranda per peran: satu daftar "yang perlu dikerjakan" dan daftar pembiayaan berjalan.
 * Setiap baris punya paling banyak satu tombol yang membuka layar kerja dengan item tersebut terpilih.
 * Controller tipis: hanya membaca data dari service dan menyusun tampilan.
 */
public class DashboardController implements LayarController {

    @FXML private AppBar appBar;
    @FXML private Label sapaanLabel;
    @FXML private Label petunjukLabel;
    @FXML private Button aksiUtamaButton;
    @FXML private ValidationPanel validationPanel;
    @FXML private Label tugasJudulLabel;
    @FXML private VBox tugasList;
    @FXML private VBox pembiayaanSection;
    @FXML private Label pembiayaanJudulLabel;
    @FXML private VBox pembiayaanList;

    private SceneManager sceneManager;
    private AppServices services;
    private Pengguna penggunaAktif;

    @Override
    public void aturKonteks(SceneManager sceneManager, AppServices services) {
        this.sceneManager = sceneManager;
        this.services = services;
        this.penggunaAktif = services.authService().getPenggunaAktif();

        if (penggunaAktif == null) {
            sceneManager.tampilkan("login.fxml");
            return;
        }
        appBar.pasang(sceneManager, services);
        sapaanLabel.setText("Halo, " + penggunaAktif.getNama());
        aturTeksPeran();
        muatData();
    }

    private void aturTeksPeran() {
        boolean nasabah = false;
        switch (penggunaAktif.getPeran()) {
            case NASABAH -> {
                nasabah = true;
                petunjukLabel.setText("Pantau pengajuan dan pembiayaan usaha Anda di sini.");
                tugasJudulLabel.setText("Pengajuan Anda");
                pembiayaanJudulLabel.setText("Pembiayaan Anda");
            }
            case ACCOUNT_OFFICER -> {
                petunjukLabel.setText("Verifikasi dan analisis pengajuan yang masuk, lalu teruskan ke komite.");
                tugasJudulLabel.setText("Antrean analisis");
            }
            case KOMITE -> {
                petunjukLabel.setText("Tinjau hasil analisis AO, lalu setujui, minta revisi, atau tolak.");
                tugasJudulLabel.setText("Menunggu keputusan Anda");
            }
            case ADMIN -> {
                petunjukLabel.setText("Tanda tangani akad atas nama bank, lalu cairkan dana.");
                tugasJudulLabel.setText("Siap akad dan pencairan");
            }
        }
        aksiUtamaButton.setVisible(nasabah);
        aksiUtamaButton.setManaged(nasabah);
    }

    private void muatData() {
        tugasList.getChildren().clear();
        pembiayaanList.getChildren().clear();
        try {
            List<Pembiayaan> pembiayaan = switch (penggunaAktif.getPeran()) {
                case KOMITE -> List.of();
                default -> services.akadService().daftarPembiayaan();
            };
            List<Pengajuan> tugas = switch (penggunaAktif.getPeran()) {
                case NASABAH -> tanpaYangSudahCair(services.pengajuanService().milikSaya(), pembiayaan);
                case ACCOUNT_OFFICER -> services.analisisService().antreanAo();
                case KOMITE -> services.keputusanService().antreanKomite();
                case ADMIN -> services.akadService().pengajuanSiapAkad();
            };

            for (Pengajuan p : tugas) {
                tugasList.getChildren().add(barisPengajuan(p));
            }
            if (tugas.isEmpty()) {
                tugasList.getChildren().add(kosong(teksKosongTugas()));
            }

            boolean tampilPembiayaan = penggunaAktif.getPeran() != Peran.KOMITE;
            pembiayaanSection.setVisible(tampilPembiayaan);
            pembiayaanSection.setManaged(tampilPembiayaan);
            for (Pembiayaan p : pembiayaan) {
                pembiayaanList.getChildren().add(barisPembiayaan(p));
            }
            if (pembiayaan.isEmpty()) {
                pembiayaanList.getChildren().add(kosong("Belum ada pembiayaan yang dicairkan."));
            }
        } catch (DomainException e) {
            validationPanel.tampilkanException(e);
        }
    }

    /** Pengajuan nasabah yang sudah menjadi pembiayaan cukup tampil di daftar pembiayaan. */
    private static List<Pengajuan> tanpaYangSudahCair(List<Pengajuan> pengajuan, List<Pembiayaan> pembiayaan) {
        Set<String> sudahCair = pembiayaan.stream()
                .map(b -> b.getAkad().getPengajuan().getId())
                .collect(Collectors.toSet());
        return pengajuan.stream().filter(p -> !sudahCair.contains(p.getId())).toList();
    }

    private String teksKosongTugas() {
        return switch (penggunaAktif.getPeran()) {
            case NASABAH -> "Belum ada pengajuan. Mulai dengan tombol Ajukan pembiayaan.";
            case ACCOUNT_OFFICER -> "Tidak ada pengajuan yang menunggu verifikasi atau analisis.";
            case KOMITE -> "Tidak ada pengajuan yang menunggu keputusan Anda.";
            case ADMIN -> "Tidak ada akad yang menunggu tanda tangan bank atau pencairan.";
        };
    }

    private HBox barisPengajuan(Pengajuan p) {
        String status = p.getStatus().name();
        boolean nasabah = penggunaAktif.getPeran() == Peran.NASABAH;
        String judul = nasabah
                ? p.getUsaha().getNama()
                : p.getNasabah().getNama() + " · " + p.getUsaha().getNama();
        String meta = Tampilan.rapi(p.getJenisAkad()) + " · " + p.getPlafonDiminta().format()
                + " · " + p.getTenorBulan() + " bulan";

        int tahap = Tampilan.tahap(status);
        String keterangan = "Tahap " + (tahap + 1) + " dari 5 · " + Tampilan.TAHAP.get(tahap);

        Button aksi = null;
        switch (penggunaAktif.getPeran()) {
            case NASABAH -> {
                if (p.getStatus() == StatusPengajuan.DISETUJUI) {
                    Optional<Akad> akad = services.akadService().akadUntuk(p.getId());
                    if (akad.isPresent() && akad.get().isTtdNasabah()) {
                        keterangan = "Menunggu tanda tangan bank";
                    } else {
                        aksi = tombol("Tanda tangani akad", "akad-pencairan.fxml", p.getId());
                    }
                } else if (p.getStatus() == StatusPengajuan.AKAD_DITANDATANGANI) {
                    keterangan = "Menunggu pencairan dana oleh bank";
                }
            }
            case ACCOUNT_OFFICER -> aksi = tombol(
                    p.getStatus() == StatusPengajuan.DIAJUKAN ? "Verifikasi" : "Analisis",
                    "form-analisis-ao.fxml", p.getId());
            case KOMITE -> aksi = tombol("Putuskan", "form-keputusan-komite.fxml", p.getId());
            case ADMIN -> aksi = tombol("Proses", "akad-pencairan.fxml", p.getId());
        }
        return baris(judul, meta, keterangan, tahap, status, aksi);
    }

    private HBox barisPembiayaan(Pembiayaan p) {
        LocalDate hariIni = LocalDate.now(services.clock());
        Pengajuan asal = p.getAkad().getPengajuan();
        boolean nasabah = penggunaAktif.getPeran() == Peran.NASABAH;
        String judul = nasabah
                ? asal.getUsaha().getNama()
                : asal.getNasabah().getNama() + " · " + asal.getUsaha().getNama();
        String meta = Tampilan.rapi(p.getJenisAkad()) + " · sisa pokok " + p.getSisaPokok().format();
        int tunggakan = p.hariTunggakan(hariIni);
        String keterangan = "Kolektibilitas " + p.kolektibilitas(hariIni).getKode()
                + (tunggakan > 0 ? " · menunggak " + tunggakan + " hari" : " · lancar");

        Button aksi = tombol(nasabah ? "Lapor & bayar" : "Pantau", "pembiayaan.fxml", p.getId());
        return baris(judul, meta, keterangan, Tampilan.tahap(p.getStatus().name()), p.getStatus().name(), aksi);
    }

    private HBox baris(String judul, String meta, String keterangan, int tahap, String status, Button aksi) {
        Label lblJudul = new Label(judul);
        lblJudul.getStyleClass().add("list-row-title");
        Label lblMeta = new Label(meta);
        lblMeta.getStyleClass().add("helper-text");
        VBox teks = new VBox(2, lblJudul, lblMeta);
        HBox.setHgrow(teks, Priority.ALWAYS);
        teks.setMaxWidth(Double.MAX_VALUE);

        Label lblKet = new Label(keterangan);
        lblKet.getStyleClass().add("helper-text");
        VBox progres = new VBox(6, Tampilan.progres(tahap), lblKet);
        progres.setAlignment(Pos.CENTER_LEFT);
        progres.setMinWidth(Region.USE_PREF_SIZE);

        Label badge = Tampilan.badgeStatus(status);
        HBox row = new HBox(teks, progres, badge);
        row.getStyleClass().add("list-row");
        if (aksi != null) {
            row.getChildren().add(aksi);
        }
        return row;
    }

    private Button tombol(String teks, String fxml, String id) {
        Button btn = new Button(teks);
        btn.getStyleClass().add("btn-secondary");
        btn.setMinWidth(Region.USE_PREF_SIZE);
        btn.setOnAction(e -> sceneManager.tampilkan(fxml, controller -> {
            if (controller instanceof PilihItem pilih) {
                pilih.pilih(id);
            }
        }));
        return btn;
    }

    private static VBox kosong(String teks) {
        Label label = new Label(teks);
        label.getStyleClass().add("subtitle");
        label.setWrapText(true);
        VBox box = new VBox(label);
        box.getStyleClass().add("empty-state");
        return box;
    }

    @FXML
    private void handleAksiUtama() {
        sceneManager.tampilkan("form-pengajuan-jaminan.fxml");
    }
}
