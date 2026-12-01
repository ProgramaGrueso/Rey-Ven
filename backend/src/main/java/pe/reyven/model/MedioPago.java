package pe.reyven.model;

/** Forma de pago aceptada por el negocio (paquete Cobranza). */
public class MedioPago {

    private int idMedioPago;
    private String nombre;

    public int getIdMedioPago() { return idMedioPago; }
    public void setIdMedioPago(int idMedioPago) { this.idMedioPago = idMedioPago; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
