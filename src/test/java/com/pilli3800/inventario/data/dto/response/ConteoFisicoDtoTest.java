package com.pilli3800.inventario.data.dto.response;

import com.pilli3800.inventario.data.models.Sede;
import com.pilli3800.inventario.data.models.Servicio;
import com.pilli3800.inventario.data.models.conteofisico.ConteoFisico;
import com.pilli3800.inventario.data.models.conteofisico.ConteoFisicoDetalle;
import com.pilli3800.inventario.data.models.enums.TipoInventarioConteo;
import com.pilli3800.inventario.data.models.item.Item;
import com.pilli3800.inventario.data.models.user.User;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ConteoFisicoDtoTest {

    @Test
    void mapeaConteoDeSedeYResumen() {
        User user = new User();
        user.setIdentUsuario("USER01");
        user.setNombres("Juan");
        user.setApellidos("Perez");

        Item item = new Item();
        item.setCodigoItem("ITM001");
        item.setNombre("Item Uno");

        ConteoFisicoDetalle detalle = new ConteoFisicoDetalle();
        detalle.setItem(item);
        detalle.setStockSistema(10L);
        detalle.setCantidadFisica(8L);
        detalle.setDiferencia(-2L);
        detalle.setObservacion("Obs");

        ConteoFisico conteo = new ConteoFisico();
        conteo.setId(10L);
        conteo.setTipoInventario(TipoInventarioConteo.SEDE);
        conteo.setFechaConteo(LocalDateTime.of(2025, 1, 10, 10, 0));
        conteo.setUsuario(user);
        conteo.setObservaciones("Observacion");
        Sede sede = new Sede();
        sede.setCodigo("SE01");
        sede.setNombre("Sede Uno");
        conteo.setSede(sede);
        conteo.getDetalles().add(detalle);

        ConteoFisicoDto dto = ConteoFisicoDto.from(conteo);
        ConteoFisicoDto resumen = ConteoFisicoDto.resumen(conteo);

        assertEquals("SE01", dto.codigoUbicacion());
        assertEquals("Sede Uno", dto.nombreUbicacion());
        assertEquals(1, dto.totalItems());
        assertEquals(1L, dto.itemsConDiscrepancia());
        assertEquals(1, dto.detalles().size());
        assertEquals("USER01", dto.codigoUsuario());
        assertEquals("Juan Perez", dto.nombreUsuario());
        assertEquals("ITM001", dto.detalles().get(0).codigoItem());

        assertEquals("SE01", resumen.codigoUbicacion());
        assertNull(resumen.detalles());
    }

    @Test
    void mapeaConteoDeServicioSinUsuario() {
        Item item = new Item();
        item.setCodigoItem("ITM002");
        item.setNombre("Item Dos");

        ConteoFisicoDetalle detalle = new ConteoFisicoDetalle();
        detalle.setItem(item);
        detalle.setStockSistema(4L);
        detalle.setCantidadFisica(4L);
        detalle.setDiferencia(0L);

        Servicio servicio = new Servicio();
        servicio.setCodigo("SERV01");
        servicio.setNombre("Servicio Uno");

        ConteoFisico conteo = new ConteoFisico();
        conteo.setTipoInventario(TipoInventarioConteo.SERVICIO);
        conteo.setServicio(servicio);
        conteo.getDetalles().add(detalle);

        ConteoFisicoDto dto = ConteoFisicoDto.from(conteo);

        assertEquals("SERV01", dto.codigoUbicacion());
        assertNull(dto.codigoUsuario());
        assertNull(dto.nombreUsuario());
    }
}
