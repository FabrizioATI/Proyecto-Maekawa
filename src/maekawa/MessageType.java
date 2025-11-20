package maekawa;

/**
 * Esta enumeración define los tipos de mensajes que se envían
 * entre los nodos en el algoritmo de Maekawa.
 *
 * Cada uno representa una etapa del proceso para coordinar
 * el acceso a la sección crítica entre varios nodos.
 */
public enum MessageType {

    // Mensaje enviado para pedir permiso y poder entrar a la sección crítica
    REQUEST,

    // Mensaje enviado para conceder el permiso solicitado por otro nodo
    REPLY,

    // Mensaje enviado cuando un nodo sale de la sección crítica
    // y libera los permisos para que otros puedan entrar
    RELEASE
}
