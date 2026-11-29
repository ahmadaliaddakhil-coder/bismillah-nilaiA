package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.bagihasil.MetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pengajuan.Akad;

import java.time.Clock;

/**
 * Mudharabah: modal 100% bank, nasabah mengelola; kerugian ditanggung bank kecuali komite memutuskan nasabah lalai.
 */
public class PembiayaanMudharabah extends Pembiayaan {

    public PembiayaanMudharabah(Akad akad, Money modalBank, Nisbah nisbah, MetodeBagiHasil metode, Clock clock) {
        super(akad, modalBank, nisbah, metode, clock);
    }

    /** Tidak lalai → seluruh rugi ke bank (pemilik modal); lalai/melanggar akad → seluruh rugi ke nasabah. */
    @Override
    public PembagianKerugian tanggungKerugian(Money rugi, boolean nasabahLalai) {
        pastikanRugiPositif(rugi);
        return nasabahLalai
                ? new PembagianKerugian(rugi, Money.NOL, rugi, true)
                : new PembagianKerugian(rugi, rugi, Money.NOL, false);
    }

    @Override
    public JenisAkad getJenisAkad() {
        return JenisAkad.MUDHARABAH;
    }
}
