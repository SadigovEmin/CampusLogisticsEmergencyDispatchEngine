package tests;
import campusdispatch.*;
import campusdispatch.Package;

public class TestDispatchSystem {
	
	public static void main(String[] args) {
		DispatchSystem system = new DispatchSystem();

		system.addRoad("A", "B", 2);
		system.addRoad("B", "C", 3);
		system.addRoad("A", "C", 8);
		system.addRoad("C", "D", 2);
		system.addRoad("B", "D", 7);

		Package package1 = new Package("P1", "C");

		system.addPackage(package1);

		Vehicle vehicle1 = new Vehicle("V1", "A", true, true);

		system.addVehicle(vehicle1);

		system.createRoutineRequest("R1", "P1");

		system.createEmergencyRequest("E1", "D", 5);
		
		System.out.println("\n--- CAMPUS GRAPH ---");
		system.displayCampusGraph();

		System.out.println("\n--- PACKAGES ---");
		system.displayPackages();

		System.out.println("\n--- VEHICLES ---");
		system.displayVehicles();

		System.out.println("\n--- AUDIT LOG ---");
		system.displayAuditLog();
		
		
		
	}

}
