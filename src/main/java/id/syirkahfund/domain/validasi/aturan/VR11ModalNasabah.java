package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.pembiayaan.JenisAkad;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.ArrayList;
import java.util.List;

/**
 * VR-11 (L2, ERROR): mudharabah → modal nasabah = Rp0 (modal 100% bank);
 * musyarakah → modal nasabah &gt; Rp0 dan sumber modal diisi.
 */
public class VR11ModalNasabah extends AturanDasar<Pengajuan> {

    public VR11ModalNasabah() {
        super("VR-11", LevelValidasi.L2_KONSISTENSI);
    }

    @Override
    public List<Pelanggaran> periksa(Pengajuan objek, KonteksValidasi konteks) {
        Money modal = objek.getModalNasabah();
        if (objek.getJenisAkad() == JenisAkad.MUDHARABAH) {
            return modal.isNol() ? lulus() : gagal(TingkatKeparahan.ERROR, "modalNasabah", "Mudharabah: modal 100% dari bank, "
                    + "modal nasabah harus Rp0 (saat ini " + modal.format() + ").");
        }
        List<Pelanggaran> hasil = new ArrayList<>();
        if (modal.isNol() || modal.isNegatif()) {
            hasil.add(langgar(TingkatKeparahan.ERROR, "modalNasabah", "Musyarakah: modal nasabah wajib lebih dari Rp0 (saat ini "
                    + modal.format() + ")."));
        }
        String sumber = objek.getSumberModalNasabah();
        if (sumber == null || sumber.isBlank()) {
            hasil.add(langgar(TingkatKeparahan.ERROR, "sumberModalNasabah", "Musyarakah: sumber modal nasabah wajib diisi."));
        }
        return hasil;
    }
}
