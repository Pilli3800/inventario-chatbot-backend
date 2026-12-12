package com.pilli3800.inventario.tool.movimiento;

import com.pilli3800.inventario.data.dto.response.ItemHistorialMovimientoDto;
import com.pilli3800.inventario.data.dto.response.MovimientoInventarioDto;
import com.pilli3800.inventario.data.dto.response.general.CodigoNombreDto;
import com.pilli3800.inventario.service.ItemService;
import com.pilli3800.inventario.util.ToolResponseLimiter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.ArrayList;
import java.util.List;

@Component
@Validated
public class MovimientoTools {

    private static final int MAX_CHARS_MOVIMIENTO = 6000;
    private static final String TEXTO_TRANSFERIDO_DESDE = "El item fue transferido desde la sede ";
    private static final String TEXTO_TRANSFERIDO_HACIA = " hacia la sede ";
    private static final String TEXTO_PARA_LA_CUADRILLA = " para la cuadrilla ";

    private final ItemService itemService;
    private final String baseUrlFrontend;

    public MovimientoTools(
            ItemService itemService,
            @Value("${app.frontend.base-url}") String baseUrlFrontend
    ) {
        this.itemService = itemService;
        this.baseUrlFrontend = normalizarBasePublica(baseUrlFrontend);
    }

    @Tool(description = """
            Obtiene solo el ultimo movimiento de un item por su codigo exacto.
            Usala cuando el usuario pregunte por el ultimo movimiento de un codigoItem.
            """)
    @PreAuthorize("isAuthenticated() and !hasRole('JEFE_CUADRILLA')")
    public String obtenerUltimoMovimientoPorCodigoItem(@NotBlank @Size(max = 50) String codigoItem) {
        MovimientoInventarioDto ultimoMovimiento = itemService.getUltimoMovimientoItem(codigoItem);
        String enlaceDetalle = construirUrlMovimiento(ultimoMovimiento.id());

        return ToolResponseLimiter.limit("""
                El ultimo movimiento del item %s (%s) fue una %s.
                Se movieron %d unidad(es).
                %s
                Lo registro el usuario %s el %s.
                Puedes ver el detalle aqui: %s
                """.formatted(
                ultimoMovimiento.nombreItem(),
                ultimoMovimiento.codigoItem(),
                ultimoMovimiento.tipoMovimiento().toLowerCase(),
                ultimoMovimiento.cantidad(),
                describirUbicacionMovimiento(ultimoMovimiento),
                ultimoMovimiento.usuario(),
                ultimoMovimiento.fechaMovimiento(),
                enlaceDetalle
        ), MAX_CHARS_MOVIMIENTO, "[Hay mas detalles disponibles en el enlace del movimiento.]");
    }

    @Tool(description = """
            Obtiene el historial reciente de movimientos de un item por su codigo exacto.
            Usala cuando el usuario quiera ver el historial de un codigoItem.
            """)
    @PreAuthorize("isAuthenticated() and !hasRole('JEFE_CUADRILLA')")
    public String obtenerHistorialMovimientoPorCodigoItem(@NotBlank @Size(max = 50) String codigoItem) {
        List<ItemHistorialMovimientoDto> historial = itemService.getHistorialItem(codigoItem);

        if (historial.isEmpty()) {
            return "No se encontraron movimientos para el item " + codigoItem + ".";
        }

        List<ItemHistorialMovimientoDto> ultimosMovimientos = historial.stream()
                .limit(5)
                .toList();

        ItemHistorialMovimientoDto primerMovimiento = ultimosMovimientos.getFirst();

        List<String> movimientosFormateados = new ArrayList<>();
        for (int i = 0; i < ultimosMovimientos.size(); i++) {
            movimientosFormateados.add(
                    formatearMovimientoHistorial(ultimosMovimientos.get(i), i + 1)
            );
        }

        String resumen = historial.size() > ultimosMovimientos.size()
                ? "Se muestran los 5 movimientos mas recientes. Para consultar movimientos anteriores, revisa el kardex del item."
                : "Se muestran todos los movimientos registrados.";
        String titulo = ultimosMovimientos.size() == 5
                ? "**Los 5 movimientos mas recientes del item " + primerMovimiento.codigoItem() + "**"
                : "**Movimientos mas recientes del item " + primerMovimiento.codigoItem() + "**";

        return ToolResponseLimiter.limit(titulo
                + System.lineSeparator()
                + System.lineSeparator()
                + String.join(System.lineSeparator() + System.lineSeparator(), movimientosFormateados)
                + System.lineSeparator()
                + System.lineSeparator()
                + resumen, MAX_CHARS_MOVIMIENTO,
                "... y hay mas movimientos. Consulta el detalle para continuar.");
    }

