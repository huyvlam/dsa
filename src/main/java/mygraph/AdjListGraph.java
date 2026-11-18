package mygraph;

import mydisjoint.DisjointSet;
import myqueue.CircularArrayQueue;
import mystack.ArrayListStack;
import myqueue.MyPriorityQueue;

import java.util.*;
import java.util.function.ToDoubleFunction;

public class AdjListGraph<V, E> {

    public record Edge<E>(
            int sourceId,
            int targetId,
            E data
    ) implements Comparable<Edge<E>> {
        @Override
        public int compareTo(Edge<E> other) {
            return Double.compare(((Number) this.data).doubleValue(), ((Number) other.data).doubleValue());
        }
    }

    public record RoadSegment(
            double baseDistance,
            double estimatedTime,
            int trafficCongestionLevel
    ) {}

    private static class DijkstraSPCost implements Comparable<DijkstraSPCost> {
        final int id;
        final double cost;

        DijkstraSPCost(int id, double cost) {
            this.id = id;
            this.cost = cost;
        }

        @Override
        public int compareTo(DijkstraSPCost other) {
            return Double.compare(this.cost, other.cost);
        }
    }

    public static class SingleShortestPath<V> {
        public final Map<V, Double> costs;
        public final Map<V, V> parents;

        public SingleShortestPath(Map<V, Double> costs, Map<V, V> parents) {
            this.costs = costs;
            this.parents = parents;
        }

        public double costTo(V target) {
            return costs.getOrDefault(target, Double.POSITIVE_INFINITY);
        }

        public List<V> pathTo(V target) {
            if (!costs.containsKey(target) || costs.get(target) == Double.POSITIVE_INFINITY) {
                return Collections.emptyList();
            }

            LinkedList<V> path = new LinkedList<>();
            V cur = target;

            while (cur != null) {
                path.addFirst(cur);
                cur = parents.get(cur);
            }

            return path;
        }
    }

    // map structures
    private final Map<V, Integer> vertexToId;
    private final List<V> idToVertex;

    // graph structures
    private final List<List<Edge<E>>> adjList;
    private final boolean isDirected;

    private final ToDoubleFunction<E> costExtractor = (edgeData -> ((Number) edgeData).doubleValue());

    public AdjListGraph(boolean isDirected) {
        this.isDirected = isDirected;
        this.vertexToId = new HashMap<>();
        this.idToVertex = new ArrayList<>();
        this.adjList = new ArrayList<>();
    }

    public int addVertex(V vertex) {
        if (vertexToId.containsKey(vertex)) {
            return vertexToId.get(vertex);
        }

        int id = idToVertex.size();
        vertexToId.put(vertex, id);
        idToVertex.add(vertex);
        adjList.add(new ArrayList<>());

        return id;
    }

    public void addEdge(V u, V v) {
        addEdge(u, v, (E) Double.valueOf(1.0));
    }

    public void addEdge(V u, V v, E data) {
        int uId = addVertex(u);
        int vId = addVertex(v);

        adjList.get(uId).add(new Edge<>(uId, vId, data));

        if (!isDirected) {
            adjList.get(vId).add(new Edge<>(vId, uId, data));
        }
    }

    public int getId(V vertex) {
        return vertexToId.getOrDefault(vertex, -1);
    }

    public V getVertex(int id) {
        if (id < 0 || id >= idToVertex.size()) {
            throw new IndexOutOfBoundsException("Invalid vertex ID: " + id);
        }
        return idToVertex.get(id);
    }


    /*
     ** TRAVERSAL
     */


    /*
     *  BFS traverse all connected vertices from a starting point
     */
    public List<V> bfs(V start) {
        int startId = getId(start);

        if (startId < 0 || startId >= adjList.size()) {
            return Collections.emptyList();
        }

        List<V> result = new ArrayList<>();
        int n = idToVertex.size();
        boolean[] visited = new boolean[n];
        CircularArrayQueue<Integer> queue = new CircularArrayQueue<>(n);

        queue.offer(startId);
        visited[startId] = true;

        while (!queue.isEmpty()) {
            int u = queue.poll();
            result.add(idToVertex.get(u));

            for (Edge<E> edge : adjList.get(u)) {
                int v = edge.targetId();

                if (!visited[v]) {
                    queue.offer(v);
                    visited[v] = true;
                }
            }
        }

        return result;
    }

