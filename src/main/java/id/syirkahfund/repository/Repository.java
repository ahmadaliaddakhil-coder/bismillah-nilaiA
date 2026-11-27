package id.syirkahfund.repository;

import java.util.List;
import java.util.Optional;

/**
 * Kontrak penyimpanan generik objek domain.
 * Dikerjakan di TOLERAN-26.
 *
 * @param <T>  tipe entitas
 * @param <ID> tipe id
 */
public interface Repository<T, ID> {

    void simpan(T entitas);

    Optional<T> cariById(ID id);

    List<T> semua();
}
