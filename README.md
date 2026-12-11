# Inlämning 3 

## 1. Beskrivning

Detta projekt är ett gymsystem utvecklat med Java, Hibernate 7, JPA och MySQL.

Systemet hanterar:

- Instruktörer.
- Träningspass.
- Medlemmar.
- Bokningar mellan medlemmar och träningspass.

En instruktör kan leda flera träningspass. En medlem kan boka flera träningspass och ett träningspass kan ha flera medlemmar.

## 2. Tekniker

- Java 27
- Maven
- Hibernate 7
- Jakarta Persistence (JPA)
- MySQL
- HikariCP – connection pooling
- Docker
- IntelliJ IDEA

## 3. Databas

Databasen heter `gymdb`.

SQL-filen finns i `sql/create.sql`.

### 3.1 Skapa databasen och tabellerna

```sql
drop database if exists gymdb;

create database gymdb;

use gymdb;

create table instructor (
    id bigint auto_increment primary key,
    name varchar(100) not null,
    phone varchar(20)
);

create table workout_class (
    id bigint auto_increment primary key,
    name varchar(100) not null,
    weekday varchar(20) not null,
    start_time time not null,
    max_spots int not null check (max_spots > 0),
    instructor_id bigint not null,
    foreign key (instructor_id) references instructor(id)
);

create table member (
    id bigint auto_increment primary key,
    name varchar(100) not null,
    email varchar(150) not null unique
);

create table booking (
    member_id bigint not null,
    workout_class_id bigint not null,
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
    │   ├── WorkoutClass.java
    │   └── Member.java
    ├── WorkoutClassRepository.java
    ├── MemberRepository.java
    └── Main.java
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
    private Long id;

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

    public Long getId() {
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
@Table(name