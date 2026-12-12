package com.pilli3800.inventario.specifications;

import com.pilli3800.inventario.data.dto.request.ItemSearchRequest;
import com.pilli3800.inventario.data.models.enums.TipoItem;
import com.pilli3800.inventario.data.models.item.Item;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.junit.jupiter.api.Test;
import org.springframework.data.jpa.domain.Specification;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Answers.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class ItemSpecificationsTest {

    @Test
    void debeConstruirBusquedaConFiltrosPrincipales() {
        Root<Item> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        Specification<Item> spec = ItemSpecifications.search(new ItemSearchRequest(
                "Martillo",
                "ITM 001",
                TipoItem.MATERIAL,
                true
        ));

        Predicate predicate = spec.toPredicate(root, query, cb);

        assertNotNull(predicate);
        verify(query).distinct(true);
    }

    @Test
    void debeConstruirBusquedaPorTextoInicial() {
        Root<Item> root = mock(Root.class, RETURNS_DEEP_STUBS);
        CriteriaQuery<?> query = mock(CriteriaQuery.class);
        CriteriaBuilder cb = mock(CriteriaBuilder.class, RETURNS_DEEP_STUBS);

        Specification<Item> spec = ItemSpecifications.searchByTextoInicial("Ma", false);

        Predicate predicate = spec.toPredicate(root, query, cb);

        assertNotNull(predicate);
        verify(query).distinct(true);
    }
}
