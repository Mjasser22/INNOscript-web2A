package tn.esprit.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory; 
import tn.esprit.entities.Animal;
import tn.esprit.entities.SoinsDesAnimaux;
import tn.esprit.services.ServiceAnimal;
import tn.esprit.services.ServiceSoinsDesAnimaux;
import javafx.scene.control.ListCell;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.ResourceBundle;

public class AjouterSoinsDesAnimauxController implements Initializable {

    @FXML
    private TextField txtDescription;
    
    @FXML
    private DatePicker datePicker;
    
    @FXML
    private TextField txtDuration;
    
    @FXML
    private ComboBox<Animal> comboAnimal;
    
    @FXML
    private Button btnAjouter;
    
    @FXML
    private Button btnRetour;
    
    private SoinsDesAnimaux soinsAModifier;
    private final ServiceSoinsDesAnimaux serviceSoins = new ServiceSoinsDesAnimaux();
    private final ServiceAnimal serviceAnimal = new ServiceAnimal();
    private ObservableList<Animal> animalList;
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        System.out.println("Initialisation du contrôleur AjouterSoinsDesAnimauxController...");
        animalList = FXCollections.observableArrayList();
        boolean hasAnimals = false;
        try {
            System.out.println("Chargement des animaux depuis la base de données...");
            List<Animal> animals = serviceAnimal.afficher();
            if (animals.isEmpty()) {
                System.out.println("Aucun animal trouvé dans la base de données");
                showError("Attention", "Aucun animal trouvé dans la base de données. Veuillez d'abord ajouter des animaux.");
                btnAjouter.setDisable(true);
            } else {
                hasAnimals = true;
                System.out.println(animals.size() + " animaux chargés avec succès");
                animalList.addAll(animals);
                comboAnimal.setItems(animalList);
                comboAnimal.setCellFactory(lv -> new ListCell<Animal>() {
                    @Override
                    protected void updateItem(Animal item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty ? "" : item.getName() + " (" + item.getSpecies() + ")");
                    }
                });
                comboAnimal.setButtonCell(new ListCell<Animal>() {
                    @Override
                    protected void updateItem(Animal item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(empty ? "Sélectionner un animal" : item.getName() + " (" + item.getSpecies() + ")");
                    }
                });
            }
            datePicker.setValue(LocalDate.now());
            txtDuration.textProperty().addListener((observable, oldValue, newValue) -> {
                if (!newValue.matches("\\d*")) {
                    txtDuration.setText(newValue.replaceAll("[^\\d]", ""));
                }
            });
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors du chargement des animaux: " + e.getMessage());
            e.printStackTrace();
            showError("Erreur de base de données", "Erreur lors du chargement des animaux: " + e.getMessage() + "\nVérifiez que la base de données est accessible.");
            btnAjouter.setDisable(true);
        } catch (Exception e) {
            System.err.println("Erreur inattendue lors de l'initialisation: " + e.getMessage());
            e.printStackTrace();
            showError("Erreur d'initialisation", "Une erreur inattendue s'est produite: " + e.getMessage());
            btnAjouter.setDisable(true);
        }
        btnAjouter.setDisable(!hasAnimals);
        System.out.println("Initialisation du contrôleur terminée");
    }
    
    public void setSoinsAModifier(SoinsDesAnimaux soins) {
        this.soinsAModifier = soins;
        txtDescription.setText(soins.getDescription());
        datePicker.setValue(soins.getStartDate());
        txtDuration.setText(String.valueOf(soins.getDuration()));
        comboAnimal.setValue(soins.getAnimal());
        
        // Change button text
        btnAjouter.setText("Modifier");
    }
    
    @FXML
    public void ajouterSoins(ActionEvent actionEvent) {
        // DEBUG: Show popup to confirm method is called
        Alert debugAlert = new Alert(Alert.AlertType.INFORMATION);
        debugAlert.setTitle("DEBUG");
        debugAlert.setHeaderText(null);
        debugAlert.setContentText("ajouterSoins called!");
        debugAlert.showAndWait();
        try {
            System.out.println("Tentative d'ajout/modification d'un soin...");
            // DEBUG: Print selected animal
            System.out.println("Selected animal: " + comboAnimal.getValue());
            if (validateInput()) {
                System.out.println("Validation des données réussie");
                SoinsDesAnimaux soins = new SoinsDesAnimaux();
                soins.setDescription(txtDescription.getText());
                soins.setStartDate(datePicker.getValue());
                soins.setDuration(Integer.parseInt(txtDuration.getText()));
                soins.setAnimal(comboAnimal.getValue());
                System.out.println("Données du soin préparées: " + soins);
                if (soinsAModifier == null) {
                    System.out.println("Ajout d'un nouveau soin...");
                    serviceSoins.ajouter(soins);
                    System.out.println("Soin ajouté avec succès");
                    showSuccess("Soin ajouté avec succès");
                } else {
                    System.out.println("Modification d'un soin existant...");
                    soins.setId(soinsAModifier.getId());
                    serviceSoins.modifier(soins);
                    System.out.println("Soin modifié avec succès");
                    showSuccess("Soin modifié avec succès");
                }
                retour(actionEvent);
            } else {
                System.out.println("Validation des données échouée");
            }
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de l'opération: " + e.getMessage());
            e.printStackTrace();
            showError("Erreur SQL", "Erreur lors de l'opération: " + e.getMessage() + "\n" + e.getStackTrace()[0]);
        } catch (NumberFormatException e) {
            System.err.println("Erreur de format de nombre: " + e.getMessage());
            showError("Erreur de format", "La durée doit être un nombre entier valide");
        } catch (Exception e) {
            System.err.println("Erreur inattendue: " + e.getMessage());
            e.printStackTrace();
            showError("Erreur inattendue", "Une erreur inattendue s'est produite: " + e.getMessage() + "\n" + e.getStackTrace()[0]);
        }
    }
    
    private boolean validateInput() {
        System.out.println("Validation des données...");
        
        if (txtDescription.getText() == null || txtDescription.getText().trim().isEmpty()) {
            System.err.println("Erreur de validation: Description vide");
            showError("Erreur de validation", "Veuillez entrer une description");
            txtDescription.requestFocus();
            return false;
        }
        
        if (datePicker.getValue() == null) {
            System.err.println("Erreur de validation: Date non sélectionnée");
            showError("Erreur de validation", "Veuillez sélectionner une date de début");
            datePicker.requestFocus();
            return false;
        }
        
        if (txtDuration.getText() == null || txtDuration.getText().trim().isEmpty()) {
            System.err.println("Erreur de validation: Durée vide");
            showError("Erreur de validation", "Veuillez entrer une durée en jours");
            txtDuration.requestFocus();
            return false;
        }
        
        try {
            int duration = Integer.parseInt(txtDuration.getText().trim());
            if (duration <= 0) {
                System.err.println("Erreur de validation: Durée invalide: " + duration);
                showError("Erreur de validation", "La durée doit être un nombre positif");
                txtDuration.requestFocus();
                return false;
            }
        } catch (NumberFormatException e) {
            System.err.println("Erreur de validation: Durée non numérique: " + txtDuration.getText());
            showError("Erreur de validation", "La durée doit être un nombre entier valide");
            txtDuration.requestFocus();
            return false;
        }
        
        if (comboAnimal.getValue() == null) {
            System.err.println("Erreur de validation: Animal non sélectionné");
            showError("Erreur de validation", "Veuillez sélectionner un animal");
            comboAnimal.requestFocus();
            return false;
        }
        
        System.out.println("Validation des données réussie");
        return true;
    }
    
    @FXML
    public void retour(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AfficherSoinsDesAnimaux.fxml"));
            Parent parent = loader.load();
            btnRetour.getScene().setRoot(parent);
        } catch (IOException e) {
            showError("Erreur", "Erreur lors du retour: " + e.getMessage());
        }
    }
    
    private void showError(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    
    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
} 