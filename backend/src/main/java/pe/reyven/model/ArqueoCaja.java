package pe.reyven.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Cierre de caja de la jornada con su diferencia (paquete Cobranza). */
public class ArqueoCaja {

    private int idArqueo;
    private int idUsuario;
    private String usuario;
    private LocalDate fechaJornada;
    private BigDecimal montoSistema;
    private BigDecimal montoContado;
    private BigDecimal diferencia;
    private String observacion;

    public int getIdArqueo() { return idArqueo; }
    public void setIdArqueo(int idArqueo) { this.idArqueo = idArqueo; }
    public int getIdUsuario() { return idUsuario; }
    public void setIdUsuario(int idUsuario) { this.idUsuario = idUsuario; }
    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }
    public LocalDate getFechaJornada() { return fechaJornada; }
    public void setFechaJornada(LocalDate fechaJornada) { this.fechaJornada = fechaJornada; }
    public BigDecimal getMontoSistema() { return montoSistema; }
    public void setMontoSistema(BigDecimal montoSistema) { this.montoSistema = montoSistema; }
    public BigDecimal getMontoContado() { return montoContado; }
    public void setMontoContado(BigDecimal montoContado) { this.montoContado = montoContado; }
    public BigDecimal getDiferencia() { return diferencia; }
    public void setDiferencia(BigDecimal diferencia) { this.diferencia = diferencia; }
    public String getObservacion() { return observacion; }
    public void setObservacion(String observacion) { this.observacion = observacion; }
}
