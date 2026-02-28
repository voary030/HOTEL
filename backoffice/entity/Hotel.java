package test.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe Hotel
 */
public class Hotel {
    private String idHotel;
    private String nomHotel;
    private Timestamp createdAt;
    private String idVille;
    private Ville ville;

    // Constructeur vide
    public Hotel() {
    }

    // Constructeur avec paramètres
    public Hotel(String idHotel, String nomHotel, Timestamp createdAt, String idVille) {
        this.idHotel = idHotel;
        this.nomHotel = nomHotel;
        this.createdAt = createdAt;
        this.idVille = idVille;
    }

    // Getters et Setters
    public String getIdHotel() {
        return idHotel;
    }

    public void setIdHotel(String idHotel) {
        this.idHotel = idHotel;
    }

    public String getNomHotel() {
        return nomHotel;
    }

    public void setNomHotel(String nomHotel) {
        this.nomHotel = nomHotel;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getIdVille() {
        return idVille;
    }

    public void setIdVille(String idVille) {
        this.idVille = idVille;
    }

    public Ville getVille() {
        return ville;
    }

    public void setVille(Ville ville) {
        this.ville = ville;
    }

    // Méthode save
    public void save(Connection c) throws SQLException {
        String sql = "INSERT INTO hotels (id_hotel, nom_hotel, created_at, id_ville) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, this.idHotel);
            ps.setString(2, this.nomHotel);
            ps.setTimestamp(3, this.createdAt);
            ps.setString(4, this.idVille);
            ps.executeUpdate();
        }
    }

    // Méthode pour récupérer tous les hôtels
    public static List<Hotel> getAll(Connection c) throws SQLException {
        List<Hotel> hotels = new ArrayList<>();
        String sql = "SELECT h.*, v.nom_ville FROM hotels h JOIN villes v ON h.id_ville = v.id_ville ORDER BY h.nom_hotel";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Hotel h = new Hotel();
                h.setIdHotel(rs.getString("id_hotel"));
                h.setNomHotel(rs.getString("nom_hotel"));
                h.setCreatedAt(rs.getTimestamp("created_at"));
                h.setIdVille(rs.getString("id_ville"));
                
                Ville v = new Ville();
                v.setIdVille(rs.getString("id_ville"));
                v.setNomVille(rs.getString("nom_ville"));
                h.setVille(v);
                
                hotels.add(h);
            }
        }
        return hotels;
    }

    // Récupérer par ID
    public static Hotel getById(Connection c, String id) throws SQLException {
        String sql = "SELECT h.*, v.nom_ville FROM hotels h JOIN villes v ON h.id_ville = v.id_ville WHERE h.id_hotel = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Hotel h = new Hotel();
                    h.setIdHotel(rs.getString("id_hotel"));
                    h.setNomHotel(rs.getString("nom_hotel"));
                    h.setCreatedAt(rs.getTimestamp("created_at"));
                    h.setIdVille(rs.getString("id_ville"));
                    
                    Ville v = new Ville();
                    v.setIdVille(rs.getString("id_ville"));
                    v.setNomVille(rs.getString("nom_ville"));
                    h.setVille(v);
                    
                    return h;
                }
            }
        }
        return null;
    }

    // Recherche par nom
    public static List<Hotel> searchByName(Connection c, String keyword) throws SQLException {
        List<Hotel> hotels = new ArrayList<>();
        String sql = "SELECT h.*, v.nom_ville FROM hotels h JOIN villes v ON h.id_ville = v.id_ville WHERE LOWER(h.nom_hotel) LIKE LOWER(?) ORDER BY h.nom_hotel";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Hotel h = new Hotel();
                    h.setIdHotel(rs.getString("id_hotel"));
                    h.setNomHotel(rs.getString("nom_hotel"));
                    h.setCreatedAt(rs.getTimestamp("created_at"));
                    h.setIdVille(rs.getString("id_ville"));
                    
                    Ville v = new Ville();
                    v.setIdVille(rs.getString("id_ville"));
                    v.setNomVille(rs.getString("nom_ville"));
                    h.setVille(v);
                    
                    hotels.add(h);
                }
            }
        }
        return hotels;
    }

    @Override
    public String toString() {
        return "Hotel{" +
                "idHotel='" + idHotel + '\'' +
                ", nomHotel='" + nomHotel + '\'' +
                ", createdAt=" + createdAt +
                ", idVille='" + idVille + '\'' +
                '}';
    }
}
