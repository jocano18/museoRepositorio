package repository;

import model.Room;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryRoomRepository implements RoomRepository {
    private final Map<String, Room> storage = new ConcurrentHashMap<>();

    @Override
    public void save(Room room) {
        storage.put(room.getId(), room);
    }

    @Override
    public void update(Room room) {
        storage.put(room.getId(), room);
    }

    @Override
    public void delete(String id) {
        storage.remove(id);
    }

    @Override
    public Optional<Room> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Room> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Optional<Room> findByName(String name) {
        return storage.values().stream()
                .filter(r -> r.getName().equals(name))
                .findFirst();
    }
}
