import java.util.concurrent.ConcurrentHashMap;

public class CacheManager {
    public static ConcurrentHashMap<String, String> cache = new ConcurrentHashMap<>();
    public static ConcurrentHashMap<String, Long> expiry = new ConcurrentHashMap<>();
}
