package com.library.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "loans")
public class Loan {

    public static final BigDecimal FINE_PER_DAY = new BigDecimal("0.50");

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "book_id")
    private Book book;

    @ManyToOne(optional = false)
    @JoinColumn(name = "member_id")
    private Member member;

    @Column(nullable = false)
    private LocalDate issuedAt;

    @Column(nullable = false)
    private LocalDate dueDate;

    private LocalDate returnedAt;

    @Column(precision = 10, scale = 2)
    private BigDecimal fine;

    public Loan() {}

    public Loan(Book book, Member member, LocalDate issuedAt, LocalDate dueDate) {
        this.book = book;
        this.member = member;
        this.issuedAt = issuedAt;
        this.dueDate = dueDate;
    }

    public Long getId() { return id; }
    public Book getBook() { return book; }
    public Member getMember() { return member; }
    public LocalDate getIssuedAt() { return issuedAt; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnedAt() { return returnedAt; }
    public void setReturnedAt(LocalDate returnedAt) { this.returnedAt = returnedAt; }
    public void setFine(BigDecimal fine) { this.fine = fine; }

    public boolean isReturned() { return returnedAt != null; }
    public boolean isOverdue() { return returnedAt == null && LocalDate.now().isAfter(dueDate); }
    public String getStatus() { return isReturned() ? "returned" : isOverdue() ? "overdue" : "active"; }

    /** Stored fine for returned loans; running fine for overdue active loans. */
    public BigDecimal getFineAmount() {
        if (isReturned()) return fine == null ? BigDecimal.ZERO : fine;
        return calcFine(dueDate, LocalDate.now());
    }

    public static BigDecimal calcFine(LocalDate due, LocalDate until) {
        long days = ChronoUnit.DAYS.between(due, until);
        return days > 0 ? FINE_PER_DAY.multiply(BigDecimal.valueOf(days)) : BigDecimal.ZERO.setScale(2);
    }
}
