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
import javafx.scene.chart.PieChart;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import tn.esprit.entities.Animal;
import tn.esprit.services.ServiceAnimal;

import java.io.IOException;
import java.net.URL;
import java.sql.SQLException;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.stream.Collectors;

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

    @FXML
    private Button btnTriAlphabet;

    @FXML
    private Button btnTriAge;

    @FXML
    private Button btnStats;

    @FXML
    private Button btnGlobalPDF;

    @FXML
    private TextField txtRecherche;

    @FXML
    private Button btnRecherche;

    private final ServiceAnimal serviceAnimal = new ServiceAnimal();
    private ObservableList<Animal> animalList = FXCollections.observableArrayList();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colSpecies.setCellValueFactory(new PropertyValueFactory<>("species"));
        colAge.setCellValueFactory(new PropertyValueFactory<>("age"));
        colHealthStatus.setCellValueFactory(new PropertyValueFactory<>("healthStatus"));

        colId.setVisible(false);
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
        loadScene("/jasser/AjouterAnimal.fxml");
    }

    @FXML
    public void modifierAnimal(ActionEvent actionEvent) {
        Animal selectedAnimal = tableAnimal.getSelectionModel().getSelectedItem();
        if (selectedAnimal == null) {
            showError("Erreur", "Veuillez sélectionner un animal à modifier");
            return;
        }
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AjouterAnimal.fxml"));
        loadSceneWithController(loader, selectedAnimal);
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
    public void voirSoins(ActionEvent actionEvent) {
        Alert debugAlert = new Alert(Alert.AlertType.INFORMATION);
        debugAlert.setTitle("DEBUG");
        debugAlert.setHeaderText(null);
        debugAlert.setContentText("voirSoins called!");
        debugAlert.showAndWait();
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AfficherSoinsDesAnimaux.fxml"));
            Parent parent = loader.load();
            tableAnimal.getScene().setRoot(parent);
        } catch (IOException e) {
            showError("Erreur", "Erreur lors du chargement de la page des soins: " + e.getMessage());
        } catch (Exception e) {
            showError("Erreur inattendue", "Une erreur inattendue s'est produite: " + e.getMessage());
        }
    }

    @FXML
    public void voirDetails(ActionEvent actionEvent) {
        Animal selectedAnimal = tableAnimal.getSelectionModel().getSelectedItem();
        if (selectedAnimal == null) {
            showError("Erreur", "Veuillez sélectionner un animal pour voir ses informations");
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AnimalInfo.fxml"));
        loadSceneWithController(loader, selectedAnimal);
    }

    @FXML
    public void ouvrirStatistiques(ActionEvent actionEvent) {
        loadScene("/jasser/Statistiques.fxml");
    }

    @FXML
    public void genererPDFGlobal(ActionEvent event) {
        try {
            javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
            fileChooser.setTitle("Enregistrer le rapport PDF global");
            fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));
            fileChooser.setInitialFileName("rapport_global.pdf");

            java.io.File file = null;
            if (btnGlobalPDF != null && btnGlobalPDF.getScene() != null) {
                file = fileChooser.showSaveDialog(btnGlobalPDF.getScene().getWindow());
            } else if (btnStats != null && btnStats.getScene() != null) {
                file = fileChooser.showSaveDialog(btnStats.getScene().getWindow());
            } else {
                file = fileChooser.showSaveDialog(null);
            }

            if (file != null) {
                List<Animal> animals = serviceAnimal.afficher();
                List<tn.esprit.entities.Soin> soins = new tn.esprit.services.ServiceSoinsDesAnimaux().afficherAllSoins();
                tn.esprit.utils.PDFGenerator.generateGlobalReport(animals, soins, file.getAbsolutePath());
                showSuccess("Le rapport PDF global a été généré avec succès !");
            }
        } catch (Exception e) {
            showError("Erreur", "Erreur lors de la génération du PDF global: " + e.getMessage());
        }
    }

    @FXML
    public void rechercherAnimal(ActionEvent actionEvent) {
        String searchText = txtRecherche.getText();
        if (searchText == null || searchText.isEmpty()) {
            tableAnimal.setItems(animalList); // Show all if search is empty
            return;
        }
        ObservableList<Animal> filteredList = FXCollections.observableArrayList();
        for (Animal animal : animalList) {
            if (animal.getName().toLowerCase().contains(searchText.toLowerCase())) {
                filteredList.add(animal);
            }
        }
        tableAnimal.setItems(filteredList);
    }

    @FXML
    public void ouvrirTableSoins(ActionEvent actionEvent) {
        loadScene("/jasser/AfficherSoinsDesAnimaux.fxml");
    }

    private void loadScene(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent parent = loader.load();
            tableAnimal.getScene().setRoot(parent);
        } catch (IOException e) {
            showError("Erreur", "Erreur lors du chargement de la page: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadSceneWithController(FXMLLoader loader, Animal selectedAnimal) {
        try {
            Parent parent = loader.load();
            Object controller = loader.getController();
            if (controller instanceof AjouterAnimalController) {
                ((AjouterAnimalController) controller).setAnimalAModifier(selectedAnimal);
            } else if (controller instanceof AnimalInfoController) {
                ((AnimalInfoController) controller).setAnimal(selectedAnimal);
            }
            tableAnimal.getScene().setRoot(parent);
        } catch (IOException e) {
            showError("Erreur", "Erreur lors du chargement de la page: " + e.getMessage());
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
