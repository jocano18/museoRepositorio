package service;

import model.*;
import repository.ArtworkRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class ArtworkServiceImpl implements ArtworkService {
    private final ArtworkRepository artworkRepository;

    public ArtworkServiceImpl(ArtworkRepository artworkRepository) {
        this.artworkRepository = artworkRepository;
    }

    @Override
    public void addPainting(String author, String period, double economicValue,
                            LocalDate creationDate, LocalDate entryDate,
                            String style, String technique) {
        Painting painting = new Painting(author, period, economicValue,
                creationDate, entryDate, style, technique);
        artworkRepository.save(painting);
    }

    @Override
    public void addSculpture(String author, String period, double economicValue,
                             LocalDate creationDate, LocalDate entryDate,
                             String style, String material) {
        Sculpture sculpture = new Sculpture(author, period, economicValue,
                creationDate, entryDate, style, material);
        artworkRepository.save(sculpture);
    }

    @Override
    public void addOtherObject(String author, String period, double economicValue,
                                LocalDate creationDate, LocalDate entryDate) {
        OtherObject otherObject = new OtherObject(author, period, economicValue,
                creationDate, entryDate);
        artworkRepository.save(otherObject);
    }

    @Override
    public void updateArtwork(Artwork artwork) {
        artworkRepository.update(artwork);
    }

    @Override
    public void deleteArtwork(String id) {
        artworkRepository.delete(id);
    }

    @Override
    public Artwork findArtworkById(String id) {
        return artworkRepository.findById(id).orElse(null);
    }

    @Override
    public List<Artwork> getAllArtworks() {
        return artworkRepository.findAll();
    }

    @Override
    public List<Artwork> getArtworksByStatus(ArtworkStatus status) {
        return artworkRepository.findByStatus(status);
    }

    @Override
    public void bajaArtwork(String id) {
        System.out.println("Intentando dar de baja obra con ID: " + id);
        Artwork artwork = findArtworkById(id);
        if (artwork == null) {
            throw new IllegalArgumentException("Obra no encontrada con ID: " + id);
        }
        System.out.println("Obra encontrada: " + artwork.getAuthor() + ", Estado actual: " + artwork.getStatus());
        if (artwork.getStatus() == ArtworkStatus.LOANED) {
            throw new IllegalStateException("No se puede dar de baja una obra prestada");
        }
        artwork.setStatus(ArtworkStatus.DADA_DE_BAJA);
        System.out.println("Nuevo estado: " + artwork.getStatus());
        artworkRepository.update(artwork);
        System.out.println("Obra actualizada en repositorio");
    }

    @Override
    public List<Artwork> getArtworksDadosDeBaja() {
        return artworkRepository.findByStatus(ArtworkStatus.DADA_DE_BAJA);
    }
}
