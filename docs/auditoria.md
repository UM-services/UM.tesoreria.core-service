# Auditoría transversal de tesoreria-core (v11.5.0)

El servicio registra **quién hizo qué** sobre los datos de Tesorería y lo entrega al servicio de auditoría. La captura vive en `src/main/java/um/tesoreria/core/audit/` (paquete de plataforma, no es un slice hexagonal) y se apoya en el ciclo de vida de JPA: **toda escritura de negocio pasa por una entidad** para que Hibernate dispare sus listeners. Diagrama: [`auditoria.mmd`](auditoria.mmd).

No agrega ni cambia rutas REST, DTO ni permisos: el enforcement de permisos sigue siendo opt-in y la identidad del actor se resuelve desde el JWT validado (`sub` y claim `login`) y, sólo si no hay token, desde los headers transitorios `X-User-Id`/`X-Usuario-Login`.

## Qué se audita

| Nivel | Origen | Contenido |
|---|---|---|
| `REQUEST` | `AuditRequestFilter` | método, endpoint, estado HTTP, resultado (`OK`/`ERROR`), duración, actor, IP, correlación y cantidad de cambios |
| `CHANGE` | `AuditEntityListener` (`POST_INSERT`/`POST_UPDATE`/`POST_DELETE` + `AuditFlushListener`) | entidad, id, operación, `changedFields`, `beforeData`/`afterData` del diff escalar |
| `SUMMARY` | `AuditBulkService` + `AuditBulkScope` | conteos por entidad y operación de una generación masiva, con `bulkId`/`label`/`anho`/`mes` |
| `CHANGE` manual | `AuditManualChange.change(...)` | escrituras que no pasan por JPA |

- El `REQUEST` se emite para toda operación mutante (`POST`/`PUT`/`PATCH`/`DELETE`) y también para un `GET` que haya cambiado filas, incluso si la operación falló o hizo rollback. Excepción (12.12.0): las consultas que usan `POST` para mandar el filtro (`/balance/mayor/consulta`, `/balance/sumasysaldos/consulta`, `/movimientoConsulta/libroDiario`, `/movimientoConsulta/movimientos` y `/movimientoConsulta/noCuadrados`, rutas exactas cortas y largas) no emiten `REQUEST` si no cambiaron filas. Si cambian alguna, o si `change-events` está apagado y no se pueden contar, se auditan como cualquier `POST`. Desde 13.10.0, con `skip-request-when-change` en `true` (default), una request mutante que dejó eventos `CHANGE` tampoco emite el `REQUEST` redundante; se sigue emitiendo cuando no hubo cambios o cuando el pedido terminó en error. Se excluyen `/actuator`, `/error` y cualquier ruta que contenga `/search`.
- El diff sólo mira propiedades escalares: ignora asociaciones, colecciones y las columnas `created`/`updated`. Un update que no cambia campos no emite evento.
- En una operación masiva, las entidades de `summary-entities` se cuentan y **no** emiten un `CHANGE` por fila. Las bajas nunca se resumen: necesitan `beforeData` por fila.
- Hoy el resumen está cableado en `JpaChequeraCuotaRepositoryAdapter.saveAll` (etiqueta `alta-cuotas`) y en `FacturacionElectronicaService.addAll` (etiqueta `facturacion-electronica-lote`), sólo cuando la cantidad de filas alcanza `bulk-min-rows` y hay transacción activa.

## Modos

`tesoreria.audit.mode` (`TESORERIA_AUDIT_MODE`):

| Modo | Captura | Escribe outbox | Envía |
|---|---|---|---|
| `OFF` | no | no | no |
| `LOG` | sí (sólo mide y loguea) | no | no |
| `SEND` | sí | sí | sí |

El default es `SEND`. **Si la tabla `audit_outbox` no existe, usar `LOG` u `OFF`**: en `SEND` el flush intenta insertar y el error rompe la transacción de negocio. Los tests corren en `OFF` (`src/test/resources/application.yml`).

## Configuración

