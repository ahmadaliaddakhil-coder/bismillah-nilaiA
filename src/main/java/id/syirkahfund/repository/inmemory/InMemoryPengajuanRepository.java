package id.syirkahfund.repository.inmemory;

import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengajuan.StatusPengajuan;
import id.syirkahfund.domain.pengguna.Nasabah;
import id.syirkahfund.repository.PengajuanRepository;

import java.util.List;

/**
 * Penyimpanan pengajuan di memori.
 * Dikerjakan di TOLERAN-26.
 */
public class InMemoryPengajuanRepository extends InMemoryRepository<Pengajuan, String> implements PengajuanRepository {

    @Override
    public List<Pengajuan> cariByStatus(StatusPengajuan s) {
        throw new UnsupportedOperationException("TODO TOLERAN-26");
    }

    @Override
    public List<Pengajuan> cariByNasabah(Nasabah n) {
        throw new UnsupportedOperationException("TODO TOLERAN-26");
    }

    @Override
    protected String ambilId(Pengajuan entitas) {
        return entitas.getId();
    }
}