    /*
     *  DFS Iterative traverse all vertices from a starting vertex
     *  (optimized method to avoid stack overflow error on large graph)
     */
    public List<V> dfsIterative(V start) {
        int startId = getId(start);

        if (startId < 0 || startId >= adjList.size()) {
            return Collections.emptyList();
        }

        int n = idToVertex.size();
        boolean[] visited = new boolean[n];
        List<V> result = new ArrayList<>();

        ArrayDeque<Integer> stack = new ArrayDeque<>(n);
        stack.push(startId);

        while (!stack.isEmpty()) {
            int u = stack.pop();

            if (!visited[u]) {
                visited[u] = true;
                result.add(idToVertex.get(u));

                List<Edge<E>> adjacents = adjList.get(u);

                // Process neighbors in reverse order so the first is on top of the stack
                for (int i = adjacents.size() - 1; i >= 0; i--) {
                    int v = adjacents.get(i).targetId();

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
    public List<V> dfsRecursive(V start) {
        int startId = getId(start);

        if (startId < 0 || startId >= adjList.size()) {
            return Collections.emptyList();
        }

        List<V> result = new ArrayList<>();
        boolean[] visited = new boolean[idToVertex.size()];

        dfsPreorder(startId, visited, result);

        return result;
    }

    /*
     *  DFS Recursive using Preorder
     */
    private void dfsPreorder(int id, boolean[] visited, List<V> result) {
        visited[id] = true;
        result.add(idToVertex.get(id));

        for (Edge<E> edge : adjList.get(id)) {
            int v = edge.targetId();

            if (!visited[v]) {
                dfsPreorder(v, visited, result);
            }
        }
    }


    /*
     ** CONNECTED COMPONENTS
     */


    public List<List<V>> connectedComponents() {
        if (isDirected) {
            return stronglyConnectedComponents();
        }
        return connectedComponentsUndirected();
    }

    /*
     *  Connected Components in undirected graph (BFS)
     */
    private List<List<V>> connectedComponentsUndirected() {
        if (isDirected) {
            return Collections.emptyList();
        }

        int n = idToVertex.size();

        if (n == 0) {
            return Collections.emptyList();
        }

        boolean[] visited = new boolean[n];
        List<List<V>> result = new ArrayList<>();

        // Loop thru all vertices
        for (int i = 0; i < n; i++) {
            if (!visited[i]) {
                List<V> component = new ArrayList<>();
                CircularArrayQueue<Integer> queue = new CircularArrayQueue<>(n);

                queue.offer(i);
                visited[i] = true;

                while (!queue.isEmpty()) {
                    int u = queue.poll();
                    component.add(idToVertex.get(u));

                    for (Edge<E> edge : adjList.get(u)) {
                        int v = edge.targetId();

                        if (!visited[v]) {
                            queue.offer(v);
                            visited[v] = true;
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
    private List<List<V>> stronglyConnectedComponents() {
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
        List<List<V>> result = new ArrayList<>();

        // Pop vertices one-by-one from finish stack and build component
        while (!finishStack.empty()) {
            int u = finishStack.pop();

            if (!visited[u]) {
                List<V> component = new ArrayList<>();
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
        for (Edge<E> edge : adjList.get(u)) {
            int v = edge.targetId();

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
                int v = edge.targetId();
                // U -> V becomes V -> U
                reverseAdj.get(v).add(u);
            }
        }

        return reverseAdj;
    }

    // DFS Pass 2 - Component Extraction
    private void buildComponent(int u, boolean[] visited, List<List<Integer>> tranposedAdj, List<V> component) {
        // Mark vertex as visited
        visited[u] = true;
        // Add vertex to the component
        component.add(idToVertex.get(u));

        for (int v : tranposedAdj.get(u)) {
            if (!visited[v]) {
                buildComponent(v, visited, tranposedAdj, component);
            }
        }
    }


    /*
     ** GRAPH CYCLE
     */


    public boolean hasCycle() {
        if (isDirected) {
            return hasCycleDirected();
        }
        return hasCycleUndirected();
    }

    /*
     *  Cycle in Directed Graph
     */
    private boolean hasCycleDirected() {
        if (!isDirected) {
            return false;
        }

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

    private boolean dfsCycleDirected(int u, int[] state) {
        // Set the current vertex to VISITING state
        state[u] = 1;

        // Loop thru all neighbors and check
        for (Edge<E> edge : adjList.get(u)) {
            int v = edge.targetId();

            // If neighbor is UNVISITED, we continue traversing the depth
            if (state[v] == 0) {
                // If a cycle is detected, stop and return true immediately
                if (dfsCycleDirected(v, state)) {
                    return true;
                }

            // If vertex is in VISITING state, yet we encounter it again
            // Then the path is looping
            } else if (state[v] == 1) {
                // We return true for cyclic path
                return true;
            }
        }

        // We mark the current vertex as VISITED
        state[u] = 2;
        return false;
    }

    /*
     *  Cycle in Undirected Graph
     */
    private boolean hasCycleUndirected() {
        if (isDirected) {
            return false;
        }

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
     *  DFS check for cycle in undirected graph
     */
    private boolean dfsCycleUndirected(int currentId, int parentId, boolean[] visited) {
        // Mark the current vertex as visited
        visited[currentId] = true;

        // Loop thru its neighbors and check
        for (Edge<E> edge : adjList.get(currentId)) {
            int neighborId = edge.targetId();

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


    /*
     ** SINGLE SOURCE SHORTEST PATH
     *  @desc: Shortest paths from a single source to all reachable vertices
     */


    public SingleShortestPath<V> dijkstraShortestPath(V start, V end) {
        return dijkstraShortestPath(start, end, costExtractor);
    }

    /*
     *  Dijkstra's Shortest Path (DFS)
     *
     *  startVertex:    the search starts here
     *  endVertex:      (optional) if provided, the search stops here
     *  @return:        1. paths from sourceId to all reachable vertices
     *                  2. path from sourceId to end vertex (if provided)
     */
    public SingleShortestPath<V> dijkstraShortestPath(V start, V end, ToDoubleFunction<E> extractor) {
        if (start == null) {
            throw new IllegalArgumentException("Start vertex cannot be null");
        }

        // Start our traversal at this point
        int startId = vertexToId.getOrDefault(start, -1);
        // If end vertex is present, exit our search early here
        int endId = (end != null) ? vertexToId.getOrDefault(end, -1) : -1;

        int n = idToVertex.size();
        // Boundary check
        if (startId < 0 || endId >= n) {
            return null;
        }

        // Track the smallest weight from the start to every other vertex
        double[] minCosts = new double[n];
        Arrays.fill(minCosts, Double.POSITIVE_INFINITY);

        // Track the parent (incoming vertex) of each edge along the path
        int[] prevNodes = new int[n];
        Arrays.fill(prevNodes, -1);

        // Set the start vertex weight to 0
        minCosts[startId] = 0;

        // MinHeap store hop edges (outgoing vertex and smallest computed weight)
        PriorityQueue<DijkstraSPCost> minPQ = new PriorityQueue<>();

        // We initialize min-heap w/ the start vertex and a weight of 0
        minPQ.offer(new DijkstraSPCost(startId, 0));

        // Min-heap maintains hop edges order by distance
        while (!minPQ.isEmpty()) {
            // Process the hop edge w/ smallest weight first
            DijkstraSPCost cur = minPQ.poll();
            int u = cur.id; // incoming vertex

            // Early exit if end vertex is found
            if (endId != -1 && u == endId) {
                break;
            }

            // If incoming distance is bigger than previously computed distance, we skip the calculation
            if (cur.cost > minCosts[u]) continue;

            // Loop thru every neighbor to compute distance
            for (Edge<E> edge : adjList.get(u)) {
                // Outgoing vertex
                int v = edge.targetId();
                // Edge weight
                double edgeCost = extractor.applyAsDouble((E) edge.data());
                // Newly computed weight
                double newCost = minCosts[u] + edgeCost;

                // We add the outgoing edge edgeWeight to the computed distance of incoming vertex
                // If the new sum is less than the previously computed distance of outgoing vertex
                if (newCost < minCosts[v]) {
                    // We update outgoing distance with the new sum
                    minCosts[v] = newCost;
                    // We set the parent of outgoing vertex (v) to incoming vertex (u)
                    prevNodes[v] = u;
                    // We add the new data to min-heap
                    minPQ.offer(new DijkstraSPCost(v, newCost));
                }
            }
        }

        // Convert the final dist[], parent[] to ShortestPath for path reconstruction
        return formatShortestPath(minCosts, prevNodes);
    }

    private SingleShortestPath<V> formatShortestPath(double[] minWeights, int[] prevNodes) {
        Map<V, Double> costs = new HashMap<>();
        Map<V, V> parents = new HashMap<>();

        for (int i = 0; i < prevNodes.length; i++) {
            costs.put(idToVertex.get(i), minWeights[i]);

            int parentId = prevNodes[i];
            if (parentId != -1) {
                parents.put(idToVertex.get(i), idToVertex.get(parentId));
            }
        }

        return new SingleShortestPath<>(costs, parents);
    }

    /*
     *  BFS Shortest Path (unweighted only)
     *
     *  startVertex:    the search starts here
     *  endVertex:      (optional) if provided, the search stops here
     *  @return:        1. paths from sourceId to all reachable vertices
     *                  2. path from sourceId to end vertex (if provided)
     */
    public SingleShortestPath<V> bfsShortestPath(V start, V end) {
        if (start == null) {
            throw new IllegalArgumentException("Start vertex cannot be null");
        }

        // Start our traversal at this point
        int startId = vertexToId.getOrDefault(start, -1);
        // If end vertex is present, exit our search early here
        int endId = (end != null) ? vertexToId.getOrDefault(end, -1) : -1;

        int n = idToVertex.size();
        // Boundary check
        if (startId < 0 || endId >= n) {
            return null;
        }

        // Track visited vertices
        boolean[] visited = new boolean[n];

        // Track edge hop distances
        double[] costs = new double[n];
        Arrays.fill(costs, Double.POSITIVE_INFINITY);

        // Track where each vertex comes from
        int[] prevNodes = new int[n];
        Arrays.fill(prevNodes, -1);

        // Queue processes vertices in the order they were pushed
        CircularArrayQueue<Integer> queue = new CircularArrayQueue<>(n);

        costs[startId] = 0; // Set distance of start vertex to 0
        visited[startId] = true; // Mark start vertex as visited
        queue.offer(startId); // Push start vertex into queue and begin processing

        while (!queue.isEmpty()) {
            int u = queue.poll();

            // Loop thru all neighbors and process each
            for (Edge<E> edge : adjList.get(u)) {
                int v = edge.targetId();

                // If neighbor is not yet visited, we proceed
                if (!visited[v]) {
                    visited[v] = true; // Mark neighbor as visited
                    prevNodes[v] = u; // Update where this neighbor comes from
                    costs[v] = costs[u] + 1; // Distance is optional for unweighted graph (but we keep it consistent)

                    // Early exit if end vertex is reached
                    if (v == endId) {
                        return formatShortestPath(costs, prevNodes);
                    }

                    queue.offer(v); // Push the neighbor into queue to precess
                }
            }
        }

        return formatShortestPath(costs, prevNodes);
    }


    /*
     ** ALL PAIRS SHORTEST PATH
     *  @desc: Compute the shortest distance between every pair of vertices in a graph
     */


    public double[][] allPairsShortestPath() {
        return allPairsShortestPath(costExtractor);
    }

    /*
     *  Floyd-Warshall All Pairs Shortest Path
     */
    public double[][] allPairsShortestPath(ToDoubleFunction<E> extractor) {
        int n = idToVertex.size();
        double[][] costMatrix = new double[n][n];

        // Initialize matrix
        for (int i = 0; i < n; i++) {
            Arrays.fill(costMatrix[i], Double.POSITIVE_INFINITY);
            costMatrix[i][i] = 0.0;
        }

        // Populate dist w/ direct edge weights
        for (int u = 0; u < n; u++) {
            for (Edge<E> edge : adjList.get(u)) {
                int v = edge.targetId();
                // In case of parallel edges, use min weight
                costMatrix[u][v] = Math.min(costMatrix[u][v], extractor.applyAsDouble(edge.data()));
            }
        }

        // Intermediate vertex (k MUST be the outer loop)
        for (int k = 0; k < n; k++) {
            // Source vertex
            for (int i = 0; i < n; i++) {
                // Destination vertex
                for (int j = 0; j < n; j++) {
                    if (costMatrix[i][k] != Double.POSITIVE_INFINITY && costMatrix[k][j] != Double.POSITIVE_INFINITY) {
                        if (costMatrix[i][k] + costMatrix[k][j] < costMatrix[i][j]) {
                            // If intermediate (i -> k -> j) is shorter than direct (i -> j)
                            // then we update dist[i][j] w/ the shorter distance
                            costMatrix[i][j] = costMatrix[i][k] + costMatrix[k][j];
                        }
                    }
                }
            }
        }

        // Check for negative weight cycles
        for (int i = 0; i < n; i++) {
            if (costMatrix[i][i] < 0) {
                throw new IllegalStateException("Graph contains a negative weight cycle.");
            }
        }

        return costMatrix;
    }


    /*
     ** TOPOLOGICAL SORT
     *  @desc: Linear Order of Vertices
     *  1. Directed graph only
     *  2. No loop nor cycle
     *  3. Vertex is pushed to stack after we reach the bottom (no more adjacent nodes)
     *  4. Topo order must have the exact same number of vertices
     *  5. Graph can have more than one topo orders
     */


    /*
     *  DFS Topological Sort
     */
    public List<V> dfsTopologicalSort() {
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

        List<V> result = new ArrayList<>();

        // Pop vertices from stack to create a reverse postorder
        while (!stack.empty()) {
            result.add(idToVertex.get(stack.pop()));
        }

        return result;
    }

    /*
     *  Postorder DFS Topological Sort
     */
    private void dfsTopologicalSort(int curId, boolean[] visited, ArrayListStack<Integer> stack) {
        // Mark the vertex as visited
        visited[curId] = true;

        // Loop thru the vertex's neighbors
        for (Edge<E> edge : adjList.get(curId)) {
            int neighborId = edge.targetId();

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
     *  Kahn's Topological Sort (BFS)
     *  1. Count incoming dependencies (in-degrees) for each vertex.
     *  2. Immediately process vertex with zero in-degree (no dependencies).
     */
    public List<V> kahnTopologicalSort() {
        if (!isDirected) {
            return Collections.emptyList();
        }

        int n = idToVertex.size();
        // Track the in-degrees (incoming dependencies) for each vertex
        int[] inDegrees = new int[n];

        // 1. Count the in-degrees for each vertex
        for (int i = 0; i < n; i++) {
            // All adjacent nodes have incoming dependency
            for (Edge<E> edge : adjList.get(i)) {
                int neighborId = edge.targetId();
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

        List<V> result = new ArrayList<>();

        // BFS traversal
        while (!queue.isEmpty()) {
            // Process the vertex with zero in-degree
            int curId = queue.poll();

            // Add the popped vertex to the linear order
            result.add(idToVertex.get(curId));

            // 3. Visit all neighbors
            for (Edge<E> edge : adjList.get(curId)) {
                int neighborId = edge.targetId();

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
     ** MINIMUM SPANNING TREE/FOREST
     *  1. Only undirected and fully connected graph
     *  2. Edges = V - 1, the number of edges must be exactly one less than vertices
     *  3. MST is acyclic
     *  4. MST fully connects all vertices
     */


    public record MinimumSpanningTree<E>(
            double totalCost,
            List<Edge<E>> edges
    ) {}

    public MinimumSpanningTree<E> kruskalMST() {
        return kruskalMST(costExtractor);
    }

    /*
     *  Kruskal's Minimum Spanning Tree (count edges)
     */
    public MinimumSpanningTree<E> kruskalMST(ToDoubleFunction<E> extractor) {
        List<MinimumSpanningTree<E>> msf = kruskalMSF(extractor);
        int n = idToVertex.size();

        // Safely check if msf contains exactly one tree that spans all vertices (n - 1 edges)
        if (msf.size() != 1 || msf.getFirst().edges().size() != n - 1) {
            return new MinimumSpanningTree<>(0, Collections.emptyList());
        }

        return msf.getFirst();
    }

    public List<MinimumSpanningTree<E>> kruskalMSF() {
        return kruskalMSF(costExtractor);
    }

    /*
     *  Kruskal's Minimum Spanning Forest - Span all disconnected components and create subgraph for each
     */
    public List<MinimumSpanningTree<E>> kruskalMSF(ToDoubleFunction<E> extractor) {
        // Ensure the graph is undirected
        if (isDirected) {
            return Collections.emptyList();
        }

        int n = idToVertex.size();
        MyPriorityQueue<Edge<E>> minHeap = new MyPriorityQueue<>(n, (a, b) -> {
            double costA = extractor.applyAsDouble(a.data());
            double costB = extractor.applyAsDouble(b.data());
            return Double.compare(costA, costB);
        });

        // Span all vertices to check isolated components (spanning forest)
        for (int u = 0; u < n; u++) {
            // Collect unique edges
            for (Edge<E> edge : adjList.get(u)) {
                // Ensure we add each edge only once
                if (u < edge.targetId()) {
                    minHeap.offer(edge);
                }
            }
        }

        // Group components into sets of connected vertices
        DisjointSet ds = new DisjointSet(n);
        // Store the edges that have been processed
        List<Edge<E>> msEdges = new ArrayList<>();

        // Process unique edges in weight order
        while (!minHeap.isEmpty()) {
            // Process the edge with the least weight first
            Edge<E> minEdge = minHeap.poll();
            int u = minEdge.targetId();
            int v = minEdge.sourceId();

            // Ensure the two vertices are not in the same set
            if (!ds.connected(u, v)) {
                // We put both vertices into the same set
                ds.union(u, v);
                // Save the edge so we can create component map later
                msEdges.add(minEdge);
            }
        }

        // Group edges by their root vertex (group leader)
        Map<Integer, List<Edge<E>>> componentMap = new HashMap<>();

        for (Edge<E> msEdge : msEdges) {
            int root = ds.find(msEdge.sourceId());

            // We put edges in the same set under their root vertex
            componentMap.computeIfAbsent(root, k -> new ArrayList<>()).add(msEdge);
        }

        // Generate spanning forest from the component map
        List<MinimumSpanningTree<E>> msf = new ArrayList<>();

        for (List<Edge<E>> componentEdges : componentMap.values()) {
            double totalCost = componentEdges.stream().mapToDouble(componentEdge -> extractor.applyAsDouble(componentEdge.data())).sum();
            msf.add(new MinimumSpanningTree<E>(totalCost, componentEdges));
        }

        return msf;
    }

    public MinimumSpanningTree<E> primMST() {
        return primMST(costExtractor);
    }

    /*
     *  Prim's Minimum Spanning Tree (count vertices)
     */
    public MinimumSpanningTree<E> primMST(ToDoubleFunction<E> extractor) {
        List<MinimumSpanningTree<E>> msf = primMSF();
        int n = idToVertex.size();

        // Safely check if msf contains exactly one tree that spans all vertices (n - 1 edges)
        if (msf.size() != 1 || msf.getFirst().edges().size() != n - 1) {
            return new MinimumSpanningTree<>(0, Collections.emptyList());
        }

        return msf.getFirst();
    }

    public List<MinimumSpanningTree<E>> primMSF() {
        return primMSF(costExtractor);
    }

    /*
     *  Prim's Minimum Spanning Forest
     */
    public List<MinimumSpanningTree<E>> primMSF(ToDoubleFunction<E> extractor) {
        // Ensure the graph is undirected
        if (isDirected) {
            return Collections.emptyList();
        }

        int n = idToVertex.size();
        List<MinimumSpanningTree<E>> msf = new ArrayList<>();
        boolean[] visited = new boolean[n];

        // For spanning forest, we iterate all vertices
        for (int u = 0; u < n; u++) {
            // 1. Start at any vertex for spanning tree
            if (!visited[u]) {
                // 2. Mark vertex as visited
                visited[u] = true;

                MyPriorityQueue<Edge<E>> minHeap = new MyPriorityQueue<>(n, (a, b) -> {
                    double costA = extractor.applyAsDouble(a.data());
                    double costB = extractor.applyAsDouble(b.data());
                    return Double.compare(costA, costB);
                });

                // 3. Collect all outgoing edges for this vertex
                for (Edge<E> outerEdge : adjList.get(u)) {
                    minHeap.offer(outerEdge);
                }

                // Store all connected edges of the component
                List<Edge<E>> componentEdges = new ArrayList<>();
                double totalCost = 0;

                // 4. Greedy loop process the edges in weight order
                while (!minHeap.isEmpty()) {
                    // Process the edge w/ the least weight
                    Edge<E> minEdge = minHeap.poll();
                    int v = minEdge.targetId();

                    // Skip the rest if we already visited this vertex
                    if (visited[v]) {
                        continue;
                    }

                    // Mark vertex as visited
                    visited[v] = true;
                    // Save the edge so we can create MST later
                    componentEdges.add(minEdge);
                    // Accumulate MST total weight
                    totalCost += extractor.applyAsDouble(minEdge.data());

                    // We continue DFS down the tree
                    for (Edge<E> expandEdge : adjList.get(v)) {
                        // We add expand edge to min-heap only if the targetId is not yet visited
                        if (!visited[expandEdge.targetId()]) {
                            minHeap.offer(expandEdge);
                        }
                    }
                }

                // Generate MST only if it is valid (contain edges)
                if (!componentEdges.isEmpty()) {
                    msf.add(new MinimumSpanningTree<>(totalCost, componentEdges));
                }
            }
        }

        return msf;
    }


    /*
     ** BIPARTITE
     *  1.  Vertices can be separated into 2 different sets
     *  2.  Vertices of same set cannot connect to each other
     *  3.  A vertex can only connect to another vertex from other set
     *  4.  Undirected only
     */


    /*
     *  Check is the vertices can be separated into 2 distinct sets
     *  @return: true if two separate sets can be created, false otherwise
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
            // Assign a color to current vertex
            colors[i] = 1;
            queue.offer(i);

            while (!queue.isEmpty()) {
                int u = queue.poll();

                for (Edge<E> edge : adjList.get(u)) {
                    int v = edge.targetId();

                    if (colors[v] == 0) {
                        // Adjacent is uncolored, we assign the opposite color
                        colors[v] = -colors[u];
                        queue.offer(v);
                    } else if (colors[v] == colors[u]) {
                        // Parent and adjacent are same color, it's a conflict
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
            if (checkSameColor(i, colors)) {
                // Parent & adjacent are same color, graph is not bipartite
                return false;
            }
        }

        return true;
    }

    /*
     *  Compare the color of a vertex against its adjacents
     *
     *  @return: true if parent & adjacent are same color
     */
    private boolean checkSameColor(int u, int[] colors) {
        // Loop thru adjacents and assign color
        for (Edge<E> edge : adjList.get(u)) {
            int v = edge.targetId();

            if (colors[v] == 0) {
                colors[v] = -colors[u];
                // Adjacent is uncolored, we check recursively w/ color opposite of parent
                if (checkSameColor(v, colors)) {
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
