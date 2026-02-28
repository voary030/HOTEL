package test.entity;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Date;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Classe Reservation
 */
public class Reservation {
    private String idResa;
    private int nombrePersonne;
    private Date dateResa;
    private Timestamp dateHeureArrivee;
    private String idAeroport;
    private String idHotel;
    private String idClient;
    
    // Objets liés
    private Aeroport aeroport;
    private Hotel hotel;
    private Client client;

    // Constructeur vide
    public Reservation() {
    }

    // Constructeur avec paramètres
    public Reservation(String idResa, int nombrePersonne, Date dateResa, Timestamp dateHeureArrivee, 
                       String idAeroport, String idHotel, String idClient) {
        this.idResa = idResa;
        this.nombrePersonne = nombrePersonne;
        this.dateResa = dateResa;
        this.dateHeureArrivee = dateHeureArrivee;
        this.idAeroport = idAeroport;
        this.idHotel = idHotel;
        this.idClient = idClient;
    }

    // Getters et Setters
    public String getIdResa() {
        return idResa;
    }

    public void setIdResa(String idResa) {
        this.idResa = idResa;
    }

    public int getNombrePersonne() {
        return nombrePersonne;
    }

    public void setNombrePersonne(int nombrePersonne) {
        this.nombrePersonne = nombrePersonne;
    }

    public Date getDateResa() {
        return dateResa;
    }

    public void setDateResa(Date dateResa) {
        this.dateResa = dateResa;
    }

    public Timestamp getDateHeureArrivee() {
        return dateHeureArrivee;
    }

    public void setDateHeureArrivee(Timestamp dateHeureArrivee) {
        this.dateHeureArrivee = dateHeureArrivee;
    }

    public String getIdAeroport() {
        return idAeroport;
    }

    public void setIdAeroport(String idAeroport) {
        this.idAeroport = idAeroport;
    }

    public String getIdHotel() {
        return idHotel;
    }

    public void setIdHotel(String idHotel) {
        this.idHotel = idHotel;
    }

    public String getIdClient() {
        return idClient;
    }

    public void setIdClient(String idClient) {
        this.idClient = idClient;
    }

    public Aeroport getAeroport() {
        return aeroport;
    }

    public void setAeroport(Aeroport aeroport) {
        this.aeroport = aeroport;
    }

    public Hotel getHotel() {
        return hotel;
    }

