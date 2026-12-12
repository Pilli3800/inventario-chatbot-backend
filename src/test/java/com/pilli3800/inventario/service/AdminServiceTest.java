package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.RegisterRequest;
import com.pilli3800.inventario.data.dto.request.UserSearchRequest;
import com.pilli3800.inventario.data.dto.request.UserUpdateRequest;
import com.pilli3800.inventario.data.dto.response.UserDto;
import com.pilli3800.inventario.data.models.user.Role;
import com.pilli3800.inventario.data.models.user.User;
import com.pilli3800.inventario.repository.RoleRepository;
import com.pilli3800.inventario.repository.UserRepository;
import com.pilli3800.inventario.validator.RegisterValidator;
import com.pilli3800.inventario.validator.UserUpdateValidator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.io.ByteArrayInputStream;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RegisterValidator registerValidator;
    @Mock
    private UserUpdateValidator userUpdateValidator;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AdminService adminService;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setIdentUsuario("USER01");
        user.setDni("12345678");
        user.setEmail("user@test.com");
        user.setNombres("Juan");
        user.setApellidos("Perez");
        user.setPassword("encoded-old");
        user.setEnabled(true);
        user.setRoles(Set.of(role("ADMIN")));
    }

    @Test
    void debeObtenerUsuario() {
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(user));

        UserDto dto = adminService.getUser("USER01");

        assertEquals("USER01", dto.identUsuario());
    }

    @Test
    void debeListarUsuarios() {
        Pageable pageable = PageRequest.of(0, 10);
        when(userRepository.findAll(any(Specification.class), eq(pageable))).thenReturn(new PageImpl<>(List.of(user)));

        Page<UserDto> page = adminService.getUsers(new UserSearchRequest(null, null, null, null, null, null, null), pageable);

        assertEquals(1L, page.getTotalElements());
        assertEquals("USER01", page.getContent().get(0).identUsuario());
    }

    @Test
    void debeCrearUsuario() {
        RegisterRequest request = request();
        Role role = role("ADMIN");
        when(passwordEncoder.encode("Pass1234!")).thenReturn("encoded");
        when(roleRepository.findAllByNombreRolIn(anySet())).thenReturn(List.of(role));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserDto dto = adminService.createUser(request);

        assertEquals("USER01", dto.identUsuario());
        verify(registerValidator).validate(request);
    }

    @Test
    void debeActualizarUsuario() {
        UserUpdateRequest request = new UserUpdateRequest(
                "USER02",
                "87654321",
                "new@test.com",
                "Nuevo",
                "Apellido",
                false,
                Set.of("ADMIN")
        );

        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(user));
        when(roleRepository.findAllByNombreRolIn(anySet())).thenReturn(List.of(role("ADMIN")));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        UserDto dto = adminService.updateUser("USER01", request);

        assertEquals("USER02", dto.identUsuario());
        assertFalse(dto.enabled());
        verify(userUpdateValidator).validate(1L, request);
    }

    @Test
    void debeHabilitarYDeshabilitarUsuario() {
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(user));
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        adminService.disableUser("USER01");
        assertFalse(user.isEnabled());

        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(user));
        adminService.enableUser("USER01");
        assertTrue(user.isEnabled());
    }

    @Test
    void debeResetearPassword() {
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(user));
        when(passwordEncoder.encode("Newpass1!")).thenReturn("encoded-new");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        adminService.resetPassword("USER01", "Newpass1!");

        assertEquals("encoded-new", user.getPassword());
    }

    @Test
    void debeFallarSiPasswordVaciaAlResetear() {
        when(userRepository.findByIdentUsuario("USER01")).thenReturn(Optional.of(user));

        RuntimeException exception = assertThrows(RuntimeException.class, () -> adminService.resetPassword("USER01", ""));
        assertTrue(exception.getMessage().contains("vac"));
    }

    @Test
    void debeExportarUsuariosAExcel() throws Exception {
        when(userRepository.findAll(any(Specification.class))).thenReturn(List.of(user));

        byte[] bytes = adminService.exportUsersToExcel(new UserSearchRequest(null, null, null, null, null, null, null));

        try (Workbook workbook = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            Sheet sheet = workbook.getSheet("Usuarios");
            Row header = sheet.getRow(0);
            Row data = sheet.getRow(1);
            assertEquals("ID", header.getCell(0).getStringCellValue());
            assertEquals("USER01", data.getCell(1).getStringCellValue());
            assertEquals("ADMIN", data.getCell(7).getStringCellValue());
        }
    }

    private RegisterRequest request() {
        return new RegisterRequest(
                "USER01",
                "12345678",
                "user@test.com",
                "Pass1234!",
                "Juan",
                "Perez",
                Set.of("ADMIN")
        );
    }

    private Role role(String nombre) {
        Role role = new Role();
        role.setId(1L);
        role.setNombreRol(nombre);
        return role;
    }
}
