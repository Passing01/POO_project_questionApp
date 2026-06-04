package com.univ.questionnaire.controllers;

import com.univ.questionnaire.models.*;
import com.univ.questionnaire.services.QuestionnaireService;
import com.univ.questionnaire.exceptions.QuestionnaireInvalideException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class CreationController {

    @FXML private TextField titreField;
    @FXML private TextArea descriptionField;
    @FXML private ListView<String> questionsListView;
    @FXML private ComboBox<String> typeQuestionCombo;
    @FXML private TextField nouvelleQuestionField;
    @FXML private Label optionsLabel;
    @FXML private TextField optionsField;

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

    @FXML
    public void handleAjouterQuestion() {
        String type = typeQuestionCombo.getValue();
        String texte = nouvelleQuestionField.getText();

        if (type == null || texte == null || texte.trim().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Veuillez sélectionner un type et saisir un texte pour la question.").showAndWait();
            return;
        }

        Question q;
        String displayText;

        if (type.equals("Choix Multiple")) {
            String optionsText = optionsField.getText();
            if (optionsText == null || optionsText.trim().isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Veuillez saisir au moins une option pour la question à choix multiple.").showAndWait();
                return;
            }
            List<String> options = Arrays.stream(optionsText.split(";"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
            if (options.isEmpty()) {
                new Alert(Alert.AlertType.WARNING, "Les options ne peuvent pas être vides.").showAndWait();
                return;
            }
            q = new QuestionChoixMultiple(0, texte, options);
            displayText = "[Choix Multiple] " + texte + "  (Options: " + String.join(", ", options) + ")";
            optionsField.clear();
        } else if (type.equals("Numérique")) {
            q = new QuestionNumerique(0, texte);
            displayText = "[Numérique] " + texte;
        } else {
            q = new QuestionOuverte(0, texte);
            displayText = "[Ouverte] " + texte;
        }

        questionsList.add(q);
        questionsDisplay.add(displayText);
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
        Questionnaire q = new Questionnaire(0, titreField.getText(), descriptionField.getText());
        q.setQuestions(questionsList);

        try {
            questionnaireService.creerQuestionnaire(q);
            new Alert(Alert.AlertType.INFORMATION, "Questionnaire enregistré avec succès !").showAndWait();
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
