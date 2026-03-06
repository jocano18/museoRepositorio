package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public abstract class Artwork {
    private final String id;
    private String author;
    private String period;
    private double economicValue;
    private LocalDate creationDate;
    private LocalDate entryDate;
    private ArtworkStatus status;
    private final List<Restoration> restorationHistory;

    public Artwork(String author, String period, double economicValue, 
                   LocalDate creationDate, LocalDate entryDate) {
        this.id = UUID.randomUUID().toString();
        this.author = author;
        this.period = period;
        this.economicValue = economicValue;
        this.creationDate = creationDate;
        this.entryDate = entryDate;
        this.status = ArtworkStatus.EXHIBITED;
        this.restorationHistory = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getPeriod() {
        return period;
    }

    public void setPeriod(String period) {
        this.period = period;
    }

    public double getEconomicValue() {
        return economicValue;
    }

    public void setEconomicValue(double economicValue) {
        this.economicValue = economicValue;
    }

    public LocalDate getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(LocalDate creationDate) {
        this.creationDate = creationDate;
    }

    public LocalDate getEntryDate() {
        return entryDate;
    }

    public void setEntryDate(LocalDate entryDate) {
        this.entryDate = entryDate;
    }

    public ArtworkStatus getStatus() {
        return status;
    }

    public void setStatus(ArtworkStatus status) {
        this.status = status;
    }

    public List<Restoration> getRestorationHistory() {
        return Collections.unmodifiableList(restorationHistory);
    }

    public void addRestoration(Restoration restoration) {
        this.restorationHistory.add(restoration);
        Collections.sort(restorationHistory, (r1, r2) -> 
            r1.getStartDate().compareTo(r2.getStartDate()));
    }

    public boolean needsRestoration() {
        if (restorationHistory.isEmpty()) {
            return LocalDate.now().minusYears(5).isAfter(entryDate);
        }
        Restoration lastRestoration = restorationHistory.get(restorationHistory.size() - 1);
        return LocalDate.now().minusYears(5).isAfter(lastRestoration.getEndDate());
    }

    public abstract String getArtworkType();
}
