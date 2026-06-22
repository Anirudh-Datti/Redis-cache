import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class RespParser {
    public static ArrayList<String> parse(byte[] buffer, int bytesRead) {
        //first convert it into a redable string 
        //then splitit

        String command = new String(buffer, 0, bytesRead, StandardCharsets.UTF_8);
        String[] commands = command.split("\r\n");
        ArrayList<String> necessaryCommands = new ArrayList<>();
        for (String cmd: commands) {
            if (cmd.startsWith("*") || cmd.startsWith("$"))
                continue;
            necessaryCommands.add(cmd);
            
        }
        return necessaryCommands;

    }
}
