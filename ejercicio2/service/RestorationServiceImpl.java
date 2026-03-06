package service;

import model.*;
import repository.ArtworkRepository;
import repository.LoanRepository;
import java.time.LocalDate;
import java.util.List;

public class RestorationServiceImpl implements RestorationService {
    private final ArtworkRepository artworkRepository;
    private final LoanRepository loanRepository;

    public RestorationServiceImpl(ArtworkRepository artworkRepository, 
                                   LoanRepository loanRepository) {
        this.artworkRepository = artworkRepository;
        this.loanRepository = loanRepository;
    }

    @Override
    public void startRestoration(String artworkId, String typeOfRestoration, boolean isDamaged) {
        Artwork artwork = artworkRepository.findById(artworkId)
                .orElseThrow(() -> new IllegalArgumentException("Artwork not found: " + artworkId));

        if (artwork.getStatus() == ArtworkStatus.IN_RESTORATION) {
            throw new IllegalStateException("Artwork is already in restoration");
        }

        if (artwork.getStatus() == ArtworkStatus.LOANED) {
            throw new IllegalStateException("Cannot start restoration: Artwork is currently loaned");
        }

        Restoration restoration = new Restoration(typeOfRestoration, LocalDate.now(), artworkId);
        artwork.addRestoration(restoration);
        artwork.setStatus(ArtworkStatus.IN_RESTORATION);
        artworkRepository.update(artwork);
    }

    @Override
    public void completeRestoration(String artworkId, LocalDate endDate) {
        Artwork artwork = artworkRepository.findById(artworkId)
                .orElseThrow(() -> new IllegalArgumentException("Artwork not found: " + artworkId));

        List<Restoration> history = artwork.getRestorationHistory();
        if (history.isEmpty()) {
            throw new IllegalStateException("No restoration in progress");
        }

        Restoration lastRestoration = history.get(history.size() - 1);
        if (lastRestoration.getEndDate() != null) {
            throw new IllegalStateException("Restoration already completed");
        }

        lastRestoration.setEndDate(endDate);
        artwork.setStatus(ArtworkStatus.EXHIBITED);
        artworkRepository.update(artwork);

        processNextLoanInQueue(artworkId);
    }

    @Override
    public List<Restoration> getRestorationHistory(String artworkId) {
        Artwork artwork = artworkRepository.findById(artworkId)
                .orElseThrow(() -> new IllegalArgumentException("Artwork not found: " + artworkId));
        return artwork.getRestorationHistory();
    }

    @Override
    public void processAutomaticRestorations() {
        List<Artwork> artworksNeedingRestoration = artworkRepository.findAllNeedingRestoration();
        for (Artwork artwork : artworksNeedingRestoration) {
            startRestoration(artwork.getId(), "Automatic 5-year maintenance", false);
        }
    }

    private void processNextLoanInQueue(String artworkId) {
        List<Loan> pendingLoans = loanRepository.findPendingByArtworkId(artworkId);
        if (!pendingLoans.isEmpty()) {
            Loan nextLoan = pendingLoans.get(0);
            nextLoan.setStatus(LoanStatus.ACTIVE);
            loanRepository.update(nextLoan);

            Artwork artwork = artworkRepository.findById(artworkId).orElse(null);
            if (artwork != null) {
                artwork.setStatus(ArtworkStatus.LOANED);
                artworkRepository.update(artwork);
            }
        }
    }
}
