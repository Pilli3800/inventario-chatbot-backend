package com.pilli3800.inventario.service;

import com.pilli3800.inventario.data.dto.request.FacturaCompraCreateRequest;
import com.pilli3800.inventario.data.dto.request.FacturaCompraSearchRequest;
import com.pilli3800.inventario.data.dto.response.FacturaCompraDto;
import com.pilli3800.inventario.data.models.FacturaCompra;
import com.pilli3800.inventario.data.models.Proveedor;
import com.pilli3800.inventario.repository.FacturaCompraRepository;
import com.pilli3800.inventario.repository.ProveedorRepository;
import com.pilli3800.inventario.validator.FacturaCompraValidator;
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

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FacturaCompraServiceTest {

    @Mock
    private FacturaCompraRepository facturaCompraRepository;
    @Mock
    private ProveedorRepository proveedorRepository;
    @Mock
    private FacturaCompraValidator facturaCompraValidator;

    @InjectMocks
    private FacturaCompraService facturaCompraService;

    private Proveedor proveedor;

    @BeforeEach
    void setUp() {
        proveedor = new Proveedor();
        proveedor.setId(1L);
        proveedor.setCodigo("PROV0001");
        proveedor.setRuc(rucValido("2054661234"));
        proveedor.setNombre("Proveedor Uno");
    }

    @Test
    void debeCrearFacturaConNumeroCompleto() {
        FacturaCompraCreateRequest request = new FacturaCompraCreateRequest(
                "PROV0001",
                proveedor.getRuc() + "-001-000123",
                null,
                null,
                LocalDate.of(2025, 1, 15),
                "Obs"
        );
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));
        when(facturaCompraRepository.save(any(FacturaCompra.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FacturaCompraDto dto = facturaCompraService.createFactura(request);

        assertEquals(proveedor.getRuc() + "-001-000123", dto.numeroFactura());
        assertEquals("001", dto.serie());
        verify(facturaCompraValidator).validateCreate(request);
    }

    @Test
    void debeListarFacturas() {
        FacturaCompra factura = factura();
        Pageable pageable = PageRequest.of(0, 10);
        when(facturaCompraRepository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(factura)));

        Page<FacturaCompraDto> page = facturaCompraService.getFacturas(
                new FacturaCompraSearchRequest(null, null),
                pageable
        );

        assertEquals(1L, page.getTotalElements());
        assertEquals(proveedor.getRuc() + "-001-000123", page.getContent().get(0).numeroFactura());
    }

    @Test
    void debeObtenerFactura() {
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));
        when(facturaCompraRepository.findByProveedorAndNumeroFactura(proveedor, proveedor.getRuc() + "-001-000123"))
                .thenReturn(Optional.of(factura()));

        FacturaCompraDto dto = facturaCompraService.getFactura("PROV0001", proveedor.getRuc() + "-001-000123");

        assertEquals("Proveedor Uno", dto.nombreProveedor());
    }

    @Test
    void debeCrearOCrearParaCompraCuandoNoExiste() {
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));
        when(facturaCompraRepository.findByProveedorAndNumeroFactura(proveedor, proveedor.getRuc() + "-001-000123"))
                .thenReturn(Optional.empty());
        when(facturaCompraRepository.save(any(FacturaCompra.class))).thenAnswer(invocation -> {
            FacturaCompra factura = invocation.getArgument(0);
            factura.setId(10L);
            return factura;
        });

        FacturaCompra factura = facturaCompraService.obtenerOCrearParaCompra(
                "PROV0001",
                null,
                "001",
                "000123",
                LocalDate.of(2025, 1, 15)
        );

        assertEquals(proveedor.getRuc() + "-001-000123", factura.getNumeroFactura());
        assertEquals(LocalDate.of(2025, 1, 15), factura.getFechaEmision());
    }

    @Test
    void debeCompletarFechaAlEncontrarFacturaExistenteSinFecha() {
        FacturaCompra factura = factura();
        factura.setFechaEmision(null);
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.of(proveedor));
        when(facturaCompraRepository.findByProveedorAndNumeroFactura(proveedor, proveedor.getRuc() + "-001-000123"))
                .thenReturn(Optional.of(factura));
        when(facturaCompraRepository.save(any(FacturaCompra.class))).thenAnswer(invocation -> invocation.getArgument(0));

        FacturaCompra resultado = facturaCompraService.obtenerOCrearParaCompra(
                "PROV0001",
                proveedor.getRuc() + "-001-000123",
                null,
                null,
                LocalDate.of(2025, 1, 15)
        );

        assertEquals(LocalDate.of(2025, 1, 15), resultado.getFechaEmision());
    }

    @Test
    void debeFallarSiProveedorNoExiste() {
        when(proveedorRepository.findByCodigo("PROV0001")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> facturaCompraService.createFactura(new FacturaCompraCreateRequest(
                        "PROV0001",
                        proveedor.getRuc() + "-001-000123",
                        null,
                        null,
                        LocalDate.of(2025, 1, 15),
                        null
                )));
    }

    private FacturaCompra factura() {
        FacturaCompra factura = new FacturaCompra();
        factura.setId(1L);
        factura.setProveedor(proveedor);
        factura.setNumeroFactura(proveedor.getRuc() + "-001-000123");
        factura.setSerie("001");
        factura.setCorrelativo("000123");
        factura.setFechaEmision(LocalDate.of(2025, 1, 15));
        factura.setObservaciones("Obs");
        return factura;
    }

    private String rucValido(String base10) {
        int[] factores = {5, 4, 3, 2, 7, 6, 5, 4, 3, 2};
        int suma = 0;
        for (int i = 0; i < factores.length; i++) {
            suma += Character.getNumericValue(base10.charAt(i)) * factores[i];
        }

        int mod = 11 - (suma % 11);
        int digito = switch (mod) {
            case 10 -> 0;
            case 11 -> 1;
            default -> mod;
        };
        return base10 + digito;
    }
}
