package pe.reyven.config;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;
import pe.reyven.model.RolUsuario;
import pe.reyven.model.Usuario;

import java.util.Map;
import java.util.Set;

/**
 * Control de acceso por rol (RNF02): la cocina solo ve órdenes; solo el propietario ve ventas,
 * caja, catálogo, usuarios y reportes.
 */
public class SesionInterceptor implements HandlerInterceptor {

    public static final String USUARIO = "usuario";

    private static final Map<String, Set<RolUsuario>> PERMISOS = Map.of(
            "/pedidos", Set.of(RolUsuario.MESERO, RolUsuario.PROPIETARIO),
            "/cocina", Set.of(RolUsuario.COCINA, RolUsuario.PROPIETARIO),
            "/caja", Set.of(RolUsuario.PROPIETARIO),
            "/catalogo", Set.of(RolUsuario.PROPIETARIO),
            "/usuarios", Set.of(RolUsuario.PROPIETARIO),
            "/reportes", Set.of(RolUsuario.PROPIETARIO),
            "/api/pedidos", Set.of(RolUsuario.MESERO, RolUsuario.COCINA, RolUsuario.PROPIETARIO));

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        Usuario u = (Usuario) (req.getSession(false) == null ? null : req.getSession(false).getAttribute(USUARIO));
        String path = req.getRequestURI().substring(req.getContextPath().length());
        if (u == null) {
            if (path.startsWith("/api/")) { res.sendError(401); return false; }
            res.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        for (var e : PERMISOS.entrySet()) {
            if (path.startsWith(e.getKey()) && !e.getValue().contains(u.getRol())) {
                res.sendError(HttpServletResponse.SC_FORBIDDEN, "Su rol no tiene acceso a esta opción.");
                return false;
            }
        }
        req.setAttribute("yo", u);
        return true;
    }

    public static String inicioPara(RolUsuario rol) {
        return switch (rol) {
            case MESERO -> "/pedidos";
            case COCINA -> "/cocina";
            case PROPIETARIO -> "/reportes";
        };
    }
}
