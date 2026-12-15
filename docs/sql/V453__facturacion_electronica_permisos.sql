-- Permisos de Facturación Electrónica (Gestión y Detalle Recibos Emitidos).
-- Base: tesium. Sólo datos de catálogo: no toca esquema ni asigna roles/usuarios.
--
-- Rollback (borra primero las asignaciones, por las FKs):
--   DELETE FROM rol_permiso     WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('chequeras.facturacionElectronica.consultar', 'chequeras.facturacionElectronica.delegar', 'chequeras.facturacionElectronica.eliminar', 'chequeras.facturacionElectronica.enviar', 'chequeras.facturacionElectronica.recibosEmitidos'));
--   DELETE FROM usuario_permiso WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('chequeras.facturacionElectronica.consultar', 'chequeras.facturacionElectronica.delegar', 'chequeras.facturacionElectronica.eliminar', 'chequeras.facturacionElectronica.enviar', 'chequeras.facturacionElectronica.recibosEmitidos'));
--   DELETE FROM permiso WHERE clave IN ('chequeras.facturacionElectronica.consultar', 'chequeras.facturacionElectronica.delegar', 'chequeras.facturacionElectronica.eliminar', 'chequeras.facturacionElectronica.enviar', 'chequeras.facturacionElectronica.recibosEmitidos');

INSERT INTO permiso (clave, descripcion, modulo, aplicacion, activo, created, updated)
VALUES
    ('chequeras.facturacionElectronica.consultar',
     'Consultar la gestión de facturación electrónica (chequeras, recibos y pagos)',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.facturacionElectronica.delegar',
     'Guardar/actualizar los datos fiscales de facturación electrónica de una chequera',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.facturacionElectronica.eliminar',
     'Eliminar los datos fiscales de facturación electrónica de una chequera',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.facturacionElectronica.enviar',
     'Reenviar por correo el recibo de una factura electrónica',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.facturacionElectronica.recibosEmitidos',
     'Descargar la planilla de recibos emitidos (libro IVA) por rango de fechas',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
    descripcion = VALUES(descripcion),
    modulo = VALUES(modulo),
    activo = 1,
    updated = NOW(6);
