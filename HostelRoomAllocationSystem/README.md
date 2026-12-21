# Hostel Room Allocation System

A Java console application that allocates hostel rooms using a priority queue.

## Features

- Add hostel rooms
- Request rooms for students
- Allocate available rooms immediately
- Queue students by descending priority
- Automatically assign the highest-priority waiting student after a room is vacated
- Search students by ID
- Display room and waiting-request status
- Save and load data from `hostel_rooms.txt`

## Run

From the project root:

```powershell
javac -d out src/*.java
java -cp out Main
```
