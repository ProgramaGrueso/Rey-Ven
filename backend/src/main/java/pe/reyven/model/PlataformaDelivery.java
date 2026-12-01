package pe.reyven.model;

/** Plataforma externa de la que proviene un pedido delivery (paquete Canales). */
public class PlataformaDelivery {

    private int idPlataforma;
    private String nombre;

    public int getIdPlataforma() { return idPlataforma; }
    public void setIdPlataforma(int idPlataforma) { this.idPlataforma = idPlataforma; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}
