package repository;

import model.Artwork;
import model.ArtworkStatus;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryArtworkRepository implements ArtworkRepository {
    private final Map<String, Artwork> storage = new ConcurrentHashMap<>();

    @Override
    public void save(Artwork artwork) {
        storage.put(artwork.getId(), artwork);
    }

    @Override
    public void update(Artwork artwork) {
        storage.put(artwork.getId(), artwork);
    }

    @Override
    public void delete(String id) {
        storage.remove(id);
    }

    @Override
    public Optional<Artwork> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Artwork> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Artwork> findByStatus(ArtworkStatus status) {
        return storage.values().stream()
                .filter(a -> a.getStatus() == status)
                .collect(Collectors.toList());
    }

    @Override
    public List<Artwork> findAllNeedingRestoration() {
        return storage.values().stream()
                .filter(Artwork::needsRestoration)
                .filter(a -> a.getStatus() != ArtworkStatus.IN_RESTORATION)
                .collect(Collectors.toList());
    }
}