    private String describirUbicacionMovimiento(MovimientoInventarioDto movimiento) {
        return switch (movimiento.tipoMovimiento()) {
            case "ENTRADA", "COMPRA" ->
                    "El item ingreso a la sede " + valorOmitible(movimiento.sedeDestino()) + ".";
            case "SALIDA" ->
                    "El item salio de la sede " + valorOmitible(movimiento.sedeOrigen())
                            + " para la cuadrilla " + valorOmitible(movimiento.codigoCuadrilla()) + ".";
            case "TRANSFERENCIA" ->
                    TEXTO_TRANSFERIDO_DESDE + valorOmitible(movimiento.sedeOrigen())
                            + TEXTO_TRANSFERIDO_HACIA + valorOmitible(movimiento.sedeDestino()) + ".";
            case "TRANSFERENCIA_SERVICIO" ->
                    TEXTO_TRANSFERIDO_DESDE + valorOmitible(movimiento.sedeOrigen())
                            + " hacia el servicio " + valorServicio(movimiento.servicio()) + ".";
            case "SALIDA_CUADRILLA" ->
                    "El item salio del servicio " + valorServicio(movimiento.servicio())
                            + TEXTO_PARA_LA_CUADRILLA + valorOmitible(movimiento.codigoCuadrilla()) + ".";
            case "RETORNO_A_SEDE" ->
                    "El item retorno desde el servicio " + valorServicio(movimiento.servicio())
                            + TEXTO_TRANSFERIDO_HACIA + valorOmitible(movimiento.sedeDestino()) + ".";
            case "DEVOLUCION" ->
                    "El item fue devuelto por la cuadrilla " + valorOmitible(movimiento.codigoCuadrilla())
                            + " al servicio " + valorServicio(movimiento.servicio()) + ".";
            case "AJUSTE" ->
                    "El item tuvo un ajuste administrativo en "
                            + describirDestinoAjuste(movimiento.sedeDestino(), movimiento.servicio()) + ".";
            default ->
                    "El movimiento fue registrado sin una descripcion de ubicacion disponible.";
        };
    }

    private String describirUbicacionMovimiento(ItemHistorialMovimientoDto movimiento) {
        return switch (movimiento.tipoMovimiento()) {
            case "ENTRADA", "COMPRA" ->
                    "El item ingreso a la sede " + valorOmitible(movimiento.sedeDestino()) + ".";
            case "SALIDA" ->
                    "El item salio de la sede " + valorOmitible(movimiento.sedeOrigen())
                            + " para la cuadrilla " + valorOmitible(movimiento.codigoCuadrilla()) + ".";
            case "TRANSFERENCIA" ->
                    "El item fue transferido desde la sede " + valorOmitible(movimiento.sedeOrigen())
                            + " hacia la sede " + valorOmitible(movimiento.sedeDestino()) + ".";
            case "TRANSFERENCIA_SERVICIO" ->
                    "El item fue transferido desde la sede " + valorOmitible(movimiento.sedeOrigen())
                            + " hacia el servicio " + valorServicio(movimiento.servicio()) + ".";
            case "SALIDA_CUADRILLA" ->
                    "El item salio del servicio " + valorServicio(movimiento.servicio())
                            + " para la cuadrilla " + valorOmitible(movimiento.codigoCuadrilla()) + ".";
            case "RETORNO_A_SEDE" ->
                    "El item retorno desde el servicio " + valorServicio(movimiento.servicio())
                            + " hacia la sede " + valorOmitible(movimiento.sedeDestino()) + ".";
            case "DEVOLUCION" ->
                    "El item fue devuelto por la cuadrilla " + valorOmitible(movimiento.codigoCuadrilla())
                            + " al servicio " + valorServicio(movimiento.servicio()) + ".";
            case "AJUSTE" ->
                    "El item tuvo un ajuste administrativo en "
                            + describirDestinoAjuste(movimiento.sedeDestino(), movimiento.servicio()) + ".";
            default ->
                    "El movimiento fue registrado sin una descripcion de ubicacion disponible.";
        };
    }

