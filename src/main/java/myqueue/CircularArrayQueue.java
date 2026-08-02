package myqueue;

import java.util.Arrays;
import java.util.NoSuchElementException;
import java.util.Objects;

public class CircularArrayQueue<E> {
    private final Object[] array;
    private final int capacity;

    private int size;
    private int front;
    private int rear;

    public CircularArrayQueue(int capacity) {
        this.capacity = capacity;
        array = new Object[capacity];
        size = 0;
        front = 0;
        rear = -1;
    }

    public void clear() {
        Arrays.fill(array, null);
        size = 0;
        front = 0;
        rear = -1;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    public boolean offer(E value) {
        if (size == array.length) return false;

        rear = (rear + 1) % array.length;
        array[rear] = value;
        size++;
        return true;
    }

    public boolean add(E value) {
        if (!offer(value)) {
            throw new IllegalStateException("Queue is full");
        }
        return true;
    }

    public E poll() {
        if (size == 0) return null;

        E polled = (E) array[front];
        array[front] = null;
        front = (front + 1) % array.length;
        size--;
        return polled;
    }

    public E remove() {
        E removed = poll();
        if (removed == null) {
            throw new NoSuchElementException("Queue is empty");
        }
        return removed;
    }

    public E peek() {
        return size == 0 ? null : (E) array[front];
    }

    public E element() {
        E value = peek();
        if (value == null) {
            throw new NoSuchElementException("Queue is empty");
        }
        return value;
    }

    public boolean contains(E value) {
        for (int i = 0; i < size; i++) {
            int index = (front + i) % array.length;
            if (Objects.equals(array[index], value)) {
                return true;
            }
        }
        return false;
    }
}
