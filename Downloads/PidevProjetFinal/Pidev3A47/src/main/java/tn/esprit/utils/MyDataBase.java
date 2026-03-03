package tn.esprit.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;

public class MyDataBase {

    private static MyDataBase instance;
    private Connection connection;

    private MyDataBase() {
        try {
            // Vérifier si le driver MySQL est disponible
            Class.forName("com.mysql.cj.jdbc.Driver");
            
            // Tenter la connexion
            connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/animals", "root", "");
            System.out.println("Connexion à la base de données réussie!");
            
            // Créer les tables
            createTable();
        } catch (ClassNotFoundException e) {
            System.err.println("Erreur de driver: Le driver MySQL n'a pas été trouvé. Vérifiez que la dépendance mysql-connector-java est présente dans votre pom.xml.");
        } catch (SQLException e) {
            // Essayer de créer la base de données si elle n'existe pas
            try {
                Connection tempConnection = DriverManager.getConnection("jdbc:mysql://localhost:3306", "root", "");
                Statement stmt = tempConnection.createStatement();
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS animals");
                stmt.close();
                tempConnection.close();
                
                // Réessayer la connexion à la base de données nouvellement créée
                connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/animals", "root", "");
                System.out.println("Base de données 'animals' créée et connexion réussie!");
                
                // Créer les tables
                createTable();
            } catch (SQLException ex) {
                System.err.println("Erreur de connexion: Impossible de se connecter à la base de données: " + ex.getMessage() + 
                         "\nVérifiez que MySQL est installé et en cours d'exécution.");
            }
        }
    }

    public static MyDataBase getInstance() {
        if (instance == null) {
            instance = new MyDataBase();
        }
        return instance;
    }

    public Connection getMyConnection() {
        return connection;
    }

    private void createTable() {
        try (Statement stmt = connection.createStatement()) {
            // Création de la table animals si elle n'existe pas
            String createAnimalsTable = "CREATE TABLE IF NOT EXISTS animals (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT, " +
                    "name VARCHAR(50) NOT NULL, " +
                    "species VARCHAR(50) NOT NULL, " +
                    "age INT NOT NULL, " +
                    "health_status VARCHAR(50) NOT NULL" +
                    ")";
            stmt.execute(createAnimalsTable);
            System.out.println("Table 'animals' créée ou déjà existante");

            // Création de la table soins_des_animaux si elle n'existe pas
            String createSoinsTable = "CREATE TABLE IF NOT EXISTS soins_des_animaux (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT, " +
                    "description TEXT NOT NULL, " +
                    "start_date DATE NOT NULL, " +
                    "duration INT NOT NULL, " +
                    "animal_id BIGINT NOT NULL, " +
                    "FOREIGN KEY (animal_id) REFERENCES animals(id) ON DELETE CASCADE" +
                    ")";
            stmt.execute(createSoinsTable);
            System.out.println("Table 'soins_des_animaux' créée ou déjà existante");

        } catch (SQLException e) {
            System.err.println("Erreur de création des tables: Impossible de créer les tables: " + e.getMessage());
        }
    }
    
    private void showError(String title, String content) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
        System.err.println(title + ": " + content);
    }
}
