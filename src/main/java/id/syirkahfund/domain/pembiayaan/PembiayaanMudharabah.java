package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.bagihasil.MetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pengajuan.Akad;

/**
 * Mudharabah: modal 100% bank, nasabah mengelola; kerugian ditanggung bank kecuali nasabah lalai.
 * Dikerjakan di TOLERAN-20.
 */
public class PembiayaanMudharabah extends Pembiayaan {

    public PembiayaanMudharabah(Akad akad, Money modalBank, Nisbah nisbah, MetodeBagiHasil metode) {
        super(akad, modalBank, nisbah, metode);
    }

    @Override
    public PembagianKerugian tanggungKerugian(Money rugi, boolean nasabahLalai) {
        throw new UnsupportedOperationException("TODO TOLERAN-20");
    }

    @Override
    public JenisAkad getJenisAkad() {
        return JenisAkad.MUDHARABAH;
    }
}
