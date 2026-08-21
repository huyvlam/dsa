package mygraph;

import java.util.List;

public class MinimumSpanningTree<T> {
    private final double totalWeight;
    private final List<Edge> edges;

    public MinimumSpanningTree(double totalWeight, List<Edge> edges) {
        this.totalWeight = totalWeight;
        this.edges = edges;
    }

    public List<Edge> getEdges() {
        return edges;
    }

    public double getTotalWeight() {
        return totalWeight;
    }
}
