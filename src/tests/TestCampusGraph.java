package tests;
import campusdispatch.CampusGraph;

public class TestCampusGraph {
	
	public static void main(String[] args) {
		CampusGraph graph = new CampusGraph();

		graph.addRoad("A", "B", 2);
		graph.addRoad("B", "C", 3);
		graph.addRoad("A", "C", 8);
		graph.addRoad("C", "D", 2);
		graph.addRoad("B", "D", 7);

		System.out.println("Campus Graph:");
		graph.displayGraph();

		System.out.println("\nShortest route from A to D:");

		CampusGraph.PathResult result =
		        graph.getShortestPath("A", "D");

		System.out.println(result);

		System.out.println("\nShortest route from A to A:");

		System.out.println(graph.getShortestPath("A", "A"));

		System.out.println("\nRoute to an unknown location:");

		System.out.println(graph.getShortestPath("A", "Z"));
	}
}
