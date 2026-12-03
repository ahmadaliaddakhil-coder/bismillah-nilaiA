package id.syirkahfund.ui.komponen;

import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.ui.AppServices;
import id.syirkahfund.ui.SceneManager;
import id.syirkahfund.ui.SesiSementara;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;

/**
 * Bilah atas yang sama di semua layar: merek, tab menu sesuai peran, nama pengguna, dan tombol keluar.
 * Pakai di FXML sebagai {@code <AppBar fx:id="appBar" aktif="pengajuan"/>}, lalu panggil
 * {@link #pasang(SceneManager, AppServices)} di {@code aturKonteks} controller.
 */
public class AppBar extends HBox {

    /** Satu item menu: kunci (untuk penanda tab aktif), label, dan file FXML tujuan. */
    private record Menu(String kunci, String label, String fxml) {
    }

    private static final Menu BERANDA = new Menu("beranda", "Beranda", "dashboard.fxml");

    private String aktif = "beranda";

    public AppBar() {
        getStyleClass().add("app-bar");
        setAlignment(Pos.CENTER_LEFT);
        getChildren().add(buatMerek());
    }

    public String getAktif() {
        return aktif;
    }

    /** Kunci tab yang sedang dibuka: beranda, profil, pengajuan, analisis, keputusan, akad, pembiayaan. */
    public void setAktif(String aktif) {
        this.aktif = aktif;
    }

    /** Membangun tab menu berdasarkan peran pengguna yang sedang login. */
    public void pasang(SceneManager sceneManager, AppServices services) {
        Pengguna pengguna = services.authService().getPenggunaAktif();
        getChildren().setAll(buatMerek());

        if (pengguna == null) {
            Region spasi = new Region();
            HBox.setHgrow(spasi, Priority.ALWAYS);
            Button keLogin = new Button("Kembali ke halaman masuk");
            keLogin.getStyleClass().add("btn-link");
            keLogin.setOnAction(e -> sceneManager.tampilkan("login.fxml"));
            getChildren().addAll(spasi, keLogin);
            return;
        }

        Region jarak = new Region();
        jarak.setMinWidth(20);
        getChildren().add(jarak);
        for (Menu menu : menuUntuk(pengguna)) {
            Button tab = new Button(menu.label());
            tab.getStyleClass().setAll("button", "nav-tab");
            if (menu.kunci().equals(aktif)) {
                tab.getStyleClass().add("nav-tab-active");
            }
            tab.setOnAction(e -> sceneManager.tampilkan(menu.fxml()));
            getChildren().add(tab);
        }

        Region spasi = new Region();
        HBox.setHgrow(spasi, Priority.ALWAYS);

        Label nama = new Label(pengguna.getNama());
        nama.getStyleClass().add("user-name");
        Label peran = new Label(Tampilan.peran(pengguna));
        peran.getStyleClass().add("user-role");
        VBox identitas = new VBox(0, nama, peran);
        identitas.setAlignment(Pos.CENTER_RIGHT);

        Button keluar = new Button("Keluar");
        keluar.getStyleClass().add("btn-link");
        keluar.setOnAction(e -> {
            services.authService().logout();
            SesiSementara.logout();
            sceneManager.tampilkan("login.fxml");
        });

        getChildren().addAll(spasi, identitas, keluar);
    }

    private static List<Menu> menuUntuk(Pengguna pengguna) {
        return switch (pengguna.getPeran()) {
            case NASABAH -> List.of(BERANDA,
                    new Menu("pengajuan", "Ajukan", "form-pengajuan-jaminan.fxml"),
                    new Menu("akad", "Akad", "akad-pencairan.fxml"),
                    new Menu("pembiayaan", "Laporan & setoran", "pembiayaan.fxml"),
                    new Menu("profil", "Profil & usaha", "form-nasabah-usaha.fxml"));
            case ACCOUNT_OFFICER -> List.of(BERANDA,
                    new Menu("analisis", "Analisis", "form-analisis-ao.fxml"),
                    new Menu("pembiayaan", "Pemantauan", "pembiayaan.fxml"));
            case KOMITE -> List.of(BERANDA,
                    new Menu("keputusan", "Keputusan", "form-keputusan-komite.fxml"));
            case ADMIN -> List.of(BERANDA,
                    new Menu("akad", "Akad & pencairan", "akad-pencairan.fxml"),
                    new Menu("pembiayaan", "Pemantauan", "pembiayaan.fxml"));
        };
    }

    private static HBox buatMerek() {
        Label mark = new Label("S");
        mark.getStyleClass().add("brand-mark");
        Label nama = new Label("SyirkahFund");
        nama.getStyleClass().add("brand");
        HBox merek = new HBox(10, mark, nama);
        merek.setAlignment(Pos.CENTER_LEFT);
        merek.setMinWidth(Region.USE_PREF_SIZE);
        return merek;
    }
}
