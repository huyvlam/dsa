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

    private void edgesDirected() {
        directed.addEdge("A", "B", 1.0);
        directed.addEdge("A", "C", 2.0);
        directed.addEdge("B", "D", 3.0);
        directed.addEdge("B", "E", 4.0);
    }

    private void edgesUndirected() {
        undirected.addEdge("A", "B", 1.0);
        undirected.addEdge("A", "C", 2.8);
        undirected.addEdge("B", "D", 2.25);
        undirected.addEdge("B", "E", 4.4);
    }

    @Test
    @DisplayName("Should add a vertex and edge to the graph")
    void testAddVertexAndEdge() {
        assertEquals(undirected.addVertex("A"), undirected.getId("A"));
        edgesUndirected();
        assertNotEquals(-1, undirected.getId("B"));

        assertEquals(directed.addVertex("A"), directed.getId("A"));
        edgesDirected();
        assertNotEquals(-1, directed.getId("B"));
    }

    @Test
    @DisplayName("Should return all neighbors of a vertex")
    void testGetNeighbors() {
        edgesDirected();
        assertEquals(2, directed.getNeighbors(directed.getId("A")).size());
        assertEquals(2, directed.getNeighbors(directed.getId("B")).size());
        assertEquals(0, directed.getNeighbors(directed.getId("C")).size(), "In a directed graph, C is a neighbor of A but NOT vice versa");
        assertEquals(0, directed.getNeighbors(directed.getId("D")).size());
        assertEquals(0, directed.getNeighbors(directed.getId("E")).size());

        edgesUndirected();
        assertEquals(2, undirected.getNeighbors(undirected.getId("A")).size());
        assertEquals(3, undirected.getNeighbors(undirected.getId("B")).size());
        assertEquals(1, undirected.getNeighbors(undirected.getId("C")).size(), "In an undirected graph, C is a neighbor of A and vice versa");
        assertEquals(1, undirected.getNeighbors(undirected.getId("D")).size());
        assertEquals(1, undirected.getNeighbors(undirected.getId("E")).size());
    }

    @Test
    @DisplayName("Should traverse in BFS and return all vertices found")
    void testBfs() {
        edgesDirected();
        assertEquals(Arrays.asList("A","B","C","D","E"), directed.bfs("A"));

        edgesUndirected();
        assertEquals(Arrays.asList("A","B","C","D","E"), undirected.bfs("A"));
    }

    @Test
    @DisplayName("Should traverse in DFS and return all vertices found")
    void testDfs() {
        edgesDirected();
        assertEquals(Arrays.asList("A","B","D","E","C"), directed.dfs("A"));

        edgesUndirected();
        assertEquals(Arrays.asList("A","B","D","E","C"), undirected.dfs("A"));
    }

    @Test
    @DisplayName("Should return empty list for non-existent vertex")
    void testEdgeCases() {
        directed.addVertex("Iso");
        assertEquals(Collections.emptyList(), directed.bfs("Unknown"), "Non-existent vertex return empty list");
        assertEquals(Collections.emptyList(), directed.dfs("Unknown"));
        assertEquals(List.of("Iso"), directed.bfs("Iso"), "The list contains only one vertex w/o neighbor");
        assertEquals(List.of("Iso"), directed.dfs("Iso"));

        undirected.addVertex("Iso");
        assertEquals(Collections.emptyList(), undirected.bfs("Unknown"), "Non-existent vertex return empty list");
        assertEquals(Collections.emptyList(), undirected.dfs("Unknown"));
        assertEquals(List.of("Iso"), undirected.bfs("Iso"), "The list contains only one vertex w/o neighbor");
        assertEquals(List.of("Iso"), undirected.dfs("Iso"));
    }

    @Test
    @DisplayName("Detect cycle in an undirected graph")
    void testCycleUndirected() {
        edgesUndirected();
        assertFalse(undirected.hasCycle(), "A-B-D and A-C are separate islands and disconnected");

        undirected.addEdge("C", "D");
        assertTrue(undirected.hasCycle(), "Connecting C-D forms a cycle A-B-D-C-A");
    }

    @Test
    @DisplayName("Detect cycle in a directed graph")
    void testCycleDirected() {
        edgesDirected();
        assertFalse(directed.hasCycle(), "A-B-D and A-C are separate islands and disconnected");

        directed.addEdge("C", "D");
        assertFalse(directed.hasCycle(), "Connecting C-D does not form cycle since C is not directed to A");

        directed.addEdge("D", "A");
        assertTrue(directed.hasCycle(), "Directing D to A forms a cycle");
    }

    private static double getTotalDistance(List<String> path, ShortestPath<String> sPath) {
        double totalDist = 0;
        for (String vert : path) {
            totalDist += sPath.getDistanceTo(vert);
        }
        return totalDist;
    }

    @Test
    @DisplayName("Should compute the shortest path directed from a source vertex")
    void testDijkstraSPDirected() {
        edgesDirected();
        ShortestPath<String> spDirected = directed.dijkstraSP("A");

        List<String> pathE = spDirected.getPathTo("E");
        assertEquals(Arrays.asList("A", "B", "E"), pathE);
        assertEquals(6, getTotalDistance(pathE, spDirected));

        List<String> pathD = spDirected.getPathTo("D");
        assertEquals(Arrays.asList("A", "B", "D"), pathD);
        assertEquals(5, getTotalDistance(pathD, spDirected));

        List<String> pathC = spDirected.getPathTo("C");
        assertEquals(Arrays.asList("A", "C"), pathC);
        assertEquals(2, getTotalDistance(pathC, spDirected));

        List<String> pathA = spDirected.getPathTo("A");
        assertEquals(List.of("A"), pathA);
        assertEquals(0, getTotalDistance(pathA, spDirected));
    }


    @Test
    @DisplayName("Should compute the shortest path undirected from a source vertex")
    void testDijkstraSPUndirected() {
        edgesUndirected();
        ShortestPath<String> spUndirected = undirected.dijkstraSP("A");

        List<String> pathC = spUndirected.getPathTo("C");
        assertEquals(Arrays.asList("A", "C"), pathC);
        assertEquals(2.8, getTotalDistance(pathC, spUndirected));

        List<String> pathD = spUndirected.getPathTo("D");
        assertEquals(Arrays.asList("A", "B", "D"), pathD);
        assertEquals(4.25, getTotalDistance(pathD, spUndirected));

        List<String> pathE = spUndirected.getPathTo("E");
        assertEquals(Arrays.asList("A", "B", "E"), pathE);
        assertEquals(6.4, getTotalDistance(pathE, spUndirected));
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
