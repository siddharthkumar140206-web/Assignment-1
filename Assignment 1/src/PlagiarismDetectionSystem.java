import java.util.*;

public class PlagiarismDetectionSystem {

    private HashMap<String, Set<String>> ngramIndex = new HashMap<>();
    private HashMap<String, String> documents = new HashMap<>();
    private int n = 5;

    public void addDocument(String docId, String text) {
        documents.put(docId, text);
        List<String> grams = extractNGrams(text);

        for (String gram : grams) {
            ngramIndex.putIfAbsent(gram, new HashSet<>());
            ngramIndex.get(gram).add(docId);
        }
    }

    private List<String> extractNGrams(String text) {
        String[] words = text.toLowerCase().split("\\s+");
        List<String> grams = new ArrayList<>();

        for (int i = 0; i <= words.length - n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < n; j++) {
                sb.append(words[i + j]).append(" ");
            }
            grams.add(sb.toString().trim());
        }

        return grams;
    }

    public void analyzeDocument(String docId) {

        String text = documents.get(docId);
        List<String> grams = extractNGrams(text);

        HashMap<String, Integer> matchCount = new HashMap<>();

        for (String gram : grams) {
            if (ngramIndex.containsKey(gram)) {
                for (String otherDoc : ngramIndex.get(gram)) {
                    if (!otherDoc.equals(docId)) {
                        matchCount.put(otherDoc,
                                matchCount.getOrDefault(otherDoc, 0) + 1);
                    }
                }
            }
        }

        System.out.println("analyzeDocument(\"" + docId + "\")");
        System.out.println("→ Extracted " + grams.size() + " n-grams");

        for (Map.Entry<String, Integer> entry : matchCount.entrySet()) {

            int matches = entry.getValue();
            double similarity = (matches * 100.0) / grams.size();

            System.out.println("→ Found " + matches +
                    " matching n-grams with \"" + entry.getKey() + "\"");

            System.out.printf("→ Similarity: %.1f%%", similarity);

            if (similarity > 60) {
                System.out.println(" (PLAGIARISM DETECTED)");
            } else if (similarity > 10) {
                System.out.println(" (suspicious)");
            } else {
                System.out.println();
            }
        }
    }

    public static void main(String[] args) {

        PlagiarismDetectionSystem detector = new PlagiarismDetectionSystem();

        detector.addDocument("essay_089.txt",
                "data structures and algorithms are important in computer science");

        detector.addDocument("essay_092.txt",
                "data structures and algorithms are important in computer science for problem solving");

        detector.addDocument("essay_123.txt",
                "data structures and algorithms are important in computer science");

        detector.analyzeDocument("essay_123.txt");
    }
}
