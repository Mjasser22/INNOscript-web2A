package tn.esprit.entities;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "animals")
public class Animal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Enumerated(EnumType.STRING)
    private Species species;

    private int age;

    @Enumerated(EnumType.STRING)
    private HealthStatus healthStatus;
    
    @OneToMany(mappedBy = "animal", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SoinsDesAnimaux> soinsList = new ArrayList<>();

    public enum Species {
        DOG,
        CAT,
        BIRD,
        FISH,
        COW,
        SHEEP,
        GOAT,
        HORSE,
        CHICKEN,
        RABBIT,
        DONKEY,
        PIG,
        TURKEY,
        DUCK,
        OTHER
    }

    public enum HealthStatus {
        HEALTHY,
        SICK,
        RECOVERING,
        CRITICAL,
        TIME_TO_CHECK,
        GOOD
    }

    // Default constructor
    public Animal() {
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Species getSpecies() {
        return species;
    }

    public void setSpecies(Species species) {
        this.species = species;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public HealthStatus getHealthStatus() {
        return healthStatus;
    }

    public void setHealthStatus(HealthStatus healthStatus) {
        this.healthStatus = healthStatus;
    }
    
    public List<SoinsDesAnimaux> getSoinsList() {
        return soinsList;
    }
    
    public void setSoinsList(List<SoinsDesAnimaux> soinsList) {
        this.soinsList = soinsList;
    }
    
    // Helper methods for managing the relationship
    public void addSoins(SoinsDesAnimaux soins) {
        soinsList.add(soins);
        soins.setAnimal(this);
    }
    
    public void removeSoins(SoinsDesAnimaux soins) {
        soinsList.remove(soins);
        soins.setAnimal(null);
    }
}
