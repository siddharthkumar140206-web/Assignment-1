import java.util.*;

class Transaction {
    int id;
    int amount;
    String merchant;
    String account;
    int time;

    Transaction(int id, int amount, String merchant, String account, int time) {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.account = account;
        this.time = time;
    }
}

public class FinancialTransactionAnalyzer {

    List<Transaction> transactions = new ArrayList<>();

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    public List<String> findTwoSum(int target) {
        HashMap<Integer, Transaction> map = new HashMap<>();
        List<String> result = new ArrayList<>();

        for (Transaction t : transactions) {
            int complement = target - t.amount;
            if (map.containsKey(complement)) {
                result.add("(id:" + map.get(complement).id + ", id:" + t.id + ")");
            }
            map.put(t.amount, t);
        }
        return result;
    }

    public List<String> findTwoSumWithTimeWindow(int target, int windowMinutes) {
        HashMap<Integer, Transaction> map = new HashMap<>();
        List<String> result = new ArrayList<>();

        for (Transaction t : transactions) {
            int complement = target - t.amount;
            if (map.containsKey(complement)) {
                Transaction prev = map.get(complement);
                if (Math.abs(t.time - prev.time) <= windowMinutes) {
                    result.add("(id:" + prev.id + ", id:" + t.id + ")");
                }
            }
            map.put(t.amount, t);
        }
        return result;
    }

    public List<List<Integer>> findKSum(int k, int target) {
        List<List<Integer>> result = new ArrayList<>();
        backtrack(0, k, target, new ArrayList<>(), result);
        return result;
    }

    private void backtrack(int start, int k, int target, List<Integer> current, List<List<Integer>> result) {
        if (k == 0 && target == 0) {
            result.add(new ArrayList<>(current));
            return;
        }
        if (k == 0 || start >= transactions.size()) return;

        for (int i = start; i < transactions.size(); i++) {
            Transaction t = transactions.get(i);
            current.add(t.id);
            backtrack(i + 1, k - 1, target - t.amount, current, result);
            current.remove(current.size() - 1);
        }
    }

    public void detectDuplicates() {
        HashMap<String, List<String>> map = new HashMap<>();

        for (Transaction t : transactions) {
            String key = t.amount + "-" + t.merchant;
            map.putIfAbsent(key, new ArrayList<>());
            map.get(key).add(t.account);
        }

        for (String key : map.keySet()) {
            List<String> accounts = map.get(key);
            Set<String> unique = new HashSet<>(accounts);
            if (unique.size() > 1) {
                String[] parts = key.split("-");
                System.out.println("{amount:" + parts[0] + ", merchant:\""
                        + parts[1] + "\", accounts:" + unique + "}");
            }
        }
    }

    public static void main(String[] args) {

        FinancialTransactionAnalyzer system = new FinancialTransactionAnalyzer();

        system.addTransaction(new Transaction(1, 500, "Store A", "acc1", 600));
        system.addTransaction(new Transaction(2, 300, "Store B", "acc2", 615));
        system.addTransaction(new Transaction(3, 200, "Store C", "acc3", 630));
        system.addTransaction(new Transaction(4, 500, "Store A", "acc2", 640));

        System.out.println("findTwoSum(target=500) → " + system.findTwoSum(500));

        System.out.println("findTwoSumWithTimeWindow(target=500, window=60) → "
                + system.findTwoSumWithTimeWindow(500, 60));

        System.out.println("findKSum(k=3, target=1000) → " + system.findKSum(3, 1000));

        System.out.println("detectDuplicates() → ");
        system.detectDuplicates();
    }
}
