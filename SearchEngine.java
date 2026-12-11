import java.util.*;
import java.io.*;

public class SearchEngine {

    private Invertedindex index;
    private LRUCache cache;
    private SpatialLoader loader;
    private String folderPath;
    private SessionStats stats = new SessionStats();
    private PlacementAgent agent;
    private List<String> pendingSources = new ArrayList<>();
    private boolean verboseMode = false;
    private Trie trie;

    public void initialize(String folderPath) {
        this.folderPath = folderPath;
        index = new Invertedindex(); // this creeating object of invertedIndex class
        index.buildIndex(folderPath); // this calling to build the index from invertedindex claass
        trie = new Trie();
        for (String word : index.getAllWords()) {
            trie.insert(word);
        }

        cache = new LRUCache(100);
        loader = new SpatialLoader(folderPath, index);
        System.out.println("Ready. " + index.size() + " terms indexed.");
        agent = new PlacementAgent(index, folderPath);
    }

    public PlacementAgent getAgent() {
        return agent;
    }

    public List<String> getSuggestions(String word) {
        return trie.getSuggestions(word.toLowerCase().trim());
    }

    public String search(String word) {
        word = word.trim().toLowerCase(); // this convert to lowercase and remove spaces
        if (verboseMode) {
            System.out.println("Searching \n" + word + " ' ");
        }
        if (cache.contains(word)) { // search in cache
            stats.recordHit();
            if (verboseMode) {
                System.out.println("[CACHE HIT]");
            }
            return cache.get(word);
        }
        stats.recordMiss();
        if (verboseMode) {
            System.out.println("[CACHE MISS]");
        }

        List<String> fileNames = index.getFileNames(word);
        if (fileNames.isEmpty()) {
            if (verboseMode) {
                System.out.println("Not found in any file");
            }
            return null;
        }
        String fileName;
        if (fileNames.size() > 1) {
            pendingSources = new ArrayList<>(fileNames);
            return null;
        } else {
            fileName = fileNames.get(0);
        }

        if (verboseMode) {
            System.out.println("Found in file " + fileName);
        }
        loader.loadNeighborsIntoCache(word, fileName, cache, verboseMode);
        // loader.loadNeighborsIntoCache(word, fileName, cache);

        String definition = cache.get(word);
        if (definition == null) {
            if (verboseMode) {
                System.out.println("Failed to load: " + word);
            }
            return null;
        }
        return definition;

    }

    public String searchInFile(String word, String fileName) {
        word = word.toLowerCase().trim();
        HashMap<String, String> fileMap = index.getFileMap(fileName);
        String definition = fileMap.get(word);
        if (definition != null) {
            loader.loadNeighborsIntoCache(word, fileName, cache, verboseMode);
            stats.recordMiss();
            String def2 = cache.get(word);
            if (def2 != null) {
                return def2;
            } else {
                return definition;
            }
        }
        return null;
    }

    public List<String> getPendingSources() {
        return pendingSources;
    }

    public void clearPendingSources() {
        pendingSources.clear();
    }

    public int getIndexSize() {
        return index.size();
    }

    public void printCacheState() {
        cache.printCacheState();
    }

    public SessionStats getStats() {
        return stats;
    }

    public String getSourceFile(String word) {
        return index.getFileName(word.toLowerCase().trim());
    }
    // Add methods: 

    public void toggleVerbose() {
        verboseMode = !verboseMode;
        System.out.println("Verbose mode: " + (verboseMode ? "ON" : "OFF"));
    }

    public boolean isVerbose() {
        return verboseMode;
    }

    /* writes the new word to the suggested file and reloads the index + trie */
    public boolean addWord(String word, String definition) {
        word = word.trim().toLowerCase();
        definition = definition.trim();

        // get suggested file from agent
        String fileName = agent.getSuggestedFile(word);
        if (fileName == null) {
            System.out.println("  Could not determine target file.");
            return false;
        }

        // append word=definition to the file
        File file = new File(folderPath + "/" + fileName);
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
            bw.newLine();
            bw.write(word + "=" + definition);
        } catch (IOException e) {
            System.out.println("  Failed to write to file: " + fileName);
            return false;
        }

        // reload index so the new word is searchable immediately
        index.buildIndex(folderPath);

        // reload trie with updated word list
        trie = new Trie();
        for (String w : index.getAllWords()) {
            trie.insert(w);
        }

        System.out.println("  Word added to: " + fileName.replace(".txt", ""));
        System.out.println("  Searchable immediately — no restart needed!");
        return true;
    }
}