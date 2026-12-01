package pe.reyven.model;

/** Canal por el que ingresa un pedido. */
public enum Canal {
    LOCAL("En local"), DELIVERY("Delivery");

    private final String etiqueta;
    Canal(String etiqueta) { this.etiqueta = etiqueta; }
    public String getEtiqueta() { return etiqueta; }
}
