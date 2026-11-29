package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.common.Money;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Satu baris jadwal setoran pokok bulanan.
 */
public class JadwalSetoran {

    private final int ke;
    private final LocalDate jatuhTempo;
    private final Money pokok;
    private boolean lunas;

    public JadwalSetoran(int ke, LocalDate jatuhTempo, Money pokok) {
        this.ke = ke;
        this.jatuhTempo = Objects.requireNonNull(jatuhTempo, "jatuhTempo");
        this.pokok = Objects.requireNonNull(pokok, "pokok");
        this.lunas = false;
    }

    public int getKe() {
        return ke;
    }

    public LocalDate getJatuhTempo() {
        return jatuhTempo;
    }

    public Money getPokok() {
        return pokok;
    }

    public boolean isLunas() {
        return lunas;
    }

    /** Dipanggil Pembiayaan saat akumulasi setoran pokok menutup baris ini. */
    void tandaiLunas() {
        this.lunas = true;
    }
}
