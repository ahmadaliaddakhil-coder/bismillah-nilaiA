package id.syirkahfund.domain.pengajuan;

import id.syirkahfund.domain.bagihasil.JenisMetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pengguna.AnggotaKomite;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Keputusan satu anggota komite atas pengajuan; pemutus bertipe AnggotaKomite (maker-checker, VR-40).
 * Dikerjakan di TOLERAN-30.
 */
public class KeputusanKomite {

    private final AnggotaKomite pemutus;
    private final LocalDateTime waktu;
    private final HasilKeputusan hasil;
    private final Money plafonFinal;
    private final Nisbah nisbahFinal;
    private final JenisMetodeBagiHasil metode;
    private final String alasan;

    /** plafonFinal, nisbahFinal, metode boleh null bila hasil bukan SETUJU. */
    public KeputusanKomite(AnggotaKomite pemutus, LocalDateTime waktu, HasilKeputusan hasil, Money plafonFinal,
                           Nisbah nisbahFinal, JenisMetodeBagiHasil metode, String alasan) {
        this.pemutus = Objects.requireNonNull(pemutus, "pemutus");
        this.waktu = Objects.requireNonNull(waktu, "waktu");
        this.hasil = Objects.requireNonNull(hasil, "hasil");
        this.plafonFinal = plafonFinal;
        this.nisbahFinal = nisbahFinal;
        this.metode = metode;
        this.alasan = alasan;
    }

    public AnggotaKomite getPemutus() {
        return pemutus;
    }

    public LocalDateTime getWaktu() {
        return waktu;
    }

    public HasilKeputusan getHasil() {
        return hasil;
    }

    public Money getPlafonFinal() {
        return plafonFinal;
    }

    public Nisbah getNisbahFinal() {
        return nisbahFinal;
    }

    public JenisMetodeBagiHasil getMetode() {
        return metode;
    }

    public String getAlasan() {
        return alasan;
    }
}
