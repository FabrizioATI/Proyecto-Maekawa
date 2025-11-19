package maekawa;

import java.util.List;
import java.util.Optional;

/**
 * Representa un banco (entidad) con su MaekawaNode
 * y su lista de cuentas. Incluye:
 * - Exclusión mutua distribuida usando Maekawa.
 * - Elección de líder simple: banco con ID más alto que esté vivo.
 * - Simulación de fallo del banco.
 * - Transferencias tipo "dos fases" coordinadas por el líder.
 */
public class Bank {

    private final int id;
    private final String name;
    private final MaekawaNode node;
    private final BankFileRepository repository;

    // Caché de cuentas en memoria
    private List<Account> accounts;

    // Estado de fallo
    private boolean alive = true;

    // Elección de líder (coordinador simple)
    private static Bank[] allBanks;
    private static int currentLeaderId = -1;

    public static void registerBanks(Bank[] banks) {
        allBanks = banks;
        recalculateLeader();
    }

    public static synchronized void recalculateLeader() {
        int leader = -1;
        if (allBanks != null) {
            for (Bank b : allBanks) {
                if (b.isAlive()) {
                    if (leader == -1 || b.getId() > leader) {
                        leader = b.getId();
                    }
                }
            }
        }
        currentLeaderId = leader;
        System.out.println("Nuevo líder electo: Banco " + currentLeaderId);
    }

    public static int getCurrentLeaderId() {
        return currentLeaderId;
    }

    public Bank(int id, String name, MaekawaNode node, BankFileRepository repository) {
        this.id = id;
        this.name = name;
        this.node = node;
        this.repository = repository;

        // Cargar cuentas desde archivo
        this.accounts = repository.loadAccounts(id);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public MaekawaNode getNode() {
        return node;
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    public boolean isAlive() {
        return alive;
    }

    public void fail() {
        this.alive = false;
        recalculateLeader();
    }

    public void recover() {
        this.alive = true;
        recalculateLeader();
    }

    /**
     * Recarga las cuentas desde archivo.
     */
    public void reloadAccounts() {
        this.accounts = repository.loadAccounts(id);
    }

    /**
     * Busca una cuenta por número.
     */
    public Optional<Account> findAccount(String accountNumber) {
        return accounts.stream()
                .filter(a -> a.getAccountNumber().equals(accountNumber))
                .findFirst();
    }

    /**
     * Guarda las cuentas en disco.
     */
    private void save() {
        repository.saveAccounts(id, accounts);
    }

    /**
     * Depósito local (en este banco).
     * Sección crítica protegida por Maekawa.
     */
    public synchronized String deposit(String accountNumber, double amount) {
        if (!alive) {
            return "El banco " + name + " está caído. No se puede procesar depósito.";
        }

        node.requestCS();
        try {
            reloadAccounts();
            Optional<Account> opt = findAccount(accountNumber);
            if (opt.isEmpty()) {
                return "Cuenta no encontrada en " + name;
            }
            Account acc = opt.get();
            acc.setBalance(acc.getBalance() + amount);
            save();
            String msg = "Depósito de S/ " + amount + " a cuenta " + accountNumber +
                    " en " + name + " (nuevo saldo: " + acc.getBalance() + ")";
            BankLogger.log(id, msg);
            return msg;
        } finally {
            node.releaseCS();
        }
    }

    /**
     * Retiro local (en este banco).
     * Sección crítica protegida por Maekawa.
     */
    public synchronized String withdraw(String accountNumber, double amount) {
        if (!alive) {
            return "El banco " + name + " está caído. No se puede procesar retiro.";
        }

        node.requestCS();
        try {
            reloadAccounts();
            Optional<Account> opt = findAccount(accountNumber);
            if (opt.isEmpty()) {
                return "Cuenta no encontrada en " + name;
            }
            Account acc = opt.get();
            if (acc.getBalance() < amount) {
                return "Fondos insuficientes en la cuenta " + accountNumber;
            }
            acc.setBalance(acc.getBalance() - amount);
            save();
            return "Retiro de S/ " + amount + " de " + accountNumber +
                    " en " + name + " OK. Nuevo saldo: S/ " + acc.getBalance();
        } finally {
            node.releaseCS();
        }
    }

    /**
     * Transferencia desde este banco hacia otra cuenta posiblemente en otro banco.
     *
     * Se modela una especie de "dos fases":
     * 1. Validaciones (fondos, existencia de cuenta destino).
     * 2. Ejecución (retiro + depósito).
     *
     * No es un 2PC completo, pero sirve para explicar
     * transacciones distribuidas en el informe.
     */
    public synchronized String transferTo(String sourceAccount,
            double amount,
            Bank destBank,
            String destAccount) {

        if (!alive) {
            return "El banco origen " + name + " está caído. No se puede iniciar la transferencia.";
        }
        if (!destBank.isAlive()) {
            return "El banco destino " + destBank.getName() + " está caído. No se puede completar la transferencia.";
        }

        StringBuilder log = new StringBuilder();
        int leader = getCurrentLeaderId();
        log.append("Transacción coordinada por líder Banco ").append(leader).append("\n");

        // Fase 1: Validaciones (sin modificar nada todavía)
        // Validación en banco origen
        reloadAccounts();
        Optional<Account> optSrc = findAccount(sourceAccount);
        if (optSrc.isEmpty()) {
            log.append("Cuenta origen no encontrada en ").append(name);
            return log.toString();
        }
        Account srcAcc = optSrc.get();
        if (srcAcc.getBalance() < amount) {
            log.append("Fondos insuficientes en la cuenta origen ").append(sourceAccount);
            return log.toString();
        }

        // Validación en banco destino (solo existencia)
        destBank.reloadAccounts();
        Optional<Account> optDest = destBank.findAccount(destAccount);
        if (optDest.isEmpty()) {
            log.append("Cuenta destino no encontrada en ").append(destBank.getName());
            return log.toString();
        }

        log.append("Fase de preparación OK (validaciones).\n");

        // Fase 2: Ejecución
        // 1. Retiro en origen (protegiendo con Maekawa)
        String withdrawResult = withdraw(sourceAccount, amount);
        log.append(withdrawResult).append("\n");
        if (withdrawResult.startsWith("Fondos insuficientes") ||
                withdrawResult.startsWith("Cuenta no encontrada") ||
                withdrawResult.startsWith("El banco")) {
            log.append("Transferencia abortada durante retiro.");
            return log.toString();
        }

        // 2. Depósito en destino
        String depositResult = destBank.deposit(destAccount, amount);
        log.append(depositResult).append("\n");

        log.append("Transferencia completada.\n");

        return log.toString();
    }
}
