package com.library.controller;

import com.library.service.LibraryException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Turns business-rule errors into a flash message and returns the user to the page they came from. */
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(LibraryException.class)
    public String handle(LibraryException e, HttpServletRequest req, RedirectAttributes ra) {
        ra.addFlashAttribute("error", e.getMessage());
        String ref = req.getHeader("Referer");
        return "redirect:" + (ref != null && !ref.isBlank() ? ref : "/");
    }
}
