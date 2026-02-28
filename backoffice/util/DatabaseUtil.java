package test.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utilitaire de connexion à la base de données
 * Sprint 1 - Système de Réservation Hôtel
 * 
 * Configurer les paramètres selon votre environnement
 */
public class DatabaseUtil {
    
    // Configuration PostgreSQL par défaut - À ADAPTER
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/gestion_resa";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "andreas3248";
    private static final String DB_DRIVER = "org.postgresql.Driver";
    
    // Singleton connection (optionnel)
    private static Connection connection = null;
    
    static {
        try {
            Class.forName(DB_DRIVER);
        } catch (ClassNotFoundException e) {
            System.err.println("Driver JDBC non trouvé: " + e.getMessage());
        }
    }
    
    /**
     * Obtenir une nouvelle connexion
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
    
    /**
     * Obtenir une connexion réutilisable (singleton)
     */
    public static Connection getSharedConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = getConnection();
        }
        return connection;
    }
    
    /**
     * Fermer une connexion
     */
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Erreur fermeture connexion: " + e.getMessage());
            }
        }
    }
    
    /**
     * Fermer la connexion partagée
     */
    public static void closeSharedConnection() {
        closeConnection(connection);
        connection = null;
    }
}
