package service;

import model.Artwork;
import model.ArtworkStatus;
import model.Painting;
import model.Sculpture;
import model.OtherObject;
import java.time.LocalDate;
import java.util.List;

public interface ArtworkService {
    void addPainting(String author, String period, double economicValue,
                     LocalDate creationDate, LocalDate entryDate,
                     String style, String technique);
    void addSculpture(String author, String period, double economicValue,
                      LocalDate creationDate, LocalDate entryDate,
                      String style, String material);
    void addOtherObject(String author, String period, double economicValue,
                        LocalDate creationDate, LocalDate entryDate);
    void updateArtwork(Artwork artwork);
    void deleteArtwork(String id);
    Artwork findArtworkById(String id);
    List<Artwork> getAllArtworks();
    List<Artwork> getArtworksByStatus(ArtworkStatus status);
    void bajaArtwork(String id);
    List<Artwork> getArtworksDadosDeBaja();
}
