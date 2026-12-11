import java.util.*;
public class PlacementAgent {

    private Invertedindex index;
    private String folderPath;

    public PlacementAgent(Invertedindex index, String folderPath) {
        this.index = index;
        this.folderPath = folderPath;
    }

    /*example 
   string a = stack 
   string b = string
   soo the count willl be 2  */
    private int commonPrefixLength(String a, String b) { // this takes 2 inputs 
        int count = 0;
        int len = Math.min(a.length(), b.length());
        for (int i = 0; i < len; i++) {
            if (a.charAt(i) == b.charAt(i)) {
                count++;
            } else {
                break;
            }
        }
        return count;
    }
        // Fuzzy matching using shared 3-character chunks (trigrams)
    private int trigramOverlap(String a, String b) {
        if (a.length() < 3 || b.length() < 3) {
            return (a.contains(b) || b.contains(a)) ? 1 : 0;
        }
        Set<String> trigramsA = new HashSet<>();
        for (int i = 0; i <= a.length() - 3; i++) {
            trigramsA.add(a.substring(i, i + 3));
        }
        int overlap = 0;
        for (int i = 0; i <= b.length() - 3; i++) {
            if (trigramsA.contains(b.substring(i, i + 3))) {
                overlap++;
            }
        }
        return overlap;
    }

    /*  here it will find the best among all words based on count  */
    private String findBestMathc(String newWord) {
        String best = null;
        int bestScore = -1;
        for (String word : index.getAllWords()) {
                       int score = commonPrefixLength(newWord, word) * 2 + trigramOverlap(newWord, word);
            if (score > bestScore) {
                bestScore = score;
                best = word;
            }

        }
        return best;
    }

    /*it gets the best word from above methods then it checks and give suggestions to user */
    public void suggestPlacement(String newWord) {
        newWord = newWord.trim().toLowerCase();
        String best = findBestMathc(newWord);
        if (best == null) {
            System.out.println("No Match Found! ");
            return;
        }

        String file = index.getFileName(best).replace(".txt", "");
        System.out.println("===== Agent Suggestion =====");
        System.out.println("New word      : " + newWord);
        System.out.println("Most similar  : '" + best + "'");
        System.out.println("Suggested file: " + file);
        System.out.println("Add after     : '" + best + "'");
        System.out.println("===========================");
    }

    /* returns just the suggested filename with .txt extension for writing */
    public String getSuggestedFile(String newWord) {
        newWord = newWord.trim().toLowerCase();
        String best = findBestMathc(newWord);
        if (best == null) {
            return null;
        }
        return index.getFileName(best); // returns filename with .txt eg: dsa.txt
    }
}