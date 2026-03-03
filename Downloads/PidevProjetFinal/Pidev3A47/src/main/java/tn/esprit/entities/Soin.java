package tn.esprit.entities;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class Soin {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    
    private String type;
    private String description;
    private LocalDate date;
    
    @ManyToOne
    @JoinColumn(name = "animal_id")
    private Animal animal;
    
    // Constructeurs
    public Soin() {}
    
    public Soin(String type, String description, LocalDate date) {
        this.type = type;
        this.description = description;
        this.date = date;
    }
    
    // Getters et Setters
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getType() {
        return type;
    }
    
    public void setType(String type) {
        this.type = type;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public LocalDate getDate() {
        return date;
    }
    
    public void setDate(LocalDate date) {
        this.date = date;
    }
    
    public Animal getAnimal() {
        return animal;
    }
    
    public void setAnimal(Animal animal) {
        this.animal = animal;
    }
} 