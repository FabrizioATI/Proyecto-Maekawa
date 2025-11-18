package maekawa;

import java.util.*;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Implementación simplificada del algoritmo de Maekawa.
 *
 * Cada nodo:
 *  - Tiene un conjunto de nodos "quórum" (participants) con los que se coordina.
 *  - Usa REQUEST / REPLY / RELEASE para asegurar exclusión mutua.
 *
 * Esta implementación es una SIMULACIÓN de red:
 *  - No usa sockets. En lugar de eso, hay un registro estático de nodos
 *    y se pasan mensajes entre colas en memoria.
 *  - Lógicamente es el mismo algoritmo distribuido.
 */
public class MaekawaNode {

    // --- Registro estático de todos los nodos (simula la red) ---
    private static final Map<Integer, MaekawaNode> nodesRegistry = new HashMap<>();

    public static synchronized void registerNode(MaekawaNode node) {
        nodesRegistry.put(node.getId(), node);
    }

    public static synchronized MaekawaNode getNode(int id) {
        return nodesRegistry.get(id);
    }

    // --- Atributos de un nodo ---

    private final int id;
    private final int[] quorum;  // ids de los nodos del quórum
    private final BlockingQueue<Message> inbox = new LinkedBlockingQueue<>();

    // Estado de Maekawa
    private boolean voted = false;         // si ya votó (dio permiso) a alguien
    private Integer lockedFor = null;      // a qué nodo le dio el permiso
    private final Queue<Integer> requestQueue = new ArrayDeque<>();

    // Para el nodo solicitante
    private int repliesReceived = 0;
    private int quorumSize;
    private boolean requestingCS = false;

    // Hilo que procesa mensajes
    private Thread messageLoopThread;

    public MaekawaNode(int id, int[] quorum) {
        this.id = id;
        this.quorum = quorum;
        this.quorumSize = quorum.length;
    }

    public int getId() {
        return id;
    }

    public BlockingQueue<Message> getInbox() {
        return inbox;
    }

    /**
     * Arranca el hilo que estará escuchando mensajes.
     */
    public void start() {
        messageLoopThread = new Thread(this::messageLoop, "Node-" + id + "-Loop");
        messageLoopThread.start();
    }

    /**
     * Simulación de enviar un mensaje a otro nodo:
     * Se agrega a la cola inbox del destinatario.
     */
    private void send(int destId, Message message) {
        MaekawaNode dest = getNode(destId);
        if (dest == null) {
            System.err.println("Nodo " + destId + " no registrado, no se puede enviar: " + message);
            return;
        }
        try {
            dest.getInbox().put(message);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * Bucle principal de recepción y manejo de mensajes.
     */
    private void messageLoop() {
        while (true) {
            try {
                Message msg = inbox.take();
                handleMessage(msg);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.out.println("Node " + id + " message loop interrupted, stopping.");
                break;
            }
        }
    }

    /**
     * Lógica de manejo de mensajes según el algoritmo de Maekawa.
     */
    private synchronized void handleMessage(Message message) {
        int from = message.getFromId();
        switch (message.getType()) {
            case REQUEST:
                // Regla: si no he votado, envío REPLY; si ya voté, encolo la solicitud
                if (!voted) {
                    voted = true;
                    lockedFor = from;
                    send(from, new Message(MessageType.REPLY, id));
                    System.out.println("Node " + id + " da REPLY a " + from);
                } else {
                    // ya voté: encolo la solicitud
                    requestQueue.add(from);
                    System.out.println("Node " + id + " ENCOLA request de " + from);
                }
                break;

            case REPLY:
                // Respuesta a mi solicitud de CS
                repliesReceived++;
                System.out.println("Node " + id + " recibe REPLY de " + from +
                        " (repliesReceived=" + repliesReceived + ")");
                // Notificamos a quien esté esperando en requestCS()
                notifyAll();
                break;

            case RELEASE:
                // Quien tenía el permiso está liberando la sección crítica
                if (!requestQueue.isEmpty()) {
                    // Paso el voto al siguiente de la cola
                    int next = requestQueue.poll();
                    lockedFor = next;
                    send(next, new Message(MessageType.REPLY, id));
                    System.out.println("Node " + id + " pasa el voto a " + next);
                    // Sigo con voted = true
                } else {
                    // Nadie más está pidiendo, libero mi voto
                    voted = false;
                    lockedFor = null;
                    System.out.println("Node " + id + " libera su voto (nadie en cola)");
                }
                break;
        }
    }

    /**
     * Método para solicitar entrar a la sección crítica.
     * Bloquea hasta obtener todos los REPLY necesarios.
     */
    public void requestCS() {
        synchronized (this) {
            requestingCS = true;
            repliesReceived = 0;
        }

        System.out.println("Node " + id + " solicita entrar a la sección crítica");

        // Enviar REQUEST a todos en el quórum
        for (int q : quorum) {
            send(q, new Message(MessageType.REQUEST, id));
        }

        // Esperar hasta recibir replies de todo el quórum
        synchronized (this) {
            while (repliesReceived < quorumSize) {
                try {
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    System.out.println("Node " + id + " interrumpido mientras esperaba REPLY");
                    return;
                }
            }
            System.out.println("Node " + id + " entra a la SECCIÓN CRÍTICA");
        }
    }

    /**
     * Método para liberar la sección crítica.
     */
    public void releaseCS() {
        System.out.println("Node " + id + " sale de la SECCIÓN CRÍTICA");

        // Enviar RELEASE a todos en el quórum
        for (int q : quorum) {
            send(q, new Message(MessageType.RELEASE, id));
        }

        synchronized (this) {
            requestingCS = false;
        }
    }
}
