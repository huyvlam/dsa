package mygraph;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class ShortestPath<T> {
    public final Map<T, Double> distances;
    public final Map<T, T> parentNodes;

    public ShortestPath(Map<T, Double> distances, Map<T, T> parentNodes) {
        this.distances = distances;
        this.parentNodes = parentNodes;
    }

    public double getDistanceTo(T target) {
        return distances.getOrDefault(target, Double.POSITIVE_INFINITY);
    }

    public List<T> getPathTo(T target) {
        if (!distances.containsKey(target) || distances.get(target) == Double.POSITIVE_INFINITY) {
            return Collections.emptyList();
        }

        LinkedList<T> path = new LinkedList<>();
        T cur = target;

        while (cur != null) {
            path.addFirst(cur);
            cur = parentNodes.get(cur);
        }

        return path;
    }
}
