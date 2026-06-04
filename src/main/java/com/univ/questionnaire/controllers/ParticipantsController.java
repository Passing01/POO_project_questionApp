package com.univ.questionnaire.controllers;

import com.univ.questionnaire.dao.ParticipantDao;
import com.univ.questionnaire.models.Participant;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;
import java.util.Optional;

/**
 * Contrôleur pour la gestion des participants (CRUD).
 */
public class ParticipantsController {

    @FXML private TableView<Participant> participantsTable;
    @FXML private TableColumn<Participant, Number> colId;
    @FXML private TableColumn<Participant, String> colNom;
    @FXML private TableColumn<Participant, String> colEmail;
    @FXML private TextField nomField;
    @FXML private TextField emailField;

    private ParticipantDao participantDao = new ParticipantDao();
    private ObservableList<Participant> participantsList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(data -> new SimpleIntegerProperty(data.getValue().getId()));
        colNom.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNom()));
        colEmail.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getEmail()));

        participantsTable.setItems(participantsList);
        chargerParticipants();
    }

    /**
     * Charge tous les participants depuis la base de données.
     */
    private void chargerParticipants() {
        participantsList.clear();
        List<Participant> all = participantDao.getAll();
        participantsList.addAll(all);
    }

    @FXML
    public void handleAjouter() {
        String nom = nomField.getText();
        String email = emailField.getText();

        if (nom == null || nom.trim().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Le nom du participant est obligatoire.").showAndWait();
            return;
        }
        if (email == null || email.trim().isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "L'email du participant est obligatoire.").showAndWait();
            return;
        }

        Participant p = new Participant(nom.trim(), email.trim());
        participantDao.save(p);

        nomField.clear();
        emailField.clear();
        chargerParticipants();
    }

    @FXML
    public void handleSupprimer() {
        Participant selected = participantsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            new Alert(Alert.AlertType.WARNING, "Veuillez sélectionner un participant à supprimer.").showAndWait();
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
            "Voulez-vous vraiment supprimer le participant \"" + selected.getNom() + "\" ?\n"
            + "Toutes ses réponses seront également supprimées.",
            ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText(null);
        Optional<ButtonType> result = confirm.showAndWait();

        if (result.isPresent() && result.get() == ButtonType.YES) {
            participantDao.delete(selected);
            chargerParticipants();
        }
    }

    @FXML
    public void handleFermer() {
        Stage stage = (Stage) participantsTable.getScene().getWindow();
        stage.close();
    }
}
