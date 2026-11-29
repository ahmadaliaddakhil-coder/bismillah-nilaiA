package id.syirkahfund;

import id.syirkahfund.domain.pembiayaan.DanaSosial;
import id.syirkahfund.domain.pembiayaan.PembiayaanFactory;
import id.syirkahfund.domain.validasi.KatalogAturan;
import id.syirkahfund.domain.validasi.MatriksWewenang;
import id.syirkahfund.repository.PembiayaanRepository;
import id.syirkahfund.repository.PengajuanRepository;
import id.syirkahfund.repository.PenggunaRepository;
import id.syirkahfund.repository.inmemory.InMemoryPembiayaanRepository;
import id.syirkahfund.repository.inmemory.InMemoryPengajuanRepository;
import id.syirkahfund.repository.inmemory.InMemoryPenggunaRepository;
import id.syirkahfund.service.AkadService;
import id.syirkahfund.service.AnalisisService;
import id.syirkahfund.service.AuthService;
import id.syirkahfund.service.BagiHasilService;
import id.syirkahfund.service.KeputusanService;
import id.syirkahfund.service.KonteksFactory;
import id.syirkahfund.service.NasabahService;
import id.syirkahfund.service.PemantauanService;
import id.syirkahfund.service.PembayaranService;
import id.syirkahfund.service.PengajuanService;
import id.syirkahfund.ui.AppServices;
import id.syirkahfund.ui.SceneManager;
import javafx.application.Application;
import javafx.stage.Stage;

import java.time.Clock;
import java.util.List;

/**
 * Titik masuk aplikasi JavaFX SyirkahFund; merakit repository dan service sekali
 * lalu menampilkan layar pertama melalui {@link SceneManager}.
 */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        Clock clock = Clock.systemDefaultZone();

        PenggunaRepository penggunaRepo = new InMemoryPenggunaRepository();
        PengajuanRepository pengajuanRepo = new InMemoryPengajuanRepository();
        PembiayaanRepository pembiayaanRepo = new InMemoryPembiayaanRepository();

        MatriksWewenang matriks = buatMatriksWewenang();
        KatalogAturan katalog = new KatalogAturan();
        PembiayaanFactory pembiayaanFactory = new PembiayaanFactory(clock);
        DanaSosial danaSosial = new DanaSosial();

        AuthService authService = new AuthService(penggunaRepo);
        KonteksFactory konteksFactory = new KonteksFactory(
                authService, matriks, pengajuanRepo, pembiayaanRepo, clock
        );

        AppServices services = new AppServices(
                authService,
                new NasabahService(penggunaRepo, authService, katalog, konteksFactory, clock),
                new PengajuanService(pengajuanRepo, authService, katalog, konteksFactory, clock),
                new AnalisisService(pengajuanRepo, authService, katalog, konteksFactory, clock),
                new KeputusanService(pengajuanRepo, authService, katalog, matriks, konteksFactory, clock),
                new AkadService(pengajuanRepo, pembiayaanRepo, pembiayaanFactory, authService, katalog,
                        konteksFactory, clock),
                new BagiHasilService(pembiayaanRepo, authService, katalog, konteksFactory, clock),
                new PembayaranService(pembiayaanRepo, authService, katalog, konteksFactory, danaSosial, clock),
                new PemantauanService(pembiayaanRepo, katalog, konteksFactory, clock),
                clock
        );

        SceneManager sceneManager = new SceneManager(stage, services);
        stage.setTitle("SyirkahFund — Pembiayaan Modal Usaha Syariah");
        stage.setMinWidth(960);
        stage.setMinHeight(640);
        sceneManager.tampilkan("login.fxml");
        stage.show();
    }

    private static MatriksWewenang buatMatriksWewenang() {
        try {
            return MatriksWewenang.standar();
        } catch (UnsupportedOperationException e) {
            // Fallback sementara bila MatriksWewenang.standar() (TOLERAN-23) belum diimplementasi.
            return new MatriksWewenang(List.of());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
