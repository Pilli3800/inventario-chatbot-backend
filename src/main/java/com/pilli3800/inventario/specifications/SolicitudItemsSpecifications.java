package com.pilli3800.inventario.specifications;

import com.pilli3800.inventario.data.dto.request.solicituditems.SolicitudItemsSearchRequest;
import com.pilli3800.inventario.data.models.solicituditems.SolicitudItems;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class SolicitudItemsSpecifications {

    private SolicitudItemsSpecifications() {
    }

    public static Specification<SolicitudItems> search(SolicitudItemsSearchRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            if (request.codigoCuadrilla() != null && !request.codigoCuadrilla().isBlank()) {
                predicates.add(cb.equal(root.get("cuadrilla").get("codigoCuadrilla"), request.codigoCuadrilla()));
            }

            if (request.solicitanteId() != null) {
                predicates.add(cb.equal(root.get("solicitante").get("id"), request.solicitanteId()));
            } else if (request.identUsuario() != null && !request.identUsuario().isBlank()) {
                predicates.add(cb.equal(root.get("solicitante").get("identUsuario"), request.identUsuario()));
            }

            if (request.servicioOrigenCodigo() != null && !request.servicioOrigenCodigo().isBlank()) {
                predicates.add(cb.equal(root.get("servicioOrigen").get("codigo"), request.servicioOrigenCodigo()));
            }

            if (request.estado() != null) {
                predicates.add(cb.equal(root.get("estado"), request.estado()));
            }

            agregarFiltroFechaDesde(request.fechaDesde(), root.get("fcCreacion"), cb, predicates);
            agregarFiltroFechaHasta(request.fechaHasta(), root.get("fcCreacion"), cb, predicates);

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static void agregarFiltroFechaDesde(
            java.time.LocalDate fechaDesde,
            Path<java.time.LocalDateTime> campo,
            CriteriaBuilder cb,
            List<Predicate> predicates
    ) {
        if (fechaDesde != null) {
            predicates.add(cb.greaterThanOrEqualTo(campo, fechaDesde.atStartOfDay()));
        }
    }

    private static void agregarFiltroFechaHasta(
            java.time.LocalDate fechaHasta,
            Path<java.time.LocalDateTime> campo,
            CriteriaBuilder cb,
            List<Predicate> predicates
    ) {
        if (fechaHasta != null) {
            predicates.add(cb.lessThanOrEqualTo(campo, fechaHasta.atTime(23, 59, 59)));
        }
    }
}
