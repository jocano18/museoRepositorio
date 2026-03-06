package repository;

import model.Loan;
import model.LoanStatus;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class InMemoryLoanRepository implements LoanRepository {
    private final Map<String, Loan> storage = new ConcurrentHashMap<>();

    @Override
    public void save(Loan loan) {
        storage.put(loan.getId(), loan);
    }

    @Override
    public void update(Loan loan) {
        storage.put(loan.getId(), loan);
    }

    @Override
    public void delete(String id) {
        storage.remove(id);
    }

    @Override
    public Optional<Loan> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Loan> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public List<Loan> findByArtworkId(String artworkId) {
        return storage.values().stream()
                .filter(l -> l.getArtworkId().equals(artworkId))
                .sorted(Comparator.comparing(Loan::getRequestDate))
                .collect(Collectors.toList());
    }

    @Override
    public List<Loan> findPendingByArtworkId(String artworkId) {
        return storage.values().stream()
                .filter(l -> l.getArtworkId().equals(artworkId))
                .filter(l -> l.getStatus() == LoanStatus.PENDING)
                .sorted(Comparator.comparing(Loan::getRequestDate))
                .collect(Collectors.toList());
    }

    @Override
    public List<Loan> findByStatus(LoanStatus status) {
        return storage.values().stream()
                .filter(l -> l.getStatus() == status)
                .collect(Collectors.toList());
    }
}
