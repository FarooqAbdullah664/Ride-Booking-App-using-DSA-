import java.util.*;

public class RideAlgorithms {

    static class Graph {
        private Map<String, List<Edge>> adjList = new HashMap<>();

        static class Edge {
            String destination;
            double distanceKm;

            Edge(String destination, double distanceKm) {
                this.destination = destination;
                this.distanceKm  = distanceKm;
            }
        }

        void addEdge(String src, String dest, double distKm) {
            adjList.computeIfAbsent(src,  k -> new ArrayList<>()).add(new Edge(dest, distKm));
            adjList.computeIfAbsent(dest, k -> new ArrayList<>()).add(new Edge(src,  distKm));
        }

        List<Edge> getNeighbors(String node) {
            return adjList.getOrDefault(node, new ArrayList<>());
        }

        Set<String> getAllNodes() {
            return adjList.keySet();
        }
    }

    static class Dijkstra {

        static class Node implements Comparable<Node> {
            String location;
            double distance;

            Node(String location, double distance) {
                this.location = location;
                this.distance = distance;
            }

            @Override
            public int compareTo(Node other) {
                return Double.compare(this.distance, other.distance);
            }
        }

        static Map<String, Double> shortestPath(Graph graph, String source) {
            PriorityQueue<Node> pq   = new PriorityQueue<>();
            Map<String, Double> dist = new HashMap<>();
            Map<String, String> prev = new HashMap<>();

            for (String node : graph.getAllNodes()) {
                dist.put(node, Double.MAX_VALUE);
            }
            dist.put(source, 0.0);
            pq.add(new Node(source, 0.0));

            while (!pq.isEmpty()) {
                Node curr = pq.poll();

                for (Graph.Edge edge : graph.getNeighbors(curr.location)) {
                    double newDist = dist.get(curr.location) + edge.distanceKm;

                    if (newDist < dist.getOrDefault(edge.destination, Double.MAX_VALUE)) {
                        dist.put(edge.destination, newDist);
                        prev.put(edge.destination, curr.location);
                        pq.add(new Node(edge.destination, newDist));
                    }
                }
            }
            return dist;
        }

        static List<String> getPath(Graph graph, String source, String dest) {
            Map<String, Double> dist = new HashMap<>();
            Map<String, String> prev = new HashMap<>();
            PriorityQueue<Node> pq   = new PriorityQueue<>();

            for (String node : graph.getAllNodes()) dist.put(node, Double.MAX_VALUE);
            dist.put(source, 0.0);
            pq.add(new Node(source, 0.0));

            while (!pq.isEmpty()) {
                Node curr = pq.poll();
                for (Graph.Edge edge : graph.getNeighbors(curr.location)) {
                    double newDist = dist.get(curr.location) + edge.distanceKm;
                    if (newDist < dist.getOrDefault(edge.destination, Double.MAX_VALUE)) {
                        dist.put(edge.destination, newDist);
                        prev.put(edge.destination, curr.location);
                        pq.add(new Node(edge.destination, newDist));
                    }
                }
            }

            LinkedList<String> path = new LinkedList<>();
            String current = dest;
            while (current != null) {
                path.addFirst(current);
                current = prev.get(current);
            }
            return path;
        }
    }

    static class DriverQueue {

        static class Driver implements Comparable<Driver> {
            String name;
            String vehicle;
            double distanceFromPickup;
            double rating;

            Driver(String name, String vehicle, double distanceFromPickup, double rating) {
                this.name               = name;
                this.vehicle            = vehicle;
                this.distanceFromPickup = distanceFromPickup;
                this.rating             = rating;
            }

            @Override
            public int compareTo(Driver other) {
                return Double.compare(this.distanceFromPickup, other.distanceFromPickup);
            }

            @Override
            public String toString() {
                return String.format("%-15s | %-18s | %.1f km away | Rating: %.1f",
                        name, vehicle, distanceFromPickup, rating);
            }
        }

        private PriorityQueue<Driver> heap = new PriorityQueue<>();

        void addDriver(String name, String vehicle, double dist, double rating) {
            heap.add(new Driver(name, vehicle, dist, rating));
        }

        Driver assignNearestDriver() {
            return heap.poll();
        }

        int availableDrivers() {
            return heap.size();
        }
    }

    static class RideStack {

        static class Ride {
            String pickup, dropoff, driver, fare, date;

            Ride(String pickup, String dropoff, String driver, String fare, String date) {
                this.pickup  = pickup;
                this.dropoff = dropoff;
                this.driver  = driver;
                this.fare    = fare;
                this.date    = date;
            }

            @Override
            public String toString() {
                return String.format("[%s] %s → %s | Driver: %s | Fare: %s",
                        date, pickup, dropoff, driver, fare);
            }
        }

        private Stack<Ride> stack = new Stack<>();

        void pushRide(Ride r)  { stack.push(r); }
        Ride  undoLastRide()   { return stack.pop(); }
        Ride  peekLastRide()   { return stack.peek(); }
        boolean isEmpty()      { return stack.isEmpty(); }
        int     totalRides()   { return stack.size(); }

        void printHistory() {
            System.out.println("\n── Ride History (most recent first) ──");
            Stack<Ride> temp = new Stack<>();
            temp.addAll(stack);
            while (!temp.isEmpty()) System.out.println("  " + temp.pop());
        }
    }

    static class RideRequestQueue {

