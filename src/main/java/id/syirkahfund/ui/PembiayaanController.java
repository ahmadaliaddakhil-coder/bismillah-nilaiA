package id.syirkahfund.ui;

import id.syirkahfund.domain.common.DomainException;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.HasilBagi;
import id.syirkahfund.domain.pembiayaan.JadwalSetoran;
import id.syirkahfund.domain.pembiayaan.Kolektibilitas;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;
import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.Setoran;
import id.syirkahfund.domain.pengguna.Aksi;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.domain.validasi.HasilValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.ui.komponen.AppBar;
import id.syirkahfund.ui.komponen.MoneyField;
import id.syirkahfund.ui.komponen.Tampilan;
import id.syirkahfund.ui.komponen.ValidationPanel;
import javafx.beans.binding.Bindings;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Form 7 (laporan usaha bulanan), Form 8 (setoran), dan tabel pemantauan kolektibilitas (naskah demo 1.11–1.12,
 * kasus 4). Controller tipis: membaca input, memanggil {@code BagiHasilService}, {@code PembayaranService},
 * {@code PemantauanService}, lalu menampilkan hasil di {@link ValidationPanel}.
 */
public class PembiayaanController implements LayarController, PilihItem {

    private static final int TINGGI_BARIS = 44;

    @FXML private AppBar appBar;
    @FXML private Label judulLabel;
    @FXML private Label petunjukLabel;
    @FXML private ValidationPanel validationPanel;

    @FXML private TableView<Pembiayaan> pembiayaanTable;
    @FXML private TableColumn<Pembiayaan, String> colNasabah;
    @FXML private TableColumn<Pembiayaan, String> colAkad;
    @FXML private TableColumn<Pembiayaan, String> colSisaPokok;
    @FXML private TableColumn<Pembiayaan, String> colKol;
    @FXML private TableColumn<Pembiayaan, String> colStatus;
    @FXML private VBox ringkasanCard;
    @FXML private Label ringkasanLabel;
    @FXML private Label tagihanLabel;
    @FXML private Label jatuhTempoLabel;
    @FXML private Label sisaPokokLabel;
    @FXML private Label kolLabel;

    @FXML private VBox laporanCard;
    @FXML private TextField periodeLaporanField;
    @FXML private TextField nomorBuktiField;
    @FXML private MoneyField pendapatanField;
    @FXML private MoneyField hppField;
    @FXML private MoneyField biayaField;

    @FXML private VBox setoranCard;
    @FXML private TextField periodeSetoranField;
    @FXML private TextField referensiField;
    @FXML private MoneyField pokokField;
    @FXML private MoneyField bagiHasilField;
    @FXML private MoneyField tazirField;

    private SceneManager sceneManager;
    private AppServices services;
    private Pengguna penggunaAktif;

