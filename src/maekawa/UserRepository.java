package maekawa;

import java.io.*;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Maneja el archivo CSV de usuarios del sistema.
 *
 * Formato por línea:
 * usuario;password;nombreCliente
 *
 * nombreCliente debe coincidir con el campo clientName de las cuentas
 * en bank_X_accounts.csv (por ejemplo: "Carlos Garcia").
 */
public class UserRepository {

    private final Path basePath;

    public UserRepository(Path basePath) {
        this.basePath = basePath;
        try {
            Files.createDirectories(this.basePath);   // crea ./datos si no existe
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private Path getUsersFilePath() {
        return basePath.resolve("usuarios.csv");      // ./datos/usuarios.csv
    }

    /**
     * Carga los usuarios desde usuarios.csv.
     * Si no existe, lo crea con datos de ejemplo.
     *
     * Retorna un Map<usuario, UserInfo>.
     */
    public Map<String, UserInfo> loadUsers() {
        Path path = getUsersFilePath();
        Map<String, UserInfo> users = new HashMap<>();

        if (!Files.exists(path)) {
            createSampleUsers(path);
        }

        try (BufferedReader br = Files.newBufferedReader(path)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty())
                    continue;
                String[] parts = line.split(";");
                if (parts.length < 3)
                    continue;

                String username = parts[0];
                String password = parts[1];
                String clientName = parts[2];

                users.put(username, new UserInfo(username, password, clientName));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return users;
    }

    /**
     * Crea usuarios de ejemplo en usuarios.csv
     * usuario;password;nombreCliente
     */
    private void createSampleUsers(Path path) {
        try {
            Files.createDirectories(basePath);
            try (BufferedWriter bw = Files.newBufferedWriter(path)) {
                bw.write("juan;1234;Juan Perez");
                bw.newLine();
                bw.write("maria;1234;Maria Lopez");
                bw.newLine();
                bw.write("carlos;1234;Carlos Garcia");
                bw.newLine();
                bw.write("ana;1234;Ana Torres");
                bw.newLine();
                bw.write("luis;1234;Luis Ramos");
                bw.newLine();
                bw.write("pedro;1234;Pedro Diaz");
                bw.newLine();
                bw.write("sofia;1234;Sofia Ruiz");
                bw.newLine();
                bw.write("mario;1234;Mario Vega");
                bw.newLine();
                bw.write("admin;admin;Administrador");
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
