package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.bagihasil.MetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pengajuan.Akad;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Musyarakah: bank dan nasabah sama-sama menyetor modal; untung dibagi sesuai nisbah, rugi sesuai porsi modal.
 * Dikerjakan di TOLERAN-20.
 */
public class PembiayaanMusyarakah extends Pembiayaan {

    protected final Money modalNasabah;

    public PembiayaanMusyarakah(Akad akad, Money modalBank, Nisbah nisbah, MetodeBagiHasil metode,
                                Money modalNasabah) {
        super(akad, modalBank, nisbah, metode);
        this.modalNasabah = Objects.requireNonNull(modalNasabah, "modalNasabah");
    }

    /** modalBank / (modalBank + modalNasabah), pecahan scale 4. */
    public BigDecimal porsiModalBank() {
        throw new UnsupportedOperationException("TODO TOLERAN-20");
    }

    public BigDecimal porsiModalNasabah() {
        throw new UnsupportedOperationException("TODO TOLERAN-20");
    }

    @Override
    public PembagianKerugian tanggungKerugian(Money rugi, boolean nasabahLalai) {
        throw new UnsupportedOperationException("TODO TOLERAN-20");
    }

    @Override
    public JenisAkad getJenisAkad() {
        return JenisAkad.MUSYARAKAH;
    }

    public Money getModalNasabah() {
        return modalNasabah;
    }
}
