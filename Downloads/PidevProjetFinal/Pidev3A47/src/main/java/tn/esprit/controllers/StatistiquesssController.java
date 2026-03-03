package tn.esprit.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import tn.esprit.entities.Animal;
import tn.esprit.services.ServiceAnimal;
import tn.esprit.services.ServiceSoinsDesAnimaux;
import tn.esprit.utils.PDFGenerator;

import java.io.IOException;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StatistiquesssController {
    @FXML
    private PieChart animalStatsChart;
    @FXML
    private Button btnRetour;
    @FXML
    private Button btnGlobalPDF;

    private final ServiceAnimal serviceAnimal = new ServiceAnimal();

    @FXML
    public void initialize() {
        try {
            List<Animal> animals = serviceAnimal.afficher();
            if (animals == null || animals.isEmpty()) return;
            int total = animals.size();
            Map<Animal.Species, Long> speciesCount = animals.stream()
                .collect(Collectors.groupingBy(Animal::getSpecies, Collectors.counting()));
            animalStatsChart.getData().clear();
            for (Map.Entry<Animal.Species, Long> entry : speciesCount.entrySet()) {
                double percent = (entry.getValue() * 100.0) / total;
                animalStatsChart.getData().add(
                    new PieChart.Data(entry.getKey().name() + " (" + String.format("%.1f", percent) + "%)", entry.getValue())
                );
            }
        } catch (Exception e) {
            showError("Erreur lors du chargement des statistiques: " + e.getMessage());
        }
    }

    @FXML
    public void retour(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/jasser/AfficherAnimal.fxml"));
            Parent parent = loader.load();
            btnRetour.getScene().setRoot(parent);
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText("Erreur lors du retour: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    public void genererPDFGlobal(ActionEvent event) {
        try {
            javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
            fileChooser.setTitle("Enregistrer le rapport PDF global");
            fileChooser.getExtensionFilters().add(
                new javafx.stage.FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf")
            );
            fileChooser.setInitialFileName("rapport_global.pdf");
            java.io.File file = fileChooser.showSaveDialog(btnRetour.getScene().getWindow());
            if (file != null) {
                List<Animal> animals = serviceAnimal.afficher();
                List<tn.esprit.entities.Soin> soins = new ServiceSoinsDesAnimaux().afficherAllSoins();
                PDFGenerator.generateGlobalReport(animals, soins, file.getAbsolutePath());
                showInfo("Le rapport PDF global a été généré avec succès !");
            }
        } catch (Exception e) {
            showError("Erreur lors de la génération du PDF global: " + e.getMessage());
        }
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
    private void showInfo(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
