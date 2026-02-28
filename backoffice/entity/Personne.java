package test.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe Personne
 */
public class Personne {
    private String idPersonne;
    private String nom;
    private String prenom;
    private Date dateNaissance;
    private String idGenre;
    private Genre genre;

    // Constructeur vide
    public Personne() {
    }

    // Constructeur avec paramètres
    public Personne(String idPersonne, String nom, String prenom, Date dateNaissance, String idGenre) {
        this.idPersonne = idPersonne;
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
        this.idGenre = idGenre;
    }

    // Getters et Setters
    public String getIdPersonne() {
        return idPersonne;
    }

    public void setIdPersonne(String idPersonne) {
        this.idPersonne = idPersonne;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public Date getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(Date dateNaissance) {
        this.dateNaissance = dateNaissance;
    }

    public String getIdGenre() {
        return idGenre;
    }

    public void setIdGenre(String idGenre) {
        this.idGenre = idGenre;
    }

    public Genre getGenre() {
        return genre;
    }

    public void setGenre(Genre genre) {
        this.genre = genre;
    }

    // Méthode save
    public void save(Connection c) throws SQLException {
        String sql = "INSERT INTO personnes (id_personne, nom, prenom, date_naissance, id_genre) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, this.idPersonne);
            ps.setString(2, this.nom);
            ps.setString(3, this.prenom);
            ps.setDate(4, this.dateNaissance);
            ps.setString(5, this.idGenre);
            ps.executeUpdate();
        }
    }

    // Méthode pour récupérer toutes les personnes
    public static List<Personne> getAll(Connection c) throws SQLException {
        List<Personne> personnes = new ArrayList<>();
        String sql = "SELECT * FROM personnes";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Personne p = new Personne();
                p.setIdPersonne(rs.getString("id_personne"));
                p.setNom(rs.getString("nom"));
                p.setPrenom(rs.getString("prenom"));
                p.setDateNaissance(rs.getDate("date_naissance"));
                p.setIdGenre(rs.getString("id_genre"));
                personnes.add(p);
            }
        }
        return personnes;
    }

    public String getNomComplet() {
        return this.prenom + " " + this.nom;
    }

    @Override
    public String toString() {
        return "Personne{" +
                "idPersonne='" + idPersonne + '\'' +
                ", nom='" + nom + '\'' +
                ", prenom='" + prenom + '\'' +
                ", dateNaissance=" + dateNaissance +
                ", idGenre='" + idGenre + '\'' +
                '}';
    }
}
