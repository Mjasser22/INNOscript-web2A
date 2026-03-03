package tn.esprit.controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.CheckBox;
import javafx.stage.FileChooser;
import tn.esprit.entities.Animal;
import tn.esprit.entities.Soin;
import tn.esprit.utils.PDFGenerator;
import tn.esprit.services.ServiceSoinsDesAnimaux;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.scene.chart.PieChart;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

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
    private Label lblNextCare;
    
    @FXML
    private Button btnRetour;
    
    @FXML
    private Button btnGeneratePDF;
    
    @FXML private javafx.scene.control.CheckBox chkFever;
    @FXML private javafx.scene.control.CheckBox chkVomiting;
    @FXML private javafx.scene.control.CheckBox chkDehydration;
    @FXML private javafx.scene.control.CheckBox chkLethargy;
    @FXML private javafx.scene.control.CheckBox chkLossOfAppetite;
    @FXML private javafx.scene.control.CheckBox chkCoughing;
    @FXML private javafx.scene.control.CheckBox chkSneezing;
    @FXML private javafx.scene.control.CheckBox chkDiarrhea;
    @FXML private javafx.scene.control.Button btnPredict;
    @FXML private javafx.scene.control.Label lblPredictionResult;
    @FXML private PieChart predictionChart;
    
    private Animal animal;
    private ServiceSoinsDesAnimaux serviceSoins = new ServiceSoinsDesAnimaux();
    
    public void setAnimal(Animal animal) {
        this.animal = animal;
        lblId.setText(String.valueOf(animal.getId()));
        lblName.setText(animal.getName());
        lblSpecies.setText(animal.getSpecies().name());
        lblAge.setText(String.valueOf(animal.getAge()));
        lblHealthStatus.setText(animal.getHealthStatus().name());
        
        // Afficher le prochain soin
        List<Soin> soins = serviceSoins.getSoinsByAnimal(animal.getId());
        Optional<Soin> prochainSoin = soins.stream()
            .filter(s -> s.getDate().isAfter(LocalDate.now()))
            .min(Comparator.comparing(Soin::getDate));
            
        if (prochainSoin.isPresent()) {
            lblNextCare.setText("Prévu pour le " + prochainSoin.get().getDate() + 
                              " - " + prochainSoin.get().getType());
        } else {
            lblNextCare.setText("Aucun soin prévu");
        }
    }
    
    @FXML
    public void generatePDF(ActionEvent event) {
        try {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Enregistrer le rapport PDF");
            fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf")
            );
            fileChooser.setInitialFileName("rapport_" + animal.getName() + ".pdf");
            
            File file = fileChooser.showSaveDialog(btnGeneratePDF.getScene().getWindow());
            if (file != null) {
                List<Soin> soins = serviceSoins.getSoinsByAnimal(animal.getId());
                PDFGenerator.generateSoinsReport(animal, soins, file.getAbsolutePath());
                
                Alert alert = new Alert(Alert.AlertType.INFORMATION);
                alert.setTitle("Succès");
                alert.setHeaderText(null);
                alert.setContentText("Le rapport PDF a été généré avec succès !");
                alert.showAndWait();
            }
        } catch (Exception e) {
            afficherErreur("Erreur lors de la génération du PDF", e.getMessage());
        }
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
    
    @FXML
    private void predictHealth() {
        java.util.List<String> selectedSymptoms = new java.util.ArrayList<>();
        if (chkFever.isSelected()) selectedSymptoms.add("fièvre");
        if (chkVomiting.isSelected()) selectedSymptoms.add("vomissements");
        if (chkDehydration.isSelected()) selectedSymptoms.add("déshydratation");
        if (chkLethargy.isSelected()) selectedSymptoms.add("léthargie");
        if (chkLossOfAppetite.isSelected()) selectedSymptoms.add("perte d'appétit");
        if (chkCoughing.isSelected()) selectedSymptoms.add("toux");
        if (chkSneezing.isSelected()) selectedSymptoms.add("éternuements");
        if (chkDiarrhea.isSelected()) selectedSymptoms.add("diarrhée");

        if (selectedSymptoms.isEmpty()) {
            lblPredictionResult.setText("Veuillez sélectionner au moins un symptôme.");
            lblPredictionResult.setTextFill(javafx.scene.paint.Color.RED);
            predictionChart.setVisible(false);
            return;
        }

        // Logique locale : dangereux si >= 3 symptômes
        boolean isDangerous = selectedSymptoms.size() >= 3;
        double dangerPercent = (selectedSymptoms.size() / 8.0) * 100.0;
        double safePercent = 100.0 - dangerPercent;
        String message = isDangerous ? "L'animal présente des symptômes inquiétants. Consultez un vétérinaire !" : "L'animal ne présente pas de danger immédiat.";
        lblPredictionResult.setText(message);
        lblPredictionResult.setTextFill(isDangerous ? javafx.scene.paint.Color.RED : javafx.scene.paint.Color.GREEN);

        ObservableList<PieChart.Data> chartData = FXCollections.observableArrayList();
        chartData.add(new PieChart.Data("Symptômes détectés (" + String.format("%.1f", dangerPercent) + "%)", dangerPercent));
        chartData.add(new PieChart.Data("Sans symptômes (" + String.format("%.1f", safePercent) + "%)", safePercent));
        predictionChart.setData(chartData);
        predictionChart.setVisible(true);
    }
    
    private void afficherErreur(String titre, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.show();
    }
} 