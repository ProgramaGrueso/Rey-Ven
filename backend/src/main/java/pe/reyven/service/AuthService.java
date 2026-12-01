package pe.reyven.service;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import pe.reyven.dao.UsuarioDao;
import pe.reyven.model.Usuario;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** CU12 Iniciar sesión: valida credenciales y bloquea tras 5 intentos fallidos. */
@Service
public class AuthService {

    static final int MAX_INTENTOS = 5;
    static final Duration BLOQUEO = Duration.ofMinutes(5);

    private final UsuarioDao usuarioDao;
    private final BCryptPasswordEncoder encoder;
    private final Clock clock;
    private final Map<String, Integer> fallidos = new ConcurrentHashMap<>();
    private final Map<String, Instant> bloqueadosHasta = new ConcurrentHashMap<>();

    public AuthService(UsuarioDao usuarioDao, BCryptPasswordEncoder encoder, Clock clock) {
        this.usuarioDao = usuarioDao;
        this.encoder = encoder;
        this.clock = clock;
    }

    public Usuario iniciarSesion(String nombreUsuario, String clave) {
        String clavePara = nombreUsuario == null ? "" : nombreUsuario.trim().toLowerCase();
        Instant ahora = clock.instant();
        Instant hasta = bloqueadosHasta.get(clavePara);
        if (hasta != null && ahora.isBefore(hasta)) {
            throw new NegocioException("Acceso bloqueado temporalmente por " + MAX_INTENTOS
                    + " intentos fallidos. Intente nuevamente en unos minutos.");
        }
        Usuario u = usuarioDao.findByNombreUsuario(clavePara).orElse(null);
        if (u == null || clave == null || !encoder.matches(clave, u.getClaveHash())) {
            int n = fallidos.merge(clavePara, 1, Integer::sum);
            if (n >= MAX_INTENTOS) {
                bloqueadosHasta.put(clavePara, ahora.plus(BLOQUEO));
                fallidos.remove(clavePara);
            }
            throw new NegocioException("Usuario o clave incorrectos.");
        }
        if (!u.isActivo()) throw new NegocioException("El usuario está desactivado. Consulte con el propietario.");
        fallidos.remove(clavePara);
        bloqueadosHasta.remove(clavePara);
        return u;
    }
}
