import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Main {

    public void listen(Socket clientSocket) {
        try {
            InputStream inputStream = clientSocket.getInputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                ArrayList<String> parsedInput = RespParser.parse(buffer, bytesRead);
                String command = parsedInput.get(0);
                CommandHandler handler = CommandRegistry.commandMap
                            .getOrDefault(command.toUpperCase(), null);
                if (handler != null) {
                    handler.execute(clientSocket, parsedInput);
                } else {
                    String response = "-ERR unknown command '" + command + "'\r\n";
                    clientSocket.getOutputStream().write(response.getBytes());
                }
            }

        } catch (IOException e) {
            System.out.println("IOException: " + e.getMessage());
        } finally {
            try {
                if (clientSocket != null) clientSocket.close();
            } catch (IOException e) {
                System.out.println("IOException: " + e.getMessage());
            }
        }
    }

    public static void handlePing(Socket clientSocket, ArrayList<String> parsedInput) throws IOException {
        clientSocket.getOutputStream().write("+PONG\r\n".getBytes());
    }
    public static void handleEcho(Socket clientSocket, ArrayList<String> parsedInput) throws IOException {
        String response = parsedInput.get(1);
        response = "$" + response.length() + "\r\n" + response + "\r\n";
        clientSocket.getOutputStream().write(response.getBytes());
    }
    public static void handleSet(Socket clientSocket, ArrayList<String> parsedInput) throws IOException {
        String key = parsedInput.get(1);
        String value = parsedInput.get(2);
        if (parsedInput.size() > 3 && parsedInput.get(3).equalsIgnoreCase("px")) {
            Long expiryTimeInMs = System.currentTimeMillis() + Long.parseLong(parsedInput.get(4));
            CacheManager.expiry.put(key, expiryTimeInMs);
        }
        CacheManager.cache.put(key, value);
        clientSocket.getOutputStream().write("+OK\r\n".getBytes());
    }
    public static void handleGet(Socket clientSocket, ArrayList<String> parsedInput) throws IOException {
        String key = parsedInput.get(1);
        if (CacheManager.cache.containsKey(key)) {
            String value = CacheManager.cache.get(key);
            if (CacheManager.expiry.containsKey(key)) {
                Long expiryTime = CacheManager.expiry.get(key);
                Long currentTime = System.currentTimeMillis();
                if (currentTime > expiryTime) {
                    CacheManager.cache.remove(key);
                    CacheManager.expiry.remove(key);
                    clientSocket.getOutputStream().write("$-1\r\n".getBytes());
                    return;
                }
            }
            String bulkString = "$" + value.length() + "\r\n" + value + "\r\n";
            clientSocket.getOutputStream().write(bulkString.getBytes());
        } else {
            clientSocket.getOutputStream().write("$-1\r\n".getBytes());
        }
    }
    public static void handleIncr(Socket clientSocket, ArrayList<String> parsedInput) throws IOException {
        String key = parsedInput.get(1);
        String value = CacheManager.cache.getOrDefault(key, "0");

        try {
            Long num = Long.parseLong(value);
            num++;
            CacheManager.cache.put(key, Long.toString(num));
            clientSocket.getOutputStream().write((":" + num + "\r\n").getBytes());
        } catch (NumberFormatException e) {
            clientSocket.getOutputStream().write("-ERR value is not an integer or out of range\r\n".getBytes());
        }
    }


    public static void main(String[] args) {
        System.out.println("==============redis cache===========");
        ServerSocket serverSocket = null;
        int port = 6379;
        try {
            serverSocket = new ServerSocket(port);
            serverSocket.setReuseAddress(true);
            Main main = new Main();
            while (true) {
                Socket clientSocket = serverSocket.accept();
                Runnable task = () -> main.listen(clientSocket);
                Thread thread = new Thread(task);
                thread.start();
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