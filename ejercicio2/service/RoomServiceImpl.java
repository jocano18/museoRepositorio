package service;

import model.Artwork;
import model.Room;
import repository.ArtworkRepository;
import repository.RoomRepository;
import java.util.List;

public class RoomServiceImpl implements RoomService {
    private final RoomRepository roomRepository;
    private final ArtworkRepository artworkRepository;

    public RoomServiceImpl(RoomRepository roomRepository, 
                           ArtworkRepository artworkRepository) {
        this.roomRepository = roomRepository;
        this.artworkRepository = artworkRepository;
    }

    @Override
    public void addRoom(String name) {
        Room room = new Room(name);
        roomRepository.save(room);
    }

    @Override
    public void updateRoom(Room room) {
        roomRepository.update(room);
    }

    @Override
    public void deleteRoom(String id) {
        roomRepository.delete(id);
    }

    @Override
    public Room findRoomById(String id) {
        return roomRepository.findById(id).orElse(null);
    }

    @Override
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    @Override
    public void addArtworkToRoom(String roomId, String artworkId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + roomId));
        Artwork artwork = artworkRepository.findById(artworkId)
                .orElseThrow(() -> new IllegalArgumentException("Artwork not found: " + artworkId));
        room.addArtwork(artwork);
        roomRepository.update(room);
    }

    @Override
    public void removeArtworkFromRoom(String roomId, String artworkId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + roomId));
        Artwork artwork = artworkRepository.findById(artworkId)
                .orElseThrow(() -> new IllegalArgumentException("Artwork not found: " + artworkId));
        room.removeArtwork(artwork);
        roomRepository.update(room);
    }

    @Override
    public List<Artwork> getArtworksByRoom(String roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + roomId));
        return room.getArtworks();
    }
}
