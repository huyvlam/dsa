package mygraph;

import mydisjoint.DisjointSet;
import mygraph.AdjListGraph.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class AdjListGraphTest {
    AdjListGraph<String, Double> directed;
    AdjListGraph<String, Double> undirected;

    @BeforeEach
    void setUp() {
        directed = new AdjListGraph<>(true);
        undirected = new AdjListGraph<>(false);
    }

    @Nested
    @DisplayName("BFS Traversal")
    class BFSTraversalTest {
        private void addEdgesDirected() {
            directed.addEdge("A", "B", 1.0);
            directed.addEdge("A", "C", 2.0);
            directed.addEdge("B", "D", 3.0);
        }

        private void addEdgesUndirected() {
            undirected.addEdge("A", "B", 1.0);
            undirected.addEdge("A", "C", 2.8);
            undirected.addEdge("B", "D", 2.25);
        }

        @Test
        @DisplayName("Invalid or non-existent vertex")
        void testInvalidVertex() {
            assertTrue(directed.bfs("A").isEmpty(), "Non-existent vertex in directed graph");
            assertTrue(undirected.bfs("B").isEmpty(), "Non-existent vertex in undirected graph");
        }

        @Test
        @DisplayName("Isolated vertex w/ no outgoing edges")
        void testIsolatedVertex() {
            directed.addVertex("A");
            assertEquals(List.of("A"), directed.bfs("A"), "Isolated vertex w/ no outgoing edge in directed graph");

            undirected.addVertex("A");
            assertEquals(List.of("A"), undirected.bfs("A"), "Isolated vertex w/ no outgoing edge in undirected graph");
        }

        @Test
        @DisplayName("Standard BFS traversal")
        void testStandardTraversal() {
            addEdgesDirected();
            assertEquals(List.of("A","B","C","D"), directed.bfs("A"), "Standard BFS traversal in directed graph");
            assertEquals(List.of("B", "D"), directed.bfs("B"));

            addEdgesUndirected();
            assertEquals(List.of("D","B","A","C"), undirected.bfs("D"), "Standard BFS traversal in undirected graph");
            assertEquals(List.of("C", "A", "B", "D"), undirected.bfs("C"));
        }

        @Test
        @DisplayName("Disconnected components")
        void testBFS() {
            addEdgesDirected();
            directed.addEdge("F", "E", 4.0);
            List<String> directedDis = directed.bfs("F");

            assertEquals(List.of("F", "E"), directedDis);
            assertFalse(directedDis.contains("A"), "Disconnected components in directed graph");

            addEdgesUndirected();
            undirected.addEdge("F", "E", 4.4);
            List<String> undirectedDis = undirected.bfs("E");

            assertEquals(List.of("E","F"), undirectedDis);
            assertFalse(undirectedDis.contains("A"), "Disconnected components in undirected graph");
        }

        @Test
        @DisplayName("Infinite loop in cyclic graph")
        void testInfiniteLoop() {
            addEdgesDirected();
            directed.addEdge("D", "A", 3.2);
            assertEquals(List.of("A", "B", "C", "D"), directed.bfs("A"), "Cyclic directed graph should not loop infinitely");

            addEdgesUndirected();
            undirected.addEdge("D", "A");
            assertEquals(List.of("A", "B", "C", "D"), undirected.bfs("A"), "Cyclic undirected graph should not loop infinitely");
        }
    }

    @Nested
    @DisplayName("DFS Traversal")
    class DFSTraversalTest {
        private void addEdgesDirected() {
            directed.addEdge("A", "B");
            directed.addEdge("A", "C");
            directed.addEdge("B", "D");
        }

        private void addEdgesUndirected() {
            undirected.addEdge("A", "B");
            undirected.addEdge("A", "C");
            undirected.addEdge("B", "D");
        }

        @Test
        @DisplayName("Invalid or non-existent vertex")
        void testInvalidVertex() {
            assertTrue(directed.dfsIterative("A").isEmpty(), "Non-existent vertex in directed graph");
            assertTrue(undirected.dfsIterative("B").isEmpty(), "Non-existent vertex in undirected graph");
        }

        @Test
        @DisplayName("Isolated vertex w/ no outgoind edges")
        void testIsolatedVertex() {
            directed.addVertex("A");
            assertEquals(List.of("A"), directed.dfsIterative("A"), "Isolated vertex w/ no outgoing edge in directed graph");

            undirected.addVertex("A");
            assertEquals(List.of("A"), undirected.dfsIterative("A"), "Isolated vertex w/ no outgoing edge in undirected graph");
        }

        @Test
        @DisplayName("Standard DFS traversal")
        void testStandardTraversal() {
            addEdgesDirected();
            assertEquals(List.of("A","B","D","C"), directed.dfsIterative("A"), "Standard DFS traversal in directed graph");
            assertEquals(List.of("B", "D"), directed.dfsIterative("B"));

            addEdgesUndirected();
            assertEquals(List.of("D","B","A","C"), undirected.dfsIterative("D"), "Standard DFS traversal in undirected graph");
            assertEquals(List.of("C", "A", "B", "D"), undirected.dfsIterative("C"));
        }

        @Test
        @DisplayName("Disconnected components")
        void testDisconnectedComponents() {
            addEdgesDirected();
            directed.addEdge("F", "E");
            List<String> directedDis = directed.dfsIterative("F");

            assertEquals(List.of("F", "E"), directedDis);
            assertFalse(directedDis.contains("A"), "Disconnected components in directed graph");

            addEdgesUndirected();
            undirected.addEdge("F", "E");
            List<String> undirectedDis = undirected.dfsIterative("E");

            assertEquals(List.of("E","F"), undirectedDis);
            assertFalse(undirectedDis.contains("A"), "Disconnected components in undirected graph");
        }

        @Test
        @DisplayName("Infinite loop in cyclic graph")
        void testInfiniteLoop() {
            addEdgesDirected();
            directed.addEdge("D", "A");
            assertEquals(List.of("A", "B", "D", "C"), directed.dfsRecursive("A"), "Cyclic directed graph should not loop infinitely");

            addEdgesUndirected();
            undirected.addEdge("D", "A");
            assertEquals(List.of("A", "B", "D", "C"), undirected.dfsRecursive("A"), "Cyclic undirected graph should not loop infinitely");
        }
    }

    @Nested
    @DisplayName("Connected Components for Undirected Graph")
    class ConnectedComponentsUndirectedTest {

        @Test
        @DisplayName("Multiple components")
        void testMultiComponents() {
            undirected.addEdge("B", "A");
            undirected.addEdge("B", "C");
            undirected.addEdge("D", "E");

            List<List<String>> components = undirected.connectedComponents();

            assertEquals(2, components.size());
            assertTrue(components.getFirst().containsAll(List.of("A", "B", "C")));
            assertTrue(components.getLast().containsAll(List.of("D", "E")));
        }

        @Test
        @DisplayName("Single vertex")
        void testSingleVertex() {
            undirected.addVertex("A");

            List<List<String>> components = undirected.connectedComponents();
            assertEquals(1, components.size());
            assertTrue(components.getFirst().contains("A"));
        }

        @Test
        @DisplayName("Empty graph")
        void testEmptyGraph() {
            assertTrue(undirected.connectedComponents().isEmpty());
        }
    }

    @Nested
    @DisplayName("(Kosaraju) Strongly Connected Components for Directed Graph")
    class StronglyConnectedComponentsTest {

        @Test
        @DisplayName("Single cycle forms one SCC")
        void testSingleCycle() {
            directed.addEdge("A", "B");
            directed.addEdge("B", "C");
            directed.addEdge("C", "A");

            List<List<String>> components = directed.connectedComponents();

            assertEquals(1, components.size());
            assertTrue(components.getFirst().containsAll(List.of("A", "B", "C")));
        }

        @Test
        @DisplayName("Multiple components in a DAG structure")
        void testMultipleComponents() {
            // SCC 1: A <-> B
            directed.addEdge("A", "B");
            directed.addEdge("B", "A");

            // Edge between SCCs
            directed.addEdge("B", "C");

            // SCC 2: C <-> D
            directed.addEdge("C", "D");
            directed.addEdge("D", "C");

            List<List<String>> components = directed.connectedComponents();

            assertEquals(2, components.size());
            assertTrue(components.getFirst().containsAll(List.of("A", "B")));
            assertTrue(components.getLast().containsAll(List.of("D", "C")));
        }
    }

    @Nested
    @DisplayName("Directed Graph Cycle")
    class DirectedGraphCycleTest {

        @Test
        @DisplayName("No cycle")
        void testNoCycle() {
            directed.addEdge("A", "B");
            directed.addEdge("A", "C");
            directed.addEdge("B", "D");
            directed.addEdge("C", "D");

            assertFalse(directed.hasCycle());
        }

        @Test
        @DisplayName("Simple cycle")
        void testSimpleCycle() {
            directed.addEdge("A", "B");
            directed.addEdge("B", "C");
            directed.addEdge("C", "A");

            assertTrue(directed.hasCycle(), "Simple 3-node cycle");
        }

        @Test
        @DisplayName("Cycle in disconnected components")
        void testDisconnectedCycle() {
            // Component 1
            directed.addEdge("A", "B");
            // Component 2
            directed.addEdge("C", "D", 1.0);
            directed.addEdge("D", "E", 2.0);
            directed.addEdge("E", "C", 3.0);

            assertTrue(directed.hasCycle(), "Graph is acyclic");
        }

        @Test
        @DisplayName("Self-loop")
        void testSelfLoop() {
            directed.addEdge("A", "A");

            assertTrue(directed.hasCycle());
        }
    }

    @Nested
    @DisplayName("Undirected Graph Cycle")
    class UndirectedGraphCycleTest {

        @Test
        @DisplayName("No cycle")
        void testNoCycle() {
            undirected.addEdge("A", "B");
            undirected.addEdge("A", "C");

            assertFalse(undirected.hasCycle());
        }

        @Test
        @DisplayName("Simple cycle")
        void testSimpleCycle() {
            undirected.addEdge("A", "B");
            undirected.addEdge("B", "C");
            undirected.addEdge("C", "A");

            assertTrue(undirected.hasCycle(), "Simple 3-node cycle");
        }

        @Test
        @DisplayName("Cycle in disconnected components")
        void testDisconnectedCycle() {
            // Component 1
            undirected.addEdge("A", "B");

            // Component 2
            undirected.addEdge("C", "D");
            undirected.addEdge("D", "E");
            undirected.addEdge("E", "C");

            assertTrue(undirected.hasCycle());
        }

        @Test
        @DisplayName("Self-loop")
        void testSelfLoop() {
            undirected.addEdge("C", "C");

            assertTrue(undirected.hasCycle());
        }
    }

    @Nested
    @DisplayName("Weighted Single Source Shortest Path (Dijkstra)")
    class WeightedSingleSourceShortestPathTests {

        @Test
        @DisplayName("Directed: Computes all reachable paths from sourceId")
        void testDirectedAllReachable() {
            directed.addEdge("A", "B", 1.5);
            directed.addEdge("A", "C", 2.2);
            directed.addEdge("B", "D", 3.6);
            directed.addEdge("B", "E", 4.0);

            AdjListGraph.SingleShortestPath<String> result = directed.dijkstraShortestPath("A", null);

            assertEquals(List.of("A", "C"), result.pathTo("C"));
            assertEquals(2.2, result.costTo("C"), 0.001);

            assertEquals(List.of("A", "B", "E"), result.pathTo("E"));
            assertEquals(5.5, result.costTo("E"), 0.001);

            assertEquals(List.of("A"), result.pathTo("A"));
            assertEquals(0.0, result.costTo("A"), 0.001);
        }

        @Test
        @DisplayName("Directed: Terminates early when targetId is reached")
        void testDirectedEarlyExit() {
            directed.addEdge("A", "B", 1.5);
            directed.addEdge("A", "C", 2.2);
            directed.addEdge("B", "D", 3.6);

            AdjListGraph.SingleShortestPath<String> result = directed.dijkstraShortestPath("A", "B");

            assertEquals(List.of("A", "B"), result.pathTo("B"));
            assertEquals(1.5, result.costTo("B"), 0.001);
            assertTrue(result.pathTo("D").isEmpty(), "D should not be finalized due to early exit");
        }

        @Test
        @DisplayName("Directed: Single vertex with no outgoing edges")
        void testDirectedNoNeighbors() {
            directed.addEdge("A", "B", 1.5);
            directed.addVertex("C");

            AdjListGraph.SingleShortestPath<String> result = directed.dijkstraShortestPath("C", null);

            assertEquals(List.of("C"), result.pathTo("C"));
            assertEquals(0.0, result.costTo("C"), 0.001);
            assertTrue(result.pathTo("B").isEmpty());
        }

        @Test
        @DisplayName("Undirected: Computes shortest path across two-way edges")
        void testUndirectedAllReachable() {
            undirected.addEdge("A", "B", 2.35);
            undirected.addEdge("A", "C", 1.8);
            undirected.addEdge("B", "D", 4.7);

            AdjListGraph.SingleShortestPath<String> result = undirected.dijkstraShortestPath("B", null);

            assertEquals(List.of("B", "A", "C"), result.pathTo("C"));
            assertEquals(4.15, result.costTo("C"), 0.001);

            assertEquals(List.of("B", "D"), result.pathTo("D"));
            assertEquals(4.7, result.costTo("D"), 0.001);
        }

        @Test
        @DisplayName("Undirected: Early exit skips downstream nodes")
        void testUndirectedEarlyExit() {
            undirected.addEdge("A", "B", 2.35);
            undirected.addEdge("A", "C", 1.8);
            undirected.addEdge("B", "E", 4.6);

            AdjListGraph.SingleShortestPath<String> result = undirected.dijkstraShortestPath("B", "A");

            assertEquals(List.of("B", "A"), result.pathTo("A"));
            assertTrue(result.pathTo("C").isEmpty(), "C should be skipped because A reached early exit first");
        }

        @Test
        @DisplayName("Undirected: Single vertex w/ no outgoing edges")
        void testUndirectedNoNeighbors() {
            undirected.addEdge("A", "B", 2.35);
            undirected.addVertex("C");

            AdjListGraph.SingleShortestPath<String> result = undirected.dijkstraShortestPath("C", null);

            assertEquals(List.of("C"), result.pathTo("C"));
            assertEquals(0.0, result.costTo("C"), 0.001);
            assertTrue(result.pathTo("B").isEmpty());
        }
    }

    @Nested
    @DisplayName("Unweighted Single Source Shortest Path: BFS vs Dijkstra")
    class UnweightedSingleSourceShortestPathTests {

        @BeforeEach
        void setupUnweighted() {
            directed.addEdge("A", "B");
            directed.addEdge("A", "C");
            directed.addEdge("B", "D");
            directed.addEdge("C", "D");
            directed.addEdge("D", "E");
            directed.addVertex("F");
        }

        @Test
        @DisplayName("Both algorithms match distance and path for reachable targets")
        void testFullTraversalParity() {
            AdjListGraph.SingleShortestPath<String> bfs = directed.bfsShortestPath("A", null);
            AdjListGraph.SingleShortestPath<String> dsp = directed.dijkstraShortestPath("A", null);

            assertEquals(List.of("A", "B", "D", "E"), bfs.pathTo("E"));
            assertEquals(3.0, bfs.costTo("E"), 0.001);

            assertEquals(List.of("A", "B", "D", "E"), dsp.pathTo("E"));
            assertEquals(3.0, dsp.costTo("E"), 0.001);
        }

        @Test
        @DisplayName("Both algorithms handle early exit gracefully")
        void testEarlyExitParity() {
            AdjListGraph.SingleShortestPath<String> bfs = directed.bfsShortestPath("A", "D");
            AdjListGraph.SingleShortestPath<String> dsp = directed.dijkstraShortestPath("A", "D");

            assertTrue(bfs.pathTo("E").isEmpty());
            assertTrue(dsp.pathTo("E").isEmpty());
        }

        @Test
        @DisplayName("Both algorithms report POSITIVE_INFINITY for disconnected vertices")
        void testUnreachableVertexParity() {
            AdjListGraph.SingleShortestPath<String> bfs = directed.bfsShortestPath("C", "F");
            AdjListGraph.SingleShortestPath<String> dsp = directed.dijkstraShortestPath("C", "F");

            assertTrue(bfs.pathTo("F").isEmpty());
            assertEquals(Double.POSITIVE_INFINITY, bfs.costTo("F"));

            assertTrue(dsp.pathTo("F").isEmpty());
            assertEquals(Double.POSITIVE_INFINITY, dsp.costTo("F"));
        }
    }

    @Nested
    @DisplayName("All Pairs Shortest Path (Floyd-Marshall)")
    class AllPairsShortestPathTest {
        @Test
        @DisplayName("Simple directed graph")
        void testSimpleDirected() {
            directed.addEdge("A", "B", 1.5);
            directed.addEdge("B", "C", 2.7);

            double[][] all = directed.allPairsShortestPath();

            assertEquals(0, all[0][0], 0.001);
            assertEquals(1.5, all[0][1], 0.001);
            assertEquals(4.2, all[0][2], 0.001);

            assertEquals(Double.POSITIVE_INFINITY, all[1][0], 0.001);
            assertEquals(0, all[1][1], 0.001);
            assertEquals(2.7, all[1][2], 0.001);

            assertEquals(Double.POSITIVE_INFINITY, all[2][0], 0.001);
            assertEquals(Double.POSITIVE_INFINITY, all[2][1], 0.001);
            assertEquals(0, all[2][2], 0.001);
        }

        @Test
        @DisplayName("Simple undirected graph")
        void testSimpleUndirected() {
            undirected.addEdge("A", "B", 1.5);
            undirected.addEdge("B", "C", 2.7);

            double[][] all = undirected.allPairsShortestPath();

            assertEquals(0, all[0][0], 0.001);
            assertEquals(1.5, all[0][1], 0.001);
            assertEquals(4.2, all[0][2], 0.001);

            assertEquals(1.5, all[1][0], 0.001);
            assertEquals(0, all[1][1], 0.001);
            assertEquals(2.7, all[1][2], 0.001);

            assertEquals(4.2, all[2][0], 0.001);
            assertEquals(2.7, all[2][1], 0.001);
            assertEquals(0, all[2][2], 0.001);
        }

        @Test
        @DisplayName("Multi-hop chain: A->B->C->D")
        void testMultiHopChain() {
            directed.addEdge("A", "B", 1.0);
            directed.addEdge("B", "C", 2.0);
            directed.addEdge("C", "D", 3.0);

            double[][] dist = directed.allPairsShortestPath();

            assertEquals(6.0, dist[directed.getId("A")][directed.getId("D")], 0.001, "Path A->D should sum all 3 hops (1+2+3)");
        }

        @Test
        @DisplayName("Intermediate path relaxes direct edge")
        void testIntermediateOverDirect() {
            // Direct A -> B = 10.0
            directed.addEdge("A", "B", 10.0);

            // Indirect A -> C -> B = 3.0 + 2.0 = 5.0
            directed.addEdge("A", "C", 3.0);
            directed.addEdge("C", "B", 2.0);

            double[][] all = directed.allPairsShortestPath();

            assertEquals(5.0, all[directed.getId("A")][directed.getId("B")], 0.001, "A -> C -> B is shorter than A -> B");
        }

        @Test
        @DisplayName("Unreachable pairs remain Double.POSITIVE_INFINITY")
        void testUnreachablePairs() {
            // Component 1
            directed.addEdge("A", "B", 4.0);
            // Component 2
            directed.addEdge("C", "D", 2.0);

            double[][] all = directed.allPairsShortestPath();

            assertEquals(Double.POSITIVE_INFINITY, all[directed.getId("A")][directed.getId("D")], "A & D are unreachable and thus remain infinity");
        }

        @Test
        @DisplayName("Self-distance (dist[i][i]) is always 0.0")
        void testSelfDistanceIsZero() {
            directed.addEdge("A", "B", 5.0);

            double[][] dist = directed.allPairsShortestPath();

            for (int i = 0; i < dist.length; i++) {
                assertEquals(0.0, dist[i][i], 0.001, "Distance to self must be zero");
            }
        }

        @Test
        @DisplayName("Handles negative edge weights correctly without cycles")
        void testNegativeEdgeWeights() {
            directed.addEdge("A", "B", 4.0);
            directed.addEdge("B", "C", -2.0);

            double[][] dist = directed.allPairsShortestPath();

            assertEquals(2.0, dist[directed.getId("A")][directed.getId("C")], 0.001, "Path A->C should account for negative weight (-2)");
        }

        @Test
        @DisplayName("Negative weight cycle should throw exception")
        void testNegativeWeightCycle() {
            // Cycle: A -> B (1) -> C (2) -> A (-6) = -3.0
            directed.addEdge("A", "B", 1.0);
            directed.addEdge("B", "C", 2.0);
            directed.addEdge("C", "A", -6.0);

            assertThrows(IllegalStateException.class, () -> directed.allPairsShortestPath(),
                    "Should throw exception on negative weight cycle");
        }
    }

    private static <T> void assertBefore(List<T> list, T first, T second) {
        int index1 = list.indexOf(first);
        int index2 = list.indexOf(second);

        if (index1 == -1 || index2 == -1 || index1 >= index2) {
            throw new AssertionError("Dependency violation: " + first + " should appear before " + second);
        }
    }

    @Nested
    @DisplayName("Topological Sort: DFS vs Kahn's BFS")
    class TopologicalSortTests {

        @Test
        @DisplayName("Directed graph only")
        void testDirectedGraphOnly() {
            undirected.addEdge("A", "B");
            undirected.addEdge("A", "C");
            undirected.addEdge("B", "D");

            assertTrue(undirected.kahnTopologicalSort().isEmpty(), "Kahn returns empty list on undirected graph");
            assertTrue(undirected.dfsTopologicalSort().isEmpty(), "DFS returns empty list on undirected graph");
        }

        @Test
        @DisplayName("No cycle")
        void testNoCycle() {
            directed.addEdge("A", "B");
            directed.addEdge("B", "C");
            directed.addEdge("C", "A");

            assertTrue(directed.kahnTopologicalSort().isEmpty(), "Kahn returns empty list on cyclic graph");
            assertTrue(directed.dfsTopologicalSort().isEmpty(), "DFS returns empty list on cyclic graph");
        }

        @Test
        @DisplayName("Vertex with no dependency precedes others in the order")
        void testDependencyPrecedence() {
            directed.addEdge("A", "B");
            directed.addEdge("A", "C");
            directed.addEdge("B", "C");
            directed.addEdge("C", "D");

            List<String> kahnOrder = directed.kahnTopologicalSort();

            assertBefore(kahnOrder, "A", "B");
            assertBefore(kahnOrder, "A", "C");
            assertBefore(kahnOrder, "B", "C");
            assertBefore(kahnOrder, "C", "D");

            List<String> dfsOrder = directed.dfsTopologicalSort();

            assertBefore(dfsOrder, "A", "B");
            assertBefore(dfsOrder, "A", "C");
            assertBefore(dfsOrder, "B", "C");
            assertBefore(dfsOrder, "C", "D");
        }

        @Test
        @DisplayName("Disconnected directed acyclic graph")
        void testDisconnectedDAG() {
            directed.addEdge("A", "B");
            directed.addEdge("C", "D");

            // BFS
            List<String> kahnOrder = directed.kahnTopologicalSort();

            assertEquals(4, kahnOrder.size());
            assertTrue(kahnOrder.containsAll(List.of("A", "B", "C", "D")), "Kahn returns all vertices from isolated components");

            // DFS
            List<String> dfsOrder = directed.dfsTopologicalSort();

            assertEquals(4, dfsOrder.size());
            assertTrue(dfsOrder.containsAll(List.of("A", "B", "C", "D")), "DFS returns all vertices from isolated components");
        }
    }

    @Nested
    @DisplayName("Kahn's Zero In-Degree Tests")
    class KahnInDegreeTests {

        @Test
        @DisplayName("Zero in-degree vertices are processed before others")
        void testZeroInDegreeProcessedFirst() {
            // A -> C, B -> C
            // In-degrees: A=0, B=0, C=2
            directed.addEdge("A", "C");
            directed.addEdge("B", "C");

            List<String> result = directed.kahnTopologicalSort();

            assertEquals(3, result.size());

            // C is processed after A, B
            assertBefore(result, "A", "C");
            assertBefore(result, "B", "C");
        }

        @Test
        @DisplayName("Vertices with dependencies are processed after incoming edges are resolved")
        void testInDegreeReduction() {
            // A -> C, B -> C, C -> D
            // In-degrees: A=0, B=0, C=2, D=1
            directed.addEdge("A", "C");
            directed.addEdge("B", "C");
            directed.addEdge("C", "D");

            List<String> result = directed.kahnTopologicalSort();

            assertEquals(4, result.size());

            // C depends on A & B, D depends on C. Thus, D is last.
            assertEquals("D", result.getLast());
        }

        @Test
        @DisplayName("In cyclic graph, no vertex has zero in-degree")
        void testCyclicGraphHasNoZeroInDegree() {
            // A -> B -> C -> A
            // In-degrees: A=1, B=1, C=1, D=1
            directed.addEdge("A", "B");
            directed.addEdge("B", "C");
            directed.addEdge("C", "A");

            assertTrue(directed.kahnTopologicalSort().isEmpty());
        }
    }

    @Nested
    @DisplayName("Minimum Spanning Tree: Kruskal vs Prim")
    class MinimumSpanningTreeTest {
        // Using set since vertices order differs by the algos
        Set<String> expectedVertices;
        int numVertices;

        MinimumSpanningTree<Double> kruskalMst;
        MinimumSpanningTree<Double> primMst;

        @BeforeEach
        void setupEdges () {
            undirected.addEdge("A", "B", 22.4);
            undirected.addEdge("C", "A", 25.0);
            undirected.addEdge("B", "C", 18.35);
            undirected.addEdge("D", "C", 13.6);

            expectedVertices = Set.of("A", "B", "C", "D");
            numVertices = expectedVertices.size();

            kruskalMst = undirected.kruskalMST();
            primMst = undirected.primMST();
        }

        private <E> void assertAcyclicMST(List<Edge<E>> edges, int numVertices, String algorithm) {
            DisjointSet dsu = new DisjointSet(numVertices);
            for (Edge edge : edges) {
                int u = edge.sourceId();
                int v = edge.targetId();

                assertFalse(dsu.connected(u, v), algorithm + " output contains a cycle!");
                dsu.union(u, v);
            }
        }

        @Test
        @DisplayName("Rule #1: Undirected graph only")
        void testUndirectedGraphOnly() {
            directed.addEdge("A", "B");
            directed.addEdge("B", "C");

            assertTrue(directed.kruskalMST().edges().isEmpty(), "Kruskal returns empty list for directed graph");
            assertTrue(directed.primMST().edges().isEmpty(), "Prim returns empty list for directed graph");
        }

        @Test
        @DisplayName("Rule #2: E = V - 1")
        void testEdgesEqualVMinus1() {
            assertEquals(numVertices - 1, kruskalMst.edges().size(), "Kruskal edges count should be V - 1");
            assertEquals(numVertices - 1, primMst.edges().size(), "Prim edges count should be V - 1");
        }

        @Test
        @DisplayName("Rule #3: No cycle")
        void testNoCycle() {
            assertAcyclicMST(kruskalMst.edges(), numVertices, "Kruskal contains no cycle");
            assertAcyclicMST(primMst.edges(), numVertices, "Prim contains no cycle");
        }

        @Test
        @DisplayName("Rule #4: All vertices are reachable")
        void testAllVerticesReachable() {
            Set<String> kruskalVisited = new HashSet<>();
            for (Edge edge : kruskalMst.edges()) {
                kruskalVisited.add(undirected.getVertex(edge.sourceId()));
                kruskalVisited.add(undirected.getVertex(edge.targetId()));
            }

            Set<String> primVisited = new HashSet<>();
            for (Edge edge : primMst.edges()) {
                primVisited.add(undirected.getVertex(edge.sourceId()));
                primVisited.add(undirected.getVertex(edge.targetId()));
            }

            assertEquals(expectedVertices, kruskalVisited, "Kruskal should connect all vertices");
            assertEquals(expectedVertices, primVisited, "Prim should connect all vertices");
        }

        @Test
        @DisplayName("MST total weight")
        void testTotalCost() {
            double expectedTotalWeight = 13.6 + 18.35 + 22.4; // 54.35
            assertEquals(expectedTotalWeight, kruskalMst.totalCost(), 0.001, "Kruskal total weight");
            assertEquals(expectedTotalWeight, primMst.totalCost(), 0.001, "Prim total weight");
        }
    }

    @Nested
    @DisplayName("Minimum Spanning Forest: Kruskal vs Prim")
    class MinimumSpanningForestTest {
        List<MinimumSpanningTree<Double>> kruskalMsf;
        List<MinimumSpanningTree<Double>> primMsf;

        @BeforeEach
        void setupEdges() {
            // Component 1 (A-B-C): min weight = 9.5 (C-A) + 12.7 (A-B) = 22.2
            undirected.addEdge("A", "B", 12.7);
            undirected.addEdge("C", "A", 9.5);

            // Component 2 (D-E): min weight = 16.8
            undirected.addEdge("D", "E", 16.8);

            kruskalMsf = undirected.kruskalMSF();
            primMsf = undirected.primMSF();
        }

        @Test
        @DisplayName("Both algorithms return the exact number of components")
        void testComponentCountParity() {
            assertEquals(2, kruskalMsf.size(), "Kruskal finds 2 components");
            assertEquals(2, primMsf.size(), "Prim finds 2 components");
        }

        @Test
        @DisplayName("Both algorithms compute identical total weights across all spanning trees")
        void testTotalForestWeightParity() {
            double kruskalTotal = kruskalMsf.stream().mapToDouble(MinimumSpanningTree::totalCost).sum();
            double primTotal = primMsf.stream().mapToDouble(MinimumSpanningTree::totalCost).sum();

            assertEquals(39.0, kruskalTotal, 0.001, "Kruskal total forest weight: (22.2 + 16.8) = " +  kruskalTotal);
            assertEquals(39.0, primTotal, 0.001, "Prim total forest weight: (22.2 + 16.8) =  " + primTotal);
            assertEquals(kruskalTotal, primTotal, 0.001, "Prim total forest weight must equal Kruskal");
        }

        @Test
        @DisplayName("Both algorithms capture expected component weights independently of list order")
        void testIndividualComponentWeights() {
            List<Double> kruskalWeights = kruskalMsf.stream()
                    .map(MinimumSpanningTree::totalCost)
                    .sorted()
                    .toList();

            List<Double> primWeights = primMsf.stream()
                    .map(MinimumSpanningTree::totalCost)
                    .sorted()
                    .toList();

            List<Double> expectedWeights = List.of(16.8, 22.2);

            assertEquals(expectedWeights, kruskalWeights, "Kruskal component weights should be [16.8, 22.2]");
            assertEquals(expectedWeights, primWeights, "Prim component weights should be [16.8, 22.2]");
        }
    }

    @Nested
    @DisplayName("Bipartite Graph (2-Coloring)")
    class BipartiteGraphTest {

        @Test
        @DisplayName("Single edge (2 vertices) is always bipartite")
        void testSingleEdge() {
            undirected.addEdge("A", "B");

            assertTrue(undirected.isBipartiteBFS());
            assertTrue(undirected.isBipartiteDFS());
        }

        @Test
        @DisplayName("Acyclic tree graphs are ALWAYS bipartite")
        void testAcyclicTree() {
            // Line graph: A - B - C - D - E
            undirected.addEdge("A", "B");
            undirected.addEdge("B", "C");
            undirected.addEdge("C", "D");
            undirected.addEdge("D", "E");

            assertTrue(undirected.isBipartiteBFS());
            assertTrue(undirected.isBipartiteDFS());
        }

        @Test
        @DisplayName("Triangle graph (3-cycle) is the smallest odd cycle")
        void testTriangleOddCycle() {
            // A - B - C - A
            undirected.addEdge("A", "B");
            undirected.addEdge("B", "C");
            undirected.addEdge("C", "A");

            assertFalse(undirected.isBipartiteBFS(), "Odd cycle graph is not bipartite");
            assertFalse(undirected.isBipartiteDFS(), "Odd cycle graph is not bipartite");
        }

        @Test
        @DisplayName("Disconnected Graph: All components must be 2-colorable")
        void testDisconnectedGraphWithOneOddComponent() {
            // Component 1: Valid 4-cycle (A-B-C-D)
            undirected.addEdge("A", "B");
            undirected.addEdge("B", "C");
            undirected.addEdge("C", "D");
            undirected.addEdge("D", "A");

            assertTrue(undirected.isBipartiteBFS(), "4-cycle component is bipartite");
            assertTrue(undirected.isBipartiteDFS());

            // Component 2: Invalid 3-cycle (X-Y-Z)
            undirected.addEdge("X", "Y");
            undirected.addEdge("Y", "Z");
            undirected.addEdge("Z", "X");

            assertFalse(undirected.isBipartiteBFS(), "One odd component ruins overall graph bipartiteness");
            assertFalse(undirected.isBipartiteDFS());
        }

        @Test
        @DisplayName("Self-loop (A -> A) is an odd cycle of length 1")
        void testSelfLoopIsNotBipartite() {
            undirected.addEdge("A", "A");

            assertFalse(undirected.isBipartiteBFS());
            assertFalse(undirected.isBipartiteDFS());
        }

        @Test
        @DisplayName("Directed graph should not be bipartite")
        void testDirectedGraphGuard() {
            directed.addEdge("A", "B");
            directed.addEdge("B", "C");

            assertFalse(directed.isBipartiteBFS());
            assertFalse(directed.isBipartiteDFS());
        }
    }

    @Test
    @DisplayName("Routes Matrix")
    void testRoutesMatrix() {
        String[] poi = {"Depot", "I", "A", "S", "W", "R", "B", "J", "L", "Destination"};
        double[][] distances = {
                {0,	7.11, 8.58, 7.07, 13.11, 14.95, 15.81, 13.10, 11.61, 13.57},
                {7.11, 0, 1.58, 7.61, 12.35, 13.52, 13.24, 11.76, 8.66, 11.49},
                {8.58, 1.58, 0, 8.96, 13.28, 14.28, 13.75, 12.60, 9.29, 12.18},
                {7.07, 7.61, 8.96, 0, 6.06, 7.87, 8.88, 6.03, 5.26, 6.61},
                {13.11, 12.35, 13.28, 6.06, 0, 2.01, 4.00, 1.08, 4.52, 2.39},
                {14.95, 13.52, 14.28, 7.87, 2.01, 0, 2.41, 1.87, 5.05, 2.17},
                {15.81, 13.24, 13.75, 8.88, 4.00, 2.41, 0, 3.24, 4.62, 2.28},
                {13.10, 11.76, 12.60, 6.03, 1.08, 1.87, 3.24, 0, 3.59, 1.34},
                {11.61, 8.66, 9.29, 5.26, 4.52, 5.05, 4.62, 3.59, 0, 2.91},
                {13.57, 11.49, 12.18, 6.61, 2.39, 2.17, 2.28, 1.34, 2.91, 0}
        };

        for (int i = 0; i < poi.length; i++) {
            for (int j = 0; j < poi.length; j++) {
                directed.addEdge(poi[i], poi[j], distances[i][j]);
            }
        }

        for (int i = 0; i < poi.length; i++) {
            IO.print(poi[i] + ": ");
            for (int j = 0; j < poi.length; j++) {
                IO.print(distances[i][j]);
                if (j != poi.length - 1) {
                    IO.print(" - ");
                }
            }
            IO.println();
        }

        List<AdjListGraph.SingleShortestPath<String>> asp = new ArrayList<>();
        for (int i = 0; i < poi.length; i++) {
            AdjListGraph.SingleShortestPath<String> sssp = directed.dijkstraShortestPath(poi[i], null);
            asp.add(sssp);
        }

        IO.print("\nPath from Depot to Destination: ");
        IO.println(asp.get(0).pathTo("Destination"));
    }
}
