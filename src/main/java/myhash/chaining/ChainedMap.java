package myhash.chaining;

import myhash.HashUtil;

import java.util.Objects;

public class ChainedMap<K, V> {

    private static class Entry<K, V> {
        final K key;
        V value;
        Entry<K, V> next;

        Entry(K key, V value, Entry<K, V> next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Entry<K, V>[] entries;
    private double threshold;
    private int mask;
    private int size;

    private final int INIT_CAPACITY;
    private final double LOAD_FACTOR;

    private static final int DEFAULT_CAPACITY = 16;
    private static final double DEFAULT_LOAD_FACTOR = 0.75;

    public ChainedMap(int capacity, double factor) {
        if (capacity < 0) throw new IllegalArgumentException("Illegal capacity: " + capacity);

        INIT_CAPACITY = HashUtil.tableSize(capacity);
        LOAD_FACTOR = factor;
        entries = (Entry<K, V>[]) new Entry[INIT_CAPACITY];
        threshold = entries.length * LOAD_FACTOR;
        mask = entries.length - 1;
        size = 0;
    }

    public ChainedMap(int capacity) {
        this(capacity, DEFAULT_LOAD_FACTOR);
    }

    public ChainedMap() {
        this(DEFAULT_CAPACITY, DEFAULT_LOAD_FACTOR);
    }

    public void clear() {
        entries = (Entry<K, V>[]) new Entry[INIT_CAPACITY];
        threshold = entries.length * LOAD_FACTOR;
        mask = entries.length - 1;
        size = 0;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    @SuppressWarnings("unchecked")
    public void resize() {
        // 1. Double the current capacity
        int newCapacity = entries.length * 2;
        // Calculate new mask per new capacity
        int newMask = newCapacity - 1;
        // 2. Create a new array for entries
        Entry<K, V>[] newEntries = (Entry<K, V>[]) new Entry[newCapacity];

        // 3. Re-hash every entry
        for (int i = 0; i < entries.length; i++) {
            Entry<K, V> cur = entries[i];

            while (cur != null) {
                // Save next before we change it
                Entry<K, V> next = cur.next;

                // Calculate new index
                int newIndex = HashUtil.hash(cur.key) & newMask;

                // Set the list of new entries to current next
                cur.next = newEntries[newIndex];
                // We insert each entry to the head of new bucket
                // This reverse the order of elements in the old linked list
                newEntries[newIndex] = cur;

                // Continue to the next node
                cur = next;
            }
        }

        entries = newEntries;
        threshold = entries.length * LOAD_FACTOR;
        mask = entries.length - 1;
    }

    public V put(K key, V value) {
        int index = HashUtil.hash(key) & mask;

        Entry<K, V> head = entries[index];
        Entry<K, V> cur = head;

        while (cur != null) {
            if (Objects.equals(cur.key, key)) {
                V prevValue = cur.value;
                cur.value = value;
                return prevValue;
            }
            cur = cur.next;
        }

        Entry<K, V> node = new Entry<>(key, value, head);
        entries[index] = node;
        size++;

        if (size >= threshold) resize();

        return null;
    }

    public V get(K key) {
        int index = HashUtil.hash(key) & mask;
        Entry<K, V> cur = entries[index];

        while (cur != null) {
            if (Objects.equals(cur.key, key)) return cur.value;

            cur = cur.next;
        }

        return null;
    }

    public V remove(K key) {
        int index = HashUtil.hash(key) & mask;
        Entry<K, V> cur = entries[index];
        Entry<K, V> prev = null;

        while (cur != null) {
            if (Objects.equals(cur.key, key)) {
                V removed = cur.value;

                if (prev == null) entries[index] = cur.next;
                else prev.next = cur.next;

                size--;
                return removed;
            }
            prev = cur;
            cur = cur.next;
        }
        return null;
    }

    public boolean containsKey(K key) {
        int index = HashUtil.hash(key) & mask;
        Entry<K, V> cur = entries[index];

        while (cur != null) {
            if (Objects.equals(cur.key, key)) return true;
            cur = cur.next;
        }

        return false;
    }

    public boolean containsValue(V value) {
        for (int i = 0; i < entries.length; i++) {
            Entry<K, V> cur = entries[i];

            while (cur != null) {
                if (Objects.equals(cur.value, value)) return true;
                cur = cur.next;
            }
        }

        return false;
    }
}
