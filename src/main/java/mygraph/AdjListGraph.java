package mygraph;

import myqueue.CircularArrayQueue;

import java.util.*;

public class AdjListGraph<T> {
    // mapping structures
    private final Map<T, Integer> vertexToId;
    private final List<T> idToVertex;

    // graph structures
    private final List<List<Edge>> adjList;
    private final boolean isDirected;

    public AdjListGraph(boolean isDirected) {
        this.isDirected = isDirected;
        this.vertexToId = new HashMap<>();
        this.idToVertex = new ArrayList<>();
        this.adjList = new ArrayList<>();
    }

    public int addVertex(T vertex) {
        if (vertexToId.containsKey(vertex)) {
            return vertexToId.get(vertex);
        }

        int id = idToVertex.size();
        vertexToId.put(vertex, id);
        idToVertex.add(vertex);
        adjList.add(new ArrayList<>());

        return id;
    }

    public void addEdge(T u, T v) {
        addEdge(u, v, 1.0);
    }

    public void addEdge(T u, T v, double weight) {
        int idU = addVertex(u);
        int idV = addVertex(v);

        adjList.get(idU).add(new Edge(idV, weight));

        if (!isDirected) {
            adjList.get(idV).add(new Edge(idU, weight));
        }
    }

    public int getId(T vertex) {
        return vertexToId.getOrDefault(vertex, -1);
    }

    public List<Edge> getNeighbors(int id) {
        if (id < 0 || id >= adjList.size()) {
            return Collections.emptyList();
        }
        return adjList.get(id);
    }

    public List<T> bfsVertices(T vertex) {
        int startId = getId(vertex);
        if (startId < 0 || startId >= adjList.size()) {
            return Collections.emptyList();
        }

        List<T> result = new ArrayList<>();
        boolean[] visited = new boolean[idToVertex.size()];
        CircularArrayQueue<Integer> queue = new CircularArrayQueue<>(adjList.size());

        queue.offer(startId);
        visited[startId] = true;

        while (!queue.isEmpty()) {
            int curId = queue.poll();
            result.add(idToVertex.get(curId));

            for (Edge edge : adjList.get(curId)) {
                int neighborId = edge.getTargetId();

                if (!visited[neighborId]) {
                    queue.offer(neighborId);
                    visited[neighborId] = true;
                }
            }
        }

        return result;
    }

    public List<T> dfsVertices(T vertex) {
        int startId = getId(vertex);
        if (startId < 0 || startId >= adjList.size()) {
            return Collections.emptyList();
        }

        List<T> result = new ArrayList<>();
        boolean[] visited = new boolean[idToVertex.size()];

        dfsVertices(startId, visited, result);

        return result;
    }

    private void dfsVertices(int id, boolean[] visited, List<T> result) {
        visited[id] = true;
        result.add(idToVertex.get(id));

        for (Edge edge : adjList.get(id)) {
            int neighborId = edge.getTargetId();
            if (!visited[neighborId]) {
                dfsVertices(neighborId, visited, result);
            }
        }
    }


    public boolean hasCycle() {
        if (isDirected) {
            return hasCycleDirected();
        } else {
            return hasCycleUndirected();
        }
    }

    private boolean hasCycleDirected() {
        int n = idToVertex.size();

        // States: 0 = UNVISITED, 1 = VISITING, 2 = VISITED
        int[] state = new int[n];

        // Loop thru all unvisited vertices and check their neighbors
        for (int i = 0; i < n; i++) {
            if (state[i] == 0) {
                if (dfsCycleDirected(i, state)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean dfsCycleDirected(int id, int[] state) {
        // Set the current vertex to VISITING state
        state[id] = 1;

        // Check all neighbors
        for (Edge edge : adjList.get(id)) {
            int neighborId = edge.getTargetId();

            // If neighbor state is UNVISITED, recursively dfs to check its neighbor
            if (state[neighborId] == 0) {
                // If the call stack return true, a cycle is found
                if (dfsCycleDirected(neighborId, state)) {
                    return true;
                }
            // If neighbor state is VISITING, a cycle is found
            } else if (state[neighborId] == 1) {
                return true;
            }
        }

        // Set the current vertex to VISITED state
        state[id] = 2;
        return false;
    }

    private boolean hasCycleUndirected() {
        int n = idToVertex.size();
        boolean[] visited = new boolean[n];

        // Loop thru all unvisited vertices and check their neighbors
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                if (dfsCycleUndirected(i, -1, visited)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean dfsCycleUndirected(int currentId, int parentId, boolean[] visited) {
        visited[currentId] = true;

        // Check all neighbors and pass the vertex along as parent
        for (Edge edge : adjList.get(currentId)) {
            int neighborId = edge.getTargetId();

            // If a neighboring vertex is not yet visited, recursively dfs to check its neighbors
            if (!visited[neighborId]) {
                // If the call stack returns true then a cycle is found
                if (dfsCycleUndirected(neighborId, currentId, visited)) {
                    return true;
                }
            } else {
                // If a neighbor is already visited, but it's not the parent then a cycle is found
                if (neighborId != parentId) {
                    return true;
                }
            }
        }
        return false;
    }

    public ShortestPath<T> dijkstra(T startVertex) {
        int startId = vertexToId.getOrDefault(startVertex, -1);
        if (startId < 0 || startId >= idToVertex.size()) {
            return null;
        }

        int n = idToVertex.size();

        // Storing the shortest distance from the source to each vertex
        double[] dist = new double[n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);

        // Storing previous nodes along the shortest path
        int[] parent = new int[n];
        Arrays.fill(parent, -1);

        // The source vertex has a distance of 0
        dist[startId] = 0;

        // MinPQ track (id, dist) pair w/ the smallest distance
        PriorityQueue<int[]> minPQ = new PriorityQueue<>(Comparator.comparingDouble(a -> a[1]));
        minPQ.offer(new int[]{startId, (int) dist[startId]}); // enqueue the start id/distance pair

        while (!minPQ.isEmpty()) {
            int[] cur = minPQ.poll(); // process the pair w/ smallest distance
            int u = cur[0]; // id
            double d = cur[1]; // distance

            // Current distance is greater than what is being stored, we skip
            if (d > dist[u]) continue;

            // Loop thru all neighbors
            for (Edge edge : adjList.get(u)) {
                int v = edge.getTargetId();
                double weight = edge.getWeight();

                // Add the current stored distance and weight
                // Check if the sum is less than the stored distance for neighbor
                if (dist[u] + weight < dist[v]) {
                    dist[v] = dist[u] + weight; // set the stored distance of neighbor to the sum
                    parent[v] = u; // set the parent of neighbor to current
                    minPQ.offer(new int[]{v, (int) dist[v]}); // place the neighbor (id, distance) into the queue to determine which pair to process next
                }
            }
        }

        // Convert the dist[], parent[] to ShortestPath object
        return formatDijkstra(dist, parent);
    }

    private ShortestPath<T> formatDijkstra(double[] dist, int[] parent) {
        Map<T, Double> distances = new HashMap<>();
        Map<T, T> prevNodes = new HashMap<>();

        for (int i = 0; i < parent.length; i++) {
            distances.put(idToVertex.get(i), dist[i]);
            int parentId = parent[i];
            if (parentId != -1) {
                prevNodes.put(idToVertex.get(i), idToVertex.get(parentId));
            }
        }

        return new ShortestPath<>(distances, prevNodes);
    }
}
