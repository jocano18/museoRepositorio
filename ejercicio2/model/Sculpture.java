package model;

import java.time.LocalDate;

public class Sculpture extends Artwork {
    private String style;
    private String material;

    public Sculpture(String author, String period, double economicValue,
                     LocalDate creationDate, LocalDate entryDate,
                     String style, String material) {
        super(author, period, economicValue, creationDate, entryDate);
        this.style = style;
        this.material = material;
    }

    public String getStyle() {
        return style;
    }

    public void setStyle(String style) {
        this.style = style;
    }

    public String getMaterial() {
        return material;
    }

    public void setMaterial(String material) {
        this.material = material;
    }

    @Override
    public String getArtworkType() {
        return "Sculpture";
    }
}
