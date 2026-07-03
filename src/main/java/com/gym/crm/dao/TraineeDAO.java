package com.gym.crm.dao;

import com.gym.crm.model.Trainee;
import com.gym.crm.model.Trainer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public class TraineeDAO {

    @PersistenceContext
    private EntityManager entityManager;

    public Trainee save(Trainee trainee) {
        if (trainee.getId() == null) {
            entityManager.persist(trainee);
            return trainee;
        } else {
            return entityManager.merge(trainee);
        }
    }

    public Trainee findById(Long id) {
        return entityManager.find(Trainee.class, id);
    }

    public Trainee findByUsername(String username) {
        List<Trainee> results = entityManager.createQuery(
                        "SELECT t FROM Trainee t WHERE t.user.username = :username", Trainee.class)
                .setParameter("username", username)
                .getResultList();
        return results.isEmpty() ? null : results.get(0);
    }

    public void delete(Trainee trainee) {
        entityManager.remove(entityManager.contains(trainee) ? trainee : entityManager.merge(trainee));
    }

    public List<Trainee> findAll() {
        return entityManager.createQuery("SELECT t FROM Trainee t", Trainee.class).getResultList();
    }

    // Requirement 17: Get trainers list that not assigned on trainee by trainee's username
    public List<Trainer> findUnassignedActiveTrainers(String traineeUsername) {
        return entityManager.createQuery(
                        "SELECT tr FROM Trainer tr WHERE tr.user.isActive = true AND tr.id NOT IN " +
                                "(SELECT tr2.id FROM Trainee t JOIN t.trainers tr2 WHERE t.user.username = :username)", Trainer.class)
                .setParameter("username", traineeUsername)
                .getResultList();
    }
}