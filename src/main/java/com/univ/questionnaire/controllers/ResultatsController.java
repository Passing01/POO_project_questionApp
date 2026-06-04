package com.univ.questionnaire.controllers;

import com.univ.questionnaire.dao.ReponseDao;
import com.univ.questionnaire.models.Question;
import com.univ.questionnaire.models.Questionnaire;
import com.univ.questionnaire.models.Reponse;
import com.univ.questionnaire.services.ExportService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Contrôleur pour l'affichage des résultats avec :
 * - Tableau des réponses
 * - Statistiques avancées par question (taux de réponse, moyenne, min, max)
 * - Graphiques (PieChart pour QCM, BarChart pour numériques)
 */
public class ResultatsController {

    @FXML private Label titreLabel;
    @FXML private Label statsLabel;
    @FXML private TableView<Reponse> reponsesTable;
    @FXML private TableColumn<Reponse, String> colParticipant;
    @FXML private TableColumn<Reponse, String> colQuestion;
    @FXML private TableColumn<Reponse, String> colReponse;
    @FXML private VBox statsContainer;
    @FXML private VBox chartsContainer;

    private Questionnaire questionnaire;
    private ReponseDao reponseDao = new ReponseDao();
    private ExportService exportService = new ExportService();
    private List<Reponse> reponses;

