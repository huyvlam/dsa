package myhash.probing.mono;

import myhash.HashUtil;
import myhash.probing.HashNode;

import java.util.Objects;

public abstract class MonoFlatMap<K, V> {
    protected HashNode<K, V>[] tableOfNodes;
    protected double threshold;
    protected int mask; // used in combination w/ `HashUtil.hash()` to ensure positive output
    protected int size;

    private long totalOperations;
    private long totalSearches; // total number of searches before an empty (null) slot is found
    private long totalStorageDistance; // total number of slots skipped over (from the orig hash index) before we find the first one that can be reused

    protected final int INIT_CAPACITY;
    protected final double LOAD_FACTOR;

    abstract int nextIndex(int orig, int gap, int mask);

    public MonoFlatMap(int capacity, double factor) {
        if (capacity < 0) throw new IllegalArgumentException("Illegal capacity: " + capacity);

        INIT_CAPACITY = HashUtil.tableSize(capacity);
        LOAD_FACTOR = factor;
        tableOfNodes = new HashNode[INIT_CAPACITY];
        threshold = tableOfNodes.length * LOAD_FACTOR;
        mask = tableOfNodes.length - 1;
        size = 0;
        totalSearches = 0;
        totalOperations = 0;
        totalStorageDistance = 0;
    }

    public void clear() {
        tableOfNodes = new HashNode[INIT_CAPACITY];
        threshold = tableOfNodes.length * LOAD_FACTOR;
        mask = tableOfNodes.length - 1;
        size = 0;
        totalSearches = 0;
        totalOperations = 0;
        totalStorageDistance = 0;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int size() {
        return size;
    }

    /**
     * Note: Tombstone incur a lookup cost for get call due to longer probe sequence
     */
    public V get(K key) {
        int orig = HashUtil.hash(key) & mask;
        int gap = 1;
        int index = orig;

        while (tableOfNodes[index] != null && gap <= tableOfNodes.length) {
            HashNode<K, V> cur = tableOfNodes[index];

            if (!cur.deleted && Objects.equals(cur.key, key)) {
                recordMetrics(gap, gap);
                return cur.value;
            }
            index = nextIndex(orig, gap, mask);
            gap++;
        }
        recordMetrics(gap, gap);

        return null;
    }

    public V put(K key, V value) {
        // Check right away for resize to avoid infinite probe loop
        if (size >= threshold) {
            resize();
        }

        V result = probe(key, value, tableOfNodes);
        // New entry inserted, we increment the size
        if (result == null) {
            size++;
        }

        return result;
    }

    protected void resize() {
        int newCapacity = tableOfNodes.length * 2;
        HashNode<K, V>[] newTable = (HashNode<K, V>[]) new HashNode[newCapacity];

        for (HashNode<K, V> cur : tableOfNodes) {
            // Tombstone Purging - filter out deleted nodes for garbage collection
            if (cur != null && !cur.deleted) {
                // Find available slots in new table to insert data
                probe(cur.key, cur.value, newTable);
            }
        }

        // Data transfer completed successfully, now we replace current table w/ the new one
        tableOfNodes = newTable;
        threshold = tableOfNodes.length * LOAD_FACTOR;
        mask = tableOfNodes.length - 1;
    }

    /**
     * Note: Tombstone performs well for quadratic probe and double hash
     */
    public V remove(K key) {
        int orig = HashUtil.hash(key) & mask;
        int gap = 1;
        int index = orig;

        while (tableOfNodes[index] != null && gap <= tableOfNodes.length) {
            HashNode<K, V> cur = tableOfNodes[index];

            if (!cur.deleted && Objects.equals(cur.key, key)) {
                V removed = cur.value;
                cur.deleted = true;
                cur.key = null;
                cur.value = null;
                size--;
                recordMetrics(gap, gap);

                return removed;
            }
            index = nextIndex(orig, gap, mask);
            gap++;
        }
        recordMetrics(gap, gap);

        return null;
    }

    public boolean containsKey(K key) {
        int orig = HashUtil.hash(key) & mask;
        int gap = 1;
        int index = orig;

        while (tableOfNodes[index] != null && gap <= tableOfNodes.length) {
            HashNode<K, V> cur = tableOfNodes[index];

            if (!cur.deleted && Objects.equals(cur.key, key)) {
                recordMetrics(gap, gap);
                return true;
            }
            index = nextIndex(orig, gap, mask);
            gap++;
        }
        recordMetrics(gap, gap);

        return false;
    }

    public boolean containsValue(V value) {
        for (HashNode<K, V> node : tableOfNodes) {
            if (node != null && !node.deleted && Objects.equals(node.value, value)) {
                return true;
            }
        }
        return false;
    }

    // Compute the probing search average before data is inserted
    public double searchAverage() {
        return totalOperations == 0 ? 0 : (double) totalSearches / totalOperations;
    }

    // Compute the average gap reduced from array clustering
    public double storageAverage() {
        return totalOperations == 0 ? 0 : (double) totalStorageDistance / totalOperations;
    }

    // Probe the array to find next available slot for the colliding key
    protected V probe(K key, V value, HashNode<K, V>[] table) {
        int tableLength = table.length; // retrieve table length once and cache it
        int tableMask = tableLength - 1; // ensure the number is positive always
        int origIndex = HashUtil.hash(key) & tableMask;
        int gap = 1; // initialize the search distance w/ 1

        int index = origIndex;
        int deletedIndex = -1;
        int deletedGap = -1; // track the gap where tombstone is seen

        // Ensure the table is not full/corrupted before scanning available slot
        while (gap <= tableLength) {
            HashNode<K, V> cur = table[index];

            // Found empty slot, we stop the loop and continue to insertion
            if (cur == null) break;

            // Found existing key, we update the entry w/ new value
            if (!cur.deleted && Objects.equals(cur.key, key)) {
                V prevValue = cur.value;
                cur.value = value;
                recordMetrics(gap, gap);

                // Return the old value after updating the entry
                return prevValue;
            }

            // Found tombstone, we save it for Lazy Substitution
            // For now we keep looping until an empty slot is found
            if (cur.deleted && deletedIndex == -1) {
                deletedIndex = index;
                deletedGap = gap; // keep track of the actual slot being used (not the search distance)
            }

            // Found hash collision, we compute the next probe index
            index = nextIndex(origIndex, gap, tableMask);
            gap++;
        }

        // Lazy Substitution - use the tombstone we found earlier
        if (deletedIndex != -1) {
            HashNode<K, V> reuse = table[deletedIndex];
            reuse.key = key;
            reuse.value = value;
            reuse.deleted = false;
            recordMetrics(gap, deletedGap);

            return null;
        }

        // Insert new entry into the empty slot
        if (table[index] == null) {
            table[index] = new HashNode<K, V>(key, value);
            recordMetrics(gap, gap);

            return null;
        }

        // All slots are checked but none available
        throw new IllegalStateException("Capacity is exceeded");
    }

    // Store these performance metrics for statistical analysis and benchmark testing
    protected void recordMetrics(int searchGap, int storageGap) {
        totalSearches += searchGap;
        totalStorageDistance += storageGap;
        totalOperations++;
    }
}
