package maekawa;

import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Maneja lectura/escritura de cuentas en archivos CSV.
 *
 * Formato por línea:
 * numeroCuenta;nombreCliente;saldo
 */
public class BankFileRepository {

    private final Path basePath;

    public BankFileRepository(Path basePath) {
        this.basePath = basePath;
        try {
            Files.createDirectories(this.basePath);   // crea ./datos si no existe
        } catch (IOException e) {
            e.printStackTrace();
        }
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
                if (line.trim().isEmpty())
                    continue;
                String[] parts = line.split(";");
                if (parts.length != 3)
                    continue;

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
     * Crea datos de ejemplo cumpliendo los requisitos:
     * - Cada banco tiene al menos 3 clientes.
     * - Cada cliente tiene al menos 3 cuentas (en todo el sistema).
     * - Hay clientes exclusivos de un banco, de dos bancos y de tres bancos.
     */
    private void createSampleData(int bankId, Path path) {
        List<String> lines = new ArrayList<>();

        switch (bankId) {
            case 0:
                // BANCO 0 - Clientes: Juan, Maria, Carlos, Ana

                // Juan Perez -> SOLO banco 0 (3 cuentas)
                lines.add("0001;Juan Perez;2500.00");
                lines.add("0005;Juan Perez;1500.00");
                lines.add("0006;Juan Perez;3200.00");

                // Maria Lopez -> banco 0 y 1 (al menos 3 en total)
                lines.add("0002;Maria Lopez;1200.00");
                lines.add("0007;Maria Lopez;900.00");

                // Carlos Garcia -> banco 0,1,2 (cliente en 3 bancos)
                lines.add("0003;Carlos Garcia;8900.00");

                // Ana Torres -> SOLO banco 0 (3 cuentas)
                lines.add("0004;Ana Torres;1500.00");
                lines.add("0008;Ana Torres;800.00");
                lines.add("0009;Ana Torres;600.00");
                break;

            case 1:
                // BANCO 1 - Clientes: Luis, Maria, Carlos, Pedro

                // Luis Ramos -> SOLO banco 1 (3 cuentas)
                lines.add("1001;Luis Ramos;3200.00");
                lines.add("1005;Luis Ramos;2100.00");
                lines.add("1006;Luis Ramos;500.00");

                // Maria Lopez -> completa sus 3 cuentas (2 en banco 0, 1 aquí)
                lines.add("1002;Maria Lopez;900.00");

                // Carlos Garcia -> segunda cuenta en banco 1
                lines.add("1003;Carlos Garcia;500.00");

                // Pedro Diaz -> SOLO banco 1 (3 cuentas)
                lines.add("1004;Pedro Diaz;2100.00");
                lines.add("1007;Pedro Diaz;500.00");
                lines.add("1008;Pedro Diaz;300.00");
                break;

            case 2:
                // BANCO 2 - Clientes: Sofia, Carlos, Mario

                // Sofia Ruiz -> SOLO banco 2 (3 cuentas)
                lines.add("2001;Sofia Ruiz;4000.00");
                lines.add("2005;Sofia Ruiz;1000.00");
                lines.add("2006;Sofia Ruiz;700.00");

                // Carlos Garcia -> tercera y cuarta cuenta en banco 2
                lines.add("2002;Carlos Garcia;1000.00");
                lines.add("2009;Carlos Garcia;3000.00");

                // Mario Vega -> SOLO banco 2 (3 cuentas)
                lines.add("2003;Mario Vega;600.00");
                lines.add("2007;Mario Vega;400.00");
                lines.add("2008;Mario Vega;200.00");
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
