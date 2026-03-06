package model;

import java.time.LocalDate;

public class OtherObject extends Artwork {

    public OtherObject(String author, String period, double economicValue,
                       LocalDate creationDate, LocalDate entryDate) {
        super(author, period, economicValue, creationDate, entryDate);
    }

    @Override
    public String getArtworkType() {
        return "OtherObject";
    }
}
