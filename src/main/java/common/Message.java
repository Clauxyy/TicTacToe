package common;

public class Message {

    private MessageType type;
    private String[] data;

    public Message(MessageType type, String... data) {
        this.type = type;
        this.data = data;
    }

    public MessageType getType() {
        return type;
    }

    public String[] getData() {
        return data;
    }

    public String toProtocol() {
        StringBuilder result = new StringBuilder(type.name());

        for (String value : data) {
            result.append("|").append(value);
        }

        return result.toString();
    }

    public static Message fromProtocol(String protocol) {
        String[] parts = protocol.split("\\|", -1);

        MessageType type = MessageType.valueOf(parts[0]);
        String[] data = new String[parts.length - 1];

        System.arraycopy(parts, 1, data, 0, data.length);

        return new Message(type, data);
    }
}