    /**
     * Appelée par le DashboardController pour charger les résultats.
     */
    public void setQuestionnaire(Questionnaire questionnaire) {
        this.questionnaire = questionnaire;
        titreLabel.setText("Résultats : " + questionnaire.getTitre());

        // Charger les réponses depuis la base
        reponses = reponseDao.getByQuestionnaireId(questionnaire.getId());

        // Statistiques globales
        long nbParticipants = reponses.stream()
                .map(r -> r.getParticipant().getId())
                .distinct()
                .count();
        int nbQuestions = questionnaire.getQuestions().size();
        statsLabel.setText(reponses.size() + " réponse(s) de " + nbParticipants
                + " participant(s) pour " + nbQuestions + " question(s)");

        // Remplir le tableau
        colParticipant.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getParticipant().getNom()));
        colQuestion.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getQuestion().getTexteQuestion()));
        colReponse.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getValeurReponse()));
        reponsesTable.setItems(FXCollections.observableArrayList(reponses));

        // Générer les statistiques et graphiques
        genererStatistiques();
        genererGraphiques();
    }

    /**
     * Génère les statistiques détaillées par question.
     */
    private void genererStatistiques() {
        statsContainer.getChildren().clear();

        int numero = 1;
        for (Question question : questionnaire.getQuestions()) {
            // Filtrer les réponses pour cette question
            List<Reponse> reponsesQuestion = reponses.stream()
                    .filter(r -> r.getQuestion().getId() == question.getId())
                    .collect(Collectors.toList());

            // Titre de la question
            Label titleLabel = new Label(numero + ". " + question.getTexteQuestion()
                    + "  [" + question.getType() + "]");
            titleLabel.setStyle("-fx-font-weight: bold; -fx-font-size: 14px;");
            titleLabel.setWrapText(true);
            statsContainer.getChildren().add(titleLabel);

            // Nombre de réponses
            Label countLabel = new Label("   Nombre de réponses : " + reponsesQuestion.size());
            statsContainer.getChildren().add(countLabel);

            // Taux de réponse
            long totalParticipants = reponses.stream()
                    .map(r -> r.getParticipant().getId())
                    .distinct().count();
            if (totalParticipants > 0) {
                double taux = (reponsesQuestion.size() / (double) totalParticipants) * 100.0;
                Label tauxLabel = new Label(String.format("   Taux de réponse : %.1f%%", taux));
                statsContainer.getChildren().add(tauxLabel);
            }

            if ("NUMERIQUE".equals(question.getType())) {
                // Statistiques numériques : min, max, moyenne
                List<Double> valeurs = reponsesQuestion.stream()
                        .map(r -> {
                            try { return Double.parseDouble(r.getValeurReponse()); }
                            catch (NumberFormatException e) { return null; }
                        })
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList());

                if (!valeurs.isEmpty()) {
                    double min = valeurs.stream().mapToDouble(Double::doubleValue).min().orElse(0);
                    double max = valeurs.stream().mapToDouble(Double::doubleValue).max().orElse(0);
                    double moy = valeurs.stream().mapToDouble(Double::doubleValue).average().orElse(0);

                    statsContainer.getChildren().add(new Label(String.format("   Minimum : %.2f", min)));
                    statsContainer.getChildren().add(new Label(String.format("   Maximum : %.2f", max)));
                    statsContainer.getChildren().add(new Label(String.format("   Moyenne : %.2f", moy)));
                } else {
                    statsContainer.getChildren().add(new Label("   Aucune valeur numérique valide."));
                }
            } else {
                // Pour QCM et Ouverte : distribution des réponses
                Map<String, Long> distribution = reponsesQuestion.stream()
                        .collect(Collectors.groupingBy(Reponse::getValeurReponse, Collectors.counting()));

                for (Map.Entry<String, Long> entry : distribution.entrySet()) {
                    statsContainer.getChildren().add(
                            new Label("   • \"" + entry.getKey() + "\" : " + entry.getValue() + " fois"));
                }
            }

            statsContainer.getChildren().add(new Separator());
            numero++;
        }

        if (questionnaire.getQuestions().isEmpty()) {
            statsContainer.getChildren().add(new Label("Aucune question dans ce questionnaire."));
        }
    }

    /**
     * Génère les graphiques JavaFX (PieChart pour QCM, BarChart pour numériques).
     */
    private void genererGraphiques() {
        chartsContainer.getChildren().clear();

        for (Question question : questionnaire.getQuestions()) {
            List<Reponse> reponsesQuestion = reponses.stream()
                    .filter(r -> r.getQuestion().getId() == question.getId())
                    .collect(Collectors.toList());

            if (reponsesQuestion.isEmpty()) continue;

            if ("CHOIX_MULTIPLE".equals(question.getType()) || "OUVERTE".equals(question.getType())) {
                // PieChart pour les questions à choix
                Map<String, Long> distribution = reponsesQuestion.stream()
                        .collect(Collectors.groupingBy(Reponse::getValeurReponse, Collectors.counting()));

                ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
                for (Map.Entry<String, Long> entry : distribution.entrySet()) {
                    pieData.add(new PieChart.Data(entry.getKey() + " (" + entry.getValue() + ")", entry.getValue()));
                }

                PieChart pieChart = new PieChart(pieData);
                pieChart.setTitle(question.getTexteQuestion());
                pieChart.setPrefHeight(300);
                chartsContainer.getChildren().add(pieChart);

            } else if ("NUMERIQUE".equals(question.getType())) {
                // BarChart pour les questions numériques
                CategoryAxis xAxis = new CategoryAxis();
                xAxis.setLabel("Participant");
                NumberAxis yAxis = new NumberAxis();
                yAxis.setLabel("Valeur");

                BarChart<String, Number> barChart = new BarChart<>(xAxis, yAxis);
                barChart.setTitle(question.getTexteQuestion());
                barChart.setPrefHeight(300);

                XYChart.Series<String, Number> series = new XYChart.Series<>();
                series.setName("Réponses");

                for (Reponse r : reponsesQuestion) {
                    try {
                        double val = Double.parseDouble(r.getValeurReponse());
                        series.getData().add(new XYChart.Data<>(r.getParticipant().getNom(), val));
                    } catch (NumberFormatException ignored) {}
                }

                barChart.getData().add(series);
                chartsContainer.getChildren().add(barChart);
            }
        }

        if (chartsContainer.getChildren().isEmpty()) {
            chartsContainer.getChildren().add(new Label("Aucune donnée à afficher en graphique."));
        }
    }

    // ---------- Export ----------

    @FXML
    public void handleExportCSV() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Enregistrer en CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv"));
        fileChooser.setInitialFileName(questionnaire.getTitre() + "_resultats.csv");
        File file = fileChooser.showSaveDialog(titreLabel.getScene().getWindow());

        if (file != null) {
            try {
                exportService.exporterCSV(file.getAbsolutePath(), questionnaire.getId());
                new Alert(Alert.AlertType.INFORMATION, "Export CSV réussi !\n" + file.getAbsolutePath()).showAndWait();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Erreur lors de l'export CSV : " + e.getMessage()).showAndWait();
            }
        }
    }

    @FXML
    public void handleExportPDF() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Enregistrer en PDF");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
        fileChooser.setInitialFileName(questionnaire.getTitre() + "_resultats.pdf");
        File file = fileChooser.showSaveDialog(titreLabel.getScene().getWindow());

        if (file != null) {
            try {
                exportService.exporterPDF(file.getAbsolutePath(), questionnaire.getId());
                new Alert(Alert.AlertType.INFORMATION, "Export PDF réussi !\n" + file.getAbsolutePath()).showAndWait();
            } catch (Exception e) {
                new Alert(Alert.AlertType.ERROR, "Erreur lors de l'export PDF : " + e.getMessage()).showAndWait();
            }
        }
    }

    @FXML
    public void handleFermer() {
        Stage stage = (Stage) titreLabel.getScene().getWindow();
        stage.close();
    }
}
