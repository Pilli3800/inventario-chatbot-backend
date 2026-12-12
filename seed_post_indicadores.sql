-- Datos POST para los indicadores OE1, OE2 y OE3 (01/03/2026 al 31/08/2026).
-- Fuente: FICHA DE REGISTRO - LUIS ALVAREZ - copia.xlsx
-- Ejecutar primero en una base de datos de prueba y revisar los SELECT finales.
-- Conserva los catálogos existentes; solo reemplaza registros transaccionales.

BEGIN;

SET LOCAL TIME ZONE 'America/Lima';

-- Limpiar datos de medición anteriores. No elimina usuarios ni catálogos.
DELETE FROM core.ia_chat_metricas;
DELETE FROM core.chat_messages;
DELETE FROM core.chat_sessions;
DELETE FROM core.conteos_fisicos_detalle;
DELETE FROM core.conteos_fisicos;
DELETE FROM core.movimientos_inventario;
DELETE FROM core.comprobante_devolucion_firma;
DELETE FROM core.comprobante_devolucion_detalle;
DELETE FROM core.comprobante_devolucion;
DELETE FROM core.vale_salida_firma;
DELETE FROM core.vale_salida_detalle;
DELETE FROM core.vale_salida;
DELETE FROM core.solicitud_items_detalle;
DELETE FROM core.solicitud_items;

