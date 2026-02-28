package com.hotel.frontoffice.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller pour la page d'accueil
 */
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        // Rediriger vers la liste des réservations
        return "redirect:/reservation/list";
    }
}
