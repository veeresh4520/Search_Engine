
# SearchOpt — Intelligent Search and Cache Optimization Engine

## Overview

SearchOpt is a Java-based technical search engine designed to optimize information retrieval using advanced data structures, caching strategies, and string-matching algorithms.

The engine indexes over 700 technical terms across 10 domain-specific knowledge files and combines inverted indexing, LRU caching, spatial prefetching, Trie-based suggestions, and fuzzy matching to minimize redundant file access and improve the search experience.

The project demonstrates how concepts from Data Structures and Algorithms, Operating Systems, Computer Architecture, and Information Retrieval can be applied to build a practical search system.

---

## Problem Statement

Traditional file-based search systems face several challenges:

- Repeated scanning of multiple files.
- Redundant disk I/O operations.
- Repeated computation for frequently searched terms.
- Inability to handle incomplete or misspelled queries.
- Difficulty managing terms with multiple domain-specific definitions.
- Lack of automatic organization when adding new information.

SearchOpt addresses these challenges through indexing, bounded caching, predictive prefetching, and intelligent query suggestions.

---

## Key Features

### 1. Inverted Indexing

- Maps technical terms to their corresponding source files.
- Eliminates the need to scan every file during an exact search.
- Supports terms appearing in multiple knowledge domains.
- Provides average O(1) index lookup using HashMap.

### 2. Custom LRU Cache

- Implemented from scratch using HashMap and Doubly Linked List.
- Supports average O(1) cache retrieval, insertion, and eviction.
- Maintains a cache capacity of 100 entries.
- Automatically evicts the least recently used entry when the cache is full.
- Exploits temporal locality to optimize repeated searches.

### 3. Spatial Locality and Predictive Prefetching

- Prefetches neighboring technical terms during a cache miss.
- Loads up to three terms before and three terms after the requested term.
- Preserves the original ordering of terms using LinkedHashMap.
- Reduces potential future file reads when related terms are searched.
- Prioritizes the requested term as the Most Recently Used (MRU) entry.

### 4. Trie-Based Query Suggestions

- Stores indexed terms in a character-based Trie.
- Supports prefix-based query completion.
- Returns up to three matching suggestions.
- Avoids scanning the entire dictionary for prefix lookup.

Example:

    Input: dijk
    Suggestion: dijkstra

### 5. Fuzzy Search and Spell Correction

- Uses the Levenshtein Edit Distance algorithm.
- Handles insertion, deletion, and replacement errors.
- Implements Dynamic Programming for edit-distance calculation.
- Supports a maximum edit distance of two.
- Ranks fuzzy suggestions based on their edit distance.

Example:

    Input: dikstra
    Suggestion: dijkstra

### 6. Multiple-Source Disambiguation

Some technical terms have different meanings across domains.

For example:

    stack → dsa.txt
    stack → os.txt

The engine supports source selection when an uncached term is found in multiple files, allowing users to retrieve the relevant definition.

### 7. Intelligent Term Placement

A rule-based Placement Agent recommends a suitable knowledge file for newly added technical terms.

The agent uses:

- Common-prefix similarity.
- Character trigram overlap.
- Weighted similarity scoring.
- Existing indexed terms for comparison.

Similarity scoring formula:

    Score = (2 × Common Prefix Length) + Trigram Overlap

New terms are appended to the recommended source file, followed by index and Trie rebuilding.

### 8. Session Statistics and Debugging

- Tracks cache hits and misses.
- Displays search statistics.
- Displays the current cache state.
- Supports verbose mode for internal execution logs.
- Includes an eviction counter for cache monitoring.

---

## System Architecture

```mermaid
flowchart TD
    A[User / Command Line Interface] --> B[Main.java]
    B --> C[SearchEngine]

    C --> D[LRU Cache]
    C --> E[Inverted Index]
    C --> F[Trie]
    C --> G[Placement Agent]
    C --> H[Session Statistics]

    D --> I[HashMap]
    D --> J[Doubly Linked List]

    E --> K[File-Level Cache]
    C --> L[Spatial Loader]

    F --> M[Prefix Matching]
    F --> N[Levenshtein Edit Distance]

    G --> O[Common Prefix Similarity]
    G --> P[Trigram Similarity]

    K --> Q[File Scanner]
    L --> Q
    Q --> R[(Knowledge Base - Text Files)]
    G --> R
```

The SearchEngine acts as the central orchestration layer, coordinating query processing, indexing, caching, suggestions, and persistent storage.

---

## Search Execution Workflow

