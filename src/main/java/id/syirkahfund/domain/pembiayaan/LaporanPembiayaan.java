package id.syirkahfund.domain.pembiayaan;

import java.util.Objects;

/**
 * Subjek validasi laporan bulanan: laporan baru beserta pembiayaan yang dilaporkan (VR-14, VR-43, VR-44).
 *
 * @param pembiayaan pembiayaan aktif yang dilaporkan
 * @param laporan    laporan usaha yang akan diproses
 */
public record LaporanPembiayaan(Pembiayaan pembiayaan, LaporanUsaha laporan) {
    public LaporanPembiayaan {
        Objects.requireNonNull(pembiayaan, "pembiayaan");
        Objects.requireNonNull(laporan, "laporan");
    }
}
