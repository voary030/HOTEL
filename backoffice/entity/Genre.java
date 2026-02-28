package test.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe Genre
 */
public class Genre {
    private String idGenre;
    private String libelle;
    private String code;
    private Date createdAt;

    // Constructeur vide
    public Genre() {
    }

    // Constructeur avec paramètres
    public Genre(String idGenre, String libelle, String code, Date createdAt) {
        this.idGenre = idGenre;
        this.libelle = libelle;
        this.code = code;
        this.createdAt = createdAt;
    }

    // Getters et Setters
    public String getIdGenre() {
        return idGenre;
    }

    public void setIdGenre(String idGenre) {
        this.idGenre = idGenre;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    // Méthode save
    public void save(Connection c) throws SQLException {
        String sql = "INSERT INTO genres (id_genre, libelle, code, created_at) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, this.idGenre);
            ps.setString(2, this.libelle);
            ps.setString(3, this.code);
            ps.setDate(4, this.createdAt);
            ps.executeUpdate();
        }
    }

    // Méthode pour récupérer tous les genres
    public static List<Genre> getAll(Connection c) throws SQLException {
        List<Genre> genres = new ArrayList<>();
        String sql = "SELECT * FROM genres";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Genre g = new Genre();
                g.setIdGenre(rs.getString("id_genre"));
                g.setLibelle(rs.getString("libelle"));
                g.setCode(rs.getString("code"));
                g.setCreatedAt(rs.getDate("created_at"));
                genres.add(g);
            }
        }
        return genres;
    }

    @Override
    public String toString() {
        return "Genre{" +
                "idGenre='" + idGenre + '\'' +
                ", libelle='" + libelle + '\'' +
                ", code='" + code + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}
