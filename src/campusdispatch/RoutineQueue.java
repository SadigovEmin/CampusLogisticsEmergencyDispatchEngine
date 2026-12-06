package campusdispatch;

public class RoutineQueue {
	
	private class Node {
		Request data;
		Node next;
		
		Node(Request data){
			
			this.data = data;
			next = null;
		}
	}
	
	private Node front;
	private Node rear;
	
	
	public void enqueue(Request request) {
		
		Node newNode = new Node(request);
		
		if(rear == null) {
			front = newNode;
			rear = newNode;
		}else {
			
			rear.next = newNode;
			rear = newNode;
			
		}
		
	}
	
	public Request dequeue() {
		
		if(front == null) {
			return null;
		}
		Request removedRequest = front.data;
		
		front = front.next;
		
		if(front == null) {
			rear = null;
		}
		
		return removedRequest;
	}
	
	public Request peek() {
		
		if(front == null) {
			return null;
		}
		
		return front.data;
	}
	
	public boolean isEmpty() {
		return front == null;
	}
	
	public void displayQueue() {
		
		if(front == null) {
			System.out.println("Routine queue is empty.");
		}
		
		Node current = front;
		System.out.println("==========================================================================");
		while(current != null) {
			
			System.out.println(current.data);
			System.out.println("\n");
			
			current = current.next;
		}
		
		System.out.println("==========================================================================");
	}
	
	public boolean removeById(String requestId) {

	    if (requestId == null || front == null) {
	        return false;
	    }

	    Node current = front;
	    Node previous = null;

	    while (current != null) {

	        if (current.data.getRequestId().equals(requestId)) {

	            // Removing the first node
	            if (previous == null) {
	                front = current.next;
	            }

	            else {
	                previous.next = current.next;
	            }

	            if (current == rear) {
	                rear = previous;
	            }
	            
	            if (front == null) {
	                rear = null;
	            }

	            return true;
	        }

	        previous = current;
	        current = current.next;
	    }

	    return false;
	}
 

}
