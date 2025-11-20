package maekawa;

/**
 * Esta clase representa un mensaje que un nodo envía a otro
 * dentro del algoritmo de Maekawa.
 *
 * Cada mensaje incluye:
 * - El tipo de mensaje (REQUEST, REPLY o RELEASE),
 * - El ID del nodo que lo envía.
 *
 * Es una forma simple de simular la comunicación entre nodos.
 */
public class Message {

    // Tipo de mensaje enviado (solicitud, permiso o liberación)
    private final MessageType type;

    // ID del nodo que envió el mensaje
    private final int fromId;

    /**
     * Crea un nuevo mensaje indicando su tipo y quién lo envía.
     *
     * @param type   Tipo de mensaje (REQUEST, REPLY, RELEASE)
     * @param fromId ID del nodo que envía el mensaje
     */
    public Message(MessageType type, int fromId) {
        this.type = type;
        this.fromId = fromId;
    }

    /**
     * Devuelve el tipo del mensaje.
     */
    public MessageType getType() {
        return type;
    }

    /**
     * Devuelve el ID del nodo que envió el mensaje.
     */
    public int getFromId() {
        return fromId;
    }

    /**
     * Representación simple del mensaje para mostrarlo en pantalla.
     */
    @Override
    public String toString() {
        return "Message{" +
                "type=" + type +
                ", fromId=" + fromId +
                '}';
    }
}
