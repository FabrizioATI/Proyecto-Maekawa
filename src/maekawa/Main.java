package maekawa;

import javax.swing.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

public class Main {

    public static void main(String[] args) {

        // --- Cargar configuración de nodos Maekawa desde nodos.cfg ---
        // Formato esperado de nodos.cfg:
        // 0;localhost;5000
        // 1;localhost;5001
        // 2;localhost;5002
        NodeConfig nodeConfig = new NodeConfig(Paths.get("nodos.cfg"));

        // --- Definición de quórums para cada banco/nodo ---
        int[][] quorums = new int[][]{
                {0, 1},   // banco / nodo 0
                {1, 2},   // banco / nodo 1
                {2, 0}    // banco / nodo 2
        };

        // --- Crear nodos Maekawa (con comunicación por red) ---
        MaekawaNode[] nodes = new MaekawaNode[3];
        for (int i = 0; i < 3; i++) {
            nodes[i] = new MaekawaNode(i, quorums[i], nodeConfig);
        }

        // --- Iniciar el servidor de cada nodo (ServerSocket escuchando) ---
        for (MaekawaNode node : nodes) {
            node.start();
        }

        // --- Carpeta de datos (CSV de bancos y usuarios) ---
        Path dataPath = Paths.get("datos");

        BankFileRepository bankRepo = new BankFileRepository(dataPath);
        UserRepository userRepo = new UserRepository(dataPath);

        // --- Crear bancos, cada uno con su nodo Maekawa correspondiente ---
        Bank[] banks = new Bank[3];
        banks[0] = new Bank(0, "Banco Andino", nodes[0], bankRepo);
        banks[1] = new Bank(1, "Banco Pacífico", nodes[1], bankRepo);
        banks[2] = new Bank(2, "Banco Sierra", nodes[2], bankRepo);

        Bank.registerBanks(banks);

        // --- Cargar usuarios desde CSV ---
        Map<String, UserInfo> users = userRepo.loadUsers();

        // --- Lanzar la ventana de Login y luego las ventanas de banco ---
        SwingUtilities.invokeLater(() -> {
            LoginWindow login = new LoginWindow(users, (loggedUser) -> {
                BankWindow window = new BankWindow(banks, loggedUser);
                window.setVisible(true);
            });
            login.setVisible(true);
        });
    }
}
