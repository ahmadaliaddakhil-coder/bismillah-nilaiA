package id.syirkahfund.domain.validasi.aturan;

import id.syirkahfund.domain.pembiayaan.KasusKerugian;
import id.syirkahfund.domain.pengguna.AnggotaKomite;
import id.syirkahfund.domain.validasi.AturanDasar;
import id.syirkahfund.domain.validasi.KonteksValidasi;
import id.syirkahfund.domain.validasi.LevelValidasi;
import id.syirkahfund.domain.validasi.Pelanggaran;
import id.syirkahfund.domain.validasi.TingkatKeparahan;

import java.util.List;

/**
 * VR-36 (L4, ERROR): kerugian dibebankan ke nasabah (dan jaminan dieksekusi) hanya jika komite memutuskan
 * nasabah lalai/melanggar akad; keputusan lalai hanya sah bila dicatat oleh anggota komite.
 */
public class VR36KerugianKeNasabah extends AturanDasar<KasusKerugian> {

    public VR36KerugianKeNasabah() {
        super("VR-36", LevelValidasi.L4_SYARIAH);
    }

    @Override
    public List<Pelanggaran> periksa(KasusKerugian objek, KonteksValidasi konteks) {
        if (!objek.nasabahLalai() || konteks.pengguna() instanceof AnggotaKomite) {
            return lulus();
        }
        return gagal(TingkatKeparahan.ERROR, "nasabahLalai", "Kerugian " + objek.rugi().format() + " hanya boleh dibebankan ke nasabah "
                + "jika komite memutuskan nasabah lalai; pengguna saat ini bukan anggota komite.");
    }
}
