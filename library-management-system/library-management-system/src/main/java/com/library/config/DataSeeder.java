package com.library.config;

import com.library.repository.BookRepository;
import com.library.service.LibraryService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Adds demo data on first run so the UI is not empty. */
@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seed(BookRepository books, LibraryService service) {
        return args -> {
            if (books.count() > 0) return;
            service.addBook("Clean Code", "Robert C. Martin", "9780132350884", "Programming", 2008, 3);
            service.addBook("Effective Java", "Joshua Bloch", "9780134685991", "Programming", 2018, 2);
            service.addBook("Introduction to Algorithms", "Thomas H. Cormen", "9780262046305", "Computer Science", 2022, 2);
            service.addBook("The Pragmatic Programmer", "Andrew Hunt", "9780135957059", "Programming", 2019, 2);
            service.addBook("Database System Concepts", "Abraham Silberschatz", "9780078022159", "Databases", 2019, 1);
            service.addBook("Atomic Habits", "James Clear", "9780735211292", "Self-Help", 2018, 4);
            service.addMember("Ayesha Khan", "ayesha@example.com", "0300-1234567");
            service.addMember("Bilal Ahmed", "bilal@example.com", "0311-7654321");
            service.addMember("Sara Malik", "sara@example.com", null);
        };
    }
}
