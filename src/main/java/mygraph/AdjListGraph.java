package mygraph;

import mydisjoint.DisjointSet;
import myqueue.CircularArrayQueue;
import myqueue.MyPriorityQueue;
import mystack.MyStack;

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

    public T getVertex(int id) {
        return idToVertex.get(id);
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
        int uId = addVertex(u);
        int vId = addVertex(v);

        adjList.get(uId).add(new Edge(uId, vId, weight));

        if (!isDirected) {
            adjList.get(vId).add(new Edge(vId, uId, weight));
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

    public List<T> bfs(T vertex) {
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

    public List<T> dfs(T vertex) {
        int startId = getId(vertex);
        if (startId < 0 || startId >= adjList.size()) {
            return Collections.emptyList();
        }

        List<T> result = new ArrayList<>();
        boolean[] visited = new boolean[idToVertex.size()];

        dfsPreorder(startId, visited, result);

        return result;
    }

    private void dfsPreorder(int id, boolean[] visited, List<T> result) {
        visited[id] = true;
        result.add(idToVertex.get(id));

        for (Edge edge : adjList.get(id)) {
            int neighborId = edge.getTargetId();
            if (!visited[neighborId]) {
                dfsPreorder(neighborId, visited, result);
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

        // Loop thru every unvisited vertex and dfs traverse down its path
        for (int i = 0; i < n; i++) {
            if (state[i] == 0) {
                // If path is cyclic, we stop and return true immediately
                if (hasCycleDirected(i, state)) {
                    return true;
                }
            }
        }

        return false;
    }

    /*
     *  Check cycle in directed graph using DFS
     */
    private boolean hasCycleDirected(int id, int[] state) {
        // Set the current vertex to VISITING state
        state[id] = 1;

        // Loop thru all neighbors and check
        for (Edge edge : adjList.get(id)) {
            int neighborId = edge.getTargetId();

            // If neighbor state is UNVISITED, we continue to traverse down the path
            if (state[neighborId] == 0) {
                // If a cycle is detected in the path, stop and return true immediately
                if (hasCycleDirected(neighborId, state)) {
                    return true;
                }

            // If neighbor state is VISITING, we found a cycle
            } else if (state[neighborId] == 1) {
                return true; // Return true for cyclic path
            }
        }

        // We mark the current vertex as VISITED
        state[id] = 2;
        return false;
    }

    private boolean hasCycleUndirected() {
        int n = idToVertex.size();
        boolean[] visited = new boolean[n];

        // Loop thru every unvisited vertex and dfs traverse its path
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                // If the path is cyclic, we immediately stop and return true
                if (hasCycleUndirected(i, -1, visited)) {
                    return true;
                }
            }
        }

        return false;
    }

    /*
     *  Check cycle in undirected graph using DFS
     */
    private boolean hasCycleUndirected(int currentId, int parentId, boolean[] visited) {
        visited[currentId] = true; // mark the current vertex as visited

        // Loop thru all neighbors and check
        for (Edge edge : adjList.get(currentId)) {
            int neighborId = edge.getTargetId();

            // Neighboring vertex is unvisited, we continue to traverse the path
            if (!visited[neighborId]) {
                // A cycle is detected in the path, we stop and return true immediately
                if (hasCycleUndirected(neighborId, currentId, visited)) {
                    return true;
                }
            } else {
                // When neighboring vertex is already visited but is not the parent, we found a cycle
                if (neighborId != parentId) {
                    return true; // Return true for cyclic path
                }
            }
        }

        return false;
    }

    /*
     * Dijkstra's Shortest Path to every reachable vertex from a single source vertex
     */
    public ShortestPath<T> dijkstraSP(T startVertex) {
        int startId = vertexToId.getOrDefault(startVertex, -1);
        if (startId < 0 || startId >= idToVertex.size()) {
            return null;
        }

        int n = idToVertex.size();

        // Track the shortest distance from the start to each vertex
        double[] dist = new double[n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);

        // Track the parent (incoming vertex) of each vertex along the path
        int[] parent = new int[n];
        Arrays.fill(parent, -1);

        // Set the start vertex distance to 0
        dist[startId] = 0;

        // MinHeap track (id, dist) pair w/ the smallest distance
        PriorityQueue<int[]> minPQ = new PriorityQueue<>(Comparator.comparingDouble(a -> a[1]));

        // Initialize the heap w/ the start (id, dist) pair
        minPQ.offer(new int[]{startId, (int) dist[startId]});

        while (!minPQ.isEmpty()) {
            // We process the pair w/ the smallest distance
            int[] cur = minPQ.poll();
            int u = cur[0]; // id
            double d = cur[1]; // distance

            // We proceed to calculation only if the previously tracked distance is greater than current
            if (d > dist[u]) continue;

            // Loop thru all neighbors to calculate distance
            for (Edge edge : adjList.get(u)) {
                int v = edge.getTargetId();
                double weight = edge.getWeight();

                // We sum up the tracked distance of current vertex plus edge weight
                // We compare the sum w/ the tracked distance of neighbor
                if (dist[u] + weight < dist[v]) {
                    // We update the tracked distance of neighbor with the sum
                    dist[v] = dist[u] + weight;
                    // We set the parent of neighboring vertex (v) to current vertex (u)
                    parent[v] = u;
                    // We add the neighbor (id, dist) pair to min heap
                    minPQ.offer(new int[]{v, (int) dist[v]});
                }
            }
        }

        // Convert the dist[], parent[] to ShortestPath object
        return formatDijkstraResult(dist, parent);
    }

    private ShortestPath<T> formatDijkstraResult(double[] dist, int[] parent) {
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


    /*
     * DFS Topological Sort: Linear ordering of vertices in directed graph
     *
     * Rules:
     *  1. Graph has no loop nor cycle
     *  2. Graph can have more than one topo sort
     *  3. A vertex appears in the sequence only after all its dependencies did
     */
    public List<T> dfsTopologicalSort() {
        if (!isDirected || hasCycle()) {
            return Collections.emptyList();
        }

        int n = idToVertex.size();
        boolean[] visited = new boolean[n];
        MyStack<Integer> stack = new MyStack<>(); // Stack store vertices in post order dfs

        // Loop thru all vertices to check for isolated/disconnected components
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                dfsTopologicalSort(i, visited, stack);
            }
        }

        List<T> result = new ArrayList<>();

        // Pop the stack elements to create a reverse postorder
        while (!stack.empty()) {
            result.add(idToVertex.get(stack.pop()));
        }

        return result;
    }

    /*
     *  Topological Sort using Postorder DFS
     */
    private void dfsTopologicalSort(int curId, boolean[] visited, MyStack<Integer> stack) {
        visited[curId] = true; // Mark the vertex as visited

        // Loop thru all neighbors
        for (Edge edge : adjList.get(curId)) {
            int neighborId = edge.getTargetId();

            // Recursively traverse each unvisited neighbor
            if (!visited[neighborId]) {
                dfsTopologicalSort(neighborId, visited, stack);
            }
        }

        // No more dependencies found, place the vertex in the sequence
        stack.push(curId);
    }

    /*
     * Kahn's Topological Sort using BFS
     *
     * Rules:
     *  1. Count incoming edges (in-degree) for each vertex.
     *  2. Immediately process vertex with an in-degree of 0 (no dependencies).
     */
    public List<T> kahnTopologicalSort() {
        if (!isDirected) {
            return Collections.emptyList();
        }

        int n = idToVertex.size();
        int[] inDegrees = new int[n];

        // 1. Calculate in-degree for each vertex
        for (int i = 0; i < n; i++) {
            for (Edge edge : adjList.get(i)) {
                int neighborId = edge.getTargetId();
                inDegrees[neighborId]++;
            }
        }

        CircularArrayQueue<Integer> queue = new CircularArrayQueue<>(n);

        // 2. Enqueue vertex with inDegree == 0 (no incoming edge)
        for (int i = 0; i < n; i++) {
            if (inDegrees[i] == 0) {
                queue.offer(i);
            }
        }

        List<T> result = new ArrayList<>();

        // BFS traversal
        while (!queue.isEmpty()) {
            int curId = queue.poll();
            // Add vertex to the sequence
            result.add(idToVertex.get(curId));

            // 3. Loop thru and decrement in-degree for each neighbor
            for (Edge edge : adjList.get(curId)) {
                int neighborId = edge.getTargetId();
                inDegrees[neighborId]--; // decrement in-degree

                // Enqueue neighboring vertex when its in-degree == 0
                if (inDegrees[neighborId] == 0) {
                    queue.offer(neighborId);
                }
            }
        }

        // 4. Graph is cyclic if result is not equal to the number of vertices
        if (result.size() != n) {
            return Collections.emptyList();
        }

        return result;
    }

    /*
     *  Kruskal's MST count edges
     *
     *  MST Rules:
     *  1. Only undirected and fully connected graph
     *  2. Edges = V - 1, the number of edges must be exactly one less than vertices
     *  3. MST is acyclic
     *  4. Subgraph fully connects all vertices, every vertex can be reached
     */
    public MinimumSpanningTree<T> kruskalMST() {
        List<MinimumSpanningTree<T>> msf = kruskalMSF();
        int n = idToVertex.size();

        // Ensure MSF has only one tree
        // The number of edges is exactly one less than vertices
        if (msf.size() != 1 || msf.getFirst().getEdges().size() != n - 1) {
            return new MinimumSpanningTree<>(0, Collections.emptyList());
        }

        return msf.getFirst();
    }

    /*
     *  Kruskal's Minimum Spanning Forest: Span all disconnected components and create subgraph for each
     */
    public List<MinimumSpanningTree<T>> kruskalMSF() {
        // Ensure the graph is undirected
        if (isDirected) {
            return Collections.emptyList();
        }

        int n = idToVertex.size();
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
     *  Prim's MST count vertices/nodes
     *
     *  MST Rules:
     *  1. Only undirected and fully connected graph
     *  2. Edges = V - 1, the number of edges must be exactly one less than vertices
     *  3. MST is acyclic
     *  4. MST fully connects all vertices, every vertex can be reached
     */
    public MinimumSpanningTree<T> primMST() {
        List<MinimumSpanningTree<T>> msf = primMSF();
        int n = idToVertex.size();

        // Ensure MSF has only one tree
        // The number of edges is exactly one less than vertices
        if (msf.size() != 1 || msf.getFirst().getEdges().size() != n - 1) {
            return new MinimumSpanningTree<>(0, Collections.emptyList());
        }

        return msf.getFirst();
    }

    public List<MinimumSpanningTree<T>> primMSF() {
        // Ensure the graph is undirected
        if (isDirected) {
            return Collections.emptyList();
        }

        int n = idToVertex.size();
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
            }
        }

        return msf;
    }
}
