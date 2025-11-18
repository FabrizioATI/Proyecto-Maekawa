package maekawa;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Maneja lectura/escritura de cuentas en archivos CSV.
 *
 * Formato por línea:
 *   numeroCuenta;nombreCliente;saldo
 */
public class BankFileRepository {

    private final Path basePath;

    public BankFileRepository(Path basePath) {
        this.basePath = basePath;
    }

    private Path getBankFilePath(int bankId) {
        return basePath.resolve("bank_" + bankId + "_accounts.csv");
    }

    /**
     * Carga las cuentas de un banco desde su archivo CSV.
     * Si el archivo no existe, lo crea con datos de ejemplo.
     */
    public List<Account> loadAccounts(int bankId) {
        Path path = getBankFilePath(bankId);
        List<Account> accounts = new ArrayList<>();

        if (!Files.exists(path)) {
            System.out.println("No existe archivo " + path + ", creando datos de ejemplo...");
            createSampleData(bankId, path);
        }

        try (BufferedReader br = Files.newBufferedReader(path)) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(";");
                if (parts.length != 3) continue;

                String accNum = parts[0];
                String client = parts[1];
                double balance = Double.parseDouble(parts[2]);

                accounts.add(new Account(accNum, client, balance));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return accounts;
    }

    /**
     * Guarda la lista de cuentas del banco en su archivo CSV.
     */
    public void saveAccounts(int bankId, List<Account> accounts) {
        Path path = getBankFilePath(bankId);

        try (BufferedWriter bw = Files.newBufferedWriter(path)) {
            for (Account acc : accounts) {
                String line = acc.getAccountNumber() + ";" +
                        acc.getClientName() + ";" +
                        acc.getBalance();
                bw.write(line);
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Crea datos de ejemplo cumpliendo (más o menos) los requisitos:
     * - 3 bancos
     * - Clientes compartidos y exclusivos
     */
    private void createSampleData(int bankId, Path path) {
        List<String> lines = new ArrayList<>();

        switch (bankId) {
            case 0:
                // Banco 0
                lines.add("0001;Juan Perez;2500.00");   // solo banco 0
                lines.add("0002;Maria Lopez;1200.00");  // banco 0 y 1
                lines.add("0003;Carlos Garcia;8900.00");// banco 0,1,2
                lines.add("0004;Ana Torres;1500.00");   // otro
                break;
            case 1:
                // Banco 1
                lines.add("1001;Luis Ramos;3200.00");   // solo banco 1
                lines.add("1002;Maria Lopez;900.00");   // banco 0 y 1
                lines.add("1003;Carlos Garcia;500.00"); // banco 0,1,2
                lines.add("1004;Pedro Diaz;2100.00");
                break;
            case 2:
                // Banco 2
                lines.add("2001;Sofia Ruiz;4000.00");   // solo banco 2
                lines.add("2002;Carlos Garcia;1000.00");// banco 0,1,2
                lines.add("2003;Mario Vega;600.00");
                lines.add("2004;Lucia Mendez;750.00");
                break;
        }

        try {
            Files.createDirectories(basePath);
            Files.write(path, lines);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
