package service;

import model.Restoration;
import java.time.LocalDate;
import java.util.List;

public interface RestorationService {
    void startRestoration(String artworkId, String typeOfRestoration, boolean isDamaged);
    void completeRestoration(String artworkId, LocalDate endDate);
    List<Restoration> getRestorationHistory(String artworkId);
    void processAutomaticRestorations();
}
