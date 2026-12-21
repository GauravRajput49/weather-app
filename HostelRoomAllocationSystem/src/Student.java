import java.util.Objects;

public class Student {
    private final String id;
    private final String name;
    private final int priority;

    public Student(String id, String name, int priority) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Student ID cannot be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name cannot be empty.");
        }
        if (priority < 1) {
            throw new IllegalArgumentException("Priority must be at least 1.");
        }
        this.id = id.trim();
        this.name = name.trim();
        this.priority = priority;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getPriority() {
        return priority;
    }

    @Override
    public String toString() {
        return id + "," + name + "," + priority;
    }

    public static Student fromStorageString(String value) {
        String[] parts = value.split(",", -1);
        if (parts.length != 3) {
            throw new IllegalArgumentException("Invalid student record.");
        }
        return new Student(parts[0].trim(), parts[1].trim(), Integer.parseInt(parts[2].trim()));
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Student)) {
            return false;
        }
        Student student = (Student) other;
        return id.equals(student.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
