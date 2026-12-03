package mygraph;

import java.time.Duration;
import java.time.LocalTime;
import java.util.*;
import java.util.function.ToDoubleFunction;

public class ParatransitScheduler<E> {

    public enum StopType { DEPOT, PICKUP, DROPOFF }

    public record PassengerStop(
            String stopId,
            String tripId,           // Links PICKUP and DROPOFF for the same passenger (null for DEPOT)
            String passengerName,
            StopType type,
            int ambulatorySeats,     // 1 for ambulatory passenger, 0 otherwise
            int wheelchairSpots,     // 1 for wheelchair passenger, 0 otherwise
            LocalTime windowStart,   // Earliest allowed service start
            LocalTime windowEnd,     // Latest allowed arrival (deadline)
            int serviceDurationMins // Minutes required to load/unload
    ) {}
//    TODO: add 'int maxRideDurationMins' to PassengerStop to specify a check on passenger MaximumRideTime (MRT). This addition will couple with modifying while greedy loop to look ahead for MRT constraints

    public record StopSchedule(
            PassengerStop stop,
            LocalTime arrivalTime,
            LocalTime departureTime,
            long waitMinutes,
            long lateMinutes,
            int currentAmbulatoryLoad,
            int currentWheelchairLoad
    ) {}

    public record ScheduledRoute(
            List<StopSchedule> itinerary,
            double totalDriveMinutes,
            long totalWaitMinutes,
            long totalLateMinutes,
            boolean isFeasible
    ) {}

    private final PassengerStop[] stops;
    private final E[][] costMatrix;
    private final ToDoubleFunction<E> driveTimeExtractor;
    private final Map<PassengerStop, Integer> stopToId;

    public ParatransitScheduler(PassengerStop[] stops, E[][] costMatrix, ToDoubleFunction<E> driveTimeExtractor) {
        this.stops = stops;
        this.costMatrix = costMatrix;
        this.driveTimeExtractor = driveTimeExtractor;
        this.stopToId = new HashMap<>();

        for (int i = 0; i < stops.length; i++) {
            stopToId.put(stops[i], i);
        }
    }

    public ParatransitScheduler(PassengerStop[] stops, E[][] costMatrix) {
        this(stops, costMatrix, edgeData -> ((Number) edgeData).doubleValue());
    }

