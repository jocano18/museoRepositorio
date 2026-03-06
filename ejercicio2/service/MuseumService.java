package service;

import model.Museum;
import java.util.List;

public interface MuseumService {
    void addMuseum(String name, String address);
    void updateMuseum(Museum museum);
    void deleteMuseum(String id);
    Museum findMuseumById(String id);
    List<Museum> getAllMuseums();
    Museum findMuseumByName(String name);
}
