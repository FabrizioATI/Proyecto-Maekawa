package maekawa;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Carga la configuración de nodos (id, host, puerto) desde un archivo.
 */
public class NodeConfig {

    private final Map<Integer, NodeAddress> nodeMap = new HashMap<>();

    public NodeConfig(Path configPath) {
        load(configPath);
    }

    private void load(Path configPath) {
        if (!Files.exists(configPath)) {
            throw new RuntimeException("No existe archivo de configuración de nodos: " + configPath.toAbsolutePath());
        }

        try (BufferedReader br = Files.newBufferedReader(configPath)) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) continue;

                // Formato: id;host;port
                String[] parts = line.split(";");
                if (parts.length < 3) continue;

                int id = Integer.parseInt(parts[0]);
                String host = parts[1];
                int port = Integer.parseInt(parts[2]);

                nodeMap.put(id, new NodeAddress(id, host, port));
            }
        } catch (IOException e) {
            throw new RuntimeException("Error leyendo nodos.cfg", e);
        }
    }

    public NodeAddress getAddress(int nodeId) {
        NodeAddress addr = nodeMap.get(nodeId);
        if (addr == null) {
            throw new IllegalArgumentException("No se encontró configuración para nodo " + nodeId);
        }
        return addr;
    }
}
