package id.syirkahfund.repository.inmemory;

import id.syirkahfund.domain.pembiayaan.Pembiayaan;
import id.syirkahfund.domain.pembiayaan.StatusPembiayaan;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.repository.PembiayaanRepository;

import java.util.List;

/**
 * Penyimpanan pembiayaan di memori.
 * Dikerjakan di TOLERAN-26.
 */
public class InMemoryPembiayaanRepository extends InMemoryRepository<Pembiayaan, String> implements PembiayaanRepository {

    @Override
    public List<Pembiayaan> cariByNasabah(Nasabah n) {
        return saring(p -> p.getAkad().getPengajuan().getNasabah().getId().equals(n.getId()));
    }

    /** Pembiayaan yang belum ditutup: AKTIF atau BERMASALAH. */
    @Override
    public List<Pembiayaan> cariAktif() {
        return saring(p -> p.getStatus() == StatusPembiayaan.AKTIF || p.getStatus() == StatusPembiayaan.BERMASALAH);
    }

    @Override
    protected String ambilId(Pembiayaan entitas) {
        return entitas.getId();
    }
}
