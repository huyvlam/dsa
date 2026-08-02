/*
 * Priority Queue
 * + Use binary heap as the engine for maintaining order
 * + Use registry list as actual storage for entries
 * + Use inverse map to bridge between heap and registry
 * + Use free slots to keep track of released spaces
 * + Use comparable rather than allow generic equal comparison to avoid runtime error
 */

package myqueue;

import myheap.IndexComparator;
import myheap.MinBinaryHeap;
import myheap.PositionTracker;

import java.util.Arrays;
import java.util.Comparator;

// Comparable is preferred over generic <E> to avoid equal comparison
public class MyPriorityQueue<E extends Comparable<? super E>> {
    private final MinBinaryHeap heap;
    private final Object[] registry;
    private final int[] inverseMap;
    private final int[] freeSlots;
    private final Comparator<? super E> comparator;

    private final IndexComparator indexComparator;
    private final PositionTracker positionTracker;

    private int size;
    private int freeSlotIndex = -1;

    @SuppressWarnings("unchecked")
    public MyPriorityQueue(int capacity, Comparator<? super E> comparator) {
        heap = new MinBinaryHeap(capacity);
        registry = new Object[capacity];
        inverseMap = new int[capacity];
        freeSlots = new int[capacity];
        size = 0;
        this.comparator = comparator;

        indexComparator = (indexA, indexB) -> this.comparator.compare((E) registry[indexA], (E) registry[indexB]);
        positionTracker = ((elementIndex, heapPosition) -> inverseMap[elementIndex] = heapPosition);

        Arrays.fill(inverseMap, -1);
    }

    public MyPriorityQueue(int capacity) {
        this(capacity, Comparator.naturalOrder());
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public boolean offer(E element) {
        if (size >= registry.length) {
            throw new IllegalStateException("Queue is full");
        }

        int newIndex = (freeSlotIndex >= 0) ? freeSlots[freeSlotIndex--] : size;
        registry[newIndex] = element;
        size++;

        heap.insert(newIndex, indexComparator, positionTracker);
        return true;
    }

    public E poll() {
        if (size <= 0) {
            return null;
        }

        int removedIndex = heap.pop(indexComparator, positionTracker);

        E polled = (E) registry[removedIndex];
        registry[removedIndex] = null;
        inverseMap[removedIndex] = -1;

        freeSlots[++freeSlotIndex] = removedIndex;
        size--;

        return polled;
    }

    public void update(int index, E newElement) {
        if (index < 0 || index >= registry.length || inverseMap[index] == -1) {
            throw new IllegalArgumentException("Element not found at index: " + index);
        }

        registry[index] = newElement;

        heap.changeKey(inverseMap[index], indexComparator, positionTracker);
    }

    public void remove(int index) {
        if (index < 0 || index >= registry.length || inverseMap[index] == -1) {
            throw new IndexOutOfBoundsException("Element not found at index: " + index);
        }

        heap.deleteKey(inverseMap[index], indexComparator, positionTracker);

        registry[index] = null;
        inverseMap[index] = -1;
        freeSlots[++freeSlotIndex] = index;
        size--;
    }

    @SuppressWarnings("unchecked")
    public E peek() {
        if (size == 0) return null;

        int topIndex = heap.peek();

        return (topIndex >= 0) ? (E) registry[topIndex] : null;
    }
}
