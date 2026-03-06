package repository;

import model.Loan;
import model.LoanStatus;
import java.util.List;
import java.util.Optional;

public interface LoanRepository {
    void save(Loan loan);
    void update(Loan loan);
    void delete(String id);
    Optional<Loan> findById(String id);
    List<Loan> findAll();
    List<Loan> findByArtworkId(String artworkId);
    List<Loan> findPendingByArtworkId(String artworkId);
    List<Loan> findByStatus(LoanStatus status);
}
