package pe.reyven.model;

/** Agrupación de la carta: broaster, hamburguesas, salchipapas, etc. (paquete Catálogo). */
public class Categoria {

    private int idCategoria;
    private String nombre;
    private int orden;

    public int getIdCategoria() { return idCategoria; }
    public void setIdCategoria(int idCategoria) { this.idCategoria = idCategoria; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public int getOrden() { return orden; }
    public void setOrden(int orden) { this.orden = orden; }
}
