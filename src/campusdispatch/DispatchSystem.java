package campusdispatch;
import java.util.ArrayList;

public class DispatchSystem {
	
	private PackageBST packageTree;
	private VehicleLinkedList vehicleList;
	private RoutineQueue routineQueue;
	private EmergencyHeap emergencyHeap;
	private CampusGraph campusGraph;
	private AuditLog auditLog;
	
	private ArrayList<Request> allRequests;
	
	private int nextArrivalNumber;
	
	private class VehicleChoice {

	    Vehicle vehicle;
	    CampusGraph.PathResult route;

	    VehicleChoice(Vehicle vehicle, CampusGraph.PathResult route) {
	        this.vehicle = vehicle;
	        this.route = route;
	    }
	}
	
	public DispatchSystem() {
		packageTree = new PackageBST();
		vehicleList = new VehicleLinkedList();
		routineQueue = new RoutineQueue();
		emergencyHeap = new EmergencyHeap();
		campusGraph = new CampusGraph();
		auditLog = new AuditLog();
		
		allRequests = new ArrayList<>();
		
		nextArrivalNumber = 1;
		
	}
	
	public boolean addRoad( String from, String to, int travelTime) {
		boolean added = campusGraph.addRoad(from, to, travelTime);
		
		if (added) {
			auditLog.logEvent("Road added: " + from + " <-> " + to + ", travel time: " + travelTime);
		}else {
			auditLog.logEvent("Failed to add road from " + from + " to " + to + " with " + travelTime );
		}
		
		return added;
	}
	
	public boolean addPackage(Package packageData) {
		
		if(packageData == null) {
			auditLog.logEvent("Failed to add package: invalid package.");
			return false;
	
		}
		
		if(!campusGraph.containsVertex(packageData.getDestination())) {
			auditLog.logEvent("Failed to add package " + packageData.getPackageId() + ": unknown destiantion.");
			return false;
		}
		
		boolean added = packageTree.insert(packageData);
		
		if(added) {
			auditLog.logEvent("Package " + packageData.getPackageId() + " was registered. ");
		}else {
			auditLog.logEvent("Failed to register package " + packageData.getPackageId() + ": duplicate ID.");
		}
		
		return added;
	}
	
	public boolean addVehicle(Vehicle vehicle) {
		
		if (vehicle == null) {
			auditLog.logEvent("Failed to add vehicle: invalid vehicel. ");
			return false;
		}
		
		if(!campusGraph.containsVertex(vehicle.getCurrentLocation())) {
			auditLog.logEvent("Failed to add vehicle " + vehicle.getVehicleId() + ": unknown starting location. ");
			return false;
		}
		
		boolean added = vehicleList.addVehicle(vehicle);
		
		if(added) {
			auditLog.logEvent("Vehicle " + vehicle.getVehicleId() + " was registered");
		}else {
			auditLog.logEvent("Failed to add vehicle " + vehicle.getVehicleId() + ": duplicate ID. ");
		}
		return added;
		
	}

	public boolean createRoutineRequest(String requestId, String packageId) {
		
		if(requestId == null  || requestId.isBlank()) {
			
			auditLog.logEvent("Failed to create routine request: invalid ID");
			return false;
		}
		
		if (findRequest(requestId) != null) {
			auditLog.logEvent("Failed to create request " + requestId + ": duplicate ID. ");
			return false;
		}
		
		Package packageData = packageTree.search(packageId);
		
		if(packageData == null) {
			auditLog.logEvent("Failed to create routine request " + requestId +  ": package not found. ");
			return false;
			
		}
		
		Request request = new Request(requestId, packageData.getDestination(), nextArrivalNumber, RequestType.ROUTINE, packageId, 0);
		
		routineQueue.enqueue(request);
		allRequests.add(request);
		
		nextArrivalNumber++;
		
		auditLog.logEvent("Routine request " + requestId + " was created for package " + packageId + ". ");
		return true;
		
	}
	
	public boolean createEmergencyRequest(String requestId, String destination, int urgency) {
		
		if(requestId == null || requestId.isBlank()) {
			auditLog.logEvent("Failed to create emergency request: invalid ID");
			return false;
		}
		
		if(findRequest(requestId) != null) {
			auditLog.logEvent("Failed to create emergency " + requestId + ": duplicate ID. ");
			return false;
		}
		
		if (!campusGraph.containsVertex(destination)) {
            auditLog.logEvent(
                    "Failed to create emergency "
                    + requestId + ": unknown destination."
            );
            return false;
        }

        if (urgency < 1 || urgency > 5) {
            auditLog.logEvent(
                    "Failed to create emergency "
                    + requestId + ": urgency must be from 1 to 5."
            );
            return false;
        }

        Request request = new Request(
                requestId,
                destination,
                nextArrivalNumber,
                RequestType.EMERGENCY,
                null,
                urgency
        );

        boolean added = emergencyHeap.insert(request);

        if (!added) {
            auditLog.logEvent(
                    "Failed to add emergency request " + requestId + "."
            );
            return false;
        }

        allRequests.add(request);
        nextArrivalNumber++;

        auditLog.logEvent(
                "Emergency request " + requestId
                + " was created. Urgency: " + urgency + "."
        );

        return true;
	}
	
