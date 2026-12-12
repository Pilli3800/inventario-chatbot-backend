package com.pilli3800.inventario.specifications;

import com.pilli3800.inventario.data.dto.request.movimientos.MovimientoInventarioSearchRequest;
import com.pilli3800.inventario.data.models.MovimientoInventario;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class MovimientoInventarioSpecifications {

    private static final String CAMPO_TIPO_MOVIMIENTO = "tipoMovimiento";
    private static final String CAMPO_USUARIO = "usuario";
    private static final String CAMPO_IDENT_USUARIO = "identUsuario";
    private static final String CAMPO_INVENTARIO_ORIGEN = "inventarioOrigen";
    private static final String CAMPO_INVENTARIO_DESTINO = "inventarioDestino";
    private static final String CAMPO_INVENTARIO_SERVICIO_ORIGEN = "inventarioServicioOrigen";
    private static final String CAMPO_INVENTARIO_SERVICIO_DESTINO = "inventarioServicioDestino";
    private static final String CAMPO_ITEM = "item";
    private static final String CAMPO_CODIGO_ITEM = "codigoItem";
    private static final String CAMPO_SEDE = "sede";
    private static final String CAMPO_CODIGO = "codigo";
    private static final String CAMPO_FECHA_MOVIMIENTO = "fechaMovimiento";
    private static final String CAMPO_CUADRILLA = "cuadrilla";
    private static final String CAMPO_CODIGO_CUADRILLA = "codigoCuadrilla";
    private static final String CAMPO_SERVICIO = "servicio";

    private MovimientoInventarioSpecifications() {
    }

    public static Specification<MovimientoInventario> search(
            MovimientoInventarioSearchRequest request
    ) {

        return (root, query, cb) -> {

            query.distinct(true);

            List<Predicate> predicates = new ArrayList<>();

            // Tipo movimiento
            if (request.tipoMovimiento() != null) {
                predicates.add(
                        cb.equal(root.get(CAMPO_TIPO_MOVIMIENTO), request.tipoMovimiento())
                );
            }

            // Usuario
            if (request.usuario() != null && !request.usuario().isBlank()) {
                predicates.add(
                        cb.equal(
                                cb.lower(root.get(CAMPO_USUARIO).get(CAMPO_IDENT_USUARIO)),
                                request.usuario().toLowerCase()
                        )
                );
            }

            Join<Object, Object> invOrigen =
                    root.join(CAMPO_INVENTARIO_ORIGEN, JoinType.LEFT);
            Join<Object, Object> invDestino =
                    root.join(CAMPO_INVENTARIO_DESTINO, JoinType.LEFT);
            Join<Object, Object> itemOrigenJoin =
                    invOrigen.join(CAMPO_ITEM, JoinType.LEFT);

            Join<Object, Object> itemDestinoJoin =
                    invDestino.join(CAMPO_ITEM, JoinType.LEFT);
            Join<Object, Object> invServicioOrigen =
                    root.join(CAMPO_INVENTARIO_SERVICIO_ORIGEN, JoinType.LEFT);
            Join<Object, Object> invServicioDestino =
                    root.join(CAMPO_INVENTARIO_SERVICIO_DESTINO, JoinType.LEFT);
            Join<Object, Object> itemServicioOrigenJoin =
                    invServicioOrigen.join(CAMPO_ITEM, JoinType.LEFT);
            Join<Object, Object> itemServicioDestinoJoin =
                    invServicioDestino.join(CAMPO_ITEM, JoinType.LEFT);

            // ITEM
            if (request.codigoItem() != null && !request.codigoItem().isBlank()) {

                String pattern = "%" + request.codigoItem().toLowerCase() + "%";

                predicates.add(
                        cb.or(
                                cb.like(
                                        cb.lower(itemOrigenJoin.get("codigoItem")),
                                        pattern
                                ),
                                cb.like(
                                        cb.lower(itemDestinoJoin.get("codigoItem")),
                                        pattern
                                ),
                                cb.like(
                                        cb.lower(itemServicioOrigenJoin.get("codigoItem")),
                                        pattern
                                ),
                                cb.like(
                                        cb.lower(itemServicioDestinoJoin.get("codigoItem")),
                                        pattern
                                )
                        )
                );
            }

            // SEDE ORIGEN
            if (request.sedeOrigen() != null && !request.sedeOrigen().isBlank()) {
                predicates.add(
                        cb.equal(
                                invOrigen.get(CAMPO_SEDE).get(CAMPO_CODIGO),
                                request.sedeOrigen()
                        )
                );
            }

            // SEDE DESTINO
            if (request.sedeDestino() != null && !request.sedeDestino().isBlank()) {
                predicates.add(
                        cb.equal(
                                invDestino.get(CAMPO_SEDE).get(CAMPO_CODIGO),
                                request.sedeDestino()
                        )
                );
            }

            // Fechas
            if (request.fechaDesde() != null) {
                predicates.add(
                        cb.greaterThanOrEqualTo(
                                root.get(CAMPO_FECHA_MOVIMIENTO),
                                request.fechaDesde().atStartOfDay()
                        )
                );
            }

            if (request.fechaHasta() != null) {
                predicates.add(
                        cb.lessThanOrEqualTo(
                                root.get(CAMPO_FECHA_MOVIMIENTO),
                                request.fechaHasta().atTime(23, 59, 59)
                        )
                );
            }

            // Cuadrilla (solo auditoría)
            if (request.codigoCuadrilla() != null && !request.codigoCuadrilla().isBlank()) {
                Join<Object, Object> cuadrillaJoin =
                        root.join(CAMPO_CUADRILLA, JoinType.LEFT);

                predicates.add(
                        cb.equal(
                                cuadrillaJoin.get(CAMPO_CODIGO_CUADRILLA),
                                request.codigoCuadrilla()
                        )
                );
            }

            // SERVICIO (a través de cuadrilla)
            if (request.codigoServicio() != null && !request.codigoServicio().isBlank()) {

                Join<Object, Object> cuadrillaJoin =
                        root.join(CAMPO_CUADRILLA, JoinType.LEFT);

                Join<Object, Object> servicioJoin =
                        cuadrillaJoin.join(CAMPO_SERVICIO, JoinType.LEFT);

                predicates.add(
                        cb.or(
                                cb.equal(
                                        servicioJoin.get(CAMPO_CODIGO),
                                        request.codigoServicio()
                                ),
                                cb.equal(
                                        invServicioOrigen.get(CAMPO_SERVICIO).get(CAMPO_CODIGO),
                                        request.codigoServicio()
                                ),
                                cb.equal(
                                        invServicioDestino.get(CAMPO_SERVICIO).get(CAMPO_CODIGO),
                                        request.codigoServicio()
                                )
                        )
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<MovimientoInventario> byCuadrillaId(Long cuadrillaId) {
        return (root, query, cb) ->
                cb.equal(root.get("cuadrilla").get("id"), cuadrillaId);
    }
}
