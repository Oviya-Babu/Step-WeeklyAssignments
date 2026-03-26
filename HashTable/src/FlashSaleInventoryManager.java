import java.util.*;
import java.util.concurrent.*;

public class FlashSaleInventoryManager {

    // productId -> stock count
    private ConcurrentHashMap<String, Integer> inventory;

    // productId -> waiting list (FIFO)
    private ConcurrentHashMap<String, Queue<Integer>> waitingList;

    public FlashSaleInventoryManager() {
        inventory = new ConcurrentHashMap<>();
        waitingList = new ConcurrentHashMap<>();
    }

    // 1️⃣ Add product
    public void addProduct(String productId, int stock) {
        inventory.put(productId, stock);
        waitingList.put(productId, new ConcurrentLinkedQueue<>());
    }

    // 2️⃣ Check stock (O(1))
    public int checkStock(String productId) {
        return inventory.getOrDefault(productId, 0);
    }

    // 3️⃣ Purchase item (Thread-safe)
    public String purchaseItem(String productId, int userId) {

        synchronized (productId.intern()) { // ensures per-product locking

            int stock = inventory.getOrDefault(productId, 0);

            if (stock > 0) {
                inventory.put(productId, stock - 1);
                return "✅ Success! Remaining stock: " + (stock - 1);
            } else {
                Queue<Integer> queue = waitingList.get(productId);
                queue.add(userId);
                return "⏳ Out of stock! Added to waiting list. Position: " + queue.size();
            }
        }
    }

    // 4️⃣ Restock product and serve waiting list
    public void restock(String productId, int quantity) {

        synchronized (productId.intern()) {

            int currentStock = inventory.getOrDefault(productId, 0);
            Queue<Integer> queue = waitingList.get(productId);

            currentStock += quantity;

            // Serve waiting list first
            while (currentStock > 0 && !queue.isEmpty()) {
                int user = queue.poll();
                currentStock--;
                System.out.println("🎉 Notified user " + user + " for purchase!");
            }

            inventory.put(productId, currentStock);
        }
    }

    // 5️⃣ Display waiting list
    public void showWaitingList(String productId) {
        Queue<Integer> queue = waitingList.get(productId);
        System.out.println("Waiting List: " + queue);
    }

    // 🔹 Simulation for concurrency
    public static void main(String[] args) throws InterruptedException {

        FlashSaleInventoryManager system = new FlashSaleInventoryManager();

        String product = "IPHONE15_256GB";
        system.addProduct(product, 100);

        System.out.println("Initial Stock: " + system.checkStock(product));

        // Simulate 50,000 users with thread pool
        ExecutorService executor = Executors.newFixedThreadPool(50);

        for (int i = 1; i <= 200; i++) { // simulate 200 users (can scale up)
            int userId = i;

            executor.submit(() -> {
                String result = system.purchaseItem(product, userId);
                System.out.println("User " + userId + ": " + result);
            });
        }

        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);

        System.out.println("\nFinal Stock: " + system.checkStock(product));
        system.showWaitingList(product);

        // Restock example
        System.out.println("\nRestocking 10 units...");
        system.restock(product, 10);

        System.out.println("Stock after restock: " + system.checkStock(product));
        system.showWaitingList(product);
    }
}