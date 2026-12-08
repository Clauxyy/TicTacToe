package common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class MessageTest {

    @Test
    void messageWithParametersIsSerialized() {
        Message message = new Message(MessageType.MOVE, "1", "2");

        assertEquals("MOVE|1|2", message.toProtocol());
    }

    @Test
    void messageWithoutParametersIsSerialized() {
        Message message = new Message(MessageType.WAITING);

        assertEquals("WAITING", message.toProtocol());
    }

    @Test
    void messageIsParsedFromText() {
        Message message = Message.fromProtocol("JOIN|Ana");

        assertEquals(MessageType.JOIN, message.getType());
        assertArrayEquals(new String[]{"Ana"}, message.getData());
    }
}