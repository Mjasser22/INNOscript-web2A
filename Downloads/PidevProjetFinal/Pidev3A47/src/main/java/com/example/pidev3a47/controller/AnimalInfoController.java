package com.example.pidev3a47.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.CheckBox;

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
    private Label lblPredictionResult;
    
    @FXML
    private CheckBox chkFever;
    @FXML
    private CheckBox chkVomiting;
    @FXML
    private CheckBox chkDehydration;
    @FXML
    private CheckBox chkLethargy;
    @FXML
    private CheckBox chkLossOfAppetite;
    @FXML
    private CheckBox chkCoughing;
    @FXML
    private CheckBox chkSneezing;
    @FXML
    private CheckBox chkDiarrhea;
    
    @FXML
    private Button btnPredict;
    @FXML
    private Button btnGeneratePDF;
    @FXML
    private Button btnRetour;
    
   
  
        
    
    @FXML
    private void generatePDF() {
        // Existing PDF generation code
    }
    
    @FXML
    private void retour() {
        // Existing return code
    }
    
    // Method to set animal information
    public void setAnimalInfo(String id, String name, String species, String age, String healthStatus, String nextCare) {
        lblId.setText(id);
        lblName.setText(name);
        lblSpecies.setText(species);
        lblAge.setText(age);
        lblHealthStatus.setText(healthStatus);
        lblNextCare.setText(nextCare);
    }
} 