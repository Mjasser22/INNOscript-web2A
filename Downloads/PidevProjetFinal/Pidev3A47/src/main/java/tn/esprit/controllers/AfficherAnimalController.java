package tn.esprit.controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import tn.esprit.entities.Animal;
import tn.esprit.services.ServiceAnimal;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.List;
import java.util.ResourceBundle;

public class AfficherAnimalController implements Initializable {

    @FXML
    private TableView<Animal> tableAnimal;
    
    @FXML
    private TableColumn<Animal, Long> colId;
    
    @FXML
    private TableColumn<Animal, String> colName;
    
    @FXML
    private TableColumn<Animal, String> colSpecies;
    
    @FXML
    private TableColumn<Animal, Integer> colAge;
    
    @FXML
    private TableColumn<Animal, String> colHealthStatus;
    
    @FXML
    private Button btnAjouter;
    
    @FXML
    private Button btnModifier;
    
    @FXML
    private Button btnSupprimer;
    
    @FXML
    private Button btnInfo;
    
    private final ServiceAnimal serviceAnimal = new ServiceAnimal();
    private ObservableList<Animal> animalList = FXCollections.observableArrayList();
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colSpecies.setCellValueFactory(new PropertyValueFactory<>("species"));
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colHealthStatus.setCellValueFactory(new PropertyValueFactory<>("healthStatus"));
        
        refreshTable();
    }
    
    private void refreshTable() {
        try {
            List<Animal> animals = serviceAnimal.afficher();
            animalList.clear();
            animalList.addAll(animals);
            tableAnimal.setItems(animalList);
        } catch (SQLException e) {
            showError("Erreur", "Erreur lors du chargement des données: " + e.getMessage());
        }
    }
    
    @FXML
    public void ajouterAnimal(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AjouterAnimal.fxml"));
            Parent parent = loader.load();
            tableAnimal.getScene().setRoot(parent);
        } catch (IOException e) {
            showError("Erreur", "Erreur lors du chargement de la page: " + e.getMessage());
        }
    }
    
    @FXML
    public void modifierAnimal(ActionEvent actionEvent) {
        Animal selectedAnimal = tableAnimal.getSelectionModel().getSelectedItem();
        if (selectedAnimal == null) {
            showError("Erreur", "Veuillez sélectionner un animal à modifier");
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AjouterAnimal.fxml"));
            Parent parent = loader.load();
            AjouterAnimalController controller = loader.getController();
            controller.setAnimalAModifier(selectedAnimal);
            tableAnimal.getScene().setRoot(parent);
        } catch (IOException e) {
            showError("Erreur", "Erreur lors du chargement de la page: " + e.getMessage());
        }
    }
    
    @FXML
    public void supprimerAnimal(ActionEvent actionEvent) {
        Animal selectedAnimal = tableAnimal.getSelectionModel().getSelectedItem();
        if (selectedAnimal == null) {
            showError("Erreur", "Veuillez sélectionner un animal à supprimer");
            return;
        }
        
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirmation de suppression");
        confirmDialog.setHeaderText(null);
        confirmDialog.setContentText("Êtes-vous sûr de vouloir supprimer cet animal ?");

        if (confirmDialog.showAndWait().get() == ButtonType.OK) {
            try {
                serviceAnimal.supprimer(selectedAnimal.getId());
                refreshTable();
                showSuccess("Animal supprimé avec succès");
            } catch (SQLException e) {
                showError("Erreur", "Erreur lors de la suppression: " + e.getMessage());
            }
        }
    }
    
    @FXML
    public void voirDetails(ActionEvent actionEvent) {
        Animal selectedAnimal = tableAnimal.getSelectionModel().getSelectedItem();
        if (selectedAnimal == null) {
            showError("Erreur", "Veuillez sélectionner un animal pour voir ses informations");
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AnimalInfo.fxml"));
            Parent parent = loader.load();
            AnimalInfoController controller = loader.getController();
            controller.setAnimal(selectedAnimal);
            tableAnimal.getScene().setRoot(parent);
        } catch (IOException e) {
            showError("Erreur", "Erreur lors du chargement de la page: " + e.getMessage());
        }
    }
    
    @FXML
    public void voirSoins(ActionEvent actionEvent) {
        try {
            System.out.println("Tentative de chargement de la page des soins...");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AfficherSoinsDesAnimaux.fxml"));
            
            if (loader.getLocation() == null) {
                System.err.println("Le fichier FXML n'a pas été trouvé: /jasser/AfficherSoinsDesAnimaux.fxml");
                showError("Erreur", "Le fichier FXML n'a pas été trouvé. Vérifiez le chemin: /jasser/AfficherSoinsDesAnimaux.fxml");
                return;
            }
            
            System.out.println("Fichier FXML trouvé, chargement en cours...");
            Parent parent = loader.load();
            System.out.println("Fichier FXML chargé avec succès");
            
            tableAnimal.getScene().setRoot(parent);
            System.out.println("Scène mise à jour avec succès");
        } catch (IOException e) {
            System.err.println("Erreur lors du chargement de la page des soins: " + e.getMessage());
            e.printStackTrace();
            showError("Erreur", "Erreur lors du chargement de la page des soins: " + e.getMessage() + "\n" + e.getStackTrace()[0]);
        } catch (Exception e) {
            System.err.println("Erreur inattendue: " + e.getMessage());
            e.printStackTrace();
            showError("Erreur inattendue", "Une erreur inattendue s'est produite: " + e.getMessage() + "\n" + e.getStackTrace()[0]);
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