package maekawa;

import javax.swing.*;
import java.awt.*;
import java.util.Map;

/**
 * Ventana gráfica de inicio de sesión del sistema bancario.
 *
 * Esta pantalla permite que un usuario ingrese su nombre de usuario y contraseña.
 * Los datos se validan contra los usuarios cargados desde el archivo CSV.
 *
 * Si el inicio de sesión es exitoso:
 *  - Se cierra la ventana de login.
 *  - Se ejecuta un callback (onLoginSuccess) que abre la ventana principal del banco.
 *
 * Es una interfaz simple desarrollada con Swing.
 */
public class LoginWindow extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPassword;

    // Mapa de usuarios cargados desde los archivos CSV
    private final Map<String, UserInfo> users;

    // Acción que se ejecuta cuando el usuario inicia sesión exitosamente
    private final java.util.function.Consumer<UserInfo> onLoginSuccess;

    /**
     * Construye la ventana de inicio de sesión.
     *
     * @param users           Usuarios cargados desde CSV (clave = username)
     * @param onLoginSuccess  Acción que se ejecuta cuando el login es correcto
     */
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

    /**
     * Construye los componentes gráficos:
     * - Campos de texto para usuario y contraseña.
     * - Botón de ingreso.
     */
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
        panel.add(new JLabel()); // espacio visual
        panel.add(btnLogin);

        add(panel);
    }

    /**
     * Valida el usuario y la contraseña ingresados.
     *
     * - Si no existen o no coinciden, muestra un mensaje de error.
     * - Si son correctos, cierra la ventana y llama al callback
     *   que abrirá la interfaz del banco correspondiente.
     */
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

        // Login correcto → se cierra la ventana y se continúa al sistema
        dispose();
        onLoginSuccess.accept(info);
    }
}
