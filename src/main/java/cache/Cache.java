package cache;

// NOTE: every method in this interface must be thread-safe.
// multiple clients call these same methods concurrently.
public interface Cache {
    void set(String key, String value);
    void set(String key, String value, long tllMs);
    String get(String key);
    String getOrDefault(String key, String defaultValue);
    void delete(String key);
}
