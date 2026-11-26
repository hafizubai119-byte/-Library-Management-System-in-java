package com.library.controller;

import com.library.service.LibraryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/books")
public class BookController {

    private final LibraryService library;

    public BookController(LibraryService library) { this.library = library; }

    @GetMapping
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "") String category, Model model) {
        model.addAttribute("books", library.searchBooks(q, category));
        model.addAttribute("categories", library.categories());
        model.addAttribute("q", q);
        model.addAttribute("category", category);
        return "books";
    }

    @PostMapping
    public String add(@RequestParam String title, @RequestParam String author, @RequestParam String isbn,
                      @RequestParam String category, @RequestParam(required = false) Integer publishedYear,
                      @RequestParam int totalCopies, RedirectAttributes ra) {
        library.addBook(title, author, isbn, category, publishedYear, totalCopies);
        ra.addFlashAttribute("success", "Book added to the catalogue.");
        return "redirect:/books";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("book", library.getBook(id));
        return "book-edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @RequestParam String title, @RequestParam String author,
                         @RequestParam String isbn, @RequestParam String category,
                         @RequestParam(required = false) Integer publishedYear,
                         @RequestParam int totalCopies, RedirectAttributes ra) {
        library.updateBook(id, title, author, isbn, category, publishedYear, totalCopies);
        ra.addFlashAttribute("success", "Book updated.");
        return "redirect:/books";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        library.deleteBook(id);
        ra.addFlashAttribute("success", "Book deleted.");
        return "redirect:/books";
    }
}
