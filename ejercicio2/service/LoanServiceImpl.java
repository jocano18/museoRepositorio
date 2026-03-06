package service;

import model.*;
import repository.ArtworkRepository;
import repository.LoanRepository;
import repository.MuseumRepository;
import java.time.LocalDate;
import java.util.List;

public class LoanServiceImpl implements LoanService {
    private final LoanRepository loanRepository;
    private final ArtworkRepository artworkRepository;
    private final MuseumRepository museumRepository;

    public LoanServiceImpl(LoanRepository loanRepository,
                           ArtworkRepository artworkRepository,
                           MuseumRepository museumRepository) {
        this.loanRepository = loanRepository;
        this.artworkRepository = artworkRepository;
        this.museumRepository = museumRepository;
    }

    @Override
    public void requestLoan(String artworkId, String museumId, double fee,
                            LocalDate loanPeriodStart, LocalDate loanPeriodEnd) {
        Artwork artwork = artworkRepository.findById(artworkId)
                .orElseThrow(() -> new IllegalArgumentException("Artwork not found: " + artworkId));

        Museum museum = museumRepository.findById(museumId)
                .orElseThrow(() -> new IllegalArgumentException("Museum not found: " + museumId));

        Loan loan = new Loan(artworkId, museum, fee, loanPeriodStart, loanPeriodEnd);
        
        if (artwork.getStatus() == ArtworkStatus.LOANED) {
            loan.setStatus(LoanStatus.PENDING);
        } else if (artwork.getStatus() == ArtworkStatus.IN_RESTORATION) {
            throw new IllegalStateException("Cannot loan artwork in restoration");
        } else {
            loan.setStatus(LoanStatus.ACTIVE);
            artwork.setStatus(ArtworkStatus.LOANED);
            artworkRepository.update(artwork);
        }
        
        loanRepository.save(loan);
    }

    @Override
    public void completeLoan(String loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + loanId));

        loan.setStatus(LoanStatus.COMPLETED);
        loanRepository.update(loan);

        Artwork artwork = artworkRepository.findById(loan.getArtworkId()).orElse(null);
        if (artwork != null) {
            artwork.setStatus(ArtworkStatus.EXHIBITED);
            artworkRepository.update(artwork);
            processNextLoanInQueue(artwork.getId());
        }
    }

    @Override
    public void cancelLoan(String loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new IllegalArgumentException("Loan not found: " + loanId));

        loan.setStatus(LoanStatus.CANCELLED);
        loanRepository.update(loan);

        if (loan.getStatus() == LoanStatus.ACTIVE) {
            Artwork artwork = artworkRepository.findById(loan.getArtworkId()).orElse(null);
            if (artwork != null) {
                artwork.setStatus(ArtworkStatus.EXHIBITED);
                artworkRepository.update(artwork);
            }
        }
    }

    @Override
    public Loan findLoanById(String id) {
        return loanRepository.findById(id).orElse(null);
    }

    @Override
    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    @Override
    public List<Loan> getPendingLoansForArtwork(String artworkId) {
        return loanRepository.findPendingByArtworkId(artworkId);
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
