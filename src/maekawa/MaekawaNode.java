package maekawa;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Implementación de Maekawa con comunicación por red (sockets).
 *
 * Cada nodo:
 *  - Tiene un id (0,1,2,...)
 *  - Un quórum de nodos (ids)
 *  - Una dirección host:puerto, obtenida desde NodeConfig
 *
 * Esta versión:
 *  - Ya NO usa nodesRegistry estático ni colas en memoria.
 *  - Envía los mensajes con sockets TCP.
 *  - Recibe los mensajes en un ServerSocket y llama a handleMessage().
 */
public class MaekawaNode {

    private final int id;
    private final int[] quorum;
    private final int quorumSize;

    private final NodeConfig config;
    private final NodeAddress myAddress;

    // Estado Maekawa
    private boolean voted = false;
    private Integer lockedFor = null;
    private final Queue<Integer> requestQueue = new ArrayDeque<>();

    private int repliesReceived = 0;
    private boolean requestingCS = false;

    // Hilo servidor para escuchar mensajes Maekawa
    private Thread serverThread;

    public MaekawaNode(int id, int[] quorum, NodeConfig config) {
        this.id = id;
        this.quorum = quorum;
        this.quorumSize = quorum.length;
        this.config = config;
        this.myAddress = config.getAddress(id);
    }

    public int getId() {
        return id;
    }

    /**
     * Inicia el hilo que escuchará conexiones entrantes por sockets.
     */
    public void start() {
        serverThread = new Thread(this::networkLoop, "MaekawaNode-" + id + "-Server");
        serverThread.start();
    }

    /**
     * Bucle del servidor: acepta conexiones y procesa mensajes.
     */
    private void networkLoop() {
        try (ServerSocket server = new ServerSocket(myAddress.getPort())) {
            BankLogger.log(id, "Nodo Maekawa escuchando en puerto " + myAddress.getPort());
            while (true) {
                Socket client = server.accept();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(client.getInputStream()))) {
                    String line = br.readLine();
                    if (line != null) {
                        Message msg = deserialize(line);
                        handleMessage(msg);
                    }
                } catch (IOException e) {
                    BankLogger.log(id, "Error leyendo mensaje: " + e.getMessage());
                } finally {
                    try {
                        client.close();
                    } catch (IOException ignored) {}
                }
            }
        } catch (IOException e) {
            BankLogger.log(id, "Error en server Maekawa: " + e.getMessage());
        }
    }

    /**
     * Envía un mensaje a otro nodo usando sockets.
     */
    private void send(int destId, Message message) {
        NodeAddress addr = config.getAddress(destId);
        String payload = serialize(message);

        try (Socket s = new Socket(addr.getHost(), addr.getPort());
             PrintWriter pw = new PrintWriter(s.getOutputStream(), true)) {
            pw.println(payload);
        } catch (IOException e) {
            BankLogger.log(id, "Error enviando a nodo " + destId + ": " + e.getMessage());
        }
    }

    /**
     * Serializa un mensaje a una sola línea de texto.
     * Formato simple: TYPE;fromId
     */
    private String serialize(Message msg) {
        return msg.getType().name() + ";" + msg.getFromId();
    }

    /**
     * Deserializa una línea de texto a Message.
     */
    private Message deserialize(String line) {
        String[] parts = line.split(";");
        if (parts.length < 2) {
            throw new IllegalArgumentException("Mensaje inválido: " + line);
        }
        MessageType type = MessageType.valueOf(parts[0]);
        int fromId = Integer.parseInt(parts[1]);
        return new Message(type, fromId);
    }

    /**
     * Manejo de mensajes Maekawa (igual que en tu versión en memoria).
     */
    private synchronized void handleMessage(Message message) {
        int from = message.getFromId();
        switch (message.getType()) {
            case REQUEST:
                if (!voted) {
                    voted = true;
                    lockedFor = from;
                    send(from, new Message(MessageType.REPLY, id));
                    BankLogger.log(id, "Node " + id + " da REPLY a " + from);
                } else {
                    requestQueue.add(from);
                    BankLogger.log(id, "Node " + id + " ENCOLA request de " + from);
                }
                break;

            case REPLY:
                repliesReceived++;
                BankLogger.log(id, "Node " + id + " recibe REPLY de " + from +
                        " (repliesReceived=" + repliesReceived + ")");
                notifyAll();
                break;

            case RELEASE:
                if (!requestQueue.isEmpty()) {
                    int next = requestQueue.poll();
                    lockedFor = next;
                    send(next, new Message(MessageType.REPLY, id));
                    BankLogger.log(id, "Node " + id + " pasa el voto a " + next);
                } else {
                    voted = false;
                    lockedFor = null;
                    BankLogger.log(id, "Node " + id + " libera su voto (nadie en cola)");
                }
                break;
        }
    }

    /**
     * Solicita entrar a la sección crítica.
     */
    public void requestCS() {
        synchronized (this) {
            requestingCS = true;
            repliesReceived = 0;
        }

        BankLogger.log(id, "Node " + id + " solicita entrar a la sección crítica");

        // Enviar REQUEST a todos en el quórum
        for (int q : quorum) {
            send(q, new Message(MessageType.REQUEST, id));
        }

        synchronized (this) {
            while (repliesReceived < quorumSize) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    BankLogger.log(id, "Node " + id + " interrumpido mientras esperaba REPLY");
                    return;
                }
            }
            BankLogger.log(id, "Node " + id + " entra a la SECCIÓN CRÍTICA");
        }
    }

    /**
     * Libera la sección crítica.
     */
    public void releaseCS() {
        BankLogger.log(id, "Node " + id + " sale de la SECCIÓN CRÍTICA");

        for (int q : quorum) {
            send(q, new Message(MessageType.RELEASE, id));
        }

        synchronized (this) {
            requestingCS = false;
        }
    }
}
