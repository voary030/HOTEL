package test.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Classe User - Utilisateur du système
 */
public class User {
    private String idUser;
    private String username;
    private String password;
    private Timestamp createdAt;
    private int typeUser;
    private String idPersonne;
    private Personne personne;

    // Constructeur vide
    public User() {
    }

    // Constructeur avec paramètres
    public User(String idUser, String username, String password, Timestamp createdAt, int typeUser, String idPersonne) {
        this.idUser = idUser;
        this.username = username;
        this.password = password;
        this.createdAt = createdAt;
        this.typeUser = typeUser;
        this.idPersonne = idPersonne;
    }

    // Getters et Setters
    public String getIdUser() {
        return idUser;
    }

    public void setIdUser(String idUser) {
        this.idUser = idUser;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public int getTypeUser() {
        return typeUser;
    }

    public void setTypeUser(int typeUser) {
        this.typeUser = typeUser;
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
        String sql = "INSERT INTO users (id_user, username, password, created_at, type_user, id_personne) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, this.idUser);
            ps.setString(2, this.username);
            ps.setString(3, this.password);
            ps.setTimestamp(4, this.createdAt);
            ps.setInt(5, this.typeUser);
            ps.setString(6, this.idPersonne);
            ps.executeUpdate();
        }
    }

    // Récupérer tous les users
    public static List<User> getAll(Connection c) throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT u.*, p.nom, p.prenom FROM users u JOIN personnes p ON u.id_personne = p.id_personne";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                User u = new User();
                u.setIdUser(rs.getString("id_user"));
                u.setUsername(rs.getString("username"));
                u.setPassword(rs.getString("password"));
                u.setCreatedAt(rs.getTimestamp("created_at"));
                u.setTypeUser(rs.getInt("type_user"));
                u.setIdPersonne(rs.getString("id_personne"));
                
                Personne p = new Personne();
                p.setIdPersonne(rs.getString("id_personne"));
                p.setNom(rs.getString("nom"));
                p.setPrenom(rs.getString("prenom"));
                u.setPersonne(p);
                
                users.add(u);
            }
        }
        return users;
    }

    // Récupérer un user par ID
    public static User getById(Connection c, String id) throws SQLException {
        String sql = "SELECT u.*, p.nom, p.prenom FROM users u JOIN personnes p ON u.id_personne = p.id_personne WHERE u.id_user = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setIdUser(rs.getString("id_user"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("password"));
                    u.setCreatedAt(rs.getTimestamp("created_at"));
                    u.setTypeUser(rs.getInt("type_user"));
                    u.setIdPersonne(rs.getString("id_personne"));
                    
                    Personne p = new Personne();
                    p.setIdPersonne(rs.getString("id_personne"));
                    p.setNom(rs.getString("nom"));
                    p.setPrenom(rs.getString("prenom"));
                    u.setPersonne(p);
                    
                    return u;
                }
            }
        }
        return null;
    }

    // Authentification
    public static User authenticate(Connection c, String username, String password) throws SQLException {
        String sql = "SELECT u.*, p.nom, p.prenom FROM users u JOIN personnes p ON u.id_personne = p.id_personne WHERE u.username = ? AND u.password = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setIdUser(rs.getString("id_user"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("password"));
                    u.setCreatedAt(rs.getTimestamp("created_at"));
                    u.setTypeUser(rs.getInt("type_user"));
                    u.setIdPersonne(rs.getString("id_personne"));
                    
                    Personne p = new Personne();
                    p.setIdPersonne(rs.getString("id_personne"));
                    p.setNom(rs.getString("nom"));
                    p.setPrenom(rs.getString("prenom"));
                    u.setPersonne(p);
                    
                    return u;
                }
            }
        }
        return null;
    }

    @Override
    public String toString() {
        return "User{" +
                "idUser='" + idUser + '\'' +
                ", username='" + username + '\'' +
                ", typeUser=" + typeUser +
                ", idPersonne='" + idPersonne + '\'' +
                '}';
    }
}
