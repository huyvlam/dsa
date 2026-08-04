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

        // Loop thru all nodes and check their neighbors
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

        // Loop thru all the nodes and check their neighbors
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
}
