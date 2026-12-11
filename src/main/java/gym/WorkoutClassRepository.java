package gym;

import gym.config.JpaUtil;
import gym.entity.WorkoutClass;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.TypedQuery;

import java.util.List;

public class WorkoutClassRepository {

    private final EntityManagerFactory entityManagerFactory;

    public WorkoutClassRepository() {
        this.entityManagerFactory =
                JpaUtil.getEntityManagerFactory();
    }

    // CREATE: save a new workout class
    public void create(WorkoutClass workoutClass) {

        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            em.getTransaction().begin();

            em.persist(workoutClass);

            em.getTransaction().commit();

        } catch (Exception e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }

    // READ: find a workout class by id
    public WorkoutClass findById(Integer id) {

        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            return em.find(WorkoutClass.class, id);

        } finally {
            em.close();
        }
    }

    // READ: find all workout classes
    public List<WorkoutClass> findAll() {

        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            TypedQuery<WorkoutClass> query = em.createQuery(
                    "select wc from WorkoutClass wc",
                    WorkoutClass.class
            );

            return query.getResultList();

        } finally {
            em.close();
        }
    }

    // UPDATE: update an existing workout class
    public void update(WorkoutClass workoutClass) {

        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            em.getTransaction().begin();

            WorkoutClass existing = em.find(
                    WorkoutClass.class,
                    workoutClass.getId()
            );

            if (existing == null) {
                throw new IllegalArgumentException(
                        "Workout class not found."
                );
            }

            existing.setName(workoutClass.getName());
            existing.setWeekday(workoutClass.getWeekday());
            existing.setStartTime(workoutClass.getStartTime());
            existing.setMaxSpots(workoutClass.getMaxSpots());
            existing.setInstructor(workoutClass.getInstructor());

            em.getTransaction().commit();

        } catch (Exception e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }

    // DELETE: delete a workout class by id
    public void delete(Integer id) {

        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            em.getTransaction().begin();

            WorkoutClass workoutClass = em.find(
                    WorkoutClass.class,
                    id
            );

            if (workoutClass != null) {
                em.remove(workoutClass);
            }

            em.getTransaction().commit();

        } catch (Exception e) {

            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }

    // READ: find workout classes by weekday
    public List<WorkoutClass> findByWeekday(String weekday) {

        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            TypedQuery<WorkoutClass> query = em.createQuery(
                    "select wc from WorkoutClass wc " +
                            "where wc.weekday = :weekday " +
                            "order by wc.startTime",
                    WorkoutClass.class
            );

            query.setParameter("weekday", weekday);

            return query.getResultList();

        } finally {
            em.close();
        }
    }
}
