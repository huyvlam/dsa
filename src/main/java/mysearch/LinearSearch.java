package mysearch;

import myutil.ComparatorUtil;

import java.util.Comparator;

/**
 * Pairwise comparison linear search for unsorted array
 */
public class LinearSearch {
    /**
     * Find the index of given data in the unsorted array
     *
     * @param arr   array of unsorted elements to search
     * @param value target element to look for
     * @param lo    lower bound must be equal/greater than 0 and less than upper bound
     * @param hi    upper bound must be less than the array size
     * @param comp  custom comparator for generics, or natural order for Comparables
     * @return      the position where the given data is found, or -1 if not found
     * @param <E>   type of element stored in the array
     */
    public static <E> int findIndex(E[] arr, E value, int lo, int hi, Comparator<? super E> comp) {
        if (arr == null || value == null || hi < lo) return -1;

        int n = hi - lo + 1;

        Comparator<? super E> safeComp = ComparatorUtil.nullsLastComparator(comp);
        int i = lo;

        if (n % 2 == 1) {
            if (arr[lo] != null && safeComp.compare(arr[lo], value) == 0) return lo;
            i = lo + 1;
        }

        while (i < n - 1) {
            if (arr[i] != null && safeComp.compare(arr[i], value) == 0) return i;
            if (arr[i + 1] != null && safeComp.compare(arr[i + 1], value) == 0) return i + 1;

            i += 2;
        }

        return -1;
    }

    public record Pair<T>(
            T min, T max
    ) {}

    /**
     * Search for min/max elements in the unsorted array
     *
     * @param arr   array of unsorted elements to search
     * @param lo    lower bound must be equal/greater than 0 and less than upper bound
     * @param hi    upper bound must be less than the array size
     * @param comp  custom comparator for generics, or natural order for Comparables
     * @return      Pair<E> with min/max field
     * @param <E>   type of element stored in the array
     */
    public static <E> Pair<E> findMinMax(E[] arr, int lo, int hi, Comparator<? super E> comp) {
        if (arr == null || hi < lo) return null;

        int n = hi - lo + 1;

        Comparator<? super E> safeComp = ComparatorUtil.nullsLastComparator(comp);
        E min = null;
        E max = null;
        int i;

        // Initialize min/max
        if (n % 2 == 0) { // if number of elements are even
            if (safeComp.compare(arr[lo], arr[lo + 1]) > 0) {
                min = arr[lo + 1];
                max = arr[lo];
            } else {
                min = arr[lo];
                max = arr[lo + 1];
            }
            i = lo + 2;
        } else {
            min = max = arr[lo];
            i = lo + 1;
        }

        // compare in pair
        while (i < n - 1) {
            if (safeComp.compare(arr[i], arr[i + 1]) > 0) {
                if (safeComp.compare(arr[i], max) > 0) {
                    max = arr[i];
                }
                if (safeComp.compare(arr[i+ 1], min) < 0) {
                    min = arr[i + 1];
                }
            } else {
                if (safeComp.compare(arr[i + 1], max) > 0) {
                    max = arr[i + 1];
                }
                if (safeComp.compare(arr[i], min) < 0) {
                    min = arr[i];
                }
            }
            i += 2;
        }

        return new Pair<>(min, max);
    }
}
