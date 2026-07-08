package cache;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class Expiry implements Runnable{
    
    private Map<String, Long> expiry = new HashMap<>();

    ExecutorService cleaner = Executors.newSingleThreadExecutor();
    public Expiry() {
        cleaner.submit(this);
    }
    public boolean isExpired(String key) {
        Long expiryTime = expiry.get(key);
        System.out.println(expiryTime + " " + System.currentTimeMillis());
        return (expiryTime != null && expiryTime < System.currentTimeMillis() )
                ? true : false;
    }
    public void run() {
        while (true) {
            try {
                Thread.sleep(5000);
                for (String key: expiry.keySet()) {
                    if (isExpired(key)) 
                        delete(key);
                }

            } catch (InterruptedException e) {
                System.out.println(e);
                break;
            }
        }
    }
    
    public void delete(String key) {
        expiry.remove(key);
    }

    public void setExpiry(String key, long tllMs) {
        expiry.put(key, tllMs + System.currentTimeMillis());
    }
    
}   

