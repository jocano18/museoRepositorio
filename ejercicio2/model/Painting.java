package model;

import java.time.LocalDate;

public class Painting extends Artwork {
    private String style;
    private String technique;

    public Painting(String author, String period, double economicValue,
                    LocalDate creationDate, LocalDate entryDate,
                    String style, String technique) {
        super(author, period, economicValue, creationDate, entryDate);
        this.style = style;
        this.technique = technique;
    }

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }

    public String getTechnique() {
        return technique;
    }

    public void setTechnique(String technique) {
        this.technique = technique;
    }

    @Override
    public String getArtworkType() {
        return "Painting";
    }
}
