package maekawa;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

public class LoginWindow extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPassword;

    // Usuarios leídos del CSV
    private final Map<String, UserInfo> users;

    // Callback que recibe el usuario logueado
    private final java.util.function.Consumer<UserInfo> onLoginSuccess;

    public LoginWindow(Map<String, UserInfo> users,
                       java.util.function.Consumer<UserInfo> onLoginSuccess) {
        this.users = users;
        this.onLoginSuccess = onLoginSuccess;

        setTitle("Iniciar sesión");
        setSize(350, 200);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        panel.add(new JLabel("Usuario:"));
        txtUser = new JTextField();
        panel.add(txtUser);

        panel.add(new JLabel("Contraseña:"));
        txtPassword = new JPasswordField();
        panel.add(txtPassword);

        JButton btnLogin = new JButton("Ingresar");
        btnLogin.addActionListener(e -> login());
        panel.add(new JLabel()); // espacio
        panel.add(btnLogin);

        add(panel);
    }

    private void login() {
        String user = txtUser.getText().trim();
        String pass = new String(txtPassword.getPassword());

        UserInfo info = users.get(user);
        if (info == null || !info.getPassword().equals(pass)) {
            JOptionPane.showMessageDialog(this,
                    "Usuario o contraseña incorrectos",
                    "Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Correcto → cerrar login y abrir el sistema
        dispose();
        onLoginSuccess.accept(info);
    }
}
