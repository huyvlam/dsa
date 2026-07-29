package myqueue;

import mymodel.Person;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MyPriorityQueueTest {
    private MyPriorityQueue<Person> pq;

    @BeforeEach
    public void setUp() {
        pq = new MyPriorityQueue<>(8, (p1, p2) -> Integer.compare(p1.age, p2.age));
    }

    @Test
    @DisplayName("Should add elements in sorted order by comparator")
    void testOffer() {
        assertNull(pq.peek());

        assertTrue(pq.offer(new Person("Nakamura", 24)));
        assertEquals("Nakamura", pq.peek().name, "Nakamura is at the top since he is older");

        assertTrue(pq.offer(new Person("Lamine", 18)));
        assertEquals("Lamine", pq.peek().name);
    }

    @Test
    @DisplayName("Should pop top element from the queue")
    void testPoll() {
        pq.offer(new Person("Nakamura", 24));
        pq.offer(new Person("Lamine", 18));
        pq.offer(new Person("Mbappe", 26));

        assertEquals("Lamine", pq.poll().name);
        assertEquals("Nakamura", pq.poll().name);
        assertEquals("Mbappe", pq.poll().name);

        assertNull(pq.peek());
    }

    @Test
    @DisplayName("Should recycle slots from removed elements")
    void testFreeSlotsRecycle() {
        pq.offer(new Person("Lamine", 18));
        pq.offer(new Person("Mbappe", 26));
        pq.offer(new Person("Nakamura", 24));

        pq.poll();

        assertDoesNotThrow(() -> pq.offer(new Person("Vozinha", 40)));

        pq.offer(new Person("Dembele", 27));
        pq.offer(new Person("Merino", 22));
        pq.offer(new Person("Sane", 30));
        pq.offer(new Person("Messi", 40));
        pq.offer(new Person("Son", 35));


        assertThrows(IllegalStateException.class, () -> pq.offer(new Person("Salah", 36)));
    }

    @Test
    @DisplayName("Should update an element and change its order based on new value")
    void testUpdate() {
        pq.offer(new Person("Son", 35));
        pq.offer(new Person("Dembele", 27));
        pq.offer(new Person("Merino", 22));
        pq.offer(new Person("Sane", 30));
        pq.offer(new Person("Messi", 40));

        assertEquals("Merino", pq.peek().name);

        pq.update(2, new Person("Lukaka", 32));
        assertEquals("Dembele", pq.peek().name);

        pq.update(0, new Person("Lamine", 18));
        assertEquals("Lamine", pq.peek().name);
    }

    @Test
    @DisplayName("Should remove an element by a given index")
    void testRemoveByIndex() {
        pq.offer(new Person("Dembele", 27));
        pq.offer(new Person("Lamine", 18));
        pq.offer(new Person("Mbappe", 26));
        pq.offer(new Person("Nakamura", 24));

        assertEquals("Lamine", pq.peek().name);

        pq.remove(1);
        assertEquals("Nakamura", pq.peek().name);

        pq.remove(3);
        assertEquals("Mbappe", pq.peek().name);
    }

    @Test
    @DisplayName("Should throw exceptions for invalid index and exceeding capacity")
    void testBoundaryExceptionGuards() {
        assertDoesNotThrow(() -> pq.poll(), "Poll should gracefully handle empty queue by returning null");

        assertThrows(IllegalArgumentException.class, () -> pq.update(0, new Person("Xaka", 25)), "Update inactive index should fail");
        assertThrows(IndexOutOfBoundsException.class, () -> pq.remove(15), "Remove out of bound index should fail");

        pq.offer(new Person("Dembele", 27));
        pq.offer(new Person("Xaka", 25));
        pq.remove(1);

        assertThrows(IllegalArgumentException.class, () -> pq.update(1, new Person("Son", 36)), "Update a removed index should fail");
    }
}
