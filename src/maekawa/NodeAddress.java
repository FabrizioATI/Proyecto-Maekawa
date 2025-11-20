package maekawa;

/**
 * Esta clase representa la dirección de un nodo en el sistema Maekawa.
 *
 * Guarda tres datos principales:
 * - El ID del nodo.
 * - El nombre o IP del host donde se ejecuta.
 * - El puerto por el que se comunica.
 *
 * Se usa para saber a qué máquina y puerto conectarse
 * cuando queremos enviar mensajes a un nodo específico.
 */
public class NodeAddress {

    // Identificador numérico del nodo
    private final int id;

    // Nombre del host o dirección IP donde está el nodo
    private final String host;

    // Puerto de comunicación del nodo
    private final int port;

    /**
     * Crea una nueva dirección de nodo con su ID, host y puerto.
     *
     * @param id   Identificador del nodo
     * @param host Nombre del host o IP del nodo
     * @param port Puerto donde escucha el nodo
     */
    public NodeAddress(int id, String host, int port) {
        this.id = id;
        this.host = host;
        this.port = port;
    }

    /**
     * Devuelve el ID del nodo.
     */
    public int getId() {
        return id;
    }

    /**
     * Devuelve el nombre del host o IP del nodo.
     */
    public String getHost() {
        return host;
    }

    /**
     * Devuelve el puerto donde se comunica el nodo.
     */
    public int getPort() {
        return port;
    }
}
