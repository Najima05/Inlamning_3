# Inlämning 3 

Detta projekt är ett gymsystem utvecklat med Java, Hibernate, JPA och MySQL.

Systemet hanterar:

- Instruktörer.
- Träningspass.
- Medlemmar.
- Bokningar mellan medlemmar och träningspass.

En instruktör kan leda flera träningspass. En medlem kan boka flera träningspass och ett träningspass kan ha flera medlemmar.

## 1. Så kör du projektet
1. Starta MySQL och kör `sql/create.sql`. Den skapar databasen `gymdb`, tabellerna och testdatan.
2. Sätt miljövariablerna innan du kör programmet:
    - `DB_URL` – till exempel `jdbc:mysql://localhost:3309/gymdb`
    - `DB_USER` – databasanvändare(....)
    - `DB_PASSWORD` – lösenordet (.....)
    - Projektet byggdes med Java27
3. Kör klassen `gym.Main`.



## 3. Databas

Databasen heter `gymdb`.

SQL-filen finns i `sql/create.sql`.

### 3.1 Skapa databasen och tabellerna

```sql
drop database if exists gymdb;

create database gymdb;

use gymdb;

create table instructor (
    id int auto_increment primary key,
    name varchar(100) not null,
    phone varchar(20)
);

create table workout_class (
    id int auto_increment primary key,
    name varchar(100) not null,
    weekday varchar(20) not null,
    start_time time not null,
    max_spots int not null check (max_spots > 0),
    instructor_id int not null,
    foreign key (instructor_id) references instructor(id)
);

create table member (
    id int auto_increment primary key,
    name varchar(100) not null,
    email varchar(150) not null unique
);

create table booking (
    member_id int not null,
    workout_class_id int not null,
    primary key (member_id, workout_class_id),
    foreign key (member_id) references member(id),
    foreign key (workout_class_id) references workout_class(id)
);
```

### 3.2 Testdata

```sql
insert into instructor (name, phone)
values
    ('Daniel Andersson', '0704567891'),
    ('Malika Parker', '0708234567');

insert into workout_class
(name, weekday, start_time, max_spots, instructor_id)
values
    ('Core Balance', 'Monday', '09:00:00', 15, 1),
    ('Power Circuit', 'Monday', '11:00:00', 20, 1),
    ('Mobility Flow', 'Wednesday', '10:00:00', 12, 1),
    ('Endurance Lab', 'Friday', '17:00:00', 18, 1);

insert into member (name, email)
values
    ('Alex Morgan', 'alex@example.com'),
    ('Taylor Smith', 'taylor@example.com'),
    ('Jordan Lee', 'jordan@example.com');

insert into booking (member_id, workout_class_id)
values
    (1, 1),
    (1, 2),
    (2, 1),
    (2, 3),
    (3, 2),
    (3, 4);
```

## 4. SQL-frågor och svar

### 4.1 Visa alla träningspass på en viss veckodag, sorterade efter starttid

```sql
select *
from workout_class
where weekday = 'Monday'
order by start_time;
```

**Svar:**

| ID | Namn | Veckodag | Starttid |
|---|---|---|---|
| 1 | Core Balance | Monday | 09:00 |
| 2 | Power Circuit | Monday | 11:00 |

### 4.2 Visa träningspass tillsammans med instruktörens namn

```sql
select
    workout_class.name as workout_class,
    instructor.name as instructor
from workout_class
join instructor
    on workout_class.instructor_id = instructor.id;
```

**Svar:**

| Träningspass | Instruktör |
|---|---|
| Core Balance | Daniel Andersson |
| Power Circuit | Daniel Andersson |
| Mobility Flow | Daniel Andersson |
| Endurance Lab | Daniel Andersson |

### 4.3 Räkna antal träningspass per instruktör

```sql
select
    instructor.name,
    count(workout_class.id) as number_of_classes
from instructor
left join workout_class
    on instructor.id = workout_class.instructor_id
group by instructor.id, instructor.name;
```

**Svar:**

| Instruktör | Antal träningspass |
|---|---:|
| Daniel Andersson | 4 |
| Malika Parker | 0 |

### 4.4 Visa instruktörer som inte har några träningspass

```sql
select instructor.*
from instructor
left join workout_class
    on instructor.id = workout_class.instructor_id
where workout_class.id is null;
```

**Svar:**

| ID | Namn |
|---|---|
| 2 | Malika Parker |

### 4.5 Räkna antal bokningar per träningspass (VG)

```sql
select
    workout_class.name,
    count(booking.member_id) as number_of_bookings
from workout_class
left join booking
    on workout_class.id = booking.workout_class_id
group by workout_class.id, workout_class.name;
```

**Svar:**

| Träningspass | Antal bokningar |
|---|---:|
| Core Balance | 2 |
| Power Circuit | 2 |
| Mobility Flow | 1 |
| Endurance Lab | 1 |

## 5. Java-kod

Java-koden är organiserad i följande paket:

