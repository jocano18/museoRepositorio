package service;

import model.Loan;
import model.Museum;
import java.time.LocalDate;
import java.util.List;

public interface LoanService {
    void requestLoan(String artworkId, String museumId, double fee,
                     LocalDate loanPeriodStart, LocalDate loanPeriodEnd);
    void completeLoan(String loanId);
    void cancelLoan(String loanId);
    Loan findLoanById(String id);
    List<Loan> getAllLoans();
    List<Loan> getPendingLoansForArtwork(String artworkId);
}
