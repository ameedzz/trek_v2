package com.trek.util.trie;

import java.util.HashMap;
import java.util.Map;

/**
 * Node in the Trie data structure.
 * Uses a HashMap for children to support the full Unicode range efficiently.
 */
public class TrieNode {

    Map<Character, TrieNode> children;
    boolean isEndOfWord;
    String word;          // stores the complete word at end nodes
    long frequency;       // how many times this prefix has been traversed

    public TrieNode() {
        this.children = new HashMap<>();
        this.isEndOfWord = false;
        this.word = null;
        this.frequency = 0;
    }
}
