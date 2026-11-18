package mygraph;


import java.time.LocalTime;
import java.util.*;
import java.util.function.ToDoubleFunction;

public class RouteOptimizer<V, E> {
    public enum StopType { PICKUP, DROPOFF }

    public record PassengerStop(
            String id,
            String name,
            StopType type,
            int requiredCapacity,    // e.g., 1 ambulatory, 1 wheelchair
            LocalTime windowStart,   // Earliest pickup time
            LocalTime windowEnd,     // Latest pickup time
            int serviceDuration,
            boolean wheelchair
    ) {}

    private final V[] poi; // all points of interest on the route
    private final E[][] costMatrix; // complete cost matrix of all permutations
    private final ToDoubleFunction<E> costExtractor;
    private final Map<V, Integer> poiToId;

    public RouteOptimizer(V[] poi, E[][] costMatrix, ToDoubleFunction<E> costExtractor) {
        this.poi = poi;
        this.costMatrix = costMatrix;
        this.costExtractor = costExtractor;
        this.poiToId = new HashMap<>();

        for (int i = 0; i < poi.length; i++) {
            poiToId.put(poi[i], i);
        }
    }

    public RouteOptimizer(V[] poi, E[][] costMatrix) {
        this(poi, costMatrix, edgeData -> ((Number) edgeData).doubleValue());
    }

    /*
     *  Greedy TSP sequence
     */
    public List<V> generateRoute(V start, V end) {
        int startId = poiToId.get(start);
        int endId = poiToId.get(end);

        List<V> route = new ArrayList<>();
        // Track all unvisited stops between start and end
        Set<Integer> unvisited = new HashSet<>();

        // Populate all poi into unvisited list except for start, end
        for (int i = 0; i < poi.length; i++) {
            if (i != startId && i != endId) {
                unvisited.add(i);
            }
        }

        // We initialize by adding starting point to the route
        int curId = startId;
        route.add(start);

        // Greedy pick per cost matrix
        while (!unvisited.isEmpty()) {
            int minId = -1;
            double minCost = Double.MAX_VALUE;

            // Loop thru unvisited list and track the nearest POI
            for (int id : unvisited) {
                double cost = costExtractor.applyAsDouble(costMatrix[curId][id]);
                if (cost < minCost) {
                    minCost = cost;
                    minId = id;
                }
            }

            // Add the nearest poi we just found to the route
            route.add(poi[minId]);
            // Remove the added poi from unvisited list
            unvisited.remove(minId);
            curId = minId;
        }

        route.add(end);
        return route;
    }

    public double getCost(List<V> route) {
        double total = 0.0;

        for (int i = 0; i < route.size() - 1; i++) {
            int u = poiToId.get(route.get(i));
            int v = poiToId.get(route.get(i + 1));
            total += costExtractor.applyAsDouble(costMatrix[u][v]);
        }

        return total;
    }

    public static void main(String[] args) {
        int n = 10;
        String[] poi = {"Depot", "I", "A", "S", "W", "R", "B", "J", "L", "Destination"};
        Double[][] costMatrix = {
                {0.0, 7.11, 8.58, 7.07, 13.11, 14.95, 15.81, 13.10, 11.61, 13.57},
                {7.11, 0.0, 1.58, 7.61, 12.35, 13.52, 13.24, 11.76, 8.66, 11.49},
                {8.58, 1.58, 0.0, 8.96, 13.28, 14.28, 13.75, 12.60, 9.29, 12.18},
                {7.07, 7.61, 8.96, 0.0, 6.06, 7.87, 8.88, 6.03, 5.26, 6.61},
                {13.11, 12.35, 13.28, 6.06, 0.0, 2.01, 4.00, 1.08, 4.52, 2.39},
                {14.95, 13.52, 14.28, 7.87, 2.01, 0.0, 2.41, 1.87, 5.05, 2.17},
                {15.81, 13.24, 13.75, 8.88, 4.00, 2.41, 0.0, 3.24, 4.62, 2.28},
                {13.10, 11.76, 12.60, 6.03, 1.08, 1.87, 3.24, 0.0, 3.59, 1.34},
                {11.61, 8.66, 9.29, 5.26, 4.52, 5.05, 4.62, 3.59, 0.0, 2.91},
                {13.57, 11.49, 12.18, 6.61, 2.39, 2.17, 2.28, 1.34, 2.91, 0.0}
        };
        RouteOptimizer<String, Double> optimizer = new RouteOptimizer<>(poi, costMatrix);

//        RoadSegment[][] costMatrix = {
//                {null, new RoadSegment(7.11, 11.6, 3), new RoadSegment(8.69, 18, 3)},
//                {new RoadSegment(7.11, 11.6, 3), null, new RoadSegment(1.58, 9, 1)},
//                {new RoadSegment(8.69, 18, 3), new RoadSegment(1.58, 9, 1), null}
//        };
//        RouteOptimizer<String, RoadSegment> optimizer = new RouteOptimizer<>(
//                true, poi, costMatrix, RoadSegment::baseDistance);

        List<String> am = optimizer.generateRoute("Depot", "Destination");
        IO.print("\nAM Route: ");
        for (String stop : am) {
            IO.print(stop + " -> ");
        }
        IO.println();
        IO.println("Distance: " + optimizer.getCost(am) + " mi");

        List<String> pm = optimizer.generateRoute("Destination", "Depot");
        IO.print("PM Route: ");
        for (String stop : pm) {
            IO.print(stop + " -> ");
        }
        IO.println();
        IO.println("Distance: " + optimizer.getCost(pm) + " mi");
    }
}
