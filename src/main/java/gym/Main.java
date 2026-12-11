package gym;

import gym.config.JpaUtil;
import gym.entity.Instructor;
import gym.entity.WorkoutClass;
import gym.entity.Member;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;

import java.time.LocalTime;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        EntityManagerFactory factory = null;
        try {
            factory = JpaUtil.getEntityManagerFactory();
            WorkoutClassRepository repository =
                    new WorkoutClassRepository();

            // Find an instructor
            EntityManager em = factory.createEntityManager();

            Instructor instructor;

            try {
                instructor = em.find(Instructor.class, 1L);
            } finally {
                em.close();
            }

            if (instructor == null) {
                throw new IllegalStateException(
                        "Instructor with ID 1 was not found."
                );
            }

            // CREATE
            System.out.println("--- CREATE ---");

            WorkoutClass newClass = new WorkoutClass(
                    "Strength Training",
                    "Tuesday",
                    LocalTime.of(14, 0),
                    16,
                    instructor
            );

            repository.create(newClass);

            Integer newClassId = newClass.getId();

            System.out.println(
                    "Created: " + newClass.getName()
            );

            // READ ALL
            System.out.println("\n--- FIND ALL ---");

            List<WorkoutClass> classes = repository.findAll();

            for (WorkoutClass workoutClass : classes) {
                System.out.println(
                        workoutClass.getId() + " - " +
                                workoutClass.getName() + " - " +
                                workoutClass.getWeekday()
                );
            }

            // FIND BY WEEKDAY
            System.out.println("\n--- FIND BY WEEKDAY ---");

            List<WorkoutClass> mondayClasses =
                    repository.findByWeekday("Monday");

            for (WorkoutClass workoutClass : mondayClasses) {
                System.out.println(workoutClass.getName());
            }

            // FIND BY ID
            System.out.println("\n--- FIND BY ID ---");

            WorkoutClass foundClass =
                    repository.findById(newClassId);

            System.out.println(foundClass.getName());

            // UPDATE
            System.out.println("\n--- UPDATE ---");

            foundClass.setName("Advanced Strength Training");

            repository.update(foundClass);

            System.out.println(
                    "Updated: " + foundClass.getName()
            );

            // DELETE
            System.out.println("\n--- DELETE ---");

            repository.delete(newClassId);

            System.out.println(
                    "Deleted workout class with ID: " + newClassId
            );
            // VG: READ ALL MEMBERS
            System.out.println("\n--- ALL MEMBERS ---");

            MemberRepository memberRepository = new MemberRepository();

            List<Member> members = memberRepository.findAll();

            for (Member member : members) {
                System.out.println(
                        member.getId() + " - " +
                                member.getName() + " - " +
                                member.getEmail()
                );
            }

           // VG: READ MEMBER BOOKINGS
            System.out.println("\n--- MEMBER BOOKINGS ---");

            Integer memberId = 1;

            Member selectedMember = memberRepository.findById(memberId);

            if (selectedMember != null) {

                System.out.println(
                        selectedMember.getName() + " has booked:"
                );

                List<WorkoutClass> bookedClasses =
                        memberRepository.findBookedClasses(memberId);

                for (WorkoutClass workoutClass : bookedClasses) {
                    System.out.println(
                            "- " + workoutClass.getName() +
                                    " - " + workoutClass.getWeekday() +
                                    " - " + workoutClass.getStartTime()
                    );
                }
            }

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            JpaUtil.shutdown();
        }
        }
    }

