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
                instructor = em.find(Instructor.class, 1);
            } finally {
                em.close();
            }

            if (instructor == null) {
                throw new IllegalStateException(
                        "Instructor with ID 1 was not found."
                );
            }

            // CREATE
            IO.println("--- CREATE ---");

            WorkoutClass newClass = new WorkoutClass(
                    "Strength Training",
                    "Tuesday",
                    LocalTime.of(14, 0),
                    16,
                    instructor
            );

            repository.create(newClass);

            Integer newClassId = newClass.getId();

            IO.println(
                    "Created: " + newClass.getName()
            );

            // READ ALL
            IO.println("\n--- FIND ALL ---");

            List<WorkoutClass> classes = repository.findAll();

            for (WorkoutClass workoutClass : classes) {
                IO.println(
                        workoutClass.getId() + " - " +
                                workoutClass.getName() + " - " +
                                workoutClass.getWeekday()
                );
            }

            // FIND BY WEEKDAY
            IO.println("\n--- FIND BY WEEKDAY ---");

            List<WorkoutClass> mondayClasses =
                    repository.findByWeekday("Monday");

            for (WorkoutClass workoutClass : mondayClasses) {
                IO.println(workoutClass.getName());
            }

            // FIND BY ID
            IO.println("\n--- FIND BY ID ---");

            WorkoutClass foundClass =
                    repository.findById(newClassId);

            IO.println(foundClass.getName());

            // UPDATE
            IO.println("\n--- UPDATE ---");

            foundClass.setName("Advanced Strength Training");

            repository.update(foundClass);

            IO.println(
                    "Updated: " + foundClass.getName()
            );

            // DELETE
            IO.println("\n--- DELETE ---");

            repository.delete(newClassId);

            IO.println(
                    "Deleted workout class with ID: " + newClassId
            );

            // READ ALL MEMBERS
           IO.println("\n--- ALL MEMBERS ---");

            MemberRepository memberRepository = new MemberRepository();

            List<Member> members = memberRepository.findAll();

            for (Member member : members) {
                IO.println(
                        member.getId() + " - " +
                                member.getName() + " - " +
                                member.getEmail()
                );
            }

            // BOOK A CLASS
        IO.println("\n--- BOOK CLASS ---");

            try {
                memberRepository.bookWorkoutClass(3, 1);
                IO.println("Booked member 3 on class 1");
            } catch (IllegalStateException e) {
                IO.println("Booking failed: " + e.getMessage());
            }

            // READ MEMBER BOOKINGS
            IO.println("\n--- MEMBER BOOKINGS ---");

            Integer memberId = 3;

            Member selectedMember =
                    memberRepository.findById(memberId);

            if (selectedMember != null) {

               IO.println(
                        selectedMember.getName() + " has booked:"
                );

                List<WorkoutClass> bookedClasses =
                        memberRepository.findBookedClasses(memberId);

                for (WorkoutClass workoutClass : bookedClasses) {
                    IO.println(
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
