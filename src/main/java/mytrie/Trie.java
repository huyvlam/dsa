package mytrie;

import java.util.ArrayList;
import java.util.List;

public class Trie {

    private static class TrieNode {
        private final TrieNode[] children;
        private boolean isEndOfWord;
        private int frequency;

        public TrieNode() {
            children = new TrieNode[26];
            isEndOfWord = false;
            frequency = 0;
        }
    }

    private final TrieNode root;

    public Trie() {
        root = new TrieNode();
    }

    public void insert(String word) {
        TrieNode cur = root;

        for (char c : word.toCharArray()) {
            int index = Character.toLowerCase(c) - 'a';

            if (cur.children[index] == null) {
                cur.children[index] = new TrieNode();
            }
            cur = cur.children[index];
        }

        cur.isEndOfWord = true;
    }

    private TrieNode findNode(String str) {
        TrieNode cur = root;

        for (char c : str.toCharArray()) {
            int index = Character.toLowerCase(c) - 'a';

            if (cur.children[index] == null) {
                return null;
            }
            cur = cur.children[index];
        }

        return cur;
    }

    public boolean search(String word) {
        TrieNode node = findNode(word);
        return node != null && node.isEndOfWord;
    }

    public boolean startsWith(String prefix) {
        return findNode(prefix) != null;
    }

    public List<String> findWordsWithPrefix(String prefix) {
        List<String> results = new ArrayList<>();

        TrieNode node = findNode(prefix);
        if (node == null) return results;

        dfsWithPrefix(node, new StringBuilder(prefix), results);
        return results;
    }

    private void dfsWithPrefix(TrieNode node, StringBuilder word, List<String> results) {
        if (node.isEndOfWord) {
            results.add(word.toString());
        }

        for (int i = 0; i < 26; i++) {
            TrieNode child = node.children[i];

            if (child != null) {
                word.append((char) ('a' + i));
                dfsWithPrefix(child, word, results);
                word.deleteCharAt(word.length() - 1);
            }
        }
    }

    public boolean searchWithWildcard(String word) {
        if (word == null) return false;
        return dfsWithWildcard(root, word, 0);
    }

    private boolean dfsWithWildcard(TrieNode node, String word, int index) {
        if (index == word.length()) {
            return node.isEndOfWord;
        }

        char curChar = word.charAt(index);
        TrieNode child;
        if (curChar != '.') {
            int charIndex = Character.toLowerCase(curChar) - 'a';
            child = node.children[charIndex];

            if (child == null) {
                return false;
            }

            return dfsWithWildcard(child, word, index + 1);
        } else {
            for (int childIndex = 0; childIndex < 26; childIndex++) {
                child = node.children[childIndex];
                if (child != null && dfsWithWildcard(child, word, index + 1)) {
                    return true;
                }
            }
            return false;
        }
    }

    public boolean delete(String word) {
        if (word == null || word.isEmpty()) {
            return false;
        }

        boolean[] deleted = {false};
        recursiveDelete(root, word, 0, deleted);

        return deleted[0];
    }

    private boolean recursiveDelete(TrieNode node, String word, int index, boolean[] deleted) {
        // We reach the end of the word
        if (index == word.length()) {
            // No deletion since it is not a complete word
            if (!node.isEndOfWord) {
                return false;
            }

            // 2. Unmark the word
            node.isEndOfWord = false;
            deleted[0] = true;

            // 3. Node has no child, return true to have the parent remove the node
            return hasNoChild(node);
        }

        // Traverse thru each character of the word
        int charIndex = Character.toLowerCase(word.charAt(index)) - 'a';
        TrieNode charNode = node.children[charIndex];

        // Stop if the character does not exist in the trie
        if (charNode == null) {
            return false;
        }

        // Recurse down to the next character
        boolean shouldDelete = recursiveDelete(charNode, word, index + 1, deleted);

        // Backtrack and delete the current character
        if (shouldDelete && hasNoChild(charNode) && !charNode.isEndOfWord) {
            node.children[charIndex] = null;
            return true;
        }

        return false;
    }

    private boolean hasNoChild(TrieNode node) {
        for (TrieNode child : node.children) {
            if (child != null) {
                return false;
            }
        }

        return true;
    }


}
