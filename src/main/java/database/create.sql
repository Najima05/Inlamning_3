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