        static class RideRequest {
            String passengerName, pickup, dropoff;
            long   timestamp;

            RideRequest(String passengerName, String pickup, String dropoff) {
                this.passengerName = passengerName;
                this.pickup        = pickup;
                this.dropoff       = dropoff;
                this.timestamp     = System.currentTimeMillis();
            }

            @Override
            public String toString() {
                return String.format("Passenger: %-12s | %s → %s",
                        passengerName, pickup, dropoff);
            }
        }

        private Queue<RideRequest> queue = new LinkedList<>();

        void enqueue(String passenger, String pickup, String dropoff) {
            queue.add(new RideRequest(passenger, pickup, dropoff));
        }

        RideRequest dequeue() { return queue.poll(); }
        boolean     isEmpty() { return queue.isEmpty(); }
        int         size()    { return queue.size(); }
    }

    public static void main(String[] args) {

        System.out.println("╔══════════════════════════════════════════════════╗");
        System.out.println("║   RideGo — DSA Concepts Demonstration           ║");
        System.out.println("╚══════════════════════════════════════════════════╝");

        System.out.println("\n━━━ 1. GRAPH — Karachi Road Network ━━━");
        Graph karachiMap = new Graph();
        karachiMap.addEdge("DHA Phase 6",     "Clifton",          8.2);
        karachiMap.addEdge("Clifton",         "Saddar",           4.5);
        karachiMap.addEdge("Saddar",          "Gulshan-e-Iqbal",  9.1);
        karachiMap.addEdge("Gulshan-e-Iqbal", "North Nazimabad",  5.3);
        karachiMap.addEdge("North Nazimabad", "Nazimabad",        3.2);
        karachiMap.addEdge("DHA Phase 6",     "Korangi",         12.4);
        karachiMap.addEdge("Korangi",         "Landhi",           6.8);
        karachiMap.addEdge("Clifton",         "PECHS",            5.1);
        karachiMap.addEdge("PECHS",           "Gulshan-e-Iqbal",  4.7);
        karachiMap.addEdge("Saddar",          "Keamari",          7.3);
        System.out.println("  Graph built: 10 Karachi locations connected");

        System.out.println("\n━━━ 2. DIJKSTRA'S ALGORITHM — Shortest Route ━━━");
        String pickup = "DHA Phase 6", dropoff = "North Nazimabad";
        Map<String, Double> distances = Dijkstra.shortestPath(karachiMap, pickup);
        List<String>        path      = Dijkstra.getPath(karachiMap, pickup, dropoff);

        System.out.println("  From : " + pickup);
        System.out.println("  To   : " + dropoff);
        System.out.printf ("  Shortest Distance: %.1f km%n", distances.getOrDefault(dropoff, 0.0));
        System.out.println("  Route: " + String.join(" → ", path));

        System.out.println("\n━━━ 3. PRIORITY QUEUE — Nearest Driver Assignment ━━━");
        DriverQueue driverQueue = new DriverQueue();
        driverQueue.addDriver("Ali Khan",     "Toyota Corolla", 3.2, 4.8);
        driverQueue.addDriver("Ahmed Raza",   "Honda Civic",    1.5, 4.6);
        driverQueue.addDriver("Bilal Ahmed",  "Suzuki Alto",    5.7, 4.9);
        driverQueue.addDriver("Usman Malik",  "Hyundai Tucson", 2.1, 4.7);
        driverQueue.addDriver("Hamza Sheikh", "Toyota Yaris",   0.8, 4.5);

        System.out.println("  Available Drivers (sorted by proximity):");
        while (driverQueue.availableDrivers() > 0) {
            System.out.println("    " + driverQueue.assignNearestDriver());
        }

        System.out.println("\n━━━ 4. STACK — Ride History (LIFO) ━━━");
        RideStack rideStack = new RideStack();
        rideStack.pushRide(new RideStack.Ride("DHA Phase 6", "Clifton",
                "Ali Khan",    "PKR 820",  "17 Jun 2026"));
        rideStack.pushRide(new RideStack.Ride("Saddar",      "Gulshan",
                "Ahmed Raza",  "PKR 910",  "18 Jun 2026"));
        rideStack.pushRide(new RideStack.Ride("PECHS",       "North Nazimabad",
                "Bilal Ahmed", "PKR 1100", "19 Jun 2026"));

        rideStack.printHistory();
        System.out.println("\n  Undoing last ride: " + rideStack.undoLastRide());
        System.out.println("  Rides remaining  : " + rideStack.totalRides());

        System.out.println("\n━━━ 5. QUEUE — Ride Request Management (FIFO) ━━━");
        RideRequestQueue requestQueue = new RideRequestQueue();
        requestQueue.enqueue("Asim",   "DHA Phase 6", "Clifton");
        requestQueue.enqueue("Sara",   "Gulshan",     "Saddar");
        requestQueue.enqueue("Hamza",  "PECHS",       "Airport");
        requestQueue.enqueue("Fatima", "Nazimabad",   "Korangi");

        System.out.println("  Processing " + requestQueue.size() + " ride requests (FIFO order):");
        while (!requestQueue.isEmpty()) {
            System.out.println("    Serving → " + requestQueue.dequeue());
        }

        System.out.println("\n╔══════════════════════════════════════════════════╗");
        System.out.println("║   All DSA Concepts Demonstrated Successfully!   ║");
        System.out.println("╚══════════════════════════════════════════════════╝");
    }
}
