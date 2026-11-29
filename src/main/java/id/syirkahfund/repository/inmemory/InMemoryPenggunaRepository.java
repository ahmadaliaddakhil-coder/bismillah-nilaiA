package id.syirkahfund.repository.inmemory;

import id.syirkahfund.domain.pengguna.Pengguna;
import id.syirkahfund.repository.PenggunaRepository;

import java.util.Optional;

/**
 * Penyimpanan pengguna di memori.
 * Dikerjakan di TOLERAN-26.
 */
public class InMemoryPenggunaRepository extends InMemoryRepository<Pengguna, String> implements PenggunaRepository {

    @Override
    public Optional<Pengguna> cariByUsername(String username) {
        return data.values().stream().filter(p -> p.getUsername().equalsIgnoreCase(username)).findFirst();
    }

    @Override
    protected String ambilId(Pengguna entitas) {
        return entitas.getId();
    }
}
