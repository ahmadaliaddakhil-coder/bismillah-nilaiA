package id.syirkahfund.domain.pembiayaan;

import id.syirkahfund.domain.bagihasil.MetodeBagiHasil;
import id.syirkahfund.domain.common.Money;
import id.syirkahfund.domain.common.Nisbah;
import id.syirkahfund.domain.pengajuan.Akad;

import java.math.BigDecimal;
import java.time.Clock;
import java.util.Objects;

/**
 * Musyarakah: bank dan nasabah sama-sama menyetor modal; untung dibagi sesuai nisbah (boleh berbeda dari porsi
 * modal), rugi dibagi sesuai porsi modal.
 */
public class PembiayaanMusyarakah extends Pembiayaan {

    protected final Money modalNasabah;

    public PembiayaanMusyarakah(Akad akad, Money modalBank, Nisbah nisbah, MetodeBagiHasil metode,
                                Money modalNasabah, Clock clock) {
        super(akad, modalBank, nisbah, metode, clock);
        this.modalNasabah = Objects.requireNonNull(modalNasabah, "modalNasabah");
    }

    /** modalBank / (modalBank + modalNasabah), pecahan scale 4. */
    public BigDecimal porsiModalBank() {
        return modalBank.rasioTerhadap(modalBank.tambah(modalNasabah));
    }

    /** 1 − porsiModalBank, pecahan scale 4. */
    public BigDecimal porsiModalNasabah() {
        return BigDecimal.ONE.subtract(porsiModalBank());
    }

    /**
     * Rugi dibagi sesuai porsi modal (bagian nasabah = rugi − bagian bank agar tidak ada selisih pembulatan).
     * Flag kelalaian dicatat di hasil untuk keperluan eksekusi jaminan (VR-36).
     */
    @Override
    public PembagianKerugian tanggungKerugian(Money rugi, boolean nasabahLalai) {
        pastikanRugiPositif(rugi);
        Money bank = rugi.kali(porsiModalBank());
        return new PembagianKerugian(rugi, bank, rugi.kurang(bank), nasabahLalai);
    }

    @Override
    public JenisAkad getJenisAkad() {
        return JenisAkad.MUSYARAKAH;
    }

    public Money getModalNasabah() {
        return modalNasabah;
    }
}
