package com.pilli3800.inventario.specifications;

import com.pilli3800.inventario.data.dto.request.conteofisico.ConteoFisicoSearchRequest;
import com.pilli3800.inventario.data.models.conteofisico.ConteoFisico;
import com.pilli3800.inventario.data.models.enums.TipoInventarioConteo;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ConteoFisicoSpecifications {

    private static final String CAMPO_FECHA_CONTEO = "fechaConteo";
    private static final String CAMPO_USUARIO = "usuario";
    private static final String CAMPO_ID = "id";
    private static final String CAMPO_IDENT_USUARIO = "identUsuario";
    private static final String CAMPO_TIPO_INVENTARIO = "tipoInventario";
    private static final String CAMPO_SEDE = "sede";
    private static final String CAMPO_SERVICIO = "servicio";
    private static final String CAMPO_CODIGO = "codigo";

    private ConteoFisicoSpecifications() {
    }

    public static Specification<ConteoFisico> search(ConteoFisicoSearchRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            if (request.fechaDesde() != null) {
                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.get(CAMPO_FECHA_CONTEO),
                                request.fechaDesde().atStartOfDay()
                        )
                );
            }

            if (request.fechaHasta() != null) {
                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.get(CAMPO_FECHA_CONTEO),
                                request.fechaHasta().atTime(23, 59, 59)
                        )
                );
            }

            if (request.usuarioId() != null) {
                predicates.add(cb.equal(root.get(CAMPO_USUARIO).get(CAMPO_ID), request.usuarioId()));
            } else if (request.usuario() != null && !request.usuario().isBlank()) {
                predicates.add(cb.equal(root.get(CAMPO_USUARIO).get(CAMPO_IDENT_USUARIO), request.usuario()));
            }

            if (request.tipoInventario() != null) {
                predicates.add(cb.equal(root.get(CAMPO_TIPO_INVENTARIO), request.tipoInventario()));
            }

            if (request.codigoUbicacion() != null && !request.codigoUbicacion().isBlank()) {
                if (request.tipoInventario() == TipoInventarioConteo.SEDE) {
                    predicates.add(cb.equal(root.join(CAMPO_SEDE, JoinType.LEFT).get(CAMPO_CODIGO), request.codigoUbicacion()));
                } else if (request.tipoInventario() == TipoInventarioConteo.SERVICIO) {
                    predicates.add(cb.equal(root.join(CAMPO_SERVICIO, JoinType.LEFT).get(CAMPO_CODIGO), request.codigoUbicacion()));
                } else {
                    predicates.add(
                            cb.or(
                                    cb.equal(root.join(CAMPO_SEDE, JoinType.LEFT).get(CAMPO_CODIGO), request.codigoUbicacion()),
                                    cb.equal(root.join(CAMPO_SERVICIO, JoinType.LEFT).get(CAMPO_CODIGO), request.codigoUbicacion())
                            )
                    );
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
