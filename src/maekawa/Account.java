package maekawa;

/**
 * Esta clase representa una cuenta bancaria básica.
 * 
 * Contiene el número de cuenta, el nombre del cliente
 * y el saldo disponible. Permite consultar estos datos
 * y actualizar el saldo cuando sea necesario.
 */
public class Account {

    // Número que identifica la cuenta bancaria
    private String accountNumber;
    // Nombre del cliente dueño de la cuenta
    private String clientName;
    // Dinero disponible en la cuenta
    private double balance;

    /**
     * Constructor que crea una nueva cuenta bancaria.
     *
     * @param accountNumber Número de la cuenta
     * @param clientName    Nombre del cliente
     * @param balance       Saldo inicial de la cuenta
     */
    public Account(String accountNumber, String clientName, double balance) {
        this.accountNumber = accountNumber;
        this.clientName = clientName;
        this.balance = balance;
    }

    /**
     * Devuelve el número de cuenta.
     */
    public String getAccountNumber() {
        return accountNumber;
    }

    /**
     * Devuelve el nombre del cliente.
     */
    public String getClientName() {
        return clientName;
    }

    /**
     * Devuelve el saldo actual de la cuenta.
     */
    public double getBalance() {
        return balance;
    }

    /**
     * Permite actualizar el saldo de la cuenta.
     *
     * @param balance Nuevo monto de dinero disponible.
     */
    public void setBalance(double balance) {
        this.balance = balance;
    }

    /**
     * Devuelve una representación simple de la cuenta,
     * mostrando el número de cuenta, el nombre del cliente
     * y el saldo formateado.
     */
    @Override
    public String toString() {
        return accountNumber + " - " + clientName + " (S/ " + String.format("%.2f", balance) + ")";
    }
}
