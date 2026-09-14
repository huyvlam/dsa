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
     *  BFS traverse all connected vertices from a starting point
     */
    public List<T> bfs(T startVertex) {
        int startId = getId(startVertex);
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
     *  DFS Iterative traverse all vertices from a starting vertex
     *  (optimized method to avoid stack overflow error on large graph)
     */
    public List<T> dfsIterative(T startVertex) {
        int startId = getId(startVertex);
        if (startId < 0 || startId >= adjList.size()) {
            return Collections.emptyList();
        }

        int n = idToVertex.size();
        boolean[] visited = new boolean[n];
        List<T> result = new ArrayList<>();

        ArrayDeque<Integer> stack = new ArrayDeque<>(n);
        stack.push(startId);

        while (!stack.isEmpty()) {
            int u = stack.pop();

            if (!visited[u]) {
                visited[u] = true;
                result.add(idToVertex.get(u));

                List<Edge> neighbors = adjList.get(u);

                // Process neighbors in reverse order so the first is on top of the stack
                for (int i = neighbors.size() - 1; i >= 0; i--) {
                    int v = neighbors.get(i).getTargetId();
                    if (!visited[v]) {
                        stack.push(v);
                    }
                }
            }
        }

        return result;
    }

    /*
     *  DFS Recursive traverse all connected vertices from a starting point
     *  (standard DFS method using recurring call stack)
     */
    public List<T> dfsRecursive(T startVertex) {
        int startId = getId(startVertex);
        if (startId < 0 || startId >= adjList.size()) {
            return Collections.emptyList();
        }

        List<T> result = new ArrayList<>();
        boolean[] visited = new boolean[idToVertex.size()];

        dfsPreorder(startId, visited, result);

        return result;
    }

    /*
     *  DFS Recursive using Preorder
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

    /*
     *  Connected Components
     */
    public List<List<T>> connectedComponents() {
        if (isDirected) {
            return stronglyConnectedComponents();
        }
        return connectedComponentsUndirected();
    }

    /*
     *  Connected Components in undirected graph using BFS
     */
    private List<List<T>> connectedComponentsUndirected() {
        if (isDirected) {
            return Collections.emptyList();
        }

        int n = idToVertex.size();
        if (n == 0) {
            return Collections.emptyList();
        }

        boolean[] visited = new boolean[n];
        List<List<T>> result = new ArrayList<>();

        // Loop thru all vertices
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                List<T> component = new ArrayList<>();
                CircularArrayQueue<Integer> queue = new CircularArrayQueue<>(n);

                queue.offer(i);
                visited[i] = true;

                while (!queue.isEmpty()) {
                    int curId = queue.poll();
                    component.add(idToVertex.get(curId));

                    for (Edge edge : adjList.get(curId)) {
                        int neighborId = edge.getTargetId();

                        if (!visited[neighborId]) {
                            queue.offer(neighborId);
                            visited[neighborId] = true;
                        }
                    }
                }

                if (!component.isEmpty()) {
                    result.add(component);
                }
            }
        }

        return result;
    }

    /*
     *  Strongly Connected Vertices:
     *  1. Each vertex has a path to the other
     *  2. Some cycle exist w/ both vertices
     *
     *  Strongly Connected Components:
     *  1. Set of vertices that can all reach each other
     *  2. If A-D & A-F then D-F
     */

    /*
     *  Kosaraju's Strongly Connected Components in directed graph
     *
     *  Strategy:
     *  1. DFS Pass 1 (Finish Order): DFS post-order to compute finish time for each vertex.
     *  2. Transpose Graph: Create a reversed adjacency list where edge U -> V becomes V -> U.
     *  3. DFS Pass 2 (Component Extraction): Pop vertices from the stack.
     *     If vertex is unvisited in the transposed graph, DFS its depth.
     *     All vertices reached during Pass 2 belong to the same SCC.
     */
    private List<List<T>> stronglyConnectedComponents() {
        if (!isDirected) {
            return Collections.emptyList();
        }

        int n = idToVertex.size();
        if (n == 0) {
            return Collections.emptyList();
        }

        boolean[] visited = new boolean[n];
        ArrayListStack<Integer> finishStack = new ArrayListStack<>();

        // Pass 1: DFS all unvisited vertices and push them into stack
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                fillFinishOrder(i, visited, finishStack);
            }
        }

        // Transpose Graph: create reverse adjacent list
        List<List<Integer>> transposeAdj = transposeGraph(n);

        // Pass 2: process nodes in reverse topo order
        Arrays.fill(visited, false);
        List<List<T>> result = new ArrayList<>();

        // Pop vertices one-by-one from finish stack and build component
        while (!finishStack.empty()) {
            int u = finishStack.pop();

            if (!visited[u]) {
                List<T> component = new ArrayList<>();
                // Second DFS on unvisited vertex
                buildComponent(u, visited, transposeAdj, component);

                if (!component.isEmpty()) {
                    result.add(component);
                }
            }
        }

        return result;
    }

    // DFS Pass 1 - Finish Order
    private void fillFinishOrder(int u, boolean[] visited, ArrayListStack<Integer> finishStack) {
        visited[u] = true;

        // Loop thru all neighbors
        for (Edge edge : adjList.get(u)) {
            int v = edge.getTargetId();

            // Continue DFS each unvisited neighbor recursively
            if (!visited[v]) {
                fillFinishOrder(v, visited, finishStack);
            }
        }

        // add vertex to stack post-order
        finishStack.push(u);
    }

    // Tranpose Graph - Reverse Adjacency
    private List<List<Integer>> transposeGraph(int n) {
        List<List<Integer>> reverseAdj = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            reverseAdj.add(new ArrayList<>());
        }

        // Iterate all vertices
        for (int u = 0; u < n; u++) {
            // Reverse the adjacency
            for (Edge edge : adjList.get(u)) {
                int v = edge.getTargetId();
                // U -> V becomes V -> U
                reverseAdj.get(v).add(u);
            }
        }

        return reverseAdj;
    }

    // DFS Pass 2 - Component Extraction
    private void buildComponent(int u, boolean[] visited, List<List<Integer>> tranposedAdj, List<T> component) {
        // Mark vertex as visited
        visited[u] = true;
        // Add vertex to the component
        component.add(idToVertex.get(u));

        for (int adj : tranposedAdj.get(u)) {
            if (!visited[adj]) {
                buildComponent(adj, visited, tranposedAdj, component);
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
        if (!isDirected) {
            return false;
        }

        int n = idToVertex.size();
        if (n <= 1) {
            return false;
        }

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
        if (isDirected) {
            return false;
        }

        int n = idToVertex.size();
        if (n <= 1) {
            return false;
        }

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
     *  DFS check for cycle in undirected graph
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
     *  @return:        1. paths from source to all reachable vertices
     *                  2. path from source to end vertex (if provided)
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
     *  BFS Shortest Path for unweighted graph only
     *
     *  startVertex:    the search starts here
     *  endVertex:      (optional) if provided, the search stops here
     *  @return:        1. paths from source to all reachable vertices
     *                  2. path from source to end vertex (if provided)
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
     *  Floyd-Warshall All Pairs Shortest Path
     *
     *  @desc: compute the shortest distance between every pair of vertices in a graph
     */
    public double[][] allPairsShortestPath() {
        int n = idToVertex.size();
        double[][] dist = new double[n][n];

        // Initialize matrix
        for (int i = 0; i < n; i++) {
            Arrays.fill(dist[i], Double.POSITIVE_INFINITY);
            dist[i][i] = 0.0;
        }

        // Populate dist w/ direct edge weights
        for (int u = 0; u < n; u++) {
            for (Edge edge : adjList.get(u)) {
                int v = edge.getTargetId();
                // In case of parallel edges, use min weight
                dist[u][v] = Math.min(dist[u][v], edge.getWeight());
            }
        }

        // Intermediate vertex (k MUST be the outer loop)
        for (int k = 0; k < n; k++) {
            // Source vertex
            for (int i = 0; i < n; i++) {
                // Destination vertex
                for (int j = 0; j < n; j++) {
                    if (dist[i][k] != Double.POSITIVE_INFINITY && dist[k][j] != Double.POSITIVE_INFINITY) {
                        if (dist[i][k] + dist[k][j] < dist[i][j]) {
                            // If intermediate (i -> k -> j) is shorter than direct (i -> j)
                            // then we update dist[i][j] w/ the shorter distance
                            dist[i][j] = dist[i][k] + dist[k][j];
                        }
                    }
                }
            }
        }

        // Check for negative weight cycles
        for (int i = 0; i < n; i++) {
            if (dist[i][i] < 0) {
                throw new IllegalStateException("Graph contains a negative weight cycle.");
            }
        }

        return dist;
    }

    /*
     * DFS Topological Sort: Linear ordering of vertices
     *
     * Rules:
     *  1. Directed graph only
     *  2. No loop nor cycle
     *  3. Vertex is pushed to stack after we reach the bottom (no more adjacent nodes)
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

        // We reach the sequence's bottom when no more adjacent is found
        // Push the vertex into stack in reverse linear order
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

                // The incoming edge is resolved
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
     *  4. MST fully connects all vertices
     */
    public MinimumSpanningTree<T> kruskalMST() {
        List<MinimumSpanningTree<T>> msf = kruskalMSF();
        int n = idToVertex.size();

        // Safely check if msf contains exactly one tree that spans all vertices (n - 1 edges)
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

        // Span all vertices to check isolated components (spanning forest)
        for (int u = 0; u < n; u++) {
            // Collect unique edges
            for (Edge edge : adjList.get(u)) {
                // Ensure we only add an edge to min-heap once
                if (u < edge.getTargetId()) {
                    minHeap.offer(edge);
                }
            }
        }

        // Group components into sets of connected vertices
        DisjointSet ds = new DisjointSet(n);
        // Store the edges that have been processed
        List<Edge> msEdges = new ArrayList<>();

        // Process unique edges in weight order
        while (!minHeap.isEmpty()) {
            // Process the edge with the least weight first
            Edge minEdge = minHeap.poll();
            int u = minEdge.getTargetId();
            int v = minEdge.getSourceId();

            // Check if the vertices are not in the same set
            if (!ds.connected(u, v)) {
                // We merge both vertices into a set
                ds.union(u, v);
                // Save the edge so we can create component map later
                msEdges.add(minEdge);
            }
        }

        // Group edges by their root vertex (group leader)
        Map<Integer, List<Edge>> componentMap = new HashMap<>();

        for (Edge msEdge : msEdges) {
            int root = ds.find(msEdge.getSourceId());

            // We put edges in the same set under their root vertex
            componentMap.computeIfAbsent(root, k -> new ArrayList<>()).add(msEdge);
        }

        // Generate spanning forest from the component map
        List<MinimumSpanningTree<T>> msf = new ArrayList<>();

        for (List<Edge> componentEdges : componentMap.values()) {
            double totalWeight = componentEdges.stream().mapToDouble(Edge::getWeight).sum();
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
     *  4. MST fully connects all vertices
     */
    public MinimumSpanningTree<T> primMST() {
        List<MinimumSpanningTree<T>> msf = primMSF();
        int n = idToVertex.size();

        // Safely check if msf contains exactly one tree that spans all vertices (n - 1 edges)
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
        List<MinimumSpanningTree<T>> msf = new ArrayList<>();
        boolean[] visited = new boolean[n];

        // For spanning forest, we iterate all vertices
        for (int i = 0; i < n; i++) {
            // 1. Start at any vertex for spanning tree
            if (!visited[i]) {
                // 2. Mark vertex as visited
                visited[i] = true;

                MyPriorityQueue<Edge> minHeap = new MyPriorityQueue<>(n);

                // 3. Collect outgoing edges for this vertex
                for (Edge outerEdge : adjList.get(i)) {
                    minHeap.offer(outerEdge);
                }

                // Store edges that have been processed
                List<Edge> msEdges = new ArrayList<>();
                double totalWeight = 0;

                // 4. Greedy loop process the edges in weight order
                while (!minHeap.isEmpty()) {
                    // Process the edge w/ the least weight
                    Edge minEdge = minHeap.poll();
                    int v = minEdge.getTargetId();

                    // Skip if we already visited the target
                    if (visited[v]) {
                        continue;
                    }

                    // Mark target as visited
                    visited[v] = true;
                    // Save the edge so we can create MST later
                    msEdges.add(minEdge);
                    // Accumulate MST total weight
                    totalWeight += minEdge.getWeight();

                    // We continue DFS down the tree
                    for (Edge expandEdge : adjList.get(v)) {
                        // We add expand edge to min-heap only if the target is not yet visited
                        if (!visited[expandEdge.getTargetId()]) {
                            minHeap.offer(expandEdge);
                        }
                    }
                }

                // Generate MST only if it is valid (contain edges)
                if (!msEdges.isEmpty()) {
                    msf.add(new MinimumSpanningTree<>(totalWeight, msEdges));
                }
            }
        }

        return msf;
    }

    /*
     *  Separate the vertices into 2 sets where:
     *  1. nodes of the same set do not connect to each other
     *  2. nodes of one set connect only to nodes in other set
     *
     *  @return: true if 2 separate sets can be created, false otherwise
     */
    public boolean isBipartiteBFS() {
        if (isDirected) {
            return false;
        }

        int n = idToVertex.size();
        // 0 = PRISTINE, 1 = RED, -1 = BLUE
        int[] colors = new int[n];

        // Loop thru all vertices
        for (int i = 0; i < n; i++) {
            // Vertex is already colored, we skip to next
            if (colors[i] != 0) continue;

            CircularArrayQueue<Integer> queue = new CircularArrayQueue<>(n);
            // Assign a color to parent vertex
            colors[i] = 1;
            queue.offer(i);

            while (!queue.isEmpty()) {
                int u = queue.poll();

                for (Edge edge : adjList.get(u)) {
                    int v = edge.getTargetId();

                    if (colors[v] == 0) {
                        // Adjacent is uncolored, we assign a color opposite of parent
                        colors[v] = -colors[u];
                        queue.offer(v);
                    } else if (colors[v] == colors[u]) {
                        // Parent and adjacent have same color, it's a conflict
                        return false;
                    }
                }
            }
        }

        return true;
    }

    public boolean isBipartiteDFS() {
        if (isDirected) {
            return false;
        }

        int n = idToVertex.size();
        int[] colors = new int[n];

        // Loop thru all vertices
        for (int i = 0; i < n; i++) {
            // Skip to next if vertex is already colored
            if (colors[i] != 0) continue;

            // Assign a color to parent vertex
            colors[i] = 1;
            // Check if vertex and its neighbors are same color
            if (areSameColor(i, colors)) {
                // Parent & adjacent are same color, graph is not bipartite
                return false;
            }
        }

        return true;
    }

    /*
     *  Compare the color of a vertex against its neighbors
     *
     *  @return: true if parent & adjacent are same color
     */
    private boolean areSameColor(int u, int[] colors) {

        // Loop thru adjacents
        for (Edge edge : adjList.get(u)) {
            int v = edge.getTargetId();

            if (colors[v] == 0) {
                colors[v] = -colors[u];
                // Adjacent is uncolored, we check recursively w/ color opposite of parent
                if (areSameColor(v, colors)) {
                    // Conflict found, we stop the task
                    return true;
                }
            } else if (colors[v] == colors[u]) {
                // Parent and adjacent are same color, it's a conflict
                return true;
            }
        }

        return false;
    }
}
