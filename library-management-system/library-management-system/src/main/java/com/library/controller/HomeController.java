package com.library.controller;

import com.library.service.LibraryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    private final LibraryService library;

    public HomeController(LibraryService library) { this.library = library; }

    @GetMapping("/")
    public String dashboard(Model model) {
        model.addAttribute("stats", library.stats());
        model.addAttribute("recent", library.recentLoans());
        return "index";
    }
}
