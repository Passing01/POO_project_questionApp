package com.univ.questionnaire.controllers;

import com.univ.questionnaire.models.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Contrôleur pour la prévisualisation d'un questionnaire.
 * Affiche le questionnaire en mode lecture seule, tel qu'il apparaîtra aux participants.
 */
public class PreviewController {

    @FXML private Label titreLabel;
    @FXML private Label descriptionLabel;
    @FXML private VBox questionsContainer;

    /**
     * Remplit la vue de prévisualisation avec les données du questionnaire.
     */
    public void setQuestionnaire(Questionnaire questionnaire) {
        titreLabel.setText(questionnaire.getTitre());
        descriptionLabel.setText(questionnaire.getDescription() != null ? questionnaire.getDescription() : "");

        questionsContainer.getChildren().clear();
        int numero = 1;

        for (Question q : questionnaire.getQuestions()) {
            // Titre de la question
            Label questionLabel = new Label(numero + ". " + q.getTexteQuestion());
            questionLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
            questionLabel.setWrapText(true);
            questionsContainer.getChildren().add(questionLabel);

            // Type de la question
            Label typeLabel = new Label("Type : " + q.getType());
            typeLabel.setStyle("-fx-text-fill: #888; -fx-font-size: 11px;");
            questionsContainer.getChildren().add(typeLabel);

            // Champ de réponse selon le type (désactivé pour la prévisualisation)
            if (q instanceof QuestionChoixMultiple) {
                QuestionChoixMultiple qcm = (QuestionChoixMultiple) q;
                if (qcm.getOptions() != null && !qcm.getOptions().isEmpty()) {
                    ToggleGroup group = new ToggleGroup();
                    for (String option : qcm.getOptions()) {
                        RadioButton rb = new RadioButton(option);
                        rb.setToggleGroup(group);
                        rb.setDisable(true);
                        questionsContainer.getChildren().add(rb);
                    }
                } else {
                    Label noOpt = new Label("(Aucune option définie)");
                    noOpt.setStyle("-fx-text-fill: #c00;");
                    questionsContainer.getChildren().add(noOpt);
                }
            } else if (q instanceof QuestionNumerique) {
                TextField tf = new TextField();
                tf.setPromptText("Entrez un nombre");
                tf.setDisable(true);
                tf.setMaxWidth(200);
                questionsContainer.getChildren().add(tf);
            } else {
                // Question ouverte
                TextArea ta = new TextArea();
                ta.setPromptText("Réponse libre...");
                ta.setDisable(true);
                ta.setPrefRowCount(2);
                questionsContainer.getChildren().add(ta);
            }

            // Séparateur entre les questions
            Separator sep = new Separator();
            sep.setStyle("-fx-padding: 5 0 5 0;");
            questionsContainer.getChildren().add(sep);

            numero++;
        }
    }

    @FXML
    public void handleFermer() {
        Stage stage = (Stage) titreLabel.getScene().getWindow();
        stage.close();
    }
}
