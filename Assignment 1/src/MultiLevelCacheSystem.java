import java.util.*;

public class MultiLevelCacheSystem {

    static class Video {
        String id;
        String data;
        Video(String id, String data) {
            this.id = id;
            this.data = data;
        }
    }

    private int L1_CAPACITY = 10000;
    private int L2_CAPACITY = 100000;

    private LinkedHashMap<String, Video> L1 = new LinkedHashMap<>(L1_CAPACITY,0.75f,true){
        protected boolean removeEldestEntry(Map.Entry<String,Video> e){
            return size() > L1_CAPACITY;
        }
    };

    private LinkedHashMap<String, Video> L2 = new LinkedHashMap<>(L2_CAPACITY,0.75f,true){
        protected boolean removeEldestEntry(Map.Entry<String,Video> e){
            return size() > L2_CAPACITY;
        }
    };

    private HashMap<String, Video> L3 = new HashMap<>();
    private HashMap<String,Integer> accessCount = new HashMap<>();

    private int L1Hits=0,L2Hits=0,L3Hits=0;

    public MultiLevelCacheSystem(){
        L3.put("video_123", new Video("video_123","Movie Data A"));
        L3.put("video_999", new Video("video_999","Movie Data B"));
    }

    public Video getVideo(String id){

        if(L1.containsKey(id)){
            L1Hits++;
            System.out.println("→ L1 Cache HIT (0.5ms)");
            return L1.get(id);
        }

        System.out.println("→ L1 Cache MISS (0.5ms)");

        if(L2.containsKey(id)){
            L2Hits++;
            System.out.println("→ L2 Cache HIT (5ms)");
            Video v=L2.get(id);
            L1.put(id,v);
            System.out.println("→ Promoted to L1");
            return v;
        }

        System.out.println("→ L2 Cache MISS");

        if(L3.containsKey(id)){
            L3Hits++;
            System.out.println("→ L3 Database HIT (150ms)");
            Video v=L3.get(id);
            L2.put(id,v);
            accessCount.put(id,accessCount.getOrDefault(id,0)+1);
            System.out.println("→ Added to L2 (access count: "+accessCount.get(id)+")");
            return v;
        }

        return null;
    }

    public void getStatistics(){
        int total=L1Hits+L2Hits+L3Hits;
        double l1Rate=(L1Hits*100.0)/total;
        double l2Rate=(L2Hits*100.0)/total;
        double l3Rate=(L3Hits*100.0)/total;

        System.out.println("getStatistics() →");
        System.out.println("L1: Hit Rate "+String.format("%.0f",l1Rate)+"%, Avg Time: 0.5ms");
        System.out.println("L2: Hit Rate "+String.format("%.0f",l2Rate)+"%, Avg Time: 5ms");
        System.out.println("L3: Hit Rate "+String.format("%.0f",l3Rate)+"%, Avg Time: 150ms");
        System.out.println("Overall: Hit Rate "+String.format("%.0f",(l1Rate+l2Rate+l3Rate))+"%");
    }

    public static void main(String[] args){

        MultiLevelCacheSystem cache=new MultiLevelCacheSystem();

        System.out.println("getVideo(\"video_123\")");
        cache.getVideo("video_123");

        System.out.println("\ngetVideo(\"video_123\") [second request]");
        cache.getVideo("video_123");

        System.out.println("\ngetVideo(\"video_999\")");
        cache.getVideo("video_999");

        System.out.println();
        cache.getStatistics();
    }
}
