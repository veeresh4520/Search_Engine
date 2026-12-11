
import java.util.HashMap;

// Each node holds a map of holds one character and a flag for whether a complete word ends here.
class TrieNode {

    // children - here one character 
    HashMap<Character, TrieNode> children;
    boolean isEndOfWord;

    TrieNode() {
        children = new HashMap<>();
        isEndOfWord = false;
    }
}
