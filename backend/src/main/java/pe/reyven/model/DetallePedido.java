package pe.reyven.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Línea del pedido: producto, cantidad, nota y complementos (paquete Pedidos). */
public class DetallePedido {

    private int idDetalle;
    private int idPedido;
    private int idProducto;
    private String producto;
    private int cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;
    private String nota;
    private List<Complemento> complementos = new ArrayList<>();

    /** Subtotal = precio unitario (leído de la BD) × cantidad. */
    public BigDecimal calcularSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public String getCremasTexto() {
        return complementos.stream().filter(c -> c.getTipo() == TipoComplemento.CREMA)
                .map(Complemento::getNombre).reduce((a, b) -> a + ", " + b).orElse("Sin cremas");
    }

    public String getAcompanamientosTexto() {
        return complementos.stream().filter(c -> c.getTipo() == TipoComplemento.ACOMPANAMIENTO)
                .map(Complemento::getNombre).reduce((a, b) -> a + ", " + b).orElse("");
    }

    public int getIdDetalle() { return idDetalle; }
    public void setIdDetalle(int idDetalle) { this.idDetalle = idDetalle; }
    public int getIdPedido() { return idPedido; }
    public void setIdPedido(int idPedido) { this.idPedido = idPedido; }
    public int getIdProducto() { return idProducto; }
    public void setIdProducto(int idProducto) { this.idProducto = idProducto; }
    public String getProducto() { return producto; }
    public void setProducto(String producto) { this.producto = producto; }
    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal precioUnitario) { this.precioUnitario = precioUnitario; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
    public String getNota() { return nota; }
    public void setNota(String nota) { this.nota = nota; }
    public List<Complemento> getComplementos() { return complementos; }
    public void setComplementos(List<Complemento> complementos) { this.complementos = complementos; }
}