	private Request findRequest(String requestId) {
		
		if(requestId == null) {
			return null;
		}
		
		for(Request request : allRequests) {
			if(request.getRequestId().equals(requestId)) {
				return request;
			}
		}
		return null;
	}
	
	private VehicleChoice findBestVehicle(Request request) {
		ArrayList<Vehicle> vehicles = vehicleList.getAllVehicles();
		VehicleChoice bestChoice = null;
		
		for (Vehicle vehicle : vehicles) {
			
			if(vehicle.getStatus() != VehicleStatus.AVAILABLE) {
				continue;
			}
			
			if(request.getType() == RequestType.ROUTINE && !vehicle.canHandleEmergency()) {
				continue;
			}
			
			CampusGraph.PathResult route = campusGraph.getShortestPath(vehicle.getCurrentLocation(), request.getDestination());
			
			if(!route.isReachable()) {
				continue;
			}
			
			if(bestChoice == null) {
				bestChoice = new VehicleChoice(vehicle, route);
			}else {
				
				if(route.getCost() < bestChoice.route.getCost()) {
					bestChoice = new VehicleChoice(vehicle, route);
				}else if(route.getCost() == bestChoice.route.getCost() && vehicle.getVehicleId().compareTo(bestChoice.vehicle.getVehicleId()) < 0) {
					bestChoice = new VehicleChoice(vehicle, route);
				}
			}
		}
		
		return bestChoice;
	}
	
