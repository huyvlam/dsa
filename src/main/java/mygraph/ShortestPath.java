package mygraph;

import mystack.MyStack;

import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

public class ShortestPath<T> {
    public final Map<T, Double> distances;
    public final Map<T, T> prevNodes;

    public ShortestPath(Map<T, Double> distances, Map<T, T> prevNodes) {
        this.distances = distances;
        this.prevNodes = prevNodes;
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
            cur = prevNodes.get(cur);
        }

        return path;
    }
}
