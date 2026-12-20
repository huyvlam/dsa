# Hash Map Structure & Algorithms

A zero-dependency Java library implementing core hash map algorithms, collision resolution, memory models and performance benchmarks.

---

## Architecture Overview

The hash map is implemented using three different architectural approaches and probing strategies:

1. **Separate Chaining (`/chaining`)**
2. **Open Addressing (`/probing`)**
    * Monolithic architecture for Linear, Quadratic and Double Hash.
    * Polylithic architecture for Linear, Quadratic and Double Hash.
3. **Off-Heap (`/offheap`)**
    * Linear off-heap.
    * The Beast.

---

## Engineering Investigation

The investigation examines the following criterias:

* **Separate chaining vs. open addressing.**
* **Linear, quadratic, and double hashing.**
* **Monolithic vs. functional-interface implementations.**
* **On-heap vs. off-heap storage.**
* **Benchmark-driven performance comparisons.**
