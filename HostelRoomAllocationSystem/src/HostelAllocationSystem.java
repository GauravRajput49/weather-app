import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class HostelAllocationSystem {
    private final Map<String, Room> rooms = new LinkedHashMap<>();
    private final Map<String, Student> students = new HashMap<>();
    private final PriorityQueue<Student> waitingRequests =
            new PriorityQueue<>(Comparator.comparingInt(Student::getPriority).reversed()
                    .thenComparing(Student::getId));
    private final Path dataFile;

    public HostelAllocationSystem(Path dataFile) {
        this.dataFile = dataFile;
    }

    public void addRoom(String roomNumber) {
        String key = roomNumber.trim();
        if (rooms.containsKey(key)) {
            throw new IllegalArgumentException("Room " + key + " already exists.");
        }
        rooms.put(key, new Room(key));
    }

    public String requestRoom(Student student) {
        if (students.containsKey(student.getId())) {
            throw new IllegalArgumentException("Student ID " + student.getId() + " already exists.");
        }
        students.put(student.getId(), student);

        Room availableRoom = findAvailableRoom();
        if (availableRoom != null) {
            availableRoom.assign(student);
            return "Room assigned to " + student.getName()
                    + " (" + student.getId() + "). Room: " + availableRoom.getRoomNumber();
        }

        waitingRequests.add(student);
        return "No room available. " + student.getName()
                + " (" + student.getId() + ") added to the priority queue.";
    }

    public void vacateRoom(String roomNumber) {
        Room room = rooms.get(roomNumber.trim());
        if (room == null) {
            throw new IllegalArgumentException("Room " + roomNumber + " does not exist.");
        }
        if (!room.isOccupied()) {
            throw new IllegalArgumentException("Room " + roomNumber + " is already empty.");
        }
        room.vacate();

        Student nextStudent = waitingRequests.poll();
        if (nextStudent != null) {
            room.assign(nextStudent);
        }
    }

    public Student searchStudent(String studentId) {
        return students.get(studentId.trim());
    }

    public String displayStatus() {
        StringBuilder status = new StringBuilder();
        status.append("Room status:\n");
        if (rooms.isEmpty()) {
            status.append("  No rooms configured.\n");
        } else {
            for (Room room : rooms.values()) {
                status.append("  Room ")
                        .append(room.getRoomNumber())
                        .append(": ")
                        .append(room.isOccupied()
                                ? room.getOccupant().getName() + " (" + room.getOccupant().getId() + ")"
                                : "Available")
                        .append("\n");
            }
        }

        status.append("Waiting requests:\n");
        if (waitingRequests.isEmpty()) {
            status.append("  None\n");
        } else {
            List<Student> ordered = new ArrayList<>(waitingRequests);
            ordered.sort(Comparator.comparingInt(Student::getPriority).reversed()
                    .thenComparing(Student::getId));
            int position = 1;
            for (Student student : ordered) {
                status.append("  ").append(position++)
                        .append(". ").append(student.getName())
                        .append(" (").append(student.getId())
                        .append(", Priority ").append(student.getPriority())
                        .append(")\n");
            }
        }
        return status.toString();
    }

    public void save() throws IOException {
        Files.createDirectories(dataFile.toAbsolutePath().getParent());
        try (BufferedWriter writer = Files.newBufferedWriter(dataFile,
                StandardCharsets.UTF_8)) {
            writer.write("ROOMS\n");
            for (Room room : rooms.values()) {
                writer.write(room.toString());
                writer.newLine();
            }
            writer.write("STUDENTS\n");
            for (Student student : students.values()) {
                writer.write(student.toString());
                writer.newLine();
            }
            writer.write("WAITING\n");
            List<Student> ordered = new ArrayList<>(waitingRequests);
            ordered.sort(Comparator.comparingInt(Student::getPriority).reversed()
                    .thenComparing(Student::getId));
            for (Student student : ordered) {
                writer.write(student.getId());
                writer.newLine();
            }
        }
    }

    public void load() throws IOException {
        if (!Files.exists(dataFile)) {
            return;
        }

        rooms.clear();
        students.clear();
        waitingRequests.clear();

        String section = "";
        try (BufferedReader reader = Files.newBufferedReader(dataFile,
                StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (line.equals("ROOMS") || line.equals("STUDENTS") || line.equals("WAITING")) {
                    section = line;
                    continue;
                }

                if ("ROOMS".equals(section)) {
                    Room room = Room.fromStorageString(line);
                    rooms.put(room.getRoomNumber(), room);
                } else if ("STUDENTS".equals(section)) {
                    Student student = Student.fromStorageString(line);
                    students.put(student.getId(), student);
                } else if ("WAITING".equals(section)) {
                    Student student = students.get(line);
                    if (student != null) {
                        waitingRequests.add(student);
                    }
                }
            }
        }

        Map<String, String> occupiedRooms = new HashMap<>();
        try (BufferedReader reader = Files.newBufferedReader(dataFile,
                StandardCharsets.UTF_8)) {
            String sectionAgain = "";
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                if (line.equals("ROOMS") || line.equals("STUDENTS") || line.equals("WAITING")) {
                    sectionAgain = line;
                } else if ("ROOMS".equals(sectionAgain)) {
                    String[] parts = line.split(",", -1);
                    if (parts.length == 2 && !parts[1].trim().isEmpty()) {
                        occupiedRooms.put(parts[0].trim(), parts[1].trim());
                    }
                }
            }
        }

        for (Map.Entry<String, String> entry : occupiedRooms.entrySet()) {
            Room room = rooms.get(entry.getKey());
            Student occupant = students.get(entry.getValue());
            if (room != null && occupant != null) {
                room.assign(occupant);
            }
        }
    }

    private Room findAvailableRoom() {
        for (Room room : rooms.values()) {
            if (!room.isOccupied()) {
                return room;
            }
        }
        return null;
    }
}
