package repository;

import model.Room;
import java.util.List;
import java.util.Optional;

public interface RoomRepository {
    void save(Room room);
    void update(Room room);
    void delete(String id);
    Optional<Room> findById(String id);
    List<Room> findAll();
    Optional<Room> findByName(String name);
}
