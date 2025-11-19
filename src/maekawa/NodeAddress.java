package maekawa;

/**
 * Representa la dirección (host, puerto) de un nodo Maekawa.
 */
public class NodeAddress {
    private final int id;
    private final String host;
    private final int port;

    public NodeAddress(int id, String host, int port) {
        this.id = id;
        this.host = host;
        this.port = port;
    }

    public int getId() {
        return id;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }
}
