import java.util.*;

public class FlashSaleInventoryManager {

    // productId -> stock count
    private HashMap<String, Integer> stockMap;

    // productId -> waiting list (FIFO)
    private HashMap<String, LinkedHashMap<Integer, Integer>> waitingList;

    public FlashSaleInventoryManager() {
        stockMap = new HashMap<>();
        waitingList = new HashMap<>();

        // Initial stock
        stockMap.put("IPHONE15_256GB", 100);

        waitingList.put("IPHONE15_256GB", new LinkedHashMap<>());
    }

    // Check stock availability
    public int checkStock(String productId) {

        return stockMap.getOrDefault(productId, 0);
    }

    // Purchase item
    public synchronized String purchaseItem(String productId, int userId) {

        int stock = stockMap.getOrDefault(productId, 0);

        if (stock > 0) {

            stockMap.put(productId, stock - 1);

            return "Success, " + (stock - 1) + " units remaining";
        }
        else {

            LinkedHashMap<Integer, Integer> queue = waitingList.get(productId);

            int position = queue.size() + 1;
            queue.put(userId, position);

            return "Added to waiting list, position #" + position;
        }
    }

    // Display waiting list
    public void showWaitingList(String productId) {

        LinkedHashMap<Integer, Integer> queue = waitingList.get(productId);

        for (Map.Entry<Integer, Integer> entry : queue.entrySet()) {
            System.out.println("User " + entry.getKey() +
                    " → Position #" + entry.getValue());
        }
    }

    public static void main(String[] args) {

        FlashSaleInventoryManager manager = new FlashSaleInventoryManager();

        System.out.println("checkStock(\"IPHONE15_256GB\") → "
                + manager.checkStock("IPHONE15_256GB") + " units available");

        System.out.println(manager.purchaseItem("IPHONE15_256GB", 12345));

        System.out.println(manager.purchaseItem("IPHONE15_256GB", 67890));

        // Simulate stock finishing
        for (int i = 0; i < 98; i++) {
            manager.purchaseItem("IPHONE15_256GB", 10000 + i);
        }

        // Now stock is 0
        System.out.println(manager.purchaseItem("IPHONE15_256GB", 99999));

        System.out.println("\nWaiting List:");
        manager.showWaitingList("IPHONE15_256GB");
    }
}