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
    void testFindWordsWithPrefix() {
        List<String> words = Arrays.asList("apple", "application", "apron");
        for (String word : words) {
            trie.insert(word);
        }

        assertLinesMatch(words, trie.findWordsWithPrefix("ap"));
    }

    @Test
    @DisplayName("Should return true if exact matches are found for wild card search")
    void testFindWordsWithWildcardSearch() {
        List<String> words = Arrays.asList("apple", "application", "apron");
        for (String word : words) {
            trie.insert(word);
        }

        assertTrue(trie.searchWithWildcard("ap..."));
        assertTrue(trie.searchWithWildcard("app.."));
        assertTrue(trie.searchWithWildcard(".pplic.tion"));
        assertFalse(trie.searchWithWildcard(".p.."));
    }

    @Test
    @DisplayName("Should delete a word from the trie")
    void testDeleteWord() {
        List<String> words = Arrays.asList("apple", "apply", "apron", "app");
        for (String word : words) {
            trie.insert(word);
        }

        assertTrue(trie.search("app"));
        assertTrue(trie.delete("app"), "App is deleted");
        assertFalse(trie.search("app"), "App is no longer marked as a word");
        assertTrue(trie.startsWith("app"), "App is now a prefix");

        assertTrue(trie.delete("apply"), "Apply is deleted");
        assertFalse(trie.search("apply"));
        assertTrue(trie.search("apple"));
    }
}