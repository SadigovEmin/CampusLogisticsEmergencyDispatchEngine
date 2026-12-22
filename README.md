# Campus Logistics and Emergency Dispatch Engine

## 1. Project Overview

The **Campus Logistics and Emergency Dispatch Engine** is a Java-based console application developed to simulate package delivery and emergency vehicle dispatching within a university campus.

The system manages campus locations, roads, delivery packages, vehicles, and two types of requests: routine requests and emergency requests. It uses custom data structures and algorithms to organize requests, select suitable vehicles, calculate shortest routes, and maintain an audit history of system operations.

The main objective of the project is to demonstrate the practical application of fundamental data structures and algorithms in a real-world-inspired campus logistics environment.

## 2. Team Members

| Name | Student ID |

| Emin Sadigov | [000020541] |

| Behman Sariyev | [000020442] |

| Asiman Huseynova | [000020515] |

**Group:** [6]

## 3. Team Members and Contributions

### Asiman Huseynova
Responsible for implementing the core model classes and enumerations:

- `Vehicle.java`
- `VehicleStatus.java`
- `Request.java`
- `RequestStatus.java`
- `RequestType.java`
- `Package.java`
- `PackageBST.java`

### Behmen Sariyev
Responsible for implementing the following custom data structures:

- `VehicleLinkedList.java`
- `AuditLog.java`
- `RoutineQueue.java`

### Emin Sadigov
Responsible for implementing the main algorithms, system integration, and console interface:

- `CampusGraph.java`
- `DispatchSystem.java`
- `EmergencyHeap.java`
- `Main.java`



## Technologies and Development Environment

- **Programming Language:** Java
- **Java Version:** Java 25
- **IDE:** Eclipse IDE
- **Project Type:** Console-based Java Application
- **External Libraries:** None required

## 4. Project Architecture

The project follows a separation-of-concerns approach. User interaction, business logic, data management, and individual data structures are organized into separate classes.

### Main Components

| Component | Responsibility |


| `Main.java` | Handles user interaction, reads commands, and displays information. |
 
| `DispatchSystem.java` | Coordinates the application, manages business logic, and integrates data structures. |
 
| `Package.java` | Represents a delivery package. |

| `Vehicle.java` | Represents a campus vehicle and its capabilities and current status. |

| `Request.java` | Represents routine and emergency requests. |

| `PackageBST.java` | Stores and manages packages using a Binary Search Tree. |

| `VehicleLinkedList.java` | Stores and manages vehicles using a custom linked list. |

| `RoutineQueue.java` | Manages routine requests using FIFO ordering. |

| `EmergencyHeap.java` | Manages emergency requests using a binary max-heap. |

| `CampusGraph.java` | Represents the campus road network and calculates shortest paths. |

| `AuditLog.java` | Maintains a chronological history of system events using a doubly linked list. |

The project also uses enumerations to represent request types, request statuses, and vehicle statuses.

## 5. Implemented Data Structures and Algorithms

### 5.1. Binary Search Tree (PackageBST)

Packages are stored in a custom Binary Search Tree.

Implemented operations:

- Insert a package.
- Search for a package by its ID.
- Check whether a package exists.
- Display packages using in-order traversal.
- Delete a package.

The deletion algorithm handles all three standard cases:

1. Deleting a leaf node.
2. Deleting a node with one child.
3. Deleting a node with two children using its in-order successor.

The system also prevents package deletion when a pending or assigned routine request still references that package.

### 5.2. Singly Linked List (VehicleLinkedList)

Vehicles are managed using a custom singly linked list.

Implemented operations:

- Add a vehicle.
- Find a vehicle by ID.
- Remove a vehicle.
- Update vehicle status.
- Display all vehicles.
- Retrieve the vehicles for dispatch selection.

Duplicate vehicle IDs are rejected.

### 5.3. FIFO Queue (RoutineQueue)

Routine requests are managed using a custom linked-list-based FIFO queue.

Implemented operations:

- Enqueue a routine request.
- Dequeue the earliest request.
- View the front request.
- Check whether the queue is empty.
- Remove a pending request by ID.

Routine requests are normally processed in arrival order. Requests that cannot currently be serviced are skipped without permanently changing the order of the remaining requests.

### 5.4. Binary Max-Heap (EmergencyHeap)

Emergency requests are managed using a custom binary max-heap implemented with an `ArrayList`.

Emergency priority is determined by:

1. Higher urgency first.
2. Earlier arrival first when urgency values are equal.

The urgency scale ranges from 1 to 5.

Implemented operations:

- Insert an emergency request.
- Retrieve and remove the highest-priority request.
- View the highest-priority request.
- Check whether the heap is empty.
- Get the heap size.
- Remove a pending emergency request by ID.

The heap uses sift-up and sift-down operations to maintain its priority property.

### 5.5. Weighted Campus Graph (CampusGraph)

The campus road network is represented using a custom adjacency-list graph.

Each vertex represents a campus location, and each edge represents a road with a nonnegative travel-time weight.

Implemented operations:

- Add campus locations.
- Add roads between locations.
- Update existing road weights.
- Display the campus graph.
- Calculate shortest paths using Dijkstra's algorithm.
- Reconstruct the shortest route.
- Return the total travel cost.
- Handle unreachable destinations.

Roads are bidirectional.

### 5.6. Doubly Linked List (AuditLog)

The audit log uses a custom doubly linked list to maintain system events chronologically.

Each event contains an increasing event number and a description.

Implemented operations:

- Append a new event.
- Display events from oldest to newest.
- Display events from newest to oldest.
- Retrieve the total number of events.
- Check whether the log is empty.