    private String describirDestinoAjuste(String sedeDestino, CodigoNombreDto servicio) {
        if (sedeDestino != null && !sedeDestino.isBlank()) {
            return "la sede " + sedeDestino;
        }
        if (servicio != null) {
            return "el servicio " + valorServicio(servicio);
        }
        return "una ubicacion no especificada";
    }

    private String valorServicio(CodigoNombreDto servicio) {
        return servicio != null
                ? servicio.codigo() + " (" + servicio.nombre() + ")"
                : "sin servicio asociado";
    }

    private String valorServicioCorto(CodigoNombreDto servicio) {
        return servicio != null ? servicio.codigo() : "sin servicio";
    }

    private String valorOmitible(String valor) {
        return valor == null || valor.isBlank()
                ? "no especificada"
                : valor;
    }

    private String formatearMovimientoHistorial(ItemHistorialMovimientoDto movimiento, int indice) {
        String enlaceDetalle = construirUrlMovimiento(movimiento.id());

        return """
                %d. **%s**: %s → %s · %d u. · %s · %s · [Ver detalles](%s)
                """.formatted(
                indice,
                movimiento.tipoMovimiento(),
                origenMovimiento(movimiento),
                destinoMovimiento(movimiento),
                movimiento.cantidad(),
                movimiento.fechaMovimiento(),
                movimiento.usuario(),
                enlaceDetalle
        ).trim();
    }

    private String origenMovimiento(ItemHistorialMovimientoDto movimiento) {
        return switch (movimiento.tipoMovimiento()) {
            case "ENTRADA", "COMPRA" -> "un proveedor o compra externa";
            case "SALIDA", "TRANSFERENCIA", "TRANSFERENCIA_SERVICIO" ->
                    movimiento.sedeOrigen() != null
                            ? "la sede " + movimiento.sedeOrigen()
                            : "el origen registrado";
            case "SALIDA_CUADRILLA" -> "el servicio " + valorServicioCorto(movimiento.servicio());
            case "RETORNO_A_SEDE" -> "el servicio " + valorServicioCorto(movimiento.servicio());
            case "DEVOLUCION" -> "la cuadrilla " + valorOmitible(movimiento.codigoCuadrilla());
            case "AJUSTE" -> "un ajuste administrativo";
            default -> "un origen no especificado";
        };
    }

    private String destinoMovimiento(ItemHistorialMovimientoDto movimiento) {
        return switch (movimiento.tipoMovimiento()) {
            case "ENTRADA", "COMPRA", "RETORNO_A_SEDE" ->
                    "la sede " + valorOmitible(movimiento.sedeDestino());
            case "SALIDA", "SALIDA_CUADRILLA" ->
                    "la cuadrilla " + valorOmitible(movimiento.codigoCuadrilla());
            case "TRANSFERENCIA" -> "la sede " + valorOmitible(movimiento.sedeDestino());
            case "TRANSFERENCIA_SERVICIO" -> "el servicio " + valorServicioCorto(movimiento.servicio());
            case "DEVOLUCION" -> "el servicio " + valorServicioCorto(movimiento.servicio());
            case "AJUSTE" -> describirDestinoAjuste(movimiento.sedeDestino(), movimiento.servicio());
            default -> "un destino no especificado";
        };
    }

    private String construirUrlMovimiento(Long movimientoId) {
        return baseUrlFrontend + "/logistica/movimientos/ver/" + movimientoId;
    }

    private String normalizarBasePublica(String basePublica) {
        if (basePublica.endsWith("/")) {
            return basePublica.substring(0, basePublica.length() - 1);
        }
        return basePublica;
    }
}
