package mygraph;

import mydisjoint.DisjointSet;
import myqueue.MyPriorityQueue;

import java.util.*;

public class AdjListUtil<T> {
    /*
     *  Kruskal's Minimum Spanning Tree
     *
     *  MST Rules:
     *  1. Only undirected graph
     *  2. Edges = V - 1, the number of edges must be exactly one less than vertices
     *  3. MST is acyclic
     *  4. Subgraph fully connects all vertices, every vertex can be reached
     */
    public static <T> MinimumSpanningTree<T> kruskalMST(List<List<Edge>> adjList, int n) {
        List<MinimumSpanningTree<T>> msf = kruskalMSF(adjList, n);

        // Ensure MSF has only one tree
        // The number of edges is exactly one less than vertices
        if (msf.size() != 1 || msf.getFirst().getEdges().size() != n - 1) {
            return new MinimumSpanningTree<>(0, Collections.emptyList());
        }

        return msf.getFirst();
    }

    /*
     *  Kruskal's Minimum Spanning Forest
     */
    public static <T> List<MinimumSpanningTree<T>> kruskalMSF(List<List<Edge>> adjList, int n) {
        MyPriorityQueue<Edge> minHeap = new MyPriorityQueue<>(n);

        // Collect unique edges and push into min-heap
        for (int u = 0; u < n; u++) {
            for (Edge edge : adjList.get(u)) {
                int v = edge.getTargetId();

                // Ensure every edge is added exactly once to the heap
                if (u < v) {
                    minHeap.offer(edge);
                }
            }
        }

        // Separate components by sets of connected vertices
        DisjointSet ds = new DisjointSet(n);

        // Group edges under their root vertex
        Map<Integer, List<Edge>> componentMap = new HashMap<>();

        // Process edges in weight order
        while (!minHeap.isEmpty()) {
            Edge edge = minHeap.poll();
            int u = edge.getSourceId();
            int v = edge.getTargetId();

            // Ensure we add vertices to the set (component) only once
            if (!ds.connected(u, v)) {
                // Merge vertices into new set
                ds.union(u, v);

                // Find root vertex of the new set
                int root = ds.find(u);

                // Group edges under the root vertex
                componentMap.computeIfAbsent(root, _ -> new ArrayList<>());
                componentMap.get(root).add(edge);
            }
        }

        // Since union() compresses path and changes root parents dynamically, we run one final round of grouping edges
        Map<Integer, List<Edge>> finalComponentMap = new HashMap<>();
        for (List<Edge> edges : componentMap.values()) {
            for (Edge edge : edges) {
                int finalRoot = ds.find(edge.getSourceId());
                finalComponentMap.computeIfAbsent(finalRoot, _ -> new ArrayList<>());
                finalComponentMap.get(finalRoot).add(edge);
            }
        }

        // Build MSF list from grouped components
        List<MinimumSpanningTree<T>> msf = new ArrayList<>();
        for (List<Edge> componentEdges : finalComponentMap.values()) {
            double totalWeight = 0;
            for (Edge edge : componentEdges) {
                totalWeight += edge.getWeight();
            }
            msf.add(new MinimumSpanningTree<>(totalWeight, componentEdges));
        }

        return msf;
    }

    /*
     *  Prim's Minimum Spanning Tree
     *
     *  MST Rules:
     *  1. Only undirected graph
     *  2. Edges = V - 1, the number of edges must be exactly one less than vertices
     *  3. MST is acyclic
     *  4. MST fully connects all vertices, every vertex can be reached
     */
    public static <T> MinimumSpanningTree<T> primMST(List<List<Edge>> adjList, int n) {
        List<MinimumSpanningTree<T>> msf = primMSF(adjList, n);

        // Ensure MSF has only one tree
        // The number of edges is exactly one less than vertices
        if (msf.size() != 1 || msf.getFirst().getEdges().size() != n - 1) {
            return new MinimumSpanningTree<>(0, Collections.emptyList());
        }

        return msf.getFirst();
    }

    /*
     *  Prim's Minimum Spanning Forest
     */
    public static <T> List<MinimumSpanningTree<T>> primMSF(List<List<Edge>> adjList, int n) {
        if (n <= 1) {
            return Collections.emptyList();
        }

        List<MinimumSpanningTree<T>> msf = new ArrayList<>();
        boolean[] visited = new boolean[n];

        // 1. Start at vertex 0
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                MyPriorityQueue<Edge> minHeap = new MyPriorityQueue<>(n);
                List<Edge> msEdges = new ArrayList<>();
                double totalWeight = 0;

                // 2. Mark vertex as visited
                visited[i] = true;

                // 3. Push outgoing edges into min-heap
                for (Edge outerEdge : adjList.get(i)) {
                    minHeap.offer(outerEdge);
                }

                // 4. Greedy loop
                while (!minHeap.isEmpty() && msEdges.size() < n - 1) {
                    // Pop the smallest weight
                    Edge smallestEdge = minHeap.poll();
                    int v = smallestEdge.getTargetId();

                    // Skip if target is already in MST
                    if (visited[v]) {
                        continue;
                    }

                    visited[v] = true;
                    msEdges.add(smallestEdge);
                    totalWeight += smallestEdge.getWeight();

                    for (Edge expandEdge : adjList.get(v)) {
                        // Only add edges to unvisited neighbors
                        if (!visited[expandEdge.getTargetId()]) {
                            minHeap.offer(expandEdge);
                        }
                    }
                }

                msf.add(new MinimumSpanningTree<>(totalWeight, msEdges));
                msEdges = new ArrayList<>();
                totalWeight = 0;
            }
        }

        return msf;
    }
}
