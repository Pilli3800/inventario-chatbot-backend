package com.pilli3800.inventario.specifications;

import com.pilli3800.inventario.data.dto.request.movimientos.MovimientoInventarioSearchRequest;
import com.pilli3800.inventario.data.models.MovimientoInventario;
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

class MovimientoInventarioSpecificationsTest {

    @Test
    void debeConstruirBusquedaConFiltrosPrincipales() {
        Root<MovimientoInventario> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        Specification<MovimientoInventario> spec = MovimientoInventarioSpecifications.search(
                new MovimientoInventarioSearchRequest(
                        "ITM001",
                        "SE01",
                        "SD01",
                        TipoMovimiento.TRANSFERENCIA,
                        "USER01",
                        "CUAD01",
                        "SERV01",
                        LocalDate.of(2025, 1, 1),
                        LocalDate.of(2025, 1, 31)
                )
        );

        Predicate predicate = spec.toPredicate(root, query, cb);

        assertNotNull(predicate);
        verify(query).distinct(true);
    }

    @Test
    void debeConstruirFiltroPorCuadrillaId() {
        Root<MovimientoInventario> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        Predicate predicate = MovimientoInventarioSpecifications.byCuadrillaId(5L)
                .toPredicate(root, query, cb);

        assertNotNull(predicate);
    }
}
