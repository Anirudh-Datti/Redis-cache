package parser;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;

public class ParserContext {
    public enum State {
        WAIT_TYPE, READ_ARRAY_SIZE, READ_BULK_LENGTH, READ_PAYLOAD
    };
    public State currentState = State.WAIT_TYPE;
    public int arrayCount = 0;
    public int bytesRemaining = 0;

    public ArrayList<String> currentCommand = new ArrayList<>();
    public ArrayList<ArrayList<String>> commands = new ArrayList<>();
    public ByteArrayOutputStream buffer = new ByteArrayOutputStream();

    /*
    * debugging;
    public void reset() {
        this.currentState = State.WAIT_TYPE;
        this.arrayCount = 0;
        this.bytesRemaining = 0;
        this.currentCommand.clear();
        this.commands.clear();
        this.buffer.reset();
    }
    public void get() {
        System.out.println(this.currentState + "\n" +
        this.arrayCount + "\n" +
        this.bytesRemaining +"\n" +
        this.currentCommand +"\n" +
        this.commands +"\n" +
        this.buffer );
    }
    */
}
