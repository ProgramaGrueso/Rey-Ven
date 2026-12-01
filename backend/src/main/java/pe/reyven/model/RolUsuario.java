package pe.reyven.model;

/** Roles de acceso acordados con el propietario en la entrevista (APF1). */
public enum RolUsuario {
    PROPIETARIO("Propietario"), MESERO("Atención"), COCINA("Cocina");

    private final String etiqueta;
    RolUsuario(String etiqueta) { this.etiqueta = etiqueta; }
    public String getEtiqueta() { return etiqueta; }
}
