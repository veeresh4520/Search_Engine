import java.util.*;

public class Main {

    public static void main(String[] args) {
        SearchEngine engine = new SearchEngine();
        engine.initialize("data_files");

        System.out.println("==============================================");
        System.out.println("        LRU Cache Search Engine");
        System.out.println("   Cache Capacity : 100");
        System.out.println("   Terms Indexed  : " + engine.getIndexSize());
        System.out.println("==============================================");
        printMenu();

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("\n> ");
            String input = sc.nextLine().trim();

            if (input.isEmpty()) {
                continue;
            }

            if (input.equalsIgnoreCase("exit")) {
                System.out.println();
                engine.getStats().printStats();
                System.out.println("Goodbye!");
                break;

            } else if (input.equalsIgnoreCase("menu")) {
                printMenu();

            } else if (input.equalsIgnoreCase("stats")) {
                System.out.println();
                engine.getStats().printStats();

            } else if (input.equalsIgnoreCase("cache")) {
                System.out.println();
                engine.printCacheState();

            } else if (input.equalsIgnoreCase("verbose")) {
                engine.toggleVerbose();

            } else if (input.equalsIgnoreCase("add")) {
                handleAddWord(engine, sc);

            } else {
                handleSearch(engine, input, sc);
            }
        }

        sc.close();
    }

    // ─── PRINT MENU ───────────────────────────────────────────────
    static void printMenu() {
        System.out.println();
        System.out.println("============ SEARCH ENGINE MENU ============");
        System.out.println("  [word]    Search for a word");
        System.out.println("  add       Add a new word (Agent suggests placement)");
        System.out.println("  menu      Show this menu");
        System.out.println("  stats     View session statistics");
        System.out.println("  cache     View current cache state");
        System.out.println("  verbose   Toggle internal logs ON/OFF");
        System.out.println("  exit      Quit");
        System.out.println("============================================");
    }

    // ─── HANDLE SEARCH ────────────────────────────────────────────
    static void handleSearch(SearchEngine engine, String input, Scanner sc) {
        System.out.println();
        String result = engine.search(input);

        if (result == null) {

            // PRIORITY 1: check if word exists in multiple files
            List<String> pending = new ArrayList<>(engine.getPendingSources()); // copy to avoid reference issues
            engine.clearPendingSources();
            if (!pending.isEmpty()) {
                System.out.println("  '" + input + "' found in multiple sources. Choose one:");
                for (int i = 0; i < pending.size(); i++) {
                    System.out.println("    " + (i + 1) + ". " + pending.get(i).replace(".txt", ""));
                }
                System.out.print("  Enter choice: ");

                try {
                    int pick = Integer.parseInt(sc.nextLine().trim());
                    int pendingSize = pending.size();
                    if (pick >= 1 && pick <= pendingSize) {
                        String chosenFile = pending.get(pick - 1);
                        String def = engine.searchInFile(input, chosenFile);
                        if (def != null) {
                            System.out.println();
                            System.out.println("  Word       : " + input);
                            System.out.println("  Definition : " + def);
                            System.out.println("  Source     : " + chosenFile.replace(".txt", ""));
                        } else {
                            System.out.println("  Could not load definition.");
                        }
                    } else {
                        System.out.println("  Invalid choice.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("  Invalid input.");
                }

                System.out.println("  ------------------------------------------");
                return;
            }

            // PRIORITY 2: word not found anywhere — try Trie suggestions
            List<String> suggestions = engine.getSuggestions(input);
            if (suggestions.isEmpty()) {
                System.out.println("  '" + input + "' not found. No similar words.");
            } else {
                System.out.println("  '" + input + "' not found. Did you mean:");
                for (int i = 0; i < suggestions.size(); i++) {
                    System.out.println("    " + (i + 1) + ". " + suggestions.get(i));
                }
                System.out.println("    0. None of these");
                System.out.print("  Enter choice: ");
                String choice = sc.nextLine().trim();

                try {
                    int pick = Integer.parseInt(choice);
                    if (pick == 0) {
                        System.out.println("  No word selected.");
                    } else if (pick >= 1 && pick <= suggestions.size()) {
                        handleSearch(engine, suggestions.get(pick - 1), sc);
                    } else {
                        System.out.println("  Invalid choice.");
                    }
                } catch (NumberFormatException e) {
                    System.out.println("  Invalid input.");
                }
            }

        } else {
            // Word found successfully
            String source = engine.getSourceFile(input);
            System.out.println("  Word       : " + input);
            System.out.println("  Definition : " + result);
            System.out.println("  Source     : " + (source != null ? source.replace(".txt", "") : "unknown"));
        }

        System.out.println("  ------------------------------------------");
    }

    // ─── HANDLE ADD WORD ──────────────────────────────────────────
    static void handleAddWord(SearchEngine engine, Scanner sc) {
        System.out.println();
        System.out.print("  Enter new word      : ");
        String newWord = sc.nextLine().trim();
        if (newWord.isEmpty()) {
            return;
        }

        System.out.print("  Enter definition    : ");
        String definition = sc.nextLine().trim();
        if (definition.isEmpty()) {
            return;
        }

        engine.getAgent().suggestPlacement(newWord); // show agent suggestion as before
        System.out.println();
        engine.addWord(newWord, definition); // actually write to file and reload
        System.out.println("  ------------------------------------------");
    }
}