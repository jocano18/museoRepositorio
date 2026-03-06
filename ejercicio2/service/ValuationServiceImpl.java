package service;

import repository.ArtworkRepository;

public class ValuationServiceImpl implements ValuationService {
    private final ArtworkRepository artworkRepository;

    public ValuationServiceImpl(ArtworkRepository artworkRepository) {
        this.artworkRepository = artworkRepository;
    }

    @Override
    public double calculateTotalValuation() {
        return artworkRepository.findAll().stream()
                .mapToDouble(artwork -> artwork.getEconomicValue())
                .sum();
    }
}
