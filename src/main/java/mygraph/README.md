# Graph Data Structure & Algorithms

A zero-dependency Java library implementing core graph algorithms and real-world transit routing models.

---

## Architecture Overview

The routing engine is structured in three decoupled layers, moving from foundational graph algorithms to domain-specific paratransit dispatch logic:

1. **Graph & Shortest-Path Layer (`AdjListGraph<V, E>`)**
    * Custom adjacency-list graph supporting generic vertices and weighted edges.
    * Includes BFS/DFS traversals, Connected Components, Kosaraju’s Strongly Connected Components (SCC), Bipartite verification, Floyd-Warshall all-pairs shortest paths, and generic Dijkstra shortest-path resolution.
2. **Matrix Routing Layer (`RouteOptimizer<V, E>`)**
    * Generic Traveling Salesperson Problem (TSP) heuristic solver operating over complete $N \times N$ cost matrices.
    * Decouples domain edge objects from cost evaluation via `ToDoubleFunction<E>` extractors (allowing optimization by travel time, distance, or custom composite weights).
3. **Domain Scheduling Layer (`ParatransitScheduler<E>`)**
    * Applied Pickup-and-Delivery Problem with Time Windows (PDPTW) heuristic scheduler modeled on real-world paratransit operations.
    * **Hard Constraints:** Enforces pickup-before-dropoff precedence per `tripId` and live vehicle capacity tracking (`maxAmbulatory` and `maxWheelchair` spots).
    * **Time & Dwell Modeling:** Tracks running shift clocks, early-arrival wait times (`windowStart`), appointment deadlines (`windowEnd`), and curb loading/unloading dwell times (`serviceDurationMins`).

---

## Planned Extensions (Full-Stack Python + React Port)

This repository serves as the algorithmic foundation for an upcoming full-stack transit dispatch and scheduling application (Python backend + React frontend):

* **Maximum Ride Time (MRT) Look-Ahead:** Project candidate departure times against active onboard riders (pickedUpTrips) to disqualify detours that would exceed individual passenger ride-duration limits.
* **Metaheuristic / Exact Optimization:** Benchmark the greedy heuristic against Google OR-Tools / branch-and-bound solvers for multi-vehicle fleet dispatch.
* **Interactive Dispatch UI:** React map and timeline visualization for live manifest adjustments and driver shift simulation.
