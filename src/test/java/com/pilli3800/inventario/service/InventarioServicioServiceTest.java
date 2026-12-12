package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.InventarioServicioCreateRequest;
import com.pilli3800.inventario.data.dto.request.InventarioServicioSearchRequest;
import com.pilli3800.inventario.data.models.InventarioSede;
import com.pilli3800.inventario.data.models.InventarioServicio;
import com.pilli3800.inventario.data.models.Sede;
import com.pilli3800.inventario.data.models.Servicio;
import com.pilli3800.inventario.data.models.enums.TipoItem;
import com.pilli3800.inventario.data.models.item.Item;
import com.pilli3800.inventario.repository.InventarioServicioRepository;
import com.pilli3800.inventario.repository.ItemRepository;
import com.pilli3800.inventario.repository.ServicioRepository;
import com.pilli3800.inventario.validator.InventarioServicioDeleteValidator;
import com.pilli3800.inventario.validator.InventarioServicioValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InventarioServicioServiceTest {

    @Mock
    private InventarioServicioRepository inventarioServicioRepository;
    @Mock
    private ServicioRepository servicioRepository;
    @Mock
    private ItemRepository itemRepository;
    @Mock
    private InventarioSedeService inventarioSedeService;
    @Mock
    private InventarioServicioValidator inventarioServicioValidator;
    @Mock
    private InventarioServicioDeleteValidator inventarioServicioDeleteValidator;

    @InjectMocks
    private InventarioServicioService inventarioServicioService;

    private Item item;
    private Servicio servicio;
    private InventarioServicio inventarioServicio;

    @BeforeEach
    void setUp() {
        item = new Item();
        item.setId(1L);
        item.setCodigoItem("ITM001");
        item.setNombre("Item Uno");
        item.setEnabled(true);
        item.setTipo(TipoItem.MATERIAL);
        item.setStockMinimo(5L);

        servicio = new Servicio();
        servicio.setId(1L);
        servicio.setCodigo("SERV01");
        servicio.setNombre("Servicio Uno");
        servicio.setEnabled(true);

        inventarioServicio = new InventarioServicio();
        inventarioServicio.setId(1L);
        inventarioServicio.setItem(item);
        inventarioServicio.setServicio(servicio);
        inventarioServicio.setStockActual(10L);
    }

    @Test
    void debeListarInventario() {
        Pageable pageable = PageRequest.of(0, 10);
        when(inventarioServicioRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(inventarioServicio)));

        Page<?> page = inventarioServicioService.getInventario(
                new InventarioServicioSearchRequest(null, null, null, null, null, null),
                pageable
        );

        assertEquals(1L, page.getTotalElements());
    }

    @Test
    void debeAsignarItemAServicio() {
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.of(servicio));

        inventarioServicioService.asignarItemAServicio(new InventarioServicioCreateRequest("ITM001", "SERV01"));

        verify(inventarioServicioValidator).validate(new InventarioServicioCreateRequest("ITM001", "SERV01"));
        verify(inventarioServicioRepository).save(any(InventarioServicio.class));
    }

    @Test
    void debeEliminarAsignacion() {
        when(inventarioServicioRepository.findById(1L)).thenReturn(Optional.of(inventarioServicio));

        inventarioServicioService.eliminarAsignacion(1L);

        verify(inventarioServicioDeleteValidator).validate(inventarioServicio);
        verify(inventarioServicioRepository).delete(inventarioServicio);
    }

    @Test
    void debeObtenerStockPorServicio() {
        when(servicioRepository.findByCodigo("SERV01")).thenReturn(Optional.of(servicio));
        when(itemRepository.findByCodigoItem("ITM001")).thenReturn(Optional.of(item));
        when(inventarioServicioRepository.findByServicioIdAndItemId(1L, 1L)).thenReturn(Optional.of(inventarioServicio));

        Long stock = inventarioServicioService.obtenerStockPorServicio("SERV01", "ITM001");

        assertEquals(10L, stock);
    }

    @Test
    void debeObtenerOcrearInventarioServicio() {
        when(inventarioServicioRepository.findByServicioIdAndItemId(1L, 1L)).thenReturn(Optional.empty());
        when(inventarioServicioRepository.save(any(InventarioServicio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        InventarioServicio creado = inventarioServicioService.obtenerOcrear(item, servicio);

        assertEquals(0L, creado.getStockActual());
    }

    @Test
    void debeTransferirStockDeSedeAServicio() {
        Sede sede = new Sede();
        sede.setId(2L);
        sede.setCodigo("SE");
        sede.setNombre("Sede");
        sede.setEnabled(true);

        InventarioSede inventarioSede = new InventarioSede();
        inventarioSede.setItem(item);
        inventarioSede.setSede(sede);
        inventarioSede.setStock(10L);

        when(inventarioServicioRepository.findByServicioIdAndItemId(1L, 1L)).thenReturn(Optional.of(inventarioServicio));
        when(inventarioSedeService.obtenerExistente(item, sede)).thenReturn(inventarioSede);

        inventarioServicioService.transferirStockDeSedeAServicio(item, sede, servicio, 3L);

        assertEquals(7L, inventarioSede.getStock());
        assertEquals(13L, inventarioServicio.getStockActual());
    }

    @Test
    void debeFallarSiNoExisteInventarioServicio() {
        assertThrows(RuntimeException.class, () -> inventarioServicioService.eliminarAsignacion(1L));
    }
}
