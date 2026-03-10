import java.util.*;

class TrieNode {
    Map<Character, TrieNode> children = new HashMap<>();
    Map<String, Integer> queries = new HashMap<>();
}

public class AutocompleteSystem {

    private TrieNode root = new TrieNode();
    private HashMap<String, Integer> frequencyMap = new HashMap<>();

    public void addQuery(String query) {
        int freq = frequencyMap.getOrDefault(query, 0) + 1;
        frequencyMap.put(query, freq);

        TrieNode node = root;
        for (char c : query.toCharArray()) {
            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);
            node.queries.put(query, freq);
        }
    }

    public List<Map.Entry<String, Integer>> search(String prefix) {

        TrieNode node = root;

        for (char c : prefix.toCharArray()) {
            if (!node.children.containsKey(c)) {
                return new ArrayList<>();
            }
            node = node.children.get(c);
        }

        PriorityQueue<Map.Entry<String, Integer>> pq =
                new PriorityQueue<>((a, b) -> b.getValue() - a.getValue());

        pq.addAll(node.queries.entrySet());

        List<Map.Entry<String, Integer>> result = new ArrayList<>();

        int k = 10;
        while (!pq.isEmpty() && k-- > 0) {
            result.add(pq.poll());
        }

        return result;
    }

    public void updateFrequency(String query) {
        addQuery(query);
    }

    public static void main(String[] args) {

        AutocompleteSystem system = new AutocompleteSystem();

        system.addQuery("java tutorial");
        system.addQuery("javascript");
        system.addQuery("java download");
        system.addQuery("java tutorial");
        system.addQuery("javascript");
        system.addQuery("java tutorial");

        List<Map.Entry<String, Integer>> results = system.search("jav");

        System.out.println("search(\"jav\") →");

        int rank = 1;
        for (Map.Entry<String, Integer> entry : results) {
            System.out.println(rank++ + ". \"" + entry.getKey() + "\" (" +
                    entry.getValue() + " searches)");
        }

        system.updateFrequency("java 21 features");
        system.updateFrequency("java 21 features");
        system.updateFrequency("java 21 features");

        System.out.println("\nupdateFrequency(\"java 21 features\") → Frequency: " +
                system.frequencyMap.get("java 21 features"));
    }
}