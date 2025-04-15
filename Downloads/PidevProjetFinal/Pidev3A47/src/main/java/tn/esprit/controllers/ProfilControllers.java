package tn.esprit.controllers;

import javafx.scene.control.TextField;

public class ProfilControllers {
    @javafx.fxml.FXML
    private TextField txPrenom;
    @javafx.fxml.FXML
    private TextField txAge;
    @javafx.fxml.FXML
    private TextField txNom;

    public void setTxPrenom(String  txPrenom) {
        this.txPrenom.setText(txPrenom);
    }

    public void setTxAge(String txAge) {
        this.txAge.setText(txAge);
    }

    public void setTxNom(String txNom) {
        this.txNom.setText(txNom);
    }
}
