# Department Course Timetable Management System

SENG 271 Software Project

## Team Members

| Name | GitHub Username |
|---|---|
| Yeşim Zorbaş | yesimzorbas |
| Ece Şahin | ecesahin06 |

## Project Description

This project is a Java-based Department Course Timetable Management System developed for the SENG 271 Software Project.

The system is designed to automatically generate weekly course timetables while considering scheduling constraints such as instructor availability, classroom capacity, room type, room availability, and year-group conflicts.

## Project Structure

```text
src/                    Java source files
data/                   Input data files
output/                 Generated timetable and output files
docs/requirements/      SRS documents
docs/design/            SDD documents
docs/testing/           Testing documents
docs/checkpoints/       Checkpoint documents
```

## Requirements

- Java JDK 25 or JDK 21
- IntelliJ IDEA
- Git

## How to Run

### IntelliJ IDEA

Open the project in IntelliJ IDEA and run:

`src/Main.java`

### Terminal

Compile the Java files:

```bash
javac -d out src/*.java
```

Run the program:

```bash
java -cp out Main
```

## Current Status

The initial Java project structure and basic Main menu have been implemented.

Further development will include input data processing, timetable generation, conflict detection, and timetable management.
