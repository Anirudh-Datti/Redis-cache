import java.io.IOException;
import java.io.InputStream;
import java.net.Socket;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Queue;

import parser.ConnectionHandler;

public class ClientHandler implements Runnable{
    private final Socket clientSocket;
    ClientHandler (Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    @Override
    public void run() {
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
                                                        .getOrDefault(multiCommand.toUpperCase(), RedisCommands::handleUnknownCommand);
                                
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
                            .getOrDefault(command.toUpperCase(), RedisCommands::handleUnknownCommand);
                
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
                                                        .getOrDefault(multiCommand.toUpperCase(), RedisCommands::handleUnknownCommand);
                                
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
                            .getOrDefault(command.toUpperCase(), RedisCommands::handleUnknownCommand);
                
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
}
