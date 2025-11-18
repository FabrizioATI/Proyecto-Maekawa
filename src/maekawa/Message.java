package maekawa;

/**
 * Mensaje simple entre nodos (simulado).
 */
public class Message {
    private final MessageType type;
    private final int fromId;

    public Message(MessageType type, int fromId) {
        this.type = type;
        this.fromId = fromId;
    }

    public MessageType getType() {
        return type;
    }

    public int getFromId() {
        return fromId;
    }

    @Override
    public String toString() {
        return "Message{" +
                "type=" + type +
                ", fromId=" + fromId +
                '}';
    }
}
