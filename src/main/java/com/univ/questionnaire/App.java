package com.univ.questionnaire;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // Initialiser la base de données automatiquement
        com.univ.questionnaire.dao.DatabaseConnection.initDatabase();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/univ/questionnaire/views/dashboard.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root, 800, 600);
        stage.setScene(scene);
        stage.setTitle("Application de Gestion de Questionnaires");
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
