package com.harmonyx.catalog;

import org.springframework.http.HttpStatus;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Turns a CatalogException (song/artist not found, wrong-owner edit
 * attempt, file-storage failure) into a readable page instead of a raw
 * 500 - e.g. an artist guessing another artist's /artist/songs/{id}/edit
 * URL now sees "You don't own this track," not a stack trace.
 */
@ControllerAdvice
public class CatalogExceptionHandler {

    @ExceptionHandler(CatalogException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String handle(CatalogException ex, Model model) {
        model.addAttribute("message", ex.getMessage());
        return "error/catalog-error";
    }
}
