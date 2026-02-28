package test.urlAnnotations;

import framework.annotations.*;
import framework.views.ModelView;
import test.entity.*;

import java.sql.Connection;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.*;

import test.util.DatabaseUtil;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;

/**
 * Controller pour la gestion des réservations
 * Sprint 1 - Back-Office
 */
@Controller
public class ReservationController {

    // Gson configuré pour les dates
    private static final Gson gson = new GsonBuilder()
            .setDateFormat("yyyy-MM-dd HH:mm:ss")
            .create();
    
    // Type pour conversion en Map
    private static final Type MAP_TYPE = new TypeToken<Map<String, Object>>(){}.getType();

    // Afficher le formulaire d'insertion
    @GetMapping("/reservation/insert")
    public ModelView showInsertForm() {
        return new ModelView("/reservation/insert.jsp");
    }

    // Enregistrer une réservation
    @JSON
    @PostMapping("/reservation/save")
    public Map<String, Object> saveReservation(
            @Param("dateResa") String dateResaStr,
            @Param("dateHeureArrivee") String dateHeureArriveeStr,
            @Param("idHotel") String idHotel,
            @Param("idAeroport") String idAeroport,
            @Param("nombrePersonne") String nombrePersonneStr,
            @Param("idClient") String idClient) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            Connection conn = getConnection();
            
            // Créer l'objet Reservation
            Reservation resa = new Reservation();
            
            if (dateResaStr != null && !dateResaStr.isEmpty()) {
                resa.setDateResa(Date.valueOf(dateResaStr));
            }
            
            if (dateHeureArriveeStr != null && !dateHeureArriveeStr.isEmpty()) {
                // Format: "yyyy-MM-ddTHH:mm" from datetime-local input
                String formatted = dateHeureArriveeStr.replace("T", " ") + ":00";
                resa.setDateHeureArrivee(Timestamp.valueOf(formatted));
            }
            
            resa.setIdHotel(idHotel);
            resa.setIdAeroport(idAeroport);
            resa.setIdClient(idClient);
            
            if (nombrePersonneStr != null && !nombrePersonneStr.isEmpty()) {
                resa.setNombrePersonne(Integer.parseInt(nombrePersonneStr));
            }
            
            // Sauvegarder la réservation
            resa.save(conn);
            
            result.put("success", true);
            result.put("message", "Réservation enregistrée avec succès");
            result.put("idResa", resa.getIdResa());
            
