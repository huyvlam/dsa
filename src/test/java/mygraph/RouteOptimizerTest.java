package mygraph;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RouteOptimizerTest {
    private String depot, stopA, stopB, destination;

    @BeforeEach
    void setup() {
        depot = "Depot";
        stopA = "I";
        stopB = "A";
        destination = "Destination";
    }

    @Test
    @DisplayName("Should optimize route and compute cost with simple Double cost matrix")
    void testStringPoiWithDoubleMatrix() {
        String[] poi = {depot, stopA, stopB, destination};
        Double[][] costMatrix = {
                {0.0, 10.4, 25.8, 13.6},
                {10.4, 0.0, 5.2, 6.5},
                {25.8, 5.2, 0.0, 7.0},
                {13.6, 6.5, 7.0, 0.0},
        };

        RouteOptimizer<String, Double> optimizer = new RouteOptimizer<>(poi, costMatrix);
        List<String> route = optimizer.generateRoute(depot, destination);

        List<String> expectedRoute = List.of(depot, stopA, stopB, destination);
        assertEquals(expectedRoute, route);

        double totalCost = optimizer.getCost(route);
        assertEquals(22.6, totalCost, 0.001);
    }

    @Test
    @DisplayName("Should optimize route using custom cost extractor")
    void testStringPoiWithRoadSegment() {
        String[] poi = {depot, stopA, stopB, destination};
        AdjListGraph.RoadSegment[][] costMatrix = {
                {
                        new AdjListGraph.RoadSegment(0, 0, 0),
                        new AdjListGraph.RoadSegment(7.11, 10, 4),
                        new AdjListGraph.RoadSegment(8.58, 13, 1),
                        new AdjListGraph.RoadSegment(8.9, 15, 2)
                },
                {
                        new AdjListGraph.RoadSegment(7.11, 10, 4),
                        new AdjListGraph.RoadSegment(0, 0, 0),
                        new AdjListGraph.RoadSegment(8.58, 13, 1),
                        new AdjListGraph.RoadSegment(8.9, 15, 2)
                },
                {
                        new AdjListGraph.RoadSegment(7.11, 10, 4),
                        new AdjListGraph.RoadSegment(8.58, 13, 1),
                        new AdjListGraph.RoadSegment(0, 0, 0),
                        new AdjListGraph.RoadSegment(8.9, 15, 2)
                },
                {
                        new AdjListGraph.RoadSegment(7.11, 10, 4),
                        new AdjListGraph.RoadSegment(8.58, 13, 1),
                        new AdjListGraph.RoadSegment(8.9, 15, 2),
                        new AdjListGraph.RoadSegment(0, 0, 0),
                },
        };

        RouteOptimizer<String, AdjListGraph.RoadSegment> timeOptimizer = new RouteOptimizer<>(poi, costMatrix, AdjListGraph.RoadSegment::estimatedTime);

        List<String> route = timeOptimizer.generateRoute(depot, destination);

        assertEquals(List.of(depot, stopA, stopB, destination), route);
        assertEquals(38, timeOptimizer.getCost(route), 0.001);
    }

    @Test
    @DisplayName("Should seamlessly work when V is PassengerStop domain object")
    void testPassengerStopDomainObjects() {
        ParatransitScheduler.PassengerStop psDepot = new ParatransitScheduler.PassengerStop(
                "DEPOT", "TO PROGRAM", "Main Garage", ParatransitScheduler.StopType.PICKUP, 0, 0,
                LocalTime.of(7, 0), LocalTime.of(8, 0), 0
        );

        ParatransitScheduler.PassengerStop psStopA = new ParatransitScheduler.PassengerStop(
                "P1", "TO PROGRAM", "Alice", ParatransitScheduler.StopType.PICKUP, 1, 0,
                LocalTime.of(8, 0), LocalTime.of(8, 30), 5
        );

        ParatransitScheduler.PassengerStop psStopB = new ParatransitScheduler.PassengerStop(
                "P2", "TO PROGRAM", "Bob", ParatransitScheduler.StopType.PICKUP, 1, 0,
                LocalTime.of(8, 15), LocalTime.of(8, 45), 3
        );

        ParatransitScheduler.PassengerStop psDestination = new ParatransitScheduler.PassengerStop(
                "DESTINATION", "TO PROGRAM", "ACRC Program", ParatransitScheduler.StopType.DROPOFF, 0, 0,
                LocalTime.of(17, 0), LocalTime.of(18, 0), 0
        );

        ParatransitScheduler.PassengerStop[] poi = {psDepot, psStopA, psStopB, psDestination};

        Double[][] travelTimes = {
                { 0.0, 15.0, 30.0, 45.0},
                {15.0,  0.0, 10.0, 25.0},
                {30.0, 10.0,  0.0, 15.0},
                {45.0, 25.0, 15.0,  0.0}
        };

        RouteOptimizer<ParatransitScheduler.PassengerStop, Double> optimizer =
                new RouteOptimizer<>(poi, travelTimes);

        List<ParatransitScheduler.PassengerStop> route = optimizer.generateRoute(psDepot, psDestination);

        // Expected: psDepot -> psStopA (15m) -> psStopB (10m) -> psDestination (15m)
        assertEquals(4, route.size());
        assertEquals(psDepot, route.get(0));
        assertEquals(psStopA, route.get(1));
        assertEquals(psStopB, route.get(2));
        assertEquals(psDestination, route.get(3));

        assertEquals(40.0, optimizer.getCost(route), 0.001); // 15 + 10 + 15
    }

    @Test
    @DisplayName("Should handle small routes with no intermediate stops")
    void testDirectStartToEndRoute() {
        String[] poi = {depot, stopA};
        Double[][] costMatrix = {
                {0.0, 12.5},
                {12.5, 0.0}
        };

        RouteOptimizer<String, Double> optimizer = new RouteOptimizer<>(poi, costMatrix);

        List<String> route = optimizer.generateRoute(depot, stopA);

        assertEquals(List.of(depot, stopA), route);
        assertEquals(12.5, optimizer.getCost(route), 0.001);
    }
}
