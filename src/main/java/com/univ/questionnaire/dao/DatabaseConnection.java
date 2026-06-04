package com.univ.questionnaire.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // Configuration par défaut. A adapter selon l'environnement de l'utilisateur
    private static final String URL = "jdbc:postgresql://localhost:5432/questiondb";
    private static final String USER = "postgres";
    private static final String PASSWORD = "rahim"; 

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initDatabase() {
        try (Connection conn = getConnection();
             java.sql.Statement stmt = conn.createStatement()) {
            String sql = new String(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get("src/main/resources/schema.sql")));
            stmt.execute(sql);
            System.out.println("Base de données initialisée avec succès !");
        } catch (Exception e) {
            System.err.println("Erreur lors de l'initialisation de la base de données : " + e.getMessage());
        }
    }
}
