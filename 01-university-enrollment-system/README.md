# 01. University Enrollment System

This challenge simulates real-world scenarios involving data management and efficient use of OOP concepts in designing a robust application.

## Problem Statement

Design a system to manage students and courses with the following requirements:

### 1. Abstract Class: `Person`
- **Attributes (all private):**
  - `String name`
  - `int age`
- **Methods:**
  - `protected Person(String name, int age)` – Parameterized constructor.
  - `public String getName()` – Returns the name.
  - `public int getAge()` – Returns the age.
  - `public abstract String getDetails()` – Abstract method to return details of a person.

### 2. Class: `Student` (extends `Person`)
- **Attributes (all private):**
  - `int studentId`
  - `List<String> enrolledCourses`
- **Static Variable:**
  - `static int studentCount` – Keeps track of the total number of students.
- **Methods:**
  - `public Student(String name, int age, int studentId)` – Parameterized constructor that initializes attributes and increments `studentCount`.
  - `public void enrollCourse(String courseName)` – Adds a course to the student's list.
  - `public List<String> getEnrolledCourses()` – Returns the list of enrolled courses.
  - `@Override public String getDetails()` – Returns the student's details in a formatted string.

### 3. Nested Class: `Course`
- **Attributes (all private):**
  - `String courseName`
  - `int capacity`
- **Methods:**
  - `public Course(String courseName, int capacity)` – Parameterized constructor.
  - `public String getCourseName()` – Returns the course name.
  - `public int getCapacity()` – Returns the course capacity.

### 4. Exception Handling
- **Custom Exceptions:**
  - `InvalidAgeException` – Thrown when a person's age is less than 18.
  - `CourseFullException` – Thrown when a student tries to enroll in a course that has no capacity.

### 5. JDBC Integration
Use JDBC to:
- Add student details to the database.
- Retrieve all students from the database.
- Update course enrollment for a student in the database.
- Delete a student record by ID.

### 6. Database Structure

#### Table 1: `students`
| Column Name | Data Type | Constraints | Description |
|---|---|---|---|
| `student_id` | `INT` | `PRIMARY KEY` | Unique ID for each student. |
| `name` | `VARCHAR(100)` | `NOT NULL` | Name of the student. |
| `age` | `INT` | `NOT NULL CHECK(age >= 18)` | Age of the student (`>= 18`). |

#### Table 2: `courses`
| Column Name | Data Type | Constraints | Description |
|---|---|---|---|
| `course_name` | `VARCHAR(100)` | `PRIMARY KEY` | Unique name of the course. |
| `capacity` | `INT` | `NOT NULL` | Maximum number of students allowed in the course. |

#### Table 3: `enrollments`
| Column Name | Data Type | Constraints | Description |
|---|---|---|---|
| `student_id` | `INT` | `FOREIGN KEY REFERENCES students(student_id)` | ID of the enrolled student. |
| `course_name` | `VARCHAR(100)` | `FOREIGN KEY REFERENCES courses(course_name)` | Name of the course. |

## Input Format

1. The first line contains an integer `n`, representing the number of operations.
2. The next `n` lines contain one of the following operations:
   - `ADD name age studentId`: Add a new student. Students must be 18 years or older; otherwise, throw an `InvalidAgeException`. Insert the student's details into the `students` table.
   - `ENROLL studentId courseName`: Enroll a student in a course. Check if the course capacity has been reached using the `capacity` field in the `courses` table. If the capacity is exceeded, throw a `CourseFullException`. Insert the enrollment details into the `enrollments` table.
   - `VIEW_ALL`: Retrieve and display all students from the `students` table, along with their enrolled courses (joined with the `enrollments` and `courses` tables).
   - `DELETE studentId`: Delete a student and their associated enrollments by ID from the `students` and `enrollments` tables. If the student ID does not exist, print an appropriate error message.

## Constraints
- `1 <= n <= 100`
- `1 <= studentId <= 10^4`
- `18 <= age <= 100`
- Course capacity is managed in the `courses` table.

## Output Format
- For `ADD`, print `Student added successfully` or `Invalid age` if the age is less than 18.
- For `ENROLL`, print `Enrolled successfully` or `Course is full`.
- For `VIEW_ALL`, display each student in the format:
  - `Student ID: [studentId], Name: [name], Age: [age], Courses: [course1, course2, ...]`
- For `DELETE`, print `Student deleted successfully` or `Student not found`.

## Test Cases

### Test Case 1: Adding Students and Enrolling them in Courses

**Input:**
```text
7
ADD Alice 20 101
ADD Bob 22 102
ADD Charlie 17 103
ENROLL 101 Mathematics
ENROLL 101 Physics
ENROLL 102 Mathematics
ENROLL 102 Chemistry
```

**Output:**
```text
Student added successfully
Student added successfully
Invalid age
Enrolled successfully
Enrolled successfully
Enrolled successfully
Enrolled successfully
```

### Test Case 2: Attempting to Enroll Beyond Course Capacity

**Input:**
```text
5
ADD Alice 20 101
ADD Bob 22 102
ENROLL 101 Mathematics
ENROLL 102 Mathematics
ENROLL 103 Mathematics
```

**Output:**
```text
Student added successfully
Student added successfully
Enrolled successfully
Enrolled successfully
Course is full
```

## How to Run

1. Run [`schema.sql`](./schema.sql) in MySQL to create the `university_db` database, tables, and sample courses.
2. Update `DB_URL`, `DB_USER`, and `DB_PASSWORD` in [`UniversityEnrollmentSystem.java`](./UniversityEnrollmentSystem.java) if needed.
3. Compile and run with the MySQL Connector/J JAR on the classpath:
   ```bash
   javac -cp ".;path/to/mysql-connector-j.jar" UniversityEnrollmentSystem.java
   java -cp ".;path/to/mysql-connector-j.jar" UniversityEnrollmentSystem
   ```

## Tags
`#Encapsulation` `#Inheritance` `#Polymorphism` `#ParameterizedConstructors` `#NestedClasses` `#StaticVariables` `#JDBC` `#CustomExceptions` `#CRUD`
