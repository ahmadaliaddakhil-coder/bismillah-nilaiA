package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.pengajuan.Akad;

import java.time.Clock;
import java.util.Objects;

/**
 * Factory yang membuat turunan Pembiayaan yang tepat dari Akad yang sah saat admin mencairkan dana.
 * Modal bank = plafon akad; untuk musyarakah modal nasabah diambil dari akad.
 */
public class PembiayaanFactory {

    private final Clock clock;

    /** @param clock sumber waktu riwayat status pembiayaan (sama dengan Clock service) */
    public PembiayaanFactory(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    /** @throws IllegalArgumentException untuk jenis akad yang belum didukung (musyarakah mutanaqisah, TOLERAN-56) */
    public Pembiayaan buatDari(Akad akad) {
        Objects.requireNonNull(akad, "akad");
        return switch (akad.getJenisAkad()) {
            case MUDHARABAH -> new PembiayaanMudharabah(akad, akad.getPlafon(), akad.getNisbah(),
                    akad.getMetode().buatStrategi(), clock);
            case MUSYARAKAH -> new PembiayaanMusyarakah(akad, akad.getPlafon(), akad.getNisbah(),
                    akad.getMetode().buatStrategi(), akad.getModalNasabah(), clock);
            case MUSYARAKAH_MUTANAQISAH -> throw new IllegalArgumentException(
                    "Musyarakah mutanaqisah belum didukung (TOLERAN-56).");
        };
    }
}
