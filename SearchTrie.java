package com.trek.util.trie;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Custom Trie (Prefix Tree) implementation for O(k) prefix search.
 * Used for search autocomplete suggestions.
 *
 * Time Complexity:
 *   - Insert: O(k) where k = length of word
 *   - Search: O(k)
 *   - Prefix Search: O(k + n) where n = number of matching words
 *
 * Space Complexity: O(ALPHABET_SIZE * k * n)
 */
@Component
public class SearchTrie {

    private static final Logger log = LoggerFactory.getLogger(SearchTrie.class);
    private static final int MAX_SUGGESTIONS = 10;

    private final TrieNode root;
    private int totalWords;

    public SearchTrie() {
        this.root = new TrieNode();
        this.totalWords = 0;
    }

    /**
     * Insert a word into the Trie.
     * @param word the search term to insert
     */
    public synchronized void insert(String word) {
        if (word == null || word.isBlank()) return;

        String normalized = word.toLowerCase().trim();
        TrieNode current = root;

        for (char ch : normalized.toCharArray()) {
            current.children.putIfAbsent(ch, new TrieNode());
            current = current.children.get(ch);
            current.frequency++;
        }

        if (!current.isEndOfWord) {
            current.isEndOfWord = true;
            current.word = normalized;
            totalWords++;
        } else {
            // Word already exists — just bump frequency
            current.frequency++;
        }

        log.debug("Trie insert: '{}' | totalWords={}", normalized, totalWords);
    }

    /**
     * Check whether an exact word exists in the Trie.
     */
    public boolean search(String word) {
        if (word == null || word.isBlank()) return false;
        TrieNode node = getNode(word.toLowerCase().trim());
        return node != null && node.isEndOfWord;
    }

    /**
     * Return all words that start with the given prefix, sorted by frequency.
     */
    public List<String> getSuggestions(String prefix) {
        if (prefix == null || prefix.isBlank()) return List.of();

        String normalized = prefix.toLowerCase().trim();
        TrieNode node = getNode(normalized);

        if (node == null) return List.of();

        List<ScoredWord> results = new ArrayList<>();
        collectWords(node, results);

        // Sort by frequency descending
        results.sort((a, b) -> Long.compare(b.frequency, a.frequency));

        List<String> suggestions = new ArrayList<>();
        for (int i = 0; i < Math.min(MAX_SUGGESTIONS, results.size()); i++) {
            suggestions.add(results.get(i).word);
        }

        log.debug("Trie suggestions for '{}': {}", normalized, suggestions);
        return suggestions;
    }

    /**
     * Delete a word from the Trie.
     */
    public synchronized boolean delete(String word) {
        if (word == null || word.isBlank()) return false;
        String normalized = word.toLowerCase().trim();
        boolean deleted = deleteHelper(root, normalized, 0);
        if (deleted) totalWords--;
        return deleted;
    }

    public int getTotalWords() {
        return totalWords;
    }

    // ─── Private helpers ────────────────────────────────────────────────────

    private TrieNode getNode(String prefix) {
        TrieNode current = root;
        for (char ch : prefix.toCharArray()) {
            if (!current.children.containsKey(ch)) return null;
            current = current.children.get(ch);
        }
        return current;
    }

    private void collectWords(TrieNode node, List<ScoredWord> results) {
        if (node.isEndOfWord) {
            results.add(new ScoredWord(node.word, node.frequency));
        }
        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            collectWords(entry.getValue(), results);
        }
    }

    private boolean deleteHelper(TrieNode current, String word, int index) {
        if (index == word.length()) {
            if (!current.isEndOfWord) return false;
            current.isEndOfWord = false;
            current.word = null;
            return current.children.isEmpty();
        }
        char ch = word.charAt(index);
        TrieNode child = current.children.get(ch);
        if (child == null) return false;

        boolean shouldDeleteChild = deleteHelper(child, word, index + 1);
        if (shouldDeleteChild) {
            current.children.remove(ch);
            return current.children.isEmpty() && !current.isEndOfWord;
        }
        return false;
    }

    private record ScoredWord(String word, long frequency) {}
}
