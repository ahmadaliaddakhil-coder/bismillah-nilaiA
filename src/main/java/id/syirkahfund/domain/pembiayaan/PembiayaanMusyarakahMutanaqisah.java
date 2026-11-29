package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.bagihasil.MetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pengajuan.Akad;

import java.math.BigDecimal;
import java.time.Clock;

/**
 * Musyarakah menurun: setiap setoran pokok mengalihkan porsi modal bank ke nasabah. Opsional (nice-to-have).
 * Dikerjakan di TOLERAN-56.
 */
public class PembiayaanMusyarakahMutanaqisah extends PembiayaanMusyarakah {

    public PembiayaanMusyarakahMutanaqisah(Akad akad, Money modalBank, Nisbah nisbah, MetodeBagiHasil metode,
                                           Money modalNasabah, Clock clock) {
        super(akad, modalBank, nisbah, metode, modalNasabah, clock);
    }

    @Override
    public void terimaSetoran(Setoran setoran) {
        throw new UnsupportedOperationException("TODO TOLERAN-56");
    }

    @Override
    public BigDecimal porsiModalBank() {
        throw new UnsupportedOperationException("TODO TOLERAN-56");
    }

    @Override
    public JenisAkad getJenisAkad() {
        return JenisAkad.MUSYARAKAH_MUTANAQISAH;
    }
}
