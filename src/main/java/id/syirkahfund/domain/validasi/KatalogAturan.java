package id.syirkahfund.domain.validasi;

import id.syirkahfund.domain.nasabah.Usaha;
import id.syirkahfund.domain.pembiayaan.LaporanUsaha;
import id.syirkahfund.domain.pengajuan.Pengajuan;
import id.syirkahfund.domain.pengguna.Nasabah;

/**
 * Pendaftaran seluruh kelas aturan VR ke pipeline per objek; satu-satunya tempat aturan dirakit.
 * Dikerjakan di TOLERAN-38.
 */
public class KatalogAturan {

    public PipelineValidasi<Nasabah> untukNasabah() {
        throw new UnsupportedOperationException("TODO TOLERAN-38");
    }

    public PipelineValidasi<Usaha> untukUsaha() {
        throw new UnsupportedOperationException("TODO TOLERAN-38");
    }

    public PipelineValidasi<Pengajuan> untukPengajuan() {
        throw new UnsupportedOperationException("TODO TOLERAN-38");
    }

    public PipelineValidasi<Pengajuan> untukAnalisis() {
        throw new UnsupportedOperationException("TODO TOLERAN-38");
    }

    public PipelineValidasi<LaporanUsaha> untukLaporan() {
        throw new UnsupportedOperationException("TODO TOLERAN-38");
    }
}