| Propiedad | Variable de entorno | Default |
|---|---|---|
| `tesoreria.audit.mode` | `TESORERIA_AUDIT_MODE` | `SEND` |
| `tesoreria.audit.request-events` | `TESORERIA_AUDIT_REQUEST_EVENTS` | `true` |
| `tesoreria.audit.skip-request-when-change` | `TESORERIA_AUDIT_SKIP_REQUEST_WHEN_CHANGE` | `true` |
| `tesoreria.audit.change-events` | `TESORERIA_AUDIT_CHANGE_EVENTS` | `true` |
| `tesoreria.audit.url` | `TESORERIA_AUDIT_URL` | `http://localhost:8211` |
| `tesoreria.audit.api-key` | `TESORERIA_AUDIT_API_KEY` | vacío |
| `tesoreria.audit.batch-size` | `TESORERIA_AUDIT_BATCH_SIZE` | `200` |
| `tesoreria.audit.sender-delay-ms` | `TESORERIA_AUDIT_SENDER_DELAY_MS` | `500` |
| `tesoreria.audit.sender-initial-delay-ms` | `TESORERIA_AUDIT_SENDER_INITIAL_DELAY_MS` | `5000` |
| `tesoreria.audit.max-attempts` | `TESORERIA_AUDIT_MAX_ATTEMPTS` | `10` |
| `tesoreria.audit.max-payload-chars` | `TESORERIA_AUDIT_MAX_PAYLOAD_CHARS` | `32768` |
| `tesoreria.audit.sent-retention-days` | `TESORERIA_AUDIT_SENT_RETENTION_DAYS` | `7` |
| `tesoreria.audit.failed-retention-days` | `TESORERIA_AUDIT_FAILED_RETENTION_DAYS` | `30` |
| `tesoreria.audit.pending-warn-hours` | `TESORERIA_AUDIT_PENDING_WARN_HOURS` | `24` |
| `tesoreria.audit.cleanup-delay-ms` | `TESORERIA_AUDIT_CLEANUP_DELAY_MS` | `3600000` |
| `tesoreria.audit.cleanup-initial-delay-ms` | `TESORERIA_AUDIT_CLEANUP_INITIAL_DELAY_MS` | `60000` |
| `tesoreria.audit.mask-fields` | `TESORERIA_AUDIT_MASK_FIELDS` | `password,token,cbu,documento,tarjeta` |
| `tesoreria.audit.bulk-enabled` | `TESORERIA_AUDIT_BULK_ENABLED` | `true` |
| `tesoreria.audit.bulk-min-rows` | `TESORERIA_AUDIT_BULK_MIN_ROWS` | `20` |
| `tesoreria.audit.summary-entities` | `TESORERIA_AUDIT_SUMMARY_ENTITIES` | `ChequeraCuotaEntity,ChequeraSerieEntity,ChequeraTotalEntity,CuentaMovimientoEntity,AsientoEntity,ChequeraPagoAsiento,FacturacionElectronica` |
| `tesoreria.audit.excluded-entities` | — (sólo por archivo de configuración) | vacío |

`bulk-enabled: false` es el kill switch del resumen: los scopes quedan inertes y todo se audita fila por fila, sin deploy.

## Outbox y envío

- **DDL externo.** `sql/001_audit_outbox.sql` crea `audit_outbox` en la base de negocio (`tesium`). La aplicación no crea ni migra esquema (`ddl-auto: none`); el script se ejecuta a mano antes de pasar a `SEND`.
- **Misma transacción.** `AuditOutboxWriter` inserta con la conexión de la transacción de negocio: o se confirman el cambio y su evento, o ninguno. El `REQUEST` se escribe en una transacción nueva (`REQUIRES_NEW`) porque se emite cuando la del negocio ya terminó.
- **Envío.** `AuditOutboxSender` corre cada `sender-delay-ms`, reclama hasta `batch-size` filas con un `claim_token` y un lease de 60 s (no usa `SKIP LOCKED`: no requiere MySQL 8), y hace `POST {url}/api/tesoreria/auditoria/evento/lote` con `X-API-Key` y cuerpo `{"events":[...]}`.
- **Reintentos.** Los `5xx` y las excepciones vuelven la fila a `PENDING` con backoff exponencial (máximo 60 s) hasta `max-attempts`; `400`/`401`/`403`/`422` y los rechazos parciales (`rejected[].index`) pasan a `FAILED` con `last_error` (500 caracteres). La idempotencia real la garantiza el `event_id` del lado del servicio de auditoría.
- **Confirmación por evento.** La respuesta se interpreta como `{accepted, duplicates, rejected[{index, reason}]}` y una fila sólo pasa a `SENT` si `accepted + duplicates + rejected == tamaño del lote` y los índices de rechazo caen dentro del lote. Cuerpo vacío, no JSON, conteos ausentes o con tipos inválidos, rechazo sin `index` o cobertura incompleta devuelven el lote a `PENDING` (y a `FAILED` al llegar a `max-attempts`): no se da por entregado lo que no se puede verificar.
- **Retención.** La limpieza corre cada `cleanup-delay-ms` (1 h, primera a los `cleanup-initial-delay-ms`) y no una vez por día, para que un reinicio no saltee la ventana. Borra las filas `SENT` con más de `sent-retention-days` (7) días desde `sent_at` y las `FAILED` con más de `failed-retention-days` (30) desde `next_attempt_at` (momento del fallo). Los `PENDING` nunca se borran: si son más viejos que `pending-warn-hours` (24) se loguea un `warn` con la cantidad y la fecha del más antiguo.
- **Sin URL o sin API key** el sender loguea un warning y deja el outbox pendiente; no pierde eventos.