```text
src/main/java/
└── gym/
    ├── config/
    │   └── JpaUtil.java
    ├── entity/
    │   ├── Instructor.java
    │   ├── Member.java
    │   └── WorkoutClass.java
    ├── Main.java
    ├── MemberRepository.java
    └── WorkoutClassRepository.java
    src/main/resources/
└── META-INF/
    └── persistence.xml
```

### 5.1 JpaUtil.java

`JpaUtil` ansvarar för att konfigurera databasanslutningen, skapa HikariCP-poolen och skapa `EntityManagerFactory`.

```java
package gym.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

public class JpaUtil {

    private static final HikariDataSource dataSource =
            createDataSource();

    private static final EntityManagerFactory entityManagerFactory =
            createEntityManagerFactory();

    private static HikariDataSource createDataSource() {

        HikariConfig config = new HikariConfig();

        config.setJdbcUrl(
                System.getenv().getOrDefault(
                        "DB_URL",
                        "jdbc:mysql://localhost:3309/gymdb"
                )
        );

        config.setUsername(
                System.getenv().getOrDefault("DB_USER", "root")
        );

        String password = System.getenv("DB_PASSWORD");

        if (password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "DB_PASSWORD environment variable is missing."
            );
        }

        config.setPassword(password);
        config.setMaximumPoolSize(5);
        config.setMinimumIdle(1);
        config.setPoolName("GymHikariPool");

        return new HikariDataSource(config);
    }

    private static EntityManagerFactory createEntityManagerFactory() {

        Map<String, Object> properties = new HashMap<>();

        properties.put(
                "jakarta.persistence.nonJtaDataSource",
                dataSource
        );

        return Persistence.createEntityManagerFactory(
                "gym-pu",
                properties
        );
    }

    public static EntityManagerFactory getEntityManagerFactory() {
        return entityManagerFactory;
    }

    public static void shutdown() {

        if (entityManagerFactory.isOpen()) {
            entityManagerFactory.close();
        }

        if (!dataSource.isClosed()) {
            dataSource.close();
        }
    }
}
```

### 5.2 Instructor.java

```java
package gym.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "instructor")
public class Instructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    private String phone;

    @OneToMany(mappedBy = "instructor")
    private List<WorkoutClass> workoutClasses = new ArrayList<>();

    public Instructor() {
    }

    public Instructor(String name, String phone) {
        this.name = name;
        this.phone = phone;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<WorkoutClass> getWorkoutClasses() {
        return workoutClasses;
    }
}
```

### 5.3 WorkoutClass.java

```java
package gym.entity;

import jakarta.persistence.*;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "workout_class")
public class WorkoutClass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String weekday;

    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @Column(name = "max_spots", nullable = false)
    private int maxSpots;

    @ManyToOne
    @JoinColumn(name = "instructor_id", nullable = false)
    private Instructor instructor;

    @ManyToMany(mappedBy = "workoutClasses")
    private Set<Member> members = new HashSet<>();

    public WorkoutClass() {
    }

    public WorkoutClass(String name, String weekday,
                        LocalTime startTime, int maxSpots,
                        Instructor instructor) {
        this.name = name;
        this.weekday = weekday;
        this.startTime = startTime;
        this.maxSpots = maxSpots;
        this.instructor = instructor;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getWeekday() {
        return weekday;
    }

    public void setWeekday(String weekday) {
        this.weekday = weekday;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public int getMaxSpots() {
        return maxSpots;
    }

    public void setMaxSpots(int maxSpots) {
        this.maxSpots = maxSpots;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    public Set<Member> getMembers() {
        return members;
    }
}
```

### 5.4 Member.java (VG)

```java
package gym.entity;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "member")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @ManyToMany
    @JoinTable(
            name = "booking",
            joinColumns = @JoinColumn(name = "member_id"),
            inverseJoinColumns = @JoinColumn(name = "workout_class_id")
    )
    private Set<WorkoutClass> workoutClasses = new HashSet<>();

    public Member() {
    }

    public Member(String name, String email) {
        this.name = name;
        this.email = email;
    }

    public Integer getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public Set<WorkoutClass> getWorkoutClasses() {
        return workoutClasses;
    }

    public void addWorkoutClass(WorkoutClass workoutClass) {
        workoutClasses.add(workoutClass);
        workoutClass.getMembers().add(this);
    }
}
```

### 5.5 WorkoutClassRepository.java

Repository-klassen hanterar CRUD-operationerna:

- `create()` – skapar ett träningspass.
- `findById()` – hämtar ett träningspass med ID.
- `findAll()` – hämtar alla träningspass.
- `update()` – uppdaterar ett träningspass.
- `delete()` – tar bort ett träningspass.
- `findByWeekday()` – hämtar träningspass för en viss veckodag med JPQL.

```java
package gym;

import gym.config.JpaUtil;
import gym.entity.Instructor;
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

            Instructor instructor = em.getReference(
                    Instructor.class,
                    workoutClass.getInstructor().getId()
            );

            existing.setInstructor(instructor);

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
```

