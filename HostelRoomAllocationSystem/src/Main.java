import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Path dataFile = Paths.get("hostel_rooms.txt");
        HostelAllocationSystem system = new HostelAllocationSystem(dataFile);

        try {
            system.load();
        } catch (Exception exception) {
            System.out.println("Could not load saved data: " + exception.getMessage());
        }

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            printMenu();
            System.out.print("Choose an option: ");
            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        addRoom(scanner, system);
                        break;
                    case "2":
                        requestRoom(scanner, system);
                        break;
                    case "3":
                        vacateRoom(scanner, system);
                        break;
                    case "4":
                        searchStudent(scanner, system);
                        break;
                    case "5":
                        System.out.println(system.displayStatus());
                        break;
                    case "6":
                        system.save();
                        System.out.println("Data saved successfully.");
                        break;
                    case "7":
                        running = false;
                        try {
                            system.save();
                        } catch (Exception exception) {
                            System.out.println("Could not save data on exit: " + exception.getMessage());
                        }
                        System.out.println("Thank you. Goodbye!");
                        break;
                    default:
                        System.out.println("Invalid option. Please choose 1 to 7.");
                }
            } catch (Exception exception) {
                System.out.println("Error: " + exception.getMessage());
            }
        }

        scanner.close();
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=================================");
        System.out.println(" Hostel Room Allocation System ");
        System.out.println("=================================");
        System.out.println("1. Add room");
        System.out.println("2. Request room");
        System.out.println("3. Vacate room");
        System.out.println("4. Search student");
        System.out.println("5. Display status");
        System.out.println("6. Save data");
        System.out.println("7. Exit");
    }

    private static void addRoom(Scanner scanner, HostelAllocationSystem system) {
        System.out.print("Enter room number: ");
        String roomNumber = scanner.nextLine();
        system.addRoom(roomNumber);
        System.out.println("Room " + roomNumber.trim() + " added.");
    }

    private static void requestRoom(Scanner scanner, HostelAllocationSystem system) {
        System.out.print("Enter student ID: ");
        String id = scanner.nextLine();
        System.out.print("Enter student name: ");
        String name = scanner.nextLine();
        System.out.print("Enter priority (higher number = higher priority): ");
        int priority = Integer.parseInt(scanner.nextLine().trim());

        Student student = new Student(id, name, priority);
        System.out.println(system.requestRoom(student));
    }

    private static void vacateRoom(Scanner scanner, HostelAllocationSystem system) {
        System.out.print("Enter room number to vacate: ");
        String roomNumber = scanner.nextLine();
        system.vacateRoom(roomNumber);
        System.out.println("Room " + roomNumber.trim()
                + " vacated. The next waiting student, if any, was assigned.");
    }

    private static void searchStudent(Scanner scanner, HostelAllocationSystem system) {
        System.out.print("Enter student ID: ");
        String id = scanner.nextLine();
        Student student = system.searchStudent(id);
        if (student == null) {
            System.out.println("Student " + id.trim() + " not found.");
        } else {
            System.out.println("Student found: " + student.getName()
                    + " | ID: " + student.getId()
                    + " | Priority: " + student.getPriority());
        }
    }
}
