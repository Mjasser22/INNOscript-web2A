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
import tn.esprit.entities.SoinsDesAnimaux;
import tn.esprit.services.ServiceSoinsDesAnimaux;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.ResourceBundle;

public class AfficherSoinsDesAnimauxController implements Initializable {

    @FXML
    private TableView<SoinsDesAnimaux> tableSoins;
    
    @FXML
    private TableColumn<SoinsDesAnimaux, Long> colId;
    
    @FXML
    private TableColumn<SoinsDesAnimaux, String> colDescription;
    
    @FXML
    private TableColumn<SoinsDesAnimaux, String> colStartDate;
    
    @FXML
    private TableColumn<SoinsDesAnimaux, Integer> colDuration;
    
    @FXML
    private TableColumn<SoinsDesAnimaux, String> colAnimal;
    
    @FXML
    private Button btnAjouter;
    
    @FXML
    private Button btnModifier;
    
    @FXML
    private Button btnSupprimer;
    
    @FXML
    private Button btnInfo;
    
    @FXML
    private Button btnRetour;
    
    private final ServiceSoinsDesAnimaux serviceSoins = new ServiceSoinsDesAnimaux();
    private ObservableList<SoinsDesAnimaux> soinsList = FXCollections.observableArrayList();
    
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        try {
            colId.setCellValueFactory(new PropertyValueFactory<>("id"));
            colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
            
            // Utiliser une cellule personnalisée pour formater la date
            colStartDate.setCellValueFactory(cellData -> {
                LocalDate date = cellData.getValue().getStartDate();
                if (date != null) {
                    return new javafx.beans.property.SimpleStringProperty(
                        date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
                    );
                }
                return new javafx.beans.property.SimpleStringProperty("");
            });
            
            colDuration.setCellValueFactory(new PropertyValueFactory<>("duration"));
            
            // Custom cell factory for animal name
            colAnimal.setCellValueFactory(cellData -> {
                Animal animal = cellData.getValue().getAnimal();
                if (animal != null) {
                    return new javafx.beans.property.SimpleStringProperty(animal.getName());
                }
                return new javafx.beans.property.SimpleStringProperty("");
            });
            
            refreshTable();
        } catch (Exception e) {
            showError("Erreur d'initialisation", "Erreur lors de l'initialisation du contrôleur: " + e.getMessage());
        }
    }
    
    private void refreshTable() {
        try {
            List<SoinsDesAnimaux> soins = serviceSoins.afficher();
            soinsList.clear();
            soinsList.addAll(soins);
            tableSoins.setItems(soinsList);
        } catch (SQLException e) {
            showError("Erreur lors du chargement des données", e.getMessage());
        }
    }
    
    @FXML
    public void ajouterSoins(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AjouterSoinsDesAnimaux.fxml"));
            Parent parent = loader.load();
            btnAjouter.getScene().setRoot(parent);
        } catch (IOException e) {
            showError("Erreur lors du chargement de la page", e.getMessage());
        }
    }
    
    @FXML
    public void modifierSoins(ActionEvent actionEvent) {
        SoinsDesAnimaux selectedSoins = tableSoins.getSelectionModel().getSelectedItem();
        if (selectedSoins == null) {
            showError("Erreur", "Veuillez sélectionner un soin à modifier");
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AjouterSoinsDesAnimaux.fxml"));
            Parent parent = loader.load();
            AjouterSoinsDesAnimauxController controller = loader.getController();
            controller.setSoinsAModifier(selectedSoins);
            btnModifier.getScene().setRoot(parent);
        } catch (IOException e) {
            showError("Erreur lors du chargement de la page", e.getMessage());
        }
    }
    
    @FXML
    public void supprimerSoins(ActionEvent actionEvent) {
        SoinsDesAnimaux selectedSoins = tableSoins.getSelectionModel().getSelectedItem();
        if (selectedSoins == null) {
            showError("Erreur", "Veuillez sélectionner un soin à supprimer");
            return;
        }
        
        Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
        confirmDialog.setTitle("Confirmation de suppression");
        confirmDialog.setHeaderText(null);
        confirmDialog.setContentText("Êtes-vous sûr de vouloir supprimer ce soin ?");

        if (confirmDialog.showAndWait().get() == ButtonType.OK) {
            try {
                serviceSoins.supprimer(selectedSoins.getId());
                refreshTable();
                showSuccess("Soin supprimé avec succès");
            } catch (SQLException e) {
                showError("Erreur lors de la suppression", e.getMessage());
            }
        }
    }
    
    @FXML
    public void afficherInfo(ActionEvent actionEvent) {
        SoinsDesAnimaux selectedSoins = tableSoins.getSelectionModel().getSelectedItem();
        if (selectedSoins == null) {
            showError("Erreur", "Veuillez sélectionner un soin pour voir ses informations");
            return;
        }
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/SoinsDesAnimauxInfo.fxml"));
            Parent parent = loader.load();
            SoinsDesAnimauxInfoController controller = loader.getController();
            controller.setSoins(selectedSoins);
            btnInfo.getScene().setRoot(parent);
        } catch (IOException e) {
            showError("Erreur lors du chargement de la page", e.getMessage());
        }
    }
    
    @FXML
    public void retour(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AfficherAnimal.fxml"));
            Parent parent = loader.load();
            btnRetour.getScene().setRoot(parent);
        } catch (IOException e) {
            showError("Erreur lors du retour à la page précédente", e.getMessage());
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