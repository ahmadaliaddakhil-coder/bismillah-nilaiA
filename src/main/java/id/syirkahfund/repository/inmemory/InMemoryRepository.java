package id.syirkahfund.repository.inmemory;

import id.syirkahfund.repository.Repository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;

/**
 * Implementasi Repository berbasis Map di memori; turunan hanya menentukan cara mengambil id entitas.
 *
 * @param <T>  tipe entitas
 * @param <ID> tipe id
 */
public abstract class InMemoryRepository<T, ID> implements Repository<T, ID> {

    protected final Map<ID, T> data = new LinkedHashMap<>();

    @Override
    public void simpan(T entitas) {
        Objects.requireNonNull(entitas, "entitas");
        data.put(ambilId(entitas), entitas);
    }

    @Override
    public Optional<T> cariById(ID id) {
        return Optional.ofNullable(data.get(id));
    }

    @Override
    public List<T> semua() {
        return List.copyOf(data.values());
    }

    /** Entitas yang memenuhi syarat, sesuai urutan penyimpanan. */
    protected List<T> saring(Predicate<T> syarat) {
        return data.values().stream().filter(syarat).toList();
    }

    protected abstract ID ambilId(T entitas);
}
