package maekawa;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Esta clase se encarga de leer y almacenar la configuración de los nodos
 * que participan en el sistema distribuido.
 *
 * El archivo de configuración contiene líneas con el formato:
 *     id;host;puerto
 *
 * Cada línea representa un nodo y la clase convierte esa información
 * en objetos NodeAddress, que luego pueden consultarse por su ID.
 */
public class NodeConfig {

    // Mapa que guarda los nodos usando su ID como clave
    private final Map<Integer, NodeAddress> nodeMap = new HashMap<>();

    /**
     * Constructor que recibe la ruta del archivo de configuración
     * y carga su contenido.
     *
     * @param configPath Ruta del archivo nodos.cfg
     */
    public NodeConfig(Path configPath) {
        load(configPath);
    }

    /**
     * Lee el archivo de configuración y crea los objetos NodeAddress.
     *
     * - Ignora líneas vacías y comentarios (líneas que comienzan con #).
     * - Cada línea válida tiene el formato "id;host;port".
     * - Si la línea no tiene las tres partes necesarias, simplemente se descarta.
     *
     * @param configPath Ruta del archivo nodos.cfg
     */
    private void load(Path configPath) {
        if (!Files.exists(configPath)) {
            throw new RuntimeException("No existe archivo de configuración de nodos: " + configPath.toAbsolutePath());
        }

        try (BufferedReader br = Files.newBufferedReader(configPath)) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                
                // Saltar líneas vacías o comentarios
                if (line.isEmpty() || line.startsWith("#")) continue;

                // Se espera el formato: id;host;port
                String[] parts = line.split(";");
                if (parts.length < 3) continue;

                int id = Integer.parseInt(parts[0]);
                String host = parts[1];
                int port = Integer.parseInt(parts[2]);

                // Guardar los datos del nodo en el mapa
                nodeMap.put(id, new NodeAddress(id, host, port));
            }
        } catch (IOException e) {
            throw new RuntimeException("Error leyendo nodos.cfg", e);
        }
    }

    /**
     * Devuelve la información (host y puerto) de un nodo según su ID.
     *
     * @param nodeId ID del nodo buscado
     * @return Objeto NodeAddress con los datos del nodo
     * @throws IllegalArgumentException si el ID no existe en el archivo
     */
    public NodeAddress getAddress(int nodeId) {
        NodeAddress addr = nodeMap.get(nodeId);
        if (addr == null) {
            throw new IllegalArgumentException("No se encontró configuración para nodo " + nodeId);
        }
        return addr;
    }
}
