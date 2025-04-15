package tn.esprit.entities;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "soins_des_animaux")
public class SoinsDesAnimaux {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String description;
    
    @Column(name = "start_date")
    private LocalDate startDate;
    
    private int duration;
    
    @ManyToOne
    @JoinColumn(name = "animal_id")
    private Animal animal;

    public SoinsDesAnimaux() {
    }

    public SoinsDesAnimaux(String description, LocalDate startDate, int duration, Animal animal) {
        this.description = description;
        this.startDate = startDate;
        this.duration = duration;
        this.animal = animal;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public Animal getAnimal() {
        return animal;
    }

    public void setAnimal(Animal animal) {
        this.animal = animal;
    }

    @Override
    public String toString() {
        return "SoinsDesAnimaux{" +
                "id=" + id +
                ", description='" + description + '\'' +
                ", startDate=" + startDate +
                ", duration=" + duration +
                ", animal=" + animal +
                '}';
    }
} 