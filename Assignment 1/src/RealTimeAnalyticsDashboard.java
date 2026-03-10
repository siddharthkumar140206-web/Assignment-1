import java.util.*;

class Event {
    String url;
    String userId;
    String source;

    Event(String url, String userId, String source) {
        this.url = url;
        this.userId = userId;
        this.source = source;
    }
}

public class RealTimeAnalyticsDashboard {

    private HashMap<String, Integer> pageViews = new HashMap<>();
    private HashMap<String, Set<String>> uniqueVisitors = new HashMap<>();
    private HashMap<String, Integer> sourceCount = new HashMap<>();

    public void processEvent(Event e) {
        pageViews.put(e.url, pageViews.getOrDefault(e.url, 0) + 1);

        uniqueVisitors.putIfAbsent(e.url, new HashSet<>());
        uniqueVisitors.get(e.url).add(e.userId);

        sourceCount.put(e.source, sourceCount.getOrDefault(e.source, 0) + 1);
    }

    public void getDashboard() {

        List<Map.Entry<String, Integer>> pages =
                new ArrayList<>(pageViews.entrySet());

        pages.sort((a, b) -> b.getValue() - a.getValue());

        System.out.println("Top Pages:");

        int limit = Math.min(10, pages.size());
        for (int i = 0; i < limit; i++) {

            String url = pages.get(i).getKey();
            int views = pages.get(i).getValue();
            int unique = uniqueVisitors.get(url).size();

            System.out.println((i + 1) + ". " + url +
                    " - " + views + " views (" + unique + " unique)");
        }

        System.out.println("\nTraffic Sources:");

        int total = 0;
        for (int v : sourceCount.values()) total += v;

        for (String src : sourceCount.keySet()) {
            int count = sourceCount.get(src);
            double percent = (count * 100.0) / total;
            System.out.printf("%s: %.0f%%\n", src, percent);
        }
    }

    public static void main(String[] args) {

        RealTimeAnalyticsDashboard dashboard =
                new RealTimeAnalyticsDashboard();

        dashboard.processEvent(
                new Event("/article/breaking-news","user_123","Google"));

        dashboard.processEvent(
                new Event("/article/breaking-news","user_456","Facebook"));

        dashboard.processEvent(
                new Event("/sports/championship","user_789","Direct"));

        dashboard.processEvent(
                new Event("/sports/championship","user_111","Google"));

        dashboard.processEvent(
                new Event("/sports/championship","user_222","Google"));

        dashboard.processEvent(
                new Event("/article/breaking-news","user_333","Direct"));

        dashboard.getDashboard();
    }
}