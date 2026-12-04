
package tests;

import campusdispatch.*;

public class TestEmergencyHeap {

    public static void main(String[] args) {

    	EmergencyHeap emergencyHeap = new EmergencyHeap();

        Request e1 = new Request(
                "E1", "Building A", 1,
                RequestType.EMERGENCY, null, 3);

        Request e2 = new Request(
                "E2", "Building B", 2,
                RequestType.EMERGENCY, null, 5);

        Request e3 = new Request(
                "E3", "Building C", 3,
                RequestType.EMERGENCY, null, 5);

        Request e4 = new Request(
                "E4", "Building D", 4,
                RequestType.EMERGENCY, null, 2);

        System.out.println("=== INSERTION ===");

        emergencyHeap.insert(e1);
        emergencyHeap.insert(e2);
        emergencyHeap.insert(e3);
        emergencyHeap.insert(e4);

        emergencyHeap.displayHeap();

        System.out.println("\n=== PEEK ===");
        System.out.println(emergencyHeap.peek());

        System.out.println("\n=== REMOVAL ===");

        while (!emergencyHeap.isEmpty()) {

            Request removed = emergencyHeap.poll();

            System.out.println("Removed: " + removed);
        }

        System.out.println("\n=== EMPTY TEST ===");

        System.out.println(emergencyHeap.poll());
        System.out.println(emergencyHeap.isEmpty());
    }
}
