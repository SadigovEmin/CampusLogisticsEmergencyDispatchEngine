
package tests;
import campusdispatch.RoutineQueue;
import campusdispatch.Request;
import campusdispatch.RequestType;

public class TestRoutineQueue {

    public static void main(String[] args) {

        RoutineQueue queue = new RoutineQueue();

        Request r1 = new Request(
                "R1", "Building A", 1,
                RequestType.ROUTINE, "P1", 0);

        Request r2 = new Request(
                "R2", "Building B", 2,
                RequestType.ROUTINE, "P2", 0);

        Request r3 = new Request(
                "R3", "Building C", 3,
                RequestType.ROUTINE, "P3", 0);

        System.out.println("=== EMPTY TEST ===");
        System.out.println(queue.isEmpty());

        System.out.println("\n=== ENQUEUE TEST ===");

        queue.enqueue(r1);
        queue.enqueue(r2);
        queue.enqueue(r3);

        queue.displayQueue();

        System.out.println("\n=== PEEK TEST ===");
        System.out.println(queue.peek());

        System.out.println("\n=== DEQUEUE TEST ===");

        System.out.println("Removed: " + queue.dequeue());
        System.out.println("Removed: " + queue.dequeue());

        System.out.println("\n=== REMAINING QUEUE ===");

        queue.displayQueue();

        System.out.println("\n=== FINAL DEQUEUE ===");

        System.out.println("Removed: " + queue.dequeue());

        System.out.println("Is empty: " + queue.isEmpty());

        System.out.println("Dequeue empty queue: " + queue.dequeue());
    }
}
