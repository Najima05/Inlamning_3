package gym;

import gym.config.JpaUtil;
import gym.entity.Member;
import gym.entity.WorkoutClass;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.util.List;

public class MemberRepository {

    private final EntityManagerFactory entityManagerFactory;

    public MemberRepository() {
        this.entityManagerFactory =
                JpaUtil.getEntityManagerFactory();
    }

    // READ: find a member by id
    public Member findById(Integer id) {

        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            return em.find(Member.class, id);

        } finally {
            em.close();
        }
    }

    // READ: find all members
    public List<Member> findAll() {

        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            return em.createQuery(
                    "select m from Member m",
                    Member.class
            ).getResultList();

        } finally {
            em.close();
        }
    }

    // CREATE: book a member on a workout class
    public void bookWorkoutClass(Integer memberId, Integer workoutClassId) {

        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            em.getTransaction().begin();

            Member member = em.find(Member.class, memberId);

            WorkoutClass workoutClass =
                    em.find(WorkoutClass.class, workoutClassId);

            if (member == null || workoutClass == null) {
                throw new IllegalArgumentException(
                        "Member or workout class not found."
                );
            }

            if (workoutClass.getMembers().size()
                    >= workoutClass.getMaxSpots()) {
                throw new IllegalStateException(
                        "Workout class is fully booked."
                );
            }
            if (member.getWorkoutClasses().contains(workoutClass)) {
                throw new IllegalStateException(
                        "Member is already booked for this class."
                );
            }
            member.addWorkoutClass(workoutClass);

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

    // READ: find all workout classes booked by a member
    public List<WorkoutClass> findBookedClasses(Integer memberId) {

        EntityManager em = entityManagerFactory.createEntityManager();

        try {
            Member member = em.find(Member.class, memberId);

            if (member == null) {
                throw new IllegalArgumentException(
                        "Member not found."
                );
            }

            return em.createQuery(
                            "select wc from Member m " +
                                    "join m.workoutClasses wc " +
                                    "where m.id = :memberId " +
                                    "order by wc.weekday, wc.startTime",
                            WorkoutClass.class
                    )
                    .setParameter("memberId", memberId)
                    .getResultList();

        } finally {
            em.close();
        }
    }
}
