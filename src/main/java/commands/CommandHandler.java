package commands;
import java.io.IOException;
import java.net.Socket;
import java.util.ArrayList;

import cache.Cache;

public interface CommandHandler {
    public void  execute(Socket clientSocket, ArrayList<String> args, Cache sharedCache) throws IOException;
}
