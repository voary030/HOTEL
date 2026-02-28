package com.hotel.frontoffice.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.Map;

/**
 * Controller Spring MVC pour la gestion des réservations côté Front-Office
 * Sprint 1 - Affichage de la liste des réservations d'un client
 */
@Controller
@RequestMapping("/reservation")
public class ReservationFrontController {

    // URL de base de l'API Back-Office
    @Value("${backoffice.api.url:http://localhost:8082/hotel-backoffice}")
    private String backofficeApiUrl;

    private final RestTemplate restTemplate;

    public ReservationFrontController() {
        this.restTemplate = new RestTemplate();
    }

    /**
     * Afficher la page de liste des réservations
     * GET /reservation/list
     */
    @GetMapping("/list")
    public String showReservationList(Model model) {
        return "reservation/list";
    }

    /**
     * API Proxy - Récupérer les réservations d'un client
     * GET /reservation/api/{idClient}
     */
    @GetMapping("/api/{idClient}")
    @ResponseBody
    public ResponseEntity<?> getReservationsByClient(@PathVariable String idClient) {
        try {
            String url = backofficeApiUrl + "/api/reservation/" + idClient;
            Map<?, ?> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.containsKey("data")) {
                return ResponseEntity.ok(response.get("data"));
            }
            return ResponseEntity.ok(List.of());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Erreur lors de la récupération des réservations: " + e.getMessage()));
        }
    }

    /**
     * API Proxy - Récupérer les réservations d'un client avec filtre par date
     * GET /reservation/api/{idClient}/filter?dateResa=YYYY-MM-DD
     */
    @GetMapping("/api/{idClient}/filter")
    @ResponseBody
    public ResponseEntity<?> getReservationsByClientAndDate(
            @PathVariable String idClient,
            @RequestParam(required = false) String dateResa) {
        try {
            String url = backofficeApiUrl + "/api/reservation/" + idClient + "/filter";
            if (dateResa != null && !dateResa.isEmpty()) {
                url += "?dateResa=" + dateResa;
            }
            Map<?, ?> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.containsKey("data")) {
                return ResponseEntity.ok(response.get("data"));
            }
            return ResponseEntity.ok(List.of());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Erreur lors de la récupération des réservations: " + e.getMessage()));
        }
    }

    /**
     * API Proxy - Récupérer la liste des clients
     * GET /reservation/api/clients
     */
    @GetMapping("/api/clients")
    @ResponseBody
    public ResponseEntity<?> getClients() {
        try {
            String url = backofficeApiUrl + "/api/clients";
            // Le backend retourne {status, code, count, data}
            Map<?, ?> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.containsKey("data")) {
                Object data = response.get("data");
                return ResponseEntity.ok(data);
            }
            return ResponseEntity.ok(List.of());
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(Map.of("error", "Erreur lors de la récupération des clients: " + e.getMessage()));
        }
    }
}
