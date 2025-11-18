package maekawa;

/**
 * Representa una cuenta bancaria simple.
 */
public class Account {

    private String accountNumber;
    private String clientName;
    private double balance;

    public Account(String accountNumber, String clientName, double balance) {
        this.accountNumber = accountNumber;
        this.clientName = clientName;
        this.balance = balance;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getClientName() {
        return clientName;
    }

    public double getBalance() {
        return balance;
    }

    public void setBalance(double balance) {
        this.balance = balance;
    }

    @Override
    public String toString() {
        return accountNumber + " - " + clientName + " (S/ " + String.format("%.2f", balance) + ")";
    }
}
