package repository;

import model.User;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    void save(User user);
    void update(User user);
    void delete(String id);
    Optional<User> findById(String id);
    List<User> findAll();
    Optional<User> findByUsername(String username);
}
