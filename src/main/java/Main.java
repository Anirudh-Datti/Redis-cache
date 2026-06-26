import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Queue;

import parser.ConnectionHandler;

public class Main {

    public void listen(Socket clientSocket) {
        try {
            InputStream inputStream = clientSocket.getInputStream();
            byte[] buffer = new byte[1024];
            int bytesRead;
            boolean clientMulti = false;
            Queue<ArrayList<String>> multiState = new ArrayDeque<>();
            ConnectionHandler connectionHandler = new ConnectionHandler();

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                // ArrayList<String> parsedInput = RespParser.parse(buffer, bytesRead);
                
                ArrayList<ArrayList<String>> commands = connectionHandler.onDataRecived(buffer, bytesRead);
                for (ArrayList<String> parsedInput: commands) {
                    String command = parsedInput.get(0);

                if (command.equalsIgnoreCase("EXEC")) {
                    if (clientMulti == false)
                        clientSocket.getOutputStream().write("-ERR EXEC without MULTI\r\n".getBytes());
                    else {
                        clientMulti = false;
                        clientSocket.getOutputStream().write((  "*" + multiState.size() + "\r\n").getBytes());
                        synchronized(CacheManager.cache) {
                            while (! multiState.isEmpty()) {
                                ArrayList<String> multiParsedInput = multiState.poll();
                                String multiCommand = multiParsedInput.get(0);
                                CommandHandler handler = CommandRegistry.commandMap
                                                        .getOrDefault(multiCommand.toUpperCase(), Main::handleUnknownCommand);
                                
                                handler.execute(clientSocket, multiParsedInput); 
                            }
                        }

                    }
                    continue;
                }
                else if (command.equalsIgnoreCase("MULTI")) {
                    clientMulti = true;
                    clientSocket.getOutputStream().write("+OK\r\n".getBytes());
                    continue;
                } else if (clientMulti == true) {
                    multiState.offer(parsedInput);
                    clientSocket.getOutputStream().write("+QUEUED\r\n".getBytes());
                    continue;
                }
                        
                
                
                CommandHandler handler = CommandRegistry.commandMap
                            .getOrDefault(command.toUpperCase(), Main::handleUnknownCommand);
                
                handler.execute(clientSocket, parsedInput);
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
    public static void handleUnknownCommand(Socket clientSocket, ArrayList<String> parsedInput) throws IOException {
        String response = "-ERR unknown command '" + parsedInput.get(0) + "'\r\n";
        clientSocket.getOutputStream().write(response.getBytes());
    }

    public static void main(String[] args) {
        System.out.println("==============redis cache=============  ");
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