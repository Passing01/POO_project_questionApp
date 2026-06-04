package com.univ.questionnaire.dao;

import com.univ.questionnaire.models.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ReponseDao implements Dao<Reponse> {

    @Override
    public Optional<Reponse> get(int id) {
        return Optional.empty();
    }

    @Override
    public List<Reponse> getAll() {
        return new ArrayList<>();
    }

    /**
     * Récupère toutes les réponses pour un questionnaire donné,
     * avec les objets Participant et Question associés.
     */
    public List<Reponse> getByQuestionnaireId(int questionnaireId) {
        List<Reponse> reponses = new ArrayList<>();
        String sql = "SELECT r.id, r.valeur_reponse, r.question_id, r.participant_id, "
                   + "p.nom AS p_nom, p.email AS p_email, "
                   + "q.texte_question, q.type "
                   + "FROM reponses r "
                   + "JOIN participants p ON r.participant_id = p.id "
                   + "JOIN questions q ON r.question_id = q.id "
                   + "WHERE r.questionnaire_id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, questionnaireId);
            ResultSet rs = pstmt.executeQuery();

            while (rs.next()) {
                Participant participant = new Participant(
                    rs.getInt("participant_id"),
                    rs.getString("p_nom"),
                    rs.getString("p_email")
                );

                int questionId = rs.getInt("question_id");
                String texteQuestion = rs.getString("texte_question");
                String type = rs.getString("type");
                Question question;
                if ("CHOIX_MULTIPLE".equals(type)) {
                    question = new QuestionChoixMultiple(questionId, texteQuestion, new ArrayList<>());
                } else if ("NUMERIQUE".equals(type)) {
                    question = new QuestionNumerique(questionId, texteQuestion);
                } else {
                    question = new QuestionOuverte(questionId, texteQuestion);
                }

                Questionnaire questionnaire = new Questionnaire(questionnaireId, "", "");

                Reponse reponse = new Reponse(
                    rs.getInt("id"),
                    participant,
                    question,
                    questionnaire,
                    rs.getString("valeur_reponse")
                );
                reponses.add(reponse);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reponses;
    }

    @Override
    public void save(Reponse reponse) {
        String sql = "INSERT INTO reponses(participant_id, question_id, questionnaire_id, valeur_reponse) VALUES(?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setInt(1, reponse.getParticipant().getId());
            pstmt.setInt(2, reponse.getQuestion().getId());
            pstmt.setInt(3, reponse.getQuestionnaire().getId());
            pstmt.setString(4, reponse.getValeurReponse());
            pstmt.executeUpdate();

            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    reponse.setId(generatedKeys.getInt(1));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update(Reponse reponse) {}

    @Override
    public void delete(Reponse reponse) {}
}
