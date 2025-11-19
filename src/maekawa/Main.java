package maekawa;

import javax.swing.*;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;

public class Main {

    public static void main(String[] args) {

        // --- Crear nodos Maekawa para 3 bancos ---
        int[][] quorums = new int[][]{
                {0, 1},   // banco 0
                {1, 2},   // banco 1
                {2, 0}    // banco 2
        };

        MaekawaNode[] nodes = new MaekawaNode[3];
        for (int i = 0; i < 3; i++) {
            nodes[i] = new MaekawaNode(i, quorums[i]);
            MaekawaNode.registerNode(nodes[i]);
        }
        for (MaekawaNode node : nodes) {
            node.start();
        }

        Path dataPath = Paths.get("datos");

        BankFileRepository bankRepo = new BankFileRepository(dataPath);
        UserRepository userRepo = new UserRepository(dataPath);

        Bank[] banks = new Bank[3];
        banks[0] = new Bank(0, "Banco Andino", nodes[0], bankRepo);
        banks[1] = new Bank(1, "Banco Pacífico", nodes[1], bankRepo);
        banks[2] = new Bank(2, "Banco Sierra", nodes[2], bankRepo);

        Bank.registerBanks(banks);

        Map<String, UserInfo> users = userRepo.loadUsers();

        SwingUtilities.invokeLater(() -> {
            LoginWindow login = new LoginWindow(users, (loggedUser) -> {
                BankWindow window = new BankWindow(banks, loggedUser);
                window.setVisible(true);
            });
            login.setVisible(true);
        });
    }
}
