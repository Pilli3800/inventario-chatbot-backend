package com.pilli3800.inventario.specifications;

import com.pilli3800.inventario.data.dto.request.*;
import com.pilli3800.inventario.data.dto.request.conteofisico.ConteoFisicoSearchRequest;
import com.pilli3800.inventario.data.dto.request.cuadrilla.CuadrillaSearchRequest;
import com.pilli3800.inventario.data.dto.request.movimientos.MovimientoInventarioSearchRequest;
import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsSearchRequest;
import com.pilli3800.inventario.data.models.*;
import com.pilli3800.inventario.data.models.enums.EstadoSolicitudItems;
import com.pilli3800.inventario.data.models.enums.TipoInventarioConteo;
import com.pilli3800.inventario.data.models.enums.TipoItem;
import com.pilli3800.inventario.data.models.enums.TipoMovimiento;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class SpecificationsCoverageTest {

    @Test
    void itemSpecificationsDebenCubrirBusquedaCompletaYPorTextoInicial() {
        Root<com.pilli3800.inventario.data.models.item.Item> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        Predicate predicate = ItemSpecifications.search(new ItemSearchRequest(
                "  Mi Nombre  ",
                " ITM-01 ",
                TipoItem.MATERIAL,
                true
        )).toPredicate(root, query, cb);

        assertNotNull(predicate);
        verify(query).distinct(true);

        assertNotNull(ItemSpecifications.searchByTextoInicial("   Alp Ha  ", false)
                .toPredicate(root, query, cb));
    }

    @Test
    void userSpecificationsDebenCubrirTextoIdentEmailDniYRol() {
        Root<com.pilli3800.inventario.data.models.user.User> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        Predicate predicate = UserSpecifications.search(new UserSearchRequest(
                "Ana Maria",
                "Perez",
                "ana@example.com",
                "USER01",
                "12345678",
                true,
                "ADMINISTRACION"
        )).toPredicate(root, query, cb);

        assertNotNull(predicate);
        verify(query).distinct(true);
    }

    @Test
    void inventarioSedeSpecificationsDebenCubrirFiltrosDeTextoYStock() {
        Root<InventarioSede> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        assertNotNull(InventarioSedeSpecifications.search(new InventarioSedeSearchRequest(
                "SE01",
                "Laptop Pro",
                "ITM01",
                TipoItem.MATERIAL,
                true,
                true
        )).toPredicate(root, query, cb));

        assertNotNull(InventarioSedeSpecifications.search(new InventarioSedeSearchRequest(
                "SE01",
                null,
                null,
                null,
                null,
                false
        )).toPredicate(root, query, cb));
    }

    @Test
    void inventarioServicioSpecificationsDebenCubrirFiltrosDeTextoYStock() {
        Root<InventarioServicio> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        assertNotNull(InventarioServicioSpecifications.search(new InventarioServicioSearchRequest(
                "SERV01",
                "Laptop Pro",
                "ITM01",
                TipoItem.MATERIAL,
                true,
                true
        )).toPredicate(root, query, cb));

        assertNotNull(InventarioServicioSpecifications.search(new InventarioServicioSearchRequest(
                "SERV01",
                null,
                null,
                null,
                null,
                false
        )).toPredicate(root, query, cb));
    }

    @Test
    void proveedorYFacturaCompraSpecificationsDebenCubrirCamposBasicos() {
        Root<com.pilli3800.inventario.data.models.Proveedor> proveedorRoot = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> proveedorQuery = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        assertNotNull(ProveedorSpecifications.search(new ProveedorSearchRequest(
                "PROV01",
                "20123456743",
                "Proveedor Uno",
                true
        )).toPredicate(proveedorRoot, proveedorQuery, cb));
        verify(proveedorQuery).distinct(true);

        Root<FacturaCompra> facturaRoot = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> facturaQuery = mock(CriteriaQuery.class);
        assertNotNull(FacturaCompraSpecifications.search(new FacturaCompraSearchRequest(
                "PROV01",
                "001-000123"
        )).toPredicate(facturaRoot, facturaQuery, cb));
        verify(facturaQuery).distinct(true);
    }

    @Test
    void solicitudItemsSpecificationsDebenCubrirSolicitantePorIdYPorUsuario() {
        Root<com.pilli3800.inventario.data.models.solicituditems.SolicitudItems> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        assertNotNull(SolicitudItemsSpecifications.search(new SolicitudItemsSearchRequest(
                "CUAD01",
                null,
                "SERV01",
                EstadoSolicitudItems.PENDIENTE,
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 1, 31),
                5L
        )).toPredicate(root, query, cb));
        verify(query).distinct(true);

        assertNotNull(SolicitudItemsSpecifications.search(new SolicitudItemsSearchRequest(
                "CUAD01",
                "USER01",
                null,
                null,
                null,
                null,
                null
        )).toPredicate(root, query, cb));
    }

    @Test
    void conteoFisicoSpecificationsDebenCubrirSedeServicioYGenerico() {
        Root<com.pilli3800.inventario.data.models.conteofisico.ConteoFisico> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        assertNotNull(ConteoFisicoSpecifications.search(new ConteoFisicoSearchRequest(
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 1, 31),
                "USER01",
                TipoInventarioConteo.SEDE,
                "SE01",
                7L
        )).toPredicate(root, query, cb));

        assertNotNull(ConteoFisicoSpecifications.search(new ConteoFisicoSearchRequest(
                null,
                null,
                "USER02",
                TipoInventarioConteo.SERVICIO,
                "SERV01",
                null
        )).toPredicate(root, query, cb));

        assertNotNull(ConteoFisicoSpecifications.search(new ConteoFisicoSearchRequest(
                null,
                null,
                null,
                null,
                "UBIC01",
                null
        )).toPredicate(root, query, cb));
    }

    @Test
    void cuadrillaSpecificationsDebenCubrirCodigoEstadoYJefe() {
        Root<com.pilli3800.inventario.data.models.Cuadrilla> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        assertNotNull(CuadrillaSpecifications.search(new CuadrillaSearchRequest(
                " CUAD01 ",
                "USER01",
                true
        )).toPredicate(root, query, cb));
        verify(query).distinct(true);
    }

    @Test
    void movimientoInventarioSpecificationsDebenCubrirBusquedaYCuadrilla() {
        Root<MovimientoInventario> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        assertNotNull(MovimientoInventarioSpecifications.search(new MovimientoInventarioSearchRequest(
                "ITM01",
                "SE01",
                "SD01",
                TipoMovimiento.TRANSFERENCIA,
                "USER01",
                "CUAD01",
                "SERV01",
                LocalDate.of(2025, 1, 1),
                LocalDate.of(2025, 1, 31)
        )).toPredicate(root, query, cb));
        verify(query).distinct(true);

        assertNotNull(MovimientoInventarioSpecifications.byCuadrillaId(1L).toPredicate(root, query, cb));
    }
}