    public ScheduledRoute generateSchedule(
            PassengerStop startDepot,
            PassengerStop endDepot,
            LocalTime shiftStartTime,
            int maxAmbulatory,
            int maxWheelchair) {

        Integer startId = stopToId.get(startDepot);
        Integer endId = stopToId.get(endDepot);
        if (startId == null || endId == null) {
            throw new IllegalArgumentException("Start or end depot not found in stops array.");
        }

        // We keep track of all PICKUP/DROPOFF stops between start and end depot
        // Using Set ensures each stop index is unique
        Set<Integer> unvisited = new HashSet<>();
        // Populate all unvisited stops between start and end into a list
        for (int i = 0; i < stops.length; i++) {
            if (i != startId && i != endId) {
                unvisited.add(i);
            }
        }

        // Trips currently on board the bus
        Set<String> pickedUpTrips = new HashSet<>();
        List<StopSchedule> itinerary = new ArrayList<>();

        int curId = startId;
        LocalTime clock = shiftStartTime;
        int curAmbulatory = 0; // live head count for ambulatory passenger
        int curWheelchair = 0; // live head count for wheelchair passenger
        double totalDrive = 0.0;
        long totalWait = 0;
        long totalLate = 0;

        // Initial depot departure at shift start time
        itinerary.add(new StopSchedule(startDepot, clock, clock, 0, 0, 0, 0));

        // Greedy loop to find the best (lowest cost) stop
        while (!unvisited.isEmpty()) {
            int bestId = -1;
            double bestScore = Double.MAX_VALUE;

            // Iterate over all stops and find the best (lowest cost) next stop for pickup
            for (int candidateId : unvisited) {
                PassengerStop candidate = stops[candidateId];

                // 1. Precedence check: dropoff cannot occur before passenger is picked up
                if (candidate.type() == StopType.DROPOFF && !pickedUpTrips.contains(candidate.tripId())) {
                    continue; // We skip this stop
                }

                // 2. Capacity check: we ensure the bus still has capacity to add another ambulatory or wheelchair seat
                if (candidate.type() == StopType.PICKUP) {
                    if (curAmbulatory + candidate.ambulatorySeats() > maxAmbulatory ||
                            curWheelchair + candidate.wheelchairSpots() > maxWheelchair) {
                        continue;
                    }
                }

//                TODO: Maximum Ride Time look-ahead check. Before scoring this candidate, compute candidate departure and ensure for every trip in pickedUpTrips
//                 if (candidateDeparture + driveTime(candidateId, dropoffId) - pickupTime) > maxRideDurationMins then disqualify the candidate


                // 3. Project arrival & evaluate time-window heuristic score
                double driveMins = driveTimeExtractor.applyAsDouble(costMatrix[curId][candidateId]);
                LocalTime arrival = clock.plusMinutes(Math.round(driveMins));

                long waitMins = arrival.isBefore(candidate.windowStart())
                        ? Duration.between(arrival, candidate.windowStart()).toMinutes()
                        : 0;

                long lateMins = arrival.isAfter(candidate.windowEnd())
                        ? Duration.between(candidate.windowEnd(), arrival).toMinutes()
                        : 0;

                // Heuristic Score: drive time + mild wait penalty + heavy late penalty
                // Prioritize on-time arrival heavily over wait/drive duration
                double score = driveMins + (waitMins * 0.5) + (lateMins * 50.0);

                if (score < bestScore) {
                    bestScore = score;
                    bestId = candidateId;
                }
            }

            if (bestId == -1) {
                throw new IllegalStateException("No feasible next stop found due to capacity or precedence constraints.");
            }

            // Advance vehicle state to chosen stop
            PassengerStop chosen = stops[bestId];
            double driveMins = driveTimeExtractor.applyAsDouble(costMatrix[curId][bestId]);
            LocalTime arrival = clock.plusMinutes(Math.round(driveMins));

            long waitMins = arrival.isBefore(chosen.windowStart())
                    ? Duration.between(arrival, chosen.windowStart()).toMinutes()
                    : 0;

            long lateMins = arrival.isAfter(chosen.windowEnd())
                    ? Duration.between(chosen.windowEnd(), arrival).toMinutes()
                    : 0;

            LocalTime serviceStart = arrival.plusMinutes(waitMins);
            LocalTime departure = serviceStart.plusMinutes(chosen.serviceDurationMins());

            if (chosen.type() == StopType.PICKUP) {
                pickedUpTrips.add(chosen.tripId());
                curAmbulatory += chosen.ambulatorySeats();
                curWheelchair += chosen.wheelchairSpots();
            } else if (chosen.type() == StopType.DROPOFF) {
                curAmbulatory -= chosen.ambulatorySeats();
                curWheelchair -= chosen.wheelchairSpots();
            }

            totalDrive += driveMins;
            totalWait += waitMins;
            totalLate += lateMins;

            itinerary.add(new StopSchedule(
                    chosen, arrival, departure, waitMins, lateMins, curAmbulatory, curWheelchair
            ));

            unvisited.remove(bestId);
            curId = bestId;
            clock = departure;
        }

        // Return leg to end depot
        double finalDrive = driveTimeExtractor.applyAsDouble(costMatrix[curId][endId]);
        LocalTime finalArrival = clock.plusMinutes(Math.round(finalDrive));
        long finalLate = finalArrival.isAfter(endDepot.windowEnd())
                ? Duration.between(endDepot.windowEnd(), finalArrival).toMinutes()
                : 0;

        totalDrive += finalDrive;
        totalLate += finalLate;

        // Adding the end depot to complete the itinerary
        itinerary.add(new StopSchedule(endDepot, finalArrival, finalArrival, 0, finalLate, curAmbulatory, curWheelchair));

        return new ScheduledRoute(itinerary, totalDrive, totalWait, totalLate, totalLate == 0);
    }
}
