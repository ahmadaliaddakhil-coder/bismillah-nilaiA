package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.common.NomorTelepon;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-03 (L1, ERROR): nomor HP diawali 08 atau +628, 10–13 digit.
 * Logika format berada di {@link NomorTelepon#periksaFormat(String)}.
 */
public class VR03FormatTelepon extends AturanDasar<Nasabah> {

    public VR03FormatTelepon() {
        super("VR-03", LevelValidasi.L1_FORMAT);
    }

    @Override
    public List<Pelanggaran> periksa(Nasabah objek, KonteksValidasi konteks) {
        return NomorTelepon.periksaFormat(objek.getTelepon().getNilai())
                .map(pesan -> gagal(TingkatKeparahan.ERROR, "telepon", pesan))
                .orElseGet(this::lulus);
    }
}
