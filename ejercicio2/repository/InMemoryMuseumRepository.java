package repository;

import model.Museum;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryMuseumRepository implements MuseumRepository {
    private final Map<String, Museum> storage = new ConcurrentHashMap<>();

    @Override
    public void save(Museum museum) {
        storage.put(museum.getId(), museum);
    }

    @Override
    public void update(Museum museum) {
        storage.put(museum.getId(), museum);
    }

    @Override
    public void delete(String id) {
        storage.remove(id);
    }

    @Override
    public Optional<Museum> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Museum> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Museum> findByName(String name) {
        return storage.values().stream()
                .filter(m -> m.getName().equals(name))
                .findFirst();
    }
}
