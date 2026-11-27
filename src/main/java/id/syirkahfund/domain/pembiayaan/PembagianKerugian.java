package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.common.Money;

import java.util.Objects;

/**
 * Hasil pembagian kerugian: mudharabah ditanggung bank kecuali nasabah lalai; musyarakah sesuai porsi modal.
 * Dikerjakan di TOLERAN-21.
 */
public class PembagianKerugian {

    private final Money totalRugi;
    private final Money tanggunganBank;
    private final Money tanggunganNasabah;
    private final boolean nasabahLalai;

    public PembagianKerugian(Money totalRugi, Money tanggunganBank, Money tanggunganNasabah, boolean nasabahLalai) {
        this.totalRugi = Objects.requireNonNull(totalRugi, "totalRugi");
        this.tanggunganBank = Objects.requireNonNull(tanggunganBank, "tanggunganBank");
        this.tanggunganNasabah = Objects.requireNonNull(tanggunganNasabah, "tanggunganNasabah");
        this.nasabahLalai = nasabahLalai;
    }

    public Money getTotalRugi() {
        return totalRugi;
    }

    public Money getTanggunganBank() {
        return tanggunganBank;
    }

    public Money getTanggunganNasabah() {
        return tanggunganNasabah;
    }

    public boolean isNasabahLalai() {
        return nasabahLalai;
    }
}
