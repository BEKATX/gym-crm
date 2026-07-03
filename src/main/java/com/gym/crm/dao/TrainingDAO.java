package com.gym.crm.dao;

import com.gym.crm.model.Training;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.util.Date;
import java.util.List;

@Repository
public class TrainingDAO {

    @PersistenceContext
    private EntityManager entityManager;

    public Training save(Training training) {
        if (training.getId() == null) {
            entityManager.persist(training);
            return training;
        } else {
            return entityManager.merge(training);
        }
    }

    public Training findById(Long id) {
        return entityManager.find(Training.class, id);
    }

    public List<Training> findAll() {
        return entityManager.createQuery("SELECT t FROM Training t", Training.class).getResultList();
    }

    // Requirement 14: Get Trainee Trainings List by trainee username and criteria
    public List<Training> findTraineeTrainings(String username, Date fromDate, Date toDate, String trainerName, String trainingTypeName) {
        StringBuilder jpql = new StringBuilder("SELECT t FROM Training t WHERE t.trainee.user.username = :username");
        if (fromDate != null) jpql.append(" AND t.trainingDate >= :fromDate");
        if (toDate != null) jpql.append(" AND t.trainingDate <= :toDate");
        if (trainerName != null && !trainerName.isEmpty()) jpql.append(" AND t.trainer.user.firstName = :trainerName");
        if (trainingTypeName != null && !trainingTypeName.isEmpty()) jpql.append(" AND t.trainingType.trainingTypeName = :trainingTypeName");

        var query = entityManager.createQuery(jpql.toString(), Training.class);
        query.setParameter("username", username);
        if (fromDate != null) query.setParameter("fromDate", fromDate);
        if (toDate != null) query.setParameter("toDate", toDate);
        if (trainerName != null && !trainerName.isEmpty()) query.setParameter("trainerName", trainerName);
        if (trainingTypeName != null && !trainingTypeName.isEmpty()) query.setParameter("trainingTypeName", trainingTypeName);

        return query.getResultList();
    }

    // Requirement 15: Get Trainer Trainings List by trainer username and criteria
    public List<Training> findTrainerTrainings(String username, Date fromDate, Date toDate, String traineeName) {
        StringBuilder jpql = new StringBuilder("SELECT t FROM Training t WHERE t.trainer.user.username = :username");
        if (fromDate != null) jpql.append(" AND t.trainingDate >= :fromDate");
        if (toDate != null) jpql.append(" AND t.trainingDate <= :toDate");
        if (traineeName != null && !traineeName.isEmpty()) jpql.append(" AND t.trainee.user.firstName = :traineeName");

        var query = entityManager.createQuery(jpql.toString(), Training.class);
        query.setParameter("username", username);
        if (fromDate != null) query.setParameter("fromDate", fromDate);
        if (toDate != null) query.setParameter("toDate", toDate);
        if (traineeName != null && !traineeName.isEmpty()) query.setParameter("traineeName", traineeName);

        return query.getResultList();
    }
}