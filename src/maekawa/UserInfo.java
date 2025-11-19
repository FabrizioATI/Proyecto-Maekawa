package maekawa;

public class UserInfo {
    private final String username;
    private final String password;
    private final String clientName; // nombre del titular en los CSV de cuentas

    public UserInfo(String username, String password, String clientName) {
        this.username = username;
        this.password = password;
        this.clientName = clientName;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public String getClientName() {
        return clientName;
    }
}
