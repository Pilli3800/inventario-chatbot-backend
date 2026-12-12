package com.pilli3800.inventario.data.dto.response;

import com.pilli3800.inventario.data.models.user.Role;
import com.pilli3800.inventario.data.models.user.User;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UserDtoTest {

    @Test
    void debeMapearDesdeUser() {
        Role role = new Role();
        role.setNombreRol("ADMIN");

        User user = new User();
        user.setId(1L);
        user.setIdentUsuario("USER01");
        user.setDni("12345678");
        user.setEmail("user@test.com");
        user.setNombres("Juan");
        user.setApellidos("Perez");
        user.setEnabled(true);
        user.setRoles(Set.of(role));

        UserDto dto = UserDto.from(user);

        assertEquals("USER01", dto.identUsuario());
        assertEquals(Set.of("ADMIN"), dto.roles());
    }
}
