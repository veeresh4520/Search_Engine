
import java.util.*;

public class Trie {

    private TrieNode root = new TrieNode();

    public void insert(String word) {
        TrieNode current = root;
        for (char ch : word.toCharArray()) {
            current.children.putIfAbsent(ch, new TrieNode());
            current = current.children.get(ch);
        }
        current.isEndOfWord = true;
    }

    // FIX: return type must be List<String> NOT HashMap
    public List<String> getSuggestions(String prefix) {
        List<String> suggestions = new ArrayList<>();
        TrieNode current = root;

         for (char ch : prefix.toCharArray()) {
            if (!current.children.containsKey(ch)) {
                // Prefix failed (likely a typo) -> fall back to fuzzy matching
                return getFuzzySuggestions(prefix, 2);
            }
            current = current.children.get(ch);
        }

        collectWords(current, prefix, suggestions);

        if (suggestions.isEmpty()) {
            return getFuzzySuggestions(prefix, 2);
        }

        return suggestions.size() > 3
                ? new ArrayList<>(suggestions.subList(0, 3))
                : suggestions;
    }

    private void collectWords(TrieNode node, String word, List<String> list) {
        if (node.isEndOfWord) {
            list.add(word);
        }
        for (Map.Entry<Character, TrieNode> e : node.children.entrySet()) {
            collectWords(e.getValue(), word + e.getKey(), list);
        }
    }
        // Fuzzy matching: finds words within maxDistance typos (e.g. "dikstra" -> "dijkstra")
    private List<String> getFuzzySuggestions(String query, int maxDistance) {
        List<String> allWords = new ArrayList<>();
        collectWords(root, "", allWords);

        List<String> matches = new ArrayList<>();
        Map<String, Integer> distances = new HashMap<>();

        for (String word : allWords) {
            int dist = editDistance(query, word);
            if (dist <= maxDistance) {
                matches.add(word);
                distances.put(word, dist);
            }
        }

        // Closest match first
        matches.sort(Comparator.comparingInt(distances::get));

        return matches.size() > 3
                ? new ArrayList<>(matches.subList(0, 3))
                : matches;
    }

    // Levenshtein Edit Distance (insert, delete, replace)
    private int editDistance(String a, String b) {
        int[][] dp = new int[a.length() + 1][b.length() + 1];
        for (int i = 0; i <= a.length(); i++) dp[i][0] = i;
        for (int j = 0; j <= b.length(); j++) dp[0][j] = j;

        for (int i = 1; i <= a.length(); i++) {
            for (int j = 1; j <= b.length(); j++) {
                int cost = (a.charAt(i - 1) == b.charAt(j - 1)) ? 0 : 1;
                dp[i][j] = Math.min(
                    Math.min(dp[i - 1][j] + 1, dp[i][j - 1] + 1),
                    dp[i - 1][j - 1] + cost
                );
            }
        }
        return dp[a.length()][b.length()];
    }

    }

/*  Trie → the main data structure.
    root → the starting node of the Trie.
    Every word you insert starts from this root
 */
 /*
Example of how insert() works in the Trie

Assume we insert the following words in order:

1. "math"
2. "map"
3. "matrix"

STEP 1 — Insert "math"
Start at root.
Characters: m → a → t → h
Since none of these exist yet, new nodes are created.
Structure becomes:

root
└── m
└── a
└── t
└── h  (isEndOfWord = true)

"math" is now stored in the Trie.

STEP 2 — Insert "map"
Characters: m → a → p
'm' already exists → move to node m
'a' already exists → move to node a
'p' does NOT exist → create new node
Structure becomes:

root
└── m
└── a
├── t
│    └── h (isEndOfWord = true)
└── p (isEndOfWord = true)

Now both "math" and "map" are stored.
Notice that the prefix "ma" is shared.

STEP 3 — Insert "matrix"
Characters: m → a → t → r → i → x
'm' exists → move
'a' exists → move
't' exists → move
'r' does NOT exist → create
'i' create
'x' create

Final Trie structure:

root
└── m
└── a
├── p (map)
└── t
├── h (math)
└── r
└── i
└── x (matrix)

Important:
Nodes are shared when words have the same prefix.
The flag isEndOfWord = true marks the end of a complete word.
 */
