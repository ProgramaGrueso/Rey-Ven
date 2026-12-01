package pe.reyven.service;

/** Violación de una regla de negocio; la capa de presentación la muestra al usuario como mensaje. */
public class NegocioException extends RuntimeException {
    public NegocioException(String mensaje) { super(mensaje); }
}
