package tn.esprit.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Label;
import javafx.scene.control.Button;
import tn.esprit.entities.SoinsDesAnimaux;

import java.io.IOException;
import java.time.format.DateTimeFormatter;

public class SoinsDesAnimauxInfoController {

    @FXML
    private Label lblId;
    
    @FXML
    private Label lblDescription;
    
    @FXML
    private Label lblStartDate;
    
    @FXML
    private Label lblDuration;
    
    @FXML
    private Label lblAnimal;
    
    @FXML
    private Label lblAnimalSpecies;
    
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    
    public void setSoins(SoinsDesAnimaux soins) {
        lblId.setText(String.valueOf(soins.getId()));
        lblDescription.setText(soins.getDescription());
        lblStartDate.setText(soins.getStartDate().format(dateFormatter));
        lblDuration.setText(soins.getDuration() + " jours");
        lblAnimal.setText(soins.getAnimal().getName());
        lblAnimalSpecies.setText(soins.getAnimal().getSpecies().toString());
    }
    
    @FXML
    public void retour(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AfficherSoinsDesAnimaux.fxml"));
            Parent parent = loader.load();
            lblId.getScene().setRoot(parent);
        } catch (IOException e) {
            showError("Erreur", "Erreur lors du retour: " + e.getMessage());
        }
    }
    
    private void showError(String title, String content) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
} 