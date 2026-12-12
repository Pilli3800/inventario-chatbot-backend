package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.models.user.Role;
import com.pilli3800.inventario.repository.RoleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RoleServiceTest {

    @Mock
    private RoleRepository roleRepository;

    @InjectMocks
    private RoleService roleService;

    @Test
    void debeMapearRolesAClaveDescripcion() {
        Role role = new Role();
        role.setId(1L);
        role.setNombreRol("ADMIN");
        when(roleRepository.findAll()).thenReturn(List.of(role));

        var roles = roleService.getRoles();

        assertEquals(1, roles.size());
        assertEquals(1L, roles.get(0).id());
        assertEquals("ADMIN", roles.get(0).description());
    }
}
