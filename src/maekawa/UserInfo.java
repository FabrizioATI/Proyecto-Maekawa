package maekawa;

/**
 * Esta clase guarda la información básica de un usuario del sistema.
 *
 * Contiene el nombre de usuario, su contraseña y el nombre del cliente
 * tal como aparece en los archivos CSV de cuentas. Sirve para relacionar
 * qué usuario del sistema corresponde a qué titular de cuenta.
 */
public class UserInfo {

    // Nombre de usuario con el que la persona inicia sesión
    private final String username;

    // Contraseña del usuario para autenticarse en el sistema
    private final String password;

    // Nombre real del titular de la cuenta (como aparece en el CSV)
    private final String clientName;

    /**
     * Crea un nuevo objeto con los datos del usuario.
     *
     * @param username Nombre de usuario
     * @param password Contraseña del usuario
     * @param clientName Nombre del cliente en el CSV de cuentas
     */
    public UserInfo(String username, String password, String clientName) {
        this.username = username;
        this.password = password;
        this.clientName = clientName;
    }

    /**
     * Devuelve el nombre de usuario.
     */
    public String getUsername() {
        return username;
    }

    /**
     * Devuelve la contraseña del usuario.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Devuelve el nombre del titular de la cuenta.
     */
    public String getClientName() {
        return clientName;
    }
}
