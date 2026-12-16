-- Permisos de facturación electrónica automática (estado, procesar, reintentar, reconciliar y backfill).
-- Base: tesium. Sólo datos de catálogo.
--
-- Rollback (borra primero las asignaciones, por las FKs):
--   DELETE FROM rol_permiso     WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('chequeras.facturacionElectronica.procesar', 'chequeras.facturacionElectronica.reintentar', 'chequeras.facturacionElectronica.reconciliar', 'chequeras.facturacionElectronica.backfill'));
--   DELETE FROM usuario_permiso WHERE permiso_id IN (SELECT permiso_id FROM permiso WHERE clave IN ('chequeras.facturacionElectronica.procesar', 'chequeras.facturacionElectronica.reintentar', 'chequeras.facturacionElectronica.reconciliar', 'chequeras.facturacionElectronica.backfill'));
--   DELETE FROM permiso WHERE clave IN ('chequeras.facturacionElectronica.procesar', 'chequeras.facturacionElectronica.reintentar', 'chequeras.facturacionElectronica.reconciliar', 'chequeras.facturacionElectronica.backfill');

INSERT INTO permiso (clave, descripcion, modulo, aplicacion, activo, created, updated)
VALUES
    ('chequeras.facturacionElectronica.procesar',
     'Procesar pendientes de facturación electrónica automática y consultar su estado',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.facturacionElectronica.reintentar',
     'Reintentar manualmente un trabajo de facturación electrónica',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.facturacionElectronica.reconciliar',
     'Reconciliar con AFIP un trabajo de facturación en estado incierto',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6)),
    ('chequeras.facturacionElectronica.backfill',
     'Encolar pagos históricos pendientes de facturación electrónica',
     'chequeras', 'TESORERIA', 1, NOW(6), NOW(6))
ON DUPLICATE KEY UPDATE
    descripcion = VALUES(descripcion),
    modulo = VALUES(modulo),
    activo = 1,
    updated = NOW(6);
