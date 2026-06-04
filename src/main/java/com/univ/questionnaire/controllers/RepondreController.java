package com.univ.questionnaire.controllers;

import com.univ.questionnaire.dao.ParticipantDao;
import com.univ.questionnaire.exceptions.ReponseIncompleteException;
import com.univ.questionnaire.models.*;
import com.univ.questionnaire.services.ReponseService;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Contrôleur pour permettre à un participant de répondre à un questionnaire.
 * Génère dynamiquement les champs de réponse selon le type de chaque question.
 */
public class RepondreController {

    @FXML private Label titreLabel;
    @FXML private Label descriptionLabel;
    @FXML private TextField nomField;
    @FXML private TextField emailField;
    @FXML private VBox questionsContainer;

    private Questionnaire questionnaire;
    private ReponseService reponseService = new ReponseService();
    private ParticipantDao participantDao = new ParticipantDao();

    /** Map ordonnée associant chaque Question au champ de saisie de sa réponse. */
    private Map<Question, Control> champsReponse = new LinkedHashMap<>();

    /**
     * Appelée par le DashboardController pour injecter le questionnaire à remplir.
     */
    public void setQuestionnaire(Questionnaire questionnaire) {
        this.questionnaire = questionnaire;
        titreLabel.setText("Répondre : " + questionnaire.getTitre());
        descriptionLabel.setText(questionnaire.getDescription() != null ? questionnaire.getDescription() : "");

        questionsContainer.getChildren().clear();
        champsReponse.clear();

        int numero = 1;
        for (Question q : questionnaire.getQuestions()) {
            Label label = new Label(numero + ". " + q.getTexteQuestion());
            label.setStyle("-fx-font-weight: bold;");
            label.setWrapText(true);
            questionsContainer.getChildren().add(label);

            Label typeLabel = new Label("[" + q.getType() + "]");
            typeLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");
            questionsContainer.getChildren().add(typeLabel);

            Control champReponse;
            if ("CHOIX_MULTIPLE".equals(q.getType())) {
                QuestionChoixMultiple qcm = (QuestionChoixMultiple) q;
                ComboBox<String> combo = new ComboBox<>();
                if (qcm.getOptions() != null && !qcm.getOptions().isEmpty()) {
                    combo.getItems().addAll(qcm.getOptions());
                    combo.setPromptText("Choisissez une option");
                } else {
                    combo.setEditable(true);
                    combo.setPromptText("Saisissez votre réponse");
                }
                champReponse = combo;
            } else if ("NUMERIQUE".equals(q.getType())) {
                TextField tf = new TextField();
                tf.setPromptText("Entrez un nombre");
                champReponse = tf;
            } else {
                // Question ouverte
                TextArea ta = new TextArea();
                ta.setPromptText("Votre réponse...");
                ta.setPrefRowCount(2);
                champReponse = ta;
            }

            questionsContainer.getChildren().add(champReponse);
            champsReponse.put(q, champReponse);

            // Séparateur
            Separator sep = new Separator();
            sep.setStyle("-fx-padding: 3 0 3 0;");
            questionsContainer.getChildren().add(sep);

            numero++;
        }
    }

    @FXML
    public void handleSoumettre() {
        String nom = nomField.getText();
        String email = emailField.getText();

        if (nom == null || nom.trim().isEmpty() || email == null || email.trim().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Veuillez renseigner votre nom et email.").showAndWait();
            return;
        }

        // Créer le participant
        Participant participant = new Participant(nom.trim(), email.trim());
        participantDao.save(participant);

        // Construire la liste de réponses
        List<Reponse> reponses = new ArrayList<>();
        for (Map.Entry<Question, Control> entry : champsReponse.entrySet()) {
            Question question = entry.getKey();
            Control control = entry.getValue();

            String valeur = "";
            if (control instanceof TextField) {
                valeur = ((TextField) control).getText();
            } else if (control instanceof TextArea) {
                valeur = ((TextArea) control).getText();
            } else if (control instanceof ComboBox) {
                Object selected = ((ComboBox<?>) control).getValue();
                valeur = selected != null ? selected.toString() : "";
            }

            // Validation pour les questions numériques
            if ("NUMERIQUE".equals(question.getType()) && valeur != null && !valeur.trim().isEmpty()) {
                try {
                    Double.parseDouble(valeur.trim());
                } catch (NumberFormatException e) {
                    new Alert(Alert.AlertType.ERROR,
                        "La question \"" + question.getTexteQuestion()
                        + "\" attend une réponse numérique. \"" + valeur + "\" n'est pas un nombre valide."
                    ).showAndWait();
                    return;
                }
            }

            Reponse r = new Reponse(0, participant, question, questionnaire, valeur);
            reponses.add(r);
        }

        try {
            reponseService.soumettreReponses(reponses, questionnaire);
            new Alert(Alert.AlertType.INFORMATION, "Vos réponses ont été soumises avec succès ! Merci.").showAndWait();
            closeWindow();
        } catch (ReponseIncompleteException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    @FXML
    public void handleAnnuler() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) titreLabel.getScene().getWindow();
        stage.close();
    }
}
