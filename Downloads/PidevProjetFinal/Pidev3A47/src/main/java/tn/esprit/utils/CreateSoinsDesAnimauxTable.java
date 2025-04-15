package tn.esprit.utils;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class CreateSoinsDesAnimauxTable {

    public static void createTableIfNotExists() {
        Connection connection = MyDataBase.getInstance().getMyConnection();
        try {
            Statement statement = connection.createStatement();
            String sql = "CREATE TABLE IF NOT EXISTS soins_des_animaux (" +
                    "id BIGINT AUTO_INCREMENT PRIMARY KEY, " +
                    "description VARCHAR(500) NOT NULL, " +
                    "start_date DATE NOT NULL, " +
                    "duration INT NOT NULL, " +
                    "animal_id BIGINT NOT NULL, " +
                    "FOREIGN KEY (animal_id) REFERENCES animals(id) ON DELETE CASCADE" +
                    ")";
            statement.executeUpdate(sql);
            System.out.println("Table 'soins_des_animaux' created or already exists");
        } catch (SQLException e) {
            System.out.println("Error creating table 'soins_des_animaux': " + e.getMessage());
        }
    }
} 