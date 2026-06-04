package com.univ.questionnaire.dao;

import com.univ.questionnaire.models.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class QuestionDao implements Dao<Question> {

    @Override
    public Optional<Question> get(int id) {
        String sql = "SELECT * FROM questions WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                Question q = mapQuestion(rs);
                if (q instanceof QuestionChoixMultiple) {
                    ((QuestionChoixMultiple) q).setOptions(loadOptions(conn, q.getId()));
                }
                return Optional.of(q);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Optional.empty();
    }

    @Override
    public List<Question> getAll() {
        return new ArrayList<>();
    }

    /**
     * Récupère toutes les questions liées à un questionnaire donné,
     * incluant les options pour les questions à choix multiple.
     */
    public List<Question> getByQuestionnaireId(int questionnaireId) {
        List<Question> questions = new ArrayList<>();
        String sql = "SELECT * FROM questions WHERE questionnaire_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, questionnaireId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Question q = mapQuestion(rs);
                if (q instanceof QuestionChoixMultiple) {
                    ((QuestionChoixMultiple) q).setOptions(loadOptions(conn, q.getId()));
                }
                questions.add(q);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return questions;
    }

    @Override
    public void save(Question question) {}

    /**
     * Sauvegarde une question en l'associant à un questionnaire.
     * Pour les QCM, sauvegarde également les options.
     */
    public void save(Question question, int questionnaireId) {
        String sql = "INSERT INTO questions(questionnaire_id, texte_question, type) VALUES(?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, questionnaireId);
            pstmt.setString(2, question.getTexteQuestion());
            pstmt.setString(3, question.getType());
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    question.setId(generatedKeys.getInt(1));
                }
            }

            // Sauvegarder les options si c'est une question à choix multiple
            if (question instanceof QuestionChoixMultiple) {
                QuestionChoixMultiple qcm = (QuestionChoixMultiple) question;
                saveOptions(conn, question.getId(), qcm.getOptions());
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(Question question) {
        String sql = "UPDATE questions SET texte_question = ?, type = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, question.getTexteQuestion());
            pstmt.setString(2, question.getType());
            pstmt.setInt(3, question.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(Question question) {
        String sql = "DELETE FROM questions WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, question.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Supprime toutes les questions d'un questionnaire donné.
     * Les options sont supprimées automatiquement par CASCADE.
     */
    public void deleteByQuestionnaireId(int questionnaireId) {
        String sql = "DELETE FROM questions WHERE questionnaire_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, questionnaireId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // ---------- Méthodes utilitaires privées ----------

    /**
     * Convertit un ResultSet en objet Question du bon type.
     */
    private Question mapQuestion(ResultSet rs) throws SQLException {
        String type = rs.getString("type");
        int id = rs.getInt("id");
        String texte = rs.getString("texte_question");

        if ("CHOIX_MULTIPLE".equals(type)) {
            return new QuestionChoixMultiple(id, texte, new ArrayList<>());
        } else if ("NUMERIQUE".equals(type)) {
            return new QuestionNumerique(id, texte);
        } else {
            return new QuestionOuverte(id, texte);
        }
    }

    /**
     * Charge les options d'une question à choix multiple depuis la table question_options.
     */
    private List<String> loadOptions(Connection conn, int questionId) throws SQLException {
        List<String> options = new ArrayList<>();
        String sql = "SELECT option_texte FROM question_options WHERE question_id = ? ORDER BY id";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, questionId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                options.add(rs.getString("option_texte"));
            }
        }
        return options;
    }

    /**
     * Sauvegarde les options d'une question à choix multiple dans la table question_options.
     */
    private void saveOptions(Connection conn, int questionId, List<String> options) throws SQLException {
        if (options == null || options.isEmpty()) return;
        String sql = "INSERT INTO question_options(question_id, option_texte) VALUES(?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (String option : options) {
                pstmt.setInt(1, questionId);
                pstmt.setString(2, option.trim());
                pstmt.addBatch();
            }
            pstmt.executeBatch();
        }
    }
}
