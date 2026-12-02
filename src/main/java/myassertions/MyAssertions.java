package myassertions;

import java.util.List;

public class MyAssertions {
    /*
     *  Assert 'first' arg appears before 'second' arg in the list
     */
    public static <T> void assertBefore(List<T> list, T first, T second) {
        int index1 = list.indexOf(first);
        int index2 = list.indexOf(second);

        if (index1 == -1 || index2 == -1 || index1 >= index2) {
            throw new AssertionError("Dependency violation: " + first + " should appear before " + second);
        }
    }
}