    @FXML
    private void initialize() {
        colNasabah.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getAkad().getPengajuan().getNasabah().getNama() + " · "
                        + c.getValue().getAkad().getPengajuan().getUsaha().getNama()));
        colAkad.setCellValueFactory(c -> new SimpleStringProperty(Tampilan.rapi(c.getValue().getJenisAkad())));
        colSisaPokok.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSisaPokok().format()));
        colKol.setCellValueFactory(c -> new SimpleStringProperty(teksKolektibilitas(c.getValue())));
        colStatus.setCellValueFactory(c -> new SimpleStringProperty(Tampilan.status(c.getValue().getStatus().name())));
        colSisaPokok.getStyleClass().add("table-column-right");
        pembiayaanTable.setFixedCellSize(TINGGI_BARIS);
        pembiayaanTable.prefHeightProperty().bind(Bindings.max(2, Bindings.size(pembiayaanTable.getItems()))
                .multiply(TINGGI_BARIS).add(52));
        pembiayaanTable.minHeightProperty().bind(pembiayaanTable.prefHeightProperty());
        pembiayaanTable.getSelectionModel().selectedItemProperty()
                .addListener((obs, lama, baru) -> renderTerpilih(baru));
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
        appBar.pasang(sceneManager, services);

        boolean bolehLapor = penggunaAktif.bolehMelakukan(Aksi.INPUT_LAPORAN);
        boolean bolehBayar = penggunaAktif.bolehMelakukan(Aksi.BAYAR);
        laporanCard.setVisible(bolehLapor);
        laporanCard.setManaged(bolehLapor);
        setoranCard.setVisible(bolehBayar);
        setoranCard.setManaged(bolehBayar);
        boolean petugas = !(penggunaAktif instanceof Nasabah);
        judulLabel.setText(petugas ? "Pemantauan pembiayaan" : "Laporan dan setoran");
        petunjukLabel.setText(petugas
                ? "Kolektibilitas dihitung dari hari tunggakan setoran tertua. Pilih pembiayaan untuk melihat rinciannya."
                : "Setiap bulan: kirim laporan usaha, lalu bayar setoran pokok dan bagi hasil.");

        periodeLaporanField.setText(YearMonth.now(services.clock()).toString());
        muatDaftar(null);
        if (petugas) {
            handlePeringatan();
        }
    }

    @Override
    public void pilih(String id) {
        pembiayaanTable.getItems().stream().filter(p -> p.getId().equals(id)).findFirst()
                .ifPresent(p -> pembiayaanTable.getSelectionModel().select(p));
    }

    private void muatDaftar(String idTerpilih) {
        try {
            services.pemantauanService().perbaruiKolektibilitas();
            List<Pembiayaan> daftar = services.akadService().daftarPembiayaan();
            pembiayaanTable.setItems(FXCollections.observableArrayList(daftar));
            pembiayaanTable.refresh(); // objek sama, isinya berubah setelah laporan/setoran
            Pembiayaan pilih = daftar.stream().filter(p -> p.getId().equals(idTerpilih)).findFirst()
                    .orElse(daftar.isEmpty() ? null : daftar.get(0));
            if (pilih != null) {
                pembiayaanTable.getSelectionModel().select(pilih);
            }
            renderTerpilih(pilih);
        } catch (DomainException e) {
            validationPanel.tampilkanException(e);
        }
    }

    private void renderTerpilih(Pembiayaan p) {
        laporanCard.setDisable(p == null);
        setoranCard.setDisable(p == null);
        ringkasanCard.setVisible(p != null);
        ringkasanCard.setManaged(p != null);
        if (p == null) {
            return;
        }
        LocalDate hariIni = LocalDate.now(services.clock());
        Kolektibilitas kol = p.kolektibilitas(hariIni);
        int tunggakan = p.hariTunggakan(hariIni);
        sisaPokokLabel.setText(p.getSisaPokok().format());
        kolLabel.setText("Kol " + kol.getKode());
        jatuhTempoLabel.setText(p.jadwalBerikutnya().map(j -> j.getJatuhTempo().toString()).orElse("Lunas"));
        try {
            tagihanLabel.setText(services.pembayaranService().tagihanBerikutnya(p.getId()).format());
        } catch (DomainException e) {
            tagihanLabel.setText("-");
        }
        String jadwal = p.jadwalBerikutnya()
                .map(j -> "Setoran ke-" + j.getKe() + " dari " + p.getJadwal().size()
                        + ", pokok " + j.getPokok().format() + ".")
                .orElse("Semua jadwal sudah lunas.");
        ringkasanLabel.setText(Tampilan.rapi(kol) + (tunggakan > 0 ? ", menunggak " + tunggakan + " hari" : "")
                + ". Nisbah bank : nasabah " + p.getNisbah() + " (" + p.getMetode().getNama().toLowerCase() + "), "
                + "modal bank " + p.getModalBank().format() + ". " + jadwal);

        if (setoranCard.isVisible()) {
            isiDefaultSetoran(p);
        }
    }

    /** Mengisi Form 8: pokok jadwal berikutnya + sisa bagi hasil bank periode tertua yang masih terutang. */
    private void isiDefaultSetoran(Pembiayaan p) {
        Money pokok = p.jadwalBerikutnya().map(JadwalSetoran::getPokok).orElse(Money.NOL);
        // Periode setoran = periode laporan tertua yang bagi hasilnya masih terutang; jika tidak ada, bulan jatuh tempo.
        YearMonth periode = p.periodeBagiHasilTertunggak()
                .orElseGet(() -> p.jadwalBerikutnya().map(j -> YearMonth.from(j.getJatuhTempo()))
                        .orElse(YearMonth.now(services.clock())));
        Money bagiHasil = p.bagiHasilTerutang(periode);
        periodeSetoranField.setText(periode.toString());
        pokokField.setMoney(pokok);
        bagiHasilField.setMoney(bagiHasil);
        tazirField.setMoney(Money.NOL);
    }

    @FXML
    private void handleContohLaporan() {
        periodeLaporanField.setText(YearMonth.now(services.clock()).toString());
        nomorBuktiField.setText("BKT-" + YearMonth.now(services.clock()));
        pendapatanField.setNilai(new BigDecimal("45000000"));
        hppField.setNilai(new BigDecimal("27000000"));
        biayaField.setNilai(new BigDecimal("8000000"));
    }

    @FXML
    private void handlePratinjauLaporan() {
        Pembiayaan p = terpilih();
        LaporanUsaha laporan = bacaLaporan();
        if (p == null || laporan == null) {
            return;
        }
        HasilValidasi hasil = services.pemantauanService().periksaLaporan(p.getId(), laporan);
        if (hasil.semua().isEmpty()) {
            validationPanel.tampilkanSukses("Laporan siap dikirim", "Laporan " + laporan.getPeriode()
                    + " lolos pemeriksaan. Laba " + laporan.laba().format() + ".");
        } else {
            validationPanel.tampilkanHasil(hasil);
        }
    }

    @FXML
    private void handleKirimLaporan() {
        Pembiayaan p = terpilih();
        LaporanUsaha laporan = bacaLaporan();
        if (p == null || laporan == null) {
            return;
        }
        try {
            HasilBagi bagi = services.bagiHasilService().kirimLaporan(p.getId(), laporan);
            muatDaftar(p.getId());
            HasilValidasi peringatan = services.bagiHasilService().validasiLaporanTerakhir(p.getId())
                    .orElse(HasilValidasi.lulus());
            if (peringatan.semua().isEmpty()) {
                validationPanel.tampilkanSukses("Laporan " + bagi.getPeriode() + " diterima",
                        "Bagi hasil (" + bagi.getMetode().toLowerCase() + " dari " + bagi.getDasar().format()
                                + "): bank " + bagi.getBagianBank().format() + ", nasabah "
                                + bagi.getBagianNasabah().format() + ". Setoran di bawah sudah diperbarui.");
            } else {
                validationPanel.tampilkanHasil(peringatan);
            }
        } catch (DomainException e) {
            validationPanel.tampilkanException(e);
        }
    }

    @FXML
    private void handleBayar() {
        Pembiayaan p = terpilih();
        if (p == null) {
            return;
        }
        if (!pokokField.isInputValid() || !bagiHasilField.isInputValid() || !tazirField.isInputValid()) {
            validationPanel.tampilkanError("VR-07", "Nominal setoran harus angka rupiah utuh ≥ 0.");
            return;
        }
        YearMonth periode = bacaPeriode(periodeSetoranField, "periode setoran");
        if (periode == null) {
            return;
        }
        try {
            Setoran setoran = new Setoran(LocalDate.now(services.clock()), periode, pokokField.getMoney(),
                    bagiHasilField.getMoney(), tazirField.getMoney(), kosongJadiNull(referensiField.getText()));
            services.pembayaranService().bayar(p.getId(), setoran);
            muatDaftar(p.getId());
            validationPanel.tampilkanSukses("Setoran diterima",
                    "Setoran " + setoran.total().format() + " untuk periode " + periode + " tercatat. Sisa pokok "
                            + p.getSisaPokok().format() + ", status " + Tampilan.status(p.getStatus().name()).toLowerCase()
                            + ".");
        } catch (DomainException e) {
            validationPanel.tampilkanException(e);
        } catch (IllegalArgumentException e) {
            validationPanel.tampilkanError("VR-07", e.getMessage());
        }
    }

    @FXML
    private void handlePeringatan() {
        try {
            List<Pelanggaran> daftar = services.pemantauanService().daftarPeringatan();
            if (daftar.isEmpty()) {
                validationPanel.tampilkanSukses("Semua lancar", "Tidak ada pembiayaan yang menunggak.");
            } else {
                validationPanel.tampilkanDaftarPelanggaran(daftar);
            }
        } catch (DomainException e) {
            validationPanel.tampilkanException(e);
        }
    }

    private Pembiayaan terpilih() {
        validationPanel.bersihkan();
        Pembiayaan p = pembiayaanTable.getSelectionModel().getSelectedItem();
        if (p == null) {
            validationPanel.tampilkanError("INPUT", "Pilih pembiayaan pada daftar terlebih dahulu.");
        }
        return p;
    }

    private LaporanUsaha bacaLaporan() {
        YearMonth periode = bacaPeriode(periodeLaporanField, "periode laporan");
        if (periode == null) {
            return null;
        }
        if (!pendapatanField.isInputValid() || !hppField.isInputValid() || !biayaField.isInputValid()) {
            validationPanel.tampilkanError("VR-07", "Pendapatan, HPP, dan biaya harus angka rupiah utuh ≥ 0.");
            return null;
        }
        return new LaporanUsaha(periode, pendapatanField.getMoney(), hppField.getMoney(), biayaField.getMoney(),
                kosongJadiNull(nomorBuktiField.getText()), LocalDate.now(services.clock()), penggunaAktif);
    }

    private YearMonth bacaPeriode(TextField field, String nama) {
        try {
            return YearMonth.parse(field.getText() == null ? "" : field.getText().trim());
        } catch (DateTimeParseException e) {
            validationPanel.tampilkanError("VR-08", "Format " + nama + " harus yyyy-MM, misalnya 2026-11.");
            return null;
        }
    }

    private String teksKolektibilitas(Pembiayaan p) {
        LocalDate hariIni = LocalDate.now(services.clock());
        Kolektibilitas kol = p.kolektibilitas(hariIni);
        return "Kol " + kol.getKode() + " · " + Tampilan.rapi(kol);
    }

    private static String kosongJadiNull(String teks) {
        return teks == null || teks.isBlank() ? null : teks.trim();
    }
}
