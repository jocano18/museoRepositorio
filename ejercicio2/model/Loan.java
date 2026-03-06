package model;

import java.time.LocalDate;
import java.util.UUID;

public class Loan {
    private final String id;
    private final String artworkId;
    private final Museum targetMuseum;
    private final double fee;
    private final LocalDate loanPeriodStart;
    private final LocalDate loanPeriodEnd;
    private LoanStatus status;
    private final LocalDate requestDate;

    public Loan(String artworkId, Museum targetMuseum, double fee,
                LocalDate loanPeriodStart, LocalDate loanPeriodEnd) {
        this.id = UUID.randomUUID().toString();
        this.artworkId = artworkId;
        this.targetMuseum = targetMuseum;
        this.fee = fee;
        this.loanPeriodStart = loanPeriodStart;
        this.loanPeriodEnd = loanPeriodEnd;
        this.status = LoanStatus.PENDING;
        this.requestDate = LocalDate.now();
    }

    public String getId() {
        return id;
    }

    public String getArtworkId() {
        return artworkId;
    }

    public Museum getTargetMuseum() {
        return targetMuseum;
    }

    public double getFee() {
        return fee;
    }

    public LocalDate getLoanPeriodStart() {
        return loanPeriodStart;
    }

    public LocalDate getLoanPeriodEnd() {
        return loanPeriodEnd;
    }

    public LoanStatus getStatus() {
        return status;
    }

    public void setStatus(LoanStatus status) {
        this.status = status;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }
}
