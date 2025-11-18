package maekawa;

import javax.swing.*;
import java.nio.file.Path;

/**
 * Punto de entrada del sistema bancario distribuido.
 */
public class Main {

    public static void main(String[] args) {

        // --- Definir quórums para 3 bancos ---
        // Aseguramos que estos quórums se intersectan pairwise.
        int[][] quorums = new int[][]{
                {0, 1},   // quórum del banco 0
                {1, 2},   // quórum del banco 1
                {2, 0}    // quórum del banco 2
        };

        // Crear nodos Maekawa
        MaekawaNode[] nodes = new MaekawaNode[3];
        for (int i = 0; i < 3; i++) {
            nodes[i] = new MaekawaNode(i, quorums[i]);
            MaekawaNode.registerNode(nodes[i]);
        }
        for (MaekawaNode node : nodes) {
            node.start();
        }

        // Repositorio de archivos (carpeta raíz del proyecto)
        Path basePath = Path.of("./"); // puedes cambiar a "./data" si quieres otra carpeta
        BankFileRepository repo = new BankFileRepository(basePath);

        // Crear bancos
        Bank[] banks = new Bank[3];
        banks[0] = new Bank(0, "Banco Andino", nodes[0], repo);
        banks[1] = new Bank(1, "Banco Pacífico", nodes[1], repo);
        banks[2] = new Bank(2, "Banco Sierra", nodes[2], repo);

        // Levantar la UI
        SwingUtilities.invokeLater(() -> {
            BankWindow window = new BankWindow(banks);
            window.setVisible(true);
        });
    }
}
