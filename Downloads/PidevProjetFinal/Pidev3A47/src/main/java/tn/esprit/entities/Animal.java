package tn.esprit.entities;

import jakarta.persistence.*;
import java.util.List;

@Entity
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
    
    @OneToMany(mappedBy = "animal", cascade = CascadeType.ALL)
    private List<Soin> soins;
    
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
    
    // Constructeurs
    public Animal() {}
    
    public Animal(String name, Species species, int age, HealthStatus healthStatus) {
        this.name = name;
        this.species = species;
        this.age = age;
        this.healthStatus = healthStatus;
    }
    
    // Getters et Setters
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
    
    public List<Soin> getSoins() {
        return soins;
    }
    
    public void setSoins(List<Soin> soins) {
        this.soins = soins;
    }
    
    @Override
    public String toString() {
        return name;
    }
}
