package pe.reyven.dao;

import pe.reyven.model.RolUsuario;
import pe.reyven.model.Usuario;

import java.util.List;
import java.util.Optional;

/** Acceso a datos de usuarios y roles (paquete Seguridad). */
public interface UsuarioDao {
    Optional<Usuario> findByNombreUsuario(String nombreUsuario);
    Optional<Usuario> findById(int idUsuario);
    List<Usuario> findAll();
    Usuario insert(Usuario usuario);
    boolean updateActivo(int idUsuario, boolean activo);
    int countActivosPorRol(RolUsuario rol);
}