## Enmascarado

`mask-fields` acepta dos formas:

- `campo` — se enmascara en cualquier entidad (`password`).
- `Entidad.campo` — sólo en esa entidad; el nombre se compara ignorando mayúsculas y el sufijo `Entity` (`Usuario.clave` alcanza a `UsuarioEntity`).

Los valores enmascarados conservan los últimos cuatro caracteres (`****1234`) o quedan `****` si el texto tiene cuatro o menos. `clave` y `cuenta` **no** están en el default global a propósito: en `Permiso` la primera es la clave funcional del permiso y en `CuentaMensual`/`FacultadPagoCuenta`/`ChequeraPagoAsiento` la segunda es un número de cuenta contable. Si una entidad las usa como dato sensible, se agregan acotadas.

## Cobertura: el guard de escrituras

`AuditCoverageGuard` (usado por `AuditCoverageGuardTest`) recorre `src/main/java` y falla si encuentra una escritura que saltee el ciclo de vida de JPA: `createNativeQuery`, `createMutationQuery`, `StatelessSession`, `deleteAllInBatch`/`deleteAllByIdInBatch`, `@SQLDelete`/`@SQLInsert`/`@SQLUpdate`, `executeUpdate`, `@Procedure`, `SimpleJdbcInsert`, `doWork`, `getConnection()`, `@Query` de escritura y `JdbcTemplate`/`JdbcClient` usado para escribir.

- No marca falsos positivos: un delete derivado con `@Modifying` (Spring Data lo ignora y usa `em.remove`), un `@Query` de lectura o un `JdbcTemplate` que sólo consulta no son violaciones.
- La allowlist es `src/test/resources/audit-coverage-exceptions.txt` (`archivo|patrón|motivo`). Una entrada que ya no corresponde también rompe el test.
- No hay excepciones (`src/test/resources/audit-coverage-exceptions.txt` está vacío desde 12.10.1): los correlativos anuales de compras se reservan con JPA y lock pesimista (`ReservaCorrelativoAnual`), con la misma atomicidad que el `LAST_INSERT_ID` anterior y dentro del ciclo de vida de JPA.
- Para regenerar la lista después de una migración deliberada: `mvn test -Dtest=AuditCoverageGuardTest -Daudit.exceptions.write=true`.

## Límites conocidos

- **El actor se resuelve del JWT validado cuando la petición trae `Authorization: Bearer`** (`sub` numérico como userId y claim `login`); sin token válido cae a `X-User-Id`/`X-Usuario-Id` y `X-Usuario-Login`, que son falsificables. El evento mantiene `actorTrust: CLIENT` porque `AuditRequestFilter` no distingue esa procedencia: los headers siguen siendo la vía de la identidad transitoria de la capa de permisos.
- **Sólo se auditan cambios de columnas.** Cambiar una asociación sin tocar columnas propias no genera diff.
- **Los `GET` de búsqueda quedan fuera** (`/search`) para no llenar el outbox con lecturas.
- **El outbox es un buffer, no el registro final.** Pasados 7 días desde el envío, la fila se borra (las `FAILED` se conservan 30 días desde el fallo): la fuente de verdad es el servicio de auditoría.
- **La IP** se toma de `X-Forwarded-For` (primer valor) y, si falta, de la conexión. Es lo que informe el proxy.
