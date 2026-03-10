import java.util.*;

class TokenBucket {
    int tokens;
    int maxTokens;
    long lastRefillTime;

    TokenBucket(int maxTokens) {
        this.maxTokens = maxTokens;
        this.tokens = maxTokens;
        this.lastRefillTime = System.currentTimeMillis();
    }

    synchronized String allowRequest() {
        long now = System.currentTimeMillis();
        if (now - lastRefillTime >= 3600000) {
            tokens = maxTokens;
            lastRefillTime = now;
        }

        if (tokens > 0) {
            tokens--;
            return "Allowed (" + tokens + " requests remaining)";
        } else {
            long retry = (3600000 - (now - lastRefillTime)) / 1000;
            return "Denied (0 requests remaining, retry after " + retry + "s)";
        }
    }

    String getStatus() {
        int used = maxTokens - tokens;
        long reset = (lastRefillTime + 3600000) / 1000;
        return "{used: " + used + ", limit: " + maxTokens + ", reset: " + reset + "}";
    }
}

public class DistributedRateLimiter {

    private HashMap<String, TokenBucket> clients = new HashMap<>();
    private int limit = 1000;

    public String checkRateLimit(String clientId) {
        clients.putIfAbsent(clientId, new TokenBucket(limit));
        return clients.get(clientId).allowRequest();
    }

    public String getRateLimitStatus(String clientId) {
        if (!clients.containsKey(clientId)) {
            return "{used: 0, limit: " + limit + ", reset: 0}";
        }
        return clients.get(clientId).getStatus();
    }

    public static void main(String[] args) {

        DistributedRateLimiter limiter = new DistributedRateLimiter();

        System.out.println("checkRateLimit(clientId=\"abc123\") → " +
                limiter.checkRateLimit("abc123"));

        System.out.println("checkRateLimit(clientId=\"abc123\") → " +
                limiter.checkRateLimit("abc123"));

        for (int i = 0; i < 998; i++) {
            limiter.checkRateLimit("abc123");
        }

        System.out.println("checkRateLimit(clientId=\"abc123\") → " +
                limiter.checkRateLimit("abc123"));

        System.out.println("getRateLimitStatus(\"abc123\") → " +
                limiter.getRateLimitStatus("abc123"));
    }
}
