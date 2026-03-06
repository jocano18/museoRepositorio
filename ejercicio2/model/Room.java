package model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Room {
    private final String id;
    private String name;
    private final List<Artwork> artworks;

    public Room(String name) {
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.artworks = new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Artwork> getArtworks() {
        return new ArrayList<>(artworks);
    }

    public void addArtwork(Artwork artwork) {
        this.artworks.add(artwork);
    }

    public void removeArtwork(Artwork artwork) {
        this.artworks.remove(artwork);
    }
}
