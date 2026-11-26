package com.library.service;

import com.library.model.Book;
import com.library.model.Loan;
import com.library.model.Member;
import com.library.repository.BookRepository;
import com.library.repository.LoanRepository;
import com.library.repository.MemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class LibraryService {

    public static final int LOAN_DAYS = 14;
    public static final int MAX_LOANS_PER_MEMBER = 3;

    private final BookRepository books;
    private final MemberRepository members;
    private final LoanRepository loans;

    public LibraryService(BookRepository books, MemberRepository members, LoanRepository loans) {
        this.books = books;
        this.members = members;
        this.loans = loans;
    }

    // ---------- Books ----------
    @Transactional(readOnly = true)
    public List<Book> searchBooks(String q, String category) {
        return books.search(q == null ? "" : q.trim(), category == null ? "" : category.trim());
    }

    @Transactional(readOnly = true)
    public List<String> categories() { return books.categories(); }

    @Transactional(readOnly = true)
    public List<Book> availableBooks() { return books.findByAvailableCopiesGreaterThanOrderByTitleAsc(0); }

    @Transactional(readOnly = true)
    public Book getBook(Long id) {
        return books.findById(id).orElseThrow(() -> new LibraryException("Book not found."));
    }

    @Transactional
    public Book addBook(String title, String author, String isbn, String category, Integer year, int copies) {
        Book b = new Book();
        fill(b, title, author, isbn, category, year);
        if (books.existsByIsbn(b.getIsbn())) throw new LibraryException("A book with this ISBN already exists.");
        if (copies < 1) throw new LibraryException("Copies must be at least 1.");
        b.setTotalCopies(copies);
        b.setAvailableCopies(copies);
        return books.save(b);
    }

    @Transactional
    public void updateBook(Long id, String title, String author, String isbn, String category, Integer year, int copies) {
        Book b = getBook(id);
        String oldIsbn = b.getIsbn();
        fill(b, title, author, isbn, category, year);
        if (!b.getIsbn().equalsIgnoreCase(oldIsbn) && books.existsByIsbn(b.getIsbn()))
            throw new LibraryException("A book with this ISBN already exists.");
        int borrowed = b.getTotalCopies() - b.getAvailableCopies();
        if (copies < Math.max(borrowed, 1))
            throw new LibraryException("Total copies cannot be lower than the " + borrowed + " currently on loan.");
        b.setTotalCopies(copies);
        b.setAvailableCopies(copies - borrowed);
    }

    @Transactional
    public void deleteBook(Long id) {
        Book b = getBook(id);
        if (loans.existsByBookId(id)) throw new LibraryException("This book has loan records and cannot be deleted.");
        books.delete(b);
    }

    private void fill(Book b, String title, String author, String isbn, String category, Integer year) {
        if (blank(title) || blank(author) || blank(isbn) || blank(category))
            throw new LibraryException("Title, author, ISBN and category are required.");
        if (year != null && (year < 1000 || year > LocalDate.now().getYear()))
            throw new LibraryException("Enter a valid publication year.");
        b.setTitle(title.trim());
        b.setAuthor(author.trim());
        b.setIsbn(isbn.trim());
        b.setCategory(category.trim());
        b.setPublishedYear(year);
    }

    // ---------- Members ----------
    @Transactional(readOnly = true)
    public List<Member> allMembers() { return members.findAllByOrderByNameAsc(); }

    @Transactional
    public Member addMember(String name, String email, String phone) {
        if (blank(name)) throw new LibraryException("Member name is required.");
        if (blank(email) || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))
            throw new LibraryException("Enter a valid email address.");
        String e = email.trim().toLowerCase();
        if (members.existsByEmail(e)) throw new LibraryException("A member with this email already exists.");
        Member m = new Member();
        m.setName(name.trim());
        m.setEmail(e);
        m.setPhone(blank(phone) ? null : phone.trim());
        return members.save(m);
    }

    @Transactional
    public void deleteMember(Long id) {
        Member m = members.findById(id).orElseThrow(() -> new LibraryException("Member not found."));
        if (loans.existsByMemberId(id)) throw new LibraryException("This member has loan records and cannot be deleted.");
        members.delete(m);
    }

    // ---------- Loans ----------
    @Transactional(readOnly = true)
    public List<Loan> allLoans() { return loans.findAllByOrderByIdDesc(); }

    @Transactional(readOnly = true)
    public List<Loan> recentLoans() { return loans.findTop6ByOrderByIdDesc(); }

    @Transactional
    public Loan issue(Long bookId, Long memberId) {
        Book b = getBook(bookId);
        Member m = members.findById(memberId).orElseThrow(() -> new LibraryException("Member not found."));
        if (!b.isAvailable()) throw new LibraryException("No copies of this book are available.");
        if (loans.existsByBookIdAndMemberIdAndReturnedAtIsNull(bookId, memberId))
            throw new LibraryException(m.getName() + " already has this book on loan.");
        if (loans.countByMemberIdAndReturnedAtIsNull(memberId) >= MAX_LOANS_PER_MEMBER)
            throw new LibraryException(m.getName() + " has reached the limit of " + MAX_LOANS_PER_MEMBER + " active loans.");
        b.setAvailableCopies(b.getAvailableCopies() - 1);
        LocalDate today = LocalDate.now();
        return loans.save(new Loan(b, m, today, today.plusDays(LOAN_DAYS)));
    }

    @Transactional
    public Loan giveBack(Long loanId) {
        Loan l = loans.findById(loanId).orElseThrow(() -> new LibraryException("Loan not found."));
        if (l.isReturned()) throw new LibraryException("This book was already returned.");
        LocalDate today = LocalDate.now();
        l.setReturnedAt(today);
        l.setFine(Loan.calcFine(l.getDueDate(), today));
        Book b = l.getBook();
        b.setAvailableCopies(b.getAvailableCopies() + 1);
        return l;
    }

    // ---------- Dashboard ----------
    @Transactional(readOnly = true)
    public Stats stats() {
        return new Stats(books.count(), books.totalCopies(), books.availableCopies(), members.count(),
                loans.countByReturnedAtIsNull(), loans.countByReturnedAtIsNullAndDueDateBefore(LocalDate.now()));
    }

    public record Stats(long titles, long copies, long availableCopies, long members, long activeLoans, long overdue) {}

    private boolean blank(String s) { return s == null || s.isBlank(); }
}
