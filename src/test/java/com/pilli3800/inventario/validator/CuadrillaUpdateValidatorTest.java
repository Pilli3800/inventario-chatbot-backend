package com.pilli3800.inventario.validator;

import com.pilli3800.inventario.data.dto.request.cuadrilla.CuadrillaUpdateRequest;
import com.pilli3800.inventario.data.models.Cuadrilla;
import com.pilli3800.inventario.data.models.Servicio;
import com.pilli3800.inventario.data.models.user.Role;
import com.pilli3800.inventario.data.models.user.User;
import com.pilli3800.inventario.exception.ValidationException;
import com.pilli3800.inventario.repository.CuadrillaRepository;
import com.pilli3800.inventario.repository.ServicioRepository;
import com.pilli3800.inventario.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CuadrillaUpdateValidatorTest {

    @Mock
    private CuadrillaRepository cuadrillaRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ServicioRepository servicioRepository;

    @InjectMocks
    private CuadrillaUpdateValidator validator;

    @Test
    void debeAceptarActualizacionSinCambios() {
        when(cuadrillaRepository.findByCodigoCuadrilla("CUAD01")).thenReturn(Optional.of(cuadrillaActiva()));

        assertDoesNotThrow(() -> validator.validate("CUAD01", new CuadrillaUpdateRequest(null, null, null)));
    }

    @Test
    void debeRechazarCuadrillaInexistente() {
        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate("CUAD01", new CuadrillaUpdateRequest(null, null, null)));

        assertEquals(List.of("La cuadrilla no existe"), exception.getErrors());
    }

    @Test
    void debeRechazarUsuarioInexistente() {
        when(cuadrillaRepository.findByCodigoCuadrilla("CUAD01")).thenReturn(Optional.of(cuadrillaActiva()));
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.empty());

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate("CUAD01", new CuadrillaUpdateRequest("USER01", null, null)));

        assertEquals(List.of("El usuario no existe"), exception.getErrors());
    }

    @Test
    void debeRechazarUsuarioSinRolYDeshabilitado() {
        when(cuadrillaRepository.findByCodigoCuadrilla("CUAD01")).thenReturn(Optional.of(cuadrillaActiva()));
        User usuario = user("USER01", "LOGISTICA", false);
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(usuario));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate("CUAD01", new CuadrillaUpdateRequest("USER01", null, null)));

        assertEquals(List.of(
                "El usuario no tiene el rol JEFE_CUADRILLA",
                "El usuario está deshabilitado"
        ), exception.getErrors());
    }

    @Test
    void debeRechazarServicioInexistente() {
        when(cuadrillaRepository.findByCodigoCuadrilla("CUAD01")).thenReturn(Optional.of(cuadrillaActiva()));
        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.empty());

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate("CUAD01", new CuadrillaUpdateRequest(null, "SERV01", null)));

        assertEquals(List.of("El servicio no existe"), exception.getErrors());
    }

    @Test
    void debeRechazarServicioDeshabilitado() {
        when(cuadrillaRepository.findByCodigoCuadrilla("CUAD01")).thenReturn(Optional.of(cuadrillaActiva()));
        Servicio servicio = servicio("SERV01", false);
        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.of(servicio));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate("CUAD01", new CuadrillaUpdateRequest(null, "SERV01", null)));

        assertEquals(List.of("El servicio está deshabilitado"), exception.getErrors());
    }

    @Test
    void debeRechazarDesactivacionDeCuadrillaYaDesactivada() {
        when(cuadrillaRepository.findByCodigoCuadrilla("CUAD01")).thenReturn(Optional.of(cuadrillaInactiva()));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate("CUAD01", new CuadrillaUpdateRequest(null, null, false)));

        assertEquals(List.of("La cuadrilla ya se encuentra desactivada"), exception.getErrors());
    }

    @Test
    void debeRechazarActivacionConJefeDeshabilitado() {
        when(cuadrillaRepository.findByCodigoCuadrilla("CUAD01")).thenReturn(Optional.of(cuadrillaInactiva()));

        ValidationException exception = assertThrows(ValidationException.class, () ->
                validator.validate("CUAD01", new CuadrillaUpdateRequest(null, null, true)));

        assertEquals(List.of(
                "No se puede activar la cuadrilla porque el jefe de cuadrilla está deshabilitado"
        ), exception.getErrors());
    }

    private Cuadrilla cuadrillaActiva() {
        Cuadrilla cuadrilla = new Cuadrilla();
        cuadrilla.setId(1L);
        cuadrilla.setCodigoCuadrilla("CUAD01");
        cuadrilla.setEnabled(true);
        cuadrilla.setJefeCuadrilla(user("USERJ", "JEFE_CUADRILLA", true));
        cuadrilla.setServicio(servicio("SERV01", true));
        return cuadrilla;
    }

    private Cuadrilla cuadrillaInactiva() {
        Cuadrilla cuadrilla = cuadrillaActiva();
        cuadrilla.setEnabled(false);
        cuadrilla.getJefeCuadrilla().setEnabled(false);
        return cuadrilla;
    }

    private User user(String identUsuario, String rol, boolean enabled) {
        User user = new User();
        user.setId(1L);
        user.setIdentUsuario(identUsuario);
        user.setDni("12345678");
        user.setNombres("Nombre");
        user.setApellidos("Apellido");
        user.setEnabled(enabled);
        Role role = new Role();
        role.setNombreRol(rol);
        user.setRoles(Set.of(role));
        return user;
    }

    private Servicio servicio(String codigo, boolean enabled) {
        Servicio servicio = new Servicio();
        servicio.setId(1L);
        servicio.setCodigo(codigo);
        servicio.setNombre("Servicio");
        servicio.setEnabled(enabled);
        return servicio;
    }
}
