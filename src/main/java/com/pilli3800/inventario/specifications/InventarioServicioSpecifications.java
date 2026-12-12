package com.pilli3800.inventario.specifications;

import com.pilli3800.inventario.data.dto.request.InventarioServicioSearchRequest;
import com.pilli3800.inventario.data.models.InventarioServicio;
import com.pilli3800.inventario.data.models.item.Item;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class InventarioServicioSpecifications {

    private static final String CAMPO_SERVICIO = "servicio";
    private static final String CAMPO_CODIGO = "codigo";
    private static final String CAMPO_ITEM = "item";
    private static final String CAMPO_NOMBRE = "nombre";
    private static final String CAMPO_CODIGO_ITEM = "codigoItem";
    private static final String CAMPO_TIPO = "tipo";
    private static final String CAMPO_ENABLED = "enabled";
    private static final String CAMPO_STOCK_ACTUAL = "stockActual";

    private InventarioServicioSpecifications() {
    }

    public static Specification<InventarioServicio> search(InventarioServicioSearchRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get(CAMPO_SERVICIO).get(CAMPO_CODIGO), request.codigoServicio()));

            var itemJoin = root.join(CAMPO_ITEM);
            agregarFiltroTexto(request.nombreItem(), itemJoin.get(CAMPO_NOMBRE), cb, predicates);
            agregarFiltroTexto(request.codigoItem(), itemJoin.get(CAMPO_CODIGO_ITEM), cb, predicates);
            agregarFiltroTipo(request.tipoItem(), itemJoin, predicates);
            agregarFiltroEstado(request.enabledItem(), itemJoin, predicates);
            agregarFiltroStock(request.conStock(), root, cb, predicates);

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static void agregarFiltroTexto(
            String valor,
            Path<String> campo,
            CriteriaBuilder cb,
            List<Predicate> predicates
    ) {
        if (valor == null || valor.isBlank()) {
            return;
        }

        String normalizado = valor.toLowerCase().replaceAll("\\s+", "");
        predicates.add(
                cb.like(
                        cb.function(
                                "replace",
                                String.class,
                                cb.lower(campo),
                                cb.literal(" "),
                                cb.literal("")
                        ),
                        "%" + normalizado + "%"
                )
        );
    }

    private static void agregarFiltroTipo(
            Object tipoItem,
            jakarta.persistence.criteria.Join<?, ?> itemJoin,
            List<Predicate> predicates
    ) {
        if (tipoItem != null) {
            predicates.add(itemJoin.get(CAMPO_TIPO).in(tipoItem));
        }
    }

    private static void agregarFiltroEstado(
            Boolean enabledItem,
            jakarta.persistence.criteria.Join<?, ?> itemJoin,
            List<Predicate> predicates
    ) {
        if (enabledItem != null) {
            predicates.add(itemJoin.get(CAMPO_ENABLED).in(enabledItem));
        }
    }

    private static void agregarFiltroStock(
            Boolean conStock,
            jakarta.persistence.criteria.Root<InventarioServicio> root,
            CriteriaBuilder cb,
            List<Predicate> predicates
    ) {
        if (Boolean.TRUE.equals(conStock)) {
            predicates.add(cb.greaterThan(root.get(CAMPO_STOCK_ACTUAL), 0L));
        } else if (Boolean.FALSE.equals(conStock)) {
            predicates.add(cb.equal(root.get(CAMPO_STOCK_ACTUAL), 0L));
        }
    }
}
