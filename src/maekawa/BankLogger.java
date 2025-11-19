package maekawa;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Logger simple para guardar logs por banco/nodo.
 *
 * Crea archivos:
 *   logs/bank_0_log.txt
 *   logs/bank_1_log.txt
 *   logs/bank_2_log.txt
 */
public class BankLogger {

    private static final Path LOG_DIR = Paths.get("logs");
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    /**
     * Guarda un mensaje en el log del banco indicado.
     * Además, lo imprime en consola para depuración.
     *
     * @param bankId id del banco / nodo (0,1,2)
     * @param message mensaje a registrar
     */
    public static synchronized void log(int bankId, String message) {
        try {
            Files.createDirectories(LOG_DIR);
            Path logFile = LOG_DIR.resolve("bank_" + bankId + "_log.txt");

            String time = LocalDateTime.now().format(FMT);
            String line = "[" + time + "] " + message + System.lineSeparator();

            Files.writeString(
                    logFile,
                    line,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );

            // También mostrar en consola (opcional)
            System.out.println("Banco " + bankId + " -> " + message);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
