package mygraph;

import mydisjoint.DisjointSet;
import myqueue.CircularArrayQueue;
import myqueue.MyPriorityQueue;
import mystack.ArrayListStack;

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
        addEdge(u, v, 1);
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

    public T getVertex(int id) {
        return idToVertex.get(id);
    }

    public List<Edge> getNeighbors(int id) {
        if (id < 0 || id >= adjList.size()) {
            return Collections.emptyList();
        }
        return adjList.get(id);
    }

    /*
     *  Breadth First Search visit all connected vertices from a starting point
     */
    public List<T> bfs(T vertex) {
        int startId = getId(vertex);
        if (startId < 0 || startId >= adjList.size()) {
            return Collections.emptyList();
        }

        List<T> result = new ArrayList<>();
        int n = idToVertex.size();
        boolean[] visited = new boolean[n];
        CircularArrayQueue<Integer> queue = new CircularArrayQueue<>(n);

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

    /*
     *  Depth First Search visit all connected vertices from a starting point
     */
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

    /*
     *  DFS using Preorder
     */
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
        }
        return hasCycleUndirected();
    }

    /*
     *  Directed Cyclic Graph check for loops in a directed graph
     */
    private boolean hasCycleDirected() {
        int n = idToVertex.size();

        // States: 0 = UNVISITED, 1 = VISITING, 2 = VISITED
        int[] state = new int[n];

        // Loop thru every unvisited vertex and dfs down its path
        for (int i = 0; i < n; i++) {
            // If vertex is UNVISITED, we proceed checking
            if (state[i] == 0) {
                // If path is cyclic, we stop and return true immediately
                if (dfsCycleDirected(i, state)) {
                    return true;
                }
            }
        }
        return false;
    }

    /*
     *  Directed cyclic graph using DFS
     */
    private boolean dfsCycleDirected(int id, int[] state) {
        // Set the current vertex to VISITING state
        state[id] = 1;

        // Loop thru all neighbors and check
        for (Edge edge : adjList.get(id)) {
            int neighborId = edge.getTargetId();

            // If neighbor is UNVISITED, we continue traversing the depth
            if (state[neighborId] == 0) {
                // If a cycle is detected, stop and return true immediately
                if (dfsCycleDirected(neighborId, state)) {
                    return true;
                }

            // If vertex is in VISITING state, yet we encounter it again
            // Then the path is looping
            } else if (state[neighborId] == 1) {
                // We return true for cyclic path
                return true;
            }
        }

        // We mark the current vertex as VISITED
        state[id] = 2;
        return false;
    }

    /*
     *  Undirected Cyclic Graph checks for loops in undirected graph
     */
    private boolean hasCycleUndirected() {
        int n = idToVertex.size();
        boolean[] visited = new boolean[n];

        // Loop thru every unvisited vertex and dfs down its path
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                // If path is cyclic, we immediately stop and return true
                if (dfsCycleUndirected(i, -1, visited)) {
                    return true;
                }
            }
        }
        return false;
    }

    /*
     *  Undirected cyclic graph using DFS
     */
    private boolean dfsCycleUndirected(int currentId, int parentId, boolean[] visited) {
        // Mark the current vertex as visited
        visited[currentId] = true;

        // Loop thru its neighbors and check
        for (Edge edge : adjList.get(currentId)) {
            int neighborId = edge.getTargetId();

            // If neighbor is unvisited, we continue traversing the depth
            if (!visited[neighborId]) {
                // If cycle is detected, we stop and return true immediately
                if (dfsCycleUndirected(neighborId, currentId, visited)) {
                    return true;
                }
            } else {
                // If the vertex has been visited but is not the parent of current vertex
                // Then the path loops around to a visited node
                if (neighborId != parentId) {
                    // We return true for cyclic patch
                    return true;
                }
            }
        }

        return false;
    }

    private static class DijkstraSPNode implements Comparable<DijkstraSPNode> {
        final int id;
        final double distance;

        DijkstraSPNode(int id, double distance) {
            this.id = id;
            this.distance = distance;
        }

        @Override
        public int compareTo(DijkstraSPNode other) {
            return Double.compare(this.distance, other.distance);
        }
    }

    /*
     *  Dijkstra's DFS Shortest Path for both weighted/unweighted graph
     *
     *  startVertex:    the search starts here
     *  endVertex:      (optional) if provided, the search stops here
     *  @return:        1. paths of all reachable vertices if 2nd arg not provided
     *                  2. path to end vertex if 2nd arg provided
     */
    public ShortestPathResult<T> dijkstraShortestPath(T startVertex, T endVertex) {
        int n = idToVertex.size();

        // Start traversal at this vertex
        int startId = vertexToId.getOrDefault(startVertex, -1);
        if (startId < 0 || startId >= n) {
            return null;
        }

        // End vertex stop the search as soon as it is found
        int endId = (endVertex != null) ? vertexToId.getOrDefault(endVertex, -1) : -1;

        // Track the shortest distance from the start to every other vertex
        double[] distances = new double[n];
        Arrays.fill(distances, Double.POSITIVE_INFINITY);

        // Track the parent (incoming vertex) of each edge along the path
        int[] parent = new int[n];
        Arrays.fill(parent, -1);

        // Set the start vertex distance to 0
        distances[startId] = 0;

        // MinHeap store hop edges (outgoing vertex and smallest computed distance)
        PriorityQueue<DijkstraSPNode> minPQ = new PriorityQueue<>();

        // We initialize min-heap w/ the start vertex and a distance of 0
        minPQ.offer(new DijkstraSPNode(startId, 0));

        // Min-heap maintains hop edges order by distance
        while (!minPQ.isEmpty()) {
            // Process the hop edge w/ smallest distance first
            DijkstraSPNode cur = minPQ.poll();
            int u = cur.id; // incoming vertex
            double d = cur.distance; // distance

            // Early exit if end vertex is found
            if (endId != -1 && u == endId) {
                break;
            }

            // If incoming distance is bigger than previously computed distance, we skip the calculation
            if (d > distances[u]) continue;

            // Loop thru every neighbor to compute distance
            for (Edge edge : adjList.get(u)) {
                int v = edge.getTargetId(); // outgoing vertex
                double weight = edge.getWeight(); // weight

                // We add the outgoing edge weight to the computed distance of incoming vertex
                // If the new sum is less than the previously computed distance of outgoing vertex
                if (distances[u] + weight < distances[v]) {
                    // We update outgoing distance with the new sum
                    distances[v] = distances[u] + weight;
                    // We set the parent of outgoing vertex (v) to incoming vertex (u)
                    parent[v] = u;
                    // We add the new data to min-heap
                    minPQ.offer(new DijkstraSPNode(v, distances[v]));
                }
            }
        }

        // Convert the final dist[], parent[] to ShortestPath for path reconstruction
        return formatShortestPathResult(distances, parent);
    }

    private ShortestPathResult<T> formatShortestPathResult(double[] dist, int[] parent) {
        Map<T, Double> distances = new HashMap<>();
        Map<T, T> parentNodes = new HashMap<>();

        for (int i = 0; i < parent.length; i++) {
            distances.put(idToVertex.get(i), dist[i]);

            int parentId = parent[i];
            if (parentId != -1) {
                parentNodes.put(idToVertex.get(i), idToVertex.get(parentId));
            }
        }

        return new ShortestPathResult<>(distances, parentNodes);
    }

    /*
     *  BFS Shortest Path for unweighted graph
     *
     *  startVertex:    the search starts here
     *  endVertex:      (optional) if provided, the search stops here
     *  @return:        1. paths of all reachable vertices if 2nd arg not provided
     *                  2. path to end vertex if 2nd arg provided
     */
    public ShortestPathResult<T> bfsShortestPath(T startVertex, T endVertex) {
        int n = idToVertex.size();

        // We start traversal at this start vertex
        int startId = vertexToId.getOrDefault(startVertex, -1);
        if (startId < 0 || startId >= n) {
            return null;
        }

        // We stop traversing when this end vertex is reached
        int endId = (endVertex != null) ? vertexToId.getOrDefault(endVertex, -1) : -1;

        // Track visited vertices
        boolean[] visited = new boolean[n];

        // Track edge hop distances
        double[] dist = new double[n];
        Arrays.fill(dist, Double.POSITIVE_INFINITY);

        // Track where each vertex comes from
        int[] parent = new int[n];
        Arrays.fill(parent, -1);

        // Queue processes vertices in the order they were pushed
        CircularArrayQueue<Integer> queue = new CircularArrayQueue<>(n);

        dist[startId] = 0; // Set distance of start vertex to 0
        visited[startId] = true; // Mark start vertex as visited
        queue.offer(startId); // Push start vertex into queue and begin processing

        while (!queue.isEmpty()) {
            int u = queue.poll();

            // Loop thru all neighbors and process each
            for (Edge edge : adjList.get(u)) {
                int v = edge.getTargetId();

                // If neighbor is not yet visited, we proceed
                if (!visited[v]) {
                    visited[v] = true; // Mark neighbor as visited
                    parent[v] = u; // Update where this neighbor comes from
                    dist[v] = dist[u] + 1; // Distance is optional for unweighted graph (but we keep it consistent)

                    // Early exit if end vertex is reached
                    if (v == endId) {
                        return formatShortestPathResult(dist, parent);
                    }

                    queue.offer(v); // Push the neighbor into queue to precess
                }
            }
        }

        return formatShortestPathResult(dist, parent);
    }

    /*
     * DFS Topological Sort: Linear ordering of vertices from zero to most in-degrees
     *
     * Rules:
     *  1. Directed graph only
     *  2. No loop nor cycle
     *  3. Vertex appears in sequence only after its incoming dependencies are resolved
     *  4. Topo order must have the exact same number of vertices
     *  5. Graph can have more than one topo orders
     */
    public List<T> dfsTopologicalSort() {
        if (!isDirected || hasCycle()) {
            return Collections.emptyList();
        }

        int n = idToVertex.size();
        // Track visited vertices
        boolean[] visited = new boolean[n];
        // Store vertices in DFS post order
        ArrayListStack<Integer> stack = new ArrayListStack<>();

        // Loop thru all vertices to check for isolated/disconnected components
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                dfsTopologicalSort(i, visited, stack);
            }
        }

        // The number of vertices must be exactly the same
        // Otherwise, graph is cyclic
        if (stack.size() != n) {
            return Collections.emptyList();
        }

        List<T> result = new ArrayList<>();

        // Pop vertices from stack to create a reverse postorder
        while (!stack.empty()) {
            result.add(idToVertex.get(stack.pop()));
        }

        return result;
    }

    /*
     *  Topological Sort using Postorder DFS
     */
    private void dfsTopologicalSort(int curId, boolean[] visited, ArrayListStack<Integer> stack) {
        // Mark the vertex as visited
        visited[curId] = true;

        // Loop thru the vertex's neighbors
        for (Edge edge : adjList.get(curId)) {
            int neighborId = edge.getTargetId();

            // If neighbor is unvisited, we continue traversing recursively
            if (!visited[neighborId]) {
                dfsTopologicalSort(neighborId, visited, stack);
            }
        }

        // We reach the sequence's bottom when no more dependencies are found
        // We push the vertex into stack in reverse linear order
        stack.push(curId);
    }

    /*
     * Kahn's Topological Sort using BFS
     *
     * Rules:
     *  1. Count incoming dependencies (in-degrees) for each vertex.
     *  2. Immediately process vertex with zero in-degree (no dependencies).
     */
    public List<T> kahnTopologicalSort() {
        if (!isDirected) {
            return Collections.emptyList();
        }

        int n = idToVertex.size();
        // Track the in-degrees (incoming dependencies) for each vertex
        int[] inDegrees = new int[n];

        // 1. Count the in-degrees for each vertex
        for (int i = 0; i < n; i++) {
            // All adjacent nodes have incoming dependency
            for (Edge edge : adjList.get(i)) {
                int neighborId = edge.getTargetId();
                // We increment the in-degrees of each neighbor
                inDegrees[neighborId]++;
            }
        }

        CircularArrayQueue<Integer> queue = new CircularArrayQueue<>(n);

        // 2. Enqueue vertex with zero in-degree (no incoming edge)
        for (int i = 0; i < n; i++) {
            if (inDegrees[i] == 0) {
                queue.offer(i);
            }
        }

        List<T> result = new ArrayList<>();

        // BFS traversal
        while (!queue.isEmpty()) {
            // Process the vertex with zero in-degree
            int curId = queue.poll();

            // Add the popped vertex to the linear order
            result.add(idToVertex.get(curId));

            // 3. Visit all neighbors
            for (Edge edge : adjList.get(curId)) {
                int neighborId = edge.getTargetId();

                // The incoming (parent) vertex is resolved
                // We decrement the in-degrees of each neighbor
                inDegrees[neighborId]--;

                // When the neighbor reaches zero in-degree, we enqueue it to process
                if (inDegrees[neighborId] == 0) {
                    queue.offer(neighborId);
                }
            }
        }

        // 4. The linear sequence must have the exact same number of vertices
        // Otherwise, the graph is cyclic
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
