package commands;
import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;
import cache.Cache;


public class RedisCommands {
    public static void handlePing(Socket clientSocket, ArrayList<String> parsedInput, Cache sharedCache) throws IOException {
        clientSocket.getOutputStream().write("+PONG\r\n".getBytes());
    }
    public static void handleEcho(Socket clientSocket, ArrayList<String> parsedInput, Cache sharedCache) throws IOException {
        String response = parsedInput.get(1);
        response = "$" + response.length() + "\r\n" + response + "\r\n";
        clientSocket.getOutputStream().write(response.getBytes());
    }
    public static void handleSet(Socket clientSocket, ArrayList<String> parsedInput, Cache sharedCache) throws IOException {
        String key = parsedInput.get(1);
        String value = parsedInput.get(2);
        if (parsedInput.size() > 3 && parsedInput.get(3).equalsIgnoreCase("px")) {
            Long ttlMs = Long.parseLong(parsedInput.get(4));
            sharedCache.set(key, value, ttlMs);
        } else {
            sharedCache.set(key, value);
        }
        clientSocket.getOutputStream().write("+OK\r\n".getBytes());
        
    }

    public static void handleGet(Socket clientSocket, ArrayList<String> parsedInput, Cache sharedCache) throws IOException {
        String key = parsedInput.get(1);
        String value = sharedCache.get(key);
        if (value != null) {
            String bulkString = "$" + value.length() + "\r\n" + value + "\r\n";
            clientSocket.getOutputStream().write(bulkString.getBytes());
        } else {
            clientSocket.getOutputStream().write("$-1\r\n".getBytes());
        }

    //     if (sharedCache.containsKey(key)) {
    //         String value = CacheManager.cache.get(key);
    //         if (CacheManager.expiry.containsKey(key)) {
    //             Long expiryTime = CacheManager.expiry.get(key);
    //             Long currentTime = System.currentTimeMillis();
    //             if (currentTime > expiryTime) {
    //                 CacheManager.cache.remove(key);
    //                 CacheManager.expiry.remove(key);
    //                 clientSocket.getOutputStream().write("$-1\r\n".getBytes());
    //                 return;
    //             }
            
    //         String bulkString = "$" + value.length() + "\r\n" + value + "\r\n";
    //         clientSocket.getOutputStream().write(bulkString.getBytes());
    //     } else {
    //         clientSocket.getOutputStream().write("$-1\r\n".getBytes());
    //     }
    // }
    }
    public static void handleIncr(Socket clientSocket, ArrayList<String> parsedInput, Cache sharedCache) throws IOException {
        synchronized (sharedCache) {
            String key = parsedInput.get(1);
            String value = sharedCache.getOrDefault(key, "0");
            try {
                Long num = Long.parseLong(value);
                num++;
                sharedCache.set(key, Long.toString(num));
                clientSocket.getOutputStream().write((":" + num + "\r\n").getBytes());
            } catch (NumberFormatException e) {
                clientSocket.getOutputStream().write("-ERR value is not an integer or out of range\r\n".getBytes());
            }
        }
    }
    public static void handleUnknownCommand(Socket clientSocket, ArrayList<String> parsedInput, Cache sharedCache) throws IOException {
        String response = "-ERR unknown command '" + parsedInput.get(0) + "'\r\n";
        clientSocket.getOutputStream().write(response.getBytes());

    }
}
