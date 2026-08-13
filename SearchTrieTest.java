package com.trek.util;

import com.trek.util.trie.SearchTrie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SearchTrie Unit Tests")
class SearchTrieTest {

    private SearchTrie trie;

    @BeforeEach
    void setUp() {
        trie = new SearchTrie();
    }

    @Test
    @DisplayName("Insert and exact search should work")
    void insertAndSearch() {
        trie.insert("machine learning");
        assertThat(trie.search("machine learning")).isTrue();
        assertThat(trie.search("machine")).isFalse();
    }

    @Test
    @DisplayName("Prefix suggestions should return all matching words")
    void prefixSuggestions() {
        trie.insert("machine learning");
        trie.insert("machine vision");
        trie.insert("machine translation");
        trie.insert("react");

        List<String> suggestions = trie.getSuggestions("mach");
        assertThat(suggestions).hasSize(3);
        assertThat(suggestions).contains("machine learning", "machine vision", "machine translation");
        assertThat(suggestions).doesNotContain("react");
    }

    @Test
    @DisplayName("No suggestions for unknown prefix")
    void noSuggestionsForUnknownPrefix() {
        trie.insert("python");
        List<String> suggestions = trie.getSuggestions("java");
        assertThat(suggestions).isEmpty();
    }

    @Test
    @DisplayName("Delete should remove word from trie")
    void deleteWord() {
        trie.insert("golang");
        assertThat(trie.search("golang")).isTrue();
        trie.delete("golang");
        assertThat(trie.search("golang")).isFalse();
    }

    @Test
    @DisplayName("Total word count should be accurate")
    void wordCount() {
        trie.insert("java");
        trie.insert("javascript");
        trie.insert("java"); // duplicate — should not increase count
        assertThat(trie.getTotalWords()).isEqualTo(2);
    }

    @Test
    @DisplayName("Case insensitive insert and search")
    void caseInsensitive() {
        trie.insert("Python");
        assertThat(trie.search("python")).isTrue();
        assertThat(trie.getSuggestions("pyt")).contains("python");
    }

    @Test
    @DisplayName("Empty prefix should return empty list")
    void emptyPrefix() {
        trie.insert("java");
        assertThat(trie.getSuggestions("")).isEmpty();
        assertThat(trie.getSuggestions(null)).isEmpty();
    }
}
