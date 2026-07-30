package mytrie;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TrieTest {
    Trie trie;

    @BeforeEach
    void setUp() {
        trie = new Trie();
    }

    @Test
    @DisplayName("Should add and search a complete word in the trie")
    void testInsertAndSearchWord() {
        trie.insert("ant");
        trie.insert("antic");

        assertTrue(trie.search("ant"));
        assertFalse(trie.search("anti"), "Search returns true only for complete word");
        assertTrue(trie.search("antic"));
    }

    @Test
    @DisplayName("Should return true if a prefix or part of a word is found")
    void testStartsWith() {
        trie.insert("ant");
        trie.insert("antic");

        assertTrue(trie.startsWith("an"));
        assertTrue(trie.startsWith("anti"));
        assertFalse(trie.startsWith("and"));
    }

    @Test
    @DisplayName("Should find and return all possible matches to a prefix")
    void testGetWordsWithPrefix() {
        List<String> words = Arrays.asList("apple", "application", "apron");
        for (String word : words) {
            trie.insert(word);
        }

        assertLinesMatch(words, trie.getWordsWithPrefix("ap"));
    }

    @Test
    @DisplayName("Should return true if exact matches are found for wild card search")
    void testFindWordsWithWildcardSearch() {
        List<String> words = Arrays.asList("apple", "application", "apron");
        for (String word : words) {
            trie.insert(word);
        }

        assertTrue(trie.searchWithWildcard("ap..."), "Matches: apple, apron");
        assertTrue(trie.searchWithWildcard("app.."), "Matches apple");
        assertTrue(trie.searchWithWildcard(".pplic.tion"), "Matches application");
        assertFalse(trie.searchWithWildcard(".p.."), "Matches none in the list");
    }

    @Test
    @DisplayName("Should delete a word from the trie")
    void testDeleteWord() {
        List<String> words = Arrays.asList("apple", "apply", "apron", "app");
        for (String word : words) {
            trie.insert(word);
        }

        assertTrue(trie.search("app"));
        assertTrue(trie.delete("app"), "app is deleted");
        assertFalse(trie.search("app"), "app is no longer marked as a word");
        assertTrue(trie.startsWith("app"), "app is now a prefix");

        assertTrue(trie.delete("apply"), "apply is deleted");
        assertFalse(trie.search("apply"));
        assertTrue(trie.search("apple"));
    }

    @Test
    @DisplayName("Should return top-K words sorted by frequency")
    void testGetTopKWithPrefix() {
        trie.insert("apple", 10);
        trie.insert("apartment", 8);
        trie.insert("polychromatic", 3);
        trie.insert("app", 5);
        trie.insert("application", 2);

        List<String> top2 = trie.getTopKWithPrefix("ap", 2);
        assertEquals(Arrays.asList("apple", "apartment"), top2, "Return exactly 2 matches");

        // there's less matching results than expected
        List<String> top10 = trie.getTopKWithPrefix("ap", 10);
        assertEquals(Arrays.asList("apple", "apartment", "app", "application"), top10, "Return all matches there are");

        // remove the highest frequency word should change the results
        assertTrue(trie.delete("apple"));
        List<String> top2AfterDelete = trie.getTopKWithPrefix("ap", 2);
        assertEquals(Arrays.asList("apartment", "app"), top2AfterDelete);

        // edge cases: non-existent prefix and invalid K
        assertTrue(trie.getTopKWithPrefix("xyz", 5).isEmpty());
        assertTrue(trie.getTopKWithPrefix("app", 0).isEmpty());
        assertTrue(trie.getTopKWithPrefix("app", -1).isEmpty());
    }
}