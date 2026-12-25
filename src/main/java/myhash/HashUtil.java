package myhash;

public class HashUtil {
    /**
     * Compute a hash index for a given key
     *
     * @param key   key to be converted
     * @return      an index well spread out to minimize clustering
     * @param <K>   key type (string, number, object, etc.)
     */
    public static <K> int hash(K key) {
        int hash = (key == null) ? 0 : key.hashCode();

        // mix up bits for even distribution (minimize clustering)
        hash = hash ^ (hash >>> 16);

        // `0x7FFFFFFF` - ensures the hash is positive
//        return (hash & 0x7FFFFFFF) % size; // since we enforce the power of 2, this step is redundant

        // & (size - 1) optimize mod % size (MUST be a power of 2)
        return hash;
    }

    /**
     * Compute a positive odd number based on Power of 2 table size
     *
     * @param key   the key to be converted
     * @return      a prime number to be used as the jump size in double hash method
     * @param <K>   key type
     */
    public static <K> int stride(K key) {
        int hash = key == null ? 0 : key.hashCode();

        // `& 0x7FFFFFFF` - clears sign bit and ensure a positive output number
        // `| 1` - ensure the output number is odd since we use Power of 2 table size
        return ((hash & 0x7FFFFFFF) % 32) | 1;
    }

    /**
     * Check and return a Power of 2 table size
     *
     * @param size  the original table size
     * @return      new table size based on Power of 2
     */
    public static int tableSize(int size) {
        if ((size & (size - 1)) == 0) return size;

        int cap = size - 1;
        cap |= cap >>> 1;
        cap |= cap >>> 2;
        cap |= cap >>> 4;
        cap |= cap >>> 8;
        cap |= cap >>> 16;

        return (cap < 0) ? 1 : cap + 1;
    }
}
