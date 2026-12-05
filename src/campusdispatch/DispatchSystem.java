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
	
	
	
	
}








