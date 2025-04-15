package tn.esprit.utils;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class CreateAnimalTable {

    public static void createTableIfNotExists() {
        Connection connection = MyDataBase.getInstance().getMyConnection();
        try {
            Statement statement = connection.createStatement();
            String sql = "CREATE TABLE IF NOT EXISTS animals (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                    "name VARCHAR(100) NOT NULL, " +
                    "species VARCHAR(100) NOT NULL, " +
                    "age INT NOT NULL, " +
                    "health_status VARCHAR(100) NOT NULL" +
                    ")";
            statement.executeUpdate(sql);
            System.out.println("Table 'animals' created or already exists");
        } catch (SQLException e) {
            System.out.println("Error creating table 'animals': " + e.getMessage());
        }
    }
} 