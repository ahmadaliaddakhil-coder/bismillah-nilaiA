package id.syirkahfund.ui;

import id.syirkahfund.service.AkadService;
import id.syirkahfund.service.AnalisisService;
import id.syirkahfund.service.AuthService;
import id.syirkahfund.service.BagiHasilService;
import id.syirkahfund.service.KeputusanService;
import id.syirkahfund.service.NasabahService;
import id.syirkahfund.service.PemantauanService;
import id.syirkahfund.service.PembayaranService;
import id.syirkahfund.service.PengajuanService;

import java.time.Clock;
import java.util.Objects;

/**
 * Kumpulan seluruh service aplikasi yang dirakit sekali di {@link id.syirkahfund.Main}
 * dan disuntikkan ke controller JavaFX melalui {@link SceneManager}.
 */
public record AppServices(
        AuthService authService,
        NasabahService nasabahService,
        PengajuanService pengajuanService,
        AnalisisService analisisService,
        KeputusanService keputusanService,
        AkadService akadService,
        BagiHasilService bagiHasilService,
        PembayaranService pembayaranService,
        PemantauanService pemantauanService,
        Clock clock
) {
    public AppServices {
        Objects.requireNonNull(authService, "authService");
        Objects.requireNonNull(nasabahService, "nasabahService");
        Objects.requireNonNull(pengajuanService, "pengajuanService");
        Objects.requireNonNull(analisisService, "analisisService");
        Objects.requireNonNull(keputusanService, "keputusanService");
        Objects.requireNonNull(akadService, "akadService");
        Objects.requireNonNull(bagiHasilService, "bagiHasilService");
        Objects.requireNonNull(pembayaranService, "pembayaranService");
        Objects.requireNonNull(pemantauanService, "pemantauanService");
        Objects.requireNonNull(clock, "clock");
    }
}
