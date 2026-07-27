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
    void testInsertAndSearch() {
        trie.insert("ant");
        trie.insert("antic");

        assertTrue(trie.searchWord("ant"));
        assertFalse(trie.searchWord("anti"), "Search only looks for a complete word");
        assertTrue(trie.searchWord("antic"));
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
    void testFindWordsWithPrefix() {
        List<String> words = Arrays.asList("apple", "application", "apron");
        for (String word : words) {
            trie.insert(word);
        }

        assertLinesMatch(words, trie.findWordsWithPrefix("ap"));
    }
}