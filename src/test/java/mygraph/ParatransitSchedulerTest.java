package mygraph;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ParatransitSchedulerTest {

    record RoadSegment(double miles, double travelMinutes) {}

    private ParatransitScheduler.PassengerStop createDepot(String id, LocalTime start, LocalTime end) {
        return new ParatransitScheduler.PassengerStop(
                id, null, "Main Yard", ParatransitScheduler.StopType.DEPOT,
                0, 0, start, end, 0
        );
    }

    @Nested
    @DisplayName("Precedence & Time Window Tests")
    class PrecedenceAndTimeWindows {

        @Test
        @DisplayName("Should enforce PICKUP before DROPOFF even when DROPOFF is closer")
        void testPickupBeforeDropoffPrecedence() {
            var startDepot = createDepot("D1", LocalTime.of(7, 0), LocalTime.of(18, 0));
            var endDepot   = createDepot("D2", LocalTime.of(7, 0), LocalTime.of(18, 0));

            // Dropoff is only 2 mins from depot, while pickup is 15 mins away
            var alicePickup = new ParatransitScheduler.PassengerStop(
                    "P1", "TRIP-A", "Alice", ParatransitScheduler.StopType.PICKUP,
                    1, 0, LocalTime.of(7, 30), LocalTime.of(8, 0), 5
            );
            var aliceDropoff = new ParatransitScheduler.PassengerStop(
                    "P2", "TRIP-A", "Alice", ParatransitScheduler.StopType.DROPOFF,
                    1, 0, LocalTime.of(7, 45), LocalTime.of(8, 30), 3
            );

            ParatransitScheduler.PassengerStop[] stops = {startDepot, alicePickup, aliceDropoff, endDepot};
            Double[][] matrix = {
                    { 0.0, 15.0,  2.0, 20.0}, // startDepot -> dropoff is 2m, pickup is 15m
                    {15.0,  0.0, 10.0, 15.0}, // pickup -> dropoff is 10m
                    { 2.0, 10.0,  0.0, 12.0}, // dropoff -> endDepot is 12m
                    {20.0, 15.0, 12.0,  0.0}
            };

            var scheduler = new ParatransitScheduler<>(stops, matrix);
            var result = scheduler.generateSchedule(startDepot, endDepot, LocalTime.of(7, 15), 4, 2);

            assertTrue(result.isFeasible());
            assertEquals(0, result.totalLateMinutes());

            List<ParatransitScheduler.StopSchedule> itinerary = result.itinerary();
            assertEquals(4, itinerary.size());
            assertEquals(startDepot, itinerary.get(0).stop());
            assertEquals(alicePickup, itinerary.get(1).stop());
            assertEquals(aliceDropoff, itinerary.get(2).stop());
            assertEquals(endDepot, itinerary.get(3).stop());

            // Clock check: 07:15 + 15m drive = 07:30 arrival + 5m load = 07:35 depart
            assertEquals(LocalTime.of(7, 30), itinerary.get(1).arrivalTime());
            assertEquals(LocalTime.of(7, 35), itinerary.get(1).departureTime());
            assertEquals(1, itinerary.get(1).currentAmbulatoryLoad());

            // 07:35 + 10m drive = 07:45 arrival + 3m unload = 07:48 depart
            assertEquals(LocalTime.of(7, 45), itinerary.get(2).arrivalTime());
            assertEquals(LocalTime.of(7, 48), itinerary.get(2).departureTime());
            assertEquals(0, itinerary.get(2).currentAmbulatoryLoad());
        }

        @Test
        @DisplayName("Should calculate wait time when arriving before windowStart")
        void testEarlyArrivalWaitTime() {
            var startDepot = createDepot("D1", LocalTime.of(7, 0), LocalTime.of(18, 0));
            var endDepot = createDepot("D2", LocalTime.of(7, 0), LocalTime.of(18, 0));

            var bobPickup = new ParatransitScheduler.PassengerStop(
                    "P1", "TRIP-B", "Bob", ParatransitScheduler.StopType.PICKUP,
                    1, 0, LocalTime.of(8, 0), LocalTime.of(8, 15), 4
            );
            var bobDropoff = new ParatransitScheduler.PassengerStop(
                    "P2", "TRIP-B", "Bob", ParatransitScheduler.StopType.DROPOFF,
                    1, 0, LocalTime.of(8, 0), LocalTime.of(8, 45), 2
            );

            ParatransitScheduler.PassengerStop[] stops = {startDepot, bobPickup, bobDropoff, endDepot};
            Double[][] matrix = {
                    { 0.0, 10.0, 20.0, 15.0},
                    {10.0,  0.0, 15.0, 10.0},
                    {20.0, 15.0,  0.0, 10.0},
                    {15.0, 10.0, 10.0,  0.0}
            };

            var scheduler = new ParatransitScheduler<>(stops, matrix);
            // Leave start depot @ 07:40 -> arrive @ 07:50 -> pickup start @ 08:00 -> 10 mins early
            var result = scheduler.generateSchedule(startDepot, endDepot, LocalTime.of(7, 40), 4, 2);

            assertTrue(result.isFeasible());
            assertEquals(10, result.totalWaitMinutes());

            var pickupStep = result.itinerary().get(1);
            assertEquals(LocalTime.of(7, 50), pickupStep.arrivalTime());
            assertEquals(10, pickupStep.waitMinutes());

            // Service begins at 08:00 + 4m duration = 08:04 departure
            assertEquals(LocalTime.of(8, 4), pickupStep.departureTime());
        }

        @Test
        @DisplayName("Should mark route infeasible and accumulate late minutes when missing deadline")
        void testLateArrivalInfeasibility() {
            var startDepot = createDepot("D1", LocalTime.of(7, 0), LocalTime.of(18, 0));
            var endDepot   = createDepot("D2", LocalTime.of(7, 0), LocalTime.of(18, 0));

            var charliePickup = new ParatransitScheduler.PassengerStop(
                    "P1", "TRIP-C", "Charlie", ParatransitScheduler.StopType.PICKUP,
                    1, 0, LocalTime.of(8, 0), LocalTime.of(8, 10), 5
            );
            var charlieDropoff = new ParatransitScheduler.PassengerStop(
                    "P2", "TRIP-C", "Charlie", ParatransitScheduler.StopType.DROPOFF,
                    1, 0, LocalTime.of(8, 0), LocalTime.of(8, 30), 2
            );

            ParatransitScheduler.PassengerStop[] stops = {startDepot, charliePickup, charlieDropoff, endDepot};
            Double[][] matrix = {
                    { 0.0, 25.0, 30.0, 10.0},
                    {25.0,  0.0, 10.0, 15.0},
                    {30.0, 10.0,  0.0, 10.0},
                    {10.0, 15.0, 10.0,  0.0}
            };

            var scheduler = new ParatransitScheduler<>(stops, matrix);
            // Leave start depot @ 08:00 -> 25m drive -> arrives @ 08:25 -> pickup ends @ 8:10 -> 15 mins late
            var result = scheduler.generateSchedule(startDepot, endDepot, LocalTime.of(8, 0), 4, 2);

            assertFalse(result.isFeasible());
            assertTrue(result.totalLateMinutes() >= 15);
            assertEquals(15, result.itinerary().get(1).lateMinutes());
        }
    }

    @Nested
    @DisplayName("Vehicle Capacity & Custom Metadata Tests")
    class CapacityAndMetadata {

        @Test
        @DisplayName("Should drop off first wheelchair passenger before picking up second when capacity is 1")
        void testWheelchairCapacityConstraint() {
            var startDepot = createDepot("D1", LocalTime.of(7, 0), LocalTime.of(18, 0));
            var endDepot   = createDepot("D2", LocalTime.of(7, 0), LocalTime.of(18, 0));

            // Two wheelchair trips; P2 pickup is right next to P1 pickup, but bus only holds 1 wheelchair
            var wc1Pickup = new ParatransitScheduler.PassengerStop(
                    "W1-P", "WC-1", "Passenger 1", ParatransitScheduler.StopType.PICKUP,
                    0, 1, LocalTime.of(8, 0), LocalTime.of(8, 30), 6
            );
            var wc1Dropoff = new ParatransitScheduler.PassengerStop(
                    "W1-D", "WC-1", "Passenger 1", ParatransitScheduler.StopType.DROPOFF,
                    0, 1, LocalTime.of(8, 0), LocalTime.of(9, 30), 5
            );
            var wc2Pickup = new ParatransitScheduler.PassengerStop(
                    "W2-P", "WC-2", "Passenger 2", ParatransitScheduler.StopType.PICKUP,
                    0, 1, LocalTime.of(8, 0), LocalTime.of(9, 30), 6
            );
            var wc2Dropoff = new ParatransitScheduler.PassengerStop(
                    "W2-D", "WC-2", "Passenger 2", ParatransitScheduler.StopType.DROPOFF,
                    0, 1, LocalTime.of(8, 0), LocalTime.of(10, 0), 5
            );

            ParatransitScheduler.PassengerStop[] stops = {
                    startDepot, wc1Pickup, wc1Dropoff, wc2Pickup, wc2Dropoff, endDepot
            };

            // Matrix: W1-P to W2-P is only 2 mins, while W1-P to W1-D is 15 mins
            Double[][] matrix = {
                    { 0.0,  5.0, 20.0,  7.0, 25.0, 10.0}, // startDepot
                    { 5.0,  0.0, 15.0,  2.0, 20.0, 15.0}, // wc1Pickup
                    {20.0, 15.0,  0.0, 10.0, 15.0, 12.0}, // wc1Dropoff
                    { 7.0,  2.0, 10.0,  0.0, 12.0, 10.0}, // wc2Pickup
                    {25.0, 20.0, 15.0, 12.0,  0.0,  8.0}, // wc2Dropoff
                    {10.0, 15.0, 12.0, 10.0,  8.0,  0.0}  // endDepot
            };

            var scheduler = new ParatransitScheduler<>(stops, matrix);
            // Max ambulatory = 4, max wheelchair = 1
            var result = scheduler.generateSchedule(startDepot, endDepot, LocalTime.of(8, 0), 4, 1);

            assertTrue(result.isFeasible());
            var itinerary = result.itinerary();

            // Must complete WC-1 dropoff BEFORE boarding WC-2
            assertEquals(wc1Pickup, itinerary.get(1).stop());
            assertEquals(1, itinerary.get(1).currentWheelchairLoad());

            assertEquals(wc1Dropoff, itinerary.get(2).stop());
            assertEquals(0, itinerary.get(2).currentWheelchairLoad());

            assertEquals(wc2Pickup, itinerary.get(3).stop());
            assertEquals(1, itinerary.get(3).currentWheelchairLoad());

            assertEquals(wc2Dropoff, itinerary.get(4).stop());
            assertEquals(0, itinerary.get(4).currentWheelchairLoad());
        }

        @Test
        @DisplayName("Should extract travel time from custom RoadSegment edge objects")
        void testCustomEdgeExtractor() {
            var startDepot = createDepot("D1", LocalTime.of(7, 0), LocalTime.of(18, 0));
            var endDepot   = createDepot("D2", LocalTime.of(7, 0), LocalTime.of(18, 0));

            var pickup = new ParatransitScheduler.PassengerStop(
                    "P1", "T1", "Dana", ParatransitScheduler.StopType.PICKUP,
                    1, 0, LocalTime.of(8, 0), LocalTime.of(8, 30), 4
            );
            var dropoff = new ParatransitScheduler.PassengerStop(
                    "P2", "T1", "Dana", ParatransitScheduler.StopType.DROPOFF,
                    1, 0, LocalTime.of(8, 0), LocalTime.of(9, 0), 3
            );

            ParatransitScheduler.PassengerStop[] stops = {startDepot, pickup, dropoff, endDepot};
            RoadSegment[][] matrix = {
                    { new RoadSegment(0, 0),   new RoadSegment(6, 12),  new RoadSegment(10, 20), new RoadSegment(5, 10) },
                    { new RoadSegment(6, 12),  new RoadSegment(0, 0),   new RoadSegment(8, 15),  new RoadSegment(7, 14) },
                    { new RoadSegment(10, 20), new RoadSegment(8, 15),  new RoadSegment(0, 0),   new RoadSegment(4, 8)  },
                    { new RoadSegment(5, 10),  new RoadSegment(7, 14),  new RoadSegment(4, 8),   new RoadSegment(0, 0)  }
            };

            var scheduler = new ParatransitScheduler<>(stops, matrix, RoadSegment::travelMinutes);
            var result = scheduler.generateSchedule(startDepot, endDepot, LocalTime.of(8, 0), 4, 2);

            assertTrue(result.isFeasible());
            // 12m + 15m + 8m = 35.0 drive minutes
            assertEquals(35.0, result.totalDriveMinutes(), 0.001);
        }
    }
}
