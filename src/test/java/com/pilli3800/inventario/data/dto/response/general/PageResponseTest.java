package com.pilli3800.inventario.data.dto.response.general;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class PageResponseTest {

    @Test
    void debeCrearRespuestaDesdePage() {
        Page<String> page = new PageImpl<>(
                List.of("a", "b"),
                PageRequest.of(0, 2),
                4
        );

        PageResponse<String> response = PageResponse.from(page);

        assertEquals(List.of("a", "b"), response.content());
        assertEquals(0, response.page());
        assertEquals(2, response.size());
        assertEquals(4, response.totalElements());
        assertEquals(2, response.totalPages());
        assertFalse(response.last());
        assertNotNull(response.timestamp());
    }
}