```mermaid
flowchart TD
    A[Enter Search Query] --> B[Normalize Input]
    B --> C{LRU Cache Hit?}

    C -->|Yes| D[Update MRU Position]
    D --> E[Return Definition]

    C -->|No| F[Search Inverted Index]
    F --> G{Matching Source Files?}

    G -->|One Source| H[Load Relevant File]
    G -->|Multiple Sources| I[User Selects Source]
    I --> H

    H --> J[Spatial Prefetching]
    J --> K[Update LRU Cache]
    K --> E

    G -->|No Source| L[Trie Prefix Search]
    L --> M{Prefix Found?}

    M -->|Yes| N[Display Suggestions]
    M -->|No| O[Fuzzy Matching]
    O --> P{Similar Words Found?}

    P -->|Yes| N
    P -->|No| Q[Word Not Found]

    N -->|User Selects Term| B
```

---

## How It Works

### Initialization Phase

When the application starts:

1. Discover all text files in the knowledge base.
2. Parse technical terms and their definitions.
3. Build the inverted index.
4. Insert all unique terms into the Trie.
5. Initialize the LRU cache with a capacity of 100.
6. Initialize the Spatial Loader and Placement Agent.
7. Accept search queries through the command-line interface.

### Search Phase

When a user enters a query:

1. Normalize the query by trimming spaces and converting it to lowercase.
2. Check whether the term exists in the LRU cache.
3. Return the cached definition if a cache hit occurs.
4. On a cache miss, locate the source file using the inverted index.
5. Handle multiple-source selection when necessary.
6. Retrieve the requested term and prefetch neighboring terms.
7. Update the LRU cache and return the definition.
8. If no exact match exists, generate prefix or fuzzy suggestions.

---

## Data Structures and Algorithms

| Data Structure / Algorithm | Application |
|---|---|
| HashMap | Fast index and cache lookup |
| Doubly Linked List | Maintaining cache recency |
| LRU Cache | Cache replacement and memory management |
| Inverted Index | Mapping terms to source files |
| Trie | Prefix-based query suggestions |
| LinkedHashMap | Preserving original file order |
| HashSet | Trigram similarity matching |
| ArrayList | Posting lists and query suggestions |
| Dynamic Programming | Levenshtein edit distance |
| Recursion | Trie traversal |
| String Matching | Intelligent term placement |
| Spatial Locality | Predictive prefetching |
| Temporal Locality | Repeated-query optimization |

---

## Cache Architecture

The project implements two caching mechanisms:

### Term-Level Cache

Stores individual technical terms and their definitions using a custom LRU cache.

    Key   → Technical term
    Value → Definition

### File-Level Cache

Stores parsed definition maps for source files when requested.

    Key   → Source filename
    Value → Map of terms and definitions

The file-level cache supports lazy loading, while the term-level cache optimizes repeated queries.

### LRU Cache Internal Structure

    HashMap<String, CacheNode>
                |
                v
    HEAD <-> Node A <-> Node B <-> Node C <-> TAIL
              MRU                    LRU

The HashMap provides direct node access, while the Doubly Linked List maintains access order.

---

## Spatial Prefetching Example

Consider the following terms stored in a source file:

    dfs
    topological sort
    shortest path
    dijkstra
    bellman ford
    minimum spanning tree
    kruskal

When the user searches for "dijkstra", the engine loads the requested term along with its neighboring terms.

A subsequent search for "bellman ford" can be served directly from the cache without parsing the source file again.

This demonstrates the application of spatial locality at the software level.

---

## Knowledge Base

The engine contains over 700 unique technical terms distributed across 10 computer science domains.

| File | Knowledge Domain |
|---|---|
| ai.txt | Artificial Intelligence |
| backend.txt | Backend Development |
| cloud.txt | Cloud Computing |
| database.txt | Database Management Systems |
| distributed.txt | Distributed Systems |
| dsa.txt | Data Structures and Algorithms |
| java.txt | Java Programming |
| ml.txt | Machine Learning |
| os.txt | Operating Systems |
| systemdesign.txt | System Design |

### Data Format

Each technical term is stored using a simple key-value format:

    term=definition

Example:

    stack=Linear data structure following LIFO principle
    queue=Linear data structure following FIFO principle
    hashmap=Data structure storing key-value pairs

---

## Project Structure

    SearchOpt/
    |
    |-- Main.java
    |-- SearchEngine.java
    |-- Invertedindex.java
    |-- LRUCache.java
    |-- DoubleLinkedList.java
    |-- CacheNode.java
    |-- SpatialLoader.java
    |-- Trie.java
    |-- TrieNode.java
    |-- PlacementAgent.java
    |-- FileScanner.java
    |-- SessionStats.java
    |-- Term.java
    |-- Node.java
    |
    |-- data_files/
    |   |-- ai.txt
    |   |-- backend.txt
    |   |-- cloud.txt
    |   |-- database.txt
    |   |-- distributed.txt
    |   |-- dsa.txt
    |   |-- java.txt
    |   |-- ml.txt
    |   |-- os.txt
    |   |-- systemdesign.txt
    |
    |-- README.md

