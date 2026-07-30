package mytrie;

import myqueue.MyPriorityQueue;

import java.util.*;

public class Trie {

    private static class TrieNode {
        private final TrieNode[] children = new TrieNode[26];
        private boolean isEndOfWord;
        private int frequency;
    }

    private record WordCandidate(String word, int frequency) implements Comparable<WordCandidate> {
        @Override
        public int compareTo(WordCandidate other) {
            return Integer.compare(this.frequency, other.frequency);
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

    public void insert(String word, int weight) {
        TrieNode cur = root;

        for (char c : word.toCharArray()) {
            int index = Character.toLowerCase(c) - 'a';

            if (cur.children[index] == null) {
                cur.children[index] = new TrieNode();
            }
            cur = cur.children[index];
        }

        cur.isEndOfWord = true;
        cur.frequency += weight;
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

    public List<String> getWordsWithPrefix(String prefix) {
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

        // Traverse the word for each character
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

    public List<String> getTopKWithPrefix(String prefix, int k) {
        if (prefix == null || prefix.isEmpty() || k <= 0) {
            return Collections.emptyList();
        }

        // Find prefix node
        TrieNode node = findNode(prefix);
        if (node == null) {
            return Collections.emptyList();
        }

        // Create an ordered list to store matches
        MyPriorityQueue<WordCandidate> minHeap = new MyPriorityQueue<>(
                k + 1, Comparator.comparingInt(word -> word.frequency)
        );

        dfsTopK(node, new StringBuilder(prefix), minHeap, k);

        // Drain the heap and reverse
        LinkedList<String> results = new LinkedList<>();
        while (!minHeap.isEmpty()) {
            results.addFirst(minHeap.poll().word);
        }

        return results;
    }

    private void dfsTopK(TrieNode node, StringBuilder word, MyPriorityQueue<WordCandidate> minHeap, int k) {
        // We find a complete word, add it to min heap
        if (node.isEndOfWord) {
            minHeap.offer(new WordCandidate(word.toString(), node.frequency));

            // If heap size exceeds k, remove the word w/ the lowest frequency
            if (minHeap.size() > k) {
                minHeap.poll();
            }
        }

        // Traverse the trie, record each complete word
        for (int i = 0; i < 26; i++) {
            TrieNode child = node.children[i];

            if (child != null) {
                word.append((char) ('a' + i));
                dfsTopK(child, word, minHeap, k);
                word.deleteCharAt(word.length() - 1);
            }
        }
    }
}