    public void setHotel(Hotel hotel) {
        this.hotel = hotel;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    // Générer un nouvel ID
    public static String generateId() {
        return "RES" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    // Méthode save - Enregistrer une réservation
    public void save(Connection c) throws SQLException {
        if (this.idResa == null || this.idResa.isEmpty()) {
            this.idResa = generateId();
        }
        
        String sql = "INSERT INTO reservations (id_resa, nombre_personne, date_resa, date_heure_arrivee, id_aeroport, id_hotel, id_client) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, this.idResa);
            ps.setInt(2, this.nombrePersonne);
            ps.setDate(3, this.dateResa);
            ps.setTimestamp(4, this.dateHeureArrivee);
            ps.setString(5, this.idAeroport);
            ps.setString(6, this.idHotel);
            ps.setString(7, this.idClient);
            ps.executeUpdate();
        }
    }

    // Récupérer toutes les réservations
    public static List<Reservation> getAll(Connection c) throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT r.*, h.nom_hotel, a.nom as nom_aeroport, p.nom as client_nom, p.prenom as client_prenom " +
                     "FROM reservations r " +
                     "JOIN hotels h ON r.id_hotel = h.id_hotel " +
                     "JOIN aeroports a ON r.id_aeroport = a.id_aeroport " +
                     "JOIN clients cl ON r.id_client = cl.id_client " +
                     "JOIN personnes p ON cl.id_personne = p.id_personne " +
                     "ORDER BY r.date_resa DESC";
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Reservation resa = mapResultSet(rs);
                reservations.add(resa);
            }
        }
        return reservations;
    }

    // Récupérer les réservations par client
    public static List<Reservation> getAllByClientId(Connection c, String clientId) throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT r.*, h.nom_hotel, a.nom as nom_aeroport, p.nom as client_nom, p.prenom as client_prenom " +
                     "FROM reservations r " +
                     "JOIN hotels h ON r.id_hotel = h.id_hotel " +
                     "JOIN aeroports a ON r.id_aeroport = a.id_aeroport " +
                     "JOIN clients cl ON r.id_client = cl.id_client " +
                     "JOIN personnes p ON cl.id_personne = p.id_personne " +
                     "WHERE r.id_client = ? " +
                     "ORDER BY r.date_resa DESC";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, clientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reservation resa = mapResultSet(rs);
                    reservations.add(resa);
                }
            }
        }
        return reservations;
    }

    // Récupérer les réservations par client et date
    public static List<Reservation> getAllByClientIdAndDate(Connection c, String clientId, Date dateResa) throws SQLException {
        List<Reservation> reservations = new ArrayList<>();
        String sql = "SELECT r.*, h.nom_hotel, a.nom as nom_aeroport, p.nom as client_nom, p.prenom as client_prenom " +
                     "FROM reservations r " +
                     "JOIN hotels h ON r.id_hotel = h.id_hotel " +
                     "JOIN aeroports a ON r.id_aeroport = a.id_aeroport " +
                     "JOIN clients cl ON r.id_client = cl.id_client " +
                     "JOIN personnes p ON cl.id_personne = p.id_personne " +
                     "WHERE r.id_client = ? AND r.date_resa = ? " +
                     "ORDER BY r.date_resa DESC";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, clientId);
            ps.setDate(2, dateResa);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Reservation resa = mapResultSet(rs);
                    reservations.add(resa);
                }
            }
        }
        return reservations;
    }

    // Récupérer par ID
    public static Reservation getById(Connection c, String id) throws SQLException {
        String sql = "SELECT r.*, h.nom_hotel, a.nom as nom_aeroport, p.nom as client_nom, p.prenom as client_prenom " +
                     "FROM reservations r " +
                     "JOIN hotels h ON r.id_hotel = h.id_hotel " +
                     "JOIN aeroports a ON r.id_aeroport = a.id_aeroport " +
                     "JOIN clients cl ON r.id_client = cl.id_client " +
                     "JOIN personnes p ON cl.id_personne = p.id_personne " +
                     "WHERE r.id_resa = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSet(rs);
                }
            }
        }
        return null;
    }

    // Mapper le ResultSet vers l'objet Reservation
    private static Reservation mapResultSet(ResultSet rs) throws SQLException {
        Reservation resa = new Reservation();
        resa.setIdResa(rs.getString("id_resa"));
        resa.setNombrePersonne(rs.getInt("nombre_personne"));
        resa.setDateResa(rs.getDate("date_resa"));
        resa.setDateHeureArrivee(rs.getTimestamp("date_heure_arrivee"));
        resa.setIdAeroport(rs.getString("id_aeroport"));
        resa.setIdHotel(rs.getString("id_hotel"));
        resa.setIdClient(rs.getString("id_client"));

        // Hotel
        Hotel h = new Hotel();
        h.setIdHotel(rs.getString("id_hotel"));
        h.setNomHotel(rs.getString("nom_hotel"));
        resa.setHotel(h);

        // Aeroport
        Aeroport a = new Aeroport();
        a.setIdAeroport(rs.getString("id_aeroport"));
        a.setNom(rs.getString("nom_aeroport"));
        resa.setAeroport(a);

        // Client avec Personne
        Client cl = new Client();
        cl.setIdClient(rs.getString("id_client"));
        Personne p = new Personne();
        p.setNom(rs.getString("client_nom"));
        p.setPrenom(rs.getString("client_prenom"));
        cl.setPersonne(p);
        resa.setClient(cl);

        return resa;
    }

    @Override
    public String toString() {
        return "Reservation{" +
                "idResa='" + idResa + '\'' +
                ", nombrePersonne=" + nombrePersonne +
                ", dateResa=" + dateResa +
                ", dateHeureArrivee=" + dateHeureArrivee +
                ", idAeroport='" + idAeroport + '\'' +
                ", idHotel='" + idHotel + '\'' +
                ", idClient='" + idClient + '\'' +
                '}';
    }
}
