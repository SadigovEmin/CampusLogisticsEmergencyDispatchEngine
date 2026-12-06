
package campusdispatch;

import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        DispatchSystem dispatchSystem = new DispatchSystem();

        boolean running = true;

        System.out.println("==============================================");
        System.out.println("   CAMPUS LOGISTICS AND DISPATCH ENGINE");
        System.out.println("==============================================");

        while (running) {

            displayMenu();

            System.out.print("Enter command: ");
            String command = scanner.nextLine().trim().toUpperCase();

            switch (command) {

                case "ADD ROAD":
                    addRoad(dispatchSystem);
                    break;

                case "ADD PACKAGE":
                    addPackage(dispatchSystem);
                    break;

                case "ADD VEHICLE":
                    addVehicle(dispatchSystem);
                    break;

                case "ADD ROUTINE":
                    addRoutineRequest(dispatchSystem);
                    break;

                case "ADD EMERGENCY":
                    addEmergencyRequest(dispatchSystem);
                    break;

                case "DISPATCH":
                    dispatchSystem.dispatch();
                    break;

                case "COMPLETE":
                    completeRequest(dispatchSystem);
                    break;

                case "CANCEL":
                    cancelRequest(dispatchSystem);
                    break;

                case "DELETE PACKAGE":
                    deletePackage(dispatchSystem);
                    break;

                case "SHOW PACKAGES":
                    dispatchSystem.displayPackages();
                    break;

                case "SHOW VEHICLES":
                    dispatchSystem.displayVehicles();
                    break;

                case "SHOW GRAPH":
                    dispatchSystem.displayCampusGraph();
                    break;

                case "SHOW LOG":
                    dispatchSystem.displayAuditLog();
                    break;

                case "EXIT":
                    running = false;
                    System.out.println("Application closed.");
                    break;

                default:
                    System.out.println("Unknown command. Please try again.");
            }

            System.out.println();
        }

        scanner.close();
    }

    private static void displayMenu() {

        System.out.println("----------------------------------------------");
        System.out.println("Available commands:");
        System.out.println("----------------------------------------------");

        System.out.println("ADD ROAD       - Add a road between two locations");
        System.out.println("ADD PACKAGE    - Register a new package");
        System.out.println("ADD VEHICLE    - Register a new vehicle");
        System.out.println("ADD ROUTINE    - Create a routine request");
        System.out.println("ADD EMERGENCY  - Create an emergency request");

        System.out.println("DISPATCH       - Dispatch the highest-priority request");
        System.out.println("COMPLETE       - Complete an assigned request");
        System.out.println("CANCEL         - Cancel a pending request");
        System.out.println("DELETE PACKAGE - Delete a package");

        System.out.println("SHOW PACKAGES  - Display all packages");
        System.out.println("SHOW VEHICLES  - Display all vehicles");
        System.out.println("SHOW GRAPH     - Display the campus road network");
        System.out.println("SHOW LOG       - Display the audit log");

        System.out.println("EXIT           - Close the application");

        System.out.println("----------------------------------------------");
    }

    private static void addRoad(DispatchSystem system) {

        System.out.print("Enter starting location: ");
        String from = scanner.nextLine().trim();

        System.out.print("Enter destination location: ");
        String to = scanner.nextLine().trim();

        int travelTime = readInteger("Enter travel time: ");

        if (travelTime == Integer.MIN_VALUE) {
            return;
        }

        system.addRoad(from, to, travelTime);
    }

    private static void addPackage(DispatchSystem system) {

        System.out.print("Enter package ID: ");
        String packageId = scanner.nextLine().trim();

        System.out.print("Enter package destination: ");
        String destination = scanner.nextLine().trim();

        Package packageData = new Package(packageId, destination);

        system.addPackage(packageData);
    }

    private static void addVehicle(DispatchSystem system) {

        System.out.print("Enter vehicle ID: ");
        String vehicleId = scanner.nextLine().trim();

        System.out.print("Enter vehicle's current location: ");
        String location = scanner.nextLine().trim();

        boolean canHandleRoutine =
                readYesNo("Can handle routine requests? (yes/no): ");

        boolean canHandleEmergency =
                readYesNo("Can handle emergency requests? (yes/no): ");

        Vehicle vehicle = new Vehicle(
                vehicleId,
                location,
                canHandleRoutine,
                canHandleEmergency
        );

        system.addVehicle(vehicle);
    }

    private static void addRoutineRequest(DispatchSystem system) {

        System.out.print("Enter request ID: ");
        String requestId = scanner.nextLine().trim();

        System.out.print("Enter package ID: ");
        String packageId = scanner.nextLine().trim();

        system.createRoutineRequest(requestId, packageId);
    }

    private static void addEmergencyRequest(DispatchSystem system) {

        System.out.print("Enter request ID: ");
        String requestId = scanner.nextLine().trim();

        System.out.print("Enter destination: ");
        String destination = scanner.nextLine().trim();

        int urgency = readInteger("Enter urgency (1-5): ");

        if (urgency == Integer.MIN_VALUE) {
            return;
        }

        system.createEmergencyRequest(requestId, destination, urgency);
    }

    private static void completeRequest(DispatchSystem system) {

        System.out.print("Enter request ID to complete: ");
        String requestId = scanner.nextLine().trim();

        system.completeRequest(requestId);
    }

    private static void cancelRequest(DispatchSystem system) {

        System.out.print("Enter request ID to cancel: ");
        String requestId = scanner.nextLine().trim();

        system.cancelRequest(requestId);
    }

    private static void deletePackage(DispatchSystem system) {

        System.out.print("Enter package ID to delete: ");
        String packageId = scanner.nextLine().trim();

        system.deletePackage(packageId);
    }

    private static int readInteger(String message) {

        System.out.print(message);

        String input = scanner.nextLine().trim();

        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input. Please enter a valid integer.");
            return Integer.MIN_VALUE;
        }
    }

    private static boolean readYesNo(String message) {

        while (true) {

            System.out.print(message);

            String answer = scanner.nextLine().trim().toLowerCase();

            if (answer.equals("yes") || answer.equals("y")) {
                return true;
            }

            if (answer.equals("no") || answer.equals("n")) {
                return false;
            }

            System.out.println("Please enter yes or no.");
        }
    }
}
