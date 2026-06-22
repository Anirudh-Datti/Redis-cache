import java.util.Map;

public class CommandRegistry {
    public static final Map<String, CommandHandler> commandMap = Map.of(
        "PING", Main::handlePing,
        "ECHO", Main::handleEcho,
        "SET", Main::handleSet,
        "GET", Main::handleGet,
        "INCR", Main::handleIncr
    );
}