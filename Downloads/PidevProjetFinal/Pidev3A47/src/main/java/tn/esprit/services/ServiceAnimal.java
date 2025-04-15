package tn.esprit.services;

import tn.esprit.entities.Animal;
import tn.esprit.utils.MyDataBase;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceAnimal {
    private Connection connection;

    public ServiceAnimal() {
        this.connection = MyDataBase.getInstance().getMyConnection();
    }

    public void ajouter(Animal animal) throws SQLException {
        String sql = "INSERT INTO animals (name, species, age, health_status) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setString(1, animal.getName());
            pst.setString(2, animal.getSpecies().name());
            pst.setInt(3, animal.getAge());
            pst.setString(4, animal.getHealthStatus().name());
            pst.executeUpdate();
        }
    }

    public void modifier(Animal animal) throws SQLException {
        String sql = "UPDATE animals SET name = ?, species = ?, age = ?, health_status = ? WHERE id = ?";
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setString(1, animal.getName());
            pst.setString(2, animal.getSpecies().name());
            pst.setInt(3, animal.getAge());
            pst.setString(4, animal.getHealthStatus().name());
            pst.setLong(5, animal.getId());
            pst.executeUpdate();
        }
    }

    public void supprimer(Long id) throws SQLException {
        String sql = "DELETE FROM animals WHERE id = ?";
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setLong(1, id);
            pst.executeUpdate();
        }
    }

    public List<Animal> afficher() throws SQLException {
        List<Animal> animals = new ArrayList<>();
        String sql = "SELECT * FROM animals";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Animal animal = new Animal();
                animal.setId(rs.getLong("id"));
                animal.setName(rs.getString("name"));
                animal.setSpecies(Animal.Species.valueOf(rs.getString("species")));
                animal.setAge(rs.getInt("age"));
                animal.setHealthStatus(Animal.HealthStatus.valueOf(rs.getString("health_status")));
                animals.add(animal);
            }
        }
        return animals;
    }

    public Animal getById(Long id) throws SQLException {
        String sql = "SELECT * FROM animals WHERE id = ?";
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setLong(1, id);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                Animal animal = new Animal();
                animal.setId(rs.getLong("id"));
                animal.setName(rs.getString("name"));
                animal.setSpecies(Animal.Species.valueOf(rs.getString("species")));
                animal.setAge(rs.getInt("age"));
                animal.setHealthStatus(Animal.HealthStatus.valueOf(rs.getString("health_status")));
                return animal;
            }
        }
        return null;
    }
} 