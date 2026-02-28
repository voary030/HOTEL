package test.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe Region
 */
public class Region {
    private String idRegion;
    private String nomRegion;
    private String code;

    // Constructeur vide
    public Region() {
    }

    // Constructeur avec paramètres
    public Region(String idRegion, String nomRegion, String code) {
        this.idRegion = idRegion;
        this.nomRegion = nomRegion;
        this.code = code;
    }

    // Getters et Setters
    public String getIdRegion() {
        return idRegion;
    }

    public void setIdRegion(String idRegion) {
        this.idRegion = idRegion;
    }

    public String getNomRegion() {
        return nomRegion;
    }

    public void setNomRegion(String nomRegion) {
        this.nomRegion = nomRegion;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    // Méthode save
    public void save(Connection c) throws SQLException {
        String sql = "INSERT INTO regions (id_region, nom_region, code) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, this.idRegion);
            ps.setString(2, this.nomRegion);
            ps.setString(3, this.code);
            ps.executeUpdate();
        }
    }

    // Méthode pour récupérer toutes les régions
    public static List<Region> getAll(Connection c) throws SQLException {
        List<Region> regions = new ArrayList<>();
        String sql = "SELECT * FROM regions";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Region r = new Region();
                r.setIdRegion(rs.getString("id_region"));
                r.setNomRegion(rs.getString("nom_region"));
                r.setCode(rs.getString("code"));
                regions.add(r);
            }
        }
        return regions;
    }

    @Override
    public String toString() {
        return "Region{" +
                "idRegion='" + idRegion + '\'' +
                ", nomRegion='" + nomRegion + '\'' +
                ", code='" + code + '\'' +
                '}';
    }
}
