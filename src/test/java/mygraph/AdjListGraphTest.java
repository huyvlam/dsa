package mygraph;

import mydisjoint.DisjointSet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class AdjListGraphTest {
    AdjListGraph<String> directed;
    AdjListGraph<String> undirected;

    @BeforeEach
    void setUp() {
        directed = new AdjListGraph<>(true);
        undirected = new AdjListGraph<>(false);
    }

    @Test
    @DisplayName("Should return all neighbors of a vertex")
    void testGetNeighbors() {
        // Neighbors directed
        directed.addEdge("A", "B", 1.0);
        directed.addEdge("A", "C", 2.0);

        assertEquals(2, directed.getNeighbors(directed.getId("A")).size());
        assertEquals(0, directed.getNeighbors(directed.getId("B")).size(), "B has no neighbor in directed graph");
        assertEquals(0, directed.getNeighbors(directed.getId("C")).size(), "C has no neighbor in directed graph");

        // Neighbors undirected
        undirected.addEdge("A", "B", 1.0);
        undirected.addEdge("A", "C", 2.0);

        assertEquals(2, undirected.getNeighbors(undirected.getId("A")).size());
        assertEquals(1, undirected.getNeighbors(undirected.getId("B")).size());
        assertEquals(1, undirected.getNeighbors(undirected.getId("C")).size());
    }

    @Test
    @DisplayName("Should BFS and capture all vertices visited")
    void testBFS() {
        // Invalid or non-existent vertex
        assertTrue(directed.bfs("A").isEmpty(), "Non-existent vertex in directed graph");
        assertTrue(undirected.bfs("B").isEmpty(), "Non-existent vertex in undirected graph");

        // Isolated vertex w/ no outgoing edges
        directed.addVertex("A");
        assertEquals(List.of("A"), directed.bfs("A"), "Isolated vertex w/ no outgoing edge in directed graph");

        undirected.addVertex("A");
        assertEquals(List.of("A"), undirected.bfs("A"), "Isolated vertex w/ no outgoing edge in undirected graph");

        // Standard traversal
        directed.addEdge("A", "B", 1.0);
        directed.addEdge("A", "C", 2.0);
        directed.addEdge("B", "D", 3.0);

        assertEquals(List.of("A","B","C","D"), directed.bfs("A"));
        assertEquals(List.of("B", "D"), directed.bfs("B"));

        undirected.addEdge("A", "B", 1.0);
        undirected.addEdge("A", "C", 2.8);
        undirected.addEdge("B", "D", 2.25);

        assertEquals(List.of("D","B","A","C"), undirected.bfs("D"), "Vertex D connects to B, A, C in undirected graph");
        assertEquals(List.of("C", "A", "B", "D"), undirected.bfs("C"), "Vertex C connects to A, B, D in undirected graph");

        // Disconnected components
        directed.addEdge("F", "E", 4.0);
        List<String> directedDis = directed.bfs("F");

        assertEquals(List.of("F", "E"), directedDis);
        assertFalse(directedDis.contains("A"), "Disconnected components in directed graph");

        undirected.addEdge("F", "E", 4.4);
        List<String> undirectedDis = undirected.bfs("E");

        assertEquals(List.of("E","F"), undirectedDis);
        assertFalse(undirectedDis.contains("A"), "Disconnected components in undirected graph");

        // Cyclic graph
        directed.addEdge("D", "A", 3.2);
        assertEquals(List.of("A", "B", "C", "D"), directed.bfs("A"), "Cyclic directed graph should not loop infinitely");

        undirected.addEdge("D", "A");
        assertEquals(List.of("A", "B", "C", "D"), undirected.bfs("A"), "Cyclic undirected graph should not loop infinitely");
    }

    @Test
    @DisplayName("Should DFS and capture all vertices visited")
    void testDFS() {
        // Vertex does not exist
        assertEquals(Collections.emptyList(), directed.dfs("A"), "DFS returns empty list for non-existing vertex");

        // Directed graph
        directed.addEdge("A", "B", 1.0);
        directed.addEdge("A", "C", 2.0);
        directed.addEdge("B", "D", 3.0);
        directed.addEdge("B", "E", 4.0);

        assertEquals(List.of("A","B","D","E","C"), directed.dfs("A"), "Vertex A connects to B, D, E, C");
        assertEquals(List.of("B","D","E"), directed.dfs("B"), "Vertex B connects to D, E only");
        assertEquals(1, directed.dfs("C").size(), "Vertex C has no outgoing edge in directed graph");

        // Undirected graph
        undirected.addEdge("A", "B", 1.0);
        undirected.addEdge("A", "C", 2.8);
        undirected.addEdge("B", "D", 2.25);
        undirected.addEdge("B", "E", 4.4);

        assertEquals(List.of("D", "B", "A", "C", "E"), undirected.dfs("D"));
        assertEquals(List.of("C","A", "B", "D", "E"), undirected.dfs("C"));
    }

    @Test
    @DisplayName("Should detect cycle in a graph")
    void testGraphCycle() {
        // Directed cyclic graph
        directed.addEdge("A", "B", 1.0);
        directed.addEdge("A", "C", 2.0);
        directed.addEdge("B", "D", 3.0);
        directed.addEdge("B", "E", 4.0);

        assertFalse(directed.hasCycle(), "No cycle here");

        directed.addEdge("D", "C", 2.4);

        assertFalse(directed.hasCycle(), "Connecting D-C does not form cycle in directed graph");

        directed.addEdge("D", "A");

        assertTrue(directed.hasCycle(), "Connecting D-A forms a loop in the graph A-B-D-A");

        // Undirected cyclic graph
        undirected.addEdge("A", "B", 1.0);
        undirected.addEdge("A", "C", 2.8);
        undirected.addEdge("B", "D", 2.25);
        undirected.addEdge("B", "E", 4.4);

        assertFalse(undirected.hasCycle(), "No cycle here");

        undirected.addEdge("D", "C");

        assertTrue(undirected.hasCycle(), "Connecting D-C forms a loop in the graph A-B-D-C-A");
    }

    @Test
    @DisplayName("Should compute the shortest path in weighted graph from a single source vertex")
    void testShortestPathWeighted() {
        // Directed graph setup
        directed.addEdge("A", "B", 1.5);
        directed.addEdge("A", "C", 2.2);
        directed.addEdge("B", "D", 3.6);
        directed.addEdge("B", "E", 4.0);

        // Directed: all reachable vertices
        ShortestPath<String> allDirected = directed.dijkstraShortestPath("A", null);

        List<String> path2C = allDirected.getPathTo("C");
        assertEquals(Arrays.asList("A", "C"), path2C);
        assertEquals(2.2, allDirected.getDistanceTo("C"));

        List<String> path2E = allDirected.getPathTo("E");
        assertEquals(List.of("A", "B", "E"), path2E);
        assertEquals(5.5, allDirected.getDistanceTo("E"));

        List<String> path2A = allDirected.getPathTo("A");
        assertEquals(List.of("A"), path2A, "Path from A to A has one vertex");
        assertEquals(0, allDirected.getDistanceTo("A"));

        // Directed: early exit w/ target vertex
        ShortestPath<String> earlyDirected = directed.dijkstraShortestPath("A", "B");

        List<String> early2B = earlyDirected.getPathTo("B");
        assertEquals(List.of("A", "B"), early2B);
        assertEquals(1.5, earlyDirected.getDistanceTo("B"));

        List<String> early2D = earlyDirected.getPathTo("D");
        assertEquals(0, early2D.size(), "Dijkstra exit before visiting D");

        // Directed: vertex with no neighbor
        ShortestPath<String> noNeighbor = directed.dijkstraShortestPath("C", null);

        List<String> noNeighbor2C = noNeighbor.getPathTo("C");
        assertEquals(List.of("C"), noNeighbor2C, "C is the only reachable vertex in this shortest path");
        assertEquals(0, noNeighbor.getDistanceTo("C"));

        List<String> noNeighbor2E = noNeighbor.getPathTo("E");
        assertEquals(0, noNeighbor2E.size(), "E cannot be reached from C");

        // Undirected graph setup
        undirected.addEdge("A", "B", 2.35);
        undirected.addEdge("A", "C", 1.8);
        undirected.addEdge("B", "D", 4.7);
        undirected.addEdge("B", "E", 4.6);

        // Undirected: all reachable vertices
        ShortestPath<String> allUndirected = undirected.dijkstraShortestPath("B", null);

        List<String> allUndirected2C = allUndirected.getPathTo("C");
        assertEquals(List.of("B", "A", "C"), allUndirected2C);
        assertEquals(4.15, allUndirected.getDistanceTo("C"), 0.001);

        List<String> allUndirected2D = allUndirected.getPathTo("D");
        assertEquals(List.of("B", "D"), allUndirected2D);
        assertEquals(4.7, allUndirected.getDistanceTo("D"), 0.001);

        // Undirected: early exit w/ end vertex
        ShortestPath<String> earlyUndirected = undirected.dijkstraShortestPath("B", "A");

        List<String> earlyUndirected2C = earlyUndirected.getPathTo("C");
        assertEquals(0, earlyUndirected2C.size());

        List<String> earlyUndirected2E = earlyUndirected.getPathTo("E");
        assertEquals(List.of("B", "E"), earlyUndirected2E);
        assertEquals(4.6, earlyUndirected.getDistanceTo("E"), 0.001);
    }

    @Test
    @DisplayName("Should compute the shortest path in unweighted graph from a single source vertex")
    void testShortestPathUnweighted() {
        directed.addEdge("A", "C");
        directed.addEdge("B", "C");
        directed.addEdge("C", "E");
        directed.addEdge("B", "D");

        // BFS all reachable vertices
        ShortestPath<String> bfsAll = directed.bfsShortestPath("B", null);

        List<String> bfs2E = bfsAll.getPathTo("E");
        assertEquals(List.of("B", "C", "E"), bfs2E);

        List<String> bfs2D = bfsAll.getPathTo("D");
        assertEquals(List.of("B", "D"), bfs2D);

        // Dijkstra all reachable vertices
        ShortestPath<String> dspAll = directed.dijkstraShortestPath("B", null);

        List<String> dsp2E = dspAll.getPathTo("E");
        assertEquals(List.of("B", "C", "E"), dsp2E);

        List<String> dsp2D = dspAll.getPathTo("D");
        assertEquals(List.of("B", "D"), dsp2D);

        // BFS early exit w/ end vertex
        ShortestPath<String> bfsEarly = directed.bfsShortestPath("B", "C");

        List<String> bfsEarly2E = bfsEarly.getPathTo("E");
        assertEquals(0, bfsEarly2E.size());

        List<String> bfsEarly2C = bfsEarly.getPathTo("C");
        assertEquals(List.of("B", "C"), bfsEarly2C);

        // Dijkstra early exit w/ end vertex
        ShortestPath<String> dspEarly = directed.dijkstraShortestPath("B", "C");

        List<String> dspEarly2E = dspEarly.getPathTo("E");
        assertEquals(0, dspEarly2E.size());

        List<String> dspEarly2C = dspEarly.getPathTo("C");
        assertEquals(List.of("B", "C"), dspEarly2C);
    }

    private static <T> void assertBefore(List<T> list, T first, T second) {
        int index1 = list.indexOf(first);
        int index2 = list.indexOf(second);

        if (index1 == -1 || index2 == -1 || index1 >= index2) {
            throw new AssertionError("Dependency violation: " + first + " should appear before " + second);
        }
    }

    @Test
    @DisplayName("Should return topological order for a standard directed acyclic graph")
    void testStandardDAG() {
        directed.addEdge("A", "B", 1.0);
        directed.addEdge("A", "C", 1.0);
        directed.addEdge("B", "D", 1.0);
        directed.addEdge("B", "E", 1.0);

        // BFS
        List<String> bfsTopo = directed.kahnTopologicalSort();
        IO.println("BFS topological order for standard DAG: " + bfsTopo);

        assertBefore(bfsTopo, "A", "B");
        assertBefore(bfsTopo, "A", "C");
        assertBefore(bfsTopo, "B", "D");
        assertBefore(bfsTopo, "B", "E");

        // DFS
        List<String> dfsTopo = directed.dfsTopologicalSort();
        IO.println("DFS topological order for standard DAG: " + dfsTopo);

        assertBefore(dfsTopo, "A", "B");
        assertBefore(dfsTopo, "A", "C");
        assertBefore(dfsTopo, "B", "D");
        assertBefore(dfsTopo, "B", "E");

        assertThrows(AssertionError.class, () -> assertBefore(dfsTopo, "C", "A"));
        assertEquals(bfsTopo.size(), dfsTopo.size());
    }

    @Test
    @DisplayName("Should return topological order for a disconnected directed acyclic graph")
    void testDisconnectedDAG() {
        directed.addEdge("A", "B", 1.0);
        directed.addEdge("C", "D", 1.0);

        // BFS
        List<String> bfsTopo = directed.kahnTopologicalSort();
        IO.println("BFS topological order for disconnected DAG: " + bfsTopo);

        assertBefore(bfsTopo, "A", "B");
        assertBefore(bfsTopo, "C", "D");

        // DFS
        List<String> dfsTopo = directed.dfsTopologicalSort();
        IO.println("DFS topological order for disconnected DAG: " + dfsTopo);

        assertBefore(dfsTopo, "A", "B");
        assertBefore(dfsTopo, "C", "D");
    }

    @Test
    @DisplayName("Should return empty list for cyclic graph")
    void testCyclicGraph() {
        directed.addEdge("A", "B", 1.0);
        directed.addEdge("C", "A", 1.0);
        directed.addEdge("B", "C", 1.0);

        // BFS
        List<String> bfsTopo = directed.kahnTopologicalSort();
        IO.println("BFS topological order for cyclic graph: " + bfsTopo);
        assert bfsTopo.isEmpty() : "BFS returns empty list for cyclic graph";

        // DFS
        List<String> dfsTopo = directed.dfsTopologicalSort();
        IO.println("DFS topological order for cyclic graph: " + dfsTopo);
        assert dfsTopo.isEmpty() : "DFS returns empty list for cyclic graph";
    }

    @Test
    @DisplayName("Should return empty list for undirected graph")
    void testUndirectedGraph() {
        undirected.addEdge("A", "B", 1.0);

        // BFS
        List<String> bfsTopo = undirected.kahnTopologicalSort();
        IO.println("BFS topological order for undirected graph: " + bfsTopo);
        assert bfsTopo.isEmpty() : "BFS returns empty list for undirected graph";

        // DFS
        List<String> dfsTopo = undirected.dfsTopologicalSort();
        IO.println("Topological order for undirected graph: " + dfsTopo);
        assert dfsTopo.isEmpty() : "DFS returns empty list for undirected graph";
    }

    @Test
    @DisplayName("Both Kruskal and Prim method should return a subgraph connecting all vertices w/ minimum weight")
    void testMinimumSpanningTree() {
        // Rule #1: Only undirected graph
        directed.addEdge("A", "B", 1.0);
        directed.addEdge("B", "C", 1.0);

        assertTrue(directed.kruskalMST().getEdges().isEmpty(), "Kruskal returns empty list for directed graph");
        assertTrue(directed.primMST().getEdges().isEmpty(), "Prim returns empty list for directed graph");

        // Setup Undirected Graph
        undirected.addEdge("A", "B", 22.4);
        undirected.addEdge("C", "A", 25.0);
        undirected.addEdge("B", "C", 18.35);
        undirected.addEdge("D", "C", 13.6);

        // Using set since vertices order differs by either method
        Set<String> expectedVertices = Set.of("A", "B", "C", "D");
        int numVertices = expectedVertices.size();

        MinimumSpanningTree<String> kruskalMst = undirected.kruskalMST();
        MinimumSpanningTree<String> primMst = undirected.primMST();

        // Rule #2: Edges = V - 1
        assertEquals(numVertices - 1, kruskalMst.getEdges().size(), "Kruskal edges count should be V - 1");
        assertEquals(numVertices - 1, primMst.getEdges().size(), "Prim edges count should be V - 1");

        // Rule #3: Verify acyclic nature via Union-Find
        assertAcyclicMST(kruskalMst.getEdges(), numVertices, "Kruskal");
        assertAcyclicMST(primMst.getEdges(), numVertices, "Prim");

        // Rule #4: Every vertex can be reached (Collect unique vertices into a Set)
        Set<String> kruskalVisited = new HashSet<>();
        for (Edge e : kruskalMst.getEdges()) {
            kruskalVisited.add(undirected.getVertex(e.getSourceId()));
            kruskalVisited.add(undirected.getVertex(e.getTargetId()));
        }

        Set<String> primVisited = new HashSet<>();
        for (Edge e : primMst.getEdges()) {
            primVisited.add(undirected.getVertex(e.getSourceId()));
            primVisited.add(undirected.getVertex(e.getTargetId()));
        }

        assertEquals(expectedVertices, kruskalVisited, "Kruskal should connect all vertices");
        assertEquals(expectedVertices, primVisited, "Prim should connect all vertices");

        // Total weight verification
        double expectedTotalWeight = 13.6 + 18.35 + 22.4; // 54.35
        assertEquals(expectedTotalWeight, kruskalMst.getTotalWeight(), 0.001, "Kruskal total weight");
        assertEquals(expectedTotalWeight, primMst.getTotalWeight(), 0.001, "Prim total weight");
    }

    private void assertAcyclicMST(List<Edge> edges, int numVertices, String algorithm) {
        DisjointSet dsu = new DisjointSet(numVertices);
        for (Edge edge : edges) {
            int u = edge.getSourceId();
            int v = edge.getTargetId();

            assertFalse(dsu.connected(u, v), algorithm + " output contains a cycle!");
            dsu.union(u, v);
        }
    }

    @Test
    @DisplayName("Both Prim and Kruskal should return minimum spanning forest for graphs with disconnected components")
    void testMinimumSpanningForest() {
        undirected.addEdge("A", "B", 12);
        undirected.addEdge("C", "A", 9);
        undirected.addEdge("D", "E", 16);

        List<MinimumSpanningTree<String>> kruskalMsf = undirected.kruskalMSF();
        List<MinimumSpanningTree<String>> primMsf = undirected.primMSF();

        assertEquals(2, kruskalMsf.size(), "Kruskal returns 2 components");
        assertEquals(2, primMsf.size(), "Prim returns 2 components");

        assertEquals(21, kruskalMsf.getFirst().getTotalWeight());
        assertEquals(16, kruskalMsf.getLast().getTotalWeight());

        assertEquals(21, primMsf.getFirst().getTotalWeight());
        assertEquals(16, primMsf.getLast().getTotalWeight());
    }
}
