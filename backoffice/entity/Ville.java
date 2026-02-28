package test.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe Ville
 */
public class Ville {
    private String idVille;
    private String nomVille;
    private String code;
    private String idRegion;
    private Region region;

    // Constructeur vide
    public Ville() {
    }

    // Constructeur avec paramètres
    public Ville(String idVille, String nomVille, String code, String idRegion) {
        this.idVille = idVille;
        this.nomVille = nomVille;
        this.code = code;
        this.idRegion = idRegion;
    }

    // Getters et Setters
    public String getIdVille() {
        return idVille;
    }

    public void setIdVille(String idVille) {
        this.idVille = idVille;
    }

    public String getNomVille() {
        return nomVille;
    }

    public void setNomVille(String nomVille) {
        this.nomVille = nomVille;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getIdRegion() {
        return idRegion;
    }

    public void setIdRegion(String idRegion) {
        this.idRegion = idRegion;
    }

    public Region getRegion() {
        return region;
    }

    public void setRegion(Region region) {
        this.region = region;
    }

    // Méthode save
    public void save(Connection c) throws SQLException {
        String sql = "INSERT INTO villes (id_ville, nom_ville, code, id_region) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, this.idVille);
            ps.setString(2, this.nomVille);
            ps.setString(3, this.code);
            ps.setString(4, this.idRegion);
            ps.executeUpdate();
        }
    }

    // Méthode pour récupérer toutes les villes
    public static List<Ville> getAll(Connection c) throws SQLException {
        List<Ville> villes = new ArrayList<>();
        String sql = "SELECT * FROM villes";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Ville v = new Ville();
                v.setIdVille(rs.getString("id_ville"));
                v.setNomVille(rs.getString("nom_ville"));
                v.setCode(rs.getString("code"));
                v.setIdRegion(rs.getString("id_region"));
                villes.add(v);
            }
        }
        return villes;
    }

    @Override
    public String toString() {
        return "Ville{" +
                "idVille='" + idVille + '\'' +
                ", nomVille='" + nomVille + '\'' +
                ", code='" + code + '\'' +
                ", idRegion='" + idRegion + '\'' +
                '}';
    }
}
