package parser;

import java.util.ArrayList;

public class ConnectionHandler {
    ParserContext context = new ParserContext();
    RespParser parser = new RespParser();

    public ArrayList<ArrayList<String>> onDataRecived(byte[] buffer, int bytesRead) {
        for (int i = 0; i < bytesRead; i++) {
            byte b = buffer[i];
            parser.parse(b, context);
        }
        context.get();
        ArrayList<ArrayList<String>> commands = new ArrayList<>();
        for (ArrayList<String> command: context.commands) {
            commands.add(new ArrayList<>(command));
        }
        System.out.println("Parsed: " + commands);
        context.reset();
        return commands;
    }
}
