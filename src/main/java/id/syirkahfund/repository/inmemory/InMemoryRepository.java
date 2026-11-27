package id.syirkahfund.repository.inmemory;

import id.syirkahfund.repository.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementasi Repository berbasis Map di memori; turunan hanya menentukan cara mengambil id entitas.
 * Dikerjakan di TOLERAN-26.
 *
 * @param <T>  tipe entitas
 * @param <ID> tipe id
 */
public abstract class InMemoryRepository<T, ID> implements Repository<T, ID> {

    protected final Map<ID, T> data = new LinkedHashMap<>();

    @Override
    public void simpan(T entitas) {
        throw new UnsupportedOperationException("TODO TOLERAN-26");
    }

    @Override
    public Optional<T> cariById(ID id) {
        throw new UnsupportedOperationException("TODO TOLERAN-26");
    }

    @Override
    public List<T> semua() {
        throw new UnsupportedOperationException("TODO TOLERAN-26");
    }

    protected abstract ID ambilId(T entitas);
}
