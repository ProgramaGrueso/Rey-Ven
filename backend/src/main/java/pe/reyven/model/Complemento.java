package pe.reyven.model;

/** Crema o acompañamiento (arroz, ensalada) de un producto (paquete Catálogo). */
public class Complemento {

    private int idComplemento;
    private String nombre;
    private TipoComplemento tipo;

    public int getIdComplemento() { return idComplemento; }
    public void setIdComplemento(int idComplemento) { this.idComplemento = idComplemento; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public TipoComplemento getTipo() { return tipo; }
    public void setTipo(TipoComplemento tipo) { this.tipo = tipo; }
}
