package mytrie;

import java.util.ArrayList;
import java.util.List;

public class Trie {

    private static class TrieNode {
        private final TrieNode[] children;
        private boolean isEndOfWord;

        public TrieNode() {
            children = new TrieNode[26];
            isEndOfWord = false;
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

    public boolean searchWord(String word) {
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

        dfs(node, new StringBuilder(prefix), results);
        return results;
    }

    private void dfs(TrieNode node, StringBuilder word, List<String> results) {
        if (node.isEndOfWord) {
            results.add(word.toString());
        }

        for (int i = 0; i < 26; i++) {
            TrieNode child = node.children[i];
            if (child != null) {
                word.append((char) ('a' + i));
                dfs(child, word, results);
                word.deleteCharAt(word.length() - 1);
            }
        }
    }
}
