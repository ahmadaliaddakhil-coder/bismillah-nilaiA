package id.syirkahfund.repository.inmemory;

import id.syirkahfund.domain.pembiayaan.Pembiayaan;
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
        throw new UnsupportedOperationException("TODO TOLERAN-26");
    }

    @Override
    public List<Pembiayaan> cariAktif() {
        throw new UnsupportedOperationException("TODO TOLERAN-26");
    }

    @Override
    protected String ambilId(Pembiayaan entitas) {
        return entitas.getId();
    }
}
