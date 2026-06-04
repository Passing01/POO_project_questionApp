package com.univ.questionnaire.dao;

import com.univ.questionnaire.models.Questionnaire;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class QuestionnaireDao implements Dao<Questionnaire> {

    @Override
    public Optional<Questionnaire> get(int id) {
        String sql = "SELECT * FROM questionnaires WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Questionnaire q = new Questionnaire(
                    rs.getInt("id"),
                    rs.getString("titre"),
                    rs.getString("description")
                );
                return Optional.of(q);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Questionnaire> getAll() {
        List<Questionnaire> questionnaires = new ArrayList<>();
        String sql = "SELECT * FROM questionnaires";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Questionnaire q = new Questionnaire(
                    rs.getInt("id"),
                    rs.getString("titre"),
                    rs.getString("description")
                );
                questionnaires.add(q);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return questionnaires;
    }

    @Override
    public void save(Questionnaire questionnaire) {
        String sql = "INSERT INTO questionnaires(titre, description) VALUES(?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setString(1, questionnaire.getTitre());
            pstmt.setString(2, questionnaire.getDescription());
            pstmt.executeUpdate();
            
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    questionnaire.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(Questionnaire questionnaire) {
        String sql = "UPDATE questionnaires SET titre = ?, description = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, questionnaire.getTitre());
            pstmt.setString(2, questionnaire.getDescription());
            pstmt.setInt(3, questionnaire.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Questionnaire questionnaire) {
        String sql = "DELETE FROM questionnaires WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, questionnaire.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
