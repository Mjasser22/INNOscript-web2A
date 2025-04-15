package tn.esprit.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import tn.esprit.entities.Animal;

import java.io.IOException;

public class AnimalInfoController {

    @FXML
    private Label lblId;
    
    @FXML
    private Label lblName;
    
    @FXML
    private Label lblSpecies;
    
    @FXML
    private Label lblAge;
    
    @FXML
    private Label lblHealthStatus;
    
    @FXML
    private Button btnRetour;
    
    private Animal animal;
    
    public void setAnimal(Animal animal) {
        this.animal = animal;
        lblId.setText(String.valueOf(animal.getId()));
        lblName.setText(animal.getName());
        lblSpecies.setText(animal.getSpecies().name());
        lblAge.setText(String.valueOf(animal.getAge()));
        lblHealthStatus.setText(animal.getHealthStatus().name());
    }
    
    @FXML
    public void retour(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AfficherAnimal.fxml"));
            Parent parent = loader.load();
            btnRetour.getScene().setRoot(parent);
        } catch (IOException e) {
            afficherErreur("Erreur lors du chargement de la page", e.getMessage());
        }
    }
    
    private void afficherErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.show();
    }
} 