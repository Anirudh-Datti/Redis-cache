import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import cache.Cache;
import cache.LruCache;


public class Main {
    public static void main(String[] args) {
        System.out.println("==============redis cache=============");
        ServerSocket serverSocket = null;
        int port = 6379;
        try {
            serverSocket = new ServerSocket(port);
            serverSocket.setReuseAddress(true);

            ExecutorService executor = Executors.newFixedThreadPool(8);
            Cache sharedCache = new LruCache(100);

            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler clientHandler = new ClientHandler(clientSocket, sharedCache);
                executor.submit(clientHandler);
            }
        } catch (IOException e) {
            System.out.println(e);
        } finally {
            try {
                if (serverSocket != null) serverSocket.close();
            } catch (Exception e) {
                System.out.println(e);
            }
        }
    }
}