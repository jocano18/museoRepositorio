package service;

import model.Artwork;
import model.Room;
import java.util.List;

public interface RoomService {
    void addRoom(String name);
    void updateRoom(Room room);
    void deleteRoom(String id);
    Room findRoomById(String id);
    List<Room> getAllRooms();
    void addArtworkToRoom(String roomId, String artworkId);
    void removeArtworkFromRoom(String roomId, String artworkId);
    List<Artwork> getArtworksByRoom(String roomId);
}
