package com.library.controller;

import com.library.model.Loan;
import com.library.service.LibraryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/loans")
public class LoanController {

    private final LibraryService library;

    public LoanController(LibraryService library) { this.library = library; }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("loans", library.allLoans());
        model.addAttribute("availableBooks", library.availableBooks());
        model.addAttribute("members", library.allMembers());
        model.addAttribute("loanDays", LibraryService.LOAN_DAYS);
        return "loans";
    }

    @PostMapping
    public String issue(@RequestParam Long bookId, @RequestParam Long memberId, RedirectAttributes ra) {
        Loan l = library.issue(bookId, memberId);
        ra.addFlashAttribute("success", "Issued \"" + l.getBook().getTitle() + "\" to " + l.getMember().getName()
                + ". Due " + l.getDueDate() + ".");
        return "redirect:/loans";
    }

    @PostMapping("/{id}/return")
    public String giveBack(@PathVariable Long id, RedirectAttributes ra) {
        Loan l = library.giveBack(id);
        BigDecimal fine = l.getFineAmount();
        ra.addFlashAttribute("success", fine.signum() > 0
                ? "Book returned. Late fine: $" + fine.setScale(2) + "."
                : "Book returned on time. No fine.");
        return "redirect:/loans";
    }
}
