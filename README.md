# Department Course Timetable Management System

**Course:** SENG 271 Software Project  
**Language:** Java  
**Team:** Yeşim Zorbaş (`yesimzorbas`) and Ece Şahin (`ecesahin06`)

## Project overview

A console-based Java application that creates a weekly department timetable from course, instructor, room, and special-request input files. It checks hard scheduling constraints, supports consecutive multi-hour sessions, allows manual timetable changes, reports unscheduled sessions, and creates classroom-request email drafts.

## Implemented features in this project snapshot

- Load course, instructor, room, and special-request data.
- Generate theory and laboratory sessions as consecutive multi-hour blocks.
- Check instructor availability, room availability, instructor conflicts, year-group conflicts, room type, and room capacity.
- Process mandatory fixed-time and required-room requests from `data/constraints.txt`.
- Treat instructor preferred availability and `PREFERRED_TIME` requests as soft preferences; unmet preferences are reported as warnings.
- Modify or remove an assigned session through the console menu.
- Display scheduled and unscheduled sessions, conflicts, and warnings.
- Generate and save classroom-request email drafts for unscheduled sessions.
- Export timetable and unscheduled-session reports.

## Project structure

```text
src/                    Java source files
 data/                   CSV/TXT input files
 output/                 Generated reports and email drafts
 docs/requirements/      SRS documents
 docs/design/            SDD, UML, and flowchart
 docs/testing/           Test plan and test notes
 docs/checkpoints/       Earlier checkpoint reports
```

## Requirements

- JDK 21 or later
- IntelliJ IDEA (recommended)

## Run in IntelliJ IDEA

1. Extract the ZIP file.
2. In IntelliJ, choose **File → Open** and select the extracted `TimetableProject-main` folder.
3. Wait for indexing, then open `src/Main.java`.
4. Run `Main`.
5. In the console, select `1` to load input data, then `2` to generate the timetable.

Keep the working directory set to the project root so the relative paths under `data/` resolve correctly. IntelliJ normally uses the project root; if needed, set it under **Run → Edit Configurations → Working directory**.

## Run from a terminal

From the project root:

```bash
javac -d out src/*.java
java -cp out Main
```

## Input formats

### `data/courses.csv`

`code,title,year,instructorId,theoryHours,labHours,students`

### `data/instructors.txt`

`instructorId;name;unavailableRanges;preferredRanges`

Time ranges use the form `MON09-12`. Multiple ranges are comma-separated.

### `data/rooms.csv`

`id,type,capacity,unavailableRanges`

Room types used by the sample data are `CLASSROOM` and `LAB`.

### `data/constraints.txt`

`courseCode,requestType,value,mandatory`

Supported request types include:
- `FIXED_TIME` — for example `SENG301-T,FIXED_TIME,FRI09-12,MANDATORY`
- `ROOM` — for example `SENG401-L,ROOM,LAB2,MANDATORY`
- `PREFERRED_TIME` — for example `SENG202-T,PREFERRED_TIME,WED10,SOFT`

A fixed-time value is expressed as `DAYHH-HH`, e.g. `FRI09-12`.

## Console menu

1. Load input data  
2. Generate timetable automatically  
3. Display timetable and export report  
4. Modify a scheduled session  
5. Remove a scheduled session  
6. Generate classroom request email  
7. View unscheduled sessions  
8. View conflicts and warnings  
0. Exit

## Important submission note

This ZIP contains the project source and existing project documents. Before final submission, the team should review the SRS/SDD/UML/flowchart against the final code, run the remaining edge-case tests listed in `docs/testing/Checkpoint3-Implementation-and-Test-Plan.md`, record actual results, and confirm the instructor's exact delivery requirements.
## Demo Video

**Project Demonstration – SENG 271**

[Watch the Final Demo Video](https://drive.google.com/file/d/1UCbT89UcZau87nBMqcIqHxjrDmHm8Tr8/view?usp=sharing)
