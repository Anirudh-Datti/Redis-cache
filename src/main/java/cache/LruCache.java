package cache;

import java.util.HashMap;
import java.util.Map;

public class LruCache implements Cache {

    class Node {
        String key;
        String value;
        Node next;
        Node prev;

        Node (String key, String value) {
            this.key = key;
            this.value = value;
            this.next = null;
            this.prev = null;
        }
    }

    private Map<String, Node> cache = new HashMap<>();
    private Map<String, Long> expiry = new HashMap<>();
    private int capacity;

    Node head = new Node("-1", "-1");
    Node tail = new Node("-1", "-1");

    public LruCache(int capacity) {
        this.head.next = tail;
        this.tail.prev = head;
        this.capacity = capacity;
    }
    
    public void removeLru() {
        Node lru = tail.prev;

        lru.prev.next = tail;
        tail.prev = lru.prev;

        lru.prev = null;
        lru.next = null;
        String key = lru.key;
        cache.remove(key, lru);
        expiry.remove(key);
    }
    private void detachNode(Node nd) {
        Node prevNd = nd.prev;
        Node nextNd = nd.next;
        prevNd.next = nextNd;
        nextNd.prev = prevNd;
        nd.prev = null;
        nd.next = null;
    }
    private void moveFront(Node nd) {
        detachNode(nd);
        nd.next = head.next;
        head.next = nd;
        nd.next.prev = nd;
        nd.prev = head;
    }
    
    @Override
    public synchronized void set(String key, String value, long ttlMs) {
        set(key, value);
        expiry.put(key, System.currentTimeMillis() + ttlMs);
    }
    @Override
    public synchronized void set(String key, String value) {
        if (cache.containsKey(key)) {
            Node nd = cache.get(key);
            nd.value = value;
            if (expiry.containsKey(key)) {
                expiry.remove(key);
            }
            moveFront(nd);
            return;
        }
        if (capacity == cache.size()) 
            removeLru();  
        Node nd = new Node(key, value);
        nd.next = head.next;
        head.next = nd;
        nd.next.prev = nd;
        nd.prev = head;
        cache.put(key, nd);
    }
    
    @Override
    public synchronized String get(String key) {
        if (cache.containsKey(key)) {
            if (expiry.containsKey(key)) {
                long exp = expiry.get(key);
                if (exp < System.currentTimeMillis()) {
                    delete(key);
                    return null;
                }
            }
            Node nd = cache.get(key);
            String val = nd.value;
            moveFront(nd);
            return val;
        }
        return null;
    }
    
    @Override
    public synchronized String getOrDefault(String key, String defaultValue) {
        String v;
        return ((v = get(key)) != null) 
            ? v
            : defaultValue;
    }

    @Override
    public synchronized void delete(String key) {
        Node nd = cache.get(key);
        if (nd != null) 
            detachNode(nd);
        
        cache.remove(key);
        expiry.remove(key);
    }
}
