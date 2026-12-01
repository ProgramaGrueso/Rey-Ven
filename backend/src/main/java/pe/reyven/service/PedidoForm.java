package pe.reyven.service;

import pe.reyven.model.Canal;

import java.util.ArrayList;
import java.util.List;

/** Datos de entrada para registrar o modificar un pedido (CU01, CU02, CU06). */
public class PedidoForm {

    private Canal canal = Canal.LOCAL;
    private String referencia;
    private Integer idPlataforma;
    private String codigoExterno;
    private boolean confirmarDuplicado;
    private String observacion;
    private List<Linea> lineas = new ArrayList<>();

    public static class Linea {
        private int idProducto;
        private int cantidad = 1;
        private List<Integer> complementos = new ArrayList<>();
        private String nota;

        public Linea() { }
        public Linea(int idProducto, int cantidad, List<Integer> complementos, String nota) {
            this.idProducto = idProducto; this.cantidad = cantidad;
            this.complementos = complementos == null ? new ArrayList<>() : new ArrayList<>(complementos);
            this.nota = nota;
        }

        public int getIdProducto() { return idProducto; }
        public void setIdProducto(int idProducto) { this.idProducto = idProducto; }
        public int getCantidad() { return cantidad; }
        public void setCantidad(int cantidad) { this.cantidad = cantidad; }
        public List<Integer> getComplementos() { return complementos; }
        public void setComplementos(List<Integer> complementos) { this.complementos = complementos; }
        public String getNota() { return nota; }
        public void setNota(String nota) { this.nota = nota; }
    }

    public Canal getCanal() { return canal; }
    public void setCanal(Canal canal) { this.canal = canal; }
    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }
    public Integer getIdPlataforma() { return idPlataforma; }
    public void setIdPlataforma(Integer idPlataforma) { this.idPlataforma = idPlataforma; }
    public String getCodigoExterno() { return codigoExterno; }
    public void setCodigoExterno(String codigoExterno) { this.codigoExterno = codigoExterno; }
    public boolean isConfirmarDuplicado() { return confirmarDuplicado; }
    public void setConfirmarDuplicado(boolean confirmarDuplicado) { this.confirmarDuplicado = confirmarDuplicado; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
    public List<Linea> getLineas() { return lineas; }
    public void setLineas(List<Linea> lineas) { this.lineas = lineas; }
}
