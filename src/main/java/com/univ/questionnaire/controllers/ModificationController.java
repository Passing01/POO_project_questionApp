package com.univ.questionnaire.controllers;

import com.univ.questionnaire.exceptions.QuestionnaireInvalideException;
import com.univ.questionnaire.models.*;
import com.univ.questionnaire.services.QuestionnaireService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class ModificationController {

    @FXML private TextField titreField;
    @FXML private TextArea descriptionField;
    @FXML private ListView<String> questionsListView;
    @FXML private ComboBox<String> typeQuestionCombo;
    @FXML private TextField nouvelleQuestionField;
    @FXML private Label optionsLabel;
    @FXML private TextField optionsField;

    private Questionnaire questionnaire;
    private List<Question> questionsList = new ArrayList<>();
    private ObservableList<String> questionsDisplay = FXCollections.observableArrayList();
    private QuestionnaireService questionnaireService = new QuestionnaireService();

    @FXML
    public void initialize() {
        typeQuestionCombo.setItems(FXCollections.observableArrayList("Choix Multiple", "Ouverte", "Numérique"));
        questionsListView.setItems(questionsDisplay);

        // Afficher/masquer le champ d'options selon le type sélectionné
        typeQuestionCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean isQCM = "Choix Multiple".equals(newVal);
            optionsLabel.setVisible(isQCM);
            optionsLabel.setManaged(isQCM);
            optionsField.setVisible(isQCM);
            optionsField.setManaged(isQCM);
        });
    }

    /**
     * Appelée depuis le DashboardController pour pré-remplir le formulaire.
     */
    public void setQuestionnaire(Questionnaire questionnaire) {
        this.questionnaire = questionnaire;
        titreField.setText(questionnaire.getTitre());
        descriptionField.setText(questionnaire.getDescription());

        questionsList.clear();
        questionsDisplay.clear();
        for (Question q : questionnaire.getQuestions()) {
            questionsList.add(q);
            questionsDisplay.add(formatQuestionDisplay(q));
        }
    }

    private String formatQuestionDisplay(Question q) {
        String display = "[" + q.getType() + "] " + q.getTexteQuestion();
        if (q instanceof QuestionChoixMultiple) {
            QuestionChoixMultiple qcm = (QuestionChoixMultiple) q;
            if (qcm.getOptions() != null && !qcm.getOptions().isEmpty()) {
                display += "  (Options: " + String.join(", ", qcm.getOptions()) + ")";
            }
        }
        return display;
    }

    @FXML
    public void handleAjouterQuestion() {
        String type = typeQuestionCombo.getValue();
        String texte = nouvelleQuestionField.getText();

        if (type == null || texte == null || texte.trim().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Veuillez sélectionner un type et saisir un texte pour la question.").showAndWait();
            return;
        }

        Question q;
        if (type.equals("Choix Multiple")) {
            String optionsText = optionsField.getText();
            if (optionsText == null || optionsText.trim().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Veuillez saisir les options pour la question à choix multiple.").showAndWait();
                return;
            }
            List<String> options = Arrays.stream(optionsText.split(";"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            q = new QuestionChoixMultiple(0, texte, options);
            optionsField.clear();
        } else if (type.equals("Numérique")) {
            q = new QuestionNumerique(0, texte);
        } else {
            q = new QuestionOuverte(0, texte);
        }

        questionsList.add(q);
        questionsDisplay.add(formatQuestionDisplay(q));
        nouvelleQuestionField.clear();
    }

    @FXML
    public void handleSupprimerQuestion() {
        int index = questionsListView.getSelectionModel().getSelectedIndex();
        if (index < 0) {
            new Alert(Alert.AlertType.WARNING, "Veuillez sélectionner une question à supprimer.").showAndWait();
            return;
        }
        questionsList.remove(index);
        questionsDisplay.remove(index);
    }

    @FXML
    public void handleEnregistrer() {
        questionnaire.setTitre(titreField.getText());
        questionnaire.setDescription(descriptionField.getText());
        questionnaire.setQuestions(questionsList);

        try {
            questionnaireService.modifierQuestionnaire(questionnaire);
            new Alert(Alert.AlertType.INFORMATION, "Questionnaire modifié avec succès !").showAndWait();
            closeWindow();
        } catch (QuestionnaireInvalideException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).showAndWait();
        }
    }

    @FXML
    public void handleAnnuler() {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) titreField.getScene().getWindow();
        stage.close();
    }
}
