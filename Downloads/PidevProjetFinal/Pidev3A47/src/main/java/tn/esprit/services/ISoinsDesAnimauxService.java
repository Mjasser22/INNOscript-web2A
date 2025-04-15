package tn.esprit.services;

import tn.esprit.entities.SoinsDesAnimaux;
import java.sql.SQLException;
import java.util.List;

public interface ISoinsDesAnimauxService {
    void ajouter(SoinsDesAnimaux soins) throws SQLException;
    void modifier(SoinsDesAnimaux soins) throws SQLException;
    void supprimer(Long id) throws SQLException;
    List<SoinsDesAnimaux> afficher() throws SQLException;
    SoinsDesAnimaux getById(Long id) throws SQLException;
    List<SoinsDesAnimaux> getSoinsByAnimalId(Long animalId) throws SQLException;
} 