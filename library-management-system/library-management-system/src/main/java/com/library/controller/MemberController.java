package com.library.controller;

import com.library.service.LibraryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/members")
public class MemberController {

    private final LibraryService library;

    public MemberController(LibraryService library) { this.library = library; }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("members", library.allMembers());
        return "members";
    }

    @PostMapping
    public String add(@RequestParam String name, @RequestParam String email,
                      @RequestParam(required = false) String phone, RedirectAttributes ra) {
        library.addMember(name, email, phone);
        ra.addFlashAttribute("success", "Member registered.");
        return "redirect:/members";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        library.deleteMember(id);
        ra.addFlashAttribute("success", "Member removed.");
        return "redirect:/members";
    }
}