The audit log is append-only.

## 6. Dispatch System Logic

The `DispatchSystem` class integrates all data structures and implements the main dispatching rules.

### Request Priority

The system follows these rules when dispatching:

1. Serviceable emergency requests are considered first.
2. Emergency requests are ordered by urgency in descending order.
3. Requests with equal urgency are ordered by arrival sequence.
4. If no emergency request can currently be serviced, the system considers routine requests in FIFO order.
5. Temporarily unserviceable requests remain pending and do not block other serviceable requests.

A request is considered serviceable when an available vehicle has the required capability and can reach the request's destination.

### Vehicle Selection

When selecting a vehicle:

- Only available vehicles with the required capability are considered.
- The vehicle with the shortest route is selected.
- If multiple vehicles have equal route costs, the vehicle with the lexicographically smaller ID is selected.
- If no eligible vehicle can reach the destination, the request remains pending.

### Request Lifecycle

Requests follow these status transitions:

- `PENDING` → `ASSIGNED` → `COMPLETED`
- `PENDING` → `CANCELLED`

When a request is completed:

- Its assigned vehicle moves to the request destination.
- The vehicle becomes available again.
- The request status changes to `COMPLETED`.
- The operation is recorded in the audit log.

Cancellation is allowed only for pending requests.

## 7. Available Console Commands

The application provides an interactive command-line interface.

| Command | Description |

| `ADD ROAD` | Adds a road between two campus locations. |

| `ADD PACKAGE` | Registers a new package. |

| `ADD VEHICLE` | Registers a new vehicle and its capabilities. |

| `ADD ROUTINE` | Creates a routine request using an existing package. |

| `ADD EMERGENCY` | Creates an emergency request with a destination and urgency. |

| `DISPATCH` | Assigns the highest-priority serviceable request. |

| `COMPLETE` | Completes an assigned request. |

| `CANCEL` | Cancels a pending request. |

| `DELETE PACKAGE` | Deletes a package if no active routine request depends on it. |

| `SHOW PACKAGES` | Displays registered packages. |

| `SHOW VEHICLES` | Displays registered vehicles. |

| `SHOW GRAPH` | Displays the campus road network. |

| `SHOW LOG` | Displays the audit log. |

| `EXIT` | Closes the application. |

The application prompts the user for the required information after a command is selected.

## 8. Testing

The project was tested using separate test classes during development.

The test classes cover the individual data structures and the integrated dispatch system.

Test files include:

- `TestPackageBST.java`
- `TestVehicleLinkedList.java`
- `TestRoutineQueue.java`
- `TestEmergencyHeap.java`
- `TestCampusGraph.java`
- `TestAuditLog.java`
- `TestDispatchSystem.java`
- `Test2DispatchSystem.java`

Testing covers:

- Successful and unsuccessful insertions.
- Duplicate ID handling.
- Searching and deletion operations.
- All three BST deletion cases.
- FIFO queue behavior.
- Emergency priority ordering and equal-priority handling.
- Heap insertion and removal.
- Shortest-path calculations.
- Unreachable destinations.
- Vehicle capability and availability.
- Dispatch priority and vehicle selection.
- Request completion and cancellation.
- Package deletion protection.
- Invalid operations and empty data structures.

### Integration Test Scenario

The following campus road network was used to verify the dispatch system:

| Road | Travel Time |
|---|---:|
| A – B | 2 |
| B – C | 3 |
| A – C | 8 |
| C – D | 2 |
| B – D | 7 |

Initial configuration:

- Package `P1` has destination `C`.
- Vehicle `V1` starts at location `A` and can handle both request types.
- Routine request `R1` references package `P1`.
- Emergency request `E1` has destination `D` and urgency level `5`.

Expected behavior:

1. The first dispatch assigns emergency request `E1` to vehicle `V1`.
2. Dijkstra's algorithm selects the route `A → B → C → D`, with total travel cost `7`.
3. Completing `E1` moves `V1` to location `D` and makes it available.
4. The next dispatch assigns routine request `R1` to `V1`.
5. Completing `R1` moves `V1` to location `C`.
6. The audit log records the operations in chronological order.

The integration scenario was executed successfully, and the observed results matched the expected behavior.

## 9. How to Run the Application

### Requirements

- Java Development Kit (JDK) 25
- Eclipse IDE or another Java IDE

### Running in Eclipse

1. Open Eclipse IDE.
2. Import or open the project.
3. Make sure the project uses Java 25.
4. Locate `Main.java` inside the `campusdispatch` package.
5. Right-click `Main.java`.
6. Select **Run As → Java Application**.
7. Enter commands in the Eclipse Console.

The application will display the available commands and prompt the user for input.

## 10. Project Limitations

The application is a console-based simulation. It does not use a graphical user interface or a persistent database. Application data is maintained in memory during execution.

## 11. Conclusion

The Campus Logistics and Emergency Dispatch Engine demonstrates how custom data structures and algorithms can be integrated into a practical application.

By combining a Binary Search Tree, linked lists, a FIFO queue, a binary max-heap, a weighted graph, and Dijkstra's shortest-path algorithm, the system provides an organized approach to campus logistics and emergency dispatching.

The project also demonstrates separation of concerns, input validation, request lifecycle management, vehicle selection, and chronological event logging.

The implementation was tested through individual data-structure tests and integrated dispatch scenarios.

---

**Course:** Data Structures and Algorithms  
**Programming Language:** Java  
**Java Version:** 25  
**Project:** Campus Logistics and Emergency Dispatch Engine

**Team Members:** Emin Sadigov, Behman Sariyev, Asiman Huseynova
