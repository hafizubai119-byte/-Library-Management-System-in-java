package com.library.repository;

import com.library.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    boolean existsByIsbn(String isbn);

    List<Book> findByAvailableCopiesGreaterThanOrderByTitleAsc(int copies);

    @Query("""
           select b from Book b
           where (:q = '' or lower(b.title) like lower(concat('%', :q, '%'))
                          or lower(b.author) like lower(concat('%', :q, '%'))
                          or lower(b.isbn) like lower(concat('%', :q, '%')))
             and (:category = '' or b.category = :category)
           order by b.title
           """)
    List<Book> search(@Param("q") String q, @Param("category") String category);

    @Query("select distinct b.category from Book b order by b.category")
    List<String> categories();

    @Query("select coalesce(sum(b.totalCopies),0) from Book b")
    long totalCopies();

    @Query("select coalesce(sum(b.availableCopies),0) from Book b")
    long availableCopies();
}
