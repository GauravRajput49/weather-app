public class Room {
    private final String roomNumber;
    private Student occupant;

    public Room(String roomNumber) {
        if (roomNumber == null || roomNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Room number cannot be empty.");
        }
        this.roomNumber = roomNumber.trim();
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public Student getOccupant() {
        return occupant;
    }

    public boolean isOccupied() {
        return occupant != null;
    }

    public boolean assign(Student student) {
        if (isOccupied()) {
            return false;
        }
        occupant = student;
        return true;
    }

    public void vacate() {
        occupant = null;
    }

    @Override
    public String toString() {
        return roomNumber + "," + (occupant == null ? "" : occupant.getId());
    }

    public static Room fromStorageString(String value) {
        String[] parts = value.split(",", -1);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid room record.");
        }
        return new Room(parts[0].trim());
    }
}
