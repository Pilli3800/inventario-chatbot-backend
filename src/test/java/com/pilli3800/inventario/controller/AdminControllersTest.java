package com.pilli3800.inventario.controller;

import com.pilli3800.inventario.data.dto.request.RegisterRequest;
import com.pilli3800.inventario.data.dto.request.ResetPasswordRequest;
import com.pilli3800.inventario.data.dto.request.UserUpdateRequest;
import com.pilli3800.inventario.data.dto.request.cuadrilla.CuadrillaCreateRequest;
import com.pilli3800.inventario.data.dto.request.cuadrilla.CuadrillaUpdateRequest;
import com.pilli3800.inventario.data.dto.request.servicios.ServicioCreateRequest;
import com.pilli3800.inventario.data.dto.request.servicios.ServicioUpdateRequest;
import com.pilli3800.inventario.data.dto.response.general.SingleResponse;
import com.pilli3800.inventario.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AdminControllersTest {

    @Mock private CuadrillaService cuadrillaService;
    @Mock private InventarioSedeService inventarioSedeService;
    @Mock private ItemService itemService;
    @Mock private ServicioService servicioService;
    @Mock private AdminService adminService;
    @Mock private SedeService sedeService;
    @Mock private RoleService roleService;

    @Test
    void adminCuadrillaController() throws Exception {
        AdminCuadrillaController controller = new AdminCuadrillaController(cuadrillaService);
        when(cuadrillaService.createCuadrilla(any())).thenReturn(null);
        when(cuadrillaService.updateCuadrilla(anyString(), any())).thenReturn(null);
        when(cuadrillaService.exportCuadrillasToExcel(any())).thenReturn(new byte[] {1});
        when(cuadrillaService.exportCuadrillasToExcelAuditoria(any())).thenReturn(new byte[] {2});

        assertEquals(201, controller.createCuadrilla(new CuadrillaCreateRequest(null, null, null)).status());
        assertEquals(200, controller.updateCuadrilla("CUAD01", new CuadrillaUpdateRequest(null, null, null)).status());
        assertEquals("Cuadrilla desactivada", controller.disableItem("CUAD01").content());
        assertEquals("Cuadrilla activada", controller.enableItem("CUAD01").content());
        assertArrayEquals(new byte[] {1}, controller.exportCuadrillasExcel(null, null, null).getBody());
        assertArrayEquals(new byte[] {2}, controller.exportCuadrillasAuditoria(null, null, null).getBody());
    }

    @Test
    void adminInventarioItemServicioUsuarioYSalida() throws Exception {
        AdminInventarioSedeController inventarioController = new AdminInventarioSedeController(inventarioSedeService);
        AdminItemController itemController = new AdminItemController(itemService);
        AdminServicioController servicioController = new AdminServicioController(servicioService);
        AdminUserController userController = new AdminUserController(adminService);
        AdminSedeController sedeController = new AdminSedeController(sedeService);
        RoleController roleController = new RoleController(roleService);

        when(inventarioSedeService.exportInventarioToExcelAuditoria(any())).thenReturn(new byte[] {3});
        when(itemService.exportItemsToExcelAuditoria(any())).thenReturn(new byte[] {4});
        when(servicioService.createServicio(any())).thenReturn(null);
        when(servicioService.updateServicio(anyString(), any())).thenReturn(null);
        when(adminService.createUser(any())).thenReturn(null);
        when(adminService.updateUser(anyString(), any())).thenReturn(null);
        when(adminService.exportUsersToExcel(any())).thenReturn(new byte[] {6});
        when(roleService.getRoles()).thenReturn(List.of());

        assertArrayEquals(new byte[] {3}, inventarioController.exportInventarioAuditoria("SE01", null, null, null, null, null).getBody());
        assertArrayEquals(new byte[] {4}, itemController.exportItemsExcelAuditoria(null, null, null, null).getBody());

        assertEquals(201, servicioController.createServicio(new ServicioCreateRequest(null, null, null)).status());
        assertEquals(200, servicioController.updateServicio("SERV01", new ServicioUpdateRequest(null, null, null)).status());
        assertEquals("Servicio desactivado", servicioController.disableServicio("SERV01").content());
        assertEquals("Servicio activado", servicioController.enableServicio("SERV01").content());

        assertEquals(201, userController.createUser(new RegisterRequest(null, null, null, null, null, null, null)).status());
        assertEquals(200, userController.updateUser("USER01", new UserUpdateRequest(null, null, null, null, null, false, null)).status());
        assertEquals("Usuario desactivado", userController.disableUser("USER01").content());
        assertEquals("Usuario activado", userController.enableUser("USER01").content());
        assertEquals("Contraseña actualizada por administrador", userController.resetPassword("USER01", new ResetPasswordRequest("Abcd1234!")).content());
        assertArrayEquals(new byte[] {6}, userController.exportUsersExcel(null, null, null, null, null, null, null).getBody());

        assertEquals("Sede activada", sedeController.enableSede("SE01").content());
        assertEquals("Sede desactivada", sedeController.disableSede("SE01").content());
        assertEquals(200, roleController.getRoles().status());
    }
}