### 5.6 MemberRepository.java (VG)

Repository-klassen hanterar medlemmar och bokningar:

- `findById()` – hämtar en medlem.
- `findAll()` – hämtar alla medlemmar.
- `bookWorkoutClass()` – bokar en medlem på ett träningspass.
- `findBookedClasses()` – hämtar en medlems bokade träningspass.

```java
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
```

### 5.7 Main.java

Main-klassen demonstrerar programmets funktioner genom att anropa repository-metoderna.

Den visar CRUD-operationerna samt läsning av medlemmar och bokningar.

```java
package gym;

import gym.config.JpaUtil;
import gym.entity.Instructor;
import gym.entity.Member;
import gym.entity.WorkoutClass;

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

            MemberRepository memberRepository =
                    new MemberRepository();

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

            if (foundClass != null) {
                IO.println(foundClass.getName());

                // UPDATE
                IO.println("\n--- UPDATE ---");

                foundClass.setName("Advanced Strength Training");

                repository.update(foundClass);

                IO.println(
                        "Updated: " + foundClass.getName()
                );
            }

            // DELETE
            IO.println("\n--- DELETE ---");

            repository.delete(newClassId);

            IO.println(
                    "Deleted workout class with ID: " + newClassId
            );

            // READ ALL MEMBERS
            IO.println("\n--- ALL MEMBERS ---");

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
```
### 5.8 persistence.xml

Filen ligger i `src/main/resources/META-INF/persistence.xml`.

```xml
<?xml version="1.0" encoding="UTF-8"?>
<persistence xmlns="https://jakarta.ee/xml/ns/persistence"
             version="3.2">

    <persistence-unit name="gym-pu"
                      transaction-type="RESOURCE_LOCAL">

        <provider>org.hibernate.jpa.HibernatePersistenceProvider</provider>

        <class>gym.entity.Instructor</class>
        <class>gym.entity.WorkoutClass</class>
        <class>gym.entity.Member</class>

        <exclude-unlisted-classes>true</exclude-unlisted-classes>

        <properties>
            <property name="hibernate.hbm2ddl.auto" value="validate"/>
            <property name="hibernate.show_sql" value="true"/>
            <property name="hibernate.format_sql" value="true"/>
        </properties>

    </persistence-unit>

</persistence>
```


## 6. JPA-relationer

### 6.1 Instructor och WorkoutClass

Relationen är onetomany

- En instruktör kan leda flera träningspass.
- Varje träningspass tillhör en instruktör.

`Instructor` använder `@OneToMany(mappedBy = "instructor")`.

`WorkoutClass` använder `@ManyToOne`.

### 6.2 Member och WorkoutClass (VG)

Relationen är många-till-många:

- En medlem kan boka flera träningspass.
- Ett träningspass kan bokas av flera medlemmar.

Relationen hanteras med `@ManyToMany` och `@JoinTable`. Kopplingstabellen i databasen heter `booking`.

## 7. Transaktioner och resurshantering

Skrivande operationer använder transaktioner med `commit()` när operationen lyckas och `rollback()` om ett fel inträffar.

`EntityManager` stängs efter varje operation för att frigöra resurser.

Projektet använder HikariCP för connection pooling. HikariCP hanterar en pool av databasanslutningar som återanvänds av Hibernate och JPA.

När programmet avslutas stängs först `EntityManagerFactory` och därefter HikariCP-poolen genom `JpaUtil.shutdown()`.

Databasuppgifter hanteras genom miljövariabler och ska inte publiceras i GitHub-repot.

## 8. Testning

Main.java demonstrerar följande funktioner:

- Skapa träningspass.
- Hämta alla träningspass.
- Hämta träningspass efter veckodag.
- Hämta träningspass efter ID.
- Uppdatera träningspass.
- Ta bort träningspass.
- Hämta alla medlemmar.
- Hämta en medlem via ID.
- Visa en medlems bokade träningspass.

### 8.1 Körexempel

Resultat när `Main` körs

```text
--- CREATE ---
Created: Strength Training

--- FIND ALL ---
1 - Core Balance - Monday
2 - Power Circuit - Monday
3 - Mobility Flow - Wednesday
4 - Endurance Lab - Friday
5 - Strength Training - Tuesday

--- FIND BY WEEKDAY ---
Core Balance
Power Circuit

--- FIND BY ID ---
Strength Training

--- UPDATE ---
Updated: Advanced Strength Training

--- DELETE ---
Deleted workout class with ID: 5

--- ALL MEMBERS ---
1 - Alex Morgan - alex@example.com
2 - Taylor Smith - taylor@example.com
3 - Jordan Lee - jordan@example.com

--- BOOK CLASS ---
Booked member 3 on class 1

--- MEMBER BOOKINGS ---
Jordan Lee has booked:
- Endurance Lab - Friday - 17:00
- Core Balance - Monday - 09:00
- Power Circuit - Monday - 11:00
```