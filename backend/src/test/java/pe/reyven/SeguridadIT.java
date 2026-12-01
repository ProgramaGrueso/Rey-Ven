package pe.reyven;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import pe.reyven.config.SesionInterceptor;
import pe.reyven.model.RolUsuario;
import pe.reyven.service.AuthService;
import pe.reyven.service.NegocioException;
import pe.reyven.service.UsuarioService;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** CU10, CU12 y RNF02: autenticación, bloqueo y permisos por rol (prueba de caja negra vía HTTP). */
@AutoConfigureMockMvc
class SeguridadIT extends BaseIT {

    @Autowired MockMvc mvc;
    @Autowired AuthService auth;
    @Autowired UsuarioService usuarios;

    private MockHttpSession sesion(String usuario) {
        MockHttpSession s = new MockHttpSession();
        s.setAttribute(SesionInterceptor.USUARIO, usuarioDao.findByNombreUsuario(usuario).orElseThrow());
        return s;
    }

    @Test
    void CU12_loginCorrectoRedirigeALaPantallaDelRol() throws Exception {
        mvc.perform(post("/login").param("usuario", "cocina").param("clave", "reyven2026"))
                .andExpect(redirectedUrl("/cocina"));
        mvc.perform(post("/login").param("usuario", "aldo").param("clave", "reyven2026"))
                .andExpect(redirectedUrl("/reportes"));
    }

    @Test
    void CU12_bloqueaTrasCincoIntentosFallidos() {
        usuarios.registrar("Prueba", "Bloqueo", "bloqueo.test", "claveSegura1", RolUsuario.MESERO);
        for (int i = 0; i < 5; i++) assertThrows(NegocioException.class, () -> auth.iniciarSesion("bloqueo.test", "mala"));
        NegocioException e = assertThrows(NegocioException.class, () -> auth.iniciarSesion("bloqueo.test", "claveSegura1"));
        assertTrue(e.getMessage().contains("bloqueado"));
    }

    @Test
    void RNF02_sinSesionRedirigeAlLogin() throws Exception {
        mvc.perform(get("/pedidos")).andExpect(redirectedUrl("/login"));
        mvc.perform(get("/api/pedidos/activos")).andExpect(status().isUnauthorized());
    }

    @Test
    void RNF02_meseroYCocinaNoVenVentasNiCaja() throws Exception {
        mvc.perform(get("/reportes").session(sesion("atencion"))).andExpect(status().isForbidden());
        mvc.perform(get("/caja").session(sesion("cocina"))).andExpect(status().isForbidden());
        mvc.perform(get("/cocina").session(sesion("cocina")))
                .andExpect(status().isOk()).andExpect(content().string(not(containsString("S/ "))));
    }

    @Test
    void CU10_noPermiteUsuarioDuplicadoNiDesactivarAlUnicoPropietario() {
        assertThrows(NegocioException.class, () -> usuarios.registrar("Otro", "Usuario", "aldo", "claveSegura1", RolUsuario.MESERO));
        assertThrows(NegocioException.class, () -> usuarios.cambiarEstado(propietario().getIdUsuario(), false));
    }
}
