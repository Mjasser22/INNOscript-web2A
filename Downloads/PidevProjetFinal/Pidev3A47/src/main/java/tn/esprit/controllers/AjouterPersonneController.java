package tn.esprit.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import tn.esprit.entities.Animal;
import tn.esprit.services.ServiceAnimal;

import java.util.HashMap;
import java.util.Map;

public class AjouterPersonneController {
    @FXML
    private TextField txtFNom;
    @FXML
    private ComboBox<Animal.Species> speciesComboBox;
    @FXML
    private TextField txtFAge;
    @FXML
    private ComboBox<Animal.HealthStatus> healthStatusComboBox;
    @FXML
    private ImageView speciesImageView;

    private ServiceAnimal animalService;
    private Map<Animal.Species, String> speciesImages;

    @FXML
    public void initialize() {
        animalService = new ServiceAnimal();
        
        // Initialize species images mapping
        initializeSpeciesImages();
        
        // Initialize species ComboBox
        speciesComboBox.getItems().addAll(Animal.Species.values());
        
        // Initialize health status ComboBox
        healthStatusComboBox.getItems().addAll(Animal.HealthStatus.values());
        
        // Add input validation for age field
        txtFAge.textProperty().addListener((observable, oldValue, newValue) -> {
            if (!newValue.matches("\\d*")) {
                txtFAge.setText(newValue.replaceAll("[^\\d]", ""));
            }
        });

        // Add listener for species selection
        speciesComboBox.setOnAction(e -> updateSpeciesImage());
    }

    private void initializeSpeciesImages() {
        speciesImages = new HashMap<>();
        speciesImages.put(Animal.Species.DOG, "/images/dog.png");
        speciesImages.put(Animal.Species.CAT, "/images/cat.png");
        speciesImages.put(Animal.Species.COW, "/images/cow.png");
        speciesImages.put(Animal.Species.SHEEP, "/images/sheep.png");
        speciesImages.put(Animal.Species.GOAT, "/images/goat.png");
        speciesImages.put(Animal.Species.HORSE, "/images/horse.png");
        speciesImages.put(Animal.Species.CHICKEN, "/images/chicken.png");
        speciesImages.put(Animal.Species.RABBIT, "/images/rabbit.png");
        speciesImages.put(Animal.Species.DONKEY, "/images/donkey.png");
        speciesImages.put(Animal.Species.PIG, "/images/pig.png");
        speciesImages.put(Animal.Species.TURKEY, "/images/turkey.png");
        speciesImages.put(Animal.Species.DUCK, "/images/duck.png");
    }

    private void updateSpeciesImage() {
        Animal.Species selectedSpecies = speciesComboBox.getValue();
        if (selectedSpecies != null && speciesImages.containsKey(selectedSpecies)) {
            String imagePath = speciesImages.get(selectedSpecies);
            try {
                Image image = new Image(getClass().getResourceAsStream(imagePath));
                speciesImageView.setImage(image);
            } catch (Exception e) {
                System.err.println("Error loading image: " + imagePath);
            }
        }
    }

    @FXML
    public void ajouterPerson(ActionEvent actionEvent) {
        // Validate inputs
        if (txtFNom.getText().trim().isEmpty()) {
            showError("Name is required");
            return;
        }

        if (speciesComboBox.getValue() == null) {
            showError("Please select a species");
            return;
        }

        if (txtFAge.getText().trim().isEmpty()) {
            showError("Age is required");
            return;
        }

        try {
            int age = Integer.parseInt(txtFAge.getText().trim());
            if (age < 0) {
                showError("Age cannot be negative");
                return;
            }
        } catch (NumberFormatException e) {
            showError("Please enter a valid age");
            return;
        }

        if (healthStatusComboBox.getValue() == null) {
            showError("Please select a health status");
            return;
        }

        // Create and save animal
        Animal animal = new Animal();
        animal.setName(txtFNom.getText().trim());
        animal.setSpecies(speciesComboBox.getValue());
        animal.setAge(Integer.parseInt(txtFAge.getText().trim()));
        animal.setHealthStatus(healthStatusComboBox.getValue());

        try {
            animalService.ajouter(animal);
            showSuccess("Animal added successfully!");
            Stage stage = (Stage) txtFNom.getScene().getWindow();
            stage.close();
        } catch (Exception e) {
            showError("Error saving animal: " + e.getMessage());
        }
    }

    @FXML
    private void handleCancel() {
        Stage stage = (Stage) txtFNom.getScene().getWindow();
        stage.close();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showSuccess(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