            conn.close();;
        } catch (Exception e) {
            result.put("success", false);
            result.put("message", "Erreur: " + e.getMessage());
            e.printStackTrace();
        }
        
        return result;
    }

    // ========== API REST pour le Front-Office ==========

    // GET /api/reservation/{idClient} - Liste des réservations d'un client
    @JSON
    @GetMapping("/api/reservation/{idClient}")
    public Map<String, Object> getAllResaByClientId(@Param("idclient") String idClient) {
        List<Map<String, Object>> items = new ArrayList<>();
        
        try {
            Connection conn = getConnection();
            List<Reservation> reservations = Reservation.getAllByClientId(conn, idClient);
            
            for (Reservation r : reservations) {
                items.add(reservationToMap(r));
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        result.put("count", items.size());
        return result;
    }

    // GET /api/reservation/{idClient}/filter?dateResa=YYYY-MM-DD - Liste avec filtre par date
    @JSON
    @GetMapping("/api/reservation/{idClient}/filter")
    public Map<String, Object> getAllResaByClientIdAndDate(
            @Param("idclient") String idClient, 
            @Param("dateResa") String dateResaStr) {
        List<Map<String, Object>> items = new ArrayList<>();
        
        try {
            Connection conn = getConnection();
            
            if (dateResaStr != null && !dateResaStr.isEmpty()) {
                Date dateResa = Date.valueOf(dateResaStr);
                List<Reservation> reservations = Reservation.getAllByClientIdAndDate(conn, idClient, dateResa);
                
                for (Reservation r : reservations) {
                    items.add(reservationToMap(r));
                }
            } else {
                // Si pas de date, retourner toutes les réservations du client
                List<Reservation> reservations = Reservation.getAllByClientId(conn, idClient);
                
                for (Reservation r : reservations) {
                    items.add(reservationToMap(r));
                }
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        result.put("count", items.size());
        return result;
    }

    // GET /api/reservations - Toutes les réservations (pour admin)
    @JSON
    @GetMapping("/api/reservations")
    public Map<String, Object> getAllReservations() {
        List<Map<String, Object>> items = new ArrayList<>();
        
        try {
            Connection conn = getConnection();
            List<Reservation> reservations = Reservation.getAll(conn);
            
            for (Reservation r : reservations) {
                items.add(reservationToMap(r));
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        result.put("count", items.size());
        return result;
    }

    // ========== API pour les données de référence ==========

    // GET /api/hotels - Liste de tous les hôtels
    @JSON
    @GetMapping("/api/hotels")
    public Map<String, Object> getAllHotels() {
        List<Map<String, Object>> items = new ArrayList<>();
        
        try {
            Connection conn = getConnection();
            List<Hotel> hotels = Hotel.getAll(conn);
            
            for (Hotel h : hotels) {
                items.add(hotelToMap(h));
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        result.put("count", items.size());
        return result;
    }

    // GET /api/hotels/search?q=keyword - Recherche d'hôtels
    @JSON
    @GetMapping("/api/hotels/search")
    public Map<String, Object> searchHotels(@Param("q") String keyword) {
        List<Map<String, Object>> items = new ArrayList<>();
        
        try {
            Connection conn = getConnection();
            List<Hotel> hotels;
            
            if (keyword != null && !keyword.isEmpty()) {
                hotels = Hotel.searchByName(conn, keyword);
            } else {
                hotels = Hotel.getAll(conn);
            }
            
            for (Hotel h : hotels) {
                items.add(hotelToMap(h));
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        result.put("count", items.size());
        return result;
    }

    // GET /api/aeroports - Liste de tous les aéroports
    @JSON
    @GetMapping("/api/aeroports")
    public Map<String, Object> getAllAeroports() {
        List<Map<String, Object>> items = new ArrayList<>();
        
        try {
            Connection conn = getConnection();
            List<Aeroport> aeroports = Aeroport.getAll(conn);
            
            for (Aeroport a : aeroports) {
                Map<String, Object> map = new HashMap<>();
                map.put("idAeroport", a.getIdAeroport());
                map.put("nom", a.getNom());
                map.put("idVille", a.getIdVille());
                if (a.getVille() != null) {
                    Map<String, Object> villeMap = new HashMap<>();
                    villeMap.put("idVille", a.getVille().getIdVille());
                    villeMap.put("nomVille", a.getVille().getNomVille());
                    map.put("ville", villeMap);
                }
                items.add(map);
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        result.put("count", items.size());
        return result;
    }

    // GET /api/clients - Liste de tous les clients
    @JSON
    @GetMapping("/api/clients")
    public Map<String, Object> getAllClients() {
        List<Map<String, Object>> items = new ArrayList<>();
        
        try {
            Connection conn = getConnection();
            List<Client> clients = Client.getAll(conn);
            
            for (Client c : clients) {
                Map<String, Object> map = new HashMap<>();
                map.put("idClient", c.getIdClient());
                map.put("createdAt", c.getCreatedAt() != null ? c.getCreatedAt().toString() : null);
                if (c.getPersonne() != null) {
                    Map<String, Object> personneMap = new HashMap<>();
                    personneMap.put("nom", c.getPersonne().getNom());
                    personneMap.put("prenom", c.getPersonne().getPrenom());
                    map.put("personne", personneMap);
                }
                items.add(map);
            }
            
            conn.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        
        Map<String, Object> result = new HashMap<>();
        result.put("items", items);
        result.put("count", items.size());
        return result;
    }

    // ========== Méthodes utilitaires ==========

    // Convertir n'importe quel objet en Map via Gson
    @SuppressWarnings("unchecked")
    private Map<String, Object> toMap(Object obj) {
        return gson.fromJson(gson.toJson(obj), MAP_TYPE);
    }

    // Convertir Reservation en Map pour JSON (avec objets liés simplifiés)
    private Map<String, Object> reservationToMap(Reservation r) {
        Map<String, Object> map = new HashMap<>();
        map.put("idResa", r.getIdResa());
        map.put("nombrePersonne", r.getNombrePersonne());
        map.put("dateResa", r.getDateResa() != null ? r.getDateResa().toString() : null);
        map.put("dateHeureArrivee", r.getDateHeureArrivee() != null ? r.getDateHeureArrivee().toString() : null);
        map.put("idHotel", r.getIdHotel());
        map.put("idAeroport", r.getIdAeroport());
        map.put("idClient", r.getIdClient());
        
        if (r.getHotel() != null) {
            map.put("hotel", toMap(r.getHotel()));
        }
        if (r.getAeroport() != null) {
            map.put("aeroport", toMap(r.getAeroport()));
        }
        if (r.getClient() != null) {
            map.put("client", toMap(r.getClient()));
        }
        
        return map;
    }

    // Convertir Hotel en Map pour JSON
    private Map<String, Object> hotelToMap(Hotel h) {
        return toMap(h);
    }

    // Obtenir une connexion à la base de données
    private Connection getConnection() throws Exception {
        return DatabaseUtil.getConnection();
    }
}
