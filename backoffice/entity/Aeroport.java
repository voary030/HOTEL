package test.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe Aeroport
 */
public class Aeroport {
    private String idAeroport;
    private String nom;
    private String idVille;
    private Ville ville;

    // Constructeur vide
    public Aeroport() {
    }

    // Constructeur avec paramètres
    public Aeroport(String idAeroport, String nom, String idVille) {
        this.idAeroport = idAeroport;
        this.nom = nom;
        this.idVille = idVille;
    }

    // Getters et Setters
    public String getIdAeroport() {
        return idAeroport;
    }

    public void setIdAeroport(String idAeroport) {
        this.idAeroport = idAeroport;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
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
        String sql = "INSERT INTO aeroports (id_aeroport, nom, id_ville) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, this.idAeroport);
            ps.setString(2, this.nom);
            ps.setString(3, this.idVille);
            ps.executeUpdate();
        }
    }

    // Méthode pour récupérer tous les aéroports
    public static List<Aeroport> getAll(Connection c) throws SQLException {
        List<Aeroport> aeroports = new ArrayList<>();
        String sql = "SELECT * FROM aeroports";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Aeroport a = new Aeroport();
                a.setIdAeroport(rs.getString("id_aeroport"));
                a.setNom(rs.getString("nom"));
                a.setIdVille(rs.getString("id_ville"));
                aeroports.add(a);
            }
        }
        return aeroports;
    }

    // Récupérer par ID
    public static Aeroport getById(Connection c, String id) throws SQLException {
        String sql = "SELECT * FROM aeroports WHERE id_aeroport = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Aeroport a = new Aeroport();
                    a.setIdAeroport(rs.getString("id_aeroport"));
                    a.setNom(rs.getString("nom"));
                    a.setIdVille(rs.getString("id_ville"));
                    return a;
                }
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "Aeroport{" +
                "idAeroport='" + idAeroport + '\'' +
                ", nom='" + nom + '\'' +
                ", idVille='" + idVille + '\'' +
                '}';
    }
}
