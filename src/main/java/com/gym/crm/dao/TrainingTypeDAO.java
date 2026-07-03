package com.gym.crm.dao;

import com.gym.crm.model.TrainingType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class TrainingTypeDAO {

    @PersistenceContext
    private EntityManager entityManager;

    public TrainingType save(TrainingType type) {
        if (type.getId() == null) {
            entityManager.persist(type);
            return type;
        } else {
            return entityManager.merge(type);
        }
    }

    public TrainingType findById(Long id) {
        return entityManager.find(TrainingType.class, id);
    }

    public TrainingType findByName(String name) {
        List<TrainingType> results = entityManager.createQuery(
                        "SELECT t FROM TrainingType t WHERE t.trainingTypeName = :name", TrainingType.class)
                .setParameter("name", name)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public List<TrainingType> findAll() {
        return entityManager.createQuery("SELECT t FROM TrainingType t", TrainingType.class).getResultList();
    }
}