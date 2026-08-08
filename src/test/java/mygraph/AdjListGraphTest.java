package mygraph;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AdjListGraphTest {
    AdjListGraph<String> directed;
    AdjListGraph<String> undirected;

    @BeforeEach
    void setUp() {
        directed = new AdjListGraph<>(true);
        undirected = new AdjListGraph<>(false);
    }

    private void addEdgeDirected() {
        directed.addEdge("A", "B", 1.0);
        directed.addEdge("A", "C", 2.0);
        directed.addEdge("B", "D", 3.0);
        directed.addEdge("B", "E", 4.0);
    }

    private void addEdgeUndirected() {
        undirected.addEdge("A", "B");
        undirected.addEdge("A", "C");
        undirected.addEdge("B", "D");
        undirected.addEdge("B", "E");
    }

    @Test
    @DisplayName("Should add a vertex and edge to the graph")
    void testAddVertexAndEdge() {
        assertEquals(undirected.addVertex("A"), undirected.getId("A"));
        addEdgeUndirected();
        assertNotEquals(-1, undirected.getId("B"));

        assertEquals(directed.addVertex("A"), directed.getId("A"));
        addEdgeDirected();
        assertNotEquals(-1, directed.getId("B"));
    }

    @Test
    @DisplayName("Should return all neighbors of a vertex")
    void testGetNeighbors() {
        addEdgeDirected();
        assertEquals(2, directed.getNeighbors(directed.getId("A")).size());
        assertEquals(2, directed.getNeighbors(directed.getId("B")).size());
        assertEquals(0, directed.getNeighbors(directed.getId("C")).size(), "In a directed graph, C is a neighbor of A but NOT vice versa");
        assertEquals(0, directed.getNeighbors(directed.getId("D")).size());
        assertEquals(0, directed.getNeighbors(directed.getId("E")).size());

        addEdgeUndirected();
        assertEquals(2, undirected.getNeighbors(undirected.getId("A")).size());
        assertEquals(3, undirected.getNeighbors(undirected.getId("B")).size());
        assertEquals(1, undirected.getNeighbors(undirected.getId("C")).size(), "In an undirected graph, C is a neighbor of A and vice versa");
        assertEquals(1, undirected.getNeighbors(undirected.getId("D")).size());
        assertEquals(1, undirected.getNeighbors(undirected.getId("E")).size());
    }

    @Test
    @DisplayName("Should traverse in BFS and return all vertices found")
    void testBfsVertices() {
        addEdgeDirected();
        assertEquals(Arrays.asList("A","B","C","D","E"), directed.bfsVertices("A"));

        addEdgeUndirected();
        assertEquals(Arrays.asList("A","B","C","D","E"), undirected.bfsVertices("A"));
    }

    @Test
    @DisplayName("Should traverse in DFS and return all vertices found")
    void testDfsVertices() {
        addEdgeDirected();
        assertEquals(Arrays.asList("A","B","D","E","C"), directed.dfsVertices("A"));

        addEdgeUndirected();
        assertEquals(Arrays.asList("A","B","D","E","C"), undirected.dfsVertices("A"));
    }

    @Test
    @DisplayName("Should return empty list for non-existent vertex")
    void testEdgeCases() {
        directed.addVertex("Iso");
        assertEquals(Collections.emptyList(), directed.bfsVertices("Unknown"), "Non-existent vertex return empty list");
        assertEquals(Collections.emptyList(), directed.dfsVertices("Unknown"));
        assertEquals(List.of("Iso"), directed.bfsVertices("Iso"), "The list contains only one vertex w/o neighbor");
        assertEquals(List.of("Iso"), directed.dfsVertices("Iso"));

        undirected.addVertex("Iso");
        assertEquals(Collections.emptyList(), undirected.bfsVertices("Unknown"), "Non-existent vertex return empty list");
        assertEquals(Collections.emptyList(), undirected.dfsVertices("Unknown"));
        assertEquals(List.of("Iso"), undirected.bfsVertices("Iso"), "The list contains only one vertex w/o neighbor");
        assertEquals(List.of("Iso"), undirected.dfsVertices("Iso"));
    }

    @Test
    @DisplayName("Detect cycle in an undirected graph")
    void testCycleUndirected() {
        addEdgeUndirected();
        assertFalse(undirected.hasCycle(), "A-B-D and A-C are separate islands and disconnected");

        undirected.addEdge("C", "D");
        assertTrue(undirected.hasCycle(), "Connecting C-D forms a cycle A-B-D-C-A");
    }

    @Test
    @DisplayName("Detect cycle in a directed graph")
    void testCycleDirected() {
        addEdgeDirected();
        assertFalse(directed.hasCycle(), "A-B-D and A-C are separate islands and disconnected");

        directed.addEdge("C", "D");
        assertFalse(directed.hasCycle(), "Connecting C-D does not form cycle since C is not directed to A");

        directed.addEdge("D", "A");
        assertTrue(directed.hasCycle(), "Directing D to A forms a cycle");
    }

    @Test
    @DisplayName("Should compute the shortest path from a source vertex")
    void testDijkstraShortestPath() {
        addEdgeDirected();
        ShortestPath<String> sPath = directed.dijkstra("A");

        List<String> pathE = sPath.getPathTo("E");
        assertEquals(Arrays.asList("A", "B", "E"), pathE);
        assertEquals(6, getTotalDistance(pathE, sPath));

        List<String> pathD = sPath.getPathTo("D");
        assertEquals(Arrays.asList("A", "B", "D"), pathD);
        assertEquals(5, getTotalDistance(pathD, sPath));

        List<String> pathC = sPath.getPathTo("C");
        assertEquals(Arrays.asList("A", "C"), pathC);
        assertEquals(2, getTotalDistance(pathC, sPath));

        List<String> pathA = sPath.getPathTo("A");
        assertEquals(List.of("A"), pathA);
        assertEquals(0, getTotalDistance(pathA, sPath));
    }

    private double getTotalDistance(List<String> path, ShortestPath<String> sPath) {
        double totalDist = 0;
        for (String vert : path) {
            totalDist += sPath.getDistanceTo(vert);
        }
        return totalDist;
    }
}
