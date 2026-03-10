import java.util.*;

public class UsernameAvalabilityChecker {

    // HashMap to store username -> userId
    private HashMap<String, Integer> userMap;

    // HashMap to store username attempt frequency
    private HashMap<String, Integer> attemptMap;

    // Constructor
    public UsernameAvalabilityChecker() {
        userMap = new HashMap<>();
        attemptMap = new HashMap<>();

        // Existing users
        userMap.put("john_doe", 101);
        userMap.put("admin", 1);
        userMap.put("alex", 102);
    }

    // Method to check availability
    public boolean checkAvailability(String username) {

        // Count attempts
        attemptMap.put(username, attemptMap.getOrDefault(username, 0) + 1);

        return !userMap.containsKey(username);
    }

    // Method to suggest alternative usernames
    public List<String> suggestAlternatives(String username) {

        List<String> suggestions = new ArrayList<>();

        suggestions.add(username + "1");
        suggestions.add(username + "2");
        suggestions.add(username.replace("_", "."));

        return suggestions;
    }

    // Method to get most attempted username
    public String getMostAttempted() {

        String mostAttempted = "";
        int maxAttempts = 0;

        for (Map.Entry<String, Integer> entry : attemptMap.entrySet()) {

            if (entry.getValue() > maxAttempts) {
                maxAttempts = entry.getValue();
                mostAttempted = entry.getKey();
            }
        }

        return mostAttempted + " (" + maxAttempts + " attempts)";
    }

    // Main method
    public static void main(String[] args) {

        UsernameAvalabilityChecker checker = new UsernameAvalabilityChecker();

        System.out.println("checkAvailability(\"john_doe\") → "
                + checker.checkAvailability("john_doe"));

        System.out.println("checkAvailability(\"jane_smith\") → "
                + checker.checkAvailability("jane_smith"));

        System.out.println("\nSuggested alternatives for john_doe:");
        System.out.println(checker.suggestAlternatives("john_doe"));

        // Simulating attempts
        for (int i = 0; i < 5; i++) {
            checker.checkAvailability("admin");
        }

        for (int i = 0; i < 3; i++) {
            checker.checkAvailability("john_doe");
        }

        System.out.println("\nMost attempted username:");
        System.out.println(checker.getMostAttempted());
    }
}