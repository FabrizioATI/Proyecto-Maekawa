package maekawa;

import java.util.List;
import java.util.Optional;

/**
 * Representa un banco (entidad) con su MaekawaNode
 * y su lista de cuentas.
 */
public class Bank {

    private final int id;
    private final String name;
    private final MaekawaNode node;
    private final BankFileRepository repository;

    // Caché de cuentas en memoria
    private List<Account> accounts;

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
     */
    public synchronized String deposit(String accountNumber, double amount) {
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
            return "Depósito de S/ " + amount + " a " + accountNumber +
                    " en " + name + " OK. Nuevo saldo: S/ " + acc.getBalance();
        } finally {
            node.releaseCS();
        }
    }

    /**
     * Retiro local (en este banco).
     */
    public synchronized String withdraw(String accountNumber, double amount) {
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
     */
    public synchronized String transferTo(String sourceAccount,
                                          double amount,
                                          Bank destBank,
                                          String destAccount) {

        // Para simplificar: primero bloqueamos "este" banco,
        // luego el banco destino. En un sistema real habría
        // que tener más cuidado de evitar deadlocks.

        StringBuilder log = new StringBuilder();

        // 1. Retirar en este banco
        node.requestCS();
        try {
            reloadAccounts();
            Optional<Account> opt = findAccount(sourceAccount);
            if (opt.isEmpty()) {
                return "Cuenta origen no encontrada en " + name;
            }
            Account acc = opt.get();
            if (acc.getBalance() < amount) {
                return "Fondos insuficientes en la cuenta origen";
            }
            acc.setBalance(acc.getBalance() - amount);
            save();
            log.append("Retiro S/ ").append(amount)
                    .append(" de ").append(sourceAccount)
                    .append(" en ").append(name).append(" OK.\n");
        } finally {
            node.releaseCS();
        }

        // 2. Depositar en banco destino
        String depositResult = destBank.deposit(destAccount, amount);
        log.append(depositResult);

        return log.toString();
    }
}
