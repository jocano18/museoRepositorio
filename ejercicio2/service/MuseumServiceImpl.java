package service;

import model.Museum;
import repository.MuseumRepository;
import java.util.List;

public class MuseumServiceImpl implements MuseumService {
    private final MuseumRepository museumRepository;

    public MuseumServiceImpl(MuseumRepository museumRepository) {
        this.museumRepository = museumRepository;
    }

    @Override
    public void addMuseum(String name, String address) {
        Museum museum = new Museum(name, address);
        museumRepository.save(museum);
    }

    @Override
    public void updateMuseum(Museum museum) {
        museumRepository.update(museum);
    }

    @Override
    public void deleteMuseum(String id) {
        museumRepository.delete(id);
    }

    @Override
    public Museum findMuseumById(String id) {
        return museumRepository.findById(id).orElse(null);
    }

    @Override
    public List<Museum> getAllMuseums() {
        return museumRepository.findAll();
    }

    @Override
    public Museum findMuseumByName(String name) {
        return museumRepository.findByName(name).orElse(null);
    }
}
