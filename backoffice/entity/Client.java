package test.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe Client
 */
public class Client {
    private String idClient;
    private Timestamp createdAt;
    private String idPersonne;
    private Personne personne;

    // Constructeur vide
    public Client() {
    }

    // Constructeur avec paramètres
    public Client(String idClient, Timestamp createdAt, String idPersonne) {
        this.idClient = idClient;
        this.createdAt = createdAt;
        this.idPersonne = idPersonne;
    }

    // Getters et Setters
    public String getIdClient() {
        return idClient;
    }

    public void setIdClient(String idClient) {
        this.idClient = idClient;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public String getIdPersonne() {
        return idPersonne;
    }

    public void setIdPersonne(String idPersonne) {
        this.idPersonne = idPersonne;
    }

    public Personne getPersonne() {
        return personne;
    }

    public void setPersonne(Personne personne) {
        this.personne = personne;
    }

    // Méthode save
    public void save(Connection c) throws SQLException {
        String sql = "INSERT INTO clients (id_client, created_at, id_personne) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, this.idClient);
            ps.setTimestamp(2, this.createdAt);
            ps.setString(3, this.idPersonne);
            ps.executeUpdate();
        }
    }

    // Méthode pour récupérer tous les clients
    public static List<Client> getAll(Connection c) throws SQLException {
        List<Client> clients = new ArrayList<>();
        String sql = "SELECT c.*, p.nom, p.prenom FROM clients c JOIN personnes p ON c.id_personne = p.id_personne";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Client cl = new Client();
                cl.setIdClient(rs.getString("id_client"));
                cl.setCreatedAt(rs.getTimestamp("created_at"));
                cl.setIdPersonne(rs.getString("id_personne"));
                
                Personne p = new Personne();
                p.setIdPersonne(rs.getString("id_personne"));
                p.setNom(rs.getString("nom"));
                p.setPrenom(rs.getString("prenom"));
                cl.setPersonne(p);
                
                clients.add(cl);
            }
        }
        return clients;
    }

    // Récupérer par ID
    public static Client getById(Connection c, String id) throws SQLException {
        String sql = "SELECT cl.*, p.nom, p.prenom FROM clients cl JOIN personnes p ON cl.id_personne = p.id_personne WHERE cl.id_client = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Client cl = new Client();
                    cl.setIdClient(rs.getString("id_client"));
                    cl.setCreatedAt(rs.getTimestamp("created_at"));
                    cl.setIdPersonne(rs.getString("id_personne"));
                    
                    Personne p = new Personne();
                    p.setIdPersonne(rs.getString("id_personne"));
                    p.setNom(rs.getString("nom"));
                    p.setPrenom(rs.getString("prenom"));
                    cl.setPersonne(p);
                    
                    return cl;
                }
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "Client{" +
                "idClient='" + idClient + '\'' +
                ", createdAt=" + createdAt +
                ", idPersonne='" + idPersonne + '\'' +
                '}';
    }
}
