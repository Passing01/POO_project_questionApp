package com.univ.questionnaire.controllers;

import com.univ.questionnaire.models.Questionnaire;
import com.univ.questionnaire.services.QuestionnaireService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import javafx.stage.Stage;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class DashboardController {

    @FXML
    private ListView<String> questionnaireListView;

    private QuestionnaireService questionnaireService;
    private List<Questionnaire> questionnaires = new ArrayList<>();

    public DashboardController() {
        questionnaireService = new QuestionnaireService();
    }

    @FXML
    public void initialize() {
        chargerQuestionnaires();
    }

    /**
     * Charge la liste des questionnaires depuis la base de données et met à jour la ListView.
     */
    private void chargerQuestionnaires() {
        questionnaires = questionnaireService.listerQuestionnaires();
        ObservableList<String> items = FXCollections.observableArrayList();
        for (Questionnaire q : questionnaires) {
            items.add("[ID: " + q.getId() + "] " + q.getTitre());
        }
        if (questionnaireListView != null) {
            questionnaireListView.setItems(items);
        }
    }

    /**
     * Retourne le questionnaire actuellement sélectionné dans la liste, ou null.
     */
    private Questionnaire getSelectedQuestionnaire() {
        int index = questionnaireListView.getSelectionModel().getSelectedIndex();
        if (index < 0 || index >= questionnaires.size()) {
            return null;
        }
        return questionnaires.get(index);
    }

    /**
     * Affiche une alerte si aucun questionnaire n'est sélectionné.
     */
    private boolean verifierSelection() {
        if (getSelectedQuestionnaire() == null) {
            Alert alert = new Alert(Alert.AlertType.WARNING,
                "Veuillez d'abord sélectionner un questionnaire dans la liste.");
            alert.setTitle("Aucune sélection");
            alert.setHeaderText(null);
            alert.showAndWait();
            return false;
        }
        return true;
    }

    /**
     * Ouvre une fenêtre modale à partir d'un fichier FXML.
     */
    private void ouvrirFenetre(String fxmlPath, String titre, int largeur, int hauteur) throws Exception {
        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
        Parent root = loader.load();
        Stage stage = new Stage();
        stage.setTitle(titre);
        stage.setScene(new Scene(root, largeur, hauteur));
        stage.showAndWait();
    }

    // ---------- Actions ----------

    @FXML
    public void handleNouveauQuestionnaire() {
        try {
            ouvrirFenetre("/com/univ/questionnaire/views/creation.fxml",
                "Nouveau Questionnaire", 700, 600);
            chargerQuestionnaires();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    public void handleModifier() {
        if (!verifierSelection()) return;
        Questionnaire selected = getSelectedQuestionnaire();
        try {
            Optional<Questionnaire> opt = questionnaireService.getQuestionnaireAvecQuestions(selected.getId());
            if (opt.isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "Questionnaire introuvable en base.").showAndWait();
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/univ/questionnaire/views/modification.fxml"));
            Parent root = loader.load();
            ModificationController controller = loader.getController();
            controller.setQuestionnaire(opt.get());

            Stage stage = new Stage();
            stage.setTitle("Modifier : " + selected.getTitre());
            stage.setScene(new Scene(root, 700, 600));
            stage.showAndWait();
            chargerQuestionnaires();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    public void handlePrevisualiser() {
        if (!verifierSelection()) return;
        Questionnaire selected = getSelectedQuestionnaire();
        try {
            Optional<Questionnaire> opt = questionnaireService.getQuestionnaireAvecQuestions(selected.getId());
            if (opt.isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "Questionnaire introuvable en base.").showAndWait();
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/univ/questionnaire/views/previsualisation.fxml"));
            Parent root = loader.load();
            PreviewController controller = loader.getController();
            controller.setQuestionnaire(opt.get());

            Stage stage = new Stage();
            stage.setTitle("Prévisualisation : " + selected.getTitre());
            stage.setScene(new Scene(root, 650, 550));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    public void handleRepondre() {
        if (!verifierSelection()) return;
        Questionnaire selected = getSelectedQuestionnaire();
        try {
            Optional<Questionnaire> opt = questionnaireService.getQuestionnaireAvecQuestions(selected.getId());
            if (opt.isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "Questionnaire introuvable en base.").showAndWait();
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/univ/questionnaire/views/repondre.fxml"));
            Parent root = loader.load();
            RepondreController controller = loader.getController();
            controller.setQuestionnaire(opt.get());

            Stage stage = new Stage();
            stage.setTitle("Répondre : " + selected.getTitre());
            stage.setScene(new Scene(root, 650, 600));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    public void handleResultats() {
        if (!verifierSelection()) return;
        Questionnaire selected = getSelectedQuestionnaire();
        try {
            Optional<Questionnaire> opt = questionnaireService.getQuestionnaireAvecQuestions(selected.getId());
            if (opt.isEmpty()) {
                new Alert(Alert.AlertType.ERROR, "Questionnaire introuvable en base.").showAndWait();
                return;
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/univ/questionnaire/views/resultats.fxml"));
            Parent root = loader.load();
            ResultatsController controller = loader.getController();
            controller.setQuestionnaire(opt.get());

            Stage stage = new Stage();
            stage.setTitle("Résultats : " + selected.getTitre());
            stage.setScene(new Scene(root, 850, 650));
            stage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    public void handleSupprimer() {
        if (!verifierSelection()) return;
        Questionnaire selected = getSelectedQuestionnaire();

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Voulez-vous vraiment supprimer le questionnaire \"" + selected.getTitre() + "\" ?\n"
            + "Toutes les questions et réponses associées seront supprimées.",
            ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirmation de suppression");
        confirm.setHeaderText(null);
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            questionnaireService.supprimerQuestionnaire(selected);
            chargerQuestionnaires();
            new Alert(Alert.AlertType.INFORMATION, "Questionnaire supprimé avec succès.").showAndWait();
        }
    }

    @FXML
    public void handleParticipants() {
        try {
            ouvrirFenetre("/com/univ/questionnaire/views/participants.fxml",
                "Gestion des Participants", 600, 500);
        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Erreur : " + e.getMessage()).showAndWait();
        }
    }

    @FXML
    public void handleQuitter() {
        Stage stage = (Stage) questionnaireListView.getScene().getWindow();
        stage.close();
    }
}
