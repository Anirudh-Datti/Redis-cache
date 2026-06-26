package parser;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

public class RespParser {
    public void parse(byte b, ParserContext context) {
        
        switch (context.currentState) {
            case WAIT_TYPE:
                if (b == '*') context.currentState = ParserContext.State.READ_ARRAY_SIZE;
                if (b == '$') context.currentState = ParserContext.State.READ_BULK_LENGTH;
                break;
            case READ_ARRAY_SIZE:
                if (b >= '0' && b <= '9') {
                    context.arrayCount = (context.arrayCount * 10) + (b - '0');
                }
                else if (b == '\r') {
                    context.currentState = ParserContext.State.WAIT_TYPE;
                }
                break;
            case READ_BULK_LENGTH:
                if (b >= '0' && b <= '9') {
                    context.bytesRemaining = (context.bytesRemaining * 10) + (b - '0');
                }
                else if (b == '\r') {
                    context.currentState = ParserContext.State.READ_PAYLOAD;
                }
                break;
            case READ_PAYLOAD:
                if (b == '\n' && context.buffer.size() == 0) 
                    break;
                
                context.buffer.write(b);
                context.bytesRemaining--;
                if (context.bytesRemaining == 0) {
                    // found the command /string, push it into the commands list
                    context.arrayCount--;
                    context.currentCommand.add(context.buffer.toString(StandardCharsets.UTF_8));
                    context.buffer.reset();
                    context.currentState = ParserContext.State.WAIT_TYPE;
                    
                }
                if (context.arrayCount == 0) {
                    context.commands.add(new ArrayList<>(context.currentCommand));
                    context.currentCommand.clear();
                    context.currentState = ParserContext.State.WAIT_TYPE;
                    System.out.println("Done!");
                }
                break;
            default: 
                break;
        }
        context.get();
        

    }
}