---

## Module Responsibilities

| Module | Responsibility |
|---|---|
| Main | CLI and user interaction |
| SearchEngine | Central search orchestration |
| Invertedindex | Index construction and file lookup |
| LRUCache | Cache management and eviction |
| DoubleLinkedList | MRU and LRU ordering |
| CacheNode | Cache entry representation |
| SpatialLoader | Neighboring-term prefetching |
| Trie | Prefix and fuzzy search |
| TrieNode | Character-based tree nodes |
| PlacementAgent | Heuristic term classification |
| FileScanner | File discovery and parsing |
| SessionStats | Cache performance monitoring |
| Term | Technical term data model |

---

## Time Complexity Analysis

| Operation | Time Complexity |
|---|---|
| Inverted index lookup | O(1) average |
| LRU cache retrieval | O(1) average |
| LRU cache insertion | O(1) average |
| LRU cache eviction | O(1) average |
| Trie insertion | O(L) |
| Trie prefix traversal | O(L) |
| Edit distance | O(L × M) |
| Fuzzy dictionary search | O(N × L × M), plus sorting |
| Spatial loading | O(K) |
| Placement scoring | O(N × (L + M)) average |

Where:

- N = Number of unique indexed terms.
- L = Length of the search query.
- M = Length of a candidate term.
- K = Number of terms in the selected file.

Hashing and string-processing costs are simplified in the average O(1) lookup analysis.

Prefix suggestion collection requires additional subtree traversal.

---

## Search Optimization Comparison

| Feature | Traditional File Search | SearchOpt |
|---|---|---|
| File discovery during search | Multiple files | Indexed source lookup |
| Repeated queries | Repeated scanning | LRU cache retrieval |
| Related queries | Independent search | Spatial prefetching |
| Prefix suggestions | Linear comparison | Trie traversal |
| Misspelled queries | Exact-match failure | Fuzzy matching |
| Memory management | No explicit policy | LRU eviction |
| New term organization | Manual classification | Heuristic placement |
| Performance monitoring | Limited | Session statistics |

These comparisons describe algorithmic behavior. Actual latency improvements require controlled benchmarking.

---

## Getting Started

### Prerequisites

- Java Development Kit (JDK)
- Java-compatible IDE or terminal
- Git (optional)

No external libraries or frameworks are required.

### Installation

Clone or download the repository and navigate to the directory containing Main.java and data_files.

### Compile

```bash
javac *.java
```

### Run

```bash
java Main
```

---

## Available Commands

| Command | Description |
|---|---|
| word | Search for a technical term |
| add | Add a new technical term |
| cache | Display current cache state |
| stats | Display session statistics |
| verbose | Toggle internal execution logs |
| menu | Display available commands |
| exit | Exit the application |

---

## Example Usage

### Exact Search

    > dijkstra

    Word       : dijkstra
    Definition : Algorithm finding shortest path in weighted graph
    Source     : dsa

### Repeated Search

    > verbose
    > dijkstra

    [CACHE HIT]

The cached definition is returned without loading the source file again.

### Prefix Search

    > dijk

    Did you mean:
    1. dijkstra
    0. None of these

### Fuzzy Search

    > dikstra

    Did you mean:
    1. dijkstra
    0. None of these

### Add a New Term

    > add

    Enter new word   : stack overflow
    Enter definition : Condition where stack memory exceeds its limit

The Placement Agent recommends a source file based on lexical similarity and stores the new term.

---

## Engineering Concepts Demonstrated

- Information Retrieval
- Search Engine Architecture
- Cache Replacement Policies
- Memory Management
- Temporal and Spatial Locality
- Predictive Prefetching
- Index-Based Retrieval
- Dynamic Programming
- Approximate String Matching
- Persistent File Storage
- Object-Oriented Programming
- Modular Software Architecture
- Algorithmic Complexity Analysis

---

## Learning Outcomes

Through this project, I explored how fundamental data structures and algorithms can be combined to solve practical engineering problems.

The project strengthened my understanding of:

- Designing efficient retrieval systems.
- Implementing caching mechanisms from scratch.
- Balancing time complexity and memory consumption.
- Applying locality principles to application-level optimization.
- Building modular and maintainable Java applications.
- Handling incomplete, ambiguous, and misspelled search queries.

---
