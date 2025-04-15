package tn.esprit.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import tn.esprit.entities.Animal;
import tn.esprit.services.ServiceAnimal;

import java.io.IOException;
import java.sql.SQLException;

public class AjouterAnimalController {

    @FXML
    private TextField txtFNom;
    
    @FXML
    private ComboBox<Animal.Species> speciesComboBox;
    
    @FXML
    private TextField txtFAge;
    
    @FXML
    private ComboBox<Animal.HealthStatus> healthStatusComboBox;
    
    @FXML
    private Button btnAjouter;
    
    @FXML
    private Button btnRetour;
    
    private ServiceAnimal serviceAnimal = new ServiceAnimal();
    private Animal animalAModifier;
    
    public void setAnimalAModifier(Animal animal) {
        this.animalAModifier = animal;
        txtFNom.setText(animal.getName());
        speciesComboBox.setValue(animal.getSpecies());
        txtFAge.setText(String.valueOf(animal.getAge()));
        healthStatusComboBox.setValue(animal.getHealthStatus());
        btnAjouter.setText("Modifier");
    }
    
    @FXML
    public void initialize() {
        speciesComboBox.getItems().addAll(Animal.Species.values());
        healthStatusComboBox.getItems().addAll(Animal.HealthStatus.values());
    }
    
    @FXML
    public void ajouterAnimal(ActionEvent actionEvent) {
        try {
            // Basic validation
            if (txtFNom.getText().isEmpty()) {
                afficherErreur("Erreur", "Le nom est obligatoire");
                return;
            }
            
            if (speciesComboBox.getValue() == null) {
                afficherErreur("Erreur", "L'espèce est obligatoire");
                return;
            }
            
            if (txtFAge.getText().isEmpty()) {
                afficherErreur("Erreur", "L'âge est obligatoire");
                return;
            }
            
            if (healthStatusComboBox.getValue() == null) {
                afficherErreur("Erreur", "Le statut de santé est obligatoire");
                return;
            }
            
            int age;
            try {
                age = Integer.parseInt(txtFAge.getText());
                if (age < 0) {
                    afficherErreur("Erreur", "L'âge doit être positif");
                    return;
                }
            } catch (NumberFormatException e) {
                afficherErreur("Erreur", "L'âge doit être un nombre entier");
                return;
            }
            
            if (animalAModifier == null) {
                Animal animal = new Animal();
                animal.setName(txtFNom.getText());
                animal.setSpecies(speciesComboBox.getValue());
                animal.setAge(age);
                animal.setHealthStatus(healthStatusComboBox.getValue());
                
                serviceAnimal.ajouter(animal);
                afficherInformation("Succès", "Animal ajouté avec succès");
            } else {
                animalAModifier.setName(txtFNom.getText());
                animalAModifier.setSpecies(speciesComboBox.getValue());
                animalAModifier.setAge(age);
                animalAModifier.setHealthStatus(healthStatusComboBox.getValue());
                
                serviceAnimal.modifier(animalAModifier);
                afficherInformation("Succès", "Animal modifié avec succès");
            }
            
            retour(actionEvent);
            
        } catch (SQLException e) {
            afficherErreur("Erreur de base de données", e.getMessage());
        } catch (Exception e) {
            afficherErreur("Erreur", e.getMessage());
        }
    }
    
    @FXML
    public void retour(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AfficherAnimal.fxml"));
            Parent parent = loader.load();
            btnRetour.getScene().setRoot(parent);
        } catch (IOException e) {
            afficherErreur("Erreur", e.getMessage());
        }
    }
    
    private void afficherErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.show();
    }
    
    private void afficherInformation(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.show();
    }
} 