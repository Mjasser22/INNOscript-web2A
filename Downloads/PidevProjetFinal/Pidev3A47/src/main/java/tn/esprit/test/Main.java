package tn.esprit.test;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import tn.esprit.utils.CreateAnimalTable;
import tn.esprit.utils.CreateSoinsDesAnimauxTable;

import java.io.IOException;

public class Main extends Application {

    public static void main(String[] args) {
        // Créer les tables si elles n'existent pas
        CreateAnimalTable.createTableIfNotExists();
        CreateSoinsDesAnimauxTable.createTableIfNotExists();
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AfficherAnimal.fxml"));
        try {
            Parent parent = loader.load();
            Scene scene = new Scene(parent);
            primaryStage.setTitle("Gestion des Animaux");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException e) {
            System.out.println(e.getMessage());
        }

    }
}
