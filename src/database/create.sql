drop database if exists gymdb;

-- create database
create database gymdb;

-- select database
use gymdb;

-- create instructor table
create table instructor (
                            id bigint auto_increment primary key,
                            name varchar(100) not null,
                            phone varchar(20)
);

-- create workout_class table
create table workout_class (
                               id bigint auto_increment primary key,
                               name varchar(100) not null,
                               weekday varchar(20) not null,
                               start_time time not null,
                               max_spots int not null check (max_spots > 0),
                               instructor_id bigint not null,

                               foreign key (instructor_id)
                                   references instructor(id)
);

-- create member table
create table member (
                        id bigint auto_increment primary key,
                        name varchar(100) not null,
                        email varchar(150) not null unique
);

-- create booking table
create table booking (
                         member_id bigint not null,
                         workout_class_id bigint not null,

                         primary key (member_id, workout_class_id),

                         foreign key (member_id)
                             references member(id),

                         foreign key (workout_class_id)
                             references workout_class(id)
);

-- insert instructors
insert into instructor (name, phone)
values
    ('Daniel Andersson', '0704567891'),
    ('Malika Parker', '0708234567');

-- insert workout classes
insert into workout_class
(name, weekday, start_time, max_spots, instructor_id)
values
    ('Core Balance', 'Monday', '09:00:00', 15, 1),
    ('Power Circuit', 'Monday', '11:00:00', 20, 1),
    ('Mobility Flow', 'Wednesday', '10:00:00', 12, 1),
    ('Endurance Lab', 'Friday', '17:00:00', 18, 1);

-- insert members
insert into member (name, email)
values
    ('Alex Morgan', 'alex@example.com'),
    ('Taylor Smith', 'taylor@example.com'),
    ('Jordan Lee', 'jordan@example.com');

-- insert bookings
insert into booking (member_id, workout_class_id)
values
    (1, 1),
    (1, 2),
    (2, 1),
    (2, 3),
    (3, 2),
    (3, 4);


