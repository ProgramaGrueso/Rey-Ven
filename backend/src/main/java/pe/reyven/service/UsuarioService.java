package pe.reyven.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.reyven.dao.UsuarioDao;
import pe.reyven.model.RolUsuario;
import pe.reyven.model.Usuario;

import java.util.List;

/** CU10 Gestionar usuarios y roles. */
@Service
public class UsuarioService {

    private final UsuarioDao usuarioDao;
    private final BCryptPasswordEncoder encoder;

    public UsuarioService(UsuarioDao usuarioDao, BCryptPasswordEncoder encoder) {
        this.usuarioDao = usuarioDao;
        this.encoder = encoder;
    }

    public List<Usuario> listar() { return usuarioDao.findAll(); }

    @Transactional
    public Usuario registrar(String nombres, String apellidos, String nombreUsuario, String clave, RolUsuario rol) {
        if (nombres == null || nombres.isBlank() || apellidos == null || apellidos.isBlank())
            throw new NegocioException("Ingrese nombres y apellidos.");
        if (nombreUsuario == null || !nombreUsuario.trim().matches("[a-zA-Z0-9._]{3,30}"))
            throw new NegocioException("El nombre de usuario debe tener de 3 a 30 letras, números, punto o guion bajo.");
        if (clave == null || clave.length() < 8) throw new NegocioException("La clave debe tener al menos 8 caracteres.");
        if (rol == null) throw new NegocioException("Seleccione el rol.");
        String usuario = nombreUsuario.trim().toLowerCase();
        if (usuarioDao.findByNombreUsuario(usuario).isPresent())
            throw new NegocioException("El nombre de usuario «" + usuario + "» ya existe; elija otro.");
        Usuario u = new Usuario();
        u.setNombres(nombres.trim());
        u.setApellidos(apellidos.trim());
        u.setNombreUsuario(usuario);
        u.setClaveHash(encoder.encode(clave));
        u.setRol(rol);
        u.setActivo(true);
        return usuarioDao.insert(u);
    }

    @Transactional
    public void cambiarEstado(int idUsuario, boolean activo) {
        Usuario u = usuarioDao.findById(idUsuario).orElseThrow(() -> new NegocioException("El usuario no existe."));
        if (!activo && u.getRol() == RolUsuario.PROPIETARIO && u.isActivo()
                && usuarioDao.countActivosPorRol(RolUsuario.PROPIETARIO) <= 1)
            throw new NegocioException("No se puede desactivar al único propietario activo.");
        usuarioDao.updateActivo(idUsuario, activo);
    }
}
