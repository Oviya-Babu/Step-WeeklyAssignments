import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class UsernameChecker {

    // username -> userId
    private Map<String, Integer> usernameMap;

    // username -> attempt frequency
    private Map<String, Integer> attemptCount;

    public UsernameChecker() {
        usernameMap = new ConcurrentHashMap<>();
        attemptCount = new ConcurrentHashMap<>();
    }

    // 1️⃣ Check availability
    public boolean checkAvailability(String username) {
        attemptCount.put(username, attemptCount.getOrDefault(username, 0) + 1);
        return !usernameMap.containsKey(username);
    }

    // 2️⃣ Register user
    public void registerUser(String username, int userId) {
        usernameMap.put(username, userId);
    }

    // 3️⃣ Suggest alternatives
    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();

        // Append numbers
        for (int i = 1; i <= 5; i++) {
            String suggestion = username + i;
            if (!usernameMap.containsKey(suggestion)) {
                suggestions.add(suggestion);
            }
        }

        // Replace underscore with dot
        String alt = username.replace("_", ".");
        if (!usernameMap.containsKey(alt)) {
            suggestions.add(alt);
        }

        // Add prefix variation
        String prefix = "the_" + username;
        if (!usernameMap.containsKey(prefix)) {
            suggestions.add(prefix);
        }

        return suggestions;
    }

    // 4️⃣ Get most attempted username
    public String getMostAttempted() {
        String maxUser = null;
        int maxCount = 0;

        for (Map.Entry<String, Integer> entry : attemptCount.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                maxUser = entry.getKey();
            }
        }

        if (maxUser == null) return "No attempts yet";
        return maxUser + " (" + maxCount + " attempts)";
    }

    // 5️⃣ Display all registered users (for testing)
    public void displayUsers() {
        System.out.println("\nRegistered Users:");
        for (Map.Entry<String, Integer> entry : usernameMap.entrySet()) {
            System.out.println(entry.getKey() + " -> ID: " + entry.getValue());
        }
    }

    // 🔹 Main method (Console Menu)
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        UsernameChecker system = new UsernameChecker();

        int choice;
        int userIdCounter = 1;

        do {
            System.out.println("\n===== Username Checker System =====");
            System.out.println("1. Check Username Availability");
            System.out.println("2. Register Username");
            System.out.println("3. Suggest Alternatives");
            System.out.println("4. Most Attempted Username");
            System.out.println("5. Display Users");
            System.out.println("0. Exit");
            System.out.print("Enter choice: ");
            choice = sc.nextInt();
            sc.nextLine(); // consume newline

            switch (choice) {
                case 1:
                    System.out.print("Enter username: ");
                    String uname = sc.nextLine();

                    if (system.checkAvailability(uname)) {
                        System.out.println("✅ Username is available");
                    } else {
                        System.out.println("❌ Username is already taken");
                    }
                    break;

                case 2:
                    System.out.print("Enter username to register: ");
                    String newUser = sc.nextLine();

                    if (system.checkAvailability(newUser)) {
                        system.registerUser(newUser, userIdCounter++);
                        System.out.println("✅ User registered successfully!");
                    } else {
                        System.out.println("❌ Username already taken!");
                    }
                    break;

                case 3:
                    System.out.print("Enter username: ");
                    String base = sc.nextLine();

                    List<String> suggestions = system.suggestAlternatives(base);
                    System.out.println("Suggestions: " + suggestions);
                    break;

                case 4:
                    System.out.println("Most Attempted: " + system.getMostAttempted());
                    break;

                case 5:
                    system.displayUsers();
                    break;

                case 0:
                    System.out.println("Exiting...");
                    break;

                default:
                    System.out.println("Invalid choice!");
            }

        } while (choice != 0);

        sc.close();
    }
}