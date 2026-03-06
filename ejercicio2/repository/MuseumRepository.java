package repository;

import model.Museum;
import java.util.List;
import java.util.Optional;

public interface MuseumRepository {
    void save(Museum museum);
    void update(Museum museum);
    void delete(String id);
    Optional<Museum> findById(String id);
    List<Museum> findAll();
    Optional<Museum> findByName(String name);
}
