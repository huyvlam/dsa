# Java Data Structures & Algorithms (`dsa`)

A zero-dependency Java library implementing core data structures, algorithms, engineering investigation and real-world transit routing models from first principles, backed by comprehensive JUnit 5 test suites.

---

## Core Data Structures

* **`[HashMap](src/main/java/myhash/README.md)`**: Implementation strategies,
  collision resolution, memory models, and performance benchmarks.
* **`CircularArrayQueue` & `MyPriorityQueue`**: Primitive-backed circular buffer queue and binary min-heap.
* **`DisjointSet` & `GenericDisjointSet`**: Union-Find implementations with path compression and union-by-rank.
* **`Trie`**: Prefix tree for fast string lookup and prefix matching.
* **`[AdjListGraph<V, E>](src/main/java/mygraph/README.md)`**: Graph architecture, algorithms,
  and future Python-based transit routing applications.

## Testing

All components are verified with **JUnit 5** covering edge cases, capacity limits, precedence ordering, and time-window feasibility.

```bash
# Run the full test suite
./gradlew test
# or
mvn test
