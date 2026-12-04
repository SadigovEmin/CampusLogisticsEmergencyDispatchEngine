package campusdispatch;

public class AuditLog {
	
	private class Node {
		
		int eventNumber;
		String description;
		
		Node previous;
		Node next;
		
		Node( int eventNumber, String description){
			this.eventNumber = eventNumber;
			this.description = description;
			
			previous = null;
			next = null;
		}
	}
	
	private Node head;
	private Node tail;
	
	private int eventCount;
	
	public AuditLog() {
		head = null;
		tail = null;
		eventCount = 0;
	}
	
	public void logEvent(String description) {
		
		if (description == null || description.isBlank()) {
			return;
		}
		
		eventCount++;
		
		Node newNode = new Node(eventCount, description);
		
		if (head == null) {
			head = newNode;
			tail = newNode;
		}else {
			tail.next = newNode;
			newNode.previous = tail;
			tail = newNode;
		}
			
	}
	
	public void displayLog() {
		
		if (head == null) {
			System.out.println("Audit Log is Empty. ");
			return;
		}
		
		Node current = head;
		
		System.out.println("\n============== Audit Log ==============");
		
		while (current != null ) {
			
			System.out.println("Event #" + current.eventNumber + ": " + current.description);
			current = current.next;
		}
		
		System.out.println("=======================================");
	}
	
	public void displayLogReverse() {

        if (tail == null) {
            System.out.println("Audit log is empty.");
            return;
        }

        Node current = tail;

        System.out.println("\n======= AUDIT LOG (REVERSE) =======");

        while (current != null) {

            System.out.println(
                    "Event #" + current.eventNumber
                    + ": " + current.description
            );

            current = current.previous;
        }

        System.out.println("===================================");
    }

    public int getEventCount() {
        return eventCount;
    }

    public boolean isEmpty() {
        return head == null;
    }

}
