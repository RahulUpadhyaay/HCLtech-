CREATE DATABASE IF NOT EXISTS university_db;
USE university_db;

CREATE TABLE IF NOT EXISTS students (
    student_id INT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    age INT NOT NULL CHECK (age >= 18)
);

CREATE TABLE IF NOT EXISTS courses (
    course_name VARCHAR(100) PRIMARY KEY,
    capacity INT NOT NULL
);

CREATE TABLE IF NOT EXISTS enrollments (
    student_id INT,
    course_name VARCHAR(100),
    FOREIGN KEY (student_id) REFERENCES students(student_id),
    FOREIGN KEY (course_name) REFERENCES courses(course_name)
);

-- Sample prepopulated courses (from Test Case 1)
INSERT INTO courses (course_name, capacity) VALUES
    ('Mathematics', 2),
    ('Physics', 2),
    ('Chemistry', 1)
ON DUPLICATE KEY UPDATE capacity = VALUES(capacity);
