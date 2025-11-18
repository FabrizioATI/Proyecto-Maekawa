package maekawa;

/**
 * Tipos de mensajes del algoritmo de Maekawa.
 */
public enum MessageType {
    REQUEST,  // Solicitud para entrar a la sección crítica
    REPLY,    // Permiso concedido
    RELEASE   // Salida de la sección crítica
}
