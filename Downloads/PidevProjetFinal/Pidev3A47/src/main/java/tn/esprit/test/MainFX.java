package tn.esprit.test;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import tn.esprit.utils.CreateAnimalTable;

import java.io.IOException;

public class MainFX extends Application {

    public static void main(String[] args) {
        // Create the animal table if it doesn't exist
        CreateAnimalTable.createTableIfNotExists();
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AfficherAnimal.fxml"));
            Parent parent = loader.load();
            Scene scene = new Scene(parent);
            primaryStage.setTitle("Gestion des Animaux");
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException e) {
            System.out.println("Error loading FXML: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 