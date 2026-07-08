package commands;
import java.util.Map;

public class CommandRegistry {
    public static final Map<String, CommandHandler> commandMap = Map.of(
        "PING", RedisCommands::handlePing,
        "ECHO", RedisCommands::handleEcho,
        "SET", RedisCommands::handleSet,
        "GET", RedisCommands::handleGet,
        "INCR", RedisCommands::handleIncr
    );
}