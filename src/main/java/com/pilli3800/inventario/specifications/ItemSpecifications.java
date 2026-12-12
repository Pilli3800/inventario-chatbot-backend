package com.pilli3800.inventario.specifications;

import com.pilli3800.inventario.data.dto.request.ItemSearchRequest;
import com.pilli3800.inventario.data.models.item.Item;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ItemSpecifications {

    private static final String CAMPO_NOMBRE = "nombre";
    private static final String CAMPO_CODIGO_ITEM = "codigoItem";
    private static final String CAMPO_TIPO = "tipo";
    private static final String CAMPO_ENABLED = "enabled";
    private static final String REPLACE = "replace";
    private static final String ESPACIO = " ";
    private static final String VACIO = "";

    private ItemSpecifications() {
    }

    public static Specification<Item> search(ItemSearchRequest request) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            // Nombre
            if (request.nombre() != null && !request.nombre().isBlank()) {

                String nombre = request.nombre()
                        .toLowerCase()
                        .replaceAll("\\s+", "");

                predicates.add(
                        cb.like(
                                cb.function(
                                        REPLACE,
                                        String.class,
                                        cb.lower(root.get(CAMPO_NOMBRE)),
                                        cb.literal(ESPACIO),
                                        cb.literal(VACIO)
                                ),
                                "%" + nombre + "%"
                        )
                );
            }

            // Código Item
            if (request.codigoItem() != null && !request.codigoItem().isBlank()) {

                String codigo = request.codigoItem()
                        .toLowerCase()
                        .replaceAll("\\s+", "");

                predicates.add(
                        cb.like(
                                cb.function(
                                        REPLACE,
                                        String.class,
                                        cb.lower(root.get(CAMPO_CODIGO_ITEM)),
                                        cb.literal(ESPACIO),
                                        cb.literal(VACIO)
                                ),
                                "%" + codigo + "%"
                        )
                );
            }

            // TipoItem
            if (request.tipo() != null) {
                predicates.add(
                        cb.equal(root.get(CAMPO_TIPO), request.tipo())
                );
            }

            // Estado
            if (request.enabled() != null) {
                predicates.add(
                        cb.equal(root.get(CAMPO_ENABLED), request.enabled())
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    public static Specification<Item> searchByTextoInicial(String textoInicial, Boolean enabled) {
        return (root, query, cb) -> {

            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            if (textoInicial != null && !textoInicial.isBlank()) {

                String texto = textoInicial
                        .toLowerCase()
                        .replaceAll("\\s+", "");

                predicates.add(
                        cb.like(
                                cb.function(
                                        REPLACE,
                                        String.class,
                                        cb.lower(root.get(CAMPO_NOMBRE)),
                                        cb.literal(ESPACIO),
                                        cb.literal(VACIO)
                                ),
                                texto + "%"
                        )
                );
            }

            if (enabled != null) {
                predicates.add(
                        cb.equal(root.get(CAMPO_ENABLED), enabled)
                );
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