	// Dispatches the highest-priority serviceable request
	public boolean dispatch() {

	    Request selectedRequest = null;
	    VehicleChoice selectedChoice = null;

	    //Check emergency requests first

	    ArrayList<Request> skippedEmergencies = new ArrayList<>();

	    while (!emergencyHeap.isEmpty()) {

	        Request emergency = emergencyHeap.poll();

	        VehicleChoice choice = findBestVehicle(emergency);

	        if (choice != null) {

	            // We found a serviceable emergency
	            selectedRequest = emergency;
	            selectedChoice = choice;

	            break;
	        }

	        // No vehicle can currently serve this emergency
	        skippedEmergencies.add(emergency);
	    }

	    // Restore emergencies that could not be served
	    for (Request emergency : skippedEmergencies) {
	        emergencyHeap.insert(emergency);
	    }

	    //If no emergency is serviceable, check routine requests

	    if (selectedRequest == null) {

	        ArrayList<Request> remainingRoutine = new ArrayList<>();

	        while (!routineQueue.isEmpty()) {

	            Request routine = routineQueue.dequeue();

	            VehicleChoice choice = findBestVehicle(routine);

	            // Select the first serviceable routine request
	            if (selectedRequest == null && choice != null) {

	                selectedRequest = routine;
	                selectedChoice = choice;
	            }

	            else {

	                // Keep other requests for restoration
	                remainingRoutine.add(routine);
	            }
	        }

	        // Restore routine requests in their original FIFO order
	        for (Request routine : remainingRoutine) {
	            routineQueue.enqueue(routine);
	        }
	    }

	    // Check whether anything could be dispatched

	    if (selectedRequest == null) {

	        System.out.println("No serviceable request available.");

	        auditLog.logEvent(
	                "Dispatch failed: no serviceable pending request."
	        );

	        return false;
	    }

	    // Assign the request to the selected vehicle

	    selectedRequest.setStatus(RequestStatus.ASSIGNED);

	    selectedRequest.setAssignedVehicleId(
	            selectedChoice.vehicle.getVehicleId()
	    );

	    selectedChoice.vehicle.setStatus(VehicleStatus.BUSY);

	    //Display assignment information

	    System.out.println("\n========== DISPATCH RESULT ==========");

	    System.out.println(
	            "Request: " + selectedRequest.getRequestId()
	    );

	    System.out.println(
	            "Type: " + selectedRequest.getType()
	    );

	    System.out.println(
	            "Vehicle: " + selectedChoice.vehicle.getVehicleId()
	    );

	    System.out.println(
	            "Route: " + selectedChoice.route.getPath()
	    );

	    System.out.println(
	            "Travel time: " + selectedChoice.route.getCost()
	    );

	    System.out.println("Status: ASSIGNED");

	    System.out.println("=====================================");

	    //Record the assignment in the audit log

	    auditLog.logEvent(
	            "Request " + selectedRequest.getRequestId()
	            + " assigned to vehicle "
	            + selectedChoice.vehicle.getVehicleId()
	            + ". Route: " + selectedChoice.route.getPath()
	            + ", travel time: " + selectedChoice.route.getCost()
	            + "."
	    );

	    return true;
	}
	
	
	public boolean completeRequest(String requestId) {

	    Request request = findRequest(requestId);

	    if (request == null) {

	        System.out.println("Request not found.");

	        auditLog.logEvent(
	                "Completion failed: request "
	                + requestId + " was not found."
	        );

	        return false;
	    }

	    if (request.getStatus() != RequestStatus.ASSIGNED) {

	        System.out.println(
	                "Cannot complete this request. It is not assigned."
	        );

	        auditLog.logEvent(
	                "Completion failed: request "
	                + requestId + " is not assigned."
	        );

	        return false;
	    }

	    Vehicle vehicle = vehicleList.findVehicle(
	            request.getAssignedVehicleId()
	    );

	    if (vehicle == null) {

	        System.out.println("Assigned vehicle not found.");

	        auditLog.logEvent(
	                "Completion failed: assigned vehicle for request "
	                + requestId + " was not found."
	        );

	        return false;
	    }

	    vehicle.setCurrentLocation(request.getDestination());

	    vehicle.setStatus(VehicleStatus.AVAILABLE);

	    request.setStatus(RequestStatus.COMPLETED);

	    System.out.println(
	            "Request " + requestId + " completed successfully."
	    );

	    System.out.println(
	            "Vehicle " + vehicle.getVehicleId()
	            + " is now at " + vehicle.getCurrentLocation()
	    );

	    auditLog.logEvent(
	            "Request " + requestId
	            + " completed. Vehicle "
	            + vehicle.getVehicleId()
	            + " moved to " + request.getDestination()
	            + " and became available."
	    );

	    return true;
	}
	
	
	public boolean cancelRequest(String requestId) {

	    Request request = findRequest(requestId);

	    if (request == null) {

	        System.out.println("Request not found.");

	        auditLog.logEvent(
	                "Cancellation failed: request "
	                + requestId + " was not found."
	        );

	        return false;
	    }

	    if (request.getStatus() != RequestStatus.PENDING) {

	        System.out.println(
	                "Cannot cancel this request. It is not pending."
	        );

	        auditLog.logEvent(
	                "Cancellation failed: request "
	                + requestId + " is not pending."
	        );

	        return false;
	    }

	    boolean removed = false;

	    if (request.getType() == RequestType.ROUTINE) {

	        removed = routineQueue.removeById(requestId);
	    }

	    else if (request.getType() == RequestType.EMERGENCY) {

	        removed = emergencyHeap.removeById(requestId);
	    }

	    if (!removed) {

	        System.out.println(
	                "Could not remove request from its data structure."
	        );

	        auditLog.logEvent(
	                "Cancellation failed: request "
	                + requestId + " was missing from its pending structure."
	        );

	        return false;
	    }

	    request.setStatus(RequestStatus.CANCELLED);

	    System.out.println(
	            "Request " + requestId + " cancelled successfully."
	    );

	    auditLog.logEvent(
	            "Request " + requestId + " was cancelled."
	    );

	    return true;
	}
	
	
	public boolean deletePackage(String packageId) {

	    if (packageId == null || packageId.isBlank()) {
	        System.out.println("Invalid package ID.");
	        auditLog.logEvent("Package deletion failed: invalid package ID.");
	        return false;
	    }

	    Package packageData = packageTree.search(packageId);

	    if (packageData == null) {
	        System.out.println("Package not found: " + packageId);
	        auditLog.logEvent("Package deletion failed: package "
	                + packageId + " not found.");
	        return false;
	    }

	    for (Request request : allRequests) {

	        boolean usesPackage =
	                request.getType() == RequestType.ROUTINE
	                && packageId.equals(request.getPackageId());

	        boolean isActive =
	                request.getStatus() == RequestStatus.PENDING
	                || request.getStatus() == RequestStatus.ASSIGNED;

	        if (usesPackage && isActive) {

	            System.out.println("Cannot delete package " + packageId
	                    + ": it is used by active request "
	                    + request.getRequestId());

	            auditLog.logEvent("Package deletion blocked: package "
	                    + packageId + " is used by active request "
	                    + request.getRequestId());

	            return false;
	        }
	    }
	    
	    boolean deleted = packageTree.delete(packageId);

	    if (deleted) {
	        System.out.println("Package deleted successfully: " + packageId);
	        auditLog.logEvent("Package deleted: " + packageId);
	        return true;
	    }

	    return false;
	}
	
	
	
	public void displayPackages() {
		packageTree.displayPackages();
	}
	
	public void displayVehicles() {
		vehicleList.displayVehicles();
	}
	
	public void displayCampusGraph() {
		campusGraph.displayGraph();
	}
	
	public void displayAuditLog() {
		auditLog.displayLog();
	}
	
	public void displayRequests() {
		System.out.println("=================== All Requests =====================");
		for(Request request : allRequests) {
			System.out.println(request + "\n");
		}
	}
	
	
	
	
}








