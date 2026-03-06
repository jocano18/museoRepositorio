package model;

import java.time.LocalDate;
import java.util.UUID;

public class Restoration {
    private final String id;
    private String typeOfRestoration;
    private LocalDate startDate;
    private LocalDate endDate;
    private final String artworkId;

    public Restoration(String typeOfRestoration, LocalDate startDate, String artworkId) {
        this.id = UUID.randomUUID().toString();
        this.typeOfRestoration = typeOfRestoration;
        this.startDate = startDate;
        this.artworkId = artworkId;
    }

    public String getId() {
        return id;
    }

    public String getTypeOfRestoration() {
        return typeOfRestoration;
    }

    public void setTypeOfRestoration(String typeOfRestoration) {
        this.typeOfRestoration = typeOfRestoration;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public String getArtworkId() {
        return artworkId;
    }
}
