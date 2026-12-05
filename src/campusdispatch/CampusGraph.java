package campusdispatch;
import java.util.ArrayList;

public class CampusGraph {
	
	private class Edge {
		
		String destination;
		int travelTime;
		
		Edge(String destination, int travelTime){
			this.destination = destination;
			this.travelTime = travelTime;
			
		}
	}
	
	private ArrayList<String> vertices;
	private ArrayList<ArrayList<Edge>> adjacencyList;
	
	public CampusGraph() {
		vertices = new ArrayList<>();
		adjacencyList = new ArrayList<>();
	}
	
	public boolean addVertex(String location) {
		
		if(location == null || location.isBlank()) {
			return false;
		}
		if(findVertexIndex(location) != -1) {
			return false;
		}
		
		vertices.add(location);
		adjacencyList.add(new ArrayList<>());
		
		return true;
	}
	
	private int findVertexIndex(String location) {
		
		for(int i = 0; i < vertices.size(); i++) {
			if(vertices.get(i).equals(location)) {
				return i;
			}
		}
		
		return -1;
	}
	
	private void addOrUpdateEdge(String from, String to, int travelTime) {
		
		int fromIndex = findVertexIndex(from);
		
		ArrayList<Edge> edges = adjacencyList.get(fromIndex);
		
		for (Edge edge : edges) {
			
			if(edge.destination.equals(to)) {
				edge.travelTime = travelTime;
				return;
			}
		}
		
		edges.add(new Edge(to,travelTime));
	}
	
	public boolean addRoad( String from, String to, int travelTime) {

        if (from == null || to == null
                || from.isBlank() || to.isBlank()
                || travelTime < 0) {
            return false;
        }

        addVertex(from);
        addVertex(to);

        addOrUpdateEdge(from, to, travelTime);
        addOrUpdateEdge(to, from, travelTime);

        return true;
    }

    // Finds the shortest route using Dijkstra's algorithm
    public PathResult getShortestPath( String start, String destination) {

        int startIndex = findVertexIndex(start);
        int destinationIndex = findVertexIndex(destination);

        // Check whether both locations exist
        if (startIndex == -1 || destinationIndex == -1) {
            return new PathResult(new ArrayList<>(), -1);
        }

        int numberOfVertices = vertices.size();

        int[] distances = new int[numberOfVertices];
        boolean[] visited = new boolean[numberOfVertices];
        int[] previous = new int[numberOfVertices];

        // Initialize all distances as infinity
        for (int i = 0; i < numberOfVertices; i++) {
            distances[i] = Integer.MAX_VALUE;
            previous[i] = -1;
        }

        // Distance from the starting location to itself is zero
        distances[startIndex] = 0;

        // Main Dijkstra loop
        for (int count = 0; count < numberOfVertices; count++) {

            int current = -1;
            int smallestDistance = Integer.MAX_VALUE;

            // Find the unvisited location with the smallest distance
            for (int i = 0; i < numberOfVertices; i++) {

                if (!visited[i] && distances[i] < smallestDistance) {
                    smallestDistance = distances[i];
                    current = i;
                }
            }

            // No reachable unvisited locations remain
            if (current == -1) {
                break;
            }

            visited[current] = true;

            // Stop when we reach the destination
            if (current == destinationIndex) {
                break;
            }

            // Examine all roads from the current location
            for (Edge edge : adjacencyList.get(current)) {

                int neighbor = findVertexIndex(edge.destination);

                if (!visited[neighbor]) {

                    int newDistance =
                            distances[current] + edge.travelTime;

                    if (newDistance < distances[neighbor]) {

                        distances[neighbor] = newDistance;
                        previous[neighbor] = current;
                    }
                }
            }
        }

        // Destination cannot be reached
        if (distances[destinationIndex] == Integer.MAX_VALUE) {
            return new PathResult(new ArrayList<>(), -1);
        }

        // Reconstruct the shortest path
        ArrayList<String> path = new ArrayList<>();

        int current = destinationIndex;

        while (current != -1) {
            path.add(vertices.get(current));
            current = previous[current];
        }

        // Reverse the path to get start -> destination
        int left = 0;
        int right = path.size() - 1;

        while (left < right) {

            String temp = path.get(left);

            path.set(left, path.get(right));
            path.set(right, temp);

            left++;
            right--;
        }

        return new PathResult(path, distances[destinationIndex]);
    }

    
    public void displayGraph() {

        for (int i = 0; i < vertices.size(); i++) {

            System.out.print(vertices.get(i) + " -> ");

            for (Edge edge : adjacencyList.get(i)) {

                System.out.print(
                        edge.destination + "("
                        + edge.travelTime + ") ");
            }

            System.out.println();
        }
    }
    
    public boolean containsVertex(String location) {

        if (location == null) {
            return false;
        }

        return findVertexIndex(location) != -1;
    }

    // The result of a shortest-path calculation
    public static class PathResult {

        private ArrayList<String> path;
        private int cost;

        public PathResult(ArrayList<String> path, int cost) {
            this.path = path;
            this.cost = cost;
        }

        public ArrayList<String> getPath() {
            return path;
        }

        public int getCost() {
            return cost;
        }

        public boolean isReachable() {
            return cost != -1;
        }

        @Override
        public String toString() {
            return "Path: " + path + ", Cost: " + cost;
        }
    }
	

}
