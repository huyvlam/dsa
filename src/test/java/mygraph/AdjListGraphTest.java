package mygraph;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class AdjListGraphTest {
    AdjListGraph<String> directed;
    AdjListGraph<String> undirected;

    @BeforeEach
    void setUp() {
        directed = new AdjListGraph<>(true);
        undirected = new AdjListGraph<>(false);
    }

    void addEdgeDirected() {
        directed.addEdge("A", "B", 1.0);
        directed.addEdge("A", "C", 2.0);
        directed.addEdge("B", "D", 3.0);
        directed.addEdge("B", "E", 4.0);
    }

    void addEdgeUndirected() {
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
    void testBfsGetVertices() {
        addEdgeDirected();
        assertEquals(Arrays.asList("A","B","C","D","E"), directed.bfsGetVertices("A"));

        addEdgeUndirected();
        assertEquals(Arrays.asList("A","B","C","D","E"), undirected.bfsGetVertices("A"));
    }

    @Test
    @DisplayName("Should traverse in DFS and return all vertices found")
    void testDfsGetVertices() {
        addEdgeDirected();
        assertEquals(Arrays.asList("A","B","D","E","C"), directed.dfsGetVertices("A"));

        addEdgeUndirected();
        assertEquals(Arrays.asList("A","B","D","E","C"), undirected.dfsGetVertices("A"));
    }

    @Test
    @DisplayName("Should traverse in BFS and return all vertices found")
    void testEdgeCases() {
        directed.addVertex("Iso");
        assertEquals(Collections.emptyList(), directed.bfsGetVertices("Unknown"));
        assertEquals(Collections.emptyList(), directed.dfsGetVertices("Unknown"));
        assertEquals(Arrays.asList("Iso"), directed.bfsGetVertices("Iso"));
        assertEquals(Arrays.asList("Iso"), directed.dfsGetVertices("Iso"));

        undirected.addVertex("Iso");
        assertEquals(Collections.emptyList(), undirected.bfsGetVertices("Unknown"));
        assertEquals(Collections.emptyList(), undirected.dfsGetVertices("Unknown"));
        assertEquals(Arrays.asList("Iso"), undirected.bfsGetVertices("Iso"));
        assertEquals(Arrays.asList("Iso"), undirected.dfsGetVertices("Iso"));
    }
}