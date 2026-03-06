package repository;

import model.Artwork;
import model.ArtworkStatus;
import java.util.List;
import java.util.Optional;

public interface ArtworkRepository {
    void save(Artwork artwork);
    void update(Artwork artwork);
    void delete(String id);
    Optional<Artwork> findById(String id);
    List<Artwork> findAll();
    List<Artwork> findByStatus(ArtworkStatus status);
    List<Artwork> findAllNeedingRestoration();
}
