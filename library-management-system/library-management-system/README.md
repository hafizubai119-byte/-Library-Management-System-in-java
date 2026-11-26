# Libris – Library Management System (Java / Spring Boot)

A responsive web application for managing a library's catalogue, members and book loans.

## Features
- **Books:** add, edit, delete, search by title/author/ISBN, filter by category, live availability
- **Members:** register and remove readers
- **Loans:** issue books (14-day loan), return books, automatic late fines ($0.50/day), status tabs (All / Active / Overdue / Returned)
- **Dashboard:** titles, copies available, members, active and overdue loans, recent activity
- **UI:** responsive CSS Grid layout, mobile menu, dark/light theme, modals, toast-style alerts

## Business rules (LibraryService)
- A book cannot be issued when no copies are available
- Maximum 3 active loans per member; no duplicate active loan of the same book by one member
- ISBN and member email must be unique
- Total copies cannot be set below the number currently on loan
- Books/members with loan history cannot be deleted
- Issue/return run inside `@Transactional` methods so stock and loan records stay consistent

## Tech stack
Java 17 · Spring Boot 3 · Spring Data JPA · Thymeleaf · H2 (file DB; MySQL optional) · HTML5 · CSS3 · JavaScript

## Run
```bash
mvn spring-boot:run
```
Open http://localhost:8080 (demo books and members are added on first run).
H2 console: http://localhost:8080/h2-console — JDBC URL `jdbc:h2:file:./data/librarydb`, user `sa`.
To use MySQL, follow the comments in `pom.xml` and `application.properties`.

## Project structure
```
model/        Book, Member, Loan (JPA entities)
repository/   Spring Data JPA repositories (incl. JPQL search query)
service/      LibraryService (rules), LibraryException
controller/   Home, Book, Member, Loan controllers + GlobalExceptionHandler
config/       DataSeeder (demo data)
templates/    fragments, index, books, book-edit, members, loans
static/       css/style.css, js/app.js
```

## Submit to GitHub
```bash
git init
git add .
git commit -m "Library Management System"
git branch -M main
git remote add origin https://github.com/<your-username>/library-management-system.git
git push -u origin main
```
