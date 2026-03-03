package tn.esprit.utils;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class MyConnection {
    private static MyConnection instance;
    private EntityManager entityManager;
    private EntityManagerFactory entityManagerFactory;
    
    private MyConnection() {
        entityManagerFactory = Persistence.createEntityManagerFactory("default");
        entityManager = entityManagerFactory.createEntityManager();
    }
    
    public static MyConnection getInstance() {
        if (instance == null) {
            instance = new MyConnection();
        }
        return instance;
    }
    
    public EntityManager getEntityManager() {
        return entityManager;
    }
    
    public void closeConnection() {
        if (entityManager != null) {
            entityManager.close();
        }
        if (entityManagerFactory != null) {
            entityManagerFactory.close();
        }
    }
} 