-- Ítems adicionales compatibles con el catálogo eléctrico de Arequipa.
INSERT INTO core.items (
    id_item, fc_actualizacion, fc_creacion, usu_actualizacion, usu_creacion,
    codigo_item, descripcion, enabled, nombre, observaciones, tipo, imagen_url, stock_minimo
)
SELECT nextval('core.items_id_item_seq'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM',
       v.codigo, v.descripcion, TRUE, v.nombre, v.observaciones, v.tipo, NULL, v.stock_minimo
FROM (VALUES
    ('ITEM0021', 'Cable preensamblado para redes de baja tensión', 'Cable Preensamblado BT 3x25+16mm²', 'Distribución aérea urbana', 'MATERIAL', 40),
    ('ITEM0022', 'Fusible tipo NH para protección de baja tensión', 'Fusible NH 00 63A', 'Protección de tableros y redes BT', 'MATERIAL', 20),
    ('ITEM0023', 'Seccionador portafusible para redes de baja tensión', 'Seccionador Portafusible BT', 'Mantenimiento de redes urbanas', 'EQUIPO', 5),
    ('ITEM0024', 'Guantes dieléctricos para trabajos eléctricos', 'Guantes Dieléctricos Clase 2', 'Seguridad del personal técnico', 'HERRAMIENTA', 4),
    ('ITEM0025', 'Kit portátil para puesta a tierra temporal', 'Kit de Puesta a Tierra Temporal', 'Seguridad operativa en mantenimiento', 'EQUIPO', 3),
    ('ITEM0026', 'Cono de señalización para trabajos en vía pública', 'Cono de Seguridad Vial 90cm', 'Señalización de trabajos eléctricos', 'MATERIAL', 12)
) AS v(codigo, descripcion, nombre, observaciones, tipo, stock_minimo)
WHERE NOT EXISTS (
    SELECT 1 FROM core.items i WHERE i.codigo_item = v.codigo
);

-- Stock inicial de los ítems nuevos en la sede principal S1.
INSERT INTO core.inventario_sedes (
    id_inventario_sede, fc_actualizacion, fc_creacion, usu_actualizacion, usu_creacion,
    stock, item_id, sede_id
)
SELECT nextval('core.inventario_sedes_id_inventario_sede_seq'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM',
       v.stock, i.id_item, s.id_sede
FROM (VALUES
    ('ITEM0021', 85), ('ITEM0022', 32), ('ITEM0023', 8),
    ('ITEM0024', 6), ('ITEM0025', 5), ('ITEM0026', 28)
) AS v(codigo, stock)
JOIN core.items i ON i.codigo_item = v.codigo
JOIN core.sedes s ON s.codigo = 'S1'
WHERE NOT EXISTS (
    SELECT 1
    FROM core.inventario_sedes inv
    WHERE inv.item_id = i.id_item AND inv.sede_id = s.id_sede
);

-- Stock inicial de los ítems evaluados en los servicios operativos.
INSERT INTO core.inventarios_servicio (
    id, fc_actualizacion, fc_creacion, usu_actualizacion, usu_creacion,
    stock_actual, item_id, servicio_id
)
SELECT nextval('core.inventarios_servicio_id_seq'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
       'SYSTEM', 'SYSTEM', 35 + ((i.id_item + s.id_servicio) % 35), i.id_item, s.id_servicio
FROM core.items i
CROSS JOIN core.servicios s
WHERE i.codigo_item IN (
    'ITEM0001','ITEM0002','ITEM0003','ITEM0004','ITEM0005','ITEM0006',
    'ITEM0007','ITEM0008','ITEM0009','ITEM0010','ITEM0021','ITEM0022',
    'ITEM0023','ITEM0024','ITEM0025','ITEM0026'
)
AND NOT EXISTS (
    SELECT 1
    FROM core.inventarios_servicio inv
    WHERE inv.item_id = i.id_item AND inv.servicio_id = s.id_servicio
);

-- Facturas de compra usadas por los movimientos COMPRA del periodo.
-- Los proveedores son reales; los comprobantes tienen formato de prueba y no son válidos tributariamente.
UPDATE core.proveedores
SET nombre = 'PROMOTORES ELECTRICOS S A',
    ruc = '20100084172',
    telefono = '7125555',
    email = 'ventas@promelsa.com.pe',
    observaciones = 'PROMELSA - materiales y soluciones eléctricas'
WHERE id_proveedor = 1;

UPDATE core.proveedores
SET nombre = 'SONEPAR PERU S.A.C.',
    ruc = '20111740438',
    telefono = '968608104',
    email = 'ventasarequipa@sonepar.pe',
    observaciones = 'Distribuidor de materiales eléctricos - tienda Arequipa'
WHERE id_proveedor = 2;

DELETE FROM core.facturas_compra
WHERE documento_referencia LIKE 'OC-2026-%'
   OR numero_factura LIKE 'PRUEBA-2026-%';
CREATE TEMP TABLE tmp_facturas_compra (
    posicion integer PRIMARY KEY,
    id_factura bigint NOT NULL,
    numero_factura varchar(50) NOT NULL
) ON COMMIT DROP;

WITH facturas AS (
    INSERT INTO core.facturas_compra (
        id_factura_compra, fc_actualizacion, fc_creacion,
        usu_actualizacion, usu_creacion, documento_referencia,
        fecha_emision, numero_factura, observaciones, proveedor_id,
        correlativo, serie
    )
    SELECT nextval('core.facturas_compra_id_factura_compra_seq'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
           'SYSTEM', 'SYSTEM', v.documento, v.fecha,
           v.serie || '-' || lpad(v.correlativo_num::text, 8, '0'),
           'DATOS DE PRUEBA - comprobante no válido tributariamente', v.proveedor,
           v.correlativo_num::text, v.serie
    FROM (
        SELECT d.*,
               COALESCE((
                   SELECT MAX(NULLIF(fc.correlativo, '')::bigint)
                   FROM core.facturas_compra fc
                   WHERE fc.proveedor_id = d.proveedor
                     AND fc.serie = d.serie
               ), 26000)
               + row_number() OVER (
                   PARTITION BY d.proveedor, d.serie
                   ORDER BY d.fecha, d.documento
               ) AS correlativo_num
        FROM (VALUES
            ('OC-2026-001', DATE '2026-03-02', 1, 'F001'),
            ('OC-2026-002', DATE '2026-04-07', 2, 'F001'),
            ('OC-2026-003', DATE '2026-05-12', 1, 'F001'),
            ('OC-2026-004', DATE '2026-06-16', 2, 'F001'),
            ('OC-2026-005', DATE '2026-07-21', 1, 'F001'),
            ('OC-2026-006', DATE '2026-08-18', 2, 'F001')
        ) AS d(documento, fecha, proveedor, serie)
    ) AS v
    RETURNING id_factura_compra, numero_factura
)
INSERT INTO tmp_facturas_compra (posicion, id_factura, numero_factura)
SELECT row_number() OVER (ORDER BY f.numero_factura)::integer,
       f.id_factura_compra, f.numero_factura
FROM facturas f;

CREATE TEMP TABLE tmp_post_indicadores (
    fecha date PRIMARY KEY,
    consultas integer NOT NULL,
    tiempo_total_min numeric(10,2) NOT NULL,
    stock_sistema bigint NOT NULL,
    stock_fisico bigint NOT NULL,
    movimientos_totales integer NOT NULL,
    movimientos_completos integer NOT NULL
) ON COMMIT DROP;

INSERT INTO tmp_post_indicadores VALUES
    ('2026-03-02', 55, 8.83, 520, 536, 55, 53),
    ('2026-03-03', 34, 7.92, 528, 543, 34, 32),
    ('2026-03-04', 26, 7.51, 535, 548, 26, 25),
    ('2026-03-05', 25, 7.44, 540, 556, 25, 24),
    ('2026-03-06', 31, 7.81, 550, 565, 31, 29),
    ('2026-03-07', 34, 7.98, 545, 558, 34, 33),
    ('2026-03-09', 44, 8.45, 552, 565, 44, 42),
    ('2026-03-10', 29, 7.66, 558, 574, 29, 28),
    ('2026-03-11', 27, 7.55, 565, 580, 27, 26),
    ('2026-03-12', 26, 7.48, 570, 588, 26, 25),
    ('2026-03-13', 31, 7.84, 575, 589, 31, 29),
    ('2026-03-14', 26, 7.52, 568, 582, 26, 25),
    ('2026-03-16', 46, 8.57, 580, 596, 46, 44),
    ('2026-03-17', 30, 7.76, 585, 598, 30, 29),
    ('2026-03-18', 28, 7.62, 590, 606, 28, 27),
    ('2026-03-19', 27, 7.58, 592, 607, 27, 26),
    ('2026-03-20', 33, 7.89, 595, 613, 33, 31),
    ('2026-03-21', 36, 8.06, 588, 603, 36, 34),
    ('2026-03-23', 43, 8.42, 575, 587, 43, 41),
    ('2026-03-24', 29, 7.71, 580, 594, 29, 28),
    ('2026-03-25', 34, 8.01, 586, 602, 34, 32),
    ('2026-03-26', 27, 7.57, 590, 605, 27, 26),
    ('2026-03-27', 32, 7.86, 598, 615, 32, 30),
    ('2026-03-28', 35, 8.04, 592, 605, 35, 33),
    ('2026-03-30', 41, 8.33, 600, 618, 41, 39),
    ('2026-03-31', 28, 7.64, 596, 611, 28, 27),
    ('2026-04-01', 29, 5.01, 607, 624, 58, 55),
    ('2026-04-04', 39, 8.62, 604, 621, 50, 48),
    ('2026-04-06', 29, 7.11, 596, 613, 39, 37),
    ('2026-04-07', 46, 12.27, 596, 611, 38, 36),
    ('2026-04-08', 26, 7.33, 605, 621, 54, 51),
    ('2026-04-09', 26, 6.84, 600, 618, 43, 41),
    ('2026-04-10', 28, 7.08, 602, 621, 53, 51),
    ('2026-04-11', 52, 11.75, 607, 623, 36, 34),
    ('2026-04-13', 28, 6.94, 599, 613, 51, 48),
    ('2026-04-14', 27, 6.15, 604, 617, 59, 56),
    ('2026-04-15', 31, 6.54, 596, 610, 41, 39),
    ('2026-04-16', 33, 8.89, 591, 606, 40, 38),
    ('2026-04-17', 34, 9.18, 586, 601, 30, 29),
    ('2026-04-18', 27, 5.11, 590, 606, 28, 27),
    ('2026-04-20', 25, 5.98, 587, 602, 50, 48),
    ('2026-04-21', 47, 12.22, 592, 607, 49, 47),
    ('2026-04-22', 55, 13.70, 587, 604, 36, 35),
    ('2026-04-23', 35, 6.42, 592, 607, 35, 34),
    ('2026-04-24', 30, 7.62, 599, 615, 52, 49),
    ('2026-04-25', 31, 7.21, 608, 624, 29, 28),
    ('2026-04-27', 28, 6.80, 605, 620, 50, 48),
    ('2026-04-28', 26, 6.31, 612, 626, 34, 32),
    ('2026-04-29', 28, 7.08, 619, 635, 38, 36),
    ('2026-04-30', 44, 12.97, 624, 642, 53, 50),
    ('2026-05-02', 39, 9.56, 621, 635, 52, 50),
    ('2026-05-04', 28, 5.14, 626, 640, 31, 30),
    ('2026-05-05', 28, 5.26, 631, 645, 37, 36),
    ('2026-05-06', 26, 7.07, 636, 650, 37, 36),
    ('2026-05-07', 35, 6.95, 628, 647, 37, 36),
    ('2026-05-08', 32, 9.51, 633, 651, 33, 32),
    ('2026-05-09', 48, 11.82, 638, 652, 40, 38),
    ('2026-05-11', 32, 9.15, 635, 654, 54, 52),
    ('2026-05-12', 25, 6.95, 637, 657, 33, 32),
    ('2026-05-13', 27, 7.02, 629, 646, 29, 28),
    ('2026-05-14', 30, 8.23, 626, 645, 45, 43),
    ('2026-05-15', 27, 4.95, 621, 638, 35, 34),
    ('2026-05-16', 35, 9.95, 626, 644, 44, 42),
    ('2026-05-18', 28, 7.35, 623, 638, 29, 28),
    ('2026-05-19', 27, 7.13, 630, 648, 42, 40),
    ('2026-05-20', 37, 9.99, 634, 648, 46, 44),
    ('2026-05-21', 25, 4.00, 643, 659, 48, 47),
    ('2026-05-22', 28, 7.78, 647, 665, 53, 51),
    ('2026-05-23', 26, 7.33, 642, 658, 35, 35),
    ('2026-05-25', 34, 8.25, 634, 654, 32, 31),
    ('2026-05-26', 25, 6.41, 634, 652, 44, 42),
    ('2026-05-27', 46, 11.77, 639, 657, 58, 56),
    ('2026-05-28', 50, 12.79, 643, 659, 37, 36),
    ('2026-05-29', 34, 8.94, 648, 667, 41, 39),
    ('2026-05-30', 35, 9.48, 643, 658, 60, 58),
    ('2026-06-01', 34, 9.45, 635, 652, 54, 52),
    ('2026-06-02', 33, 9.40, 637, 656, 53, 52),
    ('2026-06-03', 39, 9.27, 634, 650, 40, 38),
    ('2026-06-04', 31, 8.27, 629, 645, 53, 51),
    ('2026-06-05', 28, 6.19, 624, 639, 30, 29),
    ('2026-06-06', 37, 10.10, 629, 646, 35, 34),
    ('2026-06-08', 37, 9.73, 638, 657, 28, 27),
    ('2026-06-09', 25, 6.35, 630, 647, 48, 48),
    ('2026-06-10', 28, 6.49, 625, 642, 54, 53),
    ('2026-06-11', 26, 4.92, 617, 635, 37, 36),
    ('2026-06-12', 26, 6.42, 619, 636, 44, 42),
    ('2026-06-13', 31, 8.98, 623, 639, 44, 43),
    ('2026-06-15', 29, 7.54, 630, 647, 43, 42),
    ('2026-06-16', 29, 7.42, 635, 654, 49, 48),
    ('2026-06-17', 26, 4.95, 630, 645, 41, 40),
    ('2026-06-18', 39, 7.77, 625, 643, 28, 27),
    ('2026-06-19', 27, 5.99, 627, 642, 34, 33),
    ('2026-06-20', 42, 9.92, 636, 650, 46, 45),
    ('2026-06-22', 27, 7.34, 636, 653, 48, 47),
    ('2026-06-23', 41, 10.94, 636, 653, 41, 40),
    ('2026-06-24', 33, 9.81, 638, 652, 28, 28),
    ('2026-06-25', 28, 7.22, 642, 661, 58, 57),
    ('2026-06-26', 45, 10.21, 634, 653, 54, 53),
    ('2026-06-27', 29, 8.00, 636, 652, 36, 35),
    ('2026-06-30', 29, 8.12, 633, 650, 43, 41),
    ('2026-07-01', 26, 6.31, 640, 655, 29, 28),
    ('2026-07-02', 30, 8.59, 640, 660, 56, 54),
    ('2026-07-03', 25, 4.45, 640, 654, 38, 37),
    ('2026-07-04', 45, 11.38, 649, 665, 34, 33),
    ('2026-07-06', 32, 9.11, 651, 669, 57, 57),
    ('2026-07-07', 25, 5.42, 655, 671, 32, 31),
    ('2026-07-08', 25, 6.78, 659, 674, 40, 39),
    ('2026-07-09', 39, 7.74, 664, 682, 32, 31),
    ('2026-07-10', 30, 5.68, 669, 687, 34, 33),
    ('2026-07-11', 26, 6.87, 669, 686, 60, 59),
    ('2026-07-13', 37, 10.99, 673, 691, 42, 41),
    ('2026-07-14', 28, 8.15, 675, 693, 43, 42),
    ('2026-07-15', 43, 12.73, 667, 685, 47, 46),
    ('2026-07-16', 40, 6.40, 676, 694, 40, 39),
    ('2026-07-17', 33, 9.44, 671, 689, 41, 40),
    ('2026-07-18', 43, 10.66, 666, 687, 56, 56),
    ('2026-07-20', 27, 6.64, 658, 678, 57, 56),
    ('2026-07-21', 25, 6.73, 660, 680, 39, 38),
    ('2026-07-22', 30, 8.19, 669, 685, 40, 39),
    ('2026-07-24', 36, 10.05, 678, 697, 38, 37),
    ('2026-07-25', 27, 6.62, 685, 706, 57, 56),
    ('2026-07-27', 30, 8.34, 694, 712, 52, 51),
    ('2026-07-30', 34, 6.77, 699, 718, 60, 60),
    ('2026-07-31', 28, 5.30, 701, 719, 33, 32),
    ('2026-08-01', 40, 10.45, 698, 717, 39, 38),
    ('2026-08-03', 29, 7.37, 695, 716, 54, 53),
    ('2026-08-04', 31, 5.38, 695, 715, 46, 45),
    ('2026-08-05', 33, 7.82, 697, 718, 59, 59),
    ('2026-08-07', 31, 8.83, 704, 721, 40, 39),
    ('2026-08-08', 29, 5.78, 709, 728, 29, 28),
    ('2026-08-10', 50, 14.74, 718, 737, 44, 43),
    ('2026-08-11', 27, 7.74, 723, 742, 35, 34),
    ('2026-08-12', 33, 6.37, 723, 739, 36, 35),
    ('2026-08-13', 28, 6.88, 732, 755, 60, 59),
    ('2026-08-14', 30, 5.23, 729, 748, 45, 45),
    ('2026-08-17', 30, 6.78, 734, 750, 51, 50),
    ('2026-08-18', 31, 8.60, 739, 760, 31, 30),
    ('2026-08-19', 41, 11.07, 736, 759, 37, 36),
    ('2026-08-20', 25, 7.12, 731, 749, 40, 39),
    ('2026-08-21', 25, 4.73, 731, 753, 49, 48),
    ('2026-08-22', 41, 8.89, 723, 741, 34, 33),
    ('2026-08-24', 31, 8.66, 725, 742, 39, 39),
    ('2026-08-25', 30, 6.36, 730, 753, 45, 44),
    ('2026-08-26', 43, 9.32, 725, 744, 43, 42),
    ('2026-08-27', 34, 9.45, 727, 748, 41, 40),
    ('2026-08-28', 40, 9.11, 734, 751, 29, 28),
    ('2026-08-29', 50, 14.57, 739, 760, 46, 45),
    ('2026-08-31', 35, 10.37, 731, 749, 55, 55);

-- OE1: una fila por consulta, con tiempos que suman exactamente el total de la ficha.
WITH consultas AS (
    SELECT p.*, g.n,
           sum(CASE WHEN g.n = 1 OR g.n % 17 IN (4, 10, 0) THEN 1 ELSE 0 END)
               OVER (PARTITION BY p.fecha ORDER BY g.n) AS sesion_n,
           round(p.tiempo_total_min * 60000)::bigint AS total_ms
    FROM tmp_post_indicadores p
    CROSS JOIN LATERAL generate_series(1, p.consultas) AS g(n)
)
INSERT INTO core.ia_chat_metricas (
    id_ia_chat_metrica, fc_actualizacion, fc_creacion, usu_actualizacion, usu_creacion,
    exitosa, fecha_consulta, longitud_mensaje, longitud_respuesta,
    mensaje_error, session_id, usuario, tiempo_respuesta_ms
)
SELECT nextval('core.ia_chat_metricas_id_ia_chat_metrica_seq'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM',
       c.n % 17 <> 0,
       c.fecha::timestamp + ((c.n - 1) * interval '8 minutes'),
       28 + (c.n % 35),
       180 + (c.n % 85),
       CASE WHEN c.n % 17 <> 0 THEN NULL
            ELSE CASE c.n % 3
                WHEN 0 THEN 'Tiempo de espera agotado al consultar el inventario'
                WHEN 1 THEN 'No se pudo procesar la consulta del asistente'
                ELSE 'Servicio temporalmente no disponible'
            END
       END,
       md5(c.fecha::text || '-sesion-' || c.sesion_n::text),
       (ARRAY[
           'USER005', 'USER006', 'USER007', 'USER008', 'USER009',
           'USER005', 'USER006', 'USER007', 'USER008', 'USER009',
           'USER002', 'USER002', 'USER001', 'USER001', 'USER004'
       ])[1 + ((extract(doy FROM c.fecha)::integer + c.sesion_n::integer) % 15)],
       (c.total_ms / c.consultas)
       + CASE WHEN c.n <= (c.total_ms % c.consultas) THEN 1 ELSE 0 END
FROM consultas c;

-- OE2: un conteo diario en la sede principal, repartido entre ítems del catálogo.
CREATE TEMP TABLE tmp_conteos (fecha date PRIMARY KEY, id_conteo bigint) ON COMMIT DROP;

WITH nuevos AS (
    INSERT INTO core.conteos_fisicos (
        id_conteo_fisico, fc_actualizacion, fc_creacion, usu_actualizacion, usu_creacion,
        fecha_conteo, observaciones, tipo_inventario, sede_id, servicio_id, usuario_id
    )
    SELECT nextval('core.conteos_fisicos_id_conteo_fisico_seq'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM',
           p.fecha::timestamp + interval '16 hours',
           'Verificación diaria de stock en sede principal',
           'SEDE', s.id_sede, NULL, 2
    FROM tmp_post_indicadores p
    JOIN core.sedes s ON s.codigo = 'S1'
    RETURNING id_conteo_fisico, fecha_conteo::date
)
INSERT INTO tmp_conteos (fecha, id_conteo)
SELECT fecha_conteo, id_conteo_fisico FROM nuevos;

CREATE TEMP TABLE tmp_pesos (
    posicion integer PRIMARY KEY,
    codigo_item varchar(50) NOT NULL,
    peso numeric(5,4) NOT NULL
) ON COMMIT DROP;

INSERT INTO tmp_pesos VALUES
    (1, 'ITEM0001', 0.2000),
    (2, 'ITEM0002', 0.1500),
    (3, 'ITEM0004', 0.1500),
    (4, 'ITEM0007', 0.1200),
    (5, 'ITEM0009', 0.1000),
    (6, 'ITEM0010', 0.1000),
    (7, 'ITEM0021', 0.0800),
    (8, 'ITEM0022', 0.0600),
    (9, 'ITEM0023', 0.0400);

WITH base AS (
    SELECT p.fecha, c.id_conteo, p.stock_sistema, p.stock_fisico,
           w.posicion, w.peso, i.id_item
    FROM tmp_post_indicadores p
    JOIN tmp_conteos c ON c.fecha = p.fecha
    CROSS JOIN tmp_pesos w
    JOIN core.items i ON i.codigo_item = w.codigo_item
),
asignado AS (
    SELECT b.*,
           CASE
               WHEN b.posicion < 9 THEN floor(b.stock_sistema * b.peso)::bigint
               ELSE b.stock_sistema
                    - sum(CASE WHEN b.posicion < 9 THEN floor(b.stock_sistema * b.peso)::bigint ELSE 0 END)
                      OVER (PARTITION BY b.fecha)
           END AS stock_sistema_item,
           CASE
               WHEN b.posicion < 9 THEN floor(b.stock_fisico * b.peso)::bigint
               ELSE b.stock_fisico
                    - sum(CASE WHEN b.posicion < 9 THEN floor(b.stock_fisico * b.peso)::bigint ELSE 0 END)
                      OVER (PARTITION BY b.fecha)
           END AS stock_fisico_item
    FROM base b
)
INSERT INTO core.conteos_fisicos_detalle (
    id_conteo_fisico_detalle, cantidad_fisica, diferencia, observacion, stock_sistema, conteo_id, item_id
)
SELECT nextval('core.conteos_fisicos_detalle_id_conteo_fisico_detalle_seq'),
       a.stock_fisico_item,
       a.stock_fisico_item - a.stock_sistema_item,
       CASE
           WHEN a.stock_fisico_item = a.stock_sistema_item THEN 'Sin diferencia'
           ELSE 'Diferencia detectada durante el conteo físico'
       END,
       a.stock_sistema_item,
       a.id_conteo,
       a.id_item
FROM asignado a;

-- OE3: movimientos diarios con trazabilidad completa o incompleta según la ficha.
-- Solicitudes de retiro realizadas por los jefes de las cuadrillas.
CREATE TEMP TABLE tmp_solicitudes (
    rn integer PRIMARY KEY,
    id_solicitud bigint NOT NULL,
    fecha date NOT NULL,
    estado varchar(30) NOT NULL
) ON COMMIT DROP;

CREATE TEMP TABLE tmp_solicitud_patrones (
    patron integer PRIMARY KEY,
    item_a varchar(50) NOT NULL,
    item_b varchar(50) NOT NULL
) ON COMMIT DROP;

INSERT INTO tmp_solicitud_patrones VALUES
    (0, 'ITEM0001', 'ITEM0002'),
    (1, 'ITEM0004', 'ITEM0007'),
    (2, 'ITEM0009', 'ITEM0010'),
    (3, 'ITEM0021', 'ITEM0022'),
    (4, 'ITEM0003', 'ITEM0008'),
    (5, 'ITEM0023', 'ITEM0024'),
    (6, 'ITEM0005', 'ITEM0016'),
    (7, 'ITEM0025', 'ITEM0026');

WITH numeradas AS (
    SELECT p.*, row_number() OVER (ORDER BY p.fecha)::integer AS rn
    FROM tmp_post_indicadores p
), seleccionadas AS (
    SELECT n.*,
           ((n.rn - 1) % 6) + 1 AS cuadrilla_id,
           CASE
               WHEN n.rn % 10 IN (1, 2) THEN 'RECHAZADA'
               WHEN n.rn % 10 IN (3, 4) THEN 'PENDIENTE'
               WHEN n.rn % 10 = 5 THEN 'APROBADA'
               WHEN n.rn % 10 = 6 THEN 'ENTREGADO'
               WHEN n.rn % 10 = 7 THEN 'DEVUELTA'
               ELSE 'CERRADA_SIN_DEVOLUCION'
           END AS estado
    FROM numeradas n
    WHERE n.rn % 4 = 1
), insertadas AS (
    INSERT INTO core.solicitud_items (
        id_solicitud_items, fc_actualizacion, fc_creacion,
        usu_actualizacion, usu_creacion, estado,
        fecha_aprobacion, fecha_entrega, observaciones,
        observaciones_aprobacion, observaciones_entrega,
        cuadrilla_id, sede_origen_id, solicitante_id,
        usuario_aprobacion_id, usuario_entrega_id, usuario_rechazo_id,
        fecha_cierre, fecha_devolucion, observaciones_cierre,
        observaciones_devolucion, usuario_cierre_id, usuario_devolucion_id,
        servicio_origen_id
    )
    SELECT nextval('core.solicitud_items_id_solicitud_items_seq'),
           s.fecha::timestamp + CASE
               WHEN s.estado = 'PENDIENTE' THEN interval '7 hours 30 minutes'
               ELSE interval '1 day 16 hours'
           END,
           s.fecha::timestamp + interval '7 hours 30 minutes',
           CASE WHEN s.estado = 'PENDIENTE' THEN u.ident_usuario ELSE 'USER002' END,
           u.ident_usuario,
           s.estado,
           CASE WHEN s.estado IN ('RECHAZADA', 'APROBADA', 'ENTREGADO', 'DEVUELTA', 'CERRADA_SIN_DEVOLUCION')
                THEN s.fecha::timestamp + interval '1 day 10 hours' END,
           CASE WHEN s.estado IN ('ENTREGADO', 'DEVUELTA', 'CERRADA_SIN_DEVOLUCION')
                THEN s.fecha::timestamp + interval '2 days 15 hours' END,
           'Solicitud de materiales para mantenimiento de red MT/BT',
           CASE WHEN s.estado = 'RECHAZADA' THEN 'Solicitud observada por disponibilidad o priorización de stock'
                WHEN s.estado <> 'PENDIENTE' THEN 'Solicitud revisada por logística' END,
           CASE WHEN s.estado IN ('ENTREGADO', 'DEVUELTA', 'CERRADA_SIN_DEVOLUCION')
                THEN 'Material preparado y entregado a la cuadrilla' END,
           c.id_cuadrilla,
           2,
           c.jefe_cuadrilla_id,
           CASE WHEN s.estado IN ('APROBADA', 'ENTREGADO', 'DEVUELTA', 'CERRADA_SIN_DEVOLUCION') THEN 2 END,
           CASE WHEN s.estado IN ('ENTREGADO', 'DEVUELTA', 'CERRADA_SIN_DEVOLUCION') THEN 2 END,
           CASE WHEN s.estado = 'RECHAZADA' THEN 2 END,
           CASE WHEN s.estado = 'CERRADA_SIN_DEVOLUCION'
                THEN s.fecha::timestamp + interval '15 days 16 hours' END,
           CASE WHEN s.estado = 'DEVUELTA'
                THEN s.fecha::timestamp + interval '6 days 16 hours' END,
           CASE WHEN s.estado = 'CERRADA_SIN_DEVOLUCION' THEN 'Solicitud cerrada luego de confirmar el consumo del material' END,
           CASE WHEN s.estado = 'DEVUELTA' THEN 'Material sobrante devuelto por la cuadrilla' END,
           CASE WHEN s.estado = 'CERRADA_SIN_DEVOLUCION' THEN 2 END,
           CASE WHEN s.estado = 'DEVUELTA' THEN 2 END,
           c.servicio_id
    FROM seleccionadas s
    JOIN core.cuadrillas c ON c.id_cuadrilla = s.cuadrilla_id
    JOIN core.users u ON u.id = c.jefe_cuadrilla_id
    RETURNING id_solicitud_items, fc_creacion::date AS fecha, estado
)
INSERT INTO tmp_solicitudes (rn, id_solicitud, fecha, estado)
SELECT s.rn, i.id_solicitud_items, i.fecha, i.estado
FROM insertadas i
JOIN seleccionadas s ON s.fecha = i.fecha;

INSERT INTO core.solicitud_items_detalle (
    id_solicitud_items_detalle, cantidad, item_id, solicitud_id
)
SELECT nextval('core.solicitud_items_detalle_id_solicitud_items_detalle_seq'),
       2 + (s.rn % 4), ia.id_item, s.id_solicitud
FROM tmp_solicitudes s
JOIN tmp_solicitud_patrones p ON p.patron = s.rn % 8
JOIN core.items ia ON ia.codigo_item = p.item_a
UNION ALL
SELECT nextval('core.solicitud_items_detalle_id_solicitud_items_detalle_seq'),
       1 + (s.rn % 3), ib.id_item, s.id_solicitud
FROM tmp_solicitudes s
JOIN tmp_solicitud_patrones p ON p.patron = s.rn % 8
JOIN core.items ib ON ib.codigo_item = p.item_b;

-- Documentos derivados de las solicitudes: vale para cada entrega y
-- comprobante únicamente cuando la cuadrilla devuelve material.
CREATE TEMP TABLE tmp_vales (
    id_solicitud bigint PRIMARY KEY,
    id_vale bigint NOT NULL
) ON COMMIT DROP;

WITH vales AS (
    INSERT INTO core.vale_salida (
        id_vale_salida, fc_actualizacion, fc_creacion,
        usu_actualizacion, usu_creacion, solicitud_id,
        numero_vale, fecha_generacion, observaciones
    )
    SELECT nextval(pg_get_serial_sequence('core.vale_salida', 'id_vale_salida')), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP,
           'SYSTEM', 'SYSTEM', s.id_solicitud_items,
           'VS-2026-' || lpad(row_number() OVER (ORDER BY s.id_solicitud_items)::text, 5, '0'),
           s.fecha_entrega,
           CASE WHEN s.estado = 'DEVUELTA'
                THEN 'Vale de salida asociado a devolución de sobrantes'
                ELSE 'Vale de salida por entrega de materiales a cuadrilla'
           END
    FROM core.solicitud_items s
    WHERE s.estado IN ('ENTREGADO', 'DEVUELTA', 'CERRADA_SIN_DEVOLUCION')
    RETURNING id_vale_salida, solicitud_id
)
INSERT INTO tmp_vales (id_solicitud, id_vale)
SELECT solicitud_id, id_vale_salida
FROM vales;

INSERT INTO core.vale_salida_detalle (
    id_vale_salida_detalle, vale_salida_id, item_id, numero_item,
    cantidad_entregada, codigo_item_snapshot, nombre_item_snapshot,
    descripcion_item_snapshot, orden_trabajo, estado_observacion
)
SELECT nextval(pg_get_serial_sequence('core.vale_salida_detalle', 'id_vale_salida_detalle')),
       v.id_vale, d.item_id,
       row_number() OVER (PARTITION BY v.id_vale ORDER BY d.id_solicitud_items_detalle)::integer,
       d.cantidad, i.codigo_item, i.nombre, i.descripcion,
       'OT-2026-' || lpad(s.id_solicitud_items::text, 5, '0'),
       CASE WHEN s.estado = 'DEVUELTA' THEN 'Material entregado pendiente de devolución parcial'
            ELSE 'Material entregado conforme a solicitud aprobada' END
FROM tmp_vales v
JOIN core.solicitud_items s ON s.id_solicitud_items = v.id_solicitud
JOIN core.solicitud_items_detalle d ON d.solicitud_id = s.id_solicitud_items
JOIN core.items i ON i.id_item = d.item_id;

INSERT INTO core.vale_salida_firma (
    id_vale_salida_firma, vale_salida_id, rol_firma,
    codigo_usuario_snapshot, nombre_usuario_snapshot, dni_snapshot, fecha_firma
)
SELECT nextval(pg_get_serial_sequence('core.vale_salida_firma', 'id_vale_salida_firma')),
       v.id_vale, 'JEFE_CUADRILLA', u.ident_usuario,
       concat_ws(' ', u.nombres, u.apellidos), u.dni, s.fecha_entrega
FROM tmp_vales v
JOIN core.solicitud_items s ON s.id_solicitud_items = v.id_solicitud
JOIN core.cuadrillas c ON c.id_cuadrilla = s.cuadrilla_id
JOIN core.users u ON u.id = c.jefe_cuadrilla_id
UNION ALL
SELECT nextval(pg_get_serial_sequence('core.vale_salida_firma', 'id_vale_salida_firma')),
       v.id_vale, 'LOGISTICA', u.ident_usuario,
       concat_ws(' ', u.nombres, u.apellidos), u.dni, s.fecha_entrega
FROM tmp_vales v
JOIN core.solicitud_items s ON s.id_solicitud_items = v.id_solicitud
JOIN core.users u ON u.ident_usuario = 'USER002';

CREATE TEMP TABLE tmp_devoluciones (
    id_solicitud bigint PRIMARY KEY,
    id_comprobante bigint NOT NULL
) ON COMMIT DROP;

WITH comprobantes AS (
    INSERT INTO core.comprobante_devolucion (
        id_comprobante_devolucion, fc_actualizacion, fc_creacion,
        usu_actualizacion, usu_creacion, solicitud_id,
        numero_comprobante, fecha_generacion, observaciones
    )
    SELECT nextval(pg_get_serial_sequence('core.comprobante_devolucion', 'id_comprobante_devolucion')),
           CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM',
           s.id_solicitud_items,
           'CD-2026-' || lpad(row_number() OVER (ORDER BY s.id_solicitud_items)::text, 5, '0'),
           s.fecha_devolucion,
           'Comprobante de devolución de material sobrante de cuadrilla'
    FROM core.solicitud_items s
    WHERE s.estado = 'DEVUELTA'
    RETURNING id_comprobante_devolucion, solicitud_id
)
INSERT INTO tmp_devoluciones (id_solicitud, id_comprobante)
SELECT solicitud_id, id_comprobante_devolucion
FROM comprobantes;

INSERT INTO core.comprobante_devolucion_detalle (
    id_comprobante_devolucion_detalle, comprobante_devolucion_id, item_id,
    numero_item, cantidad_devuelta, codigo_item_snapshot, nombre_item_snapshot,
    descripcion_item_snapshot, estado_observacion
)
SELECT nextval(pg_get_serial_sequence('core.comprobante_devolucion_detalle', 'id_comprobante_devolucion_detalle')),
       dcv.id_comprobante, d.item_id,
       row_number() OVER (PARTITION BY dcv.id_comprobante ORDER BY d.id_solicitud_items_detalle)::integer,
       CASE WHEN d.id_solicitud_items_detalle % 2 = 0 THEN d.cantidad
            ELSE GREATEST(1, d.cantidad - 1) END,
       i.codigo_item, i.nombre, i.descripcion,
       CASE WHEN d.id_solicitud_items_detalle % 2 = 0 THEN 'Devuelto en buen estado'
            ELSE 'Devuelto con consumo parcial en campo' END
FROM tmp_devoluciones dcv
JOIN core.solicitud_items_detalle d ON d.solicitud_id = dcv.id_solicitud
JOIN core.items i ON i.id_item = d.item_id;

INSERT INTO core.comprobante_devolucion_firma (
    id_comprobante_devolucion_firma, comprobante_devolucion_id, rol_firma,
    codigo_usuario_snapshot, nombre_usuario_snapshot, dni_snapshot, fecha_firma
)
SELECT nextval(pg_get_serial_sequence('core.comprobante_devolucion_firma', 'id_comprobante_devolucion_firma')),
       dcv.id_comprobante, 'JEFE_CUADRILLA', u.ident_usuario,
       concat_ws(' ', u.nombres, u.apellidos), u.dni, s.fecha_devolucion
FROM tmp_devoluciones dcv
JOIN core.solicitud_items s ON s.id_solicitud_items = dcv.id_solicitud
JOIN core.cuadrillas c ON c.id_cuadrilla = s.cuadrilla_id
JOIN core.users u ON u.id = c.jefe_cuadrilla_id
UNION ALL
SELECT nextval(pg_get_serial_sequence('core.comprobante_devolucion_firma', 'id_comprobante_devolucion_firma')),
       dcv.id_comprobante, 'LOGISTICA', u.ident_usuario,
       concat_ws(' ', u.nombres, u.apellidos), u.dni, s.fecha_devolucion
FROM tmp_devoluciones dcv
JOIN core.solicitud_items s ON s.id_solicitud_items = dcv.id_solicitud
JOIN core.users u ON u.ident_usuario = 'USER002';

WITH inventarios AS (
    SELECT inv.id_inventario_sede, inv.item_id,
           row_number() OVER (ORDER BY i.codigo_item) AS posicion
    FROM core.inventario_sedes inv
    JOIN core.items i ON i.id_item = inv.item_id
    JOIN core.sedes s ON s.id_sede = inv.sede_id
    WHERE s.codigo = 'S1'
      AND i.codigo_item IN (
          'ITEM0001','ITEM0002','ITEM0003','ITEM0004','ITEM0005',
          'ITEM0006','ITEM0007','ITEM0008','ITEM0009','ITEM0010',
          'ITEM0021','ITEM0022','ITEM0023','ITEM0024','ITEM0025','ITEM0026'
      )
),
movimientos AS (
    SELECT p.*, g.n,
           inv.id_inventario_sede,
           inv_dest.id_inventario_sede AS id_inventario_destino,
           inv_serv.id AS id_inventario_servicio,
           inv_serv_dest.id AS id_inventario_servicio_destino,
           f.id_factura AS id_factura_compra,
           f.numero_factura AS numero_factura_compra,
           s.id_solicitud,
           CASE
               WHEN g.n % 29 = 0 THEN 'COMPRA'
               WHEN g.n % 23 = 0 THEN 'RETORNO_A_SEDE'
               WHEN g.n % 20 = 0 THEN 'TRANSFERENCIA'
               WHEN g.n % 17 = 0 THEN 'TRANSFERENCIA_SERVICIO'
               WHEN g.n % 13 = 0 THEN 'AJUSTE'
               WHEN g.n % 11 = 0 THEN 'SALIDA_CUADRILLA'
               WHEN g.n % 9 = 0 THEN 'ENTRADA'
               WHEN g.n % 7 = 0 THEN 'DEVOLUCION'
               ELSE 'SALIDA'
           END AS tipo
    FROM tmp_post_indicadores p
    CROSS JOIN LATERAL generate_series(1, p.movimientos_totales) AS g(n)
    JOIN inventarios inv
      ON inv.posicion = ((g.n - 1) % (SELECT count(*) FROM inventarios)) + 1
    JOIN inventarios inv_dest
      ON inv_dest.posicion = (inv.posicion % (SELECT count(*) FROM inventarios)) + 1
    JOIN core.inventarios_servicio inv_serv
      ON inv_serv.item_id = inv.item_id
     AND inv_serv.servicio_id = ((g.n - 1) % 6) + 1
    JOIN core.inventarios_servicio inv_serv_dest
      ON inv_serv_dest.item_id = inv.item_id
     AND inv_serv_dest.servicio_id = (g.n % 6) + 1
    JOIN tmp_facturas_compra f
      ON f.posicion = ((g.n - 1) % 6) + 1
    LEFT JOIN tmp_solicitudes s
      ON s.fecha = p.fecha
     AND s.estado IN ('ENTREGADO', 'DEVUELTA', 'CERRADA_SIN_DEVOLUCION')
     AND g.n = CASE WHEN s.estado = 'DEVUELTA' THEN 7 ELSE 1 END
)
INSERT INTO core.movimientos_inventario (
    id, fc_actualizacion, fc_creacion, usu_actualizacion, usu_creacion,
    cantidad, fecha_movimiento, observaciones, tipo_movimiento,
    cuadrilla_id, inventario_destino_id, inventario_origen_id, usuario_id,
    inventario_servicio_destino_id, inventario_servicio_origen_id,
    numero_factura, proveedor_id, factura_compra_id, solicitud_id
)
SELECT nextval('core.movimientos_inventario_id_seq'), CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, 'SYSTEM', 'SYSTEM',
       CASE WHEN m.tipo = 'AJUSTE' AND m.n % 2 = 0
            THEN -1 * (1 + (m.n % 5))
            ELSE 1 + (m.n % 24) END,
       m.fecha::timestamp + interval '7 hours' + ((m.n - 1) * interval '7 minutes'),
       CASE WHEN m.n <= m.movimientos_completos
            THEN CASE WHEN m.tipo = 'DEVOLUCION' THEN 'Devolución de material de cuadrilla'
                      ELSE 'Salida para mantenimiento de red urbana'
                 END
            ELSE NULL
       END,
       m.tipo,
       CASE WHEN m.n <= m.movimientos_completos AND m.tipo IN ('SALIDA', 'SALIDA_CUADRILLA', 'DEVOLUCION')
            THEN ((m.n - 1) % 6) + 1 ELSE NULL END,
       CASE WHEN m.n <= m.movimientos_completos AND m.tipo IN ('COMPRA', 'ENTRADA', 'TRANSFERENCIA', 'RETORNO_A_SEDE')
            THEN CASE WHEN m.tipo = 'TRANSFERENCIA' THEN m.id_inventario_destino ELSE m.id_inventario_sede END
            ELSE NULL END,
       CASE WHEN m.n <= m.movimientos_completos AND m.tipo IN ('SALIDA', 'AJUSTE', 'TRANSFERENCIA')
            THEN m.id_inventario_sede ELSE NULL END,
       CASE WHEN m.n <= m.movimientos_completos AND m.tipo IN ('COMPRA', 'ENTRADA', 'AJUSTE', 'TRANSFERENCIA', 'TRANSFERENCIA_SERVICIO', 'RETORNO_A_SEDE')
            THEN 2 ELSE CASE WHEN m.n <= m.movimientos_completos THEN 5 + ((m.n - 1) % 5) ELSE 2 END END,
       CASE WHEN m.n <= m.movimientos_completos AND m.tipo IN ('TRANSFERENCIA_SERVICIO', 'DEVOLUCION')
            THEN m.id_inventario_servicio_destino ELSE NULL END,
       CASE WHEN m.n <= m.movimientos_completos AND m.tipo IN ('SALIDA_CUADRILLA', 'RETORNO_A_SEDE')
            THEN m.id_inventario_servicio ELSE NULL END,
       CASE WHEN m.n <= m.movimientos_completos AND m.tipo = 'COMPRA' THEN m.numero_factura_compra ELSE NULL END,
       CASE WHEN m.n <= m.movimientos_completos AND m.tipo = 'COMPRA' THEN 1 ELSE NULL END,
       CASE WHEN m.n <= m.movimientos_completos AND m.tipo = 'COMPRA' THEN m.id_factura_compra ELSE NULL END,
       CASE WHEN m.n <= m.movimientos_completos AND m.tipo IN ('SALIDA_CUADRILLA', 'DEVOLUCION')
            THEN m.id_solicitud ELSE NULL END
FROM movimientos m;

-- Comprobaciones básicas de los tres indicadores.
SELECT fecha_consulta::date AS fecha, count(*) AS consultas,
       round(sum(tiempo_respuesta_ms) / 60000.0, 2) AS tiempo_total_min
FROM core.ia_chat_metricas
GROUP BY fecha_consulta::date
ORDER BY fecha_consulta::date;

SELECT c.fecha_conteo::date AS fecha,
       sum(d.stock_sistema) AS stock_sistema,
       sum(d.cantidad_fisica) AS stock_fisico,
       round(((sum(d.cantidad_fisica) - sum(d.stock_sistema)) * 100.0)
             / NULLIF(sum(d.stock_sistema), 0), 2) AS discrepancia_pct
FROM core.conteos_fisicos c
JOIN core.conteos_fisicos_detalle d ON d.conteo_id = c.id_conteo_fisico
GROUP BY c.fecha_conteo::date
ORDER BY fecha;

SELECT fecha_movimiento::date AS fecha,
       count(*) AS movimientos_totales,
       count(*) FILTER (WHERE observaciones IS NOT NULL) AS movimientos_completos,
       round(count(*) FILTER (WHERE observaciones IS NOT NULL) * 100.0 / count(*), 2) AS trazabilidad_pct
FROM core.movimientos_inventario
GROUP BY fecha_movimiento::date
ORDER BY fecha;

COMMIT;

