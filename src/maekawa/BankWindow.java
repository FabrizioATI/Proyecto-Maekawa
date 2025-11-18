package maekawa;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Ventana principal del sistema bancario distribuido.
 */
public class BankWindow extends JFrame {

    private final Bank[] banks;

    private JComboBox<String> cmbBancoActual;
    private JList<Account> lstCuentas;
    private DefaultListModel<Account> cuentasModel;

    private JComboBox<String> cmbOperacion;
    private JTextField txtMonto;
    private JTextField txtCuentaDestino;
    private JComboBox<String> cmbBancoDestino;

    private JTextArea txtLog;

    public BankWindow(Bank[] banks) {
        this.banks = banks;
        setTitle("Sistema Bancario Distribuido - Algoritmo Maekawa");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        initComponents();
        loadAccountsForSelectedBank();
    }

    private void initComponents() {
        // --- Panel superior: selección de banco actual ---
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Banco actual:"));

        cmbBancoActual = new JComboBox<>();
        for (Bank bank : banks) {
            cmbBancoActual.addItem(bank.getId() + " - " + bank.getName());
        }
        cmbBancoActual.addActionListener(e -> loadAccountsForSelectedBank());
        topPanel.add(cmbBancoActual);

        JButton btnReload = new JButton("Recargar cuentas");
        btnReload.addActionListener(e -> loadAccountsForSelectedBank());
        topPanel.add(btnReload);

        // --- Panel central: lista de cuentas ---
        cuentasModel = new DefaultListModel<>();
        lstCuentas = new JList<>(cuentasModel);
        JScrollPane scrollCuentas = new JScrollPane(lstCuentas);
        scrollCuentas.setBorder(BorderFactory.createTitledBorder("Cuentas del banco"));

        // --- Panel de operaciones ---
        JPanel opPanel = new JPanel();
        opPanel.setLayout(new BoxLayout(opPanel, BoxLayout.Y_AXIS));
        opPanel.setBorder(BorderFactory.createTitledBorder("Operaciones"));

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Operación:"));
        cmbOperacion = new JComboBox<>(new String[]{"Depositar", "Retirar", "Transferir"});
        row1.add(cmbOperacion);
        opPanel.add(row1);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Monto (S/):"));
        txtMonto = new JTextField(10);
        row2.add(txtMonto);
        opPanel.add(row2);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row3.add(new JLabel("Banco destino:"));
        cmbBancoDestino = new JComboBox<>();
        for (Bank bank : banks) {
            cmbBancoDestino.addItem(bank.getId() + " - " + bank.getName());
        }
        row3.add(cmbBancoDestino);

        row3.add(new JLabel("Cuenta destino:"));
        txtCuentaDestino = new JTextField(10);
        row3.add(txtCuentaDestino);

        opPanel.add(row3);

        JButton btnEjecutar = new JButton("Ejecutar operación");
        btnEjecutar.addActionListener(this::executeOperation);
        opPanel.add(btnEjecutar);

        // --- Panel de LOG ---
        txtLog = new JTextArea();
        txtLog.setEditable(false);
        JScrollPane scrollLog = new JScrollPane(txtLog);
        scrollLog.setBorder(BorderFactory.createTitledBorder("Log Maekawa / Operaciones"));

        // --- Layout principal ---
        JSplitPane centerSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, scrollCuentas, opPanel);
        centerSplit.setResizeWeight(0.5);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT, centerSplit, scrollLog);
        mainSplit.setResizeWeight(0.5);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(topPanel, BorderLayout.NORTH);
        getContentPane().add(mainSplit, BorderLayout.CENTER);
    }

    private Bank getSelectedBank() {
        int idx = cmbBancoActual.getSelectedIndex();
        return banks[idx];
    }

    private Bank getSelectedDestinationBank() {
        int idx = cmbBancoDestino.getSelectedIndex();
        return banks[idx];
    }

    /**
     * Carga las cuentas del banco seleccionado en la lista.
     */
    private void loadAccountsForSelectedBank() {
        Bank bank = getSelectedBank();
        bank.reloadAccounts();
        cuentasModel.clear();
        for (Account acc : bank.getAccounts()) {
            cuentasModel.addElement(acc);
        }
        log("Cuentas recargadas para " + bank.getName());
    }

    /**
     * Ejecuta la operación seleccionada (depositar, retirar, transferir).
     */
    private void executeOperation(ActionEvent e) {
        Bank currentBank = getSelectedBank();
        Account selectedAcc = lstCuentas.getSelectedValue();
        if (selectedAcc == null) {
            JOptionPane.showMessageDialog(this, "Selecciona una cuenta origen en la lista.",
                    "Advertencia", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String op = (String) cmbOperacion.getSelectedItem();
        String montoStr = txtMonto.getText().trim();
        if (montoStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa un monto.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(montoStr);
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Monto inválido.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String result;
        if ("Depositar".equals(op)) {
            result = currentBank.deposit(selectedAcc.getAccountNumber(), amount);
        } else if ("Retirar".equals(op)) {
            result = currentBank.withdraw(selectedAcc.getAccountNumber(), amount);
        } else { // Transferir
            Bank destBank = getSelectedDestinationBank();
            String destAccNum = txtCuentaDestino.getText().trim();
            if (destAccNum.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ingresa la cuenta destino.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            result = currentBank.transferTo(
                    selectedAcc.getAccountNumber(),
                    amount,
                    destBank,
                    destAccNum
            );
        }

        log(result);
        // refrescar la lista
        loadAccountsForSelectedBank();
    }

    private void log(String msg) {
        txtLog.append(msg + "\n");
    }
}
