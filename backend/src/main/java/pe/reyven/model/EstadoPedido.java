package pe.reyven.model;

import java.util.Set;

/**
 * Ciclo de vida de un pedido (reemplaza a la comanda de papel).
 * La máquina de estados vive en el modelo para que ninguna capa pueda saltarse una transición.
 */
public enum EstadoPedido {
    REGISTRADO("Registrado"),
    EN_PREPARACION("En preparación"),
    LISTO("Listo"),
    ENTREGADO("Entregado"),
    CANCELADO("Cancelado");

    private final String etiqueta;
    EstadoPedido(String etiqueta) { this.etiqueta = etiqueta; }
    public String getEtiqueta() { return etiqueta; }

    /** Estados a los que se puede pasar desde el estado actual. */
    public Set<EstadoPedido> siguientes() {
        return switch (this) {
            case REGISTRADO -> Set.of(EN_PREPARACION, CANCELADO);
            case EN_PREPARACION -> Set.of(LISTO, CANCELADO);
            case LISTO -> Set.of(ENTREGADO);
            case ENTREGADO, CANCELADO -> Set.of();
        };
    }

    public boolean puedePasarA(EstadoPedido destino) { return siguientes().contains(destino); }

    public boolean esFinal() { return this == ENTREGADO || this == CANCELADO; }

    /** Estado al que avanza la cocina con un clic (KDS). */
    public EstadoPedido siguienteOperativo() {
        return switch (this) {
            case REGISTRADO -> EN_PREPARACION;
            case EN_PREPARACION -> LISTO;
            case LISTO -> ENTREGADO;
            default -> null;
        };
    }
}
