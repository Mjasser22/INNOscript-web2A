package tn.esprit.services;

import tn.esprit.entities.SoinsDesAnimaux;
import tn.esprit.entities.Animal;
import tn.esprit.utils.MyDataBase;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import tn.esprit.entities.Soin;
import tn.esprit.utils.MyConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceSoinsDesAnimaux {
    private Connection connection;

    public ServiceSoinsDesAnimaux() {
        this.connection = MyDataBase.getInstance().getMyConnection();
    }

    public void ajouter(SoinsDesAnimaux soins) throws SQLException {
        String sql = "INSERT INTO soins_des_animaux (description, start_date, duration, animal_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setString(1, soins.getDescription());
            pst.setDate(2, Date.valueOf(soins.getStartDate()));
            pst.setInt(3, soins.getDuration());
            pst.setLong(4, soins.getAnimal().getId());
            pst.executeUpdate();
        }
    }

    public void modifier(SoinsDesAnimaux soins) throws SQLException {
        String sql = "UPDATE soins_des_animaux SET description = ?, start_date = ?, duration = ?, animal_id = ? WHERE id = ?";
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setString(1, soins.getDescription());
            pst.setDate(2, Date.valueOf(soins.getStartDate()));
            pst.setInt(3, soins.getDuration());
            pst.setLong(4, soins.getAnimal().getId());
            pst.setLong(5, soins.getId());
            pst.executeUpdate();
        }
    }

    public void supprimer(Long id) throws SQLException {
        String sql = "DELETE FROM soins_des_animaux WHERE id = ?";
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setLong(1, id);
            pst.executeUpdate();
        }
    }

    public List<SoinsDesAnimaux> afficher() throws SQLException {
        List<SoinsDesAnimaux> soinsList = new ArrayList<>();
        String sql = "SELECT s.*, a.name, a.species, a.age, a.health_status FROM soins_des_animaux s " +
                     "JOIN animals a ON s.animal_id = a.id";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                try {
                    SoinsDesAnimaux soins = new SoinsDesAnimaux();
                    soins.setId(rs.getLong("id"));
                    soins.setDescription(rs.getString("description"));
                    soins.setStartDate(rs.getDate("start_date").toLocalDate());
                    soins.setDuration(rs.getInt("duration"));
                    
                    // Create and set the associated Animal
                    Animal animal = new Animal();
                    animal.setId(rs.getLong("animal_id"));
                    animal.setName(rs.getString("name"));
                    animal.setSpecies(Animal.Species.valueOf(rs.getString("species")));
                    animal.setAge(rs.getInt("age"));
                    animal.setHealthStatus(Animal.HealthStatus.valueOf(rs.getString("health_status")));
                    
                    soins.setAnimal(animal);
                    soinsList.add(soins);
                } catch (SQLException e) {
                    System.err.println("Erreur lors de la lecture d'un enregistrement: " + e.getMessage());
                    // Continuer avec le prochain enregistrement
                } catch (IllegalArgumentException e) {
                    System.err.println("Erreur de conversion de données: " + e.getMessage());
                    // Continuer avec le prochain enregistrement
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de l'exécution de la requête: " + e.getMessage());
            throw e;
        }
        return soinsList;
    }

    public List<SoinsDesAnimaux> getSoinsByAnimalId(Long animalId) throws SQLException {
        List<SoinsDesAnimaux> soinsList = new ArrayList<>();
        String sql = "SELECT * FROM soins_des_animaux WHERE animal_id = ?";
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setLong(1, animalId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                SoinsDesAnimaux soins = new SoinsDesAnimaux();
                soins.setId(rs.getLong("id"));
                soins.setDescription(rs.getString("description"));
                soins.setStartDate(rs.getDate("start_date").toLocalDate());
                soins.setDuration(rs.getInt("duration"));
                
                // Get the animal from the database
                ServiceAnimal serviceAnimal = new ServiceAnimal();
                Animal animal = serviceAnimal.getById(animalId);
                soins.setAnimal(animal);
                
                soinsList.add(soins);
            }
        }
        return soinsList;
    }

    public SoinsDesAnimaux getById(Long id) throws SQLException {
        String sql = "SELECT s.*, a.name, a.species, a.age, a.health_status FROM soins_des_animaux s " +
                     "JOIN animals a ON s.animal_id = a.id WHERE s.id = ?";
        try (PreparedStatement pst = connection.prepareStatement(sql)) {
            pst.setLong(1, id);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                SoinsDesAnimaux soins = new SoinsDesAnimaux();
                soins.setId(rs.getLong("id"));
                soins.setDescription(rs.getString("description"));
                soins.setStartDate(rs.getDate("start_date").toLocalDate());
                soins.setDuration(rs.getInt("duration"));
                
                // Create and set the associated Animal
                Animal animal = new Animal();
                animal.setId(rs.getLong("animal_id"));
                animal.setName(rs.getString("name"));
                animal.setSpecies(Animal.Species.valueOf(rs.getString("species")));
                animal.setAge(rs.getInt("age"));
                animal.setHealthStatus(Animal.HealthStatus.valueOf(rs.getString("health_status")));
                
                soins.setAnimal(animal);
                return soins;
            }
        }
        return null;
    }

    public List<Soin> getSoinsByAnimal(Long animalId) {
        List<Soin> soins = new ArrayList<>();
        String req = "SELECT s FROM Soin s WHERE s.animal.id = :animalId";
        try {
            EntityManager em = MyConnection.getInstance().getEntityManager();
            TypedQuery<Soin> query = em.createQuery(req, Soin.class);
            query.setParameter("animalId", animalId);
            soins = query.getResultList();
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération des soins : " + e.getMessage());
        }
        return soins;
    }

    public List<Soin> afficherAllSoins() {
        List<Soin> soins = new ArrayList<>();
        String req = "SELECT s FROM Soin s";
        try {
            EntityManager em = MyConnection.getInstance().getEntityManager();
            TypedQuery<Soin> query = em.createQuery(req, Soin.class);
            soins = query.getResultList();
        } catch (Exception e) {
            System.err.println("Erreur lors de la récupération de tous les soins : " + e.getMessage());
        }
        return soins;
    }
} 