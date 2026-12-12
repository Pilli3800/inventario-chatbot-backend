package com.pilli3800.inventario.tool.item;

import com.pilli3800.inventario.data.dto.request.ItemSearchRequest;
import com.pilli3800.inventario.data.dto.request.InventarioSedeSearchRequest;
import com.pilli3800.inventario.data.dto.request.InventarioServicioSearchRequest;
import com.pilli3800.inventario.data.dto.response.InventarioSedeDto;
import com.pilli3800.inventario.data.dto.response.InventarioServicioDto;
import com.pilli3800.inventario.data.dto.response.ItemDto;
import com.pilli3800.inventario.data.models.enums.TipoItem;
import com.pilli3800.inventario.service.InventarioSedeService;
import com.pilli3800.inventario.service.InventarioServicioService;
import com.pilli3800.inventario.service.ItemService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ItemToolsTest {

    @Mock
    private ItemService itemService;

    @Mock
    private InventarioSedeService inventarioSedeService;

    @Mock
    private InventarioServicioService inventarioServicioService;

    @InjectMocks
    private ItemTools tools;

    @Test
    void buscarPorNombre() {
        when(itemService.getItems(any(ItemSearchRequest.class), any())).thenReturn(new PageImpl<>(List.of(item())));

        String texto = tools.buscarItemsPorNombre("martillo");

        assertTrue(texto.contains("Se encontraron"));
    }

    @Test
    void buscarPorTextoInicial() {
        when(itemService.getItemsByTextoInicial("m", PageRequest.of(0, 10, Sort.by("codigoItem"))))
                .thenReturn(new PageImpl<>(List.of(item())));

        String texto = tools.buscarItemsPorTextoInicial("m");

        assertTrue(texto.contains("Se encontraron"));
    }

    @Test
    void listarCriticosPorSede() {
        when(inventarioSedeService.getInventario(any(InventarioSedeSearchRequest.class), any()))
                .thenReturn(new PageImpl<>(List.of(inventarioSede())));
        when(itemService.getItem("ITEM01")).thenReturn(item());

        String texto = tools.listarItemsCriticosPorSede("SE");

        assertTrue(texto.contains("criticos"));
    }

    @Test
    void listarCriticosPorServicio() {
        when(inventarioServicioService.getInventario(any(InventarioServicioSearchRequest.class), any()))
                .thenReturn(new PageImpl<>(List.of(inventarioServicio())));
        when(itemService.getItem("ITEM01")).thenReturn(item());

        String texto = tools.listarItemsCriticosPorServicio("SERV01");

        assertTrue(texto.contains("criticos"));
    }

    private ItemDto item() {
        return new ItemDto(1L, TipoItem.MATERIAL, "Martillo", "Desc", "ITEM01", null, true, 5L, "Obs");
    }

    private InventarioSedeDto inventarioSede() {
        return new InventarioSedeDto(1L, "SE", "ITEM01", "Martillo", "MATERIAL", 2L, true);
    }

    private InventarioServicioDto inventarioServicio() {
        return new InventarioServicioDto(1L, "SERV01", "ITEM01", "Martillo", "MATERIAL", 2L, true);
    }
}
