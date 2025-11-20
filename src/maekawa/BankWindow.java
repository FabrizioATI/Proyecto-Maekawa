package maekawa;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Esta clase representa la ventana principal del sistema bancario distribuido.
 *
 * Desde aquí el usuario puede:
 *  - Ver sus cuentas bancarias en cada banco.
 *  - Depositar, retirar o transferir dinero.
 *  - Cambiar entre bancos y recargar sus cuentas.
 *  - Ver qué banco es el líder actual del sistema (según el algoritmo de elección).
 *  - Simular la caída de un banco para observar cómo reaccionan los nodos.
 *
 * La ventana combina:
 *  - Una sección superior para elegir el banco activo y ver el líder.
 *  - Una lista central con las cuentas del cliente.
 *  - Un panel de operaciones donde se elige el tipo de transacción y datos necesarios.
 *  - Un área de log donde se muestran mensajes del sistema, incluyendo
 *    operaciones, mensajes de Maekawa y eventos de elección de líder.
 *
 * BankWindow actúa como el punto de interacción entre el usuario, los bancos
 * y los nodos Maekawa, permitiendo ejecutar operaciones mientras todo el
 * proceso de coordinación distribuida ocurre en segundo plano.
 */

public class BankWindow extends JFrame {

    private final Bank[] banks;
    private final UserInfo loggedUser;
    private JComboBox<String> cmbBancoActual;
    private JList<Account> lstCuentas;
    private DefaultListModel<Account> cuentasModel;

    private JComboBox<String> cmbOperacion;
    private JTextField txtMonto;
    private JTextField txtCuentaDestino;
    private JComboBox<String> cmbBancoDestino;

    private JLabel lblBancoDestino;
    private JLabel lblCuentaDestino;

    private JLabel lblLeader;
    private JTextArea txtLog;

    public BankWindow(Bank[] banks, UserInfo loggedUser) {
        this.banks = banks;
        this.loggedUser = loggedUser;
        setTitle("Sistema Bancario Distribuido - Usuario: " + loggedUser.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);

        initComponents();
        loadAccountsForSelectedBank();
        updateLeaderLabel();
        updateOperationFields();
    }

    private void initComponents() {
        // --- Panel superior: selección de banco actual y líder ---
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

        JButton btnFailBank = new JButton("Simular fallo banco actual");
        btnFailBank.addActionListener(e -> failCurrentBank());
        topPanel.add(btnFailBank);

        lblLeader = new JLabel("Líder actual: ");
        topPanel.add(lblLeader);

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
        cmbOperacion = new JComboBox<>(new String[] { "Depositar", "Retirar", "Transferir" });
        cmbOperacion.addActionListener(e -> updateOperationFields());
        row1.add(cmbOperacion);
        opPanel.add(row1);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Monto (S/):"));
        txtMonto = new JTextField(10);
        row2.add(txtMonto);
        opPanel.add(row2);

        JPanel row3 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        lblBancoDestino = new JLabel("Banco destino:");
        row3.add(lblBancoDestino);

        cmbBancoDestino = new JComboBox<>();
        for (Bank bank : banks) {
            cmbBancoDestino.addItem(bank.getId() + " - " + bank.getName());
        }
        row3.add(cmbBancoDestino);

        lblCuentaDestino = new JLabel("Cuenta destino:");
        row3.add(lblCuentaDestino);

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
        scrollLog.setBorder(BorderFactory.createTitledBorder("Log Maekawa / Operaciones / Elección"));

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

        String myClientName = loggedUser.getClientName();

        for (Account acc : bank.getAccounts()) {
            // Solo mostrar cuentas cuyo titular coincide con el cliente del usuario
            if (acc.getClientName().equalsIgnoreCase(myClientName)) {
                cuentasModel.addElement(acc);
            }
        }

        log("Cuentas recargadas para " + bank.getName() +
                " (mostrando solo cuentas de: " + myClientName + ")" +
                (bank.isAlive() ? "" : " (BANCO CAÍDO - solo lectura)"));
    }

    /**
     * Ejecuta la operación seleccionada (depositar, retirar, transferir).
     */
    private void executeOperation(ActionEvent e) {
        Bank currentBank = getSelectedBank();
        if (!currentBank.isAlive()) {
            JOptionPane.showMessageDialog(this,
                    "El banco actual está caído. No se pueden hacer operaciones.",
                    "Banco caído",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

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
            if (amount <= 0)
                throw new NumberFormatException();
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
                    destAccNum);
        }

        log(result);
        // refrescar la lista
        loadAccountsForSelectedBank();
    }

    private void updateLeaderLabel() {
        int leader = Bank.getCurrentLeaderId();
        if (leader == -1) {
            lblLeader.setText("Líder actual: (ninguno, todos caídos)");
        } else {
            lblLeader.setText("Líder actual: Banco " + leader);
        }
    }

    private void failCurrentBank() {
        Bank bank = getSelectedBank();
        if (!bank.isAlive()) {
            JOptionPane.showMessageDialog(this,
                    "Este banco ya está marcado como caído.",
                    "Info",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Seguro que quieres simular el fallo de " + bank.getName() + "?",
                "Confirmar fallo",
                JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            bank.fail();
            log("Simulado fallo en " + bank.getName());
            updateLeaderLabel();
            loadAccountsForSelectedBank();
        }
    }

    private void updateOperationFields() {
        String op = (String) cmbOperacion.getSelectedItem();
        boolean isTransfer = op.equals("Transferir");

        lblBancoDestino.setVisible(isTransfer);
        cmbBancoDestino.setVisible(isTransfer);

        lblCuentaDestino.setVisible(isTransfer);
        txtCuentaDestino.setVisible(isTransfer);
    }

    private void log(String msg) {
        txtLog.append(msg + "\n");
    }
}
