# Changelog

Todos los cambios notables en este proyecto serán documentados en este archivo.

## [17.1.0] - 2027-01-02

### Added

- feat(compras/compra): eliminación de órdenes de pago **anuladas** (`frmEliminarOrdenPago`) con la clave nueva `pagos.orden_pago.eliminar` (sin cambios en roles): `GET /api/tesoreria/core/pagos/ordenPago/eliminables/{ejercicioId}`, `DELETE .../eliminables/{proveedorMovimientoId}` y `POST .../eliminables/{ejercicioId}/eliminar` (hasta 200 ids no nulos, una transacción por orden; las rechazadas no frenan a las demás). `OrdenPagoEliminacionController`, `OrdenPagoEliminacionService` y `OrdenPagoEliminacionGateway`/`OrdenPagoEliminacionGatewayAdapter` viven en `compras/compra` y reutilizan `CompraService.deleteComprobante` sin modificarla (devuelve a cada factura sólo lo aplicado por la orden).
- Cada eliminación bloquea primero la orden, sus aplicaciones y sus facturas por id ascendente y recién después valida, sin escribir nada si algo no cierra (409 con código): `NO_ELIMINABLE` (vigente, no es OP, sin ejercicio o sin fecha), `EJERCICIO_BLOQUEADO` (orden, anulación, facturas, valores o libro banco en ejercicio cerrado), `ASIENTO_PROPIO` (incluye líneas de `movcon` que referencian la orden), `ASIENTO_VALOR`, `BANCO_CONCILIADO`, `VALOR_COMPARTIDO`, `VALOR_NO_ANULADO`, `COSTOS_ASIGNADOS` y `FACTURA_INCONSISTENTE`. Bloqueo vencido → 409 `CONFLICTO_CONCURRENCIA`; violación de integridad → 409 `CONFLICTO_INTEGRIDAD`; inexistente → 404.
- Seguridad 17.0.0: los tres endpoints quedan clasificados con `@RequierePermiso("pagos.orden_pago.eliminar")` **sin** `permitirServicio` (borrado definitivo que no consume ningún servicio, igual que los endpoints administrativos de usuarios y permisos): un token de servicio recibe 403. El alcance por sede pasa a un puerto propio, `OrdenPagoEliminacionSedePort`, con `OrdenPagoEliminacionSedeAdapter` (`infrastructure/security`) sobre `SedeAccessValidator`, como `OrdenPagoSedePort`/`OrdenPagoSedeAdapter` en `pagos/ordenPago`: el listado se acota a la sede del usuario y cada baja valida la sede de la orden. No hay `{geograficaId}`/`{facultadId}` en las rutas, así que `ScopeEnforcementInterceptor` no interviene.
- Puertos públicos nuevos: `LockProveedorPagosByProveedorMovimientoIdPagoUseCase` (`pagos/proveedorPago`), `ExistsByProveedorMovimientoReferenciaUseCase` (`contable/cuentaMovimiento`) y `LockProveedorMovimientosByIdsUseCase` (`compras/proveedorMovimiento`), con consultas derivadas y `@Lock(PESSIMISTIC_WRITE)` (sin `@Query`).

### Changed

- fix(pagos/ordenPago): el alta bloquea las facturas que cancela (`OrdenPagoReferenciaGateway.bloquearMovimientos`, por id ascendente y antes de leer nada) para que el saldo `cancelado` que suma sea el vigente frente a otra alta o a la eliminación de una orden anulada.
- fix(pagos/ordenPago): el alta valida, antes de grabar y después de bloquear, que cuadre cada asiento que va a escribir (los de facturas o entregas sin orden contable y los de valores); si no, 422 `VALIDACION` sin efectos. El preview calcula `cuadra` con el mismo criterio y un bloqueo vencido en el alta responde 409 `CONFLICTO_CONCURRENCIA`.

### Tests

- test(compras/compra): `OrdenPagoEliminacionServiceTest`, `OrdenPagoEliminacionControllerTest`, `OrdenPagoEliminacionBloqueoTest` (transacciones reales en H2: serialización sobre una factura compartida y bloqueo vencido traducido por Spring) y `OrdenPagoAltaBajaConcurrenteTest` (alta y baja reales simultáneas, en los dos órdenes, con debe/haber por asiento).
- test(pagos/ordenPago): `CreateOrdenPagoUseCaseImplTest` (bloqueo antes de preparar y factura pendiente de asiento que no cuadra) y `OrdenPagoControllerConcurrenciaTest`.

> Basado en `git diff` contra la develop 17.0.0 (`29cb5e19`, 2027-01-02): endpoints y clave nuevos más un alta más estricta sin cambio de contrato ⇒ **minor** (`17.0.0` → `17.1.0`).

## [17.0.0] - 2027-01-01

### Added

- feat(configuration/security): perímetro real con `spring-boot-starter-security` y `spring-boot-starter-oauth2-resource-server`. `CoreSecurityConfig` define una cadena stateless que exige JWT en **todas** las rutas salvo la allowlist pública (`/actuator/health`, `/actuator/health/**`, `/error`, `/api/tesoreria/core/auth/login`, `/jwks`, `/refresh`, `/logout` y `/service-token`), con respuestas JSON `401`/`403`.
- feat(auth): refresh token opaco con rotación de un solo uso (`RefreshToken`, `RefreshTokenRepository`, `JpaRefreshTokenRepositoryAdapter`, `RefreshTokenEntity`, `RefreshTokenService`, `RefreshTokenException`). `POST /api/tesoreria/core/auth/refresh` (cookie `refresh_token` + header `X-Refresh-Request: 1`) y `POST /api/tesoreria/core/auth/logout`; el reuso de un token ya rotado revoca toda la familia, `change-password` revoca todas las sesiones del usuario y abre una nueva, y el refresh se emite en cookie `HttpOnly`, `SameSite=Strict`, path `/api/tesoreria/core/auth` (duración `APP_REFRESH_EXPIRATION_DAYS`, `secure` por `APP_COOKIE_SECURE`).
- feat(auth): hash de contraseñas con Argon2id (`PasswordHasher`, parámetros configurables `app.security.password.argon2.*`, `spring-security-crypto`). Los hashes históricos SHA-256 se verifican y se rehashean a Argon2id en el próximo login exitoso; alta, reset, edición y cambio de clave escriben Argon2id. `docs/sql/V459__auth_password_argon2id.sql` amplía `usuario.password` a `VARCHAR(255)` de forma idempotente; `docs/sql/V460__auth_refresh_token.sql` crea `auth_refresh_token`.
- feat(auth): bloqueo temporal de login por usuario (`LoginAttemptService`, `APP_LOGIN_MAX_ATTEMPTS`/`APP_LOGIN_LOCK_MINUTES`, defaults 5 intentos y 15 minutos) con `429` y logs `SECURITY_EVENT` de login/refresh/cambio de clave.
- feat(auth): JWT con claves RSA configurables por PEM (`APP_JWT_PRIVATE_KEY_LOCATION`, `APP_JWT_PUBLIC_KEY_LOCATION`, `APP_JWT_PREVIOUS_PUBLIC_KEY_LOCATIONS`, `APP_JWT_REQUIRE_CONFIGURED_KEY`), `kid` derivado del thumbprint RFC 7638, rotación con claves públicas anteriores en `JwtDecoder` y en `JWKS`, y validación de audiencia (`APP_JWT_AUDIENCES`, default `tesoreria,tesoreria-core`). El access token pasa a `900` s por defecto (`APP_JWT_TTL_SECONDS`).
- feat(configuration/security): tokens de servicio con credenciales propias (`ServiceTokenController` + `ServiceTokenService`, `POST /api/tesoreria/core/auth/service-token`, `app.security.service-clients`, TTL `APP_SERVICE_TOKEN_TTL_SECONDS` 300 s, `roles=["SERVICE"]` y autoridades acotadas). Los clientes Feign internos (`FacturadorFacturacionClient`, `PreferenceClient`, `PreferenceVacanteClient`, `GuaraniArancelClient`, `GuaraniCursadaClient`) usan `InternalServiceTokenFeignConfig`/`ServiceTokenService` con audiencia del destino; se retira el token interno compartido.
- feat(configuration/security): anotaciones `@PublicoEndpoint` y `@AutenticadoEndpoint` junto a `@RequierePermiso` (con `permitirServicio`), `RequierePermisoInterceptor` fail-closed basado en la `Authentication` de Spring Security, `ScopeEnforcementInterceptor`/`ScopeValidator` para validar `geograficaId`/`facultadId` contra la sede y facultad del usuario (caché 60 s), y `SecurityCoverageGuardTest`, que exige clasificar todos los handlers REST y referencia sólo claves existentes en `permisos.yaml`.
- feat(usuarios/permisos): `permisos.yaml` suma las claves `administrador.usuarios.consultar`/`.administrar` y las claves de módulo `chequeras.*`, `compras.*`, `contable.*`, `contratados.*`, `pagos.*`, `personas.*`, `sistema.*`, `umhub.*`, `auditoria.consultar`, `aura.checkout.generar`, `facturador.*`, `report.*` y `sender.*`. `roles.yaml` suma `AUDITORIA_LECTURA` y `OPERADOR_FACTURACION` y amplía permisos de roles existentes (`OPERADOR_CHEQUERAS`, `OPERADOR_COMPRAS_PAGOS`, `OPERADOR_SEDE`, `OPERADOR_CONTRATOS`).
- feat(observabilidad/config): `management.endpoints.web.exposure.include: health,info`, probes habilitados y `show-details: never`; `springdoc` deshabilitado por defecto (`APP_SWAGGER_ENABLED=false`); la base toma `APP_SERVER`/`APP_USER`/`APP_PASSWORD` sin credenciales hardcodeadas y `logging` pasa a `APP_LOGGING` default `info`.
- test: `JwtConfigurationTest`, `ScopeEnforcementInterceptorTest`, `ScopeValidatorTest`, `SecurityCoverageGuardTest`, `ServiceTokenServiceTest`, `RefreshTokenServiceTest`, `LoginUseCaseImplTest`, `LoginAttemptServiceTest`, `PasswordHasherTest` y actualizaciones de pruebas de auth/usuarios/security.

### Changed

- breaking(configuration/security): la API deja de ser abierta por defecto. Todos los handlers requieren JWT salvo la allowlist pública y los anotados con permiso exigen la clave efectiva en el JWT verificado (`app.security.enabled=true`; en tests el perfil lo desactiva). `JwtIdentityRequestFilter` ya no acepta el fallback a `X-User-Id`/`X-Usuario-Id` si falta JWT: la identidad solicitada por header se descarta.
- breaking(usuarios/usuario): se elimina `PUT /usuario/password` y la búsqueda `findByPassword` (`FindUsuarioByPasswordUseCase`, métodos en `UsuarioService`/`UsuarioAuthUseCase`/`UsuarioRepository`/`JpaUsuarioRepository`). El login sólo busca por `login` y ya no cae a búsqueda por clave hasheada; usuario inexistente, clave incorrecta o usuario inactivo responden el mismo `401`.
- breaking(usuarios/permisoEfectivo): `GET /api/tesoreria/core/permisoEfectivo/usuario/{userId}` exige Bearer y sólo admite el propio `userId` o el rol `ADMIN_TESORERIA`.
- breaking(configuration): se eliminan `app.security.internal-token` (`APP_INTERNAL_TOKEN`), `app.permissions.enforce` (`APP_PERMISSIONS_ENFORCE`), la exposición de actuator `*`/`prometheus` y la configuración de métricas Prometheus del YAML. Las llamadas entre servicios deben usar `/auth/service-token` o el secreto del cliente configurado; el token interno compartido y `X-Internal-Token` ya no se emiten ni aceptan.
- breaking(configuration): el servicio ya no arranca con base `root/root` hardcodeada: `APP_SERVER`, `APP_USER` y `APP_PASSWORD` deben configurarse; `springdoc` queda apagado salvo `APP_SWAGGER_ENABLED=true`.
- changed(auth): `login`, `refresh` y `change-password` devuelven `LoginResponse` con access token corto y setean cookie de refresh; `me/{userId}` y `change-password` validan el `sub` del JWT contra el `userId`/cuerpo; el cambio de clave exige JWT del mismo usuario.
- changed(controllers): todos los controllers REST quedaron anotados con `@RequierePermiso` (con `permitirServicio = true` en los consumidos por otros servicios), `@AutenticadoEndpoint` o `@PublicoEndpoint`; las rutas, DTOs y contratos JSON existentes se conservan salvo las excepciones señaladas.
- changed(configuration/audit): `AuditOutboxSender` agrega el header `X-Audit-Service: tesoreria-core` al enviar eventos al servicio de auditoría.

### Removed

- removed(usuarios/usuario): `FindUsuarioByPasswordUseCase`, `FindUsuarioByPasswordUseCaseImpl`, `findByPassword` en repositorios/adaptadores y `PUT /usuario/password`.
- removed(configuration/security): token interno compartido `app.security.internal-token`/`APP_INTERNAL_TOKEN`, `X-Internal-Token` en clientes Feign y el switch `app.permissions.enforce`/`APP_PERMISSIONS_ENFORCE` (el enforcement de permisos es obligatorio con la seguridad activa).

### Tests

- No ejecutado: pruebas realizadas previamente por el usuario. No se ejecutaron `mvn`, tests, builds ni linters en este flujo.

### Notes

- Verificación Mermaid: **155/155** archivos `docs/*.mmd` validados con `mmdc 11.15.0` (el workflow usa `11.12.0`) y **155/155** diagramas renderizados como SVG visible en Chrome headless (`chrome-headless-shell 155.0.8059.39`) sobre el visor local `http://127.0.0.1:8771/index.html`; 0 SVG con `Syntax error in text`, sin errores de página ni promesas rechazadas; únicos 404 esperados de `dependency-tree.txt`, `issues.json`, `milestones.json` y `prs.json`. GitHub Pages sigue publicando la versión previa (no se hizo push).

> Basado en `git diff HEAD` (árbol de trabajo, 2027-01-01; 241 archivos del cambio de código/configuración previos a esta preparación documental: 29 agregados, 210 modificados y 2 eliminados —18 Java nuevos de `src/main`, 9 tests nuevos, 2 scripts SQL `V459`/`V460`, `pom.xml`, `bootstrap.yml`, `permisos.yaml`, `roles.yaml` y ~200 controllers anotados—; +4129/−464): Resource Server JWT obligatorio, refresh tokens con rotación, Argon2id con rehash, rate limit de login, claves JWT configurables/rotables, tokens de servicio por audiencia, enforcement de permisos y alcance, y endurecimiento de actuator/swagger/datasource. Cambios incompatibles en la API y la configuración (endpoints cerrados por defecto, eliminación de `PUT /usuario/password`, token interno retirado, actuator restringido y configuración de base obligatoria) ⇒ **major** (`16.2.1` → `17.0.0`); `pom.xml` fija `17.0.0`. Requiere aplicar `docs/sql/V459__auth_password_argon2id.sql` y `docs/sql/V460__auth_refresh_token.sql` antes de desplegar. No ejecutado: pruebas realizadas previamente por el usuario.

## [16.2.1] - 2026-12-31

### Fixed

- fix(pagos/ordenPago): el texto de `POST /api/tesoreria/core/pagos/ordenPago/search` vuelve a ignorar tildes («Telefonica» encuentra «Telefónica»): lo resuelve la base con `LIKE` y la collation de la columna, en lugar de compararse en memoria. `%` y `_` se buscan como caracteres comunes y un texto que las columnas latin1 no pueden representar devuelve una lista vacía.
- fix(pagos/ordenPago): el listado ya no responde 500 cuando ninguna de las órdenes encontradas tiene proveedor (un período con sólo órdenes de pago directas).

### Changed

- perf(pagos/ordenPago): `OrdenPagoConsultaGatewayAdapter` cruza sólo ids, acotados al ejercicio, y trae la cabecera únicamente de las órdenes que cumplen los filtros. `SearchProveedorMovimientosOrdenPagoUseCase` (`compras/proveedorMovimiento`) separa `searchIds` de `search`, que filtra beneficiario y concepto; `SearchValorMovimientoIdsUseCase` (nuevo, `pagos/valorMovimiento`) filtra número y titular; `GetProveedorValoresByProveedorMovimientoIdsUseCase` devuelve `ProveedorValorReferencia` en lugar de la fila completa. Consultas con Criteria y derivadas, sin SQL manual, `@Query` ni `@EntityGraph`. Diagramas actualizados: `docs/hexagonal-ordenPago.mmd` y `docs/hexagonal-proveedorMovimiento.mmd`.

### Tests

- test(pagos/ordenPago): `OrdenPagoConsultaIT` verifica contra MySQL que el texto ignora tildes y mayúsculas (H2 no reproduce esa collation); `JpaValorMovimientoIdsQueryTest` y `JpaProveedorValorReferenciaQueryTest` nuevos; `OrdenPagoConsultaGatewayAdapterTest` y `JpaProveedorMovimientoOrdenPagoQueryTest` cubren los filtros, los comodines y las órdenes sin proveedor.

> Basado en `git diff origin/develop` (2026-12-31, develop en 16.2.0): corrección del listado de `pagos/ordenPago` sin cambios de rutas, contrato, permisos, orden ni DDL ⇒ **patch** (`16.2.0` → `16.2.1`); `pom.xml` fija `16.2.1`.

## [16.2.0] - 2026-12-31

### Added

- feat(contable/asientoInflacion): `POST /api/tesoreria/core/asientoInflacion/{ejercicioId}/{variante}` (también rutas cortas `/asientoinflacion` y alias con mayúscula `/asientoInflacion`) con `variante` `resultado` o `bienes-uso`; calcula y graba el asiento de inflación en un solo paso y devuelve el resumen (`fecha`, `orden`, `vinculo`, `totalDebe`, `totalHaber`, `cuadra`, `lineas`). Variante desconocida → `400 VARIANTE_INVALIDA`; ejercicio inexistente → `404 EJERCICIO_INEXISTENTE`; ejercicio bloqueado → `409 EJERCICIO_BLOQUEADO` sin grabar nada.
- feat(contable/asientoInflacion): puerto `GenerarAsientoInflacionUseCase`, modelos `AsientoInflacionResultado`, `AsientoInflacionLinea` y `VarianteInflacion`, excepción local `AsientoInflacionException` y `AsientoInflacionDtoMapper` con `AsientoInflacionResponse`/`AsientoInflacionLineaResponse`; `EjercicioInflacionData` incorpora `bloqueado` y `AsientoInflacionGatewayAdapter` traduce `EjercicioNoEncontradoException` al error local.
- test(contable/asientoInflacion): `AsientoInflacionControllerTest` (`@WebMvcTest`) cubre resumen, `bienes-uso`, `400`/`404`/`409`, conflicto y `204` de los GET existentes; `AsientoInflacionServiceTest` suma ejercicio bloqueado y resumen con cuadre.

### Changed

- refactor(contable/asientoInflacion): `AsientoInflacionService` unifica el cálculo de resultado y bienes de uso (`generar`), conserva el orden de cuentas por primera aparición, mantiene el orden contable reservado si existe, valida ejercicio bloqueado y devuelve el resumen; los GET `/resultado/{ejercicioId}` y `/bienesuso/{ejercicioId}` conservan su comportamiento (`204`). Diagrama actualizado: `docs/hexagonal-asientoInflacion.mmd`.

> Basado en `git diff HEAD` (árbol de trabajo, 2026-12-31, sin commits; base `16.1.0`): 15 archivos de código/documentación (`AsientoInflacionController`, `AsientoInflacionService`, gateway, modelos, DTOs, mapper, excepción y tests; diagrama y `docs/README.md`); nuevo endpoint `POST` y alias de ruta, sin cambios en los GET existentes ni DDL ⇒ **minor** (`16.1.0` → `16.2.0`); `pom.xml` fija `16.2.0`. No ejecutado: pruebas realizadas previamente por el usuario.

## [16.1.0] - 2026-12-31

### Added

- feat(pagos/ordenPago): listado de órdenes de pago (`frmListadoOrdenesPago`) con `POST /api/tesoreria/core/pagos/ordenPago/search` (`pagos.orden_pago.consultar`): comprobante 6 dentro del ejercicio, sólo órdenes con al menos un valor, vigentes y anuladas, filtros por proveedor, fechas, número de valor y texto (titular, concepto o beneficiario), orden por número descendente. Un usuario de sede sólo ve las órdenes de su sede.
- feat(pagos/ordenPago): `PUT /api/tesoreria/core/pagos/ordenPago/{id}/datos` (clave nueva `pagos.orden_pago.editar` en `permisos.yaml`) edita beneficiario y concepto; sólo actualiza esas dos columnas de `movprov` y un usuario de sede recibe 403.

### Tests

- test(pagos/ordenPago): `SearchOrdenesPagoUseCaseImplTest`, `UpdateOrdenPagoDatosUseCaseImplTest`, `OrdenPagoConsultaGatewayAdapterTest` y `OrdenPagoConsultaControllerTest`; `JpaProveedorMovimientoOrdenPagoQueryTest` verifica con Criteria la consulta del slice dueño de `movprov`.

### Changed

- refactor(pagos/ordenPago): el listado y la edición se resuelven con `OrdenPagoConsultaGatewayAdapter` y puertos públicos de los slices dueños (`SearchProveedorMovimientosOrdenPagoUseCase`, `GetProveedorMovimientoOrdenPagoByIdUseCase` y `UpdateProveedorMovimientoOrdenPagoDatosUseCase` en `compras/proveedorMovimiento`; `GetProveedorValoresByProveedorMovimientoIdsUseCase` en `pagos/proveedorValor`; `GetValorMovimientosByIdInUseCase`; `GetNombresByProveedorIdsUseCase`; `GetEjercicioByIdUseCase`), con consulta Criteria y proyección de tuplas en el slice dueño de `movprov`, sin entidad duplicada, sin SQL manual/JDBC y sin `@Formula`. `CrossSliceArchitectureGuardTest` prohíbe `JdbcTemplate`, `NamedParameterJdbcTemplate`, `JdbcClient`, `SimpleJdbcInsert`, `@Formula`, `createNativeQuery`, `createQuery` textual y `prepareStatement` en `hexagonal/`. Diagramas actualizados: `docs/hexagonal-ordenPago.mmd` y `docs/hexagonal-proveedorMovimiento.mmd`.

> Basado en `git diff origin/develop` (2026-12-31, develop en 16.0.8): feature aditiva en `pagos/ordenPago` (dos endpoints y el permiso `pagos.orden_pago.editar`), sin cambios de rutas existentes ni DDL ⇒ **minor** (`16.0.8` → `16.1.0`); `pom.xml` fija `16.1.0`.

## [16.0.8] - 2026-12-30

### Fixed

- **fix(chequera/politicaArancelaria)**: en `PoliticaArancelariaCalculoService`, cuando no hay referencia (`referencia.presente() == false`) y el `importe3` saneado desde `importe3Original` quedaría por debajo del `importe3` ya registrado en la cuota, se conserva el importe registrado y la regla pasa a `IMPORTE_CONSERVADO`; sólo se renueva la fecha (`vencimiento3Propuesto`). Si el saneado es igual o mayor al registrado se mantiene la regla `SIN_REFERENCIA`. La conservación por orden contra `importe2` sigue usando `IMPORTE_REGISTRADO`. Sin cambios de rutas, DTOs, contratos REST, permisos, DDL ni dependencias; los tests de `PoliticaArancelariaCalculoServiceTest` y `PoliticaArancelariaPersonaServiceTest` cubren la nueva regla y el caso con referencia.

### Tests

- No ejecutado: pruebas realizadas previamente por el usuario. No se ejecutaron `mvn`, tests, builds ni linters en este flujo.

### Notes

- Sin cambios de estructura de capas ni de diagramas Mermaid: la lógica modificada vive dentro de `PoliticaArancelariaCalculoService` y el diagrama `docs/hexagonal-politicaArancelaria.mmd` sigue describiendo la estructura real. Se revalidó la sintaxis de los **154** archivos `docs/*.mmd` y el visor local (ver informe del release).
- La URL de GitHub Pages puede corresponder a la publicación previa; no se publicó ni se hizo push.

> Based on `git diff HEAD` (árbol de trabajo, 2026-12-30, sin commits): 3 archivos modificados en `src` (+75/−3) — `PoliticaArancelariaCalculoService` conserva el `importe3` registrado cuando no hay referencia y el saneado quedaría por debajo (regla `IMPORTE_CONSERVADO`), con tests nuevos en `PoliticaArancelariaCalculoServiceTest` y `PoliticaArancelariaPersonaServiceTest`; `pom.xml` promueve `16.0.7` → `16.0.8`; corrección de cálculo sin cambio de API pública ni capacidad nueva ⇒ **patch** (`16.0.7` → `16.0.8`). No ejecutado: pruebas realizadas previamente por el usuario.

## [16.0.7] - 2026-12-24

### Fixed

- **fix(docs)**: `docs/dependencies.mmd` entrecomilla la etiqueta `Spring Security OAuth2 JOSE (JWT RS256)` (`K["..."]`) para que Mermaid CLI y el visor procesen el diagrama; los paréntesis sin comillas dentro de `K[...]` producían error de parseo en Mermaid. No se requieren cambios en `docs/index.html`/`docs/script.js`: `dependencies.mmd` ya estaba registrado como `dependencies-diagram` con contenedor propio.
- **fix(test)**: `src/test/resources/application.yml` usa una base H2 en memoria única por contexto de Spring (`jdbc:h2:mem:tesium_test_${random.uuid}`) para evitar que el `create-drop` de un `@DataJpaTest` al cerrar vacíe la base de otro contexto en la misma JVM. No afecta a `src/main` ni a la configuración de producción.

### Tests

- No ejecutado: pruebas realizadas previamente por el usuario. No se ejecutaron `mvn`, tests, builds ni linters en este flujo.

### Notes

- Sin cambios de rutas, alias, contratos REST, permisos, dependencias, configuración obligatoria ni DDL; no hay cambios en `src/main/java`.
- Verificación Mermaid: los **154** archivos `docs/*.mmd` se validaron con `mmdc` local (`@mermaid-js/mermaid-cli 11.15.0`; el workflow usa `11.12.0`), 154/154 SVG generados. Visor real servido por HTTP en `http://127.0.0.1:8765/index.html` y abierto con Chrome headless (`chrome-headless-shell 155.0.8059.39`): **154/154 diagramas** renderizados como SVG visible, 0 SVG con `Syntax error in text`, sin excepciones ni promesas rechazadas; únicos 404 esperados de `dependency-tree.txt`, `issues.json`, `milestones.json` y `prs.json` (artefactos de CI). `docs/index.html`/`docs/script.js` registran los 154 `.mmd` con 143 IDs únicos y contenedores correspondientes. La URL publicada en GitHub Pages corresponde a una publicación previa (sin estos cambios).

> Basado en `git diff HEAD` (árbol de trabajo, 2026-12-24, sin commits): 2 archivos modificados (+4/−2) — `docs/dependencies.mmd` (etiqueta con paréntesis entrecomillada) y `src/test/resources/application.yml` (base H2 única por contexto con `${random.uuid}`); `pom.xml` promueve `16.0.6` → `16.0.7`; corrección de documentación/visor y de aislamiento de tests, sin cambios de API pública ni capacidad nueva ⇒ **patch** (`16.0.6` → `16.0.7`). No ejecutado: pruebas realizadas previamente por el usuario.

## [16.0.6] - 2026-12-24

### Added

- **refactor(hexagonal) — cierre total de la limpieza cross-slice (2026-12-22 a 2026-12-24)**: `cross-slice-baseline.txt` queda en **0 entradas** (`2` líneas de cabecera); `controller-entity-baseline.txt` y `query-annotation-baseline.txt` en 0 (`1/1` líneas). Se retiraron las entradas restantes de `auth`, `contratos/*`, `cobranza/*`, `personas/*`, `chequera/*`, `compras/*`, `contable/*`, `dependencias/*`, `guarani/*`, `mercadoPagoContext`, `pagos/*`, `umhub/consulta` y `usuarios/*`, con dominio puro, read models/DTOs/mappers locales, gateways outbound y puertos públicos en los slices dueños, preservando rutas, permisos, transacciones, DDL y JSON. No quedan fuentes `.kt`, paquetes `legacy/` ni `controller/`/`service/`/`repository/` raíz; `hexagonal/` contiene **152 slices con capas** y `model/` conserva sólo `Auditable`. Sin `@Query`, SQL manual, `@EntityGraph` ni `@RequestParam` nuevos.
- **fix(contratos/cursoCargoContratado)**: `CursoCargoContratadoService` se movió de `application.service/` a `application/service/`; usa `CursoCargoContratadoRepository` y excepción local, y controller/mapper trabajan con dominio conservando `created`, `updated`, `periodo` y `contratadoPersona`.
- **refactor(guard y gateways finales)**: se agregaron `CrossSliceArchitectureGuardTest` con verificación de capas reconocidas y prohibición de `client`/`configuration` en `application/`; se sumaron `MercadoPagoPreferenceGateway`/`Adapter` y `EnvioSedeAccessGateway`/`Adapter`; `SecuenciaAnual`, `SecuenciaAnualRepository` y `ReservaCorrelativoAnual` quedaron en `domain`/`infrastructure` de `compras/correlativo`.
- **refactor(legacy)**: eliminados los paquetes raíz `core/extern/` (25 clases) y `core/exception/` (17 clases), los 5 modelos residuales no `Auditable` de `core/model/` (`CursoFusionContratado`, `DomicilioHistorico`, `PageRequest`, `PaginatedResponse`, `model/dto/ProveedorArticuloAsignableDto`), `Jsonifier`, `Jsonifyable` y la dependencia/bean `ModelMapper`; el código usa mapeos explícitos y `ObjectMapper` de Spring en `AsientoIngresoJobMapper`/`JsonFacturacionAdapter`; `KafkaConsumerConfig` deduplica su mapper. Sin cambios de rutas, DTOs, permisos, DDL ni JSON.
- **fix(docs)**: el visor de documentación registra los **154 diagramas** `.mmd` (137 hexagonales) en `docs/script.js` y `docs/index.html`, con 41 contenedores/entradas agregados; se actualizaron los diagramas de los slices limpiados y se retiraron referencias a `Jsonifier`/`Jsonifyable`/`ModelMapper` en `dependencias.mmd`, `hexagonal-facturacionElectronicaAutomatica.mmd`, `hexagonal-track.mmd`, `hexagonal-domicilio.mmd`, `hexagonal-persona.mmd`, `hexagonal-asiento.mmd` y `hexagonal-cuentaMovimiento.mmd`.

### Changed

- **chore(architecture)**: allowlists shrink-only en **0/0/0** entradas (`2/1/1` líneas); `AGENTS.md`, `README.md`, `docs/README.md` y `docs/plan-refactor-hexagonal-slices.md` actualizados a `16.0.6`.
- **test**: tests reubicados desde `core/controller` y `hexagonal/persona` a los paquetes de sus slices y `src/test/resources/application.yml` con `spring.jpa.open-in-view: false`.
- **build/ci**: Dockerfile runtime-only con `.dockerignore` (JAR compilado fuera de Docker), subida/descarga del JAR como artefacto en los workflows y `surefire.forkCount` configurable (CI usa 2).

### Tests

- No ejecutado: pruebas realizadas previamente por el usuario. No se ejecutaron `mvn`, tests, builds ni linters en este flujo.

### Notes

- Sin cambios de rutas, alias, contratos REST, permisos, configuración obligatoria ni DDL; sin `@Query`, SQL manual, `@EntityGraph` ni `@RequestParam` nuevos.
- Verificación Mermaid local: servido `docs/` por HTTP en `http://127.0.0.1:8765/index.html` y abierto en Chrome headless (`chrome-headless-shell 156.0.8078.4`): **154/154 diagramas** renderizados como SVG visible, 0 SVG de error, sin errores de consola ni promesas rechazadas; únicos 404 esperados de `dependency-tree.txt`, `issues.json`, `milestones.json` y `prs.json` (artefactos de CI).

> Basado en `git diff HEAD` (árbol de trabajo, 2026-12-24, sin commits): 773 archivos (400 modificados, 307 agregados, 50 eliminados y 16 renombrados); `pom.xml` fija `16.0.6`; cierre total de la limpieza cross-slice (allowlists 0/0/0), centralización/orden de gateways finales, eliminación de `core/extern/`, `core/exception/`, modelos muertos, `ModelMapper`, `Jsonifier`/`Jsonifyable`, mapeos explícitos y docs/visor con 154 diagramas; refactor interno + documentación ⇒ **patch** (`16.0.5` → `16.0.6`). No ejecutado: pruebas realizadas previamente por el usuario.

## [16.0.5] - 2026-12-22

### Added

- **fix(persistencia JPA)**: eliminación total de `@EntityGraph` en `src/main/java` (10 consultas en 4 repositorios) con reemplazo por proyecciones Criteria/read models o fetch explícito con mapeo dentro de transacción (`JpaChequeraCuotaRepositoryCustomImpl`, `JpaChequeraCuotaDeudaRepositoryCustomImpl`, `JpaChequeraPagoRepositoryCustomImpl`, `JpaChequeraSerieRepositoryCustomImpl` y adaptadores asociados). Se agrega la guarda `CrossSliceArchitectureGuardTest.noSeUsanAnotacionesEntityGraph` y las guías `docs/persistencia-jpa-sin-sesion.md` y `docs/plan-eliminar-entitygraph.md`; `AGENTS.md` documenta la regla de JPA con `open-in-view: false`.
- **feat(compras/correlativo)**: `ReservarCorrelativoAnualUseCase`/`ReservarCorrelativoAnualUseCaseImpl` centraliza la reserva atómica de correlativos anuales que consumen `compraPedidoSecuencia`, `compraCotizacion`, `compraFormalizacion` y `compraRecepcion`.
- **refactor(hexagonal)**: puertos públicos y gateways outbound nuevos para eliminar deuda cross-slice en `chequera/chequeraCuota`, `chequera/chequeraSerie`, `compras/pedidos` y los slices contables (`asiento`, `cuentaMovimiento`, `asientoIngreso`, `asientoApertura`, `asientoCierre`, `asientoManual`, `movimientoConsulta`, `lectivoTotalImputacion`), con read models/DTOs/mappers locales (`ChequeraCuotaFacultad`, `ChequeraCuotaChequeraSerie`, `DeudaChequeraResponse`, `MovimientoConsultaGateway`, `AsientoAperturaGateway`, `AsientoCierreGateway`, `AsientoManualGateway`, `AsientoIngresoGateway`, `CuentaMovimientoEntregaGateway`, `ChequeraSerieGateway`, `PreuniversitarioChequeraGateway`, `CompraPedidoItemDatos`, etc.).

### Changed

- **refactor(chequera/chequeraCuota)**: 20 entradas retiradas de la allowlist. `ChequeraCuotaEntity` y `ChequeraCuotaMapper` quedan escalares; `ChequeraCuotaSerieEnricher`/`ChequeraCuotaDeudaEnricher` (`ObjectProvider`) enriquecen por puertos públicos; consultas Criteria/derivadas sobre `ChequeraCuotaSerieClave` con `GetChequeraSerieClavesUseCase`; `CalculateDeudaUseCase` usa `SerieDeuda`/`DeudaChequera` locales y `DeudaChequeraResponse` conserva el JSON con alias legacy `tipoChequeraId`/`chequeraSerieId`; se conservan rutas, permisos, transacciones y JSON.
- **refactor(chequera/chequeraSerie)**: 23 entradas retiradas. `ChequeraSerieEntity` escalar, `ChequeraSerieReferenciasResolver` con `ObjectProvider`, gateways/adaptadores sobre puertos públicos y dominio sin imports de Spring en `ChequeraSerieOrden`/`ChequeraSeriePageRequest`/`ChequeraSeriePage`.
- **refactor(compras/pedidos)**: 23 entradas retiradas (`compraCotizacion` 6, `compraFormalizacion` 4, `compraPedido` 5, `compraPedidoSecuencia` 3, `compraRecepcion` 5). Gateways outbound con read models locales (`CompraPedidoItemDatos`, `CotizacionProcesoDatos`, `CompraFormalizacionDatos`, etc.) y puertos públicos nuevos (`CompraPedidoTransicionUseCase`, `FindPedidosAutorizadosUseCase`, `SumMontoEstimadoByPedidoIdsUseCase`, `CompraPedidoItemDatosUseCase`, `CompraCotizacionProcesoUseCase`, `CompraFormalizacionProcesoUseCase`, `ResolverMinimoCotizacionesUseCase`); `CompraPedidoController` y DTOs usan ítems locales conservando el JSON.
- **refactor(contable)**: 35 entradas retiradas (`asiento` 3, `cuentaMovimiento` 5, `asientoIngreso` 6, `asientoApertura` 4, `asientoCierre` 4, `asientoManual` 4, `movimientoConsulta` 3, `lectivoTotalImputacion` 4). Modelos/DTOs/mappers locales, entidades/mappers escalares y gateways outbound sobre puertos públicos; `AsientoManualConflictoException` local conserva `409 CONFLICTO`; `AperturaResponse`, `CierreResponse`, `AsientoManualResponse` y `LectivoTotalImputacionResponse` conservan el JSON.
- **chore(architecture)**: `cross-slice-baseline.txt` pasa de 264 a **165 entradas** (99 retiradas; 167 líneas); `controller-entity-baseline.txt` y `query-annotation-baseline.txt` quedan vacías. `AGENTS.md`, `docs/README.md` y `docs/plan-refactor-hexagonal-slices.md` actualizados a `16.0.5`.
- **fix(docs)**: `docs/hexagonal-movimientoConsulta.mmd` actualizado y registrado en `docs/script.js` y `docs/index.html` (contenedor `hexagonal-movimientoConsulta`); títulos de los diagramas modificados actualizados a `v16.0.5` y contenido alineado con los gateways/modelos locales. Resto de diagramas actualizados: `hexagonal-asiento.mmd`, `hexagonal-asientoApertura.mmd`, `hexagonal-asientoCierre.mmd`, `hexagonal-asientoIngreso.mmd`, `hexagonal-asientoManual.mmd`, `hexagonal-chequeraCuota.mmd`, `hexagonal-chequeraPago.mmd`, `hexagonal-chequeraSerie.mmd`, `hexagonal-compraCotizacion.mmd`, `hexagonal-compraCotizacionTramo.mmd`, `hexagonal-compraFormalizacion.mmd`, `hexagonal-compraPedido.mmd`, `hexagonal-compraPedidoItem.mmd`, `hexagonal-compraPedidoSecuencia.mmd`, `hexagonal-compraRecepcion.mmd`, `hexagonal-consultas.mmd`, `hexagonal-cuentaMovimiento.mmd` y `hexagonal-lectivoTotalImputacion.mmd`.

### Tests

- No ejecutado en este flujo: pruebas realizadas previamente por el usuario. No se ejecutaron `mvn`, tests, builds ni linters.
- En el `git diff HEAD` staged se agregan/actualizan tests de persistencia y controllers: `JpaChequeraCuotaRepositoryQueryTest`, `JpaChequeraCuotaDeudaRepositoryQueryTest`, `JpaChequeraPagoRepositoryQueryTest`, `AsientoAperturaControllerTest`, `AsientoCierreControllerTest`, `AsientoManualControllerTest`, `ReservarCorrelativoAnualUseCaseImplTest`, `MovimientoConsultaGatewayAdapterTest` y suites de adaptadores/servicios de los slices tocados.

### Notes

- Sin cambios de rutas, alias, contratos REST, permisos, configuración obligatoria ni DDL; sin `@Query`, SQL manual, `@EntityGraph` ni `@RequestParam` nuevos.
- Verificación Mermaid local (no ejecuta build ni instala dependencias): servido `docs/` por HTTP local y abierto `docs/index.html` con Chrome headless (`chrome-headless-shell 156.0.8078.4`): **113/113 diagramas** renderizados como SVG visible, 0 SVG de error, 0 texto plano, sin errores de consola ni promesas rechazadas (sólo 404 esperados de `dependency-tree.txt`, `issues.json`, `milestones.json` y `prs.json`, archivos de datos generados por CI ajenos a los diagramas). La URL de GitHub Pages está accesible pero corresponde a la publicación previa (sin el nuevo registro local).

> Basado en `git diff HEAD` (árbol de trabajo, 2026-12-22): 434 archivos, +12569/−3759; `pom.xml` fija `16.0.5`; `@EntityGraph` eliminado de `src/main/java` (10 consultas/4 repositorios) con proyecciones/read models o fetch explícito transaccional; limpieza cross-slice en 11 slices (99 entradas retiradas: 264 → 165) con gateways outbound, DTOs/read models locales y JSON preservado; `docs/persistencia-jpa-sin-sesion.md` y `docs/plan-eliminar-entitygraph.md` nuevos; diagramas actualizados y `hexagonal-movimientoConsulta.mmd` registrado en el visor. Sin cambio de API pública ni capacidad nueva; corrección de persistencia + refactor interno ⇒ **patch** (`16.0.4` → `16.0.5`). No ejecutado: pruebas realizadas previamente por el usuario.

## [16.0.4] - 2026-12-22

### Changed

- **refactor(chequera/eliminacion)**: sin deuda en `cross-slice-baseline.txt` (3 entradas retiradas). `DesasignarChequeraUseCaseImpl` y `EliminarChequeraUseCaseImpl` dependen de `ChequeraEliminacionGateway`/`ChequeraEliminacionGatewayAdapter` sobre `GetChequeraSerieByUniqueUseCase`, `UpdateChequeraSerieUseCase`, `ExistsPagosByChequeraUseCase` y `ChequeraFacadeUseCase`; `ChequeraEliminacionController` usa `ChequeraSerieEliminacionException` local y evita importar el modelo `Usuario`; se conservan `409`, `404`, permisos y JSON.
- **refactor(chequera/reemplazo)**: sin deuda en `cross-slice-baseline.txt` (3 entradas retiradas). `ChequeraReemplazoService`/`Store`/`Controller` usan `ChequeraReemplazoGateway` con adaptador sobre puertos públicos; modelos locales `ReemplazoChequeraSolicitud`/`ControlReemplazo` y excepción local `ChequeraSerieReemplazoNoEncontradaException`; puertos públicos nuevos `CrearChequeraSerieReemplazoUseCase`, `RestaurarChequeraCuotasReemplazoUseCase`, `CrearChequeraPagoReemplazoUseCase` y métodos `addControl`/`updateControl` en `ChequeraSerieControlUseCase`. Se preservan copia/restauración de tablas `*_reemplazo`, control, validaciones y status.
- **refactor(chequera/proceso)**: sin deuda en `cross-slice-baseline.txt` (2 entradas retiradas). `ProcesoChequeraService` y `ProcesoChequeraWorker` usan `ProcesoChequeraGateway`/`Adapter`; puertos públicos nuevos `AlcanceLockUseCase` (+`Impl`), `GeneracionProcesoUseCase` (+`Impl`) y `EnvioProcesoUseCase` (+`Impl`); se preservan bloqueo, transiciones, worker, cancelación/reanudación, purga y permisos.
- **refactor(chequera/chequeraCuota, personas/persona)**: nuevo read model `ChequeraCuotaDeudaPersona` y puerto público `FindCuotasDeudaPersonaUseCase`/`FindCuotasDeudaPersonaUseCaseImpl`, con consulta Criteria de proyección de tupla sobre `ChequeraCuotaEntity`/`ProductoEntity` en `JpaChequeraCuotaRepositoryCustomImpl` (sin `@Query` ni SQL manual). `GetDeudaPersonaUseCaseImpl` consume el puerto público y se retiran `FindAllByChequeraIdsUseCase`/`FindAllByFacultadTipoChequeraSerieIdsUseCase` y sus métodos en `ChequeraCuotaService`; se conservan filtros, orden, importe, nombre de producto y JSON. `RestaurarChequeraCuotasReemplazoUseCase`/`Impl` restaura las cuotas del reemplazo.

### Fixed

- **fix(docs)**: el visor de documentación ya no queda completamente en texto plano cuando alguno de los diagramas no tiene contenedor en `docs/index.html` o falla su carga: se agregaron los contenedores faltantes (`hexagonal-asientoSueldos`, `hexagonal-compraRecepcion`, `hexagonal-consultas`, `hexagonal-contratados`), `docs/script.js` crea el contenedor si falta, usa `Promise.allSettled` para no abortar el render de todos los diagramas y permite `%%` como comentario inicial antes de la cabecera Mermaid. Verificado localmente con Chrome headless: 111 diagramas renderizados en conjunto como SVG y el restante (`hexagonal-tesoreriaEstado.mmd`) renderizado en prueba aislada tras habilitar comentarios `%%` iniciales.

### Tests

- No ejecutado en este flujo: pruebas realizadas previamente por el usuario. El trabajo previo reporta `mvn clean test`: **2760 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde; allowlists shrink-only `cross-slice-baseline.txt` 274 → **266 líneas** (272 → **264 entradas**), `controller-entity-baseline.txt` 1 línea (0 entradas) y `query-annotation-baseline.txt` 1 línea (0 entradas).
- Tests nuevos: `ChequeraEliminacionGatewayAdapterTest` (2), `ChequeraReemplazoGatewayAdapterTest` (1), `ProcesoChequeraGatewayAdapterTest` (1), `JpaChequeraCuotaDeudaPersonaAdapterTest` y `GetDeudaPersonaUseCaseImplTest`; actualizados `DesasignarChequeraUseCaseImplTest`, `EliminarChequeraUseCaseImplTest`, `ChequeraReemplazoServiceTest`, `ChequeraReemplazoStoreTest` y `ProcesoChequeraServiceTest`.
- Verificación con datos reales reportada por el trabajo previo (contenedor reconstruido): `GET /api/tesoreria/core/chequeraCuotaReemplazo/chequera/1/2/999999/1` (`200 []`), `/api/tesoreria/core/proceso/chequera/procesos/pendientes` y `/lectivo/37` (`200 []`), `/procesos/999999999` (`404 PROCESO_INEXISTENTE`) y `/api/tesoreria/core/chequera/estado/4/401/2303/1` sin cambios. Diagramas nuevos: `docs/hexagonal-eliminacion.mmd`, `docs/hexagonal-reemplazo.mmd` y `docs/hexagonal-proceso.mmd`; actualizados `docs/hexagonal-chequeraCuota.mmd`, `docs/hexagonal-chequeraEliminacion.mmd`, `docs/hexagonal-chequeraReemplazo.mmd` y `docs/hexagonal-chequeraProceso.mmd`.

### Notes

- Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.
- Documentación actualizada: `README.md`, `CHANGELOG.md`, `AGENTS.md`, `docs/README.md`, `docs/plan-refactor-hexagonal-slices.md`, los diagramas indicados y su registro en `docs/script.js`/`docs/index.html`. Mermaid verificado por inspección manual, sin `npx`/CLI (no ejecutado en este flujo).
- No ejecutado: pruebas realizadas previamente por el usuario.

> Basado en `git diff HEAD` (staged, 2026-12-22): refactor interno de `chequera/eliminacion`, `chequera/reemplazo`, `chequera/proceso` y `chequera/chequeraCuota`/`personas/persona`; se retiraron 8 entradas de la allowlist cross-slice (3+3+2), se reemplazaron imports de servicios/modelos/excepciones/DTOs de otros slices o legacy por gateways outbound, read models/solicitudes locales, puertos públicos y excepciones locales, preservando rutas, permisos, transacciones, validaciones, status y JSON; `pom.xml` fija `16.0.4`; sin cambio de API pública ni capacidad nueva ⇒ **patch** (`16.0.3` → `16.0.4`). No ejecutado: pruebas realizadas previamente por el usuario.

## [16.0.3] - 2026-12-21

### Fixed

- **fix(umhub/reservaVacante)**: el alta de una reserva dejaba de crear la preferencia porque `CreateReservaVacanteUseCaseImpl` ejecutaba `@Transactional` la llamada HTTP a `tesoreria-mercadopago-service`; el callback `PATCH /api/tesoreria/core/mercadopago/updateContext/{id}/preferencia` no veía el `mercado_pago_context` aún sin commitear y respondía 500. Se separó la persistencia en `ReservaVacanteRegistroService` (`@Transactional`, commitea persona/domicilio/reserva/contexto) y el caso de uso no transaccional crea la preferencia después del commit; si falla, marca la reserva como `preferencia_fallida` en una transacción de compensación. En `mercadoPagoContext` se dividieron `CreateReservaVacanteContextUseCase` y `SendReservaVacantePreferenceUseCase`; el payload hacia Mercado Pago conserva el contrato anterior. Tests actualizados/nuevos: `CreateReservaVacanteUseCaseImplTest`, `ReservaVacanteRegistroServiceTest`, `ReservaVacantePreferenceGatewayAdapterTest`, `CreateReservaVacanteContextUseCaseImplTest`, `SendReservaVacantePreferenceUseCaseImplTest` y `MercadoPagoCoreServiceTest`.

### Added

- **test(architecture)**: `CrossSliceArchitectureGuardTest` con allowlists *shrink-only* en `src/test/resources/architecture/` para impedir imports cruzados/legacy nuevos, entidades en controllers y `@Query` nuevos; `docs/plan-refactor-hexagonal-slices.md` con decisiones, matriz de los 42 slices legacy y fases 0–5.
- **refactor(hexagonal)**: Fase 1 completada — se construyeron los **15 slices nuevos** con capas `domain/ports/{in,out}`, `application/{usecases,service,exception}`, `infrastructure/persistence/{entity,mapper,repository,adapter}` y, donde había endpoint, `infrastructure/web/{controller,dto,mapper}`: `academico/cargoMateria`, `academico/carrera`, `academico/curso`, `academico/plan`, `build`, `chequera/carreraChequera`, `chequera/chequeraAlternativa`, `chequera/impresion`, `chequera/lectivoAlternativa`, `cobranza/debitoTipo`, `contratos/categoriaContratado`, `dependencias/facultadGrupo`, `extern/facultad/modelo`, `modulo` y `pagos/tipoPago`. `categoriaContratado` y `modulo` tienen estructura completa sin endpoints nuevos; `extern/facultad/modelo` conserva los 9 modelos propios de la API de facultades.
- **test(hexagonal)**: 15 suites nuevas (33 tests) para controllers, services y use cases de los slices de Fase 1, incluyendo status HTTP, mapeo request/response, excepciones de dominio, guardado/actualización y modelos de facultad.

### Changed

- **refactor(kotlin)**: se eliminaron todas las fuentes Kotlin legacy (`.kt`). Los **69 archivos** de modelo, DTO, vista y repositorio fueron reescritos a Java y reubicados en `hexagonal/<dominio>/<slice>/legacy/{model,repository}` (paquetes transitorios dentro de cada slice, sin refactor hexagonal todavía). Se conservaron entidades JPA, anotaciones de mapeo/JSON, builders públicos, getters calculados (`getXKey()`, etc.), `jsonify()`, constructores y contratos de serialización. Se ajustaron imports en `src/main` y `src/test` y se retiraron los paquetes/wildcards `um.tesoreria.core.kotlin.*` y `um.tesoreria.core.extern.model.kotlin`.
- **refactor(hexagonal)**: los 8 controllers legacy con endpoint (`CargoMateria`, `Build`, `Carrera`, `Curso`, `Plan`, `CarreraChequera`, `LectivoAlternativa`, `TipoPago`) fueron migrados a controllers de slice con DTOs y mapper web propios, conservando rutas, alias, status y mensajes de error. Los services, repositorios JPA y excepciones legacy asociados se migraron a sus slices (`application/service`, `infrastructure/persistence/repository`, `application/exception`); se mantuvieron las tablas explícitas (`cargomateria`, `build`, `carrera`, `curso`, `plan`, `carrera_chequera`, `chequera_alternativa`, `chequera_c_impresion`, `chequera_d_impresion`, `lectivo_alternativa`, `debito_tipo`, `categoria_contratado`, `facultad_grupo`, `modulo`, `tipopago`) y las claves únicas legacy.
- **refactor(hexagonal)**: `Carrera` referencia `Plan` sólo por `facultadId`/`planId` (sin importar el modelo de otro slice); `ChequeraPagoEntity`/`LegajoEntity` mapean sus asociaciones JPA contra las entidades de sus slices dueños, preservando el contrato de respuesta de `ChequeraPago` y `Legajo`. Los cambios de uso de `Curso.jsonify()`/`CarreraChequera.jsonify()` se resolvieron en logging legacy; el `Jsonifier` no se agregó al dominio.

### Removed

- **chore(deps)**: se retiraron de `pom.xml` `org.jetbrains.kotlin:kotlin-stdlib`, `tools.jackson.module:jackson-module-kotlin` y `kotlin-maven-plugin` con sus plugins/dependencias (`kotlin-maven-allopen`, `kotlin-maven-noarg` y `kotlin-maven-lombok`). El proyecto compila y ejecuta todas sus pruebas sólo con Java 25.
- **refactor(hexagonal)**: se eliminaron las carpetas `legacy/` de los 15 slices de Fase 1 (26 archivos), los 8 controllers raíz migrados, 13 services raíz, 12 repositorios raíz y 8 excepciones raíz reemplazados por las capas de slice. Se retiraron imports legacy de modelos/servicios/controladores/excepciones en `src/main` y `src/test`.

### Added (Fase 2)

- **refactor(hexagonal)**: Fase 2 completada — se migraron los 19 archivos `legacy/` de los 15 slices residuales llevando sus DTOs/vistas a DTOs o read models propios del slice dueño y su persistencia/adaptadores a `infrastructure/persistence`: `ArancelTipoDto`, `ProductoDto`, `TipoChequeraDto`, `FacultadDto`, `GeograficaDto`, `LectivoDto`, `ChequeraCuotaDto`; read models `TipoChequeraFacultadLectivoGeograficaCantidad`, `ContratadoPersona`, `OrdenPagoDetalleView`, `ChequeraCuotaDeuda` y `AsientoInternal`; entidades/servicios/adaptadores `ChequeraPagoAsiento`, `ChequeraEliminada`, `ChequeraFacturacionElectronica`, `ChequeraMessageCheck` y `ReciboMessageCheck`; y se integró `ComprobanteAfip` en `ComprobanteEntity`.
- **feat(chequera/chequeraCuota)**: `ChequeraCuotaDeudaQueryUseCase` expone las consultas de deuda (rango, grupo, macro, deudores y morosidad) como puerto público; `cobranza/generacionArchivo` y `consultas` lo consumen mediante adaptadores propios y ya no importan el modelo/repositorio legacy. `ChequeraCuotaDeuda` conserva el modelo de lectura con referencias anidadas (`serie`, `facultad`, `persona`, `producto`, etc.).

### Changed (Fase 2)

- **refactor(hexagonal)**: se retiraron los repositorios y modelos raíz reemplazados por slices: `ChequeraCuotaDeudaRepository` (view), `ContratadoPersonaRepository` (view), `OrdenPagoDetalleRepository`/custom (view), `ChequeraPagoAsientoRepository`, `ChequeraEliminadaRepository`, `ChequeraFacturacionElectronicaRepository`, services raíz `ChequeraPagoAsientoService`, `ChequeraEliminadaService`, `ChequeraMessageCheckService`, `ReciboMessageCheckService`, modelos `ChequeraMessageCheck`/`ReciboMessageCheck` y excepciones raíz asociadas; los controllers legacy conservan sus rutas y contratos JSON, actualizados a los modelos/servicios de sus slices.
- **refactor(hexagonal)**: `ComprobanteEntity` referencia `ComprobanteAfipEntity` local; `CursoCargoContratadoEntity` referencia `ContratadoPersonaEntity` del slice `contratos/contrato`; `JpaChequeraPagoAsientoEscrituraRepositoryAdapter` escribe vía `ChequeraPagoAsientoUseCase` de `chequeraPago`; `ChequeraFacturacionElectronica` se persiste mediante `ChequeraFacturacionElectronicaEntity`/adapter del slice y su controller/service legacy delegan en el servicio del slice.
- **refactor(consultas)**: `DeudoresPeriodoUseCaseImpl` y `MorosidadUseCaseImpl` usan `CuotaDeudaConsultaRepository` local (read model `CuotaDeudaConsulta`) y un adaptador que invoca el puerto público de `chequeraCuota`; se retiraron sus 3 entradas de la allowlist `cross-slice-baseline.txt` (416 → 415).

### Tests

- `mvn clean test`: **2504 tests** (2487 previos + 17 nuevos de Fase 2), 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde.
- Suites nuevas de Fase 1: `CargoMateriaControllerTest`, `BuildControllerTest`, `CarreraControllerTest`, `CursoControllerTest`, `PlanServiceTest`, `CarreraChequeraControllerTest`, `ChequeraAlternativaServiceTest`, `ChequeraImpresionUseCasesTest`, `LectivoAlternativaControllerTest`, `DebitoTipoServiceTest`, `CategoriaContratadoServiceTest`, `FacultadGrupoServiceTest`, `ModelosFacultadTest`, `ModuloServiceTest` y `TipoPagoControllerTest`.
- Suites nuevas de Fase 2: `ChequeraCuotaDeudaMapperTest`, `ChequeraCuotaDeudaQueryUseCaseImplTest`, `GetTipoChequeraFacultadLectivoGeograficaCantidadBySedeUseCaseImplTest`, `GetAllContratadoPersonaUseCaseImplTest`, `GetOrdenPagoDetalleViewByStringsUseCaseImplTest`, `ChequeraPagoAsientoUseCaseImplTest`, `DelegacionFacturacionElectronicaServiceTest`, `ChequeraMessageCheckMapperTest`, `ReciboMessageCheckMapperTest` y `ChequeraEliminadaServiceTest`.

### Notes

- `find src -name '*.kt'` vacío; `pom.xml` sin referencias a Kotlin.
- Sin cambios de endpoints/URLs, permisos, configuración obligatoria, dependencias, esquema ni DDL; sin `@Query`, SQL escrito a mano ni `@RequestParam` nuevos. Se preservaron rutas y alias de los controllers migrados.
- `extern/facultad/modelo` es dueño de los 9 modelos en `domain/model`; los consumidores históricos (fachadas raíz y use cases de slices aún no migrados) continúan importando tipos de otros slices en la allowlist `cross-slice-baseline.txt` y se resolverán con puertos/adaptadores propios en las fases 2–5.
- Documentación actualizada en `docs/plan-refactor-hexagonal-slices.md` y `CHANGELOG.md`; `AGENTS.md`, `README.md` y diagramas previos sin cambios en esta fase. Fase 2 reutiliza las capas hexagonales existentes y suma `domain/model`, `domain/ports` y adaptadores donde hacían falta; no agrega `@Query`, SQL manual ni `@RequestParam` nuevos.

### Added (Fase 3)

- **refactor(hexagonal)**: Fase 3 completada — se eliminaron los 14 archivos `legacy/` de los 6 slices acoplados (`chequera/reemplazo`, `chequera/chequeraSerie`, `cobranza/importacionPago`, `compras/proveedorArticulo`, `compras/proveedorMovimiento`, `pagos/entrega`) y se completaron sus capas hexagonales. `ChequeraSerieAlta`, `ChequeraSerieAltaFull`, `ChequeraAltaResumen` y `SpoterData` son read models propios con IDs/escalares y composición mediante puertos públicos; `ChequeraReemplazoStore` opera con dominio de reemplazo propio (`ChequeraSerieReemplazo`, `ChequeraCuotaReemplazo`, `ChequeraPagoReemplazo`, `ChequeraTotalReemplazo`, `ChequeraAlternativaReemplazo`); `ClickPagosLinea` reemplaza `ClickPagosEntity` usando `chequeraCuotaId` y el puerto público de `chequeraCuota`; `ProveedorArticulo` suma el artículo resuelto por puerto de `compras/articulo` y `ProveedorArticuloTrack` guarda sólo IDs; `ProveedorComprobante` guarda IDs de movimientos y se consume por puerto; `Entrega`/`EntregaDetalle` tienen dominio propio con IDs; `CostoService`/`ordenPago` no usan entidades ni agregan `@RequestParam`.
- **refactor(chequera/reemplazo)**: se migraron controllers, services, repositorios, entidades, mappers y puertos de las tablas de reemplazo; `ChequeraReemplazoPersistenceService` expone el puerto público que consume `cobranza/importacionPago`; el acceso a tablas reales se mantiene con los servicios de los slices dueños.
- **refactor(chequera/chequeraSerie)**: `ChequeraSerieAltaRepository`/`SpoterDataRepository` con adaptadores que componen datos de facultad, tipo de chequera, persona, domicilio, lectivo, arancel y geográfica mediante `domain.ports.in`; se migraron los controllers y servicios raíz de altas, altas full y spoter data.
- **refactor(cobranza/importacionPago)**: `ClickPagosController` y `ClickPagosLineaParser` pasan al slice; `ChequeraCuotaLookupAdapter` resuelve `chequeraCuotaId` con `GetChequeraCuotaByUniqueUseCase`.
- **refactor(compras/proveedorArticulo)**: puertos y casos de uso de consulta/alta/actualización/baja, controller con DTOs/mappers de respuesta y resolución del artículo por puerto público; `ProveedorArticuloTrack` persistido con IDs en tabla `proveedor_articulo_track`.
- **refactor(compras/proveedorMovimiento)**: `ProveedorComprobante` con su entidad/mapper/repositorio/adaptador y puerto público; los use cases de impresión, detalle y asignables consumen puertos propios en lugar de servicios raíz.
- **refactor(pagos/entrega)**: puertos y casos de uso de consulta/alta/actualización/baja de entregas y detalles, controllers con DTOs/mappers y adaptación de `CostoService`, `ContabilidadService`, `CuentaMovimientoService`, `EntregaService`, `EntregaDetalleService` y `proveedorMovimiento`.

### Removed (Fase 3)

- **refactor(hexagonal)**: se retiraron de la raíz los controllers `ChequeraCuotaReemplazo`, `ChequeraSerieReemplazo`, `ChequeraPagoReemplazo`, `Entrega`, `EntregaDetalle`, `ProveedorArticulo` y `ClickPagos`; los services/repositorios/modelos/excepciones raíz asociados y los paquetes `legacy/` de los 6 slices de Fase 3. Se conservaron rutas, alias y status; los read models nuevos exponen IDs/escalares propios en lugar de asociaciones JPA anidadas. Sin `@Query`, SQL manual ni `@RequestParam` nuevos.

### Tests (Fase 3)

- `mvn clean test`: **2504 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists: `cross-slice-baseline.txt` 415 → **411** (4 entradas obsoletas retiradas), `controller-entity-baseline.txt` 13 → **12**.

### Added (Fase 4)

- **refactor(hexagonal)**: Fase 4 completada — se eliminaron los 10 archivos `legacy/` de los 6 slices de alto fan-in (`contable/ejercicio`, `contable/bancaria`, `contable/bancoMovimiento`, `pagos/valorMovimiento`, `pagos/proveedorPago`, `pagos/proveedorValor`) y se retiraron los services/repositorios raíz duplicados (`EjercicioService`/`Repository`, `BancariaService`, `BancoMovimientoService`, `ValorService`/`Repository`, `ValorMovimientoService`, `ProveedorPagoService`/`Repository`, `ProveedorValorService`/`Repository`). Los consumidores legacy de contabilidad, compras, balance, sheet, inflación, sumas y saldos, mayor, notificación, orden de pago y `PagosValoresController` usan los slices/puertos públicos.
- **refactor(contable/ejercicio)**: `FindAllEjercicioUseCase`, `GetEjercicioByIdUseCase` y `GetLastEjercicioUseCase` (+ impl) y `EjercicioService` ampliado; `EjercicioController` conserva los GET legacy con `EjercicioResponse` y los consumidores usan `FindByFecha`/`GetById`/`FindAll`; `RegenerarAsientoIngresoUseCaseImpl` y `JpaEjercicioActualAdapter` usan puertos de `contable/ejercicio`.
- **refactor(contable/bancaria)**: `FindAllBancariasUseCase` (+ impl) para el listado legacy; `BancariaController` conserva el JSON del listado (incluida la cuenta anidada) y `CompraService` resuelve la cuenta por `GetBancariaByIdUseCase`; `ValorMovimiento` guarda `bancariaIdOrigen`.
- **refactor(contable/bancoMovimiento)**: use cases de consulta por valor, actualización y borrado (+ impl), servicio y repositorio/adapter ampliados; `CompraService` usa el servicio del slice.
- **refactor(pagos/valorMovimiento)**: dominio `ValorMovimiento` con fecha/orden de anulación (`fecha_contable_anulacion`/`orden_contable_anulacion`) mapeados en entidad/mapper; use cases de búsqueda por número/banco/asiento, listado por orden de pago, alta/actualización y borrado; `ValorService` lista el catálogo; puerto `ProveedorValorIdsPort` + adaptador; `ValorMovimientoService`/`ValorService` ampliados; consumidores (`CompraService`, `BalanceService`, `MayorConsultaService`, `NotificacionService`, `PagosValoresController`) migrados; los controllers legacy preservan el JSON anidado (`valor`, `bancaria`, auditoría).
- **refactor(pagos/proveedorPago)**: use cases de búsqueda por ids, actualización y borrado (+ impl); servicio y repositorio/adapter ampliados; `ProveedorPagoSincronizacionService` actualiza mediante el slice.
- **refactor(pagos/proveedorValor)**: use cases de consulta por valor/id/último, ids por movimiento y borrado (+ impl); ordenación legacy por `valorId`/`numero` con puerto `ValorMovimientoOrdenPort`; servicio y repositorio/adapter ampliados.
- **refactor(compras/proveedorMovimiento)**: read models locales `PagoAplicado`/`ValorAplicado` y puertos públicos para enriquecer `ProveedorMovimientoDetalle`, `OrdenPagoImpresion` y la respuesta `ordenPagos`; `ProveedorMovimientoDetalle` y `OrdenPagoImpresion` salen de la allowlist shrink-only.
- **feat(legacy-json)**: `LegacyJsonMapper` + controllers legacy conservan las claves y anidamientos históricos de `Valor`, `ValorMovimiento`, `ProveedorValor`, `Bancaria` y `Ejercicio` (cuenta, valor, bancaria, auditoría y detalle) sin exponer entidades JPA.

### Changed (Fase 4)

- `Valor`, `ValorMovimiento`, `ProveedorPago`, `ProveedorValor`, `Ejercicio` y `Cuenta` suman los campos de auditoría `created`/`updated` para preservar las respuestas legacy; se mantienen constructores compatibles para los llamadores existentes.
- `ProveedorMovimiento.ordenPagos` se completa con los pagos de la factura y el resumen de la orden de pago vía puerto público, sin la relación JPA legacy.
- `BancariaPersistenceTest` recrea en H2 las FK que el esquema MySQL declara fuera de la aplicación; se retiró el test de coexistencia con la entidad legacy eliminada.

### Removed (Fase 4)

- Paquetes `legacy/` de `contable/ejercicio`, `contable/bancaria`, `contable/bancoMovimiento`, `pagos/valorMovimiento`, `pagos/proveedorPago` y `pagos/proveedorValor` (10 archivos); services/repositorios raíz duplicados y el uso de modelos legacy en consumidores. Sin cambios de rutas, permisos, DDL, configuración ni dependencias; sin `@Query`, SQL escrito a mano ni `@RequestParam` nuevos.

### Tests (Fase 4)

- `mvn clean test`: **2526 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. `cross-slice-baseline.txt` 411 → **409**; `controller-entity-baseline.txt` 12 y `query-annotation-baseline.txt` 7 sin cambios.
- Suites nuevas: `EjercicioServiceTest`, `FindAllBancariasUseCaseImplTest`, `BancoMovimientoServiceTest`, `ValorMovimientoExtendedUseCasesTest`, `ValorMovimientoMapperTest`, `ProveedorPagoExtendedUseCasesTest`, `ProveedorValorUseCasesTest` y `JpaProveedorMovimientoRepositoryAdapterTest` (23 tests). Se actualizaron las suites de consumidores y E2E afectadas.

### Added (Fase 5, parte 1 — académico/dependencias)

- **refactor(hexagonal)**: se crearon los slices completos `academico/materia`, `dependencias/localidad`, `dependencias/provincia` y `dependencias/facultadPagoCuenta` con dominio puro, puertos de entrada/salida, casos de uso, servicios de aplicación, entidades/mappers/repositorios/adaptadores y controllers/DTOs/mappers web. Se preservaron rutas y alias (`/materia`, `/localidad`, `/provincia`, `/facultadpagocuenta` y `/api/tesoreria/core/...`), status y mensajes legacy de excepción; `LocalidadController` conserva el `200` de error histórico y `ProvinciaController` mantiene el `@RequestParam("nombre")` preexistente del contrato.
- **refactor(dependencias/facultad)**: `FacultadLectivo`, `FacultadLectivoSede` y `FacultadPersona` pasaron al slice con modelos, puertos, casos de uso (`GetFacultadLectivosByLectivoUseCase`, `GetFacultadPersonasByPersonaUseCase`, `GetFacultadLectivoSedesByDisenhoUseCase`), entidades de vista, repositorios y adaptadores; `FacultadService` y `FacultadController` usan el dominio propio sin repositorios legacy.
- **refactor(dependencias/geografica)**: `GeograficaLectivo` pasó al slice con modelo, puerto, caso de uso, entidad de vista y adaptador; `GeograficaService` y `GeograficaController` conservan `GET /geografica/lectivo/{lectivoId}`.
- **refactor(academico/carrera)**: `CarreraKey` (`vw_carrera_key`) pasó al slice con puerto, caso de uso `GetCarreraKeysByFacultadIdUseCase`, entidad, repositorio, adaptador y `CarreraKeyService`; `SheetService` lo consume desde el slice.

### Changed (Fase 5, parte 1)

- **refactor(consumidores)**: `RegenerarAsientoIngresoUseCaseImpl` consume `FacultadPagoCuentaPort` (adaptador hacia `GetFacultadPagoCuentaByUniqueUseCase`), `CaptureDomicilioUseCaseImpl` consume `UbicacionDomicilioPort` (adaptador hacia `SyncProvinciaUseCase`/`SyncLocalidadUseCase`, que leen la facultad vía `GetFacultadByIdUseCase` cuando falta el dato local), y `GetConsultaPersonaUseCaseImpl` (UM Hub) consume `UbicacionNombrePort` (adaptador hacia `FindProvinciaByUniqueUseCase`/`FindLocalidadByUniqueUseCase`). `ContratoRioService` usa el `ProvinciaService` del slice y `SheetService` usa `CarreraKeyService` del slice de carrera.
- **refactor(provincia/localidad)**: la sincronización desde la API de facultad se movió a adaptadores de los slices (`ProvinciaFacultadClientAdapter`/`LocalidadFacultadClientAdapter`) usando `GetFacultadByIdUseCase`; se retiraron los consumers raíz `ProvinciaFacultadConsumer` y `LocalidadFacultadConsumer`.

### Removed (Fase 5, parte 1)

- Se retiraron de la raíz los controllers, services, repositorios, modelos y excepciones de `Materia`, `Localidad`, `Provincia` y `FacultadPagoCuenta`; los modelos/repositorios/servicios de vista de `CarreraKey`, `FacultadLectivo`, `FacultadLectivoSede`, `FacultadPersona` y `GeograficaLectivo`; y los consumers externos de localidad/provincia. Se eliminan entradas obsoletas de las allowlists: `cross-slice-baseline.txt` 407 → **405** entradas y `controller-entity-baseline.txt` 12 → **10**.

### Tests (Fase 5, parte 1)

- `mvn clean test`: **2556 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde.
- Suites nuevas: `MateriaControllerTest`, `MateriaServiceTest`, `LocalidadControllerTest`, `LocalidadServiceTest`, `ProvinciaControllerTest`, `ProvinciaServiceTest`, `FacultadPagoCuentaControllerTest`, `FacultadPagoCuentaServiceTest`, `SyncProvinciaUseCaseImplTest`, `SyncLocalidadUseCaseImplTest`, `FacultadViewUseCasesTest`, `GetGeograficaLectivoByLectivoUseCaseImplTest`, `GetCarreraKeysByFacultadIdUseCaseImplTest`, `FacultadPagoCuentaAdapterTest`, `UbicacionNombreAdapterTest`, `UbicacionDomicilioAdapterTest` y `FacultadControllerTest`; se actualizaron `RegenerarAsientoIngresoUseCaseImplTest` y `GetConsultaPersonaUseCaseImplTest`.

### Added (Fase 5, parte 2 — compras/proveedores)

- **refactor(hexagonal)**: se crearon los slices `compras/compra` y `compras/costoParameter` con dominio puro, puertos de salida, servicios de aplicación, adaptadores y controllers con las mismas rutas, alias, status y permisos legacy. `compras/compra` absorbe los comandos `Compra` y `Costo` (comprobantes, valores, órdenes de pago, asignaciones de costos y depuración/recalculo) mediante el puerto `CompraGateway` y su adaptador hacia puertos públicos de los slices dueños; `compras/costoParameter` expone `GET /costoParameter/` con DTOs propios que preservan el JSON anidado de artículos, comprobantes, ubicaciones y ubicaciones-artículo.
- **refactor(puertos)**: se ampliaron los puertos públicos de `compras/proveedorMovimiento` (`UpdateProveedorMovimientoCanceladoUseCase` con cancelado/fecha de anulación), `compras/proveedorArticulo` (`ProveedorArticuloComandoUseCase`), `pagos/entrega` (`EntregaComandoUseCase`), `contable/asiento` (`AsientoHeaderUseCase` + `AsientoHeaderAdapter`), `contable/cuentaMovimiento` (`CreateCuentaMovimientoLineaUseCase`), `pagos/proveedorValor` (alta por IDs), `pagos/valorMovimiento` y `contable/bancoMovimiento` (overloads con request), y `track` (alta por descripción).
- **refactor(pagos/proveedorPago)**: `ProveedorPagoSincronizacionService` y el query custom raíz se migraron al slice como `ProveedorPagoSincronizacionService`, `SincronizarFechaPagoProveedorUseCase`, `ProveedorPagoSincronizacionQueryPort` y `ProveedorPagoSincronizacionQueryAdapter`, sin Criteria sobre entidades de otros slices; `SheetService` consume el servicio del slice.
- **refactor(pagos/valorMovimiento, pagos/proveedorValor)**: `ValorController`, `ValorMovimientoController` y `ProveedorValorController` pasaron a sus slices con mappers de JSON legacy propios (cuenta, valor, movimiento, bancaria y movimiento de proveedor anidados), conservando rutas y respuestas.
- Tests nuevos: `SincronizarFechaPagoProveedorUseCaseImplTest`, `ProveedorPagoSincronizacionQueryAdapterTest`, `CostoParameterGatewayAdapterTest`, `CompraControllerTest`, `CompraServiceAnularComprobanteTest`, `CompraServiceAnulateValorEjercicioTest` y `CompraServiceAddValoresBancariaTest`; se actualizaron `PagosValoresControllerTest` y las pruebas afectadas.

### Changed (Fase 5, parte 2)

- `PagosValoresController` (legacy raíz) usa el `CompraService` del slice `compras/compra`; `SheetService` usa `ProveedorPagoSincronizacionService` del slice `pagos/proveedorPago`.
- `CompraGatewayAdapter` compone los puertos públicos de los slices para: movimientos de proveedor, pagos aplicados, valores, banco, artículos de factura, entregas, trazas y contabilidad; el contraasiento conserva el comprobante de transacción `99` y el orden devuelto por la reserva.

### Removed (Fase 5, parte 2)

- Se retiraron de la raíz `CompraController`, `CostoController`, `CostoParameterController`, `ValorController`, `ValorMovimientoController`, `ProveedorValorController`, `CompraService`, `CostoService`, `CostoParameterService`, `ProveedorPagoSincronizacionService`, `ProveedorSearchService` (sin consumidores), los repositorios custom de sincronización de pagos, `CostoParameterDto`, `AsignacionCostoDto` y las excepciones raíz `ComprobanteAnulacionException`/`PermisoInsuficienteException`. No cambian endpoints, permisos, DDL ni configuración; sin `@Query`, SQL manual ni `@RequestParam` nuevos. `FacturacionElectronica*` raíz queda para el cluster cobranzas/pagos.

### Tests (Fase 5, parte 2)

- `mvn clean test`: **2560 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists sin cambios: `cross-slice-baseline.txt` 405 entradas (407 líneas), `controller-entity-baseline.txt` 10, `query-annotation-baseline.txt` 7.

### Added (Fase 5, parte 3a — facturación electrónica, débito y tipo pago fecha)

- **refactor(chequera/facturacionElectronica)**: se migró el CRUD de recibos de facturación electrónica (`FacturacionElectronicaController`, `FacturacionElectronicaService`, modelo, repositorio y excepción) a la capa hexagonal del slice. `FacturacionElectronicaService` usa puertos de salida propios para persistencia, auditoría de lote y alta de pendientes de envío; `FacturacionElectronicaPublicUseCase` expone las operaciones públicas consumidas por `chequeraPago` y `facturacionElectronicaAutomatica`; `SheetService` y `FacturacionElectronicaDataAdapter` resuelven pago y comprobante mediante puertos públicos.
- **refactor(chequera/facturacionElectronica, chequera/envio/auditoria)**: `ChequeraFacturacionElectronicaController`, `ReciboMessageCheckController` y `ChequeraMessageCheckController` pasaron a controllers de sus slices, conservando rutas cortas/largas, status y mensajes. Se agregó `CrearPendientesEnvioFacturacionUseCase` en `chequera/facturacionElectronicaEnvio`.
- **refactor(cobranza/debito)**: nuevo slice `cobranza/debito` con dominio puro, puerto/repositorio/adapter JPA y `DebitoService`; `DebitoController` conserva todas las rutas legacy (`/debito` y alias largo), filtros por CBU/VISA/Santander y comportamiento de `PUT`; se actualizaron consumidores de `chequera` y `cobranza` para usar el slice.
- **refactor(pagos/tipoPagoFecha)**: nuevo slice `pagos/tipoPagoFecha` con modelos de acreditación/pago, repositorio de vistas, mapeo al DTO legacy y controller `/tipopagofecha` + alias; `TipoPagoFechaAcreditacionService` queda disponible para `SheetService`. `TipoPagoFechaService` conserva la regla histórica: acreditaciones con `tipoPagoId != 18` y pagos con `tipoPagoId == 18`.
- Tests nuevos: `FacturacionElectronicaServiceTest` (actualizado), `FacturacionElectronicaControllerTest`, `ChequeraMessageCheckControllerTest`, `DebitoServiceTest`, `TipoPagoFechaServiceTest` y `TipoPagoFechaControllerTest`; se actualizaron `SheetServiceLibroIvaTest`, `FindPagosPendientesFacturaUseCaseImplTest` y `PagoFacturableCriteriaRepositoryImplTest`.

### Changed (Fase 5, parte 3a)

- `SheetService` usa los slices `chequera/facturacionElectronica` y `pagos/tipoPagoFecha`; `PagoFacturableAdapter` y `FindPagosPendientesFacturaUseCase` consumen `FacturacionElectronicaPublicUseCase`; `PagoFacturableCriteriaRepositoryImpl` referencia la entidad del slice de facturación.
- `bootstrap.yml` actualiza `summary-entities` a `FacturacionElectronicaEntity` para conservar la auditoría resumida del alta masiva.

### Removed (Fase 5, parte 3a)

- Se retiraron de la raíz `FacturacionElectronicaController/Service`, `ChequeraFacturacionElectronicaController/Service`, los controllers y DTOs root de `TipoPagoFecha`, los modelos/repositorios/servicios de vistas `TipoPagoFecha*`, el controller/service/modelo/repositorio/excepción de `FacturacionElectronica`, `ChequeraMessageCheckController`, `ReciboMessageCheckController`, `DebitoController/Service`, el modelo/repositorio/excepción de `Debito`. Sin cambios de rutas, permisos ni DDL; se conserva el `@RequestParam` preexistente de `FacturacionElectronicaController.findAllByPeriodo`; sin `@Query` ni SQL manual nuevos.

### Tests (Fase 5, parte 3a)

- `mvn clean test`: **2566 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists sin cambios (405 entradas / 10 / 7).

### Added (Fase 5, parte 4a — base contable)

- **refactor(contable/contabilidad)**: nuevo slice con `ContabilidadController` (`/contabilidad` + alias `/api/tesoreria/core/contabilidad`), `ContabilidadService` (`ContabilidadUseCase`), `ContabilidadGateway`/`ContabilidadGatewayAdapter`, modelos `SaldosCuenta`, `EjercicioContable`, `AsientoContable`, `CuentaMovimientoData`, `SumaCuentaData`, `ProveedorMovimientoData`, `EntregaData` y reglas `ContabilidadCalculos`.
- **refactor(contable/asiento y cuentaMovimiento)**: `CreateCuentaMovimientoUseCase` suma alta completa por primitivos para el traspaso de líneas del gateway contable.
- Tests movidos/ampliados al slice: `ContabilidadSaldosPorCuentaTest`, `EjercicioBloqueadoConsumidoresTest` y `ContabilidadServiceTest`; `BalanceServiceExcelTest`, `MayorConsultaServiceTest` y `SumasSaldosServiceTest` se actualizaron a la base contable.

### Changed (Fase 5, parte 4a)

- `BalanceService`, `MayorConsultaService`, `SumasSaldosService`, `SumasSaldosFila`, `CuentaPersistenceTest`, `EjercicioDevE2E` y `RegenerarAsientoIngresoUseCaseImpl` consumen el puerto/exception/modelos del slice `contable/contabilidad`; se preservan saldos, bloqueo por ejercicio, eliminación, contraasiento y ajuste de asiento de costo.

### Removed (Fase 5, parte 4a)

- Se retiraron de la raíz `ContabilidadController`, `ContabilidadService`, `SaldosCuenta`, `ContableException` y `EjercicioBloqueadoException`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

### Tests (Fase 5, parte 4a)

- `mvn clean test`: **2585 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists sin cambios (401/10/7).

### Added (Fase 5, parte 4b — reportes contables: balance, mayor y sumas y saldos)

- **refactor(contable/balance)**: nuevo slice con `BalanceController` (mismas rutas `/balance` y `/api/tesoreria/core/balance`: `GET /sumasysaldos/{desde}/{hasta}`, `POST /sumasysaldos/consulta`, `POST /mayor/consulta`, `GET /mayor/{numeroCuenta}/{desde}/{hasta}`), `BalanceExceptionAdvice`, `BalanceService`, `MayorConsultaService`, `SumasSaldosService`, `MayorConsultaException` y modelos propios de dominio (`SaldosCuenta`, `EjercicioReporte`, `CuentaReporte`, `MovimientoReporte`, `ComprobanteReporte`, `ProveedorPagoReporte`, `ProveedorMovimientoReporte`, `ValorMovimientoReporte`, `ProveedorValorReporte`, `ValorReporte`, `MayorConsultaRequest/Response` y variantes, `SumasSaldosRequest/Response/Fila`).
- **refactor(contable/balance)**: `ContabilidadReportesGateway`/`ContabilidadReportesGatewayAdapter` componen los puertos públicos de contabilidad, ejercicio, cuenta, cuentaMovimiento, comprobante, proveedorPago, proveedorMovimiento, valorMovimiento, proveedorValor y valor; `ContabilidadUseCase` suma overloads por `LocalDate` para saldos iniciales y saldos agrupados. Se preservan el cálculo de saldos, acumulado corrido entre ejercicios, apertura en el primer día, reglas de selección y códigos de error.
- Tests movidos al slice: `BalanceControllerExcelTest`, `BalanceControllerMayorTest`, `BalanceServiceExcelTest`, `MayorConsultaServiceTest` y `SumasSaldosServiceTest`; `CuentaPersistenceTest` actualizado al gateway nuevo.

### Changed (Fase 5, parte 4b)

- `BalanceService`, `MayorConsultaService`, `SumasSaldosService` y `SumasSaldosFila` dejan la raíz y pasan a `contable/balance`; el Excel, las consultas JSON y los rechazos de negocio conservan el mismo contrato HTTP y contenido. `ContabilidadUseCase` conserva sus métodos existentes y agrega overloads por `LocalDate`.

### Removed (Fase 5, parte 4b)

- Se retiraron de la raíz `BalanceController`, `BalanceExceptionAdvice`, `BalanceService`, `MayorConsultaService`, `MayorConsultaException`, los DTOs de mayor y `SumasSaldosService`/`SumasSaldosFila`/request/response. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

### Tests (Fase 5, parte 4b)

- `mvn clean test`: **2585 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists sin cambios (401/10/7). Diagrama nuevo: `docs/hexagonal-balance.mmd`.

### Added (Fase 5, parte 5a — personas y notificaciones)

- **refactor(personas/personaBeneficiario)**: nuevo slice con `PersonaBeneficiarioController` (mismas rutas `/personaBeneficiario` + alias), `PersonaBeneficiarioService`/`PersonaBeneficiarioUseCase`, dominio `PersonaBeneficiario`/`PersonaBeneficiarioPersona`, port `PersonaBeneficiarioRepository` + adapter JPA, entidad/mapper, `PersonaBeneficiarioException` y DTOs/mapper web. El adapter enriquece la persona anidada mediante `GetPersonaByUniqueIdUseCase`.
- **refactor(personas/personaSuspendido)**: nuevo slice con `PersonaSuspendidoController` (`/personaSuspendido` + alias; conserva los 5 endpoints y el `400` de negocio), `PersonaSuspendidoService`/`PersonaSuspendidoUseCase`, dominio `PersonaSuspendido`, persistencia JPA (tabla `persona_suspendido` y unicidad `persona_id`/`documento_id`), `PersonaSuspendidoException` y DTOs/mapper web. `NotificacionResultadoListener` y `SheetService` consumen el puerto nuevo.
- **refactor(personas/postal)**: nuevo slice con `PostalController` (`/postal` + alias), `PostalService`/`PostalUseCase`, dominio `Postal`, persistencia JPA (tabla `postal`, columnas `pos_*`), `PostalException`, DTOs/mapper web.
- **refactor(notificacion)**: nuevo slice con `NotificacionController` (`/notificacion` + alias; conserva `202`/`200` y textos de los 4 endpoints), `NotificacionService`/`NotificacionUseCase`, `NotificacionExamenService`/`NotificacionExamenUseCase` + persistencia JPA de `notificacion_examen`, `NotificacionGateway`/`NotificacionGatewayAdapter` y modelos de correo/lectura propios. El gateway compone los puertos públicos de domicilio, facultad, personaSuspendido, proveedorMovimiento, proveedor, comprobante, proveedorValor, valorMovimiento y valor; `NotificacionOrdenPagoAdapter` pasó a `pagos/ordenPago/infrastructure/adapter` consumiendo `NotificacionUseCase`. Se mantienen los mensajes, destinatarios, cuerpos `MessageFormat` y referencias `PERSONA_SUSPENDIDO`/`PROVEEDOR_MOVIMIENTO`.
- **refactor(chequera/chequera y personas/domicilio)**: `PublicarCorreoUseCase` como puerto público de correo implementado por `CorreoEventPublisher` (sobrecarga primitiva sin exponer el evento en dominio); `GetDomicilioByUniqueUseCase` suma `findOptionalByUnique` para la notificación sin excepción.
- Tests nuevos: `PersonaBeneficiarioServiceTest`, `PersonaBeneficiarioControllerTest`, `PersonaSuspendidoServiceTest`, `PersonaSuspendidoControllerTest`, `PostalServiceTest`, `PostalControllerTest`, `NotificacionServiceTest`, `NotificacionExamenServiceTest`, `NotificacionControllerTest`; actualizados `NotificacionResultadoListenerTest` y `CorreoEventPublisherTest`.

### Changed (Fase 5, parte 5a)

- `ContratoAcreditacionService`, `SheetService`, `NotificacionResultadoListener` y `NotificacionOrdenPagoAdapter` consumen los puertos/dominios nuevos. Se preservaron rutas, alias, status, textos y JSON legacy; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

### Removed (Fase 5, parte 5a)

- Se retiraron de la raíz `PersonaBeneficiarioController`, `PersonaSuspendidoController`, `PostalController`, `NotificacionController`, sus services, modelos, repositorios y excepciones, `NotificacionService`, `NotificacionExamenService` y `OrdenPagoNotificacionAdapter`. Sin cambios de rutas, permisos, configuración ni DDL.

### Tests (Fase 5, parte 5a)

- `mvn clean test`: **2613 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists sin cambios (401/10/7). Diagramas nuevos: `docs/hexagonal-personaBeneficiario.mmd`, `docs/hexagonal-personaSuspendido.mmd`, `docs/hexagonal-postal.mmd` y `docs/hexagonal-notificacion.mmd`.

### Added (Fase 5, parte 5b — sistema, corte 1)

- **refactor(sistema/ldap)**: nuevo slice con `UsuarioLdapController` (`/usuarioldap` + alias; conserva el `GET /add` con `@RequestParam` preexistente y el `404` de `findByDocumento`), `UsuarioLdapService`/`UsuarioLdapUseCase`, `InfoLdapService`/`InfoLdapUseCase`, modelos `UsuarioLdap`/`InfoLdap`, entidades/mapper/repositorios/adapters JPA (`usuarios_ldap`, `info_ldap`), `UsuarioLdapException`/`InfoLdapException` y DTOs/mapper web.
- **refactor(sistema/tool)**: nuevo slice con `ToolController` (`/tool/mailvalidate` + alias) y `ToolService`/`ToolUseCase` con la misma validación `InternetAddress` y rechazo de `ñ`; los adaptadores `JpaChequeraEnvioAltaReaderAdapter`, `JpaEnvioBandejaReaderAdapter` y `ValidadorEmailAdapter` consumen `ToolUseCase` (se retiró la entrada de `ValidadorEmailAdapter` de `cross-slice-baseline.txt`).
- **refactor(contable/coeficienteInflacion)**: nuevo slice con `CoeficienteInflacionController` (`/coeficienteinflacion` + alias), `CoeficienteInflacionService`/`CoeficienteInflacionUseCase`, dominio, entidad/mapper/repositorio/adapter JPA (sin `@Query`, consulta derivada `findByAnhoAndMes`), excepción y DTOs/mapper; se retiró la entrada de `CoeficienteInflacionRepository` de `query-annotation-baseline.txt`. `AsientoInflacionService` consume el slice nuevo.
- **refactor(controllers existentes)**: `BancariaController` y `BancariaExceptionAdvice` pasaron a `contable/bancaria`; `BancoMovimientoController` a `contable/bancoMovimiento`; `EjercicioController` a `contable/ejercicio`; `ContratadoPersonaController` a `contratos/contrato` (usa `ContratadoPersonaQueryService`); `OrdenPagoDetalleController` a `pagos/ordenPago` (usa `OrdenPagoDetalleViewQueryService`); `TipoChequeraFacultadLectivoGeograficaCantidadController` a `chequera/tipoChequera` (usa la query service del slice). Se retiraron los wrappers `ContratadoPersonaService`, `OrdenPagoDetalleService`, `TipoChequeraFacultadLectivoGeograficaCantidadService` y `LegacyJsonMapper` (la cuenta anidada de `BancariaController` se compone en el propio controller); `EjercicioExceptionAdvice` permanece en raíz hasta migrar `AsientoInflacionController`.
- Tests nuevos: `UsuarioLdapServiceTest`, `ToolControllerTest`, `CoeficienteInflacionServiceTest`; actualizados `BancariaControllerTest`, `EjercicioControllerTest`, `BancariaDevE2E`, `EjercicioDevE2E`, `AsientoInflacionServiceTest`, `AsientoInflacionEjercicioTest` y el listener de notificación.

### Removed (Fase 5, parte 5b, corte 1)

- Se retiraron de la raíz `UsuarioLdapController/Service`, `InfoLdapService`, `UsuarioLdap`/`InfoLdap` (modelos/repositorios/excepciones), `ToolController/Service`, `CoeficienteInflacionController/Service` (modelo/repositorio/excepción), `BancariaController/Advice`, `BancoMovimientoController`, `EjercicioController`, `ContratadoPersonaController/Service`, `OrdenPagoDetalleController/Service`, `TipoChequeraFacultadLectivoGeograficaCantidadController/Service` y `LegacyJsonMapper`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@RequestParam` nuevos (se conserva el preexistente de `UsuarioLdapController`).

### Tests (Fase 5, parte 5b, corte 1)

- `mvn clean test`: **2618 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 403 → **402 líneas** (400 entradas), `controller-entity-baseline.txt` 11 líneas (10 entradas) y `query-annotation-baseline.txt` 8 → **7 líneas** (6 entradas). Diagramas nuevos: `docs/hexagonal-ldap.mmd`, `docs/hexagonal-tool.mmd` y `docs/hexagonal-coeficienteInflacion.mmd`.

### Changed (Limpieza punto 5 — cierre de `estadoChequera` y `extern/facultad/pendienteInfo`)

- **refactor(chequera/estadoChequera)**: sin deuda en `cross-slice-baseline.txt` (5 entradas retiradas). Read models locales (`ChequeraSerieEstado`, `PersonaEstado`, `HabilitacionTesoreriaEstado`, `HabilitacionTesoreriaSolicitud`, `AlternativaEstado`, `CuotaPagoEstado`, `PagoEstado`, `DebitoChequeraEstado`, `RecalcularPagoEstado`), gateways outbound `EstadoChequeraGateway`/`RecalcularPagadoGateway` y adaptadores `EstadoChequeraGatewayAdapter`/`RecalcularPagadoGatewayAdapter` sobre puertos públicos. `GetEstadoChequeraUseCaseImpl`, `Find/SaveHabilitacionDeudorUseCaseImpl`, `RecalcularPagadoUseCaseImpl` y `EstadoChequeraController` ya no importan servicios/modelos/excepciones de otros slices; se conservan cálculos, fechas, `400/404/502` y JSON de `report-service`.
- **refactor(extern/facultad/pendienteInfo)**: sin deuda en `cross-slice-baseline.txt` (1 entrada retirada). `PendienteInfoFacultadConsumer` resuelve la URL con `GetFacultadUrlUseCase` en lugar de `FacultadUrlResolver`.
- **feat(extern/facultad/tesoreriaEstado)**: puerto público `SaveTesoreriaEstadoUseCase`/`SaveTesoreriaEstadoUseCaseImpl`; **feat(cobranza/debito)**: `ChequeraDebitoUseCase.findAllByChequera` para el gateway de estado.

### Tests (Limpieza punto 5 — cierre de `estadoChequera` y `extern/facultad/pendienteInfo`)

- `mvn clean test`: **2755 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 280 → **274 líneas** (278 → **272 entradas**), `controller-entity-baseline.txt` 1 línea (0 entradas) y `query-annotation-baseline.txt` 1 línea (0 entradas).
- Tests nuevos: `EstadoChequeraGatewayAdapterTest` (3), `RecalcularPagadoGatewayAdapterTest` (1), caso de chequera inexistente en `FindHabilitacionDeudorUseCaseImplTest` y `502` en `EstadoChequeraControllerTest`; actualizados `GetEstadoChequeraUseCaseImplTest`, `SaveHabilitacionDeudorUseCaseImplTest`, `RecalcularPagadoUseCaseImplTest`, `EstadoChequeraControllerTest`, `PendienteInfoFacultadConsumerTest` y `MateriasInscriptasEnsambladoTest`.
- Verificación con datos reales (contenedor reconstruido): JSON idéntico en `GET /api/tesoreria/core/chequera/estado/4/401/2303/1`; `400` en `/estado/1/2/999999/1` y `403` en `/estado/4/401/2303/habilitacionDeudor` conservan status/error/mensaje (timestamp variable). Diagramas actualizados: `docs/hexagonal-estadoChequera.mmd` y `docs/hexagonal-pendienteInfo.mmd`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

> Basado en el working tree al 2026-12-21 (punto 5, cierre de estadoChequera y pendienteInfo): se retiraron 6 entradas de la allowlist cross-slice (5 de estadoChequera + 1 de pendienteInfo), se reemplazaron imports de servicios/modelos/excepciones de otros slices o legacy por gateways outbound, read models locales, puertos públicos y excepciones locales, preservando rutas, permisos, cálculos, status y JSON; sin cambio de `16.0.2` en `pom.xml` por ahora.

### Changed (Limpieza punto 4 — facturación electrónica y facultad)

- **refactor(chequera/facturacionElectronica)**: sin deuda en `cross-slice-baseline.txt` (2 entradas retiradas). `ReciboFacturacionElectronica` usa el enum local `EstadoEnvioFacturacion`; `FacturacionElectronicaDataAdapter` compone `GetChequeraSerieByUniqueUseCase`, `FindPagosByChequeraUseCase`, `GetChequeraPagoByIdUseCase`, `GetComprobanteByIdUseCase`, `EnvioFacturacionConsultaUseCase` y `FacturacionElectronicaService` propio. Puertos públicos nuevos `FindChequeraDeReciboUseCase` (`FindChequeraDeReciboUseCaseImpl`) y `SedeAccessUseCase` (implementado también por `SedeAccessAdapter`); se conservan detalle, delegación, planilla y JSON.
- **refactor(chequera/facturacionElectronicaAutomatica)**: sin deuda en `cross-slice-baseline.txt` (2 entradas retiradas). `PagoFacturableAdapter` compone `FindPagosFacturablesCandidatosUseCase` (nuevo puerto público en `chequeraPago` con `PagoFacturableCandidatoRepositoryAdapter` Criteria sobre `ChequeraPagoEntity`), `TrabajoFacturacionRepository.findChequeraPagoIdsEnCola`, `GetChequeraPagoByIdUseCase`, `GetComprobanteByIdUseCase` y `FacturacionElectronicaPublicUseCase`; conserva inner joins, filtros, exclusiones, orden y límite. Se eliminan `PagoFacturableCriteriaRepository`/`Impl`; el test de integración ahora prueba `PagoFacturableRepository`.
- **refactor(chequera/facturacionElectronicaEnvio)**: sin deuda en `cross-slice-baseline.txt` (2 entradas retiradas). `EnvioFacturacionService` depende de `EnvioFacturacionGateway`, implementado por `EnvioFacturacionGatewayAdapter` sobre `FindChequeraDeReciboUseCase`/`SedeAccessUseCase` con `ChequeraEnvioFacturacion` local; `EnvioFacturacionConsultaUseCaseImpl` separa la consulta para evitar el ciclo de beans; el `404` usa `EnvioFacturacionNotFoundException` local.
- **refactor(dependencias/facultad)**: sin deuda en `cross-slice-baseline.txt` (2 entradas retiradas). `FacultadService`/`FacultadController` usan `FacultadException` local con el mismo mensaje y `400`; nuevo puerto público `GetFacultadUrlUseCase`/`GetFacultadUrlUseCaseImpl` con la resolución `apiserver`/`apiport` (80 por defecto); los consumidores que capturaban la excepción legacy pasan a `RuntimeException`.
- **refactor(extern/facultad/tesoreriaEstado)**: sin deuda en `cross-slice-baseline.txt` (2 entradas retiradas). Dominio puro sin `Jsonifyable`; `TesoreriaEstadoFacultadConsumer` usa `GetFacultadUrlUseCase` en lugar de `FacultadUrlResolver`; log de `GetDeudaExamenUseCaseImpl` adaptado al dominio sin `jsonify()`.

### Tests (Limpieza punto 4 — facturación electrónica y facultad)

- `mvn clean test`: **2750 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 290 → **280 líneas** (288 → **278 entradas**), `controller-entity-baseline.txt` 1 línea (0 entradas) y `query-annotation-baseline.txt` 1 línea (0 entradas).
- Tests nuevos: `GetFacultadUrlUseCaseImplTest` (2), `FindChequeraDeReciboUseCaseImplTest` (1) y `EnvioFacturacionGatewayAdapterTest` (1); actualizados `EnvioFacturacionServiceTest`, `EnvioFacturacionControllerTest`, `FacultadControllerTest`, `TesoreriaEstadoFacultadConsumerTest`, `FacturacionElectronicaChequeraControllerTest` y `PagoFacturableCriteriaRepositoryImplTest`.
- Verificación con datos reales (contenedor reconstruido): JSON idéntico en `GET /api/tesoreria/core/facultad/`, `/facultad/1`, `/api/tesoreria/core/facturacionElectronica/552914`, `/pago/2824305`, `/pago/2824305/existe`, `/api/tesoreria/core/chequera/facturacionElectronica/automatica/estado` y `POST /api/tesoreria/core/chequera/facturacionElectronica/automatica/trabajos` (`{"estado":"EMITIDA","page":0,"size":1}`); los `400/403` conservan status, error y mensaje (timestamp variable). Diagramas actualizados: `docs/hexagonal-facturacionElectronica.mmd`, `docs/hexagonal-facturacionElectronicaAutomatica.mmd`, `docs/hexagonal-facturacionElectronicaEnvio.mmd`, `docs/hexagonal-facultad.mmd` y `docs/hexagonal-tesoreriaEstado.mmd`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

> Basado en el working tree al 2026-12-21 (punto 4, facturación electrónica y facultad): se retiraron 10 entradas de la allowlist cross-slice (2+2+2+2+2), se reemplazaron imports de servicios/modelos/entidades/excepciones de otros slices o legacy por puertos públicos, gateways outbound, read models/enums locales y excepciones locales, preservando rutas, contratos REST, validaciones, `404/400` y JSON; sin cambio de `16.0.2` en `pom.xml` por ahora.

### Added (Limpieza punto 3 — slices chicos: compras/pedidos, arancelCalculo, materiasInscriptas y asientoSueldos)

- **refactor(compras/pedidos/compraAutoridadUsuario)**: sin deuda en `cross-slice-baseline.txt` (1 entrada retirada). `CompraAutoridadUsuarioService` depende de `CompraAutoridadUsuarioGateway`; read models locales `PerfilAutoridadResumen`, `ReferenciaAutoridad` y `UsuarioAutoridadResumen`; `CompraAutoridadUsuarioGatewayAdapter` compone `GetPerfilByIdUseCase`, `GetReferenciaByEjercicioUseCase` y `GetUsuarioByIdUseCase`. Se conservan validaciones, cálculo del límite, fail-closed y JSON.
- **refactor(compras/pedidos/compraCotizacionTramo)**: sin deuda en `cross-slice-baseline.txt` (1 entrada retirada). `CompraCotizacionTramoService` depende de `CompraCotizacionTramoGateway` con `ReferenciaCotizacion` local y adaptador sobre `GetReferenciaByEjercicioUseCase`; se conservan validaciones y resolución del mínimo.
- **refactor(chequera/arancelCalculo)**: sin deuda en `cross-slice-baseline.txt` (2 entradas retiradas). `CalcularArancelUseCaseImpl` usa `ArancelCalculoGateway` y read models locales (`ChequeraSerieArancel`, `TipoChequeraArancel`, `FacultadArancel`, `LectivoArancel`, `GuaraniUbicacionArancel`); `ArancelCalculoGatewayAdapter` compone los puertos públicos de chequeraSerie, tipoChequera, facultad, lectivo y guaraníUbicación. `ArancelCalculoController` usa `ArancelCalculoException` local para el `404`; se conservan reglas, advertencias y JSON.
- **refactor(chequera/materiasInscriptas)**: sin deuda en `cross-slice-baseline.txt` (2 entradas retiradas). `GetMateriasInscriptasUseCaseImpl` usa `MateriasInscriptasGateway` con read models locales (`ChequeraSerieMaterias`, `TipoChequeraMaterias`, `InscripcionMateriasSium`, `MateriaCursadaSium`, `InscripcionGuaraniMaterias`, `MateriaGuaraniCursada`, `FacultadMaterias`, `LectivoMaterias`) y `MateriasInscriptasGatewayAdapter` sobre los puertos públicos de chequeraSerie, tipoChequera, pendienteInfo, facultad, lectivo y cursada Guaraní; se agregó `FindInscripcionesGuaraniUseCase` en `extern/guarani/cursada`. `MateriasInscriptasController` traduce la serie inexistente con `MateriasInscriptasException` local a `400`. Se conservan fuentes, agrupado, warnings seguros y JSON.
- **refactor(contable/asientoSueldos)**: sin deuda en `cross-slice-baseline.txt` (2 entradas retiradas). `AsientoSueldosService` depende de `AsientoSueldosGateway`; read models locales `AsientoSueldosCabecera` y `AsientoSueldosMovimiento`; `AsientoSueldosGatewayAdapter` compone los puertos públicos de asiento, cuentaMovimiento, cuenta y reserva de orden. Se amplió `AsientoHeaderUseCase` (`find`, `update`, `deleteById` y `Header`) y `DeleteAsientoUseCase` (`deleteAsientoComprobante`); `AsientoSueldosController` conserva el `409 CONFLICTO` con `AsientoSueldosConflictoException` local. Se conservan vínculo, borrado acotado y validaciones.

### Tests (Limpieza punto 3 — slices chicos: compras/pedidos, arancelCalculo, materiasInscriptas y asientoSueldos)

- `mvn clean test`: **2746 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 298 → **290 líneas** (296 → **288 entradas**), `controller-entity-baseline.txt` 1 línea (0 entradas) y `query-annotation-baseline.txt` 1 línea (0 entradas).
- Tests nuevos/actualizados: `CompraAutoridadUsuarioServiceTest`, `CompraAutoridadUsuarioGatewayAdapterTest`, `CompraCotizacionTramoServiceTest`, `CompraCotizacionTramoGatewayAdapterTest`, `CalcularArancelUseCaseImplTest`, `ArancelCalculoGatewayAdapterTest`, `GetMateriasInscriptasUseCaseImplTest`, `GetMateriasGuaraniTest`, `MateriasInscriptasEnsambladoTest`, `MateriasInscriptasGatewayAdapterTest`, `AsientoSueldosServiceTest` y `AsientoSueldosGatewayAdapterTest`.
- Verificación con datos reales (contenedor reconstruido): JSON idéntico en `GET /api/tesoreria/core/compraAutoridadUsuario/asignaciones`, `/1`, `/limite/1/1`, `GET /api/tesoreria/core/compraCotizacionTramo`, `POST /api/tesoreria/core/arancel/calculo` (`{"facultadId":2,"tipoChequeraId":2,"chequeraSerieId":31516}`), `GET /api/tesoreria/core/materiasInscriptas/2/2/31516` y `GET /api/tesoreria/core/asientoSueldos/2026-10-31T00:00:00Z/38`; los `404/409` conservan status, error y mensaje (timestamp variable; orden de campos de `Map.of` variable entre JVMs). Diagramas actualizados: `docs/hexagonal-compraAutoridadUsuario.mmd`, `docs/hexagonal-compraCotizacionTramo.mmd`, `docs/hexagonal-arancelCalculo.mmd`, `docs/hexagonal-materiasInscriptas.mmd` y `docs/hexagonal-asientoSueldos.mmd`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

> Basado en el working tree al 2026-12-21 (punto 3, corte de slices chicos): se retiraron 8 entradas de la allowlist cross-slice (1+1+2+2+2), se reemplazaron imports de servicios/modelos de otros slices por read models locales y gateways outbound sobre puertos públicos, y se preservaron contratos REST, transacciones, validaciones y JSON; sin cambio de `16.0.2` en `pom.xml` por ahora.

### Added (Limpieza punto 3 — cierre de `umhub/reservaVacante` y `pagos/facturaCompra`)

- **refactor(umhub/reservaVacante)**: el slice queda sin deuda en `cross-slice-baseline.txt` (6 entradas retiradas). Dominio puro `ReservaVacante` con read models locales (`CampanhaReserva`, `PersonaReserva`, `DomicilioReserva`) y `SolicitudReservaVacante`; `ReservaVacanteEntity` queda escalar sin asociaciones JPA cross-slice; `ReservaVacanteMapper` conserva el mapeo escalar. Nuevos puertos outbound `ReservaVacanteGateway` y `ReservaVacantePreferenceGateway`, con `ReservaVacanteGatewayAdapter` sobre los puertos públicos de persona, domicilio, campaña y contexto MP, y `ReservaVacantePreferenceGatewayAdapter` sobre `CreateReservaVacantePreferenceUseCase` (payload propio con los mismos campos/formatos de fecha para Mercado Pago). `CreateReservaVacanteUseCaseImpl`, `FindReservaVacanteUseCaseImpl`, `ReservaVacanteService` y `ReservaVacanteDtoMapper` no importan otros slices; se conservan validaciones, defaults de persona/domicilio, importe, vencimiento a 60 días, `@Transactional` y JSON de respuesta.
- **refactor(umhub/reservaVacante)**: puertos públicos nuevos en slices de apoyo: `GetPersonaByUniqueUseCase.findOptionalByUnique` y `CreatePersonaReservaVacanteUseCase` (`personas/persona`), `CreateDomicilioReservaVacanteUseCase` (`personas/domicilio`) y `CreateReservaVacantePreferenceUseCase` (`mercadoPagoContext`).
- **refactor(pagos/facturaCompra)**: el slice queda sin deuda en `cross-slice-baseline.txt` (6 entradas retiradas). `FacturaCompraService` depende de `FacturaCompraGateway`; `FacturaCompraGatewayAdapter` compone los puertos públicos de proveedor, comprobante, proveedorMovimiento, proveedorArticulo, articulo, asiento, cuenta y cuentaMovimiento. Read models locales (`ProveedorFactura`, `ComprobanteFactura`, `ArticuloFactura`, `ProveedorMovimientoFactura`, `ProveedorMovimientoFacturaCommand`, `ProveedorArticuloFactura`, `CuentaMovimientoFactura`, `FacturaCompraAsientoLinea`) y DTO `FacturaCompraAsientoLineaResponse`; `FacturaCompraDetalle`, `FacturaCompraResultado`, respuestas y mapper ya no importan `contable/asiento`. Se preservan validaciones, signo por `comprobante.debita`, numeración, vínculo, líneas, `proveedor_articulo` firmado, detalle y transacción.
- **refactor(pagos/facturaCompra)**: puertos públicos nuevos en slices de apoyo: `FindProveedorMovimientoByComprobanteUseCase` y `CreateProveedorMovimientoFacturaUseCase` (`compras/proveedorMovimiento`), `CreateProveedorArticuloFacturaUseCase` (`compras/proveedorArticulo`) y `GetCuentasByNumeroCuentaInUseCase` (`contable/cuenta`).

### Tests (Limpieza punto 3 — cierre de `umhub/reservaVacante` y `pagos/facturaCompra`)

- `mvn clean test`: **2728 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 310 → **298 líneas** (308 → **296 entradas**), `controller-entity-baseline.txt` 1 línea (0 entradas) y `query-annotation-baseline.txt` 1 línea (0 entradas).
- Tests nuevos/actualizados: `CreateReservaVacanteUseCaseImplTest`, `FindReservaVacanteUseCaseImplTest`, `ReservaVacanteGatewayAdapterTest`, `ReservaVacanteDtoMapperTest`, `FacturaCompraServiceTest` y `FacturaCompraGatewayAdapterTest`.
- Verificación con datos reales: JSON idéntico en `GET /api/tesoreria/core/umhub/reservaVacante/6cf253c9-2fd6-4367-99c3-fbcb37e23ddd`, `GET /api/tesoreria/core/pagos/factura/105654`, `/existe/2399/4/6/171` y `/comprobante/2399/4/6/171`. Diagramas: `docs/hexagonal-reservaVacante.mmd` actualizado y `docs/hexagonal-facturaCompra.mmd` nuevo. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

> Basado en el working tree al 2026-12-21 (punto 3, cierre de `umhub/reservaVacante` y `pagos/facturaCompra`): se retiraron 12 entradas de la allowlist cross-slice (6 por slice), se reemplazaron imports de servicios/modelos/DTOs de otros slices por read models locales y gateways outbound sobre puertos públicos, y se preservaron sin cambios los contratos REST, transacciones y reglas de negocio; sin cambio de `16.0.2` en `pom.xml` por ahora.

### Added (Limpieza punto 3 — asignaciones de chequera en `usuarios/`)

- **refactor(usuarios/usuarioChequeraFacultad, usuarios/usuarioChequeraGeografica, usuarios/usuarioChequeraClaseChequera)**: los tres slices quedan sin deuda en `cross-slice-baseline.txt` (18 entradas retiradas). Dominios y entidades quedan escalares; entidades sin asociaciones JPA cross-slice; mappers de persistencia sin mappers de otros slices; DTOs de respuesta con read models locales y mappers web sin imports cross-slice.
- **refactor(puertos)**: nuevos puertos de salida `UsuarioChequeraFacultadCatalogoGateway`, `UsuarioChequeraGeograficaCatalogoGateway` y `UsuarioChequeraClaseChequeraCatalogoGateway` con adaptadores que consumen los puertos públicos de `usuarios/usuario`, `dependencias/facultad`, `dependencias/geografica` y `chequera/claseChequera`. Los casos de uso validan existencia y enriquecen los listados en bloque (`findAllFacultades`/`findAllGeograficas`/`findAllClasesChequera` una vez por listado).
- Tests nuevos: `CreateUsuarioChequeraFacultadUseCaseImplTest` (2), `GetUsuarioChequeraFacultadesByUserIdUseCaseImplTest` (2), `UsuarioChequeraFacultadMapperTest` (2), `UsuarioChequeraFacultadDtoMapperTest` (2), `UsuarioChequeraFacultadCatalogoGatewayAdapterTest` (1), `UsuarioChequeraGeograficaCatalogoGatewayAdapterTest` (1) y `UsuarioChequeraClaseChequeraCatalogoGatewayAdapterTest` (1); actualizados los tests de casos de uso, mappers y controllers de Geográfica y ClaseChequera. Diagramas actualizados: `docs/hexagonal-usuarioChequeraFacultad.mmd`, `hexagonal-usuarioChequeraGeografica.mmd` y `hexagonal-usuarioChequeraClaseChequera.mmd`.

### Tests (Limpieza punto 3 — asignaciones de chequera en `usuarios/`)

- `mvn clean test`: **2716 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 328 → **310 líneas** (326 → **308 entradas**), `controller-entity-baseline.txt` 1 línea (0 entradas) y `query-annotation-baseline.txt` 1 línea (0 entradas). Verificación con datos reales: JSON idéntico en `GET /api/tesoreria/core/usuarioChequeraFacultad/user/5`, `/usuarioChequeraGeografica/user/5` y `/usuarioChequeraClaseChequera/user/5`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

> Basado en el working tree al 2026-12-21 (punto 3, asignaciones de chequera en `usuarios/`): se eliminaron asociaciones JPA cross-slice y se movieron validación/enriquecimiento a gateways outbound con read models locales y carga en bloque; sin cambio de contrato REST; sin cambio de `16.0.2` en `pom.xml` por ahora.

### Added (Limpieza punto 3 — asignaciones de permisos en `usuarios/`)

- **refactor(usuarios/rolPermiso, usuarios/usuarioRol, usuarios/usuarioPermiso)**: los tres slices quedan sin deuda en `cross-slice-baseline.txt` (18 entradas retiradas). Dominios y entidades quedan escalares; entidades sin asociaciones JPA cross-slice; mappers de persistencia sin mappers de otros slices; DTOs de respuesta con read models locales (`RolResumenResponse`/`PermisoResumenResponse`) y mappers web sin imports cross-slice.
- **refactor(puertos)**: nuevos puertos de salida `RolPermisoCatalogoGateway`, `UsuarioRolCatalogoGateway` y `UsuarioPermisoCatalogoGateway` con adaptadores que consumen los puertos públicos de `usuarios/rol`, `usuarios/permiso` y `usuarios/usuario`. Los casos de uso validan existencia y enriquecen los listados en bloque (`findAllRoles`/`findAllPermisos` una vez por listado).
- Tests nuevos: `RolPermisoCatalogoGatewayAdapterTest`, `UsuarioRolCatalogoGatewayAdapterTest`, `UsuarioPermisoCatalogoGatewayAdapterTest`, `GetRolPermisosByRolIdUseCaseImplTest`, `GetUsuarioRolesByUserIdUseCaseImplTest` y `GetUsuarioPermisosByUserIdUseCaseImplTest`; actualizados los tests de creación/set, mappers de persistencia y mappers web. Diagramas actualizados: `docs/hexagonal-rolPermiso.mmd`, `hexagonal-usuarioRol.mmd` y `hexagonal-usuarioPermiso.mmd`.

### Tests (Limpieza punto 3 — asignaciones de permisos en `usuarios/`)

- `mvn clean test`: **2709 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 346 → **328 líneas** (344 → **326 entradas**), `controller-entity-baseline.txt` 1 línea (0 entradas) y `query-annotation-baseline.txt` 1 línea (0 entradas). Verificación con datos reales: JSON idéntico en `GET /api/tesoreria/core/usuarioRol/user/5`, `/usuarioPermiso/user/5`, `/rolPermiso/rol/2` y `/permisoEfectivo/usuario/5`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

> Basado en el working tree al 2026-12-21 (punto 3, asignaciones de permisos en `usuarios/`): se eliminaron asociaciones JPA cross-slice y se movieron validación/enriquecimiento a gateways outbound con read models locales y carga en bloque; sin cambio de contrato REST; sin cambio de `16.0.2` en `pom.xml` por ahora.

### Added (Limpieza punto 3 — entidades escalares y gateways outbound)

- **refactor(entidades escalares)**: `CuentaEntity`, `GuaraniUbicacionEntity` y `SetupEntity` dejan de declarar asociaciones JPA hacia entidades de otros slices que no se mapeaban; `UbicacionEntity` queda escalar y `JpaUbicacionRepositoryAdapter` resuelve `geograficaId` y filtra por sede mediante el puerto público `GetDependenciaByIdUseCase`, mientras `UbicacionMapper` sólo mapea escalares.
- **refactor(cobranza/pagoManual)**: nuevo puerto de salida `PagoManualGateway` con read models `CuotaPagoManual`/`PagoManualNuevo` y adaptador `PagoManualGatewayAdapter`; `PagoManualService` ya no importa servicios de otros slices. Se agregó el puerto público `CreateChequeraPagoManualUseCase` en `chequera/chequeraPago` para conservar todos los campos del alta.
- **refactor(consultas)**: `ChequerasConsultasUseCaseImpl` depende de `ChequerasConsultasGateway` y read models locales (`ChequeraSerieReporteConsulta`, `BajaReporteConsulta`, `LegajoConsulta`, `TipoChequeraConsulta`, `ClaseChequeraConsulta`); `ChequerasConsultasGatewayAdapter` compone los puertos públicos. `BajaConsultaUseCase` expone `findReporteByLectivoAndGeografica`.
- **refactor(usuarios)**: `SyncRolesUseCaseImpl` usa `CatalogoPermisosGateway`/`RolPermisoSyncGateway` con adaptadores; `GetPermisosEfectivosUseCaseImpl` usa `PermisoEfectivoGateway` con read models locales y adaptador; nuevo `RolPermisoSyncUseCase` en `usuarios/rolPermiso` con implementación sobre `RolPermisoRepository`.
- Tests nuevos: `PagoManualGatewayAdapterTest` y `ChequerasConsultasUseCaseImplTest` (2 casos). Diagramas actualizados: `docs/hexagonal-consultas.mmd`, `hexagonal-cobranzaOperativas.mmd`, `hexagonal-permisoEfectivo.mmd`, `hexagonal-rol.mmd`, `hexagonal-rolPermiso.mmd` y `hexagonal-ubicacion.mmd`.

### Tests (Limpieza punto 3 — entidades escalares y gateways outbound)

- `mvn clean test`: **2700 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 354 → **346 líneas** (352 → **344 entradas**), `controller-entity-baseline.txt` 1 línea (0 entradas) y `query-annotation-baseline.txt` 1 línea (0 entradas). Verificación con datos reales: JSON idéntico en `GET /api/tesoreria/core/consultas/chequeras/curso/14`, `/ubicacion/`, `/ubicacion/sede/1`, `/guaraniUbicacion/`, `/setup/last` y `/cuenta/`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

> Basado en el working tree al 2026-12-21 (punto 3, entidades escalares y gateways outbound): se limpiaron asociaciones JPA cross-slice y se pasó la composición de aplicación a gateways outbound con read models locales; sin cambio de contrato REST; sin cambio de `16.0.2` en `pom.xml` por ahora.

### Changed (Limpieza punto 3 — cierre de `ubicacionArticulo`)

- **refactor(ubicacionArticulo)**: `UbicacionArticulo` quedó sólo con campos escalares; se agregaron read models locales (`UbicacionArticuloDetalle`, `UbicacionArticuloUbicacion`, `UbicacionArticuloArticulo`, `UbicacionArticuloCuenta`) que conservan los getters y el JSON anidado histórico. `UbicacionArticuloEntity` y `UbicacionArticuloMapper` ya no declaran/mappean asociaciones de otros slices; `JpaUbicacionArticuloRepositoryAdapter` sólo persiste/lee columnas escalares.
- **refactor(puertos)**: nuevos puertos outbound `UbicacionArticuloReferenciasGateway` y `RegistroHistorialUbicacionArticuloPort`, implementados por `UbicacionArticuloReferenciasGatewayAdapter` (sobre `GetUbicacionByIdUseCase`, `GetArticuloByIdUseCase` y `GetCuentaByNumeroCuentaUseCase`, con cache por id en el completado en lote) y `RegistroHistorialUbicacionArticuloAdapter` (sobre `RegistrarEscrituraHistorialUseCase`). Los casos de uso de aplicación quedan sin imports cross-slice; los de consulta/alta devuelven `UbicacionArticuloDetalle`. `UbicacionArticuloEstado` se movió a `domain/model` con los mismos campos de historial #404.
- **refactor(consumidores)**: `UbicacionArticuloResponse`/`UbicacionArticuloDtoMapper` y `UbicacionArticuloController` usan los read models locales; `OrdenPagoPreparador` y `CostoParameterGatewayAdapter` conservan su comportamiento con los mismos getters.
- Test nuevo: `UbicacionArticuloReferenciasGatewayAdapterTest` (2). Diagrama actualizado: `docs/hexagonal-ubicacionArticulo.mmd`.

### Tests (Limpieza punto 3 — cierre de `ubicacionArticulo`)

- `mvn clean test`: **2697 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 361 → **354 líneas** (352 entradas; `ubicacionArticulo` sin entradas), `controller-entity-baseline.txt` 1 línea (0 entradas) y `query-annotation-baseline.txt` 1 línea (0 entradas). Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

> Basado en el working tree al 2026-12-21 (punto 3, cierre de `ubicacionArticulo`): se reemplazaron las asociaciones cross-slice por read models locales y puertos outbound compuestos con puertos públicos; sin cambio de contrato REST; sin cambio de `16.0.2` en `pom.xml` por ahora.

### Changed (Limpieza punto 3 — corte de slices chicos)

- **refactor(dominios puros)**: `ClaseChequera`, `Lectivo`, `Track` y `LectivoCuota` dejan de implementar `Jsonifyable`; sus imports de `Jsonifier`/Jackson desaparecen de `domain/` (el formato de fechas de `LectivoCuota` sigue en la entidad/mapper y los logs del caso de uso de política arancelaria se adaptaron).
- **refactor(lectivo)**: `JpaLectivoRepositoryAdapter.findAllByPersona` usa el puerto público `GetChequeraSerieLectivoIdsByPersonaUseCase` en lugar de `JpaChequeraSerieRepository`/`ChequeraSerieEntity`, conservando el orden descendente por `lectivoId`.
- Tests nuevos: `JpaLectivoRepositoryAdapterTest` y `GetChequeraSerieLectivoIdsByPersonaUseCaseImplTest`. Pendiente de decisión `ubicacionArticulo` (7 entradas: dominio/DTO con modelos de `Articulo`/`Cuenta`/`Ubicacion` y casos de uso con imports cross-slice). Sin cambios de rutas, permisos, configuración ni DDL.

### Tests (Limpieza punto 3 — corte de slices chicos)

- `mvn clean test`: **2695 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 366 → **361 líneas** (359 entradas), `controller-entity-baseline.txt` 1 línea (0 entradas) y `query-annotation-baseline.txt` 1 línea (0 entradas). Sin `@Query`, SQL manual ni `@RequestParam` nuevos.

> Basado en el working tree al 2026-12-21 (punto 3, corte de slices chicos): se limpiaron dominios puros y un adaptador de lectivo; se verificó compilación y tests; sin cambio de `16.0.2` en `pom.xml` por ahora.

### Changed (Limpieza punto 3 — cierre de `BajaEntity` en `chequera/baja`)

- **refactor(chequera/baja)**: `BajaEntity` quedó con columnas escalares únicamente (sin asociaciones `@OneToOne` ni imports de entidades de otros slices); se eliminó `BajaReporteProjection` y `JpaBajaRepository` usa la consulta derivada `findAllByLectivoId`. `JpaBajaRepositoryAdapter` filtra las bajas y el reporte por la geográfica de la chequera serie mediante `GetChequeraSerieByIdUseCase` (puerto público). `BajaLegacyJsonAdapter` reconstruye el JSON legacy anidado con `BajaRepository` y los puertos públicos `GetFacultadByIdUseCase`, `GetTipoChequeraByIdUseCase`, `GetLectivoByIdUseCase`, `GetPersonaByUniqueUseCase` y `GetChequeraSerieByIdUseCase`, conservando las claves, valores, nulos y orden del contrato anterior (en alta/edición las asociaciones siguen en `null`).
- **refactor(dominios y mappers)**: `Facultad`, `Geografica`, `ClaseChequera`, `Lectivo`, `Persona`, `Domicilio`, `TipoChequera` y `ChequeraSerie` incorporan métodos de auditoría ocultos para Jackson (`createdAudit()`, `updatedAudit()`, `setAudit(...)`) y sus mappers trasladan `created`/`updated` de la entidad al dominio, sin alterar el JSON de otros endpoints.
- Tests nuevos: `BajaLegacyJsonAdapterTest` (2) y `JpaBajaRepositoryAdapterTest` (1); actualizado `docs/hexagonal-baja.mmd`.

### Tests (Limpieza punto 3 — cierre de `BajaEntity` en `chequera/baja`)

- `mvn clean test`: **2693 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 367 → **366 líneas** (364 entradas; `chequera/baja` sin entradas), `controller-entity-baseline.txt` 1 línea (0 entradas) y `query-annotation-baseline.txt` 1 línea (0 entradas). Verificación con datos reales: `GET /api/tesoreria/core/baja/unique/1/1/236` devuelve `200` con JSON idéntico al fixture anterior (claves, valores y orden). Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

> Basado en el working tree al 2026-12-21 (punto 3, cierre de `BajaEntity`): se eliminaron las asociaciones JPA cross-slice de `BajaEntity` y se reconstruyó el JSON legacy en `BajaLegacyJsonAdapter` con puertos públicos y auditorías ocultas en los dominios; verificado contra la respuesta real sin cambios de contrato; sin cambio de `16.0.2` en `pom.xml` por ahora.

### Changed (Limpieza punto 3 — corte inicial ArancelTipo y Baja)

- **refactor(chequera/arancelTipo)**: `ArancelTipoService` dejó de importar `JpaArancelTipoRepository` y `ArancelTipoEntity`; usa los use cases públicos del slice. El dominio `ArancelTipo` incorpora `created`/`updated` (mapeados por `ArancelTipoMapper`) y `ArancelTipoDtoMapper`/`ArancelTipoController` trabajan con `ArancelTipo` y DTOs propios conservando el JSON.
- **refactor(chequera/baja)**: `BajaService` usa el puerto de salida `BajaRepository` con los modelos de dominio `Baja`/`BajaReporte` y el adaptador `JpaBajaRepositoryAdapter` + `BajaMapper`; `AnularBajaService` usa `AnulacionBajaGateway`/`AnulacionBajaGatewayAdapter` sobre puertos públicos de `chequeraCuota` y `chequeraTotal`; `JpaDebitoBajaRepositoryAdapter` usa `ProcesoBajaDebitoUseCase`; `BajaController` conserva el JSON legacy mediante `BajaJsonUseCase`/`BajaLegacyJsonAdapter` y `BajaRequest`/`BajaDtoMapper`. Los consumidores de `BajaService` se ajustaron a `Baja`/`BajaReporte` sin cambiar su salida funcional.
- Tests actualizados: `ArancelTipoControllerTest`, `BajaControllerTest`, `AnularBajaServiceTest`, `GeneracionBorradoresServiceTest`, `CompletarChequerasIncompletasServiceTest`, `GetEstadoChequeraUseCaseImplTest`, `BorradorEmisionServiceTest` y `EmisionChequeraServiceTest`.

### Tests (Limpieza punto 3 — corte inicial ArancelTipo y Baja)

- `mvn clean test`: **2690 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 371 → **367 líneas** (365 entradas; quedan pendientes `BajaEntity` y los demás slices), `controller-entity-baseline.txt` 1 línea (0 entradas) y `query-annotation-baseline.txt` 1 línea (0 entradas). Diagramas actualizados: `hexagonal-arancelTipo.mmd` y `hexagonal-baja.mmd`. Sin cambios de rutas, permisos, configuración ni DDL.

> Basado en el working tree al 2026-12-21 (punto 3, corte inicial): se desacoplaron ArancelTipo y las partes de Baja que no dependían del grafo anidado de `BajaEntity`; sin cambio de `16.0.2` en `pom.xml` por ahora.

### Changed (Limpieza punto 2 — eliminación de `@Query` legacy)

- **refactor(chequera/chequeraCuota)**: `findCuotaPeriodosByLectivoId` se implementó con Criteria y proyección de tupla en `JpaChequeraCuotaRepositoryCustomImpl`; `findAllByChequeraIdIn` y `findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdIn` son queries derivadas con `@EntityGraph(attributePaths = {"producto"})`.
- **refactor(chequera/chequeraSerie)**: `findAllFacultadSedeByLectivo` se implementó con Criteria y proyección de tupla en `JpaChequeraSerieRepositoryCustomImpl`.
- **refactor(compras/facturaPendiente)**: se retiraron el SQL nativo y la entidad de proyección `JpaFacturaPendienteRepository`/`FacturaPendienteEntity`; el adapter compone `GetFacturaPendienteMovimientosUseCase`, `GetProveedoresDatosFacturaPendienteUseCase`, `GetAllComprobantesUseCase` y `GetProveedorPagosByFacturasUseCase`, con filtros, suma de pagos por factura y orden equivalentes.
- **refactor(compras/proveedorMovimiento)**: el SQL nativo de ajuste de costos se reemplazó por composición de `GetEntregasAjusteCostoUseCase` (Criteria en `pagos/entrega`), `GetProveedorMovimientoIdsByProveedorArticuloIdsUseCase`, `GetClavesMovimientoContableUseCase` (claves de `movcon` vía Criteria) y proyección ligera de fechas de `movprov`.
- **refactor(usuarios/usuario)**: `findUsuariosBySearch`/`findAllBySearch` se implementaron con Criteria en `JpaUsuarioRepositoryCustomImpl`; `updateLastLog` actualiza la entidad gestionada (sólo `lastLog`) en `JpaUsuarioAuthRepositoryAdapter` y `JpaUsuarioRepositoryAdapter`. El guard ahora detecta también `@Query` totalmente calificadas.

### Removed (Limpieza punto 2 — eliminación de `@Query` legacy)

- Eliminados de raíz/slices `JpaFacturaPendienteRepository`, `FacturaPendienteEntity` y los archivos de `query-annotation-baseline.txt` (la baseline queda vacía, sólo cabecera). Sin cambios de rutas, permisos, configuración ni DDL; sin SQL escrito a mano nuevo ni `@RequestParam` nuevos.

### Tests (Limpieza punto 2 — eliminación de `@Query` legacy)

- `mvn clean test`: **2690 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 371 líneas (369 entradas), `controller-entity-baseline.txt` 1 línea (0 entradas) y `query-annotation-baseline.txt` 1 línea (0 entradas). Verificación con datos reales: periodos (18), resumen (21), usuarios (56/3) JSON idéntico; facturas pendientes 5815 filas equivalentes; ajuste de costo equivalente (vacío). Diagramas actualizados: `docs/hexagonal-facturaPendiente.mmd`, `docs/hexagonal-proveedorMovimiento.mmd`, `docs/hexagonal-usuario.mmd`, `docs/hexagonal-chequeraCuota.mmd` y `docs/hexagonal-chequeraSerie.mmd`.

> Basado en el working tree al 2026-12-21 (punto 2): se eliminaron todos los `@Query` preexistentes y se reemplazaron por Criteria/derived/ports, verificando paridad de resultados contra datos reales; sin cambios de permisos, configuración ni DDL; sin cambio de `16.0.2` en `pom.xml` por ahora.

### Added (Limpieza punto 1 — controllers sin entidades)

- **refactor(web)**: los 7 controllers de `controller-entity-baseline.txt` usan DTOs/mappers propios: `ArancelTipoController` (`ArancelTipoRequest`/`ArancelTipoResponse` con `created`/`updated`), `BajaController` (`BajaRequest` y `BajaDtoMapper` con respuesta `JsonNode` que preserva el JSON legacy con asociaciones), `ChequeraCuotaController` (`CuotaPeriodoResponse`), `ChequeraSerieController` (`FacultadSedeChequeraResponse`), `ArticuloController` (`ArticuloPageRequest`/`ArticuloPaginatedResponse`), `ProveedorController` (`ProveedorPageRequest`/`ProveedorPaginatedResponse`) y `CursoCargoContratadoController` (`CursoCargoContratadoRequest`/`CursoCargoContratadoRegistroResponse` + `ContratadoPersonaResponse`).
- **refactor(dominio)**: `CuotaPeriodoDto` raíz pasó a `CuotaPeriodo` en `chequera/chequeraCuota` y `FacultadSedeChequeraDto` raíz a `FacultadSedeChequera` en `chequera/chequeraSerie`, actualizando puertos, casos de uso, adaptadores y los constructores JPQL existentes de sus repositorios.
- Tests nuevos/actualizados: `ArancelTipoControllerTest`, `BajaControllerTest`, `ChequeraCuotaControllerTest`, casos paginados en `ArticuloControllerTest` y resumen en `ChequeraSerieUsuarioControllerTest`, y `CursoCargoContratadoControllerTest` usando el mapper real.

### Removed (Limpieza punto 1 — controllers sin entidades)

- Eliminados de raíz `model/internal/CuotaPeriodoDto.java` y `model/internal/FacultadSedeChequeraDto.java`. `controller-entity-baseline.txt` queda sin entradas (sólo cabecera). Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

### Tests (Limpieza punto 1 — controllers sin entidades)

- `mvn clean test`: **2687 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 381 → **371 líneas** (369 entradas), `controller-entity-baseline.txt` 8 → **1 línea** (0 entradas) y `query-annotation-baseline.txt` 6 líneas (5 entradas). Diagramas actualizados: `docs/hexagonal-baja.mmd`, `docs/hexagonal-proveedor.mmd`, `docs/hexagonal-chequeraSerie.mmd` y `docs/hexagonal-arancelTipo.mmd`.

> Basado en el working tree al 2026-12-21 (punto 1): se desacoplaron los controllers de entidades/modelos raíz con DTOs propios, preservando rutas y contratos JSON; sin cambios de permisos, configuración ni DDL; sin cambio de `16.0.2` en `pom.xml` por ahora.

### Added (Limpieza residual de vistas legacy)

- **refactor(chequera/producto)**: vista `ProductoTipoChequera` (`vw_producto_tipochequera`) migrada al slice con dominio, puerto de salida, entidad `@Immutable`, mapper, repositorio derivado, adaptador y `FindAllProductoTipoChequeraByTipoChequeraUseCase`; `ProductoService`/`ProductoController` usan el caso de uso y `ProductoTipoChequeraResponse` (mismo JSON, incluidos `created`/`updated`).
- **refactor(chequera/arancelTipo)**: vista `ArancelTipoLectivo` (`vw_aranceltipo_lectivo`) migrada al slice con dominio, puerto, entidad `@Immutable`, mapper, repositorio derivado, adaptador y `GetArancelTipoLectivoByLectivoIdUseCase`; el endpoint `/lectivo/{lectivoId}` responde `ArancelTipoLectivoResponse` con el mismo contrato y conserva la consulta de los lectivos actual y anterior.
- **refactor(consultas)**: vista `CuotaActiva` (`vw_cuotasActivas`) migrada al slice con dominio, puerto `CuotaActivaRepository`, entidad `@Immutable` con `@IdClass`, mapper, repositorio derivado y adaptador; `ConsolidadoEmisionUseCaseImpl` usa `ConsolidadoCatalogoGateway`/`ConsolidadoCatalogoGatewayAdapter` sobre los puertos públicos de facultad, lectivo, tipo de chequera y geográfica.
- Tests nuevos: `FindAllProductoTipoChequeraByTipoChequeraUseCaseImplTest`, `GetArancelTipoLectivoByLectivoIdUseCaseImplTest` y `ConsolidadoCatalogoGatewayAdapterTest`.

### Changed (Limpieza residual de vistas legacy)

- Se retiraron `ProductoService`, `ProductoController` y `ConsolidadoEmisionUseCaseImpl` de `cross-slice-baseline.txt`; `ProductoController` también salió de `controller-entity-baseline.txt`; `ArancelTipoController` salió de `cross-slice-baseline.txt`. Se quitó `jsonify()` (sin consumidores) de los dominios `Producto` y `ArancelTipo`. Sin cambios de rutas, contratos REST, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

### Removed (Limpieza residual de vistas legacy)

- Se eliminaron de la raíz `model/view/ArancelTipoLectivo`, `model/view/CuotaActiva`, `model/view/pk/CuotaActivaPk`, `model/view/ProductoTipoChequera` y los repositorios `repository/view/ArancelTipoLectivoRepository`, `repository/view/CuotaActivaRepository` y `repository/view/ProductoTipoChequeraRepository`.

### Tests (Limpieza residual de vistas legacy)

- `mvn clean test`: **2679 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 387 → **381 líneas** (379 entradas), `controller-entity-baseline.txt` 9 → **8 líneas** (7 entradas) y `query-annotation-baseline.txt` 6 líneas (5 entradas). Diagramas actualizados: `docs/hexagonal-consultas.mmd`, `docs/hexagonal-arancelTipo.mmd` y `docs/hexagonal-chequeraProducto.mmd`.

### Added (Fase 5, parte 5b-6 — reportes Sheet y vistas legacy)

- **refactor(sheet)**: nuevo slice `hexagonal/sheet` con `SheetController` (`/sheet` + alias `/api/tesoreria/core/sheet`, 13 endpoints preservando rutas y el `POST /generatedeuda/{facultadId}/{lectivoId}/{soloDeudores}` con body `List<Integer>`), `SheetUseCase`/`SheetService` (Apache POI, mismas hojas, columnas y cálculos legacy), `SheetGateway`/`SheetGatewayAdapter`, `SheetData`, `SheetFacultadClient` y `sheet/infrastructure/client/dto/SheetFacultadResponses` (RestClient con URL resuelta por `GetFacultadByIdUseCase`).
- **refactor(vistas)**: `ChequeraIncompleta`, `ChequeraKey`, `ChequeraPreuniv` y `ChequeraClase` se migraron a `chequera/chequeraSerie` y `ChequeraCuotaPersona` a `chequera/chequeraCuota`, con dominio, entidades de vista escalares, `ChequeraViewMapper`, repositorios/adaptadores y use cases; `ChequeraIncompletaRepositoryAdapter` enriquece persona y filtra por `GetAllTipoChequeraByClaseChequeraUseCase`, y `ChequeraPreunivRepositoryAdapter` enriquece nombres.
- Puertos públicos nuevos: `PersonaKeyQueryUseCase`, `BajaConsultaUseCase`, `TipoPagoFechaAcreditacionUseCase`, `FacturacionElectronicaReportUseCase` y `EnvioFacturacionConsultaUseCase`. `RecibosEmitidosReportAdapter` consume `SheetUseCase.generarLibroIvaXlsx`; `GetChequeraSerieIncompletasUseCaseImpl`, `GetChequeraSerieByCbuOrVisaUseCaseImpl`, `ChequeraSerieService`, `ChequeraSerieController` y `CompletarChequerasIncompletasService` usan los nuevos dominios/puertos.
- Tests nuevos: `SheetControllerTest`, `ChequeraViewsUseCasesTest` y `ChequeraCuotaPersonaUseCaseImplTest`; `SheetServiceLibroIvaTest` movido a `hexagonal/sheet/application/service`.

### Removed (Fase 5, parte 5b-6)

- Se retiraron de la raíz `SheetController/SheetService`, `ChequeraClase`, `ChequeraCuotaPersona`, `ChequeraIncompleta`, `ChequeraKey` y `ChequeraPreuniv` (modelos, repositorios, servicios y excepciones asociados). Sin cambios de rutas, contratos REST, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

### Tests (Fase 5, parte 5b-6)

- `mvn clean test`: **2676 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 391 → **387 líneas** (385 entradas), `controller-entity-baseline.txt` 9 líneas (8 entradas) y `query-annotation-baseline.txt` 6 líneas (5 entradas). Diagramas nuevos: `docs/hexagonal-sheet.mmd` y `docs/hexagonal-chequeraVistas.mmd`.

> Basado en el working tree al 2026-12-20 (parte 5b-6): se migraron los reportes `Sheet` y las vistas legacy de chequera a sus slices, preservando rutas, contratos REST y reglas de negocio; sin cambios de permisos, configuración ni DDL; sin cambio de `16.0.2` en `pom.xml` por ahora.

### Added (Fase 5, parte 5b-5 — contratos y sincronización)

- **refactor(contratos/contrato)**: se migraron al slice `ContratoFactura`, `ContratoPeriodo`, `ContratoExcluido`, `ContratoEnvioResumen`, `ContratoAcreditacion`, sus puertos/casos de uso, servicios, persistencia JPA (entidades/mappers/repositorios/adaptadores) y controllers con DTOs/mappers propios; se preservaron rutas, alias largos, permisos (`contratados.factura.consultar`, `contratados.ajuste.ejecutar`, `contratados.ajuste.exportar`, `contratados.santander.generar`, `contratados.santander.anular`), status y errores `404` de factura/persona. `ContratoEnvioRepositoryAdapter` usa Criteria + proyección de tupla sobre `ContratoFacturaEntity` (equivalente a `vw_contEnvios`).
- **refactor(contratos/contrato)**: `ContratoToolController/Service`, `ContratoAcreditacionService` y `ContratoRioService` viven en el slice; `ContratoExternoGateway`/`ContratoExternoGatewayAdapter` componen los puertos públicos de persona, personaBeneficiario, domicilio, provincia, documento, facultad, geográfica y cursoCargoContratado; se agregó `CursoCargoContratadoToolUseCase` para los comandos de cursos. Se preservan la fórmula `CLng(canonSinAjuste × (1 + pct/100))` con `HALF_EVEN`, la planilla XLSX de 24 columnas, el TXT Santander y la anulación de envíos.
- **refactor(chequera/sincronizacion)**: nuevo slice con `SincronizeController` (`/sincronize` + alias; `institucional`, `carreraalumno`, `carrera`), `SincronizeUseCase`/`SincronizeService`, `SincronizacionGateway`/`SincronizacionGatewayAdapter` y `SincronizacionFacultadClient` (RestClient + resolución de URL por `GetFacultadByIdUseCase`); se preservan la actualización del email institucional y la creación de plan/carrera/legajo faltantes. Puertos públicos nuevos `SincronizacionDomicilioUseCase`, `SyncLegajoUseCase`, `SpoterPersonaUseCase`, `SyncPlanUseCase` y `SyncCarreraUseCase`.
- **refactor(chequera/spoter)**: nuevo slice con `SpoterUseCase`/`SpoterService`, `SpoterGateway`/`SpoterGatewayAdapter`; `LegacyChequeraGatewayAdapter` pasó a `chequera/chequera/infrastructure/adapter`; puertos nuevos `SpoterChequeraSerieUseCase`, `SpoterChequeraTotalUseCase`, `SpoterChequeraAlternativaUseCase` y `SpoterChequeraCuotaUseCase`. Se preservan la generación de control/serie/totales/alternativas/cuotas y el ajuste de vencimientos vencidos.
- Tests nuevos: `ContratoFacturaControllerTest`, `ContratoPeriodoControllerTest`, `SincronizeControllerTest`, `SincronizeServiceTest`, `SpoterServiceTest`, `ContratoAcreditacionServiceTest` y `ContratoRioServiceTest`; movidos/actualizados `ContratoToolControllerTest` y `ContratoToolServiceTest` a sus nuevos paquetes.

### Removed (Fase 5, parte 5b-5)

- Se retiraron de la raíz `ContratoFacturaController/Service/Model/Repository/Exception`, `ContratoPeriodoController/Service/Model/Repository/Exception`, `ContratoExcluidoController/Service/Model/Repository`, `ContratoEnvioResumen`, `ContratoEnvioRepositoryCustom`/`ContratoEnvioRepositoryCustomImpl`, `ContratoToolController/Service`, `ContratoAcreditacion`, `ContratoAcreditacionService`, `ContratoRioService`, `SincronizeController/Service`, `SpoterService` y `LegacyChequeraGatewayAdapter`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

### Tests (Fase 5, parte 5b-5)

- `mvn clean test`: **2669 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists sin cambios: `cross-slice-baseline.txt` 391 líneas (389 entradas), `controller-entity-baseline.txt` 9 líneas (8 entradas), `query-annotation-baseline.txt` 6 líneas (5 entradas). Diagramas nuevos: `docs/hexagonal-contratoFactura.mmd`, `docs/hexagonal-sincronizacion.mmd` y `docs/hexagonal-spoter.mmd`; actualizado `docs/hexagonal-contratados.mmd`.

> Basado en el working tree al 2026-12-20 (parte 5b-5): se migraron los contratos y la sincronización/Spoter a sus slices, preservando contratos REST y reglas de negocio; los consumidores externos usan `ContratoExternoGateway`, `SincronizacionGatewayAdapter` y `SpoterGatewayAdapter`. Sin cambios de rutas, permisos, configuración ni DDL; sin cambio de `16.0.2` en `pom.xml` por ahora.

### Added (Fase 5, parte 5b-4 — inflación, bajas y vistas asociadas)

- **refactor(contable/asientoInflacion)**: nuevo slice con `AsientoInflacionController` (`/asientoinflacion` + alias; GET `/resultado/{ejercicioId}` y `/bienesuso/{ejercicioId}`), `AsientoInflacionUseCase`/`Service`, `AsientoInflacionGateway`/`AsientoInflacionGatewayAdapter` sobre ejercicio, cuentaMensual, coeficienteInflacion, reservarOrden, cuentaMovimiento y asiento, modelos propios y `AsientoInflacionConflictoException`; `EjercicioExceptionAdvice` se movió a `contable/ejercicio` y cubre ambos controllers por `basePackages`. Se agregaron `AsientoInflacionEjercicioUseCase`, `CoeficienteInflacionAsientoUseCase` y `AsientoHeaderUseCase.ensureVinculo`.
- **refactor(chequera/baja)**: `ProcessBajaController/Service` migrado al slice con `BajaProceso`, `ProcessBajaUseCase`/`Service`, `ProcessBajaGateway`/`Adapter`, `BajaProcesoRequest`/mapper y los puertos `ProcesoBajaChequeraCuotaUseCase` (`chequeraCuota`) y `ProcesoBajaDebitoUseCase` (`cobranza/debito`); se conservan validaciones `400`/`404`, `egresado` por defecto y el recálculo de cuotas/débitos.
- **refactor(vistas y modelos)**: `CuentaMensual` y `CuentaSearch` pasaron a `contable/cuenta` (controller `/cuentamensual` + alias, Criteria `vw_cuenta_search`, JPA `vw_cuentamensual`); `CuentaMovimientoAsiento` a `contable/cuentaMovimiento` (DTO con formato de fecha); `DomicilioKey` a `personas/domicilio` (DTO); `LegajoKey` a `personas/legajo`; `IngresoPeriodo` y `PlantillaArancelDto` (renombrado `PlantillaArancel`) pasaron a slices nuevos `contable/ingresoPeriodo` y `chequera/plantillaArancel`; `OrdenPagoEntregado` a `pagos/ordenPago`; `TipoChequeraLectivoSede`, `TipoChequeraSede` y `TipoChequeraSearch` a `chequera/tipoChequera`; `CuotaDeuda` sin consumidores fue eliminada. `SheetService`, `ChequerasConsultasUseCaseImpl`, `DomicilioService`/`DomicilioController`, `JpaCuentaRepositoryAdapter`, `CuentaMovimientoService`, `CuotaReferenciaService`, `BorradorEmisionService`, tests/E2E de ejercicio y cuenta actualizados.

### Removed (Fase 5, parte 5b-4)

- Se retiraron de la raíz `AsientoInflacionController/Service`, `EjercicioExceptionAdvice`, `ProcessBajaController/Service`, `CuentaMensualController/Service/Model/Pk/Repository`, `CuentaSearchService/Model/Repository/Custom/CustomImpl`, `CuentaMovimientoAsiento` (modelo/repositorio/servicio), `CuotaDeuda` (modelo/repositorio), `DomicilioKey` (modelo/repositorio/servicio), `IngresoPeriodo` (modelo/pk/repositorio/servicio), `LegajoKey` (modelo/repositorio/servicio), `OrdenPagoEntregado` (controller/modelo/repositorio/servicio/excepción), `PlantillaArancel` (controller/servicio/DTO), `TipoChequeraLectivoSede` y `TipoChequeraSede` (controllers/servicios/modelos/pk/repositorios/excepciones), `TipoChequeraSearch` (modelo/repositorio/custom/servicio). Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

### Tests (Fase 5, parte 5b-4)

- `mvn clean test`: **2647 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 398 → **391 líneas** (389 entradas), `controller-entity-baseline.txt` 11 → **9 líneas** (8 entradas) y `query-annotation-baseline.txt` 7 → **6 líneas** (5 entradas). Diagramas nuevos `docs/hexagonal-asientoInflacion.mmd`, `docs/hexagonal-ingresoPeriodo.mmd` y `docs/hexagonal-plantillaArancel.mmd`; actualizados `docs/hexagonal-cuenta.mmd`, `docs/hexagonal-cuentaMovimiento.mmd`, `docs/hexagonal-baja.mmd`, `docs/hexagonal-domicilio.mmd` y `docs/hexagonal-chequeraTipoChequera.mmd`.

### Added (Fase 5, parte 5b-3 — PayPerTic y archivo)

- **refactor(cobranza/payPerTic)**: nuevo slice con `PayPerTicController` (`/paypertic` + alias; GET `/periodo/{desde}/{hasta}`, PUT `/{payperticId}`) y `PayPerTicFileController` (`/payperticfile` + alias; GET `/generate/{filename_return}/{desde}/{hasta}`, POST `/upload`), DTOs/mapper web propios (`PayPerTicRequest`, `PayPerTicResponse`, `PayPerTicFileRequest`), dominio (`PayPerTic`, `CuotaDeudaPayPerTic` y read models del archivo `ChequeraSerieFileData`, `ChequeraAlternativaFileData`, `PersonaFileData`, `DomicilioFileData`), puertos (`PayPerTicUseCase`, `PayPerTicFileUseCase`, `CuotaDeudaPayPerTicUseCase`), aplicación (`PayPerTicService`, `PayPerTicFileService`, `CuotaDeudaPayPerTicService`, `PayPerTicException`) y persistencia JPA de `paypertic`/`vw_cuota_deuda_ppt` (entidades, mapper, repositorios derivados y adaptadores). Se preservan el XLSX de generación y el procesamiento de subida legacy.
- **refactor(cobranza/payPerTic)**: `PayPerTicFileGateway`/`PayPerTicFileGatewayAdapter` componen los puertos públicos `GetChequeraSerieByUniqueUseCase`, `GetChequeraAlternativaByUniqueUseCase`, `GetPersonaByUniqueUseCase` y `GetDomicilioByUniqueUseCase`. Consumidores adaptados: `JpaPayPerTicRendicionRepositoryAdapter`, `PayPerTicFileGeneratorAdapter`, `ImportacionPagoController` y `JpaCuotaDeudaRepositoryAdapter`; se retiraron sus 3 entradas de la allowlist cross-slice (398 → 397).
- Tests nuevos: `PayPerTicServiceTest`, `PayPerTicFileServiceTest`, `PayPerTicControllerTest`, `CuotaDeudaPayPerTicServiceTest` y `ImportacionPagoControllerTest` actualizado.

### Removed (Fase 5, parte 5b-3)

- Se retiraron de la raíz `PayPerTicController`, `PayPerTicFileController`, `PayPerTicService`, `PayPerTicFileService`, `CuotaDeudaPayPerTicService`, `PayPerTic` (modelo/repositorio/excepción) y `CuotaDeudaPayPerTic` (modelo/repositorio). Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

### Tests (Fase 5, parte 5b-3)

- `mvn clean test`: **2635 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 400 → **398 líneas** (397 entradas), `controller-entity-baseline.txt` 11 líneas (10 entradas) y `query-annotation-baseline.txt` 7 líneas (6 entradas). Diagrama nuevo `docs/hexagonal-payPerTic.mmd`; actualizados `docs/hexagonal-cobranzaGeneracion.mmd` y `docs/hexagonal-cobranzaImportacion.mmd`.

### Added (Fase 5, parte 5b-2 — sistema base y archivos)

- **refactor(contable/lectivoTotal)**: nuevo slice con `LectivoTotalController` (`/lectivototal` + alias), `LectivoTotalUseCase`/`LectivoTotalService`, dominio `LectivoTotal`, entidad/mapper/repositorio/adapter JPA (`lectivo_total`), `LectivoTotalException`, DTOs/mapper web. `EmisionChequeraService`, `PreuniversitarioChequeraDetailsCreator`, `JpaTipoChequeraRepositoryAdapter` y `SpoterService` consumen el slice.
- **refactor(contable/asientoIngreso)**: `IngresoAsiento` (dominio, `IngresoAsientoUseCase`/`Service`, `IngresoAsientoRepository`, entidad/mapper/JPA repo/adapter y `IngresoAsientoException`) integrado al slice existente; `JpaIngresoAsientoMapaRepositoryAdapter` reutiliza `JpaIngresoAsientoRepository` y `IngresoAsientoEntity`; `JpaAsientoOrdenMaximoRepositoryAdapter` apunta a la nueva entidad; `SheetService` usa `IngresoAsientoService`/`IngresoAsiento` del slice.
- **refactor(sistema/tipoImpresion)**: nuevo slice con `TipoImpresionUseCase`/`Service`, dominio, entidad/mapper/repositorio/adapter JPA (`tipoimpresion`, `tim_id`/`tim_nombre`), `TipoImpresionException`. `estadoChequera` incorpora el puerto `TipoImpresionNombrePort` + `TipoImpresionNombreAdapter` que consume `TipoImpresionUseCase`, desacoplando `GetEstadoChequeraUseCaseImpl`.
- **refactor(chequera/pagarFile)**: nuevo slice con `PagarFileController` (`/pagarfile` + alias), `PagarFileUseCase`/`Service`, `PagarFileDeuda`, `PagarFileDeudaGateway` + adapter sobre `ChequeraCuotaDeudaQueryUseCase` (se agrega la sobrecarga con `reduced`/página/tamaño). `PagarFileGeneratorAdapter` de `cobranza/generacionArchivo` consume `PagarFileUseCase`. Se preserva el armado exacto del ZIP, formatos y totales.
- Tests nuevos: `LectivoTotalControllerTest`, `IngresoAsientoServiceTest`, `PagarFileServiceTest`; movido `TipoImpresionServiceTest` a su slice; actualizados `GetEstadoChequeraUseCaseImplTest`, `EmisionChequeraServiceTest` y `SpoterService`/`SheetService`.

### Removed (Fase 5, parte 5b-2)

- Se retiraron de raíz `LectivoTotalController/Service` (modelo/repositorio/excepción), `IngresoAsientoService` (modelo/repositorio/excepción), `TipoImpresionService` (modelo/repositorio/excepción) y `PagarFileController/Service`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

### Tests (Fase 5, parte 5b-2)

- `mvn clean test`: **2622 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 402 → **400 líneas** (398 entradas), `controller-entity-baseline.txt` 11 líneas (10 entradas) y `query-annotation-baseline.txt` 7 líneas (6 entradas). Diagramas nuevos: `docs/hexagonal-lectivoTotal.mmd`, `docs/hexagonal-tipoImpresion.mmd` y `docs/hexagonal-pagarFile.mmd`; actualizado `docs/hexagonal-asientoIngreso.mmd`.

### Pending (Fase 5, parte 5b — sistema)

- **5b-6 — Sheet y cierre de vistas legacy**: `SheetController/SheetService` y vistas `ChequeraClase`, `ChequeraCuotaPersona`, `ChequeraIncompleta`, `ChequeraKey`, `ChequeraPreuniv`.

### Added (Fase 5, parte 3c — fachada Chequera, correo, PDF y control de series)

- **refactor(chequera/chequera)**: nuevo slice con `ChequeraController`, `ChequeraService` (`ChequeraFacadeUseCase`), `MailChequeraService` (`MailChequeraUseCase`), `FormulariosToPdfService`, `CorreoEventPublisher`, `ChequeraGateway`/`ChequeraGatewayAdapter`, `LegacyChequeraGateway` (puente temporal para Spoter/sincronización de carrera), dominio de datos y DTOs/mapper web propios. Conserva las rutas `/chequera` y `/api/tesoreria/core/chequera`, el envío idempotente por `EnvioSolicitudUseCase`, la extensión de débitos, la eliminación/desasignación, el estado de chequera y el PDF de chequera/cuota/matrícula.
- **refactor(chequera/chequeraSerie)**: `ChequeraSerieControl` migrado a dominio, puerto `ChequeraSerieControlUseCase`, servicio, entidad, mapper, repositorio JPA y adapter; `JpaNumeradorChequeraAdapter`, `ChequeraReemplazoService`, `PreuniversitarioChequeraService` y `SpoterService` consumen el puerto.
- **refactor(chequera/impresion)**: `ChequeraImpresionProperties`, `ChequeraImpresionSnapshotComparator` y `TrackChequeraImpresionUseCase`/`TrackChequeraImpresionUseCaseImpl` con `ChequeraImpresionTrackingGateway`/`Adapter` para el registro y purga de impresiones.
- **refactor(mercadoPagoContext)**: `MercadoPagoContextDto` movido a `mercadoPagoContext/infrastructure/web/dto` y consumido por los clientes Feign de preferencia.
- Casos de uso públicos nuevos en slices colaboradores: `ChequeraSerieControlUseCase`, `SpoterDataUseCase`, sobrecarga primitiva de `CreateChequeraEliminadaUseCase` y `ChequeraDebitoUseCase`; `EnvioChequeraGatewayAdapter` pasó a consumir puertos públicos (`CaptureDomicilioUseCase`, `ChequeraFacadeUseCase`, `MailChequeraUseCase`).
- Tests nuevos/movidos: `ChequeraServiceTest`, `MailChequeraServiceTest`, `MailChequeraServiceEnvioTest`, `ChequeraImpresionSnapshotComparatorTest` (movido) y `CorreoEventPublisherTest` (movido); actualizados `JpaNumeradorChequeraAdapterTest`, `GetEstadoChequeraUseCaseImplTest`, `PreuniversitarioChequeraServiceTest`, `ChequeraReemplazoServiceTest` y consumidores.

### Changed (Fase 5, parte 3c)

- `EmisionChequeraService`, `CompletarChequerasIncompletasService`, `EliminarChequeraUseCaseImpl`, `ChequeraReemplazoService`, `GetEstadoChequeraUseCaseImpl` y `CreatePreuniversitarioUseCaseImpl` consumen `ChequeraFacadeUseCase`/`MailChequeraUseCase`; `GetEstadoChequeraUseCaseImpl` usa el read model `ChequeraCuotaPagoData` del slice `chequera/chequera`.
- `ChequeraImpresionProperties` y el comparador de snapshots mantienen `tesoreria.chequera.impresion.max-history` y la deduplicación de reimpresiones con la misma semántica.

### Removed (Fase 5, parte 3c)

- Se retiraron de la raíz `ChequeraController`, `ChequeraService`, `MailChequeraService`, `FormulariosToPdfService`, `CorreoEventPublisher`, `ChequeraSerieControl` (modelo/repositorio/servicio/excepción), `ChequeraImpresionProperties`, `ChequeraImpresionSnapshotComparator` y los DTOs root `ChequeraCuotaPagosDto`, `ChequeraDetailDto`, `ChequeraPagoDto` y `MercadoPagoContextDto`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

### Tests (Fase 5, parte 3c)

- `mvn clean test`: **2577 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only: `cross-slice-baseline.txt` 405 → **401** entradas (403 líneas), `controller-entity-baseline.txt` 10 y `query-annotation-baseline.txt` 7.

### Added (Fase 5, parte 3b — pagos, Mercado Pago, valores de OP y tarjetas MP)

- **refactor(pagos/pago)**: nuevo slice `pagos/pago` con dominio `Pago`, `ItemAsiento` y `PagoMercadoPago`, puerto de salida `PagoGateway` + `PagoGatewayAdapter`, `PagoService` (implementa `PagoConsultaUseCase`) y `PagoController` con DTOs/mapper propios. Conserva las rutas `/api/tesoreria/core/pago/...`, la consulta unificada de pagos/reemplazos, la agrupación de ítems de asiento y la idempotencia del registro de pagos de Mercado Pago.
- **refactor(pagos/valorMovimiento, compras/compra)**: `ExistsValorMovimientoByBancoUseCase` y `CompraGateway.existsValorMovimientoByBanco`; `PagosValoresController` pasó al slice `compras/compra` con `PagoValorRequest` propio, validaciones legacy (duplicado, total de OP, cuenta contable), preview y permiso `pagos.valores.editar`.
- **refactor(mercadoPagoContext)**: `MercadoPagoCoreController` y `MercadoPagoCoreService` se movieron al slice con `ChequeraCuotaCorePort`/`ChequeraCuotaCoreAdapter` (sin importar el modelo de `chequeraCuota`), `UMPreferenceMPDto` como modelo del slice con referencias opacas para cuota/reserva y DTOs de request propios; se preservaron renovaciones, sanitización, preferencias, contexto por cuota y contexto de reserva vacante. `ProcessPaymentEventUseCase` pasó a consumir `PagoConsultaUseCase`.
- **refactor(chequera/tipoChequeraMercadoPagoCreditCard)**: nuevo slice con dominio, puerto/adaptador JPA, servicio y controller con las mismas rutas y status; `TipoChequeraMercadoPagoCreditCardEntity` conserva la tabla y claves de la entidad legacy.
- Se agregaron casos de uso públicos en slices colaboradores: `FindChequeraPagoReemplazosByTipoPagoAndFechaUseCase`, `CreateChequeraPagoSolicitudUseCase`, `MarcarPagoCuotaUseCase`, `UpdateMercadoPagoContextChequeraPagoUseCase` y `ExistsValorMovimientoByBancoUseCase`.
- Tests nuevos: `PagoControllerTest`, `TipoChequeraMercadoPagoCreditCardServiceTest` y `MercadoPagoCoreServiceTest`; se actualizaron/movieron `PagoServiceTest`, `PagosValoresControllerTest`, `RegenerarAsientoIngresoUseCaseImplTest`, `ProcessPaymentEventUseCaseImplTest`, `CreateReservaVacanteUseCaseImplTest`, `GetDeudaPersonaUseCaseImpl` y las pruebas de Mercado Pago afectadas.

### Changed (Fase 5, parte 3b)

- `RegenerarAsientoIngresoUseCaseImpl` consume `PagoConsultaUseCase`; `GetDeudaPersonaUseCaseImpl` y `CreateReservaVacanteUseCaseImpl` consumen `MercadoPagoCoreService` del slice `mercadoPagoContext`; los clientes Feign `PreferenceClient`/`PreferenceVacanteClient` reciben el `UMPreferenceMPDto` del slice.
- `UMPreferenceMPDto` queda en el dominio de `mercadoPagoContext` con `chequeraCuota` y `reservaVacante` opacas para evitar dependencias de modelos de otros slices; el JSON se mantiene al serializar los objetos reales.

### Removed (Fase 5, parte 3b)

- Se retiraron de la raíz `PagoController`, `PagoService`, `PagoDto`, `ItemAsientoDto`, `PagosValoresController`, `MercadoPagoCoreController`, `MercadoPagoCoreService`, los DTOs root de Mercado Pago (`UMPreferenceMPDto`, `PreferenciaContextPatchDto`, `RenovacionesCandidatosRequest`, `SanitizacionContextosRequest`), `TipoChequeraMercadoPagoCreditCardController/Service`, el modelo/repositorio/excepción de `TipoChequeraMercadoPagoCreditCard`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos.

### Tests (Fase 5, parte 3b)

- `mvn clean test`: **2571 tests**, 0 failures, 0 errors, 0 skipped; `CrossSliceArchitectureGuardTest` en verde. Allowlists sin cambios (405 entradas / 10 / 7).

> Basado en el working tree al 2026-12-20: Fases 0–4 del refactor hexagonal más las **Fase 5 partes 1–3c, 4a, 4b, 5a y 5b (corte 1)**. Se migraron los 69 archivos `.kt` a Java, se retiró Kotlin de `pom.xml` y se eliminaron los 10 `legacy/` restantes de Fase 4; la parte 1 migra académico/dependencias; la parte 2 agrega `compras/compra`/`compras/costoParameter` y comandos/sincronización/controllers de valores; la parte 3a migra recibos de facturación electrónica, delegación/mensajes, `Debito` y `TipoPagoFecha`; la parte 3b agrega `pagos/pago`, mueve `PagosValoresController` a `compras/compra`, migra `MercadoPagoCore` a `mercadoPagoContext` y crea `tipoChequeraMercadoPagoCreditCard`; la parte 3c migra la fachada `Chequera` (controller, facade, mail, PDF, gateway y bridge legacy), `ChequeraSerieControl` y el tracking de impresión, moviendo los DTOs root; la parte 4a migra la base contable (`ContabilidadController/Service` → slice `contable/contabilidad`, gateway, saldos y bloqueo); la parte 4b migra los reportes contables (`BalanceController/Service`, `MayorConsultaService`, `SumasSaldosService` y DTOs → slice `contable/balance`, gateway de reportes y overloads de `ContabilidadUseCase`); la parte 5a migra personas/notificaciones (`personas/personaBeneficiario`, `personas/personaSuspendido`, `personas/postal` y `notificacion`, con gateway, persistencia y puertos nuevos); la parte 5b (corte 1) agrega `sistema/ldap`, `sistema/tool`, `contable/coeficienteInflacion` y absorbe controllers en slices existentes; la parte 5b-2 integra `lectivoTotal`, `asientoIngreso` y `pagarFile`; la parte 5b-3 migra `cobranza/payPerTic` (`PayPerTic`, `PayPerTicFile` y `CuotaDeudaPayPerTic`) con consumidores adaptados; la parte 5b-4 migra `asientoInflacion`, `ProcessBaja`, `EjercicioExceptionAdvice` y las vistas/modelos contables, de bajas, domicilio, legajo, ingreso por período, orden de pago entregado, plantilla de arancel y tipo de chequera por sede, dejando el resto de sistema listado como pendiente. Allowlists shrink-only: `cross-slice-baseline.txt` 409 → 391 líneas (389 entradas), `controller-entity-baseline.txt` 12 → 8 entradas, `query-annotation-baseline.txt` 7 → 5 entradas; **2647 tests en verde**. La parte 5b quedó dividida en 5b-2, 5b-3 y 5b-4 (completadas), 5b-5 y 5b-6. Sin cambios de rutas, contratos exitosos, permisos, configuración ni DDL; sin cambio de `16.0.2` en `pom.xml` por ahora.

> Basado en `git diff HEAD` (staged, 2026-12-21): 2747 archivos, +71509/−30509 líneas. Se completó el refactor hexagonal de los slices legacy (Fases 0–5 y limpiezas residuales), se eliminaron las 69 fuentes Kotlin legacy y se retiraron `kotlin-stdlib`, `jackson-module-kotlin` y `kotlin-maven-plugin` de `pom.xml`; se corrigió `umhub/reservaVacante` para crear la preferencia de Mercado Pago fuera de la transacción y se preservaron rutas, alias, contratos REST, permisos, configuración y DDL en el alcance documentado. Sin cambios de API pública ni capacidad nueva; refactor interno + fix ⇒ **patch** (`16.0.2` → `16.0.3`). No ejecutado: pruebas realizadas previamente por el usuario.

## [16.0.2] - 2026-12-18

### Fixed

- **fix(contable/cuentaMovimiento)**: `DeleteAsientoUseCaseImpl` valida las líneas antes de borrar: rechaza con `AsientoConflictoException` (sin borrar nada) asientos con líneas de más de un comprobante o de más de un documento (`proveedorMovimientoId`), o que mezclan líneas de factura con líneas de asignación de costos (concepto normalizado con `asignacion de costos`). El borrado por comprobante conserva el rechazo de líneas ajenas y, cuando el comprobante no es el `1` genérico, también rechaza la mezcla de factura y asignación.
- **fix(contable/asiento)**: `JpaAsientoOrdenMaximoRepositoryAdapter` suma los punteros contables de `movprov` (`ProveedorMovimientoEntity`) y `entrega` (`EntregaEntity`) al máximo con el que se siembra la secuencia de orden contable; `AsientoOrdenMaximoRepository` documenta las fuentes. Evita reutilizar un número que una factura o una asignación ya referencia aunque no tenga filas en `asiento`/`movcon`/`ingreso_asiento`/`valores`.
- **fix(contable/facade)**: `ContabilidadService.deleteAsiento(fecha, orden)` verifica el ejercicio (inexistente o bloqueado ⇒ `EjercicioBloqueadoException` y devuelve `false`), borra vía `CuentaMovimientoService.deleteAsiento` (con detección de conflicto) y elimina la cabecera `asiento` si existe. `saveAsiento` deja de llamar a `deleteAsientoDesde`, que borraba la cabecera recién creada y dejaba `movcon` huérfano; el orden ya viene reservado y libre por `ReservarOrdenContableUseCase`.
- **fix(controller/facade/CompraController)**: los comandos legacy de comprobantes, valores y orden de pago (`deleteComprobante`, `anulateComprobante`, `anulateValor`, `deleteValor`, `addValores`, `anulateOrdenPago`) traducen `AsientoConflictoException` a `409 Conflict` en lugar de caer en el error genérico; `anulateComprobante` devuelve el cuerpo `{ "error": "ASIENTO_CONFLICTO", "message": ... }`.
- **fix(pagos/facturaCompra)**: `FacturaCompraService` completa `proveedorMovimientoId` en las líneas de `cuenta_movimiento` que genera al contabilizar una factura, identificando el documento dueño.
- **fix(pagos/ordenPago)**: nuevo `FacturaAsientoValidator` valida que un puntero contable de factura o entrega apunte a un asiento real y propio (factura: contrapartida de la cuenta del proveedor por importe y sentido, sin líneas de asignación ni `proveedorMovimientoId = 0`; entrega: dos líneas por detalle que suman el total en Debe y Haber, con cuentas de artículo y ubicación). `OrdenPagoPreparador.preparar` agrega los errores `Factura ... con asiento contable inválido` y `Asignación de costos ... con asiento contable inválido`; `contextoDe` descarta el orden inválido (lo deja `null`) para que la reconstrucción lo regenere.
- **fix(pagos/trazaContable)**: `TrazaContableCalculator` decide la propiedad de cada línea por documento (`proveedorMovimientoId`) y no sólo por tipo de comprobante: no toma como propias las asignaciones de otra factura, acepta las de la factura de la entrega (conjunto de facturas de pago resuelto vía `ProveedorPagoService`) y las históricas con `proveedorMovimientoId` nulo sólo si coincide el comprobante. `AsientoPropuestoBuilder.fechaDe` conserva la fecha contable del hijo aunque el orden esté vencido o se haya invalidado, y sólo usa la fecha de referencia cuando falta la fecha contable.

### Tests

- `DeleteAsientoUseCaseImplTest`: agrega el rechazo de asiento mezclado sin comprobante y de mezcla factura/asignación por comprobante.
- `FacturaAsientoValidatorTest` (nueva): factura válida, puntero a asignación, asiento inexistente, entrega válida por total de detalles y puntero a asiento manual.
- `TrazaContableCalculatorTest`: agrega `noConsideraPropiasLasLineasDeAsignacionDeOtraFactura`.
- `FacturaCompraServiceTest`: verifica `proveedorMovimientoId` en las líneas generadas.
- `AsientoOrdenMaximoIT`: amplía el oráculo SQL con `movprov.MvP_NroComp` y `entrega.NoE_MCo_NroComp`.
- `EjercicioBloqueadoConsumidoresTest`: ajusta `saveAsiento` (ya no consulta `findByAsiento` ni borra líneas).

### Notes

- Sin cambios de rutas, contratos de respuesta exitosos, configuración, dependencias, permisos ni DDL; sin `@Query`, SQL escrito a mano ni `@RequestParam` nuevos.
- Mermaid actualizado por inspección manual en `docs/hexagonal-asiento.mmd`, `docs/hexagonal-cuentaMovimiento.mmd`, `docs/hexagonal-ordenPago.mmd` y `docs/hexagonal-trazaContable.mmd`; `docs/README.md` actualizado.
- No ejecutado: pruebas realizadas previamente por el usuario. Verificación por inspección manual (sin `mvn`, `mmdc` ni `npx`).

> Based on `git diff HEAD` (staged, 2026-12-18): 16 archivos, +608/−47 —10 de `src/main` (incluido el nuevo `FacturaAsientoValidator`) y 6 suites de `src/test`— más `pom.xml`, `CHANGELOG.md`, `README.md`, `docs/README.md` y los cuatro diagramas en esta preparación. Sin endpoints nuevos ni cambios de contrato exitoso; correcciones de consistencia contable, validación de punteros, borrado seguro y `409` ante conflicto en endpoints legacy existentes ⇒ **patch** (`16.0.1` → `16.0.2`).

## [16.0.1] - 2026-12-17

### Fixed

- **fix(personas/deudaExamen)**: `GetDeudaExamenUseCaseImpl` consulta el legajo (`FindLegajoByUniqueUseCase.findByFacultadIdAndPersonaIdAndDocumentoId`) cuando no hay chequeras de la persona en el lectivo corriente. Si la carrera del legajo tiene `chequeraunica == 1` (flag `Byte`, tolerante a nulos y a legajo/carrera ausentes), reintenta la búsqueda con las chequeras de lectivo `<=` el corriente ordenadas por `lectivoId` descendente (`ChequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual` → `GetChequeraSerieLectivoIdsByPersonaUseCase` → `ChequeraSerieRepository` → query derivada `findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqualOrderByLectivoIdDesc`). Sin flag o con legajo/carrera inexistente/carrera nula se mantiene el fallback anterior (respuesta `autorizadoRendir=false`, `matriculaPagada=false`, `cuotasAdeudadas=1000`, `importeAdeudado=100000000`, `habilitadoTesoreria=false`). El contrato `DeudaExamen`/`DeudaExamenResponse` y la ruta del endpoint no cambian.

### Tests

- Se amplía `GetDeudaExamenUseCaseImplTest` con 8 escenarios: sin serie actual no consulta el fallback ni el legajo; con serie actual no consulta el legajo; sin flag, sin carrera o sin serie anterior mantiene el fallback; con flag usa la serie anterior y evalúa deuda cero, arancel vencido, matrícula impaga y habilitación manual vigente.

### Notes

- Sin cambios de esquema, `pom.xml` (dependencias) ni permisos nuevos; query derivada JPA sin `@Query`. `docs/hexagonal-deudaExamen.mmd` actualizado con la dependencia `FindLegajoByUniqueUseCase` y registrado en `docs/README.md`.
- No ejecutado: pruebas realizadas previamente por el usuario. Verificación de Mermaid por inspección manual (sin `mmdc`/`npx` por indicación del usuario).

> Based on `git diff HEAD` (staged, 2026-12-17): 8 archivos, +256/−11 —`ChequeraSerieService`, `GetChequeraSerieLectivoIdsByPersonaUseCase(Impl)`, `ChequeraSerieRepository`, `JpaChequeraSerieRepositoryAdapter`, `JpaChequeraSerieRepository` (nueva derivada `findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqualOrderByLectivoIdDesc`), `GetDeudaExamenUseCaseImpl` (dependencia `FindLegajoByUniqueUseCase` + fallback por `Carrera.chequeraunica == 1`) y `GetDeudaExamenUseCaseImplTest`— más `pom.xml`, `CHANGELOG.md`, `README.md`, `docs/README.md` y `docs/hexagonal-deudaExamen.mmd` en esta preparación. Fix correctivo de comportamiento sobre un endpoint existente, sin cambios de URL, contrato, configuración, permisos, esquema ni nuevas capacidades públicas ⇒ **patch** (`16.0.0` → `16.0.1`).

## [16.0.0] - 2026-12-17

### Added

- **feat(chequera/facturacionElectronicaEnvio)**: slice nuevo `hexagonal/chequera/facturacionElectronicaEnvio` con cola persistente de envío de recibos (`facturacion_electronica_envio`) y estados `PENDIENTE`, `ENVIANDO`, `ENVIADA`, `ERROR_TRANSITORIO`, `ERROR_DEFINITIVO`.
- **feat(chequera/facturacionElectronicaEnvio)**: `POST /api/tesoreria/core/chequera/facturacionElectronica/envio/reclamar` reclama un lote FIFO con lock pesimista por fila, `lease_hasta`, `lease_token` e incremento de intentos (lote 1..500, default 50; lease 1..3600 s, default 300); `POST /api/tesoreria/core/chequera/facturacionElectronica/envio/{facturacionElectronicaId}/resultado` registra el resultado validando el token vigente (`409` si el lease ya no pertenece al worker, `404` si no existe el envío); `POST /api/tesoreria/core/chequera/facturacionElectronica/envio/{facturacionElectronicaId}/reenviar` (permiso `chequeras.facturacionElectronica.enviar`, alcance por sede) encola un reenvío prioritario y rechaza con `409` si sigue `ENVIANDO`; `GET /api/tesoreria/core/chequera/facturacionElectronica/envio/resumen` (permiso `chequeras.facturacionElectronica.consultar`, alcance global) devuelve contadores, pendiente más antiguo, próximo intento, último enviado y últimos errores.
- **feat(chequera/facturacionElectronicaEnvio)**: la consulta de detalle de la chequera expone por recibo `estadoEnvio`, `intentosEnvio`, `proximoIntentoEnvio`, `enviadoAt`, `errorEnvioCodigo`, `errorEnvioMensaje` y `actualizadoEnvio`.
- **feat(facturacionElectronica)**: al persistir una factura electrónica (alta individual o lote) se crea en la misma transacción su fila de envío `PENDIENTE` si no existe. El libro IVA (`SheetService`) reemplaza la columna «Enviada» por «Estado Envío» con el estado de la cola.

### Fixed

- **fix(recibos-emitidos/libro IVA)**: `SheetService.generarLibroIvaWorkbook` deja de leer `FacturacionElectronica.enviada` y completa la columna 11 con el estado de `facturacion_electronica_envio` (vacío si no hay fila).

### Removed

- **BREAKING refactor(facturacionElectronica)**: se eliminan el envío legacy core→facturador→sender (`EnviarReciboFacturacionElectronicaUseCase`, `EnviadorReciboPort`, `FacturadorReciboAdapter`, `FacturadorReciboClient`, `FacturadorReciboException`), el endpoint `POST /api/tesoreria/core/chequera/facturacionElectronica/recibo/{facturacionElectronicaId}/enviar` y la consulta legacy `GET /facturacionElectronica/pendientes`; `FacturacionElectronica` deja de mapear `enviada`/`retries` y `ReciboFacturacionElectronicaResponse` reemplaza los campos `enviada`/`retries` por los campos de estado de envío.
- **BREAKING refactor(personas/persona)**: se retira la consulta de **pendientes preuniversitarios** (`GET /api/tesoreria/core/persona/pendientes/preuniversitario/{facultadId}/{lectivoId}/{geograficaId}`, `PendienteChequeraService.preuniversitario`, `FindPendientesPreuniversitarioUseCase(Impl)` y su test, y la clave `chequeras.pendientes.preuniversitario` de `permisos.yaml` y `docs/sql/V444`). `PendienteChequeraController` y `PendienteChequeraService` quedan sólo con el listado de grado; el sync de manifiestos desactiva la clave existente en la base sin borrar asignaciones. Sin cambios de esquema ni de dependencias.

### DDL

- `docs/sql/V456__facturacion_electronica_envio.sql`: crea `facturacion_electronica_envio` con índices de reclamo y backfill desde `facturacion_electronica.enviada`/`retries` (idempotente; ENVIADA/PENDIENTE).
- `docs/sql/V457__facturacion_electronica_legacy_envio_limpieza.sql`: elimina `enviada` y `retries` de `facturacion_electronica`. Aplicar después de desplegar core, facturador, sender y frontend nuevos.

### Tests

- `EnvioFacturacionServiceTest`, `EnvioFacturacionControllerTest` y `EnvioFacturacionRepositoryAdapterTest` (reclamo FIFO/prioridad/lease vencido, backoff, reenvío, resumen); `SheetServiceLibroIvaTest` ahora valida la columna `Estado Envío`; se retiran las suites del envío legacy y de pendientes preuniversitarios y se ajusta `FacturacionElectronicaChequeraControllerTest`/`FacturacionElectronicaServiceTest`.

### Notes

- `docs/hexagonal-facturacionElectronicaEnvio.mmd` (nuevo), `docs/hexagonal-facturacionElectronica.mmd` y `docs/hexagonal-persona.mmd` actualizados y registrados en el visor (`docs/index.html` y `docs/script.js`). Sin dependencias nuevas en `pom.xml`; sin `@Query`, SQL escrito a mano ni `@RequestParam` nuevos.
- No ejecutado: pruebas realizadas previamente por el usuario. Verificación de Mermaid por inspección manual (sin `mmdc`/`npx` por indicación del usuario).

> Based on `git diff HEAD` (staged, 2026-12-17): 59 archivos, +1670/−552 antes de esta documentación —slice nuevo `facturacionElectronicaEnvio` (22 archivos), refactor de envío en `facturacionElectronica` y `FacturacionElectronicaService`/`SheetService`, retiro de pendientes preuniversitarios en `personas/persona` y `permisos.yaml`, scripts `docs/sql/V456`/`V457` y las suites nuevas/ajustadas en `src/test`— más `pom.xml`, `CHANGELOG.md`, `README.md`, `docs/README.md`, `docs/hexagonal-facturacionElectronicaEnvio.mmd`, `docs/hexagonal-facturacionElectronica.mmd`, `docs/hexagonal-persona.mmd`, `docs/index.html` y `docs/script.js` en esta preparación. Se eliminan endpoints públicos (envío de recibo, pendientes legacy y pendientes preuniversitarios), se reemplazan campos del contrato de recibo (`enviada`/`retries`) y se retiran columnas legacy (`enviada`/`retries` en V457) ⇒ **major** (`15.1.0` → `16.0.0`).

## [15.1.0] - 2026-12-16

### Added

- **feat(chequera/facturacionElectronicaAutomatica)**: **slice nuevo** bajo `chequera/` con base `/api/tesoreria/core/chequera/facturacionElectronica/automatica` (sólo ruta larga). Cola persistente de facturación electrónica automática sobre `facturacion_electronica_trabajo` (estados `PENDIENTE`, `EN_PROCESO`, `EMITIDA`, `ERROR_TRANSITORIO`, `RECHAZADA`, `REQUIERE_REVISION`) y `facturacion_electronica_intento` (historial de solicitudes/respuestas AFIP). `GET /estado` devuelve los contadores por estado y `ultimoEmitido`; `POST /trabajos` lista paginado con filtro opcional `{estado,page,size}` por body (size acotado a 1..100). Ambos exigen `chequeras.facturacionElectronica.consultar`.
- **feat(chequera/facturacionElectronicaAutomatica)**: `POST /procesar` (permiso `chequeras.facturacionElectronica.procesar`, body opcional `{limite}`, default `lote-manual` 20) procesa la cola y devuelve `{procesados, emitidas, rechazadas, transitorias, revision, omitidas, circuitOpen}`. `POST /trabajo/{trabajoId}/reintentar` (permiso `.reintentar`; `400` si el trabajo está `EN_PROCESO` o `EMITIDA`, reinicia intentos/errores y lo deja `PENDIENTE`) y `POST /trabajo/{trabajoId}/reconciliar` (permiso `.reconciliar`; sólo `REQUIERE_REVISION`, consulta AFIP por el `numeroEsperado` del último intento, valida resultado `A`, documento normalizado e importe, y emite o crea la factura si coincide). Errores `404` para trabajo inexistente y `400` para transiciones inválidas. Ambos registran el `X-User-Id` en log.
- **feat(chequera/facturacionElectronicaAutomatica)**: `POST /backfill` (permiso `.backfill`, body `{fechaDesde, fechaHasta, limite}`) encola pagos históricos elegibles; por defecto últimos 90 días hasta hoy y límite 500, con `400` si `fechaHasta < fechaDesde`. El detector (cron cada 5 minutos y reconciliación diaria a las 04:00 por defecto) selecciona por Criteria API sólo IDs de `chequera_pago` con `tipoPagoId > tipoPagoMinimo` (default 2), en el rango de fechas, sin factura electrónica previa ni trabajo en cola, paginando por `chequeraPagoId` y encolando de forma idempotente.
- **feat(chequera/facturacionElectronicaAutomatica)**: `EmisionFacturacionService` reclama el siguiente trabajo con lock pesimista (`PESSIMISTIC_WRITE`), registra cada intento (`ENVIADO`/`RESPUESTA_RECIBIDA`/`ERROR`/`INDETERMINADO`) con el número esperado (`max(numeroComprobante) + 1`) y emite vía Feign a `tesoreria-facturador-service` (`FacturadorFacturacionClient`: `POST /api/tesoreria/facturador/emitir` y `GET /api/tesoreria/facturador/consultar/{tipoAfip}/{puntoVenta}/{numeroComprobante}`). Clasifica errores: rechazo AFIP o 4xx → `RECHAZADA` sin reintento; timeout/5xx indeterminado → `REQUIERE_REVISION`; transitorio → `ERROR_TRANSITORIO` con backoff `1,5,15,60,360` minutos y paso a revisión al agotar `max-intentos` (8); circuit breaker tras 5 fallos consecutivos con pausa de 10 minutos. `PreparadorFacturacion` usa CUIT/razón social de la delegación fiscal cuando existe o DU con datos de la persona y `Consumidor Final` (`idCondicionIva = 5`), e importe a 2 decimales `HALF_UP`; el alta exitosa persiste en `facturacion_electronica` (`enviada = 0`, `retries = 0`).
- **feat(chequera/facturacionElectronicaAutomatica)**: jobs `@Scheduled` en `FacturacionElectronicaAutomaticaWorker` (activos salvo `app.testing=true`): detección periódica, detección de reconciliación, worker de cola con semáforo de 1 slot y executor dedicado, y recuperación de leases vencidos (si el último intento está `ENVIADO`/`RESPUESTA_RECIBIDA`/`INDETERMINADO` pasa a `REQUIERE_REVISION`; si no, vuelve a `PENDIENTE`). Propiedades en `FacturacionElectronicaAutomaticaProperties` (prefijo `tesoreria.facturacion-electronica.automatica`): `enabled`, `zona` (`America/Argentina/Buenos_Aires`), `cron-deteccion`, `cron-reconciliacion`, `dias-deteccion` (7), `dias-reconciliacion` (90), `worker-delay-ms` (5000), `lote-worker` (100), `lote-manual` (20), `stale-minutes` (5), `max-intentos` (8), `backoff-minutos`, `circuit-breaker-fallos` (5), `circuit-breaker-pausa-minutos` (10), `throttle-ms` (0), `comprobante-id` (14) y `tipo-pago-minimo` (2).
- **feat(permisos)**: 4 claves nuevas en `permisos.yaml` (`chequeras.facturacionElectronica.procesar`, `.reintentar`, `.reconciliar`, `.backfill`) y `docs/sql/V455__facturacion_electronica_automatica_permisos.sql` como camino offline idempotente (sólo catálogo `permiso`). El endpoint de consulta reutiliza `chequeras.facturacionElectronica.consultar` de 15.0.0.
- **DDL**: `docs/sql/V454__facturacion_electronica_automatica.sql` crea `facturacion_electronica_trabajo` (única por `chequera_pago_id`, índices por estado/próximo intento y lease) e `facturacion_electronica_intento` (única por `trabajo_id` + `numero_intento`); no modifica `facturacion_electronica`.
- `FacturacionElectronicaRepository` suma la derivada `findTopByComprobanteIdAndNumeroComprobanteIsNotNullOrderByNumeroComprobanteDesc` para calcular el número esperado.

### Tests

- test(chequera/facturacionElectronicaAutomatica): suites nuevas `DetectorFacturacionServiceTest` (3), `EmisionFacturacionServiceTest` (13), `PagoFacturableCriteriaRepositoryImplTest` (1), `PreparadorFacturacionTest` (3) y `FacturacionElectronicaAutomaticaControllerTest` (5, `@WebMvcTest` + `MockMvcTester`, declara los permisos).
- Diagrama nuevo `docs/hexagonal-facturacionElectronicaAutomatica.mmd` registrado en el visor (`docs/index.html` y `docs/script.js`).

### Notes

- Endpoints, tablas, permisos y configuración aditivos; sin cambios de contratos existentes, sin dependencias nuevas, sin `@Query`, SQL escrito a mano ni `@RequestParam` nuevos. `bootstrap.yml` agrega el bloque de variables de entorno `TESORERIA_FACTURACION_AUTOMATICA_*` bajo `app.facturacion-electronica.automatica`, mientras `FacturacionElectronicaAutomaticaProperties` y los `@Scheduled` leen `tesoreria.facturacion-electronica.automatica` (se documentan los defaults de la clase).

## [15.0.1] - 2026-12-16

### Fixed

- **fix(contable/asientoIngreso)**: `AsientoIngresoJobWorker` ahora regenera cada tarea a través de `AsientoIngresoService.regenerar(...)` en lugar de invocar directamente `RegenerarAsientoIngresoUseCase`, y se retira su manejo local de `DataIntegrityViolationException`. El job masivo comparte así con la regeneración individual el reintento único ante clave duplicada en `ingreso_asiento`/`asiento` o `PessimisticLockingFailureException`, y el duplicado en `chequera_pago_asiento` se registra como `REGENERACION_FALLIDA` con el mensaje del servicio, sin reintento. `AsientoIngresoJobWorker` deja de depender de `ClavesDuplicadas`.

### Tests

- test(contable/asientoIngreso): suite nueva `AsientoIngresoJobWorkerTest` con dos casos: duplicado de `asiento` reintentado una vez hasta `GENERADO` (tarea registrada OK y job completado) y duplicado en `chequera_pago_asiento` registrado como `REGENERACION_FALLIDA` tras un solo intento.

### Notes

- Sin cambios de rutas, DTOs, contratos REST, configuración, dependencias, permisos, esquema ni DDL. Sin `@Query`, SQL escrito a mano ni `@RequestParam` nuevos.
- `docs/hexagonal-asientoIngreso.mmd` actualiza el nodo `AsientoIngresoJobWorker` y reemplaza sus flechas hacia casos de uso y `ClavesDuplicadas` por una flecha hacia `AsientoIngresoService`; el diagrama sigue registrado en el visor (`docs/script.js`/`docs/index.html`).
- No ejecutado: pruebas realizadas previamente por el usuario. La verificación de Mermaid se hizo por inspección manual contra el checklist de la skill (sin `mmdc`/`npx` por indicación del usuario).

> Based on `git diff HEAD` (staged, 2026-12-16): 4 archivos, +124/−26 antes de esta documentación —`AsientoIngresoService` (+5/−3, javadoc), `AsientoIngresoJobWorker` (+12/−20), `AsientoIngresoJobWorkerTest` (nuevo, 109 líneas) y `docs/hexagonal-asientoIngreso.mmd` (+2/−3)— más `pom.xml`, `CHANGELOG.md`, `README.md` y `docs/README.md` en esta preparación. Fix interno sin cambios de API, contrato, configuración ni dependencias ⇒ **patch** (`15.0.0` → `15.0.1`).

## [15.0.0] - 2026-12-15

### Added

- **feat(chequera/facturacionElectronica)**: **slice nuevo** bajo `chequera/` con base `/api/tesoreria/core/chequera/facturacionElectronica` (sólo ruta larga). `GET /{facultadId}/{tipoChequeraId}/{chequeraSerieId}` (permiso `chequeras.facturacionElectronica.consultar`) devuelve `DetalleFacturacionElectronicaResponse` con `delegacion`, `recibos[]` (comprobante, número, CAE, envío) y `pagos[]` (producto, tipo de pago y resumen de cuota); valida la sede con `SedeAccessValidator.validarChequera` y responde `404` si la chequera no existe.
- **feat(chequera/facturacionElectronica)**: `PUT .../delegacion` (permiso `chequeras.facturacionElectronica.delegar`) crea o actualiza los datos fiscales en `chequera_facturacion_electronica` sobre el servicio legacy `ChequeraFacturacionElectronicaService`: normaliza el CUIT quitando guiones, recorta espacios, exige `condicionIva` dentro de los 6 valores históricos (`CondicionIva`) y valida el e-mail si no está vacío (`ToolService.mailValidate`); `DELETE .../delegacion` (permiso `chequeras.facturacionElectronica.eliminar`) borra la delegación (`204`, `404` si no existe).
- **feat(chequera/facturacionElectronica)**: `POST /recibo/{facturacionElectronicaId}/enviar` (permiso `chequeras.facturacionElectronica.enviar`) ubica la chequera del recibo, valida sede y llama al facturador por el cliente Feign nuevo `FacturadorReciboClient` (`tesoreria-facturador-service`, `GET /api/tesoreria/facturador/sendOne/recibo/{facturacionElectronicaId}`); responde `404` si el recibo no existe y `502` si el facturador falla.
- **feat(chequera/facturacionElectronica)**: `POST /recibos-emitidos` (permiso `chequeras.facturacionElectronica.recibosEmitidos`) recibe `{fechaDesde, fechaHasta}` (`LocalDate`), exige alcance global (`SedeAccessValidator.validarAlcanceGlobal`: administrador o central) y devuelve el XLSX del libro IVA como adjunto `recibos-emitidos.xlsx`; `400` si faltan fechas. `SheetService` suma `generarLibroIvaWorkbook`/`generarLibroIvaXlsx` (bytes en memoria) y `RecibosEmitidosReportAdapter` arma el rango UTC de día completo.
- **feat(configuration/security)**: `JwtIdentityRequestFilter` + `JwtIdentityConfiguration` resuelven la identidad desde el JWT de sesión: si el `Bearer` valida y el `sub` es numérico, expone ese valor como `X-User-Id` y `X-Usuario-Id` (pisa el header del cliente para evitar spoofing) para controllers, PEP de permisos y auditoría; sin JWT válido conserva el header original como fallback para legacy/VB6 y llamadas internas. `JwtConfiguration.jwtDecoder` pasa a validar emisor (`app.jwt.issuer`, default `tesoreria-core`) y vigencia con `JwtValidators.createDefaultWithIssuer`.
- **feat(permisos)**: 5 claves nuevas en `permisos.yaml` (`chequeras.facturacionElectronica.consultar`, `.delegar`, `.eliminar`, `.enviar`, `.recibosEmitidos`) y `docs/sql/V453__facturacion_electronica_permisos.sql` como camino offline idempotente (sólo catálogo `permiso`, sin esquema ni asignación a roles/usuarios).

### Changed

- **BREAKING fix(baja/processBaja)**: `GET /processBaja/undo/{facultadId}/{tipoChequeraId}/{chequeraSerieId}` y su alias largo pasan a **`POST /undo/...`**; un consumidor que siga llamando con `GET` deja de funcionar.
- **fix(baja/processBaja)**: `ProcessBajaService.makeBaja` reemplaza los `Assert` por `ResponseStatusException`: `400` ante baja/fecha/identificadores nulos y `404` si la chequera serie no existe (consulta previa antes de insertar la baja, evitando el `500` por FK). `undoBaja` se expone sólo como `POST`.
- **fix(recibos-emitidos/libro IVA)**: `SheetService.generateLibroIva` delega en `generarLibroIvaWorkbook` y conserva la escritura a archivo en `path.files`; el armado tolera `facturaciones` nulo, chequera/comprobante/pago/cuota ausentes y valores nulos (celdas vacías en lugar de `NullPointerException`) y el flag `enviada` se compara con `Byte.valueOf((byte) 1)`.
- **chore(ci)**: `.github/workflows/generate-docs.yml` actualiza `actions/upload-pages-artifact` de `v3` a `v5`.

### Fixed

- **fix(chequera/politicaArancelaria)**: las cuotas sintéticas armadas desde `lectivo_cuota` completan `chequeraSerieId`, `mes`, `anho` y `tramoId`; `RecalculateCuotaByUniqueIndexUseCaseImpl` y `SanitizeChequeraCuotaArancelUseCaseImpl` omiten el recálculo de `codigoBarras`/`i2Of5` cuando falta identidad, importes o vencimientos, evitando el `500` de `DecimalFormat.format(null)`.
- **fix(umhub/reservaVacante)**: `CreateReservaVacanteUseCaseImpl` valida `tipoDocumento`, `campanhaId` y `numeroDocumento` antes de persistir o llamar a Mercado Pago (`400` por faltantes o documento sin dígitos, normalizando a dígitos) y el método de creación pasa a `@Transactional`.

### Tests

- test(chequera/facturacionElectronica): suites nuevas `FacturacionElectronicaChequeraControllerTest` (8 casos, `@WebMvcTest` + `MockMvcTester`, incluye declaración de permisos), `GetDetalleFacturacionElectronicaUseCaseImplTest` (3), `SaveDelegacionFacturacionElectronicaUseCaseImplTest` (5), `DeleteDelegacionFacturacionElectronicaUseCaseImplTest` (2), `EnviarReciboFacturacionElectronicaUseCaseImplTest` (2) y `GenerarRecibosEmitidosUseCaseImplTest` (2).
- test(configuration/security): suite nueva `JwtIdentityRequestFilterTest` (6 casos: subject en `X-User-Id`, prioridad sobre header spoofeado, fallback sin JWT o con JWT inválido, subject no numérico y wrapper en mayúsculas/minúsculas).
- test(politicaArancelaria): `RecalculateCuotaByUniqueIndexUseCaseImplTest` suma 2 casos (identidad de la cuota sintética y omisión del código de barras) y `SanitizeChequeraCuotaArancelUseCaseImplTest` suma 1.
- test(umhub/reservaVacante): suite nueva `CreateReservaVacanteUseCaseImplTest` (7 casos, incluida la verificación de `@Transactional`).
- test(baja/service): suites nuevas `ProcessBajaServiceTest` (6 casos, incluido `elUndoSeExponeComoPostYNoComoGet`) y `SheetServiceLibroIvaTest` (2 casos del XLSX con 16 columnas y rango sin datos).

### Notes

- Sin dependencias nuevas en `pom.xml`: el cliente Feign usa OpenFeign ya presente y JWT reutiliza `spring-security-oauth2-jose` de 14.3.0. `docs/dependencies.mmd` no cambia.
- Sin cambios de esquema: `docs/sql/V453__facturacion_electronica_permisos.sql` sólo inserta/actualiza claves de catálogo. Los endpoints nuevos usan path variables, `@RequestBody` y headers `Authorization`/`X-User-Id`; sin `@Query`, SQL escrito a mano ni `@RequestParam` nuevos.
- El slice `facturacionElectronica` compone adaptadores sobre slices/legacy existentes (`ChequeraSerieService`, `ChequeraPagoService`, `FacturacionElectronicaService`, `ChequeraFacturacionElectronicaService`, `SheetService`, `ToolService`, `SedeAccessValidator`) según la decisión D2 del plan; su diagrama queda registrado en el visor de documentación.
- No ejecutado: pruebas realizadas previamente por el usuario. La verificación de Mermaid se hizo por inspección manual contra el checklist de la skill (sin `mmdc`/`npx` por indicación del usuario).

> Based on `git diff HEAD` (staged, 2026-12-15): 73 archivos, +3113/−73 antes de esta documentación —59 archivos de `src/main` (slice `facturacionElectronica` con 46 archivos nuevos, `JwtIdentityConfiguration`, `JwtIdentityRequestFilter`, `FacturadorReciboClient`, ajustes en `JwtConfiguration`, `SedeAccessValidator`, `ProcessBajaController`/`ProcessBajaService`, `SheetService`, `ChequeraFacturacionElectronicaService`, `politicaArancelaria`, `CreateReservaVacanteUseCaseImpl` y `permisos.yaml`), 12 suites de `src/test` (10 nuevas), `docs/sql/V453__facturacion_electronica_permisos.sql` y `.github/workflows/generate-docs.yml`— más `pom.xml`, `README.md`, `docs/README.md`, `docs/hexagonal-facturacionElectronica.mmd` (nuevo), `docs/hexagonal-auth.mmd`, `docs/index.html` y `docs/script.js` en esta preparación. La ruta de `undo` de `processBaja` cambia de `GET` a `POST` ⇒ **major** (`14.3.1` → `15.0.0`).

## [14.3.1] - 2026-12-14

### Changed

- **chore(deps)**: actualización de la plataforma: Spring Boot `4.1.2` → `4.2.0` y Spring Cloud `2025.1.4` → `2026.0.0` (Consul discovery, OpenFeign y hc5 vía BOM). springdoc-openapi `3.1.1` → `3.3.0`, OpenPDF `3.0.5` → `4.0.0`, Guava `33.7.2-jre` → `33.8.0-jre` y el plugin JaCoCo `0.8.15` → `0.8.16`.
- **refactor(configuration)**: migración completa a **Jackson 3**. Los 30 archivos de `src/main` que usaban `com.fasterxml.jackson.core`/`com.fasterxml.jackson.databind` pasan a `tools.jackson.*`: `JacksonException` en lugar de `JsonProcessingException`, `ValueSerializer`/`ValueSerializerModifier`/`SerializationContext` en lugar de `JsonSerializer`/`BeanSerializerModifier`/`SerializerProvider` y `BeanDescription.Supplier` en los modificadores de serializador. Sólo quedan imports de `com.fasterxml.jackson.annotation`, que es el paquete de anotaciones que Jackson 3 conserva.
- **fix(configuration)**: los `JsonMapper` construidos a mano desactivan `DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES`, porque Jackson 3 lo trae activo por defecto y el servicio lo tenía desactivado con `spring.jackson.deserialization.fail-on-null-for-primitives: false` en `bootstrap.yml` (esa propiedad sólo alcanza al mapper auto-configurado de Boot). Aplica a `KafkaConsumerConfig` (los dos consumers), `DomicilioFacultadConsumer`, `Jsonifier`, `BajaService`, `AsientoIngresoJobMapper`, `ProcessBajaService`, `SheetService`, `ClickPagosService` y los logs con `JsonMapper` de los servicios legacy (`BuildService`, `CarreraChequeraService`, `ChequeraFacturacionElectronicaService`, `EjercicioService`, `EntregaService`, `ProveedorArticuloService`, `TipoPagoFechaService` y sus vistas).
- **fix(gestion/escrituraHistorial)**: `JacksonEscrituraValorSerializer` fija explícitamente la semántica anterior: `SerializationFeature.FAIL_ON_EMPTY_BEANS` activo (un valor sin propiedades falla en lugar de guardarse como `{}`), ISO-8601 con `DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS` desactivado (sin `JavaTimeModule`, que Jackson 3 integra), `StreamWriteFeature.WRITE_BIGDECIMAL_AS_PLAIN`/`STRICT_DUPLICATE_DETECTION` y detección de claves duplicadas por `JacksonException.getOriginalMessage()` (prefijo `Duplicate `). El JSON persistido no cambia.
- **chore(deps)**: se retiran overrides que el BOM de Boot 4.2.0 ya gestiona (`kotlin.version` 2.4.21, `lombok.version` 1.18.48, `mysql-connector-j` 26.10.0, `json-path` 3.0.0 y `commons-fileupload` 1.6.0) y la dependencia `jackson-datatype-jsr310` (Jackson 3 integra `java.time`); `jackson-module-kotlin` pasa al grupo `tools.jackson.module`.

### Tests

- test(configuration): las 9 suites tocadas migran sus `JsonMapper` a `tools.jackson` y desactivan `FAIL_ON_NULL_FOR_PRIMITIVES` igual que producción: `KafkaProducerConfigTest`, `GastosDevE2E`, `MateriasInscriptasEnsambladoTest`, `MateriasEstadoResponseRoundTripTest`, `LectivoTotalImputacionControllerTest`, `CursoHaberesMappingTest`, `PendienteInfoFacultadMapperTest`, `FeignCursadaGuaraniAdapterTest` y `DeudaChequeraDtoSerializationTest`. No se agregan suites ni casos nuevos.

### Notes

- Sin cambios de rutas, DTOs, contratos REST, configuración obligatoria, esquema ni DDL. Sin dependencias nuevas: sólo versiones y el cambio de coordenada de `jackson-module-kotlin`. Sin `@Query`, SQL escrito a mano ni `@RequestParam` nuevos.
- `docs/dependencies.mmd` refleja las versiones nuevas; Kotlin, MySQL Connector/J y json-path quedan sin versión explícita porque ahora los gestiona el BOM y el número no se puede verificar desde `pom.xml`.
- No ejecutado: pruebas realizadas previamente por el usuario. La validación de Mermaid se hizo con el `mmdc` local, sin instalar dependencias ni compilar el proyecto.

> Based on `git diff HEAD` (staged, 2026-12-14): 41 archivos, +228/−185 —30 archivos de `src/main` (+187/−151: migración a `tools.jackson` y el ajuste de `FAIL_ON_NULL_FOR_PRIMITIVES`), 9 suites de `src/test` (+31/−11), `pom.xml` (Boot `4.2.0`, Cloud `2026.0.0`, springdoc `3.3.0`, OpenPDF `4.0.0`, Guava `33.8.0-jre`, JaCoCo `0.8.16`, overrides retirados y `jackson-datatype-jsr310` fuera) y `AGENTS.md`— más `README.md`, `docs/README.md`, `docs/dependencies.mmd` y la versión de `pom.xml` en esta preparación. Todo es interno: ninguna URL, DTO, contrato, configuración obligatoria ni esquema cambia ⇒ incremento **patch** (`14.3.0` → `14.3.1`), mismo criterio que `11.2.1`.

## [14.3.0] - 2026-12-12

### Added

- **feat(cobranza/importacionPago)**: importación de la rendición de pagos en efectivo de Santander (Excel): canal `SANTANDER_EFECTIVO` (`santander-efectivo`/`santander`), parser `SantanderEfectivoFileParser` y tipo de pago 19 en `tipo_pago` (dato administrado fuera del repositorio; el canal no crea tablas).
- **feat(auth)**: **JWT de sesión real**. `JwtConfiguration` genera un par RSA de 2048 al arrancar (clave sólo en memoria) y expone `JwtEncoder` RS256 y un `JwtDecoder` local; `JwtTokenService` emite el token con `sub` (userId), `login`, `nombre`, `geograficaId`, `dependenciaId`, `facultadId`, `responsableAcademicaId` y `roles`, omitiendo los claims de alcance nulos (Nimbus rechaza valores `null`). Los permisos efectivos no viajan en el token: gateway y Guaraní los resuelven contra `permisoEfectivo`. Issuer, audience y TTL salen de `app.jwt.*` (`APP_JWT_ISSUER`, `APP_JWT_AUDIENCE`, `APP_JWT_TTL_SECONDS`; por defecto `tesoreria-core`/`tesoreria`/28800 s).
- **feat(auth)**: `GET /api/tesoreria/core/auth/jwks` publica el JWKS (sólo la clave pública) para que gateway y servicios validen el token.
- **feat(auth)**: `LoginResponse` y `AuthDtoMapper` devuelven el token emitido —se elimina el `dummy-jwt-token-replace-later`— y suman los campos aditivos `facultadId` y `guaraniResponsableAcademica`. Se agrega la dependencia `spring-security-oauth2-jose` (BOM de Spring Boot).
- **feat(configuration/security)**: defensa en profundidad para las escrituras de `guaraniUbicacion`: `GuaraniUbicacionAccessFilter` + `GuaraniUbicacionSecurityConfiguration` validan el JWT y el permiso `guarani.ubicaciones.administrar` en `POST`/`PUT`/`PATCH`/`DELETE` de `/api/tesoreria/core/guaraniUbicacion` (los `GET` del catálogo no se tocan), porque el core también es alcanzable directo por el puerto 8092.
- **feat(client/guarani)**: `GuaraniCursadaClient` propaga el `Authorization` del request de usuario y cae al header de servicio `X-Internal-Token` cuando no hay request (jobs), tomado de `app.security.internal-token` (`APP_INTERNAL_TOKEN`). Nuevo `GuaraniArancelClient` (`POST /api/tesoreria/guarani/arancel/input`) que usa siempre el token de servicio.
- **feat(chequera/arancelCalculo)**: **slice nuevo** de cálculo de arancel de grado por semestre. `POST /api/tesoreria/core/arancel/calculo` recibe `facultadId`, `tipoChequeraId` y `chequeraSerieId` (responde `404` si la chequera no existe y `400` si no es de grado o al lectivo le falta fecha de inicio) y `POST /api/tesoreria/core/arancel/calculo/lote` recibe `anioAcademico`, `responsableAcademicaId`, `ubicacionId` opcional y la lista de alumnos, acumulando por alumno el error sin cortar el lote. Ambos exigen el permiso `chequeras.arancel.calcular`.
- **feat(chequera/arancelCalculo)**: regla de cálculo por semestre sobre los datos de Guaraní: curso según la mayoría de materias cursadas por año de plan, `cursa` (cursadas que suman), `cantidad` (materias del plan del curso, deduplicadas por `materiaId`), `limite = (cantidad + 1) / 2` y tipo `COMPLETO` si `cursa >= limite`, `PARCIAL` si no y `SIN_DATOS` cuando faltan datos. Las materias `ANUAL` suman en ambos semestres, las de un semestre sólo en el suyo y `OTRO` no cuenta; la respuesta mapea `destinoCuotas` 1-2 / 3-4. La sede Guaraní se resuelve desde la geográfica de la serie y, si hay más de una, no se filtra y se informa una advertencia.
- **feat(chequera/estadoChequera)**: **habilitación manual de deudores** (paridad con el botón «Habilitar» de `frmEstChequera`). `GET` y `PUT /api/tesoreria/core/chequera/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/habilitacionDeudor` (permiso `chequeras.habilitarDeudor` y validación de sede con `SedeAccessValidator`) devuelven `existe`, `tesoreriaEstadoId`, `deudaActual`, `manual`, `fechaTope` y `observaciones`. La deuda la calcula el servidor con `CalculateDeudaUseCase.calculateDeudaExtended` (no viaja desde el cliente); el `PUT` valida observaciones y fecha tope (`400`), escribe `tesestado`/`tesestadoh` en la base de la facultad con `TesoreriaEstadoFacultadService.save` (`PUT /tesoreriaEstado/unique/...`) y responde `502` si la facultad no está disponible.
- **feat(permisos)**: catálogo `permisos.yaml` con `chequeras.habilitarDeudor`, `chequeras.arancel.calcular` y el módulo nuevo `guarani`: `guarani.pendientes.consultar`, `guarani.pendientes.crear`, `guarani.datos_personales.consultar`, `guarani.beneficios.consultar`, `guarani.ubicaciones.administrar`, `guarani.catalogos.consultar`, `guarani.matriculados.consultar`, `guarani.cursadas.consultar` y `guarani.alcance.global`.
- **feat(roles)**: semilla `roles.yaml` con `ADMIN_GUARANI` (`guarani.*`), `OPERADOR_GUARANI`, `OPERADOR_PREUNIVERSITARIO` y `CONSULTA_GUARANI`; `OPERADOR_CHEQUERAS` y `OPERADOR_SEDE` reciben `guarani.cursadas.consultar` porque consumen `/cursada` vía core.
- **DDL**: `docs/sql/V452__guarani_permisos_roles.sql` es el camino offline idempotente para una base restaurada: siembra las claves `guarani.*`, crea los cuatro roles y reconcilia `rol_permiso` (incluido `ADMIN_TESORERIA`).

### Changed

- **feat(auth)**: `GET /api/tesoreria/core/auth/me/{userId}` deja de ser abierto: exige `Authorization: Bearer` con `sub` igual al `userId` (`401` sin token o token inválido, `403` si el token es de otro usuario) y no renueva sesión (`token = null` en la respuesta). El login y `change-password` son los emisores del token.
- **feat(auditoria)**: `AuditRequestFilter` resuelve el actor desde el JWT (`sub` numérico y claim `login`) y sólo cae a los headers `X-User-Id`/`X-Login` cuando no hay token válido, de modo que la auditoría deja de depender de un header falsificable en las peticiones autenticadas.
- **fix(personas/deudaExamen)**: se retira el parche temporal que, con `tesestado.manual == 1`, autorizaba a rendir sin mirar deuda ni fecha. La habilitación manual ahora exige `tesoreriaEstadoId > 0`, `manual == 1`, `fechaTope` no nula y `fechaTope >= fechaExamen` por día calendario (misma semántica del legacy `tes_fecha >= fechaExamen`), y tolera `manual`/`fechaTope` nulos sin `NullPointerException`.

### Tests

- test(auth): `AuthControllerTest` cubre `/me` sin token (`401`) y con token de otro usuario (`403`); `AuthDtoMapperTest` mockea `JwtTokenService`, valida el token emitido y la sede de fallback con `geograficaId` nulo; `UsuarioFieldCompletenessTest` sigue el constructor nuevo del mapper.
- test(chequera/arancelCalculo): suites nuevas `CalcularArancelUseCaseImplTest` (6 materias con 3 cursadas → completo, 2 → parcial, 7 con 4 → completo, anuales en ambos semestres, cursos distintos por semestre, sin datos y período `OTRO`) y `ArancelCalculoControllerTest`.
- test(chequera/estadoChequera): suites nuevas `FindHabilitacionDeudorUseCaseImplTest` y `SaveHabilitacionDeudorUseCaseImplTest`; `EstadoChequeraControllerTest` cubre los endpoints nuevos.
- test(extern/facultad/tesoreriaEstado): `TesoreriaEstadoFacultadConsumerTest` cubre el `PUT` del estado y la traducción del error de la facultad.
- test(personas/deudaExamen): `GetDeudaExamenUseCaseImplTest` (nuevo) cubre la fecha tope inclusiva y los nulos.
- test(auditoria): `AuditRequestFilterConsultaTest` se adapta al `JwtDecoder` inyectado.

### Notes

- Sin `@Query` nuevos, sin SQL escrito a mano y sin `@RequestParam` nuevos: path variables, `@RequestBody` y el header `Authorization`. Los roles y permisos se sincronizan desde `permisos.yaml`/`roles.yaml` con `PermisoManifestSyncRunner` y `RolesManifestSyncRunner`; el script `V452` es el equivalente offline.
- El par RSA se genera en memoria en cada arranque (el código lo señala como pendiente de persistir/rotar por entorno); el contrato público (JWKS + RS256) no cambia si se reemplaza.
- La entrada `14.3.0` ya existía por el commit de Santander (`6f8c157a`, 2026-12-11); esta preparación la completa con el trabajo del worktree y fija la fecha de release (2026-12-12).
- No ejecutado: pruebas realizadas previamente por el usuario.

> Based on `git diff HEAD` (staged, 2026-12-12): 64 archivos, +2597/−43 —`src/main` (JWT de auth, filtro de Guaraní, slice `arancelCalculo`, habilitación de deudor, clientes Feign, `bootstrap.yml`, `permisos.yaml`, `roles.yaml` y el `PUT` del estado de tesorería), 11 suites bajo `src/test` (5 nuevas) y `docs/hexagonal-estadoChequera.mmd`— más `docs/sql/V452__guarani_permisos_roles.sql`, `pom.xml` (dependencia y 14.3.0) y, en esta preparación, `README.md`, `docs/README.md`, `docs/hexagonal-auth.mmd` (JWT), `docs/hexagonal-arancelCalculo.mmd` (nuevo), `docs/index.html` y `docs/script.js`. Se suman los 4 archivos del commit `6f8c157a` (Santander efectivo). Endpoints y campos aditivos; `/me` pasa a exigir el token que el propio login ya devuelve ⇒ **minor** (`14.2.0` → `14.3.0`).

## [14.2.0] - 2026-12-11

### Added

- **feat(chequera/emision)**: **previsualización y referencia manual de "Aplicar P.A."** sobre el borrador. `POST /api/tesoreria/core/emision/chequera/borradores/{borradorId}/politica/preview/{productoId}/{alternativaId}/{cuotaId}` (permiso `chequeras.emision.individual`) devuelve `PoliticaPreviewResponse` con `requiereSeleccionReferencia`, `puedeElegirReferencia`, `motivo`, `referenciaActual` y `tiposReferencia[]` sin modificar el borrador. `POST .../politica/{productoId}/{alternativaId}/{cuotaId}/referencia/{tipoChequeraReferenciaId}` aplica la P.A. usando el tipo de chequera de referencia elegido y exige la clave nueva `chequeras.emision.politica.referencia_tipo`.
- **feat(chequera/emision)**: `CuotaReferenciaService` como punto único de resolución de la cuota de referencia, compartido por la P.A. del borrador y la P.A. automática. Carga las cuotas reales de la misma serie y, como fallback, el diseño (`lectivo_cuota`) del lectivo corriente de la misma alternativa; los tipos candidatos salen de la vista legacy `vw_tipochequera_lectivo_sede` filtrada por facultad/sede y se devuelven con `valor` y `disponible`. Cachea la carga por facultad/tipo/alternativa/serie/lectivo/tipo de diseño y los porcentajes de arancel; `invalidar()` limpia ambas cachés (lo invoca la corrida masiva).
- **feat(chequera/emision)**: `ReferenciaCuotaResolver` (dominio puro) define el orden de búsqueda: cuota real de la misma serie y producto, cuota real de Arancel al 50 % cuando se aplica a Matrícula, diseño del lectivo corriente con el mismo producto y, por último, diseño de Arancel al 50 % para Matrícula. Descarta la cuota seleccionada, las vencidas y los valores no positivos, y devuelve `SIN_REFERENCIA` cuando no hay candidata.
- **Aditivo**: modelos `ReferenciaCuota`, `ReferenciaCuotaReal`, `ReferenciaCuotaDiseno`, `SeleccionReferencia`, `TipoReferenciaCandidato` y `PoliticaPreview`; DTOs `PoliticaPreviewResponse`, `ReferenciaCuotaResponse` y `TipoReferenciaResponse` mapeados en `EmisionDtoMapper`. `EmisionChequeraUseCase`/`EmisionChequeraFacade` suman `previewPoliticaArancelaria(...)` y la sobrecarga `aplicarPoliticaArancelaria(..., tipoChequeraReferenciaId, usuarioId)` sin modificar la firma existente.

### Changed

- **feat(chequera/politicaArancelaria)**: la P.A. automática deja de resolver la referencia con su propio servicio y con el fallback legacy a "cualquier producto de la misma serie": `PoliticaArancelariaCalculoService.calcular(cuota, serie, contexto)` ahora delega en `CuotaReferenciaService`, con la misma regla de producto y la regla Matrícula → Arancel 50 %. `PoliticaArancelariaReferenciaService` y `PoliticaArancelariaElegibilidad.esActual` se eliminan; el resto del cálculo (`importe3 = max(saneado, referencia)`) no cambia.
- **feat(chequera/emision)**: `PoliticaArancelariaBorradorService` deja de usar las cuotas del borrador como fuente de referencia (antes saneaba la cuota de referencia elegida y usaba la primera cuota actual de cualquier producto); sólo sanea la cuota seleccionada, aplica el piso de la referencia resuelta y valida el orden de importes.

### Fixed

- **fix(chequera/emision)**: la referencia de la P.A. ya no se toma de otra chequera del alumno ni de un producto distinto del que se está aplicando (salvo la regla Matrícula → Arancel 50 %), evitando que una cuota de otro producto fije un piso incorrecto en `importe3`.

### Tests

- test(chequera/emision): suites nuevas `CuotaReferenciaServiceTest` (cuota real de la misma serie, fallback al diseño, caché e invalidación, tipo manual, candidatos por facultad/sede) y `ReferenciaCuotaResolverTest` (misma serie y producto, Matrícula/Arancel 50 %, exclusión de la cuota seleccionada y de las vencidas, descarte de valores cero, diseño con arancel tipo de la cuota).
- test(chequera/emision): `BorradorEmisionServiceTest` suma `aplicaPoliticaConTipoDeReferenciaElegido` y `previewPoliticaDevuelveCandidatosSiNoHayReferenciaYPermiso`; `PoliticaArancelariaBorradorServiceTest`, `PoliticaArancelariaCalculoServiceTest`, `PoliticaArancelariaPersonaServiceTest` y `PoliticaArancelariaElegibilidadTest` se adaptan a la referencia resuelta por `CuotaReferenciaService` y al retiro del fallback legacy.

### Notes

- Sin DDL: se leen `chequera_cuota`, `chequera_serie`, `lectivo_cuota` y la vista existente `vw_tipochequera_lectivo_sede`. La clave `chequeras.emision.politica.referencia_tipo` se sincroniza desde `permisos.yaml` con `PermisoManifestSyncRunner`. Sin `@Query`, sin SQL escrito a mano y sin `@RequestParam` nuevos (path variables y header `X-User-Id`); las rutas existentes no cambian.
- No ejecutado: pruebas realizadas previamente por el usuario.

> Based on `git diff HEAD` (staged, 2026-12-11): 34 archivos, +1454/−482 —25 archivos de `src/main` (11 nuevos: `CuotaReferenciaService`, `ReferenciaCuotaResolver` y los modelos/DTOs de referencia y preview; 1 baja: `PoliticaArancelariaReferenciaService`; y los ajustes en servicios de emisión y P.A., puerto, controller, mapper, `ReglasEmision`, `EmisionExceptionHandler` y `permisos.yaml`), 7 suites bajo `src/test` (2 nuevas) y los `.mmd` de `emisionChequera` y `politicaArancelaria`— más `pom.xml` (14.2.0), `README.md` y `docs/README.md` en esta preparación. La P.A. gana preview y elección de tipo de referencia detrás de una clave nueva y las rutas existentes se mantienen ⇒ **minor** (`14.1.0` → `14.2.0`).

## [14.1.0] - 2026-12-11

### Added

- **feat(chequera/emision)**: permiso `chequeras.emision.editarImportes` (clave nueva en `src/main/resources/permisos.yaml`, módulo `chequeras`) para **editar importes y vencimientos de cuotas bloqueadas por origen manual** desde el borrador de emisión. `PUT /api/tesoreria/core/emision/chequera/borradores/{borradorId}` lee el header opcional `X-User-Id`, resuelve las claves efectivas con `GetPermisosEfectivosUseCase` y pasa el flag a `BorradorFactory.aplicarEdiciones(actuales, editadas, puedeEditarBloqueadas)`.
- **Regla del override**: el permiso destraba únicamente el candado manual (`BorradorCuota.getBloqueado()` con `!protegida()`). Las cuotas **pagadas, de baja o compensadas** siguen siendo inmutables y responden `EmisionException` con `CUOTA_INMUTABLE`. Sin `X-User-Id` (sin identidad) el candado no se destraba, y sin la clave se mantiene el rechazo con el mensaje de cuota inmutable.
- **Aditivo**: `ContextoEmisionResponse.Permisos` expone `puedeEditarImportes` (y `PermisosEmision` suma el mismo campo, copiado por `EmisionDtoMapper`) para que el frontend habilite la edición. `EmisionChequeraUseCase`/`EmisionChequeraFacade` suman la sobrecarga `actualizarBorrador(borradorId, data, usuarioId)`; la versión de dos argumentos se conserva y delega en la nueva.

### Tests

- test(chequera/emision): `BorradorEmisionServiceTest` suma 3 casos (con la clave pasa `true`, sin la clave pasa `false` y sin usuario pasa `false` sin consultar `GetPermisosEfectivosUseCase`).
- test(chequera/emision): `BorradorFactoryTest` suma 3 casos (con permiso edita una cuota bloqueada por manual de origen y conserva `manual`/`bloqueado`; sin permiso la rechaza; el permiso **no** habilita una cuota protegida) y adapta las llamadas existentes a `aplicarEdiciones(..., false)`.

### Notes

- Sin DDL: la clave se sincroniza desde `permisos.yaml` con `PermisoManifestSyncRunner` y los roles semilla con comodín `chequeras.*` la reciben automáticamente. Sin `@Query`, sin SQL escrito a mano y sin `@RequestParam` nuevos (la identidad llega por el header `X-User-Id`). Las rutas no cambian y el campo nuevo del contexto es aditivo.
- No ejecutado: pruebas realizadas previamente por el usuario.

> Based on `git diff HEAD` (staged, 2026-12-11): 11 archivos, +161/−14 —9 bajo `src/main` (`BorradorEmisionService`, `BorradorFactory`, `EmisionChequeraFacade`, `PermisosEmision`, `EmisionChequeraUseCase`, `EmisionChequeraController`, `ContextoEmisionResponse`, `EmisionDtoMapper` y `permisos.yaml`) y 2 suites bajo `src/test` (`BorradorEmisionServiceTest`, `BorradorFactoryTest`) — más `pom.xml`, `README.md`, `docs/README.md` y `docs/hexagonal-emisionChequera.mmd` en esta preparación. La edición de cuotas bloqueadas queda detrás de una clave nueva y explícita, sin cambiar el comportamiento por defecto ⇒ **minor** (`14.0.1` → `14.1.0`).

## [14.0.1] - 2026-12-10

### Fixed
- `POST /processBaja/make`: `egresado` nulo se normaliza a `0` antes de guardar la baja (evita 500 por `Column 'egresado' cannot be null`).
- **fix(chequera/emision)**: la emisión de una **serie nueva** inserta los padres antes de los hijos (`chequera_serie` → `chequera_total` → `chequera_alternativa` → `chequera_cuota`) y hace `flush` de totales y alternativas antes de guardar las cuotas. El mapeo no declara las asociaciones, así que Hibernate no podía ordenar los `INSERT` por su cuenta y el alta fallaba con la FK de `chequera_cuota` (`chequera_cuota_ibfk_3`).
- **fix(chequera/emision)**: `crearSerie` deja de persistir `null` en columnas `NOT NULL`: `cursoId` se normaliza a `0` cuando no hay curso y `observaciones` se guarda como cadena vacía (`chs_cur_id` / `chs_observ`).
- **fix(chequera/emision)**: `regenerarAlternativas` sincroniza **todas las alternativas del diseño** (`lectivoAlternativaService.findAllByFacultadLectivoTipo`, sin filtrar por la elegida) y las indexa por `producto.alternativa`; antes sólo se procesaba la alternativa del borrador y la clave era únicamente `productoId`, de modo que las cuotas de las demás alternativas quedaban sin su fila padre. La alternativa elegida sigue siendo la que se persiste en la serie.
- **fix(chequera/emision)**: `JpaNumeradorChequeraAdapter` registra la reserva en `chequera_serie_control` con `0` en `csc_fac_id_nueva`, `csc_tch_id_nueva` y `csc_chs_id_nueva` (columnas `NOT NULL DEFAULT 0`); pasar `null` hacía fallar toda emisión con el error 1048 y se mostraba como `CONFLICTO_NUMERACION`. La reserva corre en una transacción propia (`PROPAGATION_REQUIRES_NEW`) porque una violación de constraint deja la transacción del llamador en rollback-only, y se reintenta hasta 5 veces con el siguiente número cuando la unique indica que otro circuito tomó el candidato; al agotar los intentos responde `CONFLICTO_NUMERACION` con el último candidato. Cualquier otra `DataIntegrityViolationException` ya no se disfraza de conflicto de numeración: se propaga como error real.

### Tests

- test(chequera/emision): `EmisionChequeraServiceTest` suma `emiteUnaChequeraNuevaConObservacionesVaciaYCursoCero` e `insertaTotalesYAlternativasAntesDeLasCuotasEnUnaSerieNueva` (verifica el orden con `InOrder`).
- test(chequera/emision): suite nueva `JpaNumeradorChequeraAdapterTest` (5 casos: reserva con `0` en `csc_*_nueva`, salto de números ya usados en serie o control, reintento ante `DuplicateKeyException`, conflicto con el último candidato al agotar los intentos y propagación de errores de integridad que no son de numeración).

### Notes

- Sin cambios de rutas, contratos ni DDL: restaura el alta de chequeras nuevas y el comportamiento del numerador del legacy. **SemVer: patch** (`14.0.0` → `14.0.1`); la versión agrupa el fix de baja de egresado ya documentado y los fixes de emisión del worktree.
- No ejecutado: pruebas realizadas previamente por el usuario.

> Based on `git diff HEAD` (staged, 2026-12-10): 4 archivos, +376/−26 —`EmisionChequeraService` y `JpaNumeradorChequeraAdapter` en `src/main`, `EmisionChequeraServiceTest` ampliado y `JpaNumeradorChequeraAdapterTest` nuevo en `src/test`— más `pom.xml`, `README.md`, `docs/README.md` y `docs/hexagonal-emisionChequera.mmd` en esta preparación. La emisión deja de romper el alta de series nuevas y el numerador deja de disfrazar errores de integridad ⇒ **patch**.

## [14.0.0] - 2026-12-10

### Changed

- **BREAKING feat(chequera/emision)**: `POST /api/tesoreria/core/emision/chequera/borradores/{borradorId}/emitir` **exige la confirmación explícita de la alternativa de pago**. `EmitirBorradorRequest` suma `alternativaConfirmada` (Boolean), `SolicitudEmision` guarda el mismo dato y `EmisionChequeraService` rechaza la emisión con `422 ALTERNATIVA_NO_CONFIRMADA` cuando no llega en `true`. La alternativa deja de poder quedar implícita: un cliente que no envíe el flag ya no puede emitir. `CompletarChequerasIncompletasService` y `GeneracionBorradoresService` lo fijan en `true` porque emiten sobre la alternativa ya guardada en cada serie. `ReglasEmision` incorpora la constante `ALTERNATIVA_NO_CONFIRMADA`.
- **feat(chequera/emision)**: después de crear o actualizar la serie, `EmisionChequeraService` verifica que `chequera_serie.alternativa_id` haya quedado igual a la alternativa del borrador; si no coincide aborta con `SIN_ALTERNATIVA` en lugar de emitir un comprobante que muestre otra alternativa. `crearSerie` y `actualizarSerie` ya persistían `alternativaId` desde el borrador.
- **feat(chequera/emision)**: `ObtenerBorradorImpresionUseCaseImpl` imprime **sólo las cuotas de la alternativa seleccionada** (`cuota.alternativaId == borrador.alternativaId`); antes el cuerpo del PDF listaba las cuotas de todas las alternativas y podía contradecir el encabezado y el importe a pagar. `BorradorChequera.totalBorrador()` suma sólo la alternativa del borrador y se agrega la sobrecarga `totalBorrador(Integer alternativaId)`; con `alternativaId` nulo se conserva el total histórico de todas las cuotas.
- **feat(chequera/envio)**: `MailChequeraService.sendChequera` persiste en `chequera_serie` la alternativa recibida cuando difiere de la guardada, antes de publicar `send-chequera`; el comprobante (PDF/email) lee `serie.alternativaId`, así que ya no puede mostrar una alternativa distinta de la que se cobra.
- **feat(chequera/envio/auditoria)**: `AuditoriaEvento` y `AuditoriaEventoResponse` suman `becaPorcentaje`, `becaResolucion` y `becaFecha` para los eventos `IMPRESION`; `JpaAuditoriaEnvioReaderAdapter` los toma de `ChequeraImpresionCabecera` (campos que el modelo Kotlin ya tenía) y `AuditoriaEnvioDtoMapper` los expone. Campos aditivos dentro de los eventos `IMPRESION`; no se quita ni renombra ningún campo existente.

### Fixed

- **fix(chequera/emision)**: la beca del borrador distingue **"no informado" (`null`) de "cero explícito" (`0`)**. Con `null` se hereda la beca de la serie; con `0` se limpia la beca completa —porcentaje, resolución, fecha y usuario—, tanto al crear/reconstruir el borrador (`BorradorEmisionService`) como al actualizarlo. Antes el `0` se trataba como "no informado" y heredaba la beca de la serie, y al actualizar sólo se pisaba el porcentaje, dejando resolución y fecha de una beca ya quitada. Revierte el criterio documentado en 13.7.0.
- **fix(chequera/estadoChequera)**: `GetEstadoChequeraUseCaseImpl` deja de leer `chequera_total` para los subtotales. `total`, `pagado` y `deuda` de cada producto se calculan con las cuotas de la **alternativa pedida** (`importe1` y el primer pago de cada cuota). `chequera_total` es global por producto y no distingue alternativas: con una alternativa en `$0` (preuniversitario/beca) el estado mostraba el total y el pagado de la otra alternativa. Se retira la dependencia de `ChequeraTotalService` del caso de uso; el endpoint y los nombres de los campos JSON no cambian.

### Tests

- test(chequera/emision): `BorradorEmisionServiceTest` (18) reemplaza el caso de herencia del `0` por `trataElCeroExplicitoComoSinBecaYNoHeredaLaSerie` y suma `actualizarConCeroLimpiaLaBecaCompleta`; `EmisionChequeraServiceTest` (13) suma `persisteLaAlternativaElegidaEnLaSerieAntesDeEmitir` y `rechazaLaEmisionSiElOperadorNoConfirmaLaAlternativa`, y el resto de sus casos envía `alternativaConfirmada(true)`.
- test(chequera/emision): suites nuevas `ObtenerBorradorImpresionUseCaseImplTest` (`imprimeSoloLaAlternativaElegidaYSuTotal`) y `BorradorChequeraTest` (`totalBorradorSumaSoloLaAlternativaElegida`).
- test(chequera/envio/auditoria): `JpaAuditoriaEnvioReaderAdapterTest` suma `exponeLosDatosDeLaBecaDeLaCopiaImpresa`.
- test(chequera/estadoChequera): `GetEstadoChequeraUseCaseImplTest` (17) reemplaza las expectativas de `chequera_total` por la suma de cuotas y suma `unaAlternativaEnCeroNoHeredaElTotalDeLaOtraAlternativa`.

### Notes

- Sin dependencias nuevas, sin DDL, sin `@Query`, sin SQL escrito a mano y sin `@RequestParam` nuevos. No se eliminan ni renombran rutas, campos ni códigos de error existentes; los tres campos de beca de la auditoría y el flag de emisión son aditivos.
- **SemVer: major** (`13.13.0` → `14.0.0`): la emisión individual ahora requiere un flag que antes no existía, de modo que un cliente actual que omita `alternativaConfirmada` recibe `422` en una llamada que antes emitía. Es el mismo criterio aplicado en `7.0.0` cuando `POST /rechazar` pasó a exigir cuerpo. Además, los importes de `/chequera/estado/...` cambian de semántica para `report-service` (ahora reflejan la alternativa pedida). Los consumidores deben agregar `alternativaConfirmada: true` al emitir y revisar los totales que muestran.
- Verificación sin compilación, tests, builds ni linters por indicación del usuario: **No ejecutado: pruebas realizadas previamente por el usuario**. Los diagramas modificados se validaron por inspección (mismas reglas de sintaxis del resto de `docs/`).

> Based on `git diff HEAD` (staged, 2026-12-10): 22 archivos, +404/−77 antes de esta documentación —16 bajo `src/main` (`BorradorEmisionService`, `CompletarChequerasIncompletasService`, `EmisionChequeraService`, `GeneracionBorradoresService`, `ObtenerBorradorImpresionUseCaseImpl`, `BorradorChequera`, `SolicitudEmision`, `ReglasEmision`, `EmisionChequeraController`, `EmitirBorradorRequest`, `AuditoriaEvento`, `JpaAuditoriaEnvioReaderAdapter`, `AuditoriaEventoResponse`, `AuditoriaEnvioDtoMapper`, `GetEstadoChequeraUseCaseImpl` y `MailChequeraService`) y 6 suites (2 nuevas) bajo `src/test`— más `pom.xml` (14.0.0), `README.md`, `docs/README.md` y los `.mmd` de `emisionChequera`, `estadoChequera` y `chequeraEnvio` en esta preparación. La emisión pasa a exigir confirmación de alternativa y el estado recalcula los totales por alternativa ⇒ **major**.

## [13.13.0] - 2026-12-09

### Added

- **feat(consultas)**: **consolidado de emisión de chequeras** por período y plazo en el slice `consultas`, sólo ruta larga: `GET /api/tesoreria/core/consultas/chequeras/consolidado/{anho}/{mes}/{plazo}` (`ConsolidadoEmisionController`) devuelve las filas ya agrupadas y ordenadas por facultad, lectivo, tipo de chequera y sede. Cada fila (`ConsolidadoEmisionChequera`) trae los ids y nombres de las cuatro dimensiones más `emitidas`, `totalEmitido`, `cobradas` y `totalCobrado`. Lo consume `tesoreria-report` para el XLSX y el PDF del reporte.
- **Fuente de datos**: vista legacy `vw_cuotasActivas` leída como entidad de sólo lectura (`CuotaActiva` con `@Immutable`, `@IdClass` `CuotaActivaPk` sobre la clave de `chequera_cuota`: facultad, tipo, serie, producto, alternativa y cuota) a través de la derivada `CuotaActivaRepository.findAllByMesAndAnho(mes, anho)`. No agrega DDL: la vista ya existe en la base.
- **Regla del consolidado** (`ConsolidadoEmisionUseCaseImpl`): cada cuota activa del período suma a `emitidas` y `totalEmitido` (`importe1`); se cuenta como **cobrada** sólo si tiene `fechaPago` y la diferencia en días de calendario entre `vencimiento1` y `fechaPago` es menor o igual al `plazo` recibido, sumando `importePago` a `totalCobrado`. Una cuota impaga nunca cuenta como cobrada, un importe nulo no suma y un `plazo` nulo se trata como `0`. Los nombres se resuelven en bloque con `FacultadService`, `LectivoService`, `TipoChequeraService` y `GeograficaService` (vacío cuando el id no existe), sin consultas por fila.
- **Permisos**: clave `chequeras.consultas.consolidado` en `permisos.yaml` para la pantalla y el endpoint público de `report-service`; el endpoint interno de core **no** lleva `@RequierePermiso` porque el servicio de reportes no envía identidad de usuario (lo documenta el propio controller).

### Fixed

- **fix(chequera/emision)**: al retomar/reconstruir un borrador abierto (por ejemplo «Completar (diseño)»), `BorradorEmisionService` **conserva el `chequeraCuotaId`** de las cuotas reconstruidas emparejándolas con las originales por su clave funcional (`producto.alternativa.cuota`). Antes las cuotas impagas se recreaban con `chequeraCuotaId = null` y la emisión intentaba insertarlas de nuevo, chocando con la unique `ChC_Fac_ID` de `chequera_cuota` y devolviendo un `500` por `Duplicate entry`.
- **fix(chequera/emision)**: como red de seguridad, `EmisionChequeraService` **resuelve la cuota real existente** cuando el borrador perdió el vínculo: si el borrador no es nuevo y al menos una cuota llega sin `chequeraCuotaId`, indexa las cuotas de la serie (`chequeraCuotaService.findAllByChequera`) por la misma clave y emite con ese id, de modo que la emisión **actualiza** en lugar de insertar. Si la cuota no existe, el comportamiento previo no cambia (insert).

### Tests

- test(consultas): `ConsolidadoEmisionUseCaseImplTest` (2: agrupación con cobradas dentro/fuera del plazo e importes, y período sin cuotas que devuelve lista vacía).
- test(chequera/emision): `BorradorEmisionServiceTest` (17, incluye `retomarUnBorradorAbiertoConservaElChequeraCuotaIdDeLasCuotasReconstruidas`) y `EmisionChequeraServiceTest` (11, incluye `resuelveElChequeraCuotaIdExistenteCuandoElBorradorLoPerdio`).

### Notes

- Sin dependencias nuevas, sin `@Query` nuevos, sin SQL escrito a mano y sin `@RequestParam`: el endpoint nuevo usa sólo path variables. No hay cambios de contrato sobre rutas o DTOs existentes; el único cambio de comportamiento (la emisión actualiza la cuota existente en vez de intentar insertarla) corrige un error y no altera la respuesta de los endpoints.
- La vista `vw_cuotasActivas` es de sólo lectura y ya existía en la base: el repositorio nuevo no modifica el esquema.
- SemVer: **minor** (`13.12.1` → `13.13.0`). Se agrega una ruta y un modelo de respuesta aditivos más una clave de permiso; las dos correcciones de emisión son compatibles y no cambian contratos.
- Verificación sin compilación, tests, builds ni linters por indicación del usuario: **No ejecutado: pruebas realizadas previamente por el usuario**. El diagrama modificado se validó por inspección (mismas reglas de sintaxis del resto de `docs/`) y no se ejecutó el pipeline de CI.

> Based on `git diff HEAD` (staged, 2026-12-09): 13 archivos, +617/−1 antes de esta documentación —endpoint `ConsolidadoEmisionController` con su puerto, modelo y caso de uso, entidad/vista `CuotaActiva` con su PK y repositorio derivado, clave `chequeras.consultas.consolidado`, preservación del `chequeraCuotaId` en `BorradorEmisionService` y resolución de la cuota existente en `EmisionChequeraService`, con tres suites de prueba— más `pom.xml` (13.13.0), `README.md`, `docs/README.md` y `docs/hexagonal-consultas.mmd` en esta preparación. Ruta y modelo aditivos + correcciones compatibles ⇒ **minor**.

## [13.12.1] - 2026-12-08

### Fixed

- **fix(mercadoPagoContext)**: el **barrido de preferencias pendientes** sólo corta por errores consecutivos ante fallas **transitorias** de Mercado Pago. `PreferenciasPendientesSweepService` reemplaza el conjunto `ESTADOS_ERROR` (`ERROR` + `PREFERENCIA_NO_ENCONTRADA`) por `ERROR_TRANSITORIO` (`ERROR`): una `PREFERENCIA_NO_ENCONTRADA` (Mercado Pago respondió sin preferencia; falla determinista de ese link) sigue sumando al contador `errores` del resumen, pero ya no incrementa `erroresConsecutivos` ni dispara el corte `ERRORES`, y la corrida continúa con el resto de la cola. Los `ERROR` (excepción, timeout, persistencia no confirmada) mantienen el corte por `max-errores-consecutivos`.
- **fix(mercadoPagoContext)**: `ConsistenciaCuotaContextoPolicy.destinoVigente` exige **importe positivo** (`signum() > 0`). Un destino con importe `0` o negativo ya no se publica: la verificación de consistencia responde `SIN_VENCIMIENTO_VIGENTE` y no llama a Mercado Pago ni actualiza el contexto.

### Tests

- test(mercadoPagoContext): `PreferenciasPendientesSweepServiceTest` suma `unaPreferenciaNoEncontradaNoCortaLaCorrida` (9 en total), `VerificarConsistenciaCuotaUseCaseImplTest` suma `destinoConImporteCeroNoSePublica` (16 en total) y `ConsistenciaCuotaContextoPolicyTest` amplía el caso de destino vigente con importe `0` y negativo (7 casos).

### Notes

- Sin cambios de rutas, contratos, configuración, DDL, permisos ni dependencias. El contador `errores` de `ResumenSweepPreferencias` conserva su significado (incluye `PREFERENCIA_NO_ENCONTRADA`); lo que cambia es el criterio de corte de la corrida. El `.mmd` del módulo no cambia: las firmas y los componentes son los mismos y la corrección es interna.
- SemVer: **patch** (`13.12.0` → `13.12.1`). Correcciones de comportamiento internas y compatibles, sin rutas, campos ni configuración nuevos ni eliminados.
- Verificación sin compilación, tests, builds ni linters por indicación del usuario: **No ejecutado: pruebas realizadas previamente por el usuario**.

> Based on `git diff HEAD` (staged, 2026-12-08): 5 archivos, +45/−11 antes de esta documentación —corte por errores consecutivos limitado a `ERROR` transitorio en `PreferenciasPendientesSweepService` y exigencia de importe positivo en `ConsistenciaCuotaContextoPolicy`, con un caso nuevo en el test del barrido, otro en el del caso de uso y dos aserciones en el de la regla— más `pom.xml` (13.12.1), `README.md` y `docs/README.md` en esta preparación. Todo es interno y compatible ⇒ **patch**.

## [13.12.0] - 2026-12-08

### Added

- **feat(mercadoPagoContext)**: **verificación de consistencia entre la cuota y su contexto de Mercado Pago**, en `/api/tesoreria/core/mercadoPagoContext` (sólo ruta larga):
  - `POST /consistencia/cuota/{chequeraCuotaId}` con body opcional `{dryRun}` compara el par `(fecha_vencimiento, importe)` persistido en el contexto activo con el que corresponde publicar según `VencimientoMercadoPagoResolver`. Si difiere y existe preferencia emitida, la actualiza conservando el mismo `init_point`; si no hay preferencia, deja el contexto con el par vigente y `changed = 1` para que lo tome el barrido. Nunca crea una preferencia ni un contexto (`crearSiFalta = false`). Responde `404` si la cuota no existe.
  - `POST /preferencias/pendientes/run` con body opcional `{dryRun}` dispara a demanda la misma corrida del barrido diario; `GET /preferencias/pendientes` devuelve la cantidad de contextos en la cola.
  - Nuevo puerto `VerificarConsistenciaCuotaUseCase` (sobrecarga `verificar(chequeraCuotaId, dryRun, crearSiFalta)`), modelos `ConsistenciaContexto` y `EstadoConsistencia` (`CONSISTENTE`, `INCONSISTENTE`, `ACTUALIZADO`, `CREADO`, `SIN_CONTEXTO`, `SIN_PREFERENCIA`, `SIN_VENCIMIENTO_VIGENTE`, `CUOTA_NO_APLICA`, `CUOTA_NO_ENCONTRADA`, `PREFERENCIA_NO_ENCONTRADA`, `ERROR`), `ResumenSweepPreferencias`, sus DTO/mappers y la regla pura `ConsistenciaCuotaContextoPolicy`: compara la fecha por instante, el importe por `compareTo`, considera inconsistente un `changed = 1` y no publica un destino con vencimiento pasado.
- **feat(mercadoPagoContext)**: **barrido diario de preferencias pendientes**. `PreferenciasPendientesSweepService` consume la cola `changed = 1` con paginación keyset, un semáforo por instancia, `throttle` entre cuotas, máximo por corrida, presupuesto de tiempo y corte por errores consecutivos; es idempotente (lo exitoso queda `changed = 0`, lo fallido permanece para la próxima corrida). `PreferenciasPendientesScheduler` lo despacha a un executor dedicado con cron a las 05:00 (`America/Argentina/Buenos_Aires`); no se registra con `app.testing=true` y está apagado por defecto (`tesoreria.mercadopago.preferencias.enabled=false`).
- **feat(chequera/politicaArancelaria)**: el endpoint manual `POST /api/tesoreria/core/politicaArancelaria/persona/{personaId}` ahora verifica y actualiza las preferencias de Mercado Pago de las cuotas que la P.A. modificó, **después del commit**. El nuevo `PoliticaArancelariaPersonaCompletaService` (no transaccional) ejecuta la P.A., recorre las cuotas con estado `OK` y, con un presupuesto configurable (`tesoreria.politica-arancelaria.persona.preferencias-timeout-ms`, 120 000 ms por defecto), devuelve el conteo y el detalle por preferencia. Un fallo de una preferencia no revierte la P.A.; las cuotas no procesadas por tiempo se informan como omitidas. Un `dryRun` no llama a Mercado Pago.
- **feat(chequera/politicaArancelaria)**: la aplicación de la P.A. (manual y masiva) marca con `changed = 1` los contextos activos de las cuotas corregidas y, si la cuota no tenía contexto, crea uno pendiente con el par nuevo; es la red de reintento del barrido cuando la actualización de la preferencia falla. El `dryRun` no marca contextos.
- **Configuración**: bloque `tesoreria.mercadopago.preferencias.*` (`enabled`, `cron`, `zone`, `page-size`, `throttle-ms`, `max-por-corrida`, `timeout-ms`, `max-errores-consecutivos`) y `tesoreria.politica-arancelaria.persona.preferencias-timeout-ms` en `bootstrap.yml`, cada uno con su env var (`TESORERIA_PREFERENCIAS_SWEEP_*`, `TESORERIA_POLITICA_ARANCELARIA_PERSONA_PREFERENCIAS_TIMEOUT_MS`).

### Changed

- `PoliticaArancelariaPersonaResponse` suma campos aditivos: `preferenciasVerificadas`, `preferenciasActualizadas`, `preferenciasConsistentes`, `preferenciasOmitidas`, `preferenciasError` y `preferencias[]` (nuevo `PoliticaArancelariaPreferenciaResponse` con cuota, estado, `preferenceId`, `initPoint`, importes y vencimientos antes/después y error).
- `PoliticaArancelariaMasivaController` delega el endpoint por persona en `PoliticaArancelariaPersonaCompletaService`; los endpoints de la corrida masiva conservan su contrato. `PoliticaArancelariaPersonaService` incorpora `MercadoPagoContextRepository` para marcar la cola.
- `MercadoPagoContextRepository` suma `findPendientesCambio(afterId, size)` y `countPendientesCambio()`; el adaptador las resuelve con Criteria API y proyección de entidad (sin `@Query`), filtrando contexto activo con `changed = 1` de cuotas no pagadas, de baja ni compensadas.

### Tests

- test(mercadoPagoContext): `VerificarConsistenciaCuotaUseCaseImplTest` (15: cuota inexistente, pagada, sin contexto, consistente, inconsistente con mismo link, `changed` forzado, sin preferencia, creación con `crearSiFalta` con y sin contexto, dry-run, MP sin respuesta, fallo de MP, persistencia no confirmada, destino pasado y dry-run sin escritura), `ConsistenciaCuotaContextoPolicyTest` (7), `PreferenciasPendientesSweepServiceTest` (8: cola vacía, contadores, corte por errores/máximo/tiempo, excepción, dry-run y conteo) y `PreferenciasPendientesSchedulerTest` (2).
- test(chequera/politicaArancelaria): `PoliticaArancelariaPersonaCompletaServiceTest` (5: sólo cuotas `OK` distintas, dry-run sin preferencias, sin cuotas `OK`, fallo de una cuota que no aborta el resto y presupuesto agotado) y `PoliticaArancelariaPersonaServiceTest` ampliado con 3 casos (marca `changed` en contextos activos, dry-run sin interacción y creación de contexto pendiente para cuota sin contexto).

### Notes

- **Sin dependencias nuevas, sin `@Query`, sin SQL manual y sin `@RequestParam`**: los endpoints nuevos usan path variables y body opcional. No se agregan permisos ni DDL: la columna `changed` de `mercado_pago_context` ya existía. Los endpoints nuevos no llevan `@RequierePermiso`, igual que las rutas que los rodean.
- SemVer: **minor** (`13.11.0` → `13.12.0`). Se agregan rutas, modelos, configuración y campos de respuesta aditivos; el único cambio de comportamiento (la P.A. marca contextos y el endpoint manual actualiza preferencias) es explícito por invocación y no elimina ni cambia contratos existentes. El barrido queda apagado por defecto.
- Verificación sin compilación, tests, builds ni linters por indicación del usuario: **No ejecutado: pruebas realizadas previamente por el usuario**. Los dos diagramas modificados se validaron por inspección y con el `mmdc` global (sin `npx` ni instalación); el pipeline de CI no se ejecutó.

> Based on `git diff HEAD` (staged, 2026-12-08): 36 archivos, +2168/−6 antes de esta documentación —verificación de consistencia cuota/contexto, cola `changed = 1` con barrido diario y scheduler, endpoint manual de P.A. enriquecido con preferencias, marcado de contextos pendientes en `politicaArancelaria`, DTO/mappers nuevos y seis suites de prueba— más `pom.xml` (13.12.0), `README.md`, `docs/README.md` y los dos diagramas en esta preparación. Todo lo nuevo es aditivo, sin DDL ni permisos, y el barrido se activa explícitamente ⇒ **minor**.

## [13.11.0] - 2026-12-07

### Added

- **feat(chequera/politicaArancelaria)**: **P.A. automática sobre deuda vencida**, aplicación manual por persona y corrida masiva por lectivo, en `/api/tesoreria/core/politicaArancelaria` (sólo ruta larga):
  - `POST /persona/{personaId}` con body opcional `{documentoId, dryRun}` aplica la P.A. a **todas las cuotas vencidas de la persona, de cualquier lectivo**, y devuelve los contadores (`cuotasEvaluadas`, `cuotasActualizadas`, `cuotasOmitidas`, `cuotasError`, `seriesOmitidas`, `importe3Incremento`) más el detalle antes/después por cuota. Sin `documentoId` recorre los documentos de la persona.
  - `POST /masiva` con `{lectivoId, facultadId, geograficaId, dryRun}` responde `202` y crea la corrida sobre el padrón de altas del lectivo (`vw_chequera_alta`), con una tarea por persona + documento. Rechaza con `409 CORRIDA_EN_CURSO` si ya hay una corrida `PENDIENTE`/`EN_PROCESO`.
  - `GET /masiva/{jobId}` devuelve estado, contadores y heartbeat de la corrida; `POST /masiva/{jobId}/detalle` con `{estado, afterDetalleId, size}` pagina el detalle antes/después por keyset; `POST /masiva/{jobId}/cancelar` cancela una corrida no terminal (`422 JOB_TERMINAL`); `GET /masiva/pendientes` lista las corridas activas.
- **Cálculo de la P.A.**: sólo toca el **tercer importe**. Sanea `importe3` desde `importe3Original` con la beca de la serie y el porcentaje de `arancel_porcentaje` (100 % si falta el registro) y resuelve una referencia, en este orden: cuota actual del mismo producto de la serie, cuota actual de cualquier producto de la serie (paridad legacy), diseño del lectivo corriente del mismo producto y diseño de Arancel al 50 % para Matrícula (producto 2). Deja `importe3 = max(saneado, referencia)` y `vencimiento3 = hoy + plazoDias` (10 por defecto); si el saneado quedaría por debajo de `importe2` conserva el importe registrado cuando respeta el orden. Marca la cuota `manual = 1`, recalcula `codigoBarras`/`i2Of5` y omite la cuota con `CODIGO_BARRAS_INVALIDO` si el código no se puede recalcular.
- **Elegibilidad**: sólo cuotas con `vencimiento3` ya pasado, no pagadas, de baja ni compensadas, con `importe1 > 0`; se omiten además las series de baja, de lectivo futuro, sin alternativa o con borrador abierto, las cuotas con pago registrado (`CON_PAGO_REGISTRADO`) y las que tienen fechas o importes base desordenados (`CUOTA_INCONSISTENTE`). Cada cuota se relee con **lock pesimista** y se revalida antes de escribir; el error de una cuota no aborta la persona (`PAGADA_ENTRE_SELECCION_Y_UPDATE`, `SIN_SERIE`, `ERROR_CALCULO`).
- **Corrida masiva**: worker `@Scheduled` con reclamo del siguiente job `PENDIENTE` bajo `@Lock` pesimista, ejecutor propio de un hilo, páginas de 200 tareas, corte por cancelación entre personas, heartbeat, recuperación de jobs con heartbeat vencido (30 min), purga diaria de finalizados (90 días) y disparador diario a las 02:30 (`America/Argentina/Buenos_Aires`). El disparador no se registra con `app.testing=true` y está apagado por defecto (`tesoreria.politica-arancelaria.masiva.enabled=false`); una corrida programada no se crea si hay una activa ni si ya hubo una corrida **real** ese día para el lectivo.
- **Performance**: proyecciones livianas para la P.A. (`ChequeraCuotaPoliticaProjection`, `ChequeraSeriePoliticaProjection`, `ChequeraPagoCuotaKeyProjection`, `ChequeraAltaResumenProjection`) que evitan las asociaciones EAGER y el N+1 al armar el padrón, leer series, cuotas y pagos; derivadas nuevas en los repositorios de `chequeraCuota`, `chequeraSerie`, `chequeraPago` y `emision` (sin `@Query` nuevos).
- **Permisos**: claves `chequeras.politica.consultar` y `chequeras.politica.ejecutar` en `permisos.yaml`; los endpoints las declaran con `@RequierePermiso` y el gating sigue siendo opt-in (`APP_PERMISSIONS_ENFORCE`, off por defecto) con identidad transitoria por `X-User-Id`/`X-User-Login`.
- **Base de datos**: `docs/sql/V451__politica_arancelaria_masiva.sql` crea `politica_arancelaria_job`, `politica_arancelaria_job_tarea` y `politica_arancelaria_detalle` (DDL externo, `CREATE TABLE IF NOT EXISTS`, rollback documentado) y siembra las dos claves de permiso y su asignación a `ADMIN_TESORERIA`, `OPERADOR_CHEQUERAS` y `OPERADOR_SEDE` como camino offline. No agrega índices sobre `chequera_cuota`.
- **Auditoría**: `PoliticaArancelariaJobEntity`, `PoliticaArancelariaJobTareaEntity` y `PoliticaArancelariaDetalleEntity` se suman a `tesoreria.audit.excluded-entities` (son datos operativos del job, no de negocio) y cada tarea abre un `AuditBulkScope` con etiqueta `politica-arancelaria` para resumir los cambios de `chequera_cuota`.
- **Configuración**: bloque `tesoreria.politica-arancelaria.masiva.*` en `bootstrap.yml` con env vars `TESORERIA_POLITICA_ARANCELARIA_MASIVA_*` (`enabled`, `cron`, `zone`, `dry-run`, `plazo-dias`, `page-size`, `throttle-ms`, `stale-minutes`, `retention-days`, `delay-ms`, `recovery-delay-ms`).

### Fixed

- Las lecturas de la P.A. no materializan las asociaciones EAGER de cuota y serie: el padrón y el detalle se arman con proyecciones escalares, con el mismo resultado que las consultas completas.

### Tests

- test(chequera/politicaArancelaria): `PoliticaArancelariaCalculoServiceTest` (7: referencia del mismo producto, conservación del tercer importe, beca + arancel, importe registrado, Matrícula → Arancel 50 %, sin referencia y referencia desactivable), `PoliticaArancelariaPersonaServiceTest` (5: aplicación real, dry-run, pago registrado, borrador abierto y pago entre selección y lock) y `PoliticaArancelariaElegibilidadTest` (7: vencida impaga, pagada/baja/compensada, vencimiento de hoy/futuro/nulo, sin importe, orden de fechas, orden de importes base y cuota actual).

### Notes

- **Sin dependencias nuevas, sin `@Query` y sin `@RequestParam`**: los filtros compuestos van por body (`POST`), los identificadores por path variable y las lecturas usan derivadas o proyecciones.
- SemVer: **minor** (`13.10.0` → `13.11.0`). Se agrega una capacidad nueva con rutas, tablas, permisos y configuración aditivos; no se elimina ni cambia ningún contrato existente. El cambio de comportamiento (P.A. automática sobre deuda) queda apagado por defecto y se activa con `enabled=true`.
- Verificación sin compilación, tests, builds ni linters por indicación del usuario: **No ejecutado: pruebas realizadas previamente por el usuario**. Los diagramas se validaron por inspección contra el código y las reglas de la skill de Mermaid; el validador de CI requiere `npx` y no se ejecutó.

> Based on `git diff HEAD` (staged, 2026-12-07): 71 archivos, +3924/−1 —padrón y job masivo de P.A. con worker, scheduler, heartbeat, reencolado y purga en `chequera/politicaArancelaria`, cálculo de referencia con beca/arancel, endpoint manual por persona y consulta paginada de detalle, proyecciones y derivadas en `chequeraCuota`/`chequeraSerie`/`chequeraPago`/`emision`/`vw_chequera_alta`, dos claves de permiso, tres entidades excluidas de auditoría, `docs/sql/V451`, el diagrama del módulo y tres suites de prueba— más `pom.xml` (13.11.0) en esta preparación. Todo lo nuevo es aditivo y con activación explícita ⇒ **minor**.

## [13.10.0] - 2026-12-06

### Added

- **feat(chequera/chequeraCuota)**: **recálculo de códigos de barras** desde los importes y vencimientos actuales, sin mover fechas ni importes:
  - `POST /api/tesoreria/core/chequeraCuota/{chequeraCuotaId}/recalcular-barras` (alias corto `/chequeraCuota/...`): recalcula `codigoBarras` e `i2Of5`; exige `importe1 > 0` y los tres vencimientos y responde `422` con el motivo cuando la cuota tiene fechas o importes desordenados (no "corrige" en silencio), `404` si no existe. Nuevos puertos `RecalcularBarrasUseCase`/`RecalcularBarrasLoteUseCase` con sus implementaciones.
  - `POST /recalcular-barras/lote` con `{chequeraCuotaIds}`: procesa sólo las cuotas indicadas (deduplica, descarta nulos, tope defensivo de 2000 → `400`), continúa aunque una cuota falle y devuelve `{procesadas, recalculadas, omitidas[{chequeraCuotaId, motivo}]}`.
  - `PUT /{chequeraCuotaId}` con la cuota completa: valida los tres vencimientos y los tres importes y su orden (`400` con el motivo), recalcula el código de barras y responde `404` si la cuota no existe. El nuevo `ChequeraCuotaExceptionHandler` expone `{status, message}` en el cuerpo de los `ResponseStatusException` del slice.
- **feat(chequera/chequeraCuota)**: la consulta de inconsistencias por período usa una **proyección liviana** (`ChequeraCuotaInconsistencia` y `findResumenByVencimiento1Between`) para evaluar las reglas del legacy —vencimientos, importes y el tope de 49× el importe original— y sólo carga las entidades completas de las cuotas afectadas; `GET .../inconsistencias/{desde}/{hasta}` conserva su contrato.
- **feat(chequera/chequeraPago)**: `POST /api/tesoreria/core/chequeraPago/pendientesFactura/rango` (alias corto) recibe `{fechaDesde, fechaHasta}` y devuelve en una sola llamada los pagos del rango que todavía no tienen factura, para que el facturador deje de hacer 92 requests al recorrer 90 días; valida que `fechaHasta` sea posterior a `fechaDesde` y consulta las facturas existentes en bloques de 1000 contra `facturacion_electronica`.
- **feat(cobranza/generacionArchivo)**: `GET /api/tesoreria/core/cobranza/generacion/inconsistencias/{desde}/{hasta}` expone el **modelo enriquecido de inconsistencias de un período** sin previsualizar un canal: `severidad` (`BLOQUEANTE`/`ADVERTENCIA`), `causa` (`CODIGO_BARRAS`, `DATOS_CUOTA`, `EXCLUSION`) y `referencia` con chequera, facultad, tipo, serie, sede, lectivo, persona (id, documento y nombre), producto, alternativa, cuota, mes/año, vencimiento e importe; incluye la regla legacy de 49× el importe original. Puerto `ConsultarInconsistenciasGeneracionUseCase` y modelos `CuotaReferencia`/`SeveridadInconsistencia`/`CausaInconsistencia`.
- **feat(cobranza/generacionArchivo)**: el preview y la generación informan cada inconsistencia con severidad, causa y referencia identificatoria; el bloqueo por códigos de barras responde `422` con `{status, message, total, truncado, inconsistencias[]}` (hasta 500 boletas, `truncado` cuando hay más) en lugar de un texto plano, y el mensaje identifica hasta cinco boletas con persona, chequera y cuota (`CodigosBarrasInconsistentesException`).
- **feat(chequera/emision)**: **Aplicar P.A. con paridad del legacy** sobre el borrador mediante `PoliticaArancelariaBorradorService`: sanea la cuota desde el diseño (`original × (1 − beca) × arancel% / 100`), busca una cuota de referencia del mismo período (primero del mismo producto y después de la misma alternativa), aplica la regla Matrícula (producto 2) contra Arancel (producto 3) sobre el `importe1Original × 50 %` y deja `importe3 = max(importe3 saneado, valor de referencia)`; valida el orden de importes y registra la regla aplicada. Una cuota pagada, de baja o compensada se rechaza con `CUOTA_NO_APLICA_POLITICA`. `BorradorResponse.Cuota` suma `politicaAplicable` y `politicaRequiereConfirmacion` (una cuota manual o bloqueada por origen manual admite la operación, pero la pantalla debe confirmarla).
- **feat(facturacionElectronica)**: el emisor suma `GET /api/tesoreria/core/facturacionElectronica/pago/{chequeraPagoId}/existe` (idempotencia sin usar excepciones para distinguir "no existe" de "core no disponible") y `POST .../lote` (alta masiva de hasta 500 comprobantes en una transacción y con un único evento `SUMMARY/BULK` de auditoría, etiqueta `facturacion-electronica-lote`, en lugar de un `CHANGE` por factura).
- **Base de datos**: `docs/sql/V450__uk_facturacion_electronica_chequera_pago.sql` agrega la clave única `uk_facturacion_electronica_chequera_pago` sobre `facturacion_electronica.chequera_pago_id` como defensa final contra la doble emisión cuando el chequeo de idempotencia corre en paralelo (cron más disparo manual, o dos instancias del facturador). Es DDL externo (`ddl-auto: none`): el script documenta la verificación del nombre real de la columna, la detección de duplicados previa y por qué no se borran comprobantes fiscales.

### Changed

- **perf(chequera/chequeraPago)**: `findPendientesFactura` sólo persiste los pagos legacy a los que les faltaba `chequeraCuotaId`; antes hacía `saveAll` sobre todo el resultado y re-mergeaba cada pago del período en cada corrida sin escribir nada.
- **perf(audit)**: con `tesoreria.audit.skip-request-when-change` (default `true`) una request mutante que dejó eventos `CHANGE` ya no emite además el `REQUEST` redundante; se sigue emitiendo en lecturas, en pedidos fallidos y cuando no hubo cambios. El sender pasa a `batch-size` 200 cada 500 ms (antes 50 cada 2 s) para drenar las campañas nocturnas de facturación, y `FacturacionElectronica` se suma a `summary-entities`.
- `InconsistenciaGeneracion` pasa a `(chequeraCuotaId, debitoId, descripcion, severidad, causa, referencia)` y `InconsistenciaGeneracionResponse` suma `severidad`, `causa` y `referencia`; se conservan constructores de compatibilidad con las firmas anteriores. `GeneracionArchivoService` y `GeneracionArchivoDtoMapper` propagan el modelo nuevo.
- `ChequeraPagoService` y `FindPagosPendientesFacturaUseCase` suman la sobrecarga por rango conservando la consulta por día.

### Fixed

- La consulta de inconsistencias de `chequeraCuota` deja de cargar las asociaciones EAGER de todo el período (N+1) y sólo materializa las cuotas afectadas; el resultado es el mismo que el del filtro anterior.
- Los rechazos de `chequeraCuota` y de generación ya no dependen del texto por defecto de `ResponseStatusException`: el cuerpo incluye `status` y `message` (y, en generación, el detalle de boletas) para que la pantalla muestre el motivo real.

### Tests

- test(chequera/chequeraCuota): `RecalcularBarrasUseCaseImplTest` (2), `RecalcularBarrasLoteUseCaseImplTest` (2) e `GeneracionArchivoServiceTest`/`GeneracionArchivoControllerTest` ampliados (2 + 2: bloqueo con referencia y período enriquecido).
- test(chequera/chequeraPago): `FindPagosPendientesFacturaUseCaseImplTest` suma 3 casos (consulta única del rango, exclusión de ya facturados y rechazo de rango invertido) y el caso del día verifica que no consulta facturas cuando no hay pagos.
- test(chequera/emision): `PoliticaArancelariaBorradorServiceTest` (7), `BorradorCuotaTest` (6), `BorradorEmisionServiceTest` (+4: cuota manual, cuota normal, cuotas protegidas y cuota inexistente) y `EmisionDtoMapperTest` (+1 sobre los dos campos nuevos).
- test(facturacionElectronica): `FacturacionElectronicaServiceTest` (3: alta masiva con un solo evento de resumen, tope del lote y existencia por pago).
- test(audit): `AuditRequestFilterConsultaTest` cubre el `REQUEST` omitido cuando hay cambios, el flag en `false` y el `REQUEST` que se conserva si el pedido falla.

### Notes

- **Sin dependencias nuevas, sin `@Query` y sin `@RequestParam`**: los endpoints nuevos usan path variables y body. Las rutas nuevas son aditivas y se publican también con el alias corto cuando el controller ya lo tenía (`chequeraCuota`, `chequeraPago`); `cobranza/generacion` y `facturacionElectronica` mantienen su prefijo largo.
- **Sin permisos nuevos**: los endpoints agregados no llevan `@RequierePermiso`, igual que las rutas que los rodean; no se toca `permisos.yaml` ni el gating legacy.
- SemVer: **minor** (`13.9.0` → `13.10.0`). Se agregan rutas y capacidades nuevas (recálculo de barras, pendientes de factura por rango, inconsistencias de período, alta masiva de facturas) y campos aditivos en respuestas; los cambios de comportamiento (P.A. con saneamiento completo, cobros de inconsistencias) están documentados y no eliminan rutas, campos ni contratos.
- Diagramas: `docs/hexagonal-chequeraCuota.mmd` suma los dos puertos de recálculo, el handler y las firmas nuevas del controller; `docs/hexagonal-cobranzaGeneracion.mmd` suma el modelo enriquecido, el puerto de consulta y el handler de boletas; `docs/hexagonal-chequeraPago.mmd` suma la consulta por rango y `docs/hexagonal-emisionChequera.mmd` el servicio de política arancelaria. `docs/README.md` y `docs/auditoria.md` se actualizan con la versión y los nuevos defaults de auditoría. El workflow `generate-docs.yml` sigue descubriendo los `.mmd` por glob.
- Verificación sin compilación, tests, builds ni linters por indicación del usuario: **No ejecutado: pruebas realizadas previamente por el usuario**. Los diagramas se validaron por inspección contra el código y con las reglas de la skill de Mermaid; no se pudo correr el validador de CI porque requiere `npx`.

> Based on `git diff HEAD` (staged, 2026-12-06): 62 archivos, +2315/−93 —recálculo de barras individual y por lote con proyección liviana de inconsistencias en `chequeraCuota`, consulta de pendientes de factura por rango en `chequeraPago`, política arancelaria de borrador con saneamiento en `emision`, modelo enriquecido y endpoint de inconsistencias de período en `cobranza/generacionArchivo`, idempotencia y alta masiva en `facturacionElectronica`, ajustes de auditoría en `core/audit`/`bootstrap.yml`, `docs/sql/V450`, dos diagramas y once suites de prueba nuevas o ampliadas— más `pom.xml` (13.10.0) en esta preparación. Todo lo nuevo es aditivo ⇒ **minor**.

## [13.9.0] - 2026-12-03

### Added

- **feat(contratos/cursoCargoContratado)**: **catálogo de cursos y tipos de cargo** para la asignación de contratados. El core resuelve el catálogo de `haberes-core-service` y el navegador de Tesorería lo lee desde acá, bajo `/api/tesoreria/core/contratado/catalogo`:
  - `GET /cargotipo`: tipos de cargo con `cargoTipoId`, `nombre` y `aCargo`.
  - `GET /curso/{facultadId}/{geograficaId}`: cursos de la facultad y la sede con `cursoId`, `nombre`, `facultadId`, `geograficaId`, `anual`, `semestre1` y `semestre2`.
  - `POST /curso/{facultadId}/{geograficaId}/buscar`: cuerpo JSON opcional con las palabras a buscar; recorta espacios y descarta términos vacíos, y si no queda ninguno devuelve el catálogo completo de la sede.
- Slice `contratos/cursoCargoContratado` con el puerto de salida `CatalogoHaberesPort`, el servicio de aplicación `ContratadoCatalogoService`, el adaptador `FeignCatalogoHaberesAdapter`, los DTOs `CargoTipoContratadoResponse`/`CursoContratadoResponse` (contrato propio, independiente de los modelos de Haberes, que no expone `precedencia` ni `nivelId`) y `ContratadoCatalogoDtoMapper`. `CargoTipoClient` suma `findAll()` y `CursoClient` suma la lectura por facultad/sede y la búsqueda por condiciones.
- **Errores**: cualquier `FeignException` de Haberes (incluidos sus `401`/`403`) se traduce a `CatalogoNoDisponibleException` y el controller responde `503` con `{"detail": "..."}`; el frontend nunca recibe el `401`/`403` del otro servicio para no confundirlo con una sesión de Tesorería vencida.

### Tests

- test(contratos/cursoCargoContratado): `ContratadoCatalogoServiceTest` (4: cargos, cursos, normalización de términos y catálogo completo sin términos), `FeignCatalogoHaberesAdapterTest` (4: cargos y cursos, y traducción de `FeignException` a `CatalogoNoDisponibleException`) y `ContratadoCatalogoControllerTest` (4: `@WebMvcTest` + `MockMvcTester` para los tres endpoints y el `503` con `detail`).

### Notes

- **Sin DDL ni permisos nuevos**: no hay tablas ni scripts, no se agregan claves a `permisos.yaml` y los endpoints no llevan `@RequierePermiso`, igual que las lecturas de contratados. Sin dependencias nuevas (OpenFeign ya estaba), sin `@Query`, sin SQL escrito a mano y sin `@RequestParam` (path variables y body).
- SemVer: **minor** (`13.8.0` → `13.9.0`). Se agregan tres rutas públicas de lectura y la capacidad de resolver el catálogo de Haberes desde el core; ninguna ruta, DTO o respuesta existente cambia.
- Diagramas: `docs/hexagonal-contratados.mmd` suma el catálogo (`ContratadoCatalogoController`, `ContratadoCatalogoService`, `CatalogoHaberesPort`, `FeignCatalogoHaberesAdapter`) y su título pasa a v13.9.0; `docs/README.md` actualiza la versión y la línea del diagrama. El workflow `generate-docs.yml` sigue descubriendo los `.mmd` por glob.
- Verificación sin compilación, tests, builds ni linters por indicación del usuario: **No ejecutado: pruebas realizadas previamente por el usuario**. Los diagramas se validaron por inspección contra el código y con las reglas de la skill de Mermaid (anotaciones con espacios, subgrafos no vacíos, genéricos con `~T~`).

> Based on `git diff HEAD` (staged, 2026-12-03): 13 archivos, +528/−0 —`CargoTipoClient` y `CursoClient` (lecturas nuevas), `CatalogoHaberesPort`, `ContratadoCatalogoService`, `FeignCatalogoHaberesAdapter`, `ContratadoCatalogoController`, `CatalogoNoDisponibleException`, `CargoTipoContratadoResponse`, `CursoContratadoResponse`, `ContratadoCatalogoDtoMapper` y tres suites de prueba— más `pom.xml` (13.9.0) en esta preparación. Todo es aditivo ⇒ **minor**.

## [13.6.0] - 2026-12-03

### Added

- **feat(contable/mayorFavorito)**: grupos de cuentas **favoritos del Mayor**. Cada usuario guarda con un nombre las cuentas que elige en "Cuentas elegidas" y las vuelve a cargar después. Slice nuevo `contable/mayorFavorito` (domain / application / infrastructure) con tres casos de uso y estos endpoints, junto a la consulta del Mayor (`/balance/mayor`, también por `/api/tesoreria/core/balance/mayor`):
  - `GET /balance/mayor/favorito`: los favoritos del usuario, ordenados por nombre.
  - `POST /balance/mayor/favorito` con `{ nombre, cuentas }`: crea uno (201). Nombre obligatorio de hasta 80 caracteres, único por usuario sin distinguir mayúsculas (409 si ya existe), al menos una cuenta de 11 dígitos; las repetidas se quitan y se conserva el orden (400 si algo es inválido).
  - `DELETE /balance/mayor/favorito/{favoritoId}`: lo borra (204); si no existe o es de otro usuario, 404.
- Los favoritos son **de cada usuario**: se identifican con el header `X-User-Id` (el mismo transitorio que usa el resto del core hasta que haya JWT); sin él responde 403. Los endpoints no llevan `@RequierePermiso`, igual que la consulta del Mayor.
- **Base de datos**: script `docs/sql/V449__contable_mayor_favorito.sql` con las tablas `mayor_favorito` (nombre único por usuario) y `mayor_favorito_cuenta` (cuentas con su orden, borrado en cascada). Idempotente y con rollback documentado. Hay que correrlo antes de levantar esta versión (`ddl-auto: none`).

### Tests

- test(contable/mayorFavorito): `CreateMayorFavoritoUseCaseImplTest` (8), `DeleteMayorFavoritoUseCaseImplTest` (3), `ListMayorFavoritosUseCaseImplTest` (2) y `MayorFavoritoControllerTest` (7).
- No hay test de persistencia: el mapeo JPA (entidad con `@ElementCollection`) se verifica al correr el script y levantar la aplicación.

## [13.8.0] - 2026-12-03

### Added

- **feat(pagos/valores)**: `PagosValoresController` (facade legacy, migración de `frmProvValor`) expone `POST /pagos/ordenPago/{proveedorMovimientoId}/valores/preview` y `POST /pagos/ordenPago/{proveedorMovimientoId}/valores` con el alias largo `/api/tesoreria/core/pagos/ordenPago` y el permiso `pagos.valores.editar`. El preview devuelve las líneas Debe/Haber y su cuadre sin persistir; el alta delega el asiento en la cascada `CompraService.addValores`. Ambos validan en el servidor que el comprobante sea una orden de pago, que el proveedor tenga cuenta contable, que el valor y su cuenta bancaria de origen tengan cuenta, que el importe no sea cero y que el total (valores existentes + nuevos) no exceda el importe de la OP con tolerancia `0.005`, y rechazan valores repetidos en el request o ya emitidos por la tripleta valor/número/banco. Los errores de validación responden `422` con `{status, error: "VALIDACION", message, errores[]}` y la OP inexistente responde `404` ([PagosValoresController.java])
- **feat(pagos/facturaCompra)**: `FacturaCompraUseCase.consultarPorComprobante(proveedorId, comprobanteId, prefijo, numeroComprobante)` y `GET /api/tesoreria/core/pagos/factura/comprobante/{proveedorId}/{comprobanteId}/{prefijo}/{numeroComprobante}` (ruta corta `/pagos/factura`, permiso `pagos.factura.consultar`) resuelven la factura por su clave de unicidad con `ProveedorMovimientoService.findByComprobante` y reutilizan el mismo `detalle(...)` que `consultar(Long)`; si no existe lanzan `FacturaCompraException` con código `FACTURA_INEXISTENTE` ([FacturaCompraService.java], [FacturaCompraUseCase.java], [FacturaCompraController.java])
- **feat(pagos/valorMovimiento)**: nuevo método derivado `existsByValorIdAndNumeroAndBancariaIdOrigen` en `JpaValorMovimientoRepository`, su contrato en el puerto `ValorMovimientoRepository`, el adaptador `JpaValorMovimientoRepositoryAdapter` y `ValorMovimientoService.existsByBanco(valorId, numero, bancariaIdOrigen)` para desambiguar valores ya emitidos ([ValorMovimientoRepository.java], [JpaValorMovimientoRepository.java], [JpaValorMovimientoRepositoryAdapter.java], [ValorMovimientoService.java])

### Changed

- **feat(pagos/ordenPago)**: `OrdenPagoPreparador` y `OrdenPagoDirectaPreparador` rechazan con `ERROR: Valor YA Emitido (n)` los valores repetidos dentro del request y los que ya existen en `valores` con la misma tripleta valor/número/banco, antes de armar el contexto y persistir la orden ([OrdenPagoPreparador.java], [OrdenPagoDirectaPreparador.java])
- **feat(pagos/ordenPago)**: `CreateOrdenPagoUseCaseImpl` y `CreateOrdenPagoDirectaUseCaseImpl` completan `nombreTitular` del `ValorMovimiento` cuando el valor llega sin titular: en la OP de proveedor toman `proveedor.ordenCheque` y, si está vacío, `razonSocial`; en la OP directa toman el `nombreBeneficiario` de la solicitud. Un titular informado en el request sigue teniendo prioridad ([CreateOrdenPagoUseCaseImpl.java], [CreateOrdenPagoDirectaUseCaseImpl.java])
- Tests: `PagosValoresControllerTest` cubre el alta con titular del proveedor y el rechazo `422` de un valor ya emitido sin persistir; `FacturaCompraServiceTest` agrega la consulta por comprobante y el `FACTURA_INEXISTENTE`; `BorradorFactoryTest` fija la conservación del `chequeraCuotaId` de la cuota persistida ([PagosValoresControllerTest.java], [FacturaCompraServiceTest.java], [BorradorFactoryTest.java])

### Notes

- **DDL externo** (`ddl-auto: none`): **sin cambios de esquema**. Sin dependencias nuevas, sin permisos nuevos (las claves `pagos.valores.editar` y `pagos.factura.consultar` ya estaban declaradas en `permisos.yaml`), sin `@Query`, `@RequestParam` ni SQL escrito a mano.
- SemVer: **minor** (`13.7.0` → `13.8.0`). Se agregan tres rutas públicas (dos del alta de valores sobre una OP emitida y una de consulta de factura por comprobante) y una capacidad nueva (validación de valores duplicados y titular por defecto); no hay cambios incompatibles. Cambios de comportamiento intencionales: una OP con un valor repetido o ya emitido ahora se rechaza con `422`/error de validación en lugar de persistirse, y el valor sin titular deja de guardarse vacío.
- Diagramas: `docs/hexagonal-ordenPago.mmd` (facade `PagosValoresController`, `CompraService.addValores` y validación de valor duplicado en el preparador) y `docs/hexagonal-ordenPagoDirecta.mmd` (rechazo de valores repetidos/ya emitidos y titular por defecto). `docs/README.md` actualiza la versión y sus dos líneas. El workflow `generate-docs.yml` sigue descubriendo los `.mmd` por glob; no hay diagrama para el slice `pagos/facturaCompra`.
- Verificación sin compilación, tests, builds ni linters por indicación del usuario: **No ejecutado: pruebas realizadas previamente por el usuario**. Los diagramas se validaron por inspección contra el código y con las reglas de la skill de Mermaid (anotaciones y estereotipos con espacios, subgrafos no vacíos, genéricos con `~T~`).

> Based on `git diff HEAD` (staged, 2026-12-03): 15 archivos, +574/−3 antes de esta documentación —`PagosValoresController` (nuevo, preview/alta de valores con validaciones), `FacturaCompraService`/`FacturaCompraUseCase`/`FacturaCompraController` (consulta por comprobante), derivado `existsByValorIdAndNumeroAndBancariaIdOrigen` en `valorMovimiento` (puerto, repositorio, adaptador y servicio), validación de valores ya emitidos en `OrdenPagoPreparador`/`OrdenPagoDirectaPreparador`, titular por defecto en `CreateOrdenPagoUseCaseImpl`/`CreateOrdenPagoDirectaUseCaseImpl`, y tres suites de prueba (`PagosValoresControllerTest`, `FacturaCompraServiceTest`, `BorradorFactoryTest`)—.

## [13.5.0] - 2026-12-03

### Added

- **feat(cobranza/generacionArchivo)**: nuevo canal **Santander Efectivo** (`SANTANDER_EFECTIVO`, slug `santander-efectivo`) para publicar deuda en la "Guía de Cobros Simple v3" de Santander. Se usa por las rutas existentes `POST /api/tesoreria/core/cobranza/generacion/santander-efectivo/preview` y `POST .../santander-efectivo`, que devuelve la planilla `SantanderEfectivo_yyyyMMdd.xlsx`. Publica las mismas cuotas que PagoMisCuentas (`findAllByRango` o por grupo) como facturas (`FC`) con operación `Alta`. Se publican todas las cuotas del período, también las de períodos pasados. Se excluyen, con su motivo en la vista previa (agrupado: si un motivo reúne más de 20 cuotas se informa el total y se detallan las primeras 20), las cuotas pagadas o dadas de baja, las que no tienen importe y las de una persona que no se encuentra, con número de cliente de más de 15 caracteres o con CUIT/CUIL de otra longitud que 11 dígitos ([CanalGeneracion.java], [GeneracionArchivoService.java], [SantanderEfectivoLayout.java], [FilaPublicacionSantander.java], [SantanderEfectivoFileGenerator.java], [SantanderEfectivoXlsxAdapter.java])
- El Excel se **arma desde cero** con Apache POI, en la hoja `Publicación` y con las mismas posiciones que la guía de Santander: en la fila 11 el **tipo de publicación** (B11, el que se elige al pedir el archivo: `ONLINE` o `BATCH`, por defecto `ONLINE`; sale escrito en la celda, sin lista desplegable) y el **acuerdo de recaudación** (E11, siempre `2`), en la fila 13 los encabezados y desde la 14 una fila por cuota (columnas A a L). No lleva el logo ni la hoja de ayuda. Las columnas de texto llevan formato `@` para no perder ceros y los importes `0.00`. El aspecto copia el de la guía: encabezado en rojo Santander con letra blanca centrada y las mismas alineaciones (nombre y CUIT centrados, número de cliente, fechas e importes a la derecha).
- **perf(cobranza/generacionArchivo)**: `CuotaDeuda` suma `personaId`, `documentoId`, `personaCuit` y `personaSexo`, que `JpaCuotaDeudaRepositoryAdapter` toma de la chequera y la persona que la vista de deuda ya trae. Santander Efectivo usa esos datos y no consulta cada chequera por separado (antes una o dos consultas por cuota), lo que hacía que la vista previa superara el timeout de nginx con períodos con deuda vigente ([CuotaDeuda.java], [JpaCuotaDeudaRepositoryAdapter.java], [GeneracionArchivoService.java])
- **Generar todo o probar con una sola persona**: sin filtro se generan todas las cuotas del rango. `SolicitudGeneracionRequest` suma `personaId` (DNI o legajo) y `documentoId` (tipo de documento), opcionales y aditivos, y `SolicitudGeneracion` conserva el constructor anterior. Con ellos Santander Efectivo genera sólo las cuotas de esa persona, en la vista previa y en el archivo, para probar con el banco antes de enviar todo. Si se indica uno sin el otro responde 400. El resto de los canales ignora el filtro ([SolicitudGeneracion.java], [SolicitudGeneracionRequest.java], [GeneracionArchivoController.java], [GeneracionArchivoService.java])
- Mapeo de columnas: nombre limpio (sin acentos ni signos, hasta 30), CUIT/CUIL con `CuitTool.paraArchivo` (el de la persona o el generado con DNI y sexo, sin escribir el dato en la persona), número de cliente = DNI, identificación = el mismo identificador de 15 posiciones de PMC y Click de Pagos, vencimientos `dd/MM/yyyy` como texto, importes numéricos con 2 decimales, observaciones `MM/AAAA`. El segundo vencimiento se informa sólo si es posterior al primero y tiene importe; el tercero no se envía (Santander admite dos). El email queda vacío (la guía indica que todavía no está disponible).

### Changed

- `FacturacionLayout.idFactura` se extrae como método para compartir el identificador entre PMC, Click de Pagos y Santander; el detalle de PMC y Click de Pagos no cambia.
- Nuevo enum `TipoPublicacionSantander` (`ONLINE`, `BATCH`). `SolicitudGeneracion` y `SolicitudGeneracionRequest` suman `tipoPublicacion` (con constructores que conservan la firma anterior) y el puerto `SantanderEfectivoFileGenerator.generar` recibe el tipo.
- `GeneracionArchivoService` suma el puerto `SantanderEfectivoFileGenerator` al constructor y `buscarSerie` se sobrecarga por ids.
- Tests nuevos: `SantanderEfectivoLayoutTest`, `SantanderEfectivoXlsxAdapterTest`, doce casos en `GeneracionArchivoServiceTest` y cinco en `GeneracionArchivoControllerTest` (el de los canales pasa de seis a siete).
## [13.7.0] - 2026-12-03

### Added

- **feat(chequera/emision)**: `ContextoEmisionResponse.Serie` expone **tres campos aditivos** de la beca de la serie: `becaPorcentaje` (fracción, `0.50` = 50 %), `becaResolucion` y `becaFecha`. `SerieEmision` y `EmisionDtoMapper` los propagan desde `chequera_serie`, para que el frontend muestre la beca con la que se calculó el borrador ([SerieEmision.java], [ContextoEmisionResponse.java], [EmisionDtoMapper.java], [BorradorEmisionService.java])
- **feat(chequera/emision)**: `DatosConstruccion.refrescarImportes` permite que la fuente `PLANTILLA` **refresque los importes originales** de las cuotas ya existentes desde el diseño vigente (`lectivo_cuota`), en lugar de conservarlos, y marque `modificado = 1`; las cuotas protegidas (pagadas, de baja o compensadas) y las manuales siguen intocables. En las demás fuentes se conserva la base original y sólo se completa cuando está en cero ([DatosConstruccion.java], [BorradorFactory.java], [BorradorEmisionService.java])
- **feat(chequera/chequeraCuota)**: `ChequeraCuota.aplicarBecaYPorcentajeArancel` calcula `importeN = importeNOriginal * (1 - beca) * porcentaje / 100` con redondeo `HALF_UP` a 2 decimales, igual que la emisión; el producto 2 (matrícula, `PRODUCTO_SIN_BECA_ID`) nunca lleva beca y una beca negativa se trata como cero ([ChequeraCuota.java])

### Fixed

- **fix(chequera/politicaArancelaria)**: el saneamiento de arancel recibe la **beca de la serie** (`chequeraSerie.getBecaPorcentaje()`) y aplica `aplicarBecaYPorcentajeArancel` en lugar de `aplicarPorcentajeArancel`. Antes, una cuota con beca calculada a precio de lista parecía "importe completo" y el saneamiento la dejaba sin beca; ahora compone beca y arancel parcial y sigue siendo idempotente ([SanitizeChequeraCuotaArancelUseCase.java], [SanitizeChequeraCuotaArancelUseCaseImpl.java], [RecalculateCuotaByUniqueIndexUseCaseImpl.java])
- **fix(chequera/emision)**: `BorradorEmisionService` trata el `becaPorcentaje = 0` del request como **"no informado"** cuando la serie ya tiene beca: el cliente web viejo mandaba `0` mientras la resolución sí se heredaba, y la chequera quedaba con beca sin porcentaje. Un valor explícito distinto de cero sigue teniendo prioridad ([BorradorEmisionService.java])
- **fix(chequera/emision)**: las cuotas faltantes construidas desde la **plantilla de arancel** pasan por `nuevaDesdePlantilla`, que aplica la beca de la serie con `ReglasEmision.aplicarBecaYArancel`; antes se copiaban los importes de la plantilla (precio de lista) aunque la chequera tuviera beca ([BorradorEmisionService.java])
- **fix(chequera/chequeraPago)**: las consultas por día usan **tope exclusivo** (`fechaInicio.plusDays(1)` con derivadas `GreaterThanEqual`/`LessThan`) en lugar de `23:59:59.999999999` con `Between`, para que el redondeo a `DATETIME(0)` no incluya los pagos de las 00:00 del día siguiente. Afecta `FindPagosByTipoPagoAndFechaPagoUseCaseImpl`, `FindPagosPendientesFacturaUseCaseImpl` y sus derivadas ([ChequeraPagoRepository.java], [JpaChequeraPagoRepositoryAdapter.java], [JpaChequeraPagoRepository.java], [FindPagosByTipoPagoAndFechaPagoUseCaseImpl.java], [FindPagosPendientesFacturaUseCaseImpl.java])
- **fix(contable/asientoIngreso)**: un duplicado en `chequera_pago_asiento` (clave `CPA_Fac_ID`) **ya no se reintenta**: `ClavesDuplicadas` lo distingue por `DuplicateKeyException`, código MySQL `1062` o mensaje, y `AsientoIngresoService`, `AsientoIngresoExceptionAdvice` (`409` con código `REGENERACION_FALLIDA`) y `AsientoIngresoJobWorker` lo informan como error de negocio de los pagos del día. El resto de los `DataIntegrityViolationException` (por ejemplo `ingreso_asiento`) y `PessimisticLockingFailureException` se siguen reintentando una vez ([ClavesDuplicadas.java], [AsientoIngresoService.java], [AsientoIngresoJobWorker.java], [AsientoIngresoExceptionAdvice.java])
- Tests: `ChequeraCuotaTest` suma cuatro casos de beca (composición, arancel parcial, matrícula sin beca y beca negativa); `SanitizeChequeraCuotaArancelUseCaseImplTest` y `RecalculateCuotaByUniqueIndexUseCaseImplTest` cubren el saneamiento con beca y el paso de `becaPorcentaje`; `BorradorEmisionServiceTest` agrega herencia de la beca con request en cero, respeto del valor explícito y cuotas de plantilla con/sin beca; `BorradorFactoryTest` prueba el refresco desde el diseño, la conservación sin refresco y la protección de manuales; `EmisionDtoMapperTest` verifica los tres campos de beca en el contexto; `FindPagosByTipoPagoAndFechaPagoUseCaseImplTest` y `FindPagosPendientesFacturaUseCaseImplTest` fijan el tope exclusivo; `AsientoIngresoServiceTest` y `AsientoIngresoExceptionAdviceTest` distinguen el duplicado de `chequera_pago_asiento` del resto ([ChequeraCuotaTest.java], [SanitizeChequeraCuotaArancelUseCaseImplTest.java], [RecalculateCuotaByUniqueIndexUseCaseImplTest.java], [BorradorEmisionServiceTest.java], [BorradorFactoryTest.java], [EmisionDtoMapperTest.java], [FindPagosByTipoPagoAndFechaPagoUseCaseImplTest.java], [FindPagosPendientesFacturaUseCaseImplTest.java], [AsientoIngresoServiceTest.java], [AsientoIngresoExceptionAdviceTest.java])

### Notes

- **DDL externo** (`ddl-auto: none`): **sin cambios de esquema**. Sin dependencias nuevas, sin permisos nuevos, sin `@Query`, `@RequestParam` ni SQL escrito a mano, y sin rutas nuevas. Los tres campos de `ContextoEmisionResponse` son aditivos y quedan en `null` cuando la serie no tiene beca.
- SemVer: **minor** (`13.6.2` → `13.7.0`). Se agregan campos aditivos a un DTO de respuesta existente y una capacidad nueva (refresco de importes desde la plantilla y aplicación de la beca en el saneamiento/emisión); el resto son correcciones de cálculo y de rango de fechas. Cambios de comportamiento intencionales: el saneamiento y las cuotas de plantilla ahora respetan la beca, la plantilla refresca los importes del diseño, el `0` del request hereda la beca de la serie y un duplicado de `chequera_pago_asiento` responde `409 REGENERACION_FALLIDA` sin reintento.
- Diagramas: `docs/hexagonal-politicaArancelaria.mmd` (firma `sanitize(..., BigDecimal)` y `ChequeraCuota.aplicarBecaYPorcentajeArancel`), `docs/hexagonal-chequeraCuota.mmd` (método nuevo del modelo), `docs/hexagonal-chequeraPago.mmd` (derivadas con tope exclusivo), `docs/hexagonal-emisionChequera.mmd` (beca de la serie y refresco desde plantilla) y `docs/hexagonal-asientoIngreso.mmd` (`ClavesDuplicadas`), todos con el título a `v13.7.0`; `docs/README.md` actualiza la versión y sus cinco líneas. El workflow `generate-docs.yml` sigue descubriendo los `.mmd` por glob.
- Verificación sin compilación, tests, builds ni linters por indicación del usuario: las pruebas fueron realizadas previamente por el usuario. Los diagramas se validaron por inspección contra el código y con las reglas de la skill de Mermaid (anotaciones y estereotipos con espacios, subgrafos no vacíos, genéricos con `~T~`).

> Based on `git diff HEAD` (staged, 2026-12-03): 30 archivos, +849/−71 antes de esta documentación —`ChequeraCuota` (método de beca), saneamiento y recálculo por índice único con `becaPorcentaje`, `BorradorEmisionService` (herencia de beca, `nuevaDesdePlantilla` y refresco de importes), `BorradorFactory`/`DatosConstruccion`, `SerieEmision`/`ContextoEmisionResponse`/`EmisionDtoMapper` (campos aditivos de beca), consultas de `chequeraPago` con tope exclusivo, `ClavesDuplicadas` y su uso en `AsientoIngresoService`/`AsientoIngresoJobWorker`/`AsientoIngresoExceptionAdvice`, y diez suites de prueba nuevas o ampliadas—.

## [13.6.2] - 2026-12-02

### Fixed

- **fix(contable/asiento)**: `ReservarOrdenContableUseCaseImpl.reservarEnTransaccion` contrasta **en cada reserva** la secuencia `contable_asiento_secuencia` con el máximo real de la fecha que devuelve `AsientoOrdenMaximoRepository.maxOrden` (`asiento`, `movcon`, `ingreso_asiento`, `valores` y los cierres del ejercicio) y reserva `Math.max(ultimoOrden, maximo) + 1`, en lugar de sembrar el máximo sólo al crear la fila y confiar después en el valor guardado. El legacy VB6 y los slices de compras escriben el orden en `movcon`/`asiento` sin registrarlo en la secuencia, así que la fila podía quedar atrás y entregar un número ya usado; ahora la reserva salta al máximo real, deja un `warn` con el atraso (`ultimo < máximo`) y nunca retrocede por debajo de `ultimoOrden`, para no pisar una reserva simultánea que todavía no escribió sus líneas ([ReservarOrdenContableUseCaseImpl.java])
- **fix(contable/asientoIngreso)**: la regeneración decide **antes de abrir la transacción** si hay algo que generar: lee `ingreso_items` (tabla de sólo lectura) junto con los pagos y, si ambos están vacíos, `limpiarSinMovimientos` no reserva orden ni crea el mapa (el legacy sí gastaba un número) y omite las lecturas de catálogo (`resolverCuentasDebe`, `resolverLectivos`, `resolverCuentasImputacion`). Si ya existía un mapa, borra su asiento propio y el mapa cuando el orden no tiene líneas ajenas (`comprobanteId = 3`); si el orden lo ocupa otro comprobante, conserva el asiento y elimina sólo el mapa; en ambos casos limpia las líneas huérfanas de `chequera_pago_asiento` del día/tipo ([RegenerarAsientoIngresoUseCaseImpl.java])
- **fix(contable/asientoIngreso)**: el orden recién reservado se valida con `ordenDisponible` y, si el legacy calculó el mismo número entre la reserva y la escritura, se **re-reserva** hasta 3 veces (`RESERVAS_ORDEN`) antes de fallar con `REGENERACION_FALLIDA`; un mapa con `ordenContable` nulo también se re-reserva en lugar de romper la regeneración. Los `ingreso_items` leídos al inicio se reutilizan para armar las líneas, sin repetir la consulta dentro de la transacción ([RegenerarAsientoIngresoUseCaseImpl.java])
- Tests: `ReservarOrdenContableUseCaseImplTest` suma dos casos —la secuencia atrasada salta al máximo real y nunca retrocede por debajo de lo reservado— y ajusta los existentes al único `save` por reserva y a la lectura del máximo; `RegenerarAsientoIngresoUseCaseImplTest` agrega tres —sin pagos ni `ingreso_items` no reserva ni crea mapa, limpia el asiento y el mapa existentes, y re-reserva cuando el orden está ocupado— ([ReservarOrdenContableUseCaseImplTest.java], [RegenerarAsientoIngresoUseCaseImplTest.java])

### Notes

- **DDL externo** (`ddl-auto: none`): **sin cambios de esquema**. Sin dependencias nuevas, sin permisos nuevos, sin `@Query`, `@RequestParam` ni SQL escrito a mano, y sin rutas ni campos nuevos.
- SemVer: **patch** (`13.6.1` → `13.6.2`). No hay API, contrato ni DTO nuevos: se corrigen la numeración de asientos (números reutilizados cuando la secuencia quedaba atrás de lo escrito por el legacy/compras) y la limpieza de la regeneración del asiento de ingreso. Cambios de comportamiento intencionales: una regeneración sin movimientos ya no consume un número de orden y la reserva consulta el máximo real en cada llamada.
- Diagramas: `docs/hexagonal-asiento.mmd` documenta el contraste y la re-siembra en cada reserva; `docs/hexagonal-asientoIngreso.mmd` suma `reservarOrdenLibre` (3 intentos) y `limpiarSinMovimientos` (sin reserva). Ambos con el título a `v13.6.2`; `docs/README.md` actualiza la versión y sus dos líneas. El workflow `generate-docs.yml` sigue descubriendo los `.mmd` por glob.
- Verificación sin compilación, tests, builds ni linters por indicación del usuario: las pruebas fueron realizadas previamente por el usuario. Los diagramas se validaron por inspección contra el código y con las reglas de la skill de Mermaid (anotaciones y estereotipos con espacios, subgrafos no vacíos, genéricos con `~T~`).

> Based on `git diff HEAD` (staged, 2026-12-02): 4 archivos, +202/−17 antes de esta documentación —`ReservarOrdenContableUseCaseImpl` (máximo real en cada reserva), `RegenerarAsientoIngresoUseCaseImpl` (corte sin movimientos sin reserva, `reservarOrdenLibre`, re-reserva de orden nulo/ocupado y reutilización de `ingreso_items`) y las suites `ReservarOrdenContableUseCaseImplTest` y `RegenerarAsientoIngresoUseCaseImplTest`—.

## [13.6.1] - 2026-12-02

### Fixed

- **fix(chequera/chequeraCuota)**: `UpdateBarrasUseCaseImpl.calculateCodigoBarras` redondea **cada importe** con la semántica de `CLng` de VB6 (al par más cercano, `HALF_EVEN`) antes de formatearlo y antes de restar, en lugar de redondear la diferencia con `HALF_UP`: el 2do y el 3er importe del código pasan a ser `CLng(importeN) − CLng(importeN−1)`. Corrige códigos como 2-359-2550 (diferencia real 9.517,50 → `09517`, no `09518`) y 2-519-367 (`343762,50` → `343762`). Además `updateBarras` deja `i2Of5` calculado junto con `codigoBarras` sobre las cuotas activas impagas con importe ([UpdateBarrasUseCaseImpl.java])
- **fix(chequera/chequeraCuota)**: `UpdateChequeraCuotaUseCaseImpl` recalcula `codigoBarras` e `i2Of5` al actualizar la cuota (si tiene importes, `importe1 > 0` y los tres vencimientos) y descarta el código que venga en el request, porque es un dato derivado y podía llegar viejo o vacío ([UpdateChequeraCuotaUseCaseImpl.java])
- **fix(chequera/politicaArancelaria)**: el saneamiento de arancel (`SanitizeChequeraCuotaArancelUseCaseImpl`) y el recálculo por índice único (`RecalculateCuotaByUniqueIndexUseCaseImpl`) recalculan el código de barras después de tocar importes o vencimientos; antes la cuota se persistía o se devolvía al cliente con el código anterior (o en cero) y la boleta se facturaba mal ([SanitizeChequeraCuotaArancelUseCaseImpl.java], [RecalculateCuotaByUniqueIndexUseCaseImpl.java])
- **fix(chequera/envio)**: el reenvío manual sólo refresca los códigos de barras cuando se pide imprimir con código de barras (`codigoBarras = true`), y `EnvioChequeraGatewayAdapter` pasa ese mismo flag como `actualizarCodigosBarras` a `MailChequeraService.sendChequera` (antes iba fijo en `true`): el sender refresca los códigos únicamente cuando el PDF los lleva ([ReenviarChequeraService.java], [EnvioChequeraGatewayAdapter.java])
- **fix(controller/facade)**: `ChequeraController` deja de llamar a `ChequeraCuotaService.updateBarras` antes de `sendChequera`/`sendCuota`: el código ya se mantiene consistente en el alta y en cada actualización, así que el envío no necesita escribir en `chequera_cuota` para mandar el mail ([ChequeraController.java])

### Added

- **feat(cobranza/generacionArchivo)**: `FacturacionBarcodeValidator` valida que el código de barras RapiPago/GIRE persistido (52 dígitos) coincida con los datos de la cuota que se va a facturar: prefijo `255`, unidad académica, tipo de chequera, número de chequera, producto, mes, año, cuota, importe del 1er vencimiento, diferencias de 2do y 3er importe, fecha del 1er vencimiento (con el desfase de 3 h del legacy) y días entre vencimientos. La previsualización de PMC/Click de Pagos suma esas inconsistencias al listado existente y la generación se **bloquea** con `IllegalStateException` → `422` si alguna boleta tiene el código inconsistente, informando hasta cinco referencias `facultad-tipo-serie-producto-alternativa-cuota` ([FacturacionBarcodeValidator.java], [GeneracionArchivoService.java])
- **feat(cobranza/generacionArchivo)**: `GeneracionArchivoExceptionHandler` (`@RestControllerAdvice` acotado al slice) expone `status` y `message` de los `ResponseStatusException`, para que el frontend muestre el motivo del rechazo (antes el cuerpo quedaba vacío) ([GeneracionArchivoExceptionHandler.java])
- `CodigoI2of5` se mueve de `hexagonal/chequera/emision/domain/service` a `core/util`, porque ahora también lo usa `chequeraCuota` al recalcular los códigos ([CodigoI2of5.java])
- Tests nuevos `UpdateBarrasUseCaseImplTest` (redondeo `CLng`, código completo y sólo cuotas activas) y `UpdateChequeraCuotaUseCaseImplTest` (recalcula con importes, no recalcula sin ellos); ampliados `ReenviarChequeraServiceTest`, `RecalculateCuotaByUniqueIndexUseCaseImplTest`, `SanitizeChequeraCuotaArancelUseCaseImplTest`, `GeneracionArchivoServiceTest` (preview reporta el código en cero, generación bloqueada y generación con código consistente) y `GeneracionArchivoControllerTest` (`422` con el motivo en el cuerpo)

### Notes

- **DDL externo** (`ddl-auto: none`): **sin cambios de esquema**. Sin dependencias nuevas, sin permisos nuevos, sin `@Query` ni `@RequestParam` nuevos y sin SQL escrito a mano.
- SemVer: **patch** (`13.6.0` → `13.6.1`). No hay rutas, DTOs ni campos nuevos: se corrigen datos derivados (código de barras e `i2Of5`) y se agrega una validación que rechaza generar boletas con un código inválido usando el `422` que el controller ya devolvía para `IllegalStateException`. Cambios de comportamiento intencionales: el envío legacy ya no refresca los códigos de barras de forma anticipada (lo hace el sender sólo cuando el PDF los imprime) y la generación de archivos se niega a emitir con códigos inconsistentes.
- Diagramas: `docs/hexagonal-chequeraCuota.mmd` (relación `UpdateChequeraCuotaUseCaseImpl → UpdateBarrasUseCase`), `docs/hexagonal-politicaArancelaria.mmd` (saneamiento y recálculo usan `UpdateBarrasUseCase`), `docs/hexagonal-cobranzaGeneracion.mmd` (`FacturacionBarcodeValidator`, `GeneracionArchivoExceptionHandler`), `docs/hexagonal-emisionChequera.mmd` (`CodigoI2of5` sale del dominio puro) y `docs/hexagonal-chequeraEnvio.mmd` (refresco condicional de barras en el reenvío), todos con su título de versión; `docs/README.md` actualiza la versión y las cinco líneas. El workflow `generate-docs.yml` sigue descubriendo los `.mmd` por glob.
- Verificación sin compilación, tests, builds ni linters por indicación del usuario: las pruebas fueron realizadas previamente por el usuario. Los diagramas se validaron por inspección contra el código y con las reglas de la skill de Mermaid (anotaciones y estereotipos con espacios, subgrafos no vacíos, genéricos con `~T~`).

> Based on `git diff HEAD` (staged, 2026-12-02): 20 archivos, +630/−28 antes de esta documentación —redondeo `CLng` e `i2Of5` en `UpdateBarrasUseCaseImpl`, recálculo del código en la actualización de cuota, el saneamiento y el recálculo por índice único, refresco condicional en el reenvío y el gateway, retiro del refresco anticipado en el `ChequeraController` legacy, `FacturacionBarcodeValidator`, `GeneracionArchivoExceptionHandler`, `CodigoI2of5` movido a `util` y siete suites de prueba nuevas o ampliadas—.

## [13.6.0] - 2026-12-02

### Added

- **feat(chequera/envio)**: la **auditoría de envíos** (`POST /api/tesoreria/core/envio/chequera/auditoria` + `/envio/chequera/auditoria`, permiso `chequeras.auditoria.consultar`) suma tres campos aditivos a `AuditoriaEnvioResponse`: `facultadNombre` y `lectivoNombre`, resueltos desde las asociaciones de la serie, y `solicitudEstado`, el nombre del estado del ledger `chequera_envio_solicitud` (`PENDIENTE`, `ENVIANDO`, `ENVIADO`, `FALLIDO`, `OMITIDA`, …). Los nombres quedan en `null` cuando la asociación no está cargada y `solicitudEstado` en `null` cuando la chequera todavía no tiene solicitud, para que la pantalla haga polling del envío en curso sin deducirlo del estado agregado ([AuditoriaEnvio.java], [AuditoriaEnvioResponse.java], [AuditoriaEnvioDtoMapper.java], [JpaAuditoriaEnvioReaderAdapter.java])
- Tests: `JpaAuditoriaEnvioReaderAdapterTest` agrega tres casos —nombres de facultad, lectivo y tipo de chequera; `solicitudEstado = ENVIADO`; y `null` cuando la chequera no tiene ledger— ([JpaAuditoriaEnvioReaderAdapterTest.java])

### Notes

- **DDL externo** (`ddl-auto: none`): **sin cambios de esquema**. Sin dependencias, permisos, `@Query` ni `@RequestParam` nuevos: los tres campos son aditivos en un DTO de respuesta existente y se resuelven con las asociaciones de la serie y la solicitud ya leída ⇒ **minor** (`13.5.0` → `13.6.0`)
- Diagrama: `docs/hexagonal-chequeraEnvio.mmd` actualiza la clase `AuditoriaEnvio` con los tres campos y el título a `v13.6.0`; el workflow `generate-docs.yml` sigue descubriendo los `.mmd` por glob
- Verificación sin compilación, tests, builds ni linters por indicación del usuario: las pruebas fueron realizadas previamente por el usuario. El diagrama se validó por inspección contra el código y con las reglas de la skill de Mermaid (anotaciones con espacios, subgrafos no vacíos, genéricos con `~T~`)

> Based on `git diff HEAD` (staged, 2026-12-02): 6 archivos, +61/−0 antes de esta documentación —`AuditoriaEnvio`, `JpaAuditoriaEnvioReaderAdapter`, `AuditoriaEnvioResponse`, `AuditoriaEnvioDtoMapper`, `JpaAuditoriaEnvioReaderAdapterTest` y `docs/hexagonal-chequeraEnvio.mmd`—.

## [13.5.0] - 2026-12-02

### Added

- **feat(chequera/envio)**: **auditoría de envíos por documento**. `AuditoriaEnvioController` (`/envio/chequera/auditoria` + `/api/tesoreria/core/envio/chequera/auditoria`) expone `POST /` con el permiso `chequeras.auditoria.consultar`: recibe `AuditoriaEnvioRequest{personaId, documentoId, lectivoId, geograficaId}` y devuelve una fila por chequera del documento con `enviado`, estado, último envío, destinatarios y la lista de eventos. La sede la acotan `SedeAccessValidator.resolverGeografica` y `validarChequera` según el caso ([AuditoriaEnvioController.java], [AuditoriaEnvioService.java], [AuditoriaEnvioReader.java], [JpaAuditoriaEnvioReaderAdapter.java], [AuditoriaEnvioResponse.java], [AuditoriaEventoResponse.java], [AuditoriaEnvioDtoMapper.java])
- **feat(chequera/envio)**: **bitácora append-only** del envío en `chequera_envio_evento`. `EnvioEvento`/`EnvioEventoTipo` (`SOLICITUD`, `REENVIO`, `ENVIADO`, `FALLIDO`, `OMITIDO`) registra cada transición con solicitud, chequera, lectivo, job, origen, estado, intento, operador y mensaje; `EnvioSolicitudService` escribe el evento en las mismas transacciones que ya actualizaban el ledger, y el adaptador `JpaEnvioEventoRepositoryAdapter` lo persiste sin actualizar ni borrar eventos anteriores ([EnvioEvento.java], [EnvioEventoTipo.java], [EnvioEventoEntity.java], [EnvioEventoMapper.java], [JpaEnvioEventoRepository.java], [JpaEnvioEventoRepositoryAdapter.java])
- **feat(chequera/envio)**: **reenvío manual** de una chequera, aunque el ledger la tenga como `ENVIADO`. `EnvioReenvioController` (`POST /envio/chequera/reenvio` + ruta larga, permiso `chequeras.envio.ejecutar`) y `POST /api/tesoreria/core/envio/chequera/auditoria/reenviar` delegan en `ReenviarChequeraService`: crea la solicitud si no existe, la reactiva si ya estaba enviada o agotó los intentos, refresca los códigos de barras con `UpdateBarrasUseCase` y publica por el método nuevo `EnvioChequeraGateway.enviarChequeraIndividual` ([EnvioReenvioController.java], [ReenviarChequeraService.java], [ReenviarChequeraUseCase.java], [EnvioReenvioRequest.java], [ReenvioChequeraRequest.java], [ReenvioChequeraResponse.java])
- **feat(usuarios/permisos)**: clave nueva `chequeras.auditoria.consultar` en `permisos.yaml`, separada de `chequeras.envio.ejecutar` para que ver la auditoría no habilite a reenviar ([permisos.yaml])
- La auditoría combina en una sola lectura la bitácora, el ledger, las tareas históricas de `MAILING` de los jobs sin bitácora, las confirmaciones de `chequera_message_check` agrupadas por día y las impresiones de `chequera_c_impresion`/`chequera_d_impresion`; el adaptador resuelve todo en bloque con consultas derivadas y sin N+1 ([JpaAuditoriaEnvioReaderAdapter.java], [JpaEnvioJobRepository.java], [JpaEnvioJobTareaRepository.java], [ChequeraMessageCheckRepository.kt], [ChequeraImpresionDetalleRepository.java])

### Changed

- `EnvioChequeraGateway.enviarChequera` pasa a devolver `EnvioPublicacion` (`ENCOLADA`, `YA_ENVIADA`, `EN_CURSO`); `EnvioChequerasService` registra las dos últimas como `OMITIDA` en lugar de dejar la tarea `ENCOLADA` esperando un acuse que nunca va a llegar ([EnvioPublicacion.java], [EnvioChequeraGateway.java], [EnvioChequeraGatewayAdapter.java], [EnvioChequerasService.java])
- `MailChequeraService` expone como `public` sus mensajes de respuesta (`MENSAJE_ENVIO`, `MENSAJE_YA_ENVIADA`, `MENSAJE_EN_CURSO`, `MENSAJE_SIN_CORREOS`) para que el adaptador distinga los resultados sin duplicar textos; `EnvioExceptionHandler` traduce el código nuevo `ENVIO_EN_CURSO` a `409` ([MailChequeraService.java], [EnvioExceptionHandler.java])
- La solicitud del ledger conserva su único registro por chequera: el reenvío limpia lock, error e intentos y mantiene `enviadoAt` como fecha del último envío; la bitácora es la que conserva el historial completo ([EnvioSolicitudService.java])
- Tests nuevos: `ReenviarChequeraServiceTest`, `JpaAuditoriaEnvioReaderAdapterTest`, `EnvioEventoRepositoryTest` y `EnvioReenvioControllerTest`; ampliados `EnvioChequerasServiceTest` y `EnvioSolicitudServiceTest`

### Notes

- **DDL externo** (`ddl-auto: none`): `docs/sql/V449__chequera_envio_evento.sql` crea `chequera_envio_evento` (con índices por chequera, solicitud y job) y, una sola vez, cierra como `OMITIDA`/`YA_ENVIADA` las tareas del masivo que quedaron `ENCOLADA` con el ledger ya `ENVIADO` ([V449__chequera_envio_evento.sql])
- Sin dependencias nuevas, sin `@Query`, sin `@RequestParam` y sin SQL escrito a mano en el código: las lecturas usan consultas derivadas y servicios de aplicación existentes. Todo lo nuevo es aditivo (slice de auditoría, bitácora, reenvío, permiso y tabla) y el ajuste del masivo sólo evita tareas colgadas ⇒ **minor** (`13.4.0` → `13.5.0`)
- Diagrama: `docs/hexagonal-chequeraEnvio.mmd` suma la bitácora, la auditoría y el reenvío, y el visor `docs/script.js` actualiza el título del módulo; el workflow `generate-docs.yml` descubre los `.mmd` por glob
- Verificación sin compilación, tests, builds ni linters por indicación del usuario: las pruebas fueron realizadas previamente por el usuario. El diagrama se validó por inspección contra el código y con las reglas de la skill de Mermaid (anotaciones y estereotipos con espacios, subgrafos no vacíos, genéricos con `~T~`)

> Based on `git diff HEAD` (staged, 2026-12-02): 47 archivos, +2085/−17 antes de esta documentación —slice de auditoría de envíos (`AuditoriaEnvioController`, `AuditoriaEnvioService`, `JpaAuditoriaEnvioReaderAdapter`), bitácora `chequera_envio_evento` (`EnvioEvento`, entidad, mapper, repositorio y adaptador), reenvío manual (`EnvioReenvioController`, `ReenviarChequeraService`, `enviarChequeraIndividual`), `EnvioPublicacion` en el gateway, ajuste de `EnvioChequerasService`, mensajes públicos de `MailChequeraService`, permiso `chequeras.auditoria.consultar`, SQL `V449` y cuatro suites de prueba nuevas más dos ampliadas—.

## [13.4.0] - 2026-12-01

### Added

- **feat(contable/asientoSueldos)**: slice nuevo **asiento de sueldos de haberes** (migración de `frmAsiento.frm` de bonos.vb6). `AsientoSueldosController` (`/asientoSueldos` + `/api/tesoreria/core/asientoSueldos`) expone `POST` (registrar o reemplazar), `GET /{fecha}/{orden}` y `DELETE /{fecha}/{orden}`. Escribe las líneas con `comprobanteId = 1` y la cabecera con el vínculo `Asiento de Sueldos MM/AAAA`; si no se indica número reserva el orden con `ReservarOrdenContableUseCase`, valida que las cuentas existan (`CuentaService.findAllByNumeroCuentaIn`) y devuelve `cuadra` como dato informativo —no bloquea un asiento descuadrado, igual que el formulario legacy—. Al reemplazar o eliminar borra sólo las líneas del comprobante de asiento y rechaza con `409 ORDEN_AJENO` un asiento de otro vínculo; acepta la cabecera `Registro de Asiento` que hubiera creado el asiento manual. Errores `SIN_LINEAS`/`LINEA_INVALIDA`/`CUENTA_INEXISTENTE` (`400`), `ASIENTO_INEXISTENTE` (`404`), `ORDEN_AJENO` y `AsientoConflictoException` (`409`). Sin `@RequierePermiso`: lo consume `haberes-core` por Feign y la autorización queda en el frontend de haberes ([AsientoSueldosController.java], [AsientoSueldosService.java], [AsientoSueldosException.java], [RegistrarAsientoSueldosUseCase.java], [EliminarAsientoSueldosUseCase.java], [ConsultarAsientoSueldosUseCase.java], [AsientoSueldosLinea.java], [AsientoSueldosResultado.java], [AsientoSueldosDtoMapper.java])
- **feat(contratados/ajuste)**: **ajuste masivo de cánones** (legacy `frmContratoAjustar`). `POST /api/tesoreria/core/contratotool/ajuste/preview` (vista previa, no persiste) y `POST .../ajuste` (aplica), ambos con el permiso `contratados.ajuste.ejecutar`, reciben `ContratoAjusteRequest{referencia, porcentaje}` y responden `ContratoAjusteResponse` con una fila por contrato (canon actual, canon sin ajuste y canon nuevo), totales antes/después y cantidad. La proyección replica la fórmula del legacy —`canonMensual = CLng(canonMensualSinAjuste × (1 + pct/100))`, redondeo `HALF_EVEN`— sobre `getContratosAjustables(referencia)` y sólo escribe el canon del contrato: los `contratoperiodo` ya generados no se recalculan ([ContratoToolController.java], [ContratoToolService.java], [AjusteContrato.java], [ContratoAjusteRequest.java], [ContratoAjusteResponse.java])
- **feat(contratados/rio)**: `GET /api/tesoreria/core/contratotool/rio/{referencia}` (permiso `contratados.ajuste.exportar`) genera la planilla XLSX **«Generar Río»** de alta de beneficiarios (legacy `frmContratoAjustar.cmdGenerar`) con los contratos vigentes a la fecha y las 24 columnas del export heredado (`NumeroDeEmpresa`…`Sede`). Resuelve persona, domicilio, provincia, tipo de documento y sede; usa calle por defecto cuando falta, la sucursal del banco por sede (`1 → 467`, `2 → 262`) y el CUIT resuelto **sólo para el archivo**. Un contrato sin persona, domicilio o provincia no genera fila, como el INNER JOIN del legacy ([ContratoRioService.java], [CuitTool.java])
- **feat(contratados/santander)**: **archivo Santander de contratados** (legacy `frmGenSantander` + `clsCtlAcreditacion.generateFileSantanderAll`). `GET .../contratotool/acreditacion/preview/{fecha}/{envio}/{anho}/{mes}` (vista previa sin persistir) y `POST .../acreditacion/generar/...` (emite y marca), con el permiso `contratados.santander.generar`; `DELETE .../acreditacion/{fecha}/{envio}` (permiso `contratados.santander.anular`) restituye `pendiente = 1` y limpia acreditación y envío. Recorre las personas con CBU Santander (`072`), suma sus facturas pendientes y rechaza con motivo explícito («Factura excluida», «Sin importe pendiente», «CBU no Santander», «CUIT inválido», «CBU inválido»); la delegación de beneficiario reemplaza nombre, CUIT, CBU y número de beneficiario del archivo. Al generar, todas las facturas pendientes de la persona quedan `pendiente = 0` con acreditación, envío y el CBU de la persona (quirk del legacy, respetado) ([ContratoAcreditacionService.java], [ContratoAcreditacion.java], [SantanderContratosLayout.java])
- **feat(contratados/envios)**: `GET /api/tesoreria/core/contratofactura/envios/{desde}/{hasta}` (permiso `contratados.factura.consultar`) devuelve `ContratoEnvioResumen` —acreditación, envío, cantidad de facturas y total acreditado— con Criteria y proyección de tupla en `ContratoEnvioRepositoryCustomImpl` (equivalente a la vista legacy `vw_contEnvios`, sin SQL escrito a mano); `GET .../contratofactura/envio/{fecha}/{envio}` (mismo permiso) lista las facturas de un envío y `ContratoFacturaService.findAllPendiente` se apoya en el derivado nuevo `findAllByPendiente` ([ContratoFacturaController.java], [ContratoFacturaService.java], [ContratoFacturaRepository.java], [ContratoEnvioRepositoryCustom.java], [ContratoEnvioRepositoryCustomImpl.java], [ContratoEnvioResumen.java])
- **feat(contratos/contrato)**: `GET /contrato/facultad/{facultadId}/{geograficaId}` (también por la ruta larga) lista los contratos de una facultad y sede con `ContratoResponse` ([ContratoController.java])
- **feat(hexagonal/comprobante)**: `GET /comprobante/tipoTransaccion/{tipoTransaccionId}` (también por la ruta larga) devuelve los comprobantes del tipo de transacción **sin orden de pago**, con paridad con `fillComboFacturasTipo(combo, 3, 2)` del legacy para la carga de facturas de contratados ([ComprobanteController.java], [ComprobanteService.java])
- **feat(usuarios/permisos)**: diez claves nuevas `contratados.*` en `permisos.yaml` (`contrato.consultar`/`.editar`, `ajuste.ejecutar`/`.exportar`, `planilla.descargar`, `factura.consultar`/`.editar`, `excluidos.editar`, `santander.generar`/`.anular`) y rol semilla `OPERADOR_CONTRATOS` en `roles.yaml` con `contratados.*`. `docs/sql/V448__contratados_permisos.sql` es el camino offline equivalente (permisos, rol y matriz `rol_permiso`, idempotente). El comentario de `roles.yaml` aclara que la semilla offline puede vivir en el script del módulo y no sólo en `V424` ([permisos.yaml], [roles.yaml], [docs/sql/V448__contratados_permisos.sql])
- **Soporte de utilidades para archivos bancarios de contratados**: `CuitTool` normaliza el CUIT a 11 dígitos, lo valida y lo genera con documento y sexo **sin** escribir el dato de la persona; `SantanderContratosLayout` arma las líneas de 650 caracteres del producto `013` (acuerdo `01`, forma de pago `50`, CRLF y windows-1252) con cabecera, detalle y trailer ([CuitTool.java], [SantanderContratosLayout.java])

### Changed

- **fix(contratos/contrato)**: `JpaContratoRepositoryAdapter.update` pasa a hacer **merge** contra la entidad vigente: un campo nulo en el request conserva el valor actual en lugar de blanquearlo, así un `PUT` parcial ya no borra importes, letras, `ajuste` ni `hasta`. Además `ContratoToolService.saveContrato` tolera `canonMensualSinAjuste` nulo y lo completa con el canon ([JpaContratoRepositoryAdapter.java], [ContratoToolService.java])
- Tests nuevos: `AsientoSueldosServiceTest`, `AsientoSueldosControllerTest`, `CuitToolTest`, `SantanderContratosLayoutTest`, y `ContratoToolControllerTest`/`ContratoToolServiceTest` ampliados con el ajuste, el archivo Santander y la planilla Río

### Notes

- **DDL externo** (`ddl-auto: none`): **sin cambios de esquema**. `V448` es un script de **datos de catálogo** (permisos, rol y matriz `rol_permiso`), idempotente y opcional si se deja correr el sync de manifiestos al arrancar.
- Las claves `contratados.contrato.consultar`/`.editar`, `contratados.planilla.descargar`, `contratados.factura.editar` y `contratados.excluidos.editar` quedan declaradas en el catálogo para la app de Gestión; los endpoints de core que sí gatean son `contratados.ajuste.ejecutar`, `contratados.ajuste.exportar`, `contratados.factura.consultar` y `contratados.santander.generar`/`.anular`. El gating sigue siendo opt-in con `APP_PERMISSIONS_ENFORCE` e identidad transitoria por `X-User-Id`, y los endpoints legacy no cambian.
- Sin dependencias nuevas, sin `@Query`, sin `@RequestParam` y sin SQL escrito a mano: el resumen de envíos se resuelve con Criteria y proyección de tupla, y el resto con consultas derivadas y servicios de aplicación existentes. Todo lo nuevo es aditivo (slice, rutas, modelos de lectura, permisos y rol) y el único cambio de comportamiento es el merge del adapter, que **relaja** la pérdida de datos ⇒ **minor** (`13.3.0` → `13.4.0`).
- Diagramas: nuevos `docs/hexagonal-asientoSueldos.mmd` y `docs/hexagonal-contratados.mmd` (ajuste, planilla Río y archivo Santander), registrados en el visor `docs/script.js`; `docs/hexagonal-contrato.mmd` suma el modelo `AjusteContrato`. El workflow `generate-docs.yml` descubre los `.mmd` por glob.
- Verificación sin compilación, tests, builds ni linters por indicación del usuario: las pruebas fueron realizadas previamente por el usuario. Los diagramas nuevos y el de contrato se validaron con el `mmdc` ya instalado en el entorno (sin instalar ni compilar el proyecto) y con las reglas de la skill de Mermaid (anotaciones y estereotipos con espacios, subgrafos no vacíos, genéricos con `~T~`).

> Based on `git diff HEAD` (staged, 2026-12-01): 42 archivos, +2293/−12 antes de esta documentación —slice nuevo `contable/asientoSueldos`, ajuste masivo de cánones y planilla Río en `ContratoToolService`, archivo Santander en `ContratoAcreditacionService`, `CuitTool`/`SantanderContratosLayout`, consultas de envíos y facturas en `contratofactura`, `findAllByFacultad` en `contrato`, consulta de comprobantes por tipo de transacción, merge en `JpaContratoRepositoryAdapter`, `permisos.yaml`/`roles.yaml`, SQL `V448` y seis suites de prueba nuevas o ampliadas—.

## [13.3.0] - 2026-12-01

### Added

- **feat(chequera/consultas)**: slice nuevo **consultas y reportes de chequeras**. `ConsultaReporteController` (`/api/tesoreria/core/consultas`, sólo ruta larga) devuelve el modelo genérico `ConsultaReporte` (título, columnas y filas ya formateadas) y su versión `/xlsx` (Apache POI sobre `path.files`, servida con `Tool.generateFile`) ([ConsultaReporteController.java], [ConsultaReporte.java], [ConsultaReporteXlsxService.java], [ConsultaReporteUtil.java])
- `GET /morosidad/mensual/{facultadId}/{lectivoId}/{anho}/{mes}/{plazo}` y `GET /morosidad/global/{facultadId}/{lectivoId}/{plazo}` (permiso `chequeras.consultas.morosidad`): cuotas impagas y no dadas de baja de la vista `ChequeraCuotaDeuda` con `vencimiento1 <= hoy - plazo` e `importe1 > 0`; el mensual acota por mes/año y el global no. Columnas Facultad, Lectivo, Sede, Tipo, Documento, Apellido/Nombre, Chequera, Cuota, Vencimiento, Días de mora e Importe, con fila `TOTAL` ([MorosidadUseCaseImpl.java])
- `GET /chequeras/carrera/{lectivoId}/{geograficaId}` (permiso `chequeras.consultas.porCarrera`), `GET /chequeras/bajas-carrera/{lectivoId}/{geograficaId}` (permiso `chequeras.consultas.bajasCarrera`) y `GET /chequeras/curso/{lectivoId}` (permiso `chequeras.consultas.porCurso`): chequeras de **grado** (clase de chequera con `grado = 1`) por facultad y sede, o por lectivo completo en el caso de curso; resuelven nombres de facultad, sede, lectivo, tipo, plan, carrera y persona en bloque (sin N+1) y las bajas se cruzan por `chequeraId` con la proyección `BajaReporteProjection` (fecha de baja, observaciones y egresado) ([ChequerasConsultasUseCaseImpl.java], [ChequeraSerieReporte.java], [BajaReporteProjection.java])
- `GET /deudores/periodo/{anho}/{mes}/{geograficaId}/{detalle}` (permiso `chequeras.consultas.deudoresPeriodo`): deudores de un período por sede, en **detalle** (una fila por cuota, con vencimiento e importe) o **resumen** (una fila por chequera con cantidad de cuotas impagas e importe total); ambos con fila `TOTAL` ([DeudoresPeriodoUseCaseImpl.java])
- **feat(personas/persona)**: consultas de **alumnos sin chequera** y **deudores**. `PendienteChequeraController` (`/api/tesoreria/core/persona/pendientes`) expone `GET /grado/{facultadId}/{lectivoId}/{geograficaId}/{curso}` (permiso `chequeras.pendientes.grado`), que parte de las inscripciones de la facultad (`findAllByCursoSinProvisoria`), descarta a quienes ya tienen chequera y a los legajos de intercambio, y devuelve plan, carrera, curso y observaciones; y `GET /preuniversitario/{facultadId}/{lectivoId}/{geograficaId}` (permiso `chequeras.pendientes.preuniversitario`) con la misma lógica sobre las preinscripciones. `DeudorChequeraController` (`/api/tesoreria/core/persona/deudores`) expone `GET /detalle/{facultadId}/{lectivoId}/{geograficaId}/{cuotas}/tipo/{tipoChequeraId}` (permiso `chequeras.consultas.deudores`): una sola consulta de cuotas vencidas para toda la facultad/lectivo/sede, filtro por alternativa de la serie, mínimo de cuotas y suma de la deuda por chequera ([PendienteChequeraController.java], [DeudorChequeraController.java], [FindPendientesGradoUseCaseImpl.java], [FindPendientesPreuniversitarioUseCaseImpl.java], [FindDeudoresDetalleUseCaseImpl.java], [PendienteChequera.java], [DeudorChequera.java])
- **feat(chequera/chequeraPago)**: `GET /chequeraPago/planilla/facultad/{facultadId}/tipoChequera/{tipoChequeraId}/lectivo/{lectivoId}/geografica/{geograficaId}` (también por la ruta corta) devuelve `ChequeraPagoPlanilla`, una fila plana por pago con nombres de facultad, tipo, lectivo y sede, persona, documento, mes/año, fecha, importe, tipo de pago y correos institucional/personal, sin serializar el grafo completo de la entidad; `geograficaId` nulo o `<= 0` significa todas las sedes. Las dos consultas derivadas nuevas llevan `@EntityGraph` para evitar el N+1 ([ChequeraPagoController.java], [FindPagosPlanillaUseCase.java], [FindPagosPlanillaUseCaseImpl.java], [ChequeraPagoPlanilla.java], [JpaChequeraPagoRepository.java], [JpaChequeraPagoRepositoryAdapter.java])
- **feat(chequera/estadoChequera)**: `POST /chequera/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/recalcularPagado` (permiso `chequeras.modificar`, validado con `SedeAccessValidator.validarChequera`) recalcula el `pagado` de las cuotas y los totales a partir de los pagos registrados, con paridad con «Recalcular Pagado» del legacy (`clsCtlChequera.recalculatePago`): agrupa por cuota, ejecuta `marcarPago` una vez por cuota afectada dentro de una transacción y responde `RecalcularPagadoResponse` con la cantidad recalculada; no crea ni borra pagos ([RecalcularPagadoUseCase.java], [RecalcularPagadoUseCaseImpl.java], [EstadoChequeraController.java], [RecalcularPagadoResponse.java])
- **feat(chequera/envio)**: **bandeja de control de envíos**. `EnvioBandejaController` (`/envio/chequera/bandeja` + `/api/tesoreria/core/envio/chequera/bandeja`) expone `POST /resumen` (contadores por facultad y sede: total, enviadas, pendientes, sin correo, fallidas, omitidas, último envío y job activo) y `POST /items` (detalle paginado en el servidor con estado `ENVIADA`/`PENDIENTE`/`FALLIDA`/`OMITIDA`, motivo, fecha, origen, intentos y último error), ambos con el permiso `chequeras.envio.consultar`. Combina `vw_chequera_alta` (`enviado` como fuente de verdad, incluidos los históricos) con `chequera_envio_solicitud` y el job activo del alcance, con Criteria y proyección de tupla; sin DDL nuevo ([EnvioBandejaController.java], [ConsultarBandejaEnvioUseCase.java], [EnvioBandejaReader.java], [BandejaEnvioService.java], [JpaEnvioBandejaReaderAdapter.java], [EnvioBandejaEstado.java], [EnvioBandejaFiltro.java], [EnvioBandejaItem.java], [EnvioBandejaPagina.java], [EnvioBandejaResumen.java], [BandejaEnvioDtoMapper.java])
- **feat(configuration/security)**: `SedeAccessValidator.resolverGeografica(userId, geograficaSolicitada)`: un usuario que opera sobre cualquier sede conserva la sede pedida (`null` = todas) y el resto queda acotado a la suya, con `403` si pide otra. Lo usa la bandeja de envíos; el resto de los endpoints nuevos con sede usan `validarGeografica` ([SedeAccessValidator.java])
- **feat(chequera/chequeraCuota)**: puerto `FindDebidasByFacultadAndLectivoAndGeograficaUseCase` y método `ChequeraCuotaService.findAllDebidasByFacultadAndLectivoAndGeografica`, sobre dos consultas derivadas nuevas de `ChequeraCuotaRepository`/`JpaChequeraCuotaRepository` (con y sin tipo de chequera) que alimentan el listado de deudores sin N+1 por chequera ([FindDebidasByFacultadAndLectivoAndGeograficaUseCase.java], [FindDebidasByFacultadAndLectivoAndGeograficaUseCaseImpl.java], [ChequeraCuotaService.java], [ChequeraCuotaRepository.java], [JpaChequeraCuotaRepositoryAdapter.java], [JpaChequeraCuotaRepository.java])
- **Soporte de persistencia para reportes**: modelos planos `ChequeraSerieDeudor` y `ChequeraSerieReporte` con las proyecciones `ChequeraSerieDeudorProjection`/`ChequeraSerieReporteProjection`, consultas derivadas en `JpaChequeraSerieRepository` y `GetChequeraSerieByFacultadUseCase.getAllDeudores`/`getAllReporteByLectivoAndGeografica`/`getAllReporteByLectivo`; `BajaService.findReporteByLectivoAndGeografica` sobre el derivado nuevo `findReporteByLectivoIdAndChequeraSerieGeograficaId` y `findAllByLectivoIdAndChequeraSerieGeograficaId` de `JpaBajaRepository`; `ChequeraCuotaDeudaRepository` suma tres consultas derivadas con `@EntityGraph` de seis asociaciones para morosidad y deudores por período ([ChequeraSerieDeudor.java], [ChequeraSerieReporte.java], [ChequeraSerieDeudorProjection.java], [ChequeraSerieReporteProjection.java], [JpaChequeraSerieRepository.java], [JpaChequeraSerieRepositoryAdapter.java], [GetChequeraSerieByFacultadUseCase.java], [BajaService.java], [JpaBajaRepository.java], [ChequeraCuotaDeudaRepository.java])
- **feat(usuarios/permisos)**: diez claves nuevas de catálogo en `permisos.yaml` —`chequeras.pendientes.grado`, `chequeras.pendientes.preuniversitario`, `chequeras.consultas.emitidas`, `chequeras.consultas.registroPagos`, `chequeras.consultas.deudores`, `chequeras.consultas.morosidad`, `chequeras.consultas.porCarrera`, `chequeras.consultas.bajasCarrera`, `chequeras.consultas.porCurso`, `chequeras.consultas.deudoresPeriodo`— y `contable.mayor.consultar`, que el rol semilla `OPERADOR_SEDE` recibe en `roles.yaml`. `docs/sql/V444`–`V447` son el camino offline equivalente (sólo datos de catálogo; `V447` también asigna el permiso al rol) ([permisos.yaml], [roles.yaml], [docs/sql/V444__chequeras_pendientes_permisos.sql], [docs/sql/V445__chequeras_consultas_sede_permisos.sql], [docs/sql/V446__chequeras_consultas_complejas_permisos.sql], [docs/sql/V447__contable_mayor_permiso.sql])

### Changed

- `EnvioExceptionHandler` traduce el código nuevo `ENVIO_FILTRO_INVALIDO` a `400` (el resto de los códigos del envío conservan su estado) ([EnvioExceptionHandler.java])
- Las consultas de chequeras, deudores, pendientes y la bandeja de envíos acotan la sede server-side con `SedeAccessValidator`; los endpoints legacy no cambian y el gating sigue siendo opt-in con `APP_PERMISSIONS_ENFORCE` e identidad transitoria por `X-User-Id`
- Tests nuevos: `JpaChequeraPagoRepositoryAdapterPlanillaTest`, `BandejaEnvioServiceTest`, `EnvioBandejaControllerTest`, `RecalcularPagadoUseCaseImplTest`, `DeudoresPeriodoUseCaseImplTest`, `MorosidadUseCaseImplTest`, `FindDeudoresDetalleUseCaseImplTest`, `FindPendientesGradoUseCaseImplTest`, `FindPendientesPreuniversitarioUseCaseImplTest`, y `EstadoChequeraControllerTest` ampliado con el recálculo

### Notes

- **DDL externo** (`ddl-auto: none`): **sin cambios de esquema**. `V444`–`V447` son scripts de **datos de catálogo** (permisos y una asignación al rol `OPERADOR_SEDE`), idempotentes y opcionales si se deja correr el sync de manifiestos al arrancar.
- Las claves `chequeras.consultas.emitidas`, `chequeras.consultas.registroPagos` y `contable.mayor.consultar` quedan declaradas en el catálogo para la app Sede, pero **ningún endpoint de core las lee todavía** (el registro de pagos se sirve por `/chequeraPago/planilla/...` sin gating). Las claves que sí gatean endpoints nuevos son `chequeras.consultas.*`, `chequeras.pendientes.*` y `chequeras.modificar` (reutilizada en el recálculo).
- Sin dependencias nuevas, sin `@Query`, sin `@RequestParam` y sin SQL escrito a mano: todo se resuelve con consultas derivadas, `@EntityGraph`, Criteria con proyección de tupla y servicios de aplicación existentes. Todo lo nuevo es aditivo (slices, rutas, modelos de lectura, permisos y consultas) ⇒ **minor** (`13.2.0` → `13.3.0`).
- Diagramas: nuevo `docs/hexagonal-consultas.mmd`; actualizados `docs/hexagonal-chequeraEnvio.mmd` (bandeja), `docs/hexagonal-chequeraCuota.mmd`, `docs/hexagonal-chequeraPago.mmd` (planilla), `docs/hexagonal-chequeraSerie.mmd` (proyecciones de reporte y deudor), `docs/hexagonal-estadoChequera.mmd` (recálculo) y `docs/hexagonal-baja.mmd` (proyección de bajas) y `docs/hexagonal-persona.mmd` (pendientes y deudores). El visor `docs/script.js` registra el diagrama nuevo y el workflow `generate-docs.yml` descubre los `.mmd` por glob.
- Verificación sin compilación, tests, builds ni linters por indicación del usuario: las pruebas fueron realizadas previamente por el usuario. Los diagramas se validaron por inspección contra el código y con las reglas de la skill de Mermaid (anotaciones con espacios, namespaces no vacíos, genéricos con `~T~`); no se ejecutó `mmdc`.

> Based on `git diff HEAD` (staged, 2026-12-01): 92 archivos, +4178/−1 antes de esta documentación —slice nuevo `consultas` (controller, tres casos de uso, `ConsultaReporte`, exportador XLSX), consultas de pendientes y deudores en `personas/persona`, planilla de `chequera/chequeraPago`, `recalcularPagado` en `chequera/estadoChequera`, bandeja en `chequera/envio`, `resolverGeografica` en `SedeAccessValidator`, consultas derivadas y proyecciones en `chequeraCuota`/`chequeraSerie`/`baja`/`ChequeraCuotaDeudaRepository`, `permisos.yaml`/`roles.yaml`, SQL `V444`–`V447` y nueve suites de prueba nuevas más una ampliada—.

## [13.2.0] - 2026-11-30

### Added

- **feat(chequera/reemplazo)**: nuevo slice **reemplazo de chequeras** para la app Sede. `ChequeraReemplazoController` (`/api/tesoreria/core/chequera/reemplazo`, ruta larga) expone `POST` (permiso `chequeras.reemplazo.ejecutar`, `204`), que copia la chequera de origen completa —serie, totales, alternativas, cuotas y pagos— a las tablas `*_reemplazo`, marca `chequera_serie_control.reemplazada = 1` con la chequera de destino y borra las filas reales **sin** marcarla eliminada; `POST /deshacer/{chequeraReemplazoId}` (permiso `chequeras.reemplazo.deshacer`, `204`) restaura la chequera desde las tablas de reemplazo y deja el control en `reemplazada = 0` sin destino; y `GET /reemplazadas/{personaId}/{documentoId}/{lectivoId}` (permiso `chequeras.reemplazo.consultar`) devuelve los reemplazos de la persona en el lectivo ([ChequeraReemplazoController.java], [ChequeraReemplazoService.java], [ChequeraReemplazoStore.java], [ReemplazoChequeraRequest.java], [ChequeraReemplazadaResponse.java], [ChequeraAlternativaReemplazoEntity.java], [JpaChequeraAlternativaReemplazoRepository.java])
- Validaciones del reemplazo: origen y destino deben ser chequeras distintas, de la **misma persona** y del **mismo lectivo** (`400 ReemplazoInvalidoException`), el origen no puede estar ya reemplazado (`409 ChequeraYaReemplazadaException`), un reemplazo inexistente responde `404` (`ChequeraReemplazoException`) y una chequera inexistente `404` (`ChequeraSerieException`) ([ChequeraReemplazoService.java], [ChequeraReemplazoException.java], [ChequeraYaReemplazadaException.java], [ReemplazoInvalidoException.java])
- **feat(chequera/eliminacion)**: nuevo slice **eliminación y desasignación de chequeras**. `ChequeraEliminacionController` (`/api/tesoreria/core/chequera`) expone `DELETE /eliminar/{facultadId}/{tipoChequeraId}/{chequeraSerieId}` (permiso `chequeras.eliminar`, `204`), que elimina la chequera sólo si **no tiene pagos** (`409 ChequeraConPagosException`) y conserva el flujo legacy de `chequera_serie_control`; y `POST /desasignar/{facultadId}/{tipoChequeraId}/{chequeraSerieId}` (permiso `chequeras.modificar`, `204`), que deja `personaId` en `0` y `documentoId` en `0` aunque la chequera tenga pagos, como el legacy ([ChequeraEliminacionController.java], [ChequeraEliminacionService.java], [EliminarChequeraUseCaseImpl.java], [DesasignarChequeraUseCaseImpl.java], [EliminarChequeraUseCase.java], [DesasignarChequeraUseCase.java], [ChequeraConPagosException.java])
- **feat(configuration/security)**: `SedeAccessValidator`, validación server-side de sede para endpoints **nuevos**. Resuelve la identidad con el header transitorio `X-User-Id` (el mismo del PEP de permisos): un administrador o un usuario con `geograficaId` `0`/`1` (central) opera sobre cualquier sede; el resto sólo si la `geograficaId` de la chequera (o la sede pedida) coincide con la suya, si no responde `403`; sin identidad o usuario inexistente también `403`. Los endpoints legacy no lo usan ([SedeAccessValidator.java], [ChequeraEliminacionController.java], [ChequeraReemplazoController.java])
- **feat(chequera/chequeraPago)**: puerto `ExistsPagosByChequeraUseCase`, implementación y método `ChequeraPagoService.tienePagos`, sobre el derivado `existsByFacultadIdAndTipoChequeraIdAndChequeraSerieId` del repositorio JPA y el `existsByChequera` del puerto de salida. Es la condición que bloquea la eliminación ([ExistsPagosByChequeraUseCase.java], [ExistsPagosByChequeraUseCaseImpl.java], [ChequeraPagoService.java], [ChequeraPagoRepository.java], [JpaChequeraPagoRepository.java], [JpaChequeraPagoRepositoryAdapter.java])
- **feat(usuarios/roles)**: rol semilla `OPERADOR_SEDE` en `roles.yaml` (chequeras completas, facturas de compras, asignación de costos y consulta/anulación de órdenes de pago) y claves nuevas de catálogo en `permisos.yaml`: `chequeras.estado.consultar`, `chequeras.porPersona.consultar`, `chequeras.estadoSinPersona.consultar`, `chequeras.reemplazo.consultar`, `chequeras.reemplazo.ejecutar` y `chequeras.reemplazo.deshacer` ([roles.yaml], [permisos.yaml])
- **Scripts SQL de catálogo** (sin cambios de esquema): `V440__rol_operador_sede.sql` crea el rol `OPERADOR_SEDE` y su matriz `rol_permiso` por comodines; `V441__chequeras_estado_consultar.sql`, `V442__chequeras_sede_consultas_permisos.sql` y `V443__chequeras_reemplazo_permisos.sql` insertan los permisos nuevos con `ON DUPLICATE KEY UPDATE`. Son el camino offline equivalente al sync de `roles.yaml`/`permisos.yaml` ([docs/sql/V440__rol_operador_sede.sql], [docs/sql/V441__chequeras_estado_consultar.sql], [docs/sql/V442__chequeras_sede_consultas_permisos.sql], [docs/sql/V443__chequeras_reemplazo_permisos.sql])
- **Soporte de persistencia**: consultas derivadas nuevas en `ChequeraSerieReemplazoRepository`, `ChequeraCuotaReemplazoRepository`, `ChequeraPagoReemplazoRepository`, `JpaReemplazoTotalRepository` y `ChequeraAlternativaRepository` (listado y baja por chequera), y `ChequeraAlternativaService.findAllByChequera`; `ChequeraSerieReemplazo.fecha` toma `OffsetDateTime.now()` por defecto ([ChequeraSerieReemplazoRepository.kt], [ChequeraCuotaReemplazoRepository.kt], [ChequeraPagoReemplazoRepository.java], [JpaReemplazoTotalRepository.java], [ChequeraAlternativaRepository.java], [ChequeraAlternativaService.java], [ChequeraSerieReemplazo.kt])

### Changed

- El facade legacy `ChequeraService` extrae `deleteRowsByChequera` (asientos de pago, pagos, cuotas, alternativas, totales y serie, sin tocar `chequera_serie_control` ni marcar eliminada). `deleteByChequera` lo reutiliza y conserva su comportamiento; el reemplazo usa el método nuevo para poder restaurar la chequera ([ChequeraService.java])
- Tests: `src/test/resources/application.yml` desactiva `app.roles.manifest-sync` (el sync de roles depende del catálogo de permisos, que ya estaba apagado en tests); los manifiestos se prueban con sus propios tests ([application.yml])

### Fixed

- **fix(chequera/emision)**: la emisión ya no falla con `SIN_CURSO` cuando no se puede determinar el curso. Resuelve el curso del borrador, si no de la serie existente y si no de la inscripción de la facultad; si no hay dato persiste `0`, igual que el legacy (alumno que no cursa materias), en lugar de bloquear la emisión ([EmisionChequeraService.java])

### Notes

- **DDL externo** (`ddl-auto: none`): no hay tablas nuevas ni columnas nuevas. `V440`–`V443` son scripts de **datos de catálogo** (rol y permisos), idempotentes y opcionales si se deja correr el sync de manifiestos al arrancar. El reemplazo usa las tablas `*_reemplazo` existentes (`chequera_serie_reemplazo`, `chequera_cuota_reemplazo`, `chequera_pago_reemplazo`, `chequera_total_reemplazo` y `chequera_alternativa_reemplazo`).
- Las claves `chequeras.estado.consultar`, `chequeras.porPersona.consultar` y `chequeras.estadoSinPersona.consultar` quedan declaradas en el catálogo para las consultas de la app Sede, pero **ningún endpoint de core** las lee todavía (las que aplican a endpoints nuevos son `chequeras.reemplazo.*`, `chequeras.eliminar` y `chequeras.modificar`). Al ser endpoints nuevos, el gating sigue siendo opt-in con `APP_PERMISSIONS_ENFORCE` y la identidad transitoria por `X-User-Id`; los endpoints legacy no cambian.
- Sin dependencias nuevas y sin `@Query` ni `@RequestParam` nuevos. Todo lo nuevo es aditivo (slices, rutas, puertos, permisos, rol y scripts de catálogo) y el curso `0` de la emisión **relaja** una validación previa ⇒ **minor** (`13.1.0` → `13.2.0`).
- Diagramas: nuevos `docs/hexagonal-chequeraReemplazo.mmd` y `docs/hexagonal-chequeraEliminacion.mmd` (ambos registrados en el visor `docs/script.js`), `docs/hexagonal-chequeraPago.mmd` actualizado con `existsByChequera`/`tienePagos`, y `docs/sequence-reemplazo-chequera.mmd` reescrito con el flujo real (antes describía un controller inexistente). El workflow `generate-docs.yml` descubre los `.mmd` por glob, así que no requiere lista explícita.
- Verificación sin compilación, tests ni builds por indicación del usuario: las pruebas fueron realizadas previamente por el usuario. Los diagramas se validaron por inspección contra el código (no se ejecutó `mmdc`).

> Based on `git diff HEAD` (staged, 2026-11-30): 48 archivos, +2246/−31 antes de esta documentación —slices nuevos `chequera/reemplazo` y `chequera/eliminacion`, `SedeAccessValidator`, `existsByChequera` en `chequera/chequeraPago`, extracción `deleteRowsByChequera` en el facade legacy, curso `0` en `chequera/emision`, `permisos.yaml`/`roles.yaml`, SQL `V440`–`V443` y sus suites de prueba—.

## [13.1.0] - 2026-11-29

### Added

- **feat(chequera/proceso)**: nuevo slice **proceso encadenado «emitir borradores y enviar»** por lote. `ProcesoChequeraController` (`/proceso/chequera` + `/api/tesoreria/core/proceso/chequera`) expone `POST /procesos` (`202`, crea **un proceso por cada par facultad + sede** del pedido, deduplicado), `GET /procesos/pendientes`, `GET /procesos/lectivo/{lectivoId}` (últimos 50 del lectivo, incluidos los finalizados), `GET /procesos/{procesoId}` (proceso + estado resumido de sus tres jobs hijos), `POST /procesos/{procesoId}/cancelar` y `POST /procesos/{procesoId}/reanudar`. El pedido (`ProcesoRequest`: `lectivoId`, `pares[{facultadId, geograficaId}]`, `claseChequeraId` opcional, `soloNoEnviadas` —default `true`—, `codigoBarras` —default `false`— y `origen` —default `ENVIO`—) se valida con `422 PROCESO_FILTRO_INCOMPLETO`, sólo admite las clases de chequera 2 y 5 que publica `vw_chequera_alta` (`422 PROCESO_CLASE_NO_ENVIABLE`) y rechaza un alcance ocupado con `409 PROCESO_ALCANCE_EN_CURSO`; también `404 PROCESO_INEXISTENTE`, `409 PROCESO_NO_CANCELABLE` y `409 PROCESO_NO_REANUDABLE`, con cuerpo `{codigo, mensaje}` ([ProcesoChequeraController.java], [ProcesoChequeraUseCase.java], [ProcesoChequeraService.java], [ProcesoRequest.java], [ProcesoResponse.java], [ProcesoDetalleResponse.java], [ProcesoDtoMapper.java], [ProcesoExceptionHandler.java])
- **feat(chequera/proceso)**: `ProcesoChequeraWorker` avanza el encadenado **sin ejecutar el trabajo**: crea los jobs hijos existentes y hace polling de su cabecera. `PENDIENTE` → crea el job de emisión directa (`GeneracionBorradoresUseCase.iniciarEmisionDirectaInterna`, con `soloClasesEnviables` cuando no se eligió clase); `EMITIENDO` → espera el job y, si no emitió ningún borrador, termina sin enviar; `EXTENDIENDO` → crea el job `EXTENDER_DEBITOS` (`EnvioMasivoUseCase.iniciarInterno`); `ENVIANDO` → crea el `MAILING` respetando `mailing-max-concurrentes` (las demás esperan al siguiente tick). Los jobs sin tareas terminan el proceso como completado (`ENVIO_SIN_TAREAS`) y un `GENERACION_SIN_BORRADORES` con emisiones previas avanza a débitos. Estados `PENDIENTE`/`EMITIENDO`/`EXTENDIENDO`/`ENVIANDO`/`COMPLETADO`/`CANCELADO`/`ERROR`; cancelar cancela los hijos, cierra el proceso y libera el alcance; reanudar sólo desde un estado terminal y reinicia los jobs de débitos/mailing. Tareas programadas con defaults en código: despacho `tesoreria.chequera-proceso.delay-ms` (3000), limpieza de bloqueos huérfanos `limpieza-ms` (300000) y purga diaria a las 04:40 de los finalizados con más de `retention-days` (30) ([ProcesoChequeraWorker.java], [ProcesoEstado.java], [ProcesoOrigen.java], [FiltroProceso.java], [ParAlcance.java])
- **feat(chequera/alcance)**: **bloqueo por alcance** (lectivo + facultad + sede) en la tabla nueva `chequera_alcance_lock` (`UNIQUE (lectivo_id, facultad_id, geografica_id)`). `AlcanceLockService` toma el bloqueo con `tipo` `GENERACION`/`ENVIO`/`PROCESO`, `ref_id` y login; los jobs lo liberan al completar, cancelar o fallar sólo si son sus dueños (`liberarSiCorresponde`, que ignora un bloqueo de tipo `PROCESO`), mientras que el proceso combinado lo conserva durante sus tres fases y lo libera al terminar. Dos alcances distintos corren en paralelo; el mismo alcance queda serializado entre generación, envío y proceso ([AlcanceLockService.java], [AlcanceChequera.java], [AlcanceLock.java], [AlcanceLockRepository.java], [JpaAlcanceLockRepositoryAdapter.java], [AlcanceLockEntity.java])
- **Job persistido** `chequera_proceso` (`docs/sql/V439__chequera_proceso.sql`, idempotente): lectivo/facultad/sede, clase, origen, flags de envío, estado, los tres `job_*_id`, contadores de emisión (`total_borradores`, `emitidas_ok/omitidas/error`), de débitos (`debitos_ok/error`) y de envío (`enviadas_ok/omitidas/error`), usuario, `heartbeat`, `iniciado`/`finalizado` y `mensaje` ([ProcesoChequeraEntity.java], [JpaProcesoChequeraRepositoryAdapter.java], [docs/sql/V439__chequera_proceso.sql])
- **Permisos nuevos** de catálogo: `chequeras.proceso.consultar` y `chequeras.proceso.ejecutar` en `permisos.yaml`; `POST` (iniciar, cancelar, reanudar) exige `ejecutar` y las consultas `consultar` ([permisos.yaml], [ProcesoChequeraController.java])
- **Puertos y consultas de apoyo**: `GeneracionBorradoresUseCase.resumen` y `EnvioMasivoUseCase.resumen` (cabecera del job sin tareas para polling liviano), `EnvioMasivoUseCase.contarMailingsActivos` sobre el derivado `countByOperacionAndEstadoIn` y `IncompletasJobRepository.findActivoByEtapaAndAlcance` ([GeneracionBorradoresUseCase.java], [EnvioMasivoUseCase.java], [JpaEnvioJobRepository.java], [IncompletasJobRepository.java])

### Changed

- La exclusividad de los trabajos masivos deja de ser global y pasa a ser **por alcance**: la generación de borradores, la reparación de incompletas y el envío ya no rechazan porque exista otro job activo en el sistema, sino porque el mismo lectivo + facultad + sede esté ocupado. La comprobación previa devuelve `409` con los códigos nuevos `GENERACION_ALCANCE_EN_CURSO` y `ENVIO_ALCANCE_EN_CURSO`, y la garantía real es la unicidad de `chequera_alcance_lock` (una violación de integridad al insertar se traduce al mismo `409`) ([GeneracionBorradoresFacade.java], [IncompletasChequerasFacade.java], [EnvioMasivoFacade.java], [EmisionExceptionHandler.java], [EnvioExceptionHandler.java])
- Los servicios de los jobs liberan el bloqueo del alcance al completar, cancelar o marcar error (`GeneracionJobService` y `EnvioJobService`), y el reintento de un envío vuelve a tomar el bloqueo de su alcance ([GeneracionJobService.java], [EnvioJobService.java])
- Los workers de generación, incompletas y envío pasan de un `AtomicBoolean` a **dos slots** (`Semaphore`) con ejecutores de 2 hilos y cola 8, para procesar hasta dos jobs de alcances distintos a la vez; el mismo alcance sigue serializado por el bloqueo. El proceso limita además los mailings simultáneos con `mailing-max-concurrentes` ([GeneracionJobWorker.java], [GeneracionJobConfiguration.java], [IncompletasJobWorker.java], [IncompletasJobConfiguration.java], [EnvioJobWorker.java], [EnvioJobConfiguration.java])
- La emisión directa puede limitarse a los tipos cuya clase de chequera es enviable (2 o 5) mediante el campo aditivo `FiltroGeneracion.soloClasesEnviables`, y eligiendo `claseChequeraId` se filtra por la clase del tipo de chequera; lo usa el proceso encadenado ([FiltroGeneracion.java], [GeneracionBorradoresFacade.java])
- Documentación: diagrama nuevo [`hexagonal-chequeraProceso.mmd`](docs/hexagonal-chequeraProceso.mmd) y su entrada en el índice de `docs/README.md` (el workflow `generate-docs.yml` descubre los `.mmd` por glob, así que no requiere una lista explícita)

### Notes

- **DDL externo** (`ddl-auto: none`): aplicar `docs/sql/V439__chequera_proceso.sql` (idempotente, `CREATE TABLE IF NOT EXISTS`) antes de usar el proceso encadenado. Crea `chequera_alcance_lock` y `chequera_proceso`; no modifica tablas existentes.
- **Configuración** con defaults en código, sin claves nuevas en `bootstrap.yml`: `tesoreria.chequera-proceso.delay-ms` (3000), `tesoreria.chequera-proceso.limpieza-ms` (300000), `tesoreria.chequera-proceso.mailing-max-concurrentes` (1) y `tesoreria.chequera-proceso.retention-days` (30) ([ProcesoChequeraWorker.java])
- Sin dependencias nuevas y sin `@Query` ni `@RequestParam` nuevos. Todo lo nuevo es aditivo: slice, rutas, DTOs, permisos, tablas y puertos; las rutas y DTOs existentes conservan su contrato y la exclusividad por alcance sólo relaja una restricción previa ⇒ **minor** (`13.0.0` → `13.1.0`).
- Verificación sin compilación, tests ni builds por indicación del usuario: las pruebas fueron realizadas previamente por el usuario. El diagrama nuevo se validó con `mmdc` (sin compilar ni instalar dependencias del proyecto) y se revisó para el visor HTML (`docs/script.js`): no usa anotaciones `<<token>>`, sólo `<br/>` en etiquetas.

> Based on `git diff HEAD` (staged, 2026-11-29): 60 archivos, +2204/−85 antes de esta documentación —slice nuevo `chequera/proceso` (controller, caso de uso, servicio, worker, modelo, puertos, entidad, mapper, repositorio, adaptador, DTOs y exception handler), slice nuevo `chequera/alcance` (bloqueo por alcance), ajustes en `chequera/emision` (lock en generación e incompletas, emisión interna, `resumen`, filtro por clase enviable, workers de dos slots), ajustes en `chequera/envio` (lock por alcance, `iniciarInterno`, `resumen`, `contarMailingsActivos`, liberación del bloqueo), `permisos.yaml`, DDL `V439`, el diagrama `hexagonal-chequeraProceso` y 4 suites de prueba—.

## [13.0.0] - 2026-11-28

### Added

- **feat(chequera/emision)**: **generación masiva de borradores** sobre el padrón de altas de una facultad y sede y **emisión previa al envío masivo**, en dos etapas asíncronas. `GeneracionBorradoresController` (`/emision/chequera/generacion` + `/api/tesoreria/core/emision/chequera/generacion`) expone `POST /preview` (padrón con persona, tipo/clase, curso, arancel, `enviado` y borrador abierto si ya existe), `POST /borradores` (`202`, etapa A), `POST /job/{jobId}/emision` (`202`, etapa B desde el job de borradores), `POST /emision` (`202`, emisión directa de los borradores abiertos del filtro para la pantalla de envío), `GET /job/{jobId}`, `POST /job/{jobId}/cancelar` y `GET /job/pendientes`. La etapa A crea o reutiliza un borrador por serie **sin escribir en `chequera_*`**; la etapa B emite con `EmisionChequeraService.emitir(..., forzarNueva = false)` y clave de idempotencia `generacion:{borradorId}` ([GeneracionBorradoresController.java], [GeneracionBorradoresUseCase.java], [GeneracionBorradoresFacade.java], [GeneracionBorradoresService.java], [GeneracionJobService.java], [GeneracionJobWorker.java], [GeneracionDtoMapper.java])
- El padrón de la etapa A sale de `ChequeraSerieAltaService.findAllByLectivoIdAndFacultadIdAndGeograficaId` y descarta las series dadas de baja; filtra «sólo no enviadas», clase de chequera, tipo y una selección puntual (`chequeraSerieIds`). Omite `BAJA`, `PAGADA` (todas las cuotas pagadas) y `SIN_DISENO` (sin `lectivo_cuota` para facultad/lectivo/tipo). Un borrador abierto previo se reutiliza y se completan sus cuotas faltantes antes de la emisión; la etapa B omite los borradores que ya no están `ABIERTO` ([GeneracionBorradoresService.java], [BorradorEmisionService.java])
- **Validaciones y permisos de la generación**: lectivo, facultad y sede obligatorios (`422 GENERACION_FILTRO_INCOMPLETO`), un solo job activo por etapa (`409 GENERACION_JOB_ACTIVO`), cancelación sólo de jobs `PENDIENTE`/`EN_PROCESO` (`409 GENERACION_JOB_NO_CANCELABLE`), job inexistente (`404 GENERACION_JOB_INEXISTENTE`), padrón o borradores vacíos (`422 GENERACION_SIN_TAREAS`/`GENERACION_SIN_BORRADORES`) y forzar emisión con deuda excedida exige `motivoOverride` y la clave `chequeras.emision.forzar` (`403 SIN_PERMISO_OVERRIDE`). Claves nuevas de catálogo: `chequeras.generacion.borradores` y `chequeras.generacion.emision` ([ReglasEmision.java], [EmisionExceptionHandler.java], [permisos.yaml])
- **Job persistido** `chequera_generacion_job`/`chequera_generacion_job_tarea` (`docs/sql/V437__chequera_generacion_job.sql`, idempotente): etapas `BORRADORES`/`EMISION`, estados `PENDIENTE`/`EN_PROCESO`/`COMPLETADO`/`CANCELADO`/`ERROR` y tareas `PENDIENTE`/`BORRADOR_CREADO`/`BORRADOR_REUTILIZADO`/`EMITIDA`/`OMITIDA`/`ERROR`, con contadores, `heartbeat`, `iniciado`/`finalizado`, `usuario_id`/`usuario_login`, `ultima_chequera_id`, unicidad `(job_id, chequera_id)` y `(job_id, borrador_id)` y FK con `ON DELETE CASCADE`. El worker corre en un ejecutor dedicado de 1 hilo, reclama un job pendiente, procesa cada tarea en su propia transacción y reprograma los `EN_PROCESO` con heartbeat vencido (`stale-minutes`, 15) y purga los finalizados a los 30 días (`retention-days`, cron 04:45) ([GeneracionJobEntity.java], [GeneracionJobTareaEntity.java], [JpaGeneracionJobRepositoryAdapter.java], [GeneracionJobConfiguration.java], [GeneracionJobWorker.java])
- **feat(chequera/emision)**: pantalla «Borradores abiertos» con **listado liviano paginado** y **contador por facultad/sede**. `POST /api/tesoreria/core/emision/chequera/borradores/listado` (permiso `chequeras.emision.individual`) devuelve `BorradorListadoResponse` con cabecera sin cuotas (`BorradorListadoItemResponse`), página por defecto 0 y tamaño por defecto 20 (máximo 200), ordenado por `borradorId` descendente; `GET .../borradores/count/facultad/{facultadId}/lectivo/{lectivoId}/geografica/{geograficaId}` (permiso `chequeras.envio.consultar`) devuelve la cantidad de borradores `ABIERTO`. La sede se resuelve por `tipo_chequera.geografica_id` con consultas derivadas paginadas/conteo, sin `@Query` ni `@RequestParam` ([BorradorConsultaController.java], [BorradorConsultaService.java], [BorradorListadoRequest.java], [BorradorListadoResponse.java], [PaginaBorradores.java], [JpaBorradorChequeraRepository.java]). `BorradorResponse` suma el campo aditivo `usuarioId` ([BorradorResponse.java], [EmisionDtoMapper.java])
- **feat(mercadopago)**: preferencia explícita por cuota con `POST /api/tesoreria/core/mercadopago/preference/{chequeraCuotaId}`. Crea el contexto si falta, crea la preferencia en `tesoreria-mercadopago-service` sólo cuando el contexto no tiene `preferenceId` o está marcado `changed = 1`, y devuelve el `UMPreferenceMPDto` con los datos de la preferencia. No lleva `@Transactional` a propósito: la llamada HTTP a Mercado Pago no retiene una conexión de base de datos ([MercadoPagoCoreController.java], [MercadoPagoCoreService.java]). `CuotaLockRegistry` serializa por cuota (256 locks reentrantes) el trabajo de contexto/preferencia para que dos consultas concurrentes no creen dos preferencias ([CuotaLockRegistry.java])
- Configuración nueva: `tesoreria.mercadopago.preference-on-deuda` (`TESORERIA_MERCADOPAGO_PREFERENCE_ON_DEUDA`, default `true`; con `false` el GET de deuda es sólo lectura y la preferencia se pide por el `POST`), `tesoreria.chequera.impresion.max-history` (`TESORERIA_CHEQUERA_IMPRESION_MAX_HISTORY`, 10; `0` desactiva la purga) y el backfill `tesoreria.chequera-cuota.backfill.*` (`enabled`, `delay-ms`, `initial-delay-ms`, `page-size`, `max-pages`) ([bootstrap.yml], [MercadoPagoProperties.java], [ChequeraImpresionProperties.java])
- **feat(chequera)**: el registro de impresiones deja de duplicar snapshots. `ChequeraService.track` compara el snapshot calculado con el último persistido (`ChequeraImpresionSnapshotComparator`, ignorando ids y la fecha de cabecera; `BigDecimal` por valor y `OffsetDateTime` por instante); si es igual, sólo actualiza la fecha de la cabecera (`touch`) en lugar de insertar otra cabecera + N detalles. Al insertar uno nuevo purga los snapshots que exceden `max-history` con bajas derivadas (`deleteAllBy...In`) ([ChequeraService.java], [ChequeraImpresionSnapshotComparator.java], [ChequeraImpresionCabeceraService.java], [ChequeraImpresionDetalleService.java])
- **fix(chequera/chequeraCuota)**: las correcciones de `chequeraId` nulo dejan de hacerse dentro de un GET. Las lecturas (`FindAllByChequeraAlternativa[ConImporte]`, `FindAllDebidas[ByProducto]` y la deuda de la persona) completan el `chequeraId` sólo en memoria para la respuesta; `ChequeraCuotaChequeraIdBackfillJob` corrige y persiste las cuotas nulas en páginas de 500 (máximo 20 páginas por corrida) con un `saveAll` + `flush` transaccional ([ChequeraCuotaChequeraIdBackfillJob.java], [JpaChequeraCuotaRepository.java], [GetDeudaPersonaUseCaseImpl.java])
- **fix(audit)**: `AuditDiffBuilder` compara los valores como los entrega Hibernate: `BigDecimal` por `compareTo` (escala `0` vs `0.00` ya no genera `changedFields` falsos), `OffsetDateTime` por instante y `byte[]` por contenido. Los snapshots de impresión (`ChequeraImpresionCabecera`, `ChequeraImpresionDetalle`) quedan excluidos de la auditoría y el lote del sender baja a 50 filas por defecto ([AuditDiffBuilder.java], [AuditProperties.java], [bootstrap.yml])

### Changed

- **breaking(chequera/envio)**: se retira la **retención por deuda** del envío masivo. El `MAILING` envía siempre la chequera cuando la serie no fue enviada y tiene un correo válido; la deuda de la persona ya no cambia la decisión. Desaparecen `RetencionPolicy`, `DeudaEnvio`, `MarcarRetenidaUseCase`/`MarcarRetenidaUseCaseImpl` y los métodos `deuda`/`marcarRetenida`/`notificarDeuda` de `EnvioChequeraGateway` y su adaptador; el padrón deja de leer `chequera_serie.retenida` ([EnvioChequerasService.java], [EnvioChequeraGateway.java], [EnvioChequeraGatewayAdapter.java], [ChequeraSerieService.java])
- **breaking(chequera/envio)**: el contrato del padrón y del job deja de exponer la retención: `ChequeraEnvioAlta` y `ChequeraEnvioAltaResponse` pierden `retenida`, y `FiltroEnvio`, `EnvioJob`, `EnvioJobRequest` y `EnvioJobResponse` pierden `umbralCuotasDeuda`; también se retira la validación `ENVIO_UMBRAL_INVALIDO`. La columna `chequera_envio_job.umbral_cuotas_deuda` se conserva mapeada (default histórico 3) para no exigir DDL y `EnvioJobEntity` ya no la escribe ([ChequeraEnvioAlta.java], [ChequeraEnvioAltaResponse.java], [EnvioJobRequest.java], [EnvioJobResponse.java], [EnvioJobEntity.java], [EnvioMasivoFacade.java]). `docs/sql/V438__limpiar_retenidas.sql` limpia una vez las series ya marcadas `retenida = 1`; la columna `chequera_serie.retenida` se mantiene porque la lee `report-service`
- Al reutilizar un borrador abierto, `BorradorEmisionService` ahora **completa las cuotas faltantes** (diseño/plantilla) en lugar de devolverlo sin recalcular: agrega las que no existen y refresca las no editadas a mano, sin tocar pagadas, de baja, compensadas ni manuales. Así una chequera incompleta no se emite con cuotas sin precio por reutilizar un borrador viejo ([BorradorEmisionService.java])
- La reparación masiva de chequeras incompletas deja de omitir personas suspendidas: una chequera incompleta se completa siempre que no esté de baja, totalmente paga o sin diseño de cuotas ([CompletarChequerasIncompletasService.java])
- **Mercado Pago**: la deuda de la persona usa `MercadoPagoCoreService.makePreference` cuando `preference-on-deuda = true` (comportamiento histórico, el GET crea o reutiliza la preferencia) y `makeContextCuota` cuando es `false` (la deuda queda sólo lectura). En ambos casos el acceso por cuota pasa por `CuotaLockRegistry` ([GetDeudaPersonaUseCaseImpl.java], [MercadoPagoCoreService.java])
- El lote de auditoría y las entidades excluidas se ajustan para la campaña de emisión: `batch-size` 200 → 50 y se excluyen los snapshots `ChequeraImpresion*` ([bootstrap.yml], [AuditProperties.java])

### Removed

- `RetencionPolicy`, `DeudaEnvio`, `MarcarRetenidaUseCase`, `MarcarRetenidaUseCaseImpl` y la escritura puntual `ChequeraSerieService.marcarRetenida` ([RetencionPolicy.java], [DeudaEnvio.java], [ChequeraSerieService.java])
- Los campos `retenida` de `ChequeraEnvioAlta`/`ChequeraEnvioAltaResponse` y `umbralCuotasDeuda` de `FiltroEnvio`/`EnvioJob`/`EnvioJobRequest`/`EnvioJobResponse`, y el código de error `ENVIO_UMBRAL_INVALIDO` ([EnvioMasivoFacade.java])
- La comprobación de `persona_suspendido` en la reparación de chequeras incompletas ([CompletarChequerasIncompletasService.java])

### Notes

- **DDL externo** (`ddl-auto: none`): aplicar `docs/sql/V437__chequera_generacion_job.sql` (idempotente, crea las dos tablas del job) antes de usar la generación masiva y `docs/sql/V438__limpiar_retenidas.sql` (una sola vez, después de desplegar) para limpiar las series retenidas.
- **Migración de consumidores**: la pantalla de envío masivo deja de enviar `umbralCuotasDeuda` (se ignora) y de leer `retenida` de la respuesta del padrón; el envío ya no retiene chequeras. Si el frontend usa la deuda de Mercado Pago como sólo lectura, configurar `TESORERIA_MERCADOPAGO_PREFERENCE_ON_DEUDA=false` y pedir la preferencia con `POST /api/tesoreria/core/mercadopago/preference/{chequeraCuotaId}` antes de pagar.
- Sin dependencias nuevas y sin `@Query` ni `@RequestParam` nuevos. **SemVer: major** (`12.14.0` → `13.0.0`): además de las capacidades aditivas (job de generación, listado/contador, preferencia explícita, configuración), se **retiran campos de DTOs públicos** (`retenida`, `umbralCuotasDeuda`) y se retira la retención por deuda, cambio de contrato y comportamiento incompatible con los consumidores actuales (mismo criterio que `5.0.0`, `6.0.0`, `10.0.0` y `12.0.0`).
- Verificación sin compilación, tests ni builds por indicación del usuario: las pruebas fueron realizadas previamente por el usuario. Los diagramas `.mmd` modificados se validaron por inspección contra el código (no se ejecutó `mmdc`).

> Based on `git diff HEAD` (staged, 2026-11-28): 111 archivos, +4267/−570 antes de esta documentación —slice `chequera/emision` (generación masiva, job, worker, DTOs, mapper, entidades, repositorios y adaptador), `chequera/envio` (retiro de la retención por deuda), `chequera/chequeraCuota` (backfill y lecturas sin escritura), `chequera/chequeraSerie` (baja de `MarcarRetenida`), `mercadoPagoContext` (lock y propiedades), `personas/persona` (deuda sin escrituras), `service/` (snapshots de impresión), `audit/` (comparación por valor), `bootstrap.yml`, `permisos.yaml`, los SQL `V437`/`V438`, los diagramas `hexagonal-emisionChequera`/`hexagonal-chequeraEnvio` y sus pruebas—.

## [12.14.0] - 2026-11-26

### Added

- **feat(chequera/envio)**: ledger idempotente del envío de chequeras sobre la tabla nueva `chequera_envio_solicitud` (`docs/sql/V436__chequera_envio_solicitud.sql`). Hay **una solicitud por chequera** (`UNIQUE chequera_id`, y `dedupe_key = CHEQUERA:{chequeraId}` única) con estado `PENDIENTE`, `ENVIANDO`, `ENVIADO`, `FALLIDO`, `OMITIDA`, `SIN_CORREOS`, `SIN_CUOTAS` o `RETENIDA`, más `intentos`, `lock_hasta`, `enviado_at` y `ultimo_error`. Así una reentrega de Kafka, un doble clic o un job repetido no vuelven a mandar el correo ([EnvioSolicitud.java], [EnvioSolicitudEstado.java], [EnvioSolicitudEntity.java], [JpaEnvioSolicitudRepository.java], [JpaEnvioSolicitudRepositoryAdapter.java])
- Caso de uso `EnvioSolicitudUseCase` con `crear`, `reclamar`, `marcarEnviado`, `marcarFallido`, `marcarOmitida` y `consultar`, implementado por `EnvioSolicitudService`. El reclamo es atómico con lock pesimista (`findWithLockBySolicitudId`); con `ENVIADO`, `ENVIANDO` con lock vigente o intentos agotados el sender no envía (`puedeEnviar = false` con motivo `YA_ENVIADA`, `EN_CURSO` o `MAX_INTENTOS`). Límites por configuración con default en código: `tesoreria.chequeras-envio.solicitud.max-intentos` (3) y `tesoreria.chequeras-envio.solicitud.lock-seconds` (120) ([EnvioSolicitudService.java], [EnvioSolicitudClaim.java], [EnvioSolicitudCreacion.java])
- `marcarEnviado` cierra en la misma transacción: estado `ENVIADO` + `enviado_at`, `ChequeraSerieService.markSent`, el `ChequeraMessageCheck` y, si la solicitud vino de un job, el acuse de su tarea. `marcarOmitida` acepta sólo los estados terminales sin envío y los traduce a la tarea del job (`SIN_CUOTAS → ERROR_SMTP`, `SIN_CORREOS → SIN_CORREOS`, `RETENIDA → RETENIDA`, resto `OMITIDA`) ([EnvioSolicitudService.java])
- Endpoints internos del ledger en `EnvioSolicitudController`: `POST /api/tesoreria/core/envio/chequera/solicitud` (alta idempotente), `POST .../{solicitudId}/claim`, `POST .../{solicitudId}/sent`, `POST .../{solicitudId}/failed` (body opcional `{error}`), `POST .../{solicitudId}/omitida` (body `{estado, mensaje}`) y `GET .../{solicitudId}`, con las rutas cortas equivalentes. Sin `@RequierePermiso`: los consume `tesoreria-sender` por red interna, igual que `chequeraSerie/mark/sent`. Errores de negocio con `{codigo, mensaje}`: `ENVIO_SOLICITUD_INEXISTENTE` y `ENVIO_ESTADO_INVALIDO` (`422` por el `EnvioExceptionHandler` del slice) ([EnvioSolicitudController.java], [EnvioSolicitudDtoMapper.java], [EnvioSolicitudRequest.java], [EnvioSolicitudResponse.java])
- Tests: `EnvioSolicitudServiceTest` (alta idempotente, reclamo, cierre y omisión), `EnvioSolicitudRepositoryTest` (H2: mapeo y unicidad por chequera) y `MailChequeraServiceEnvioTest` (evento con solicitud y no publicación cuando ya está enviada o en curso) ([EnvioSolicitudServiceTest.java], [EnvioSolicitudRepositoryTest.java], [MailChequeraServiceEnvioTest.java])

### Changed

- `SendChequeraEvent` suma tres campos aditivos: `solicitudId` (UUID del ledger, viaja al sender), `chequeraId` (clave de `chequera_serie`, garantía de negocio) y `jobId` (job masivo que originó el envío, si aplica). Un evento sin `solicitudId` (legacy) sigue siendo válido: el sender crea o recupera la solicitud por su cuenta ([SendChequeraEvent.java])
- `MailChequeraService.sendChequera` crea (o recupera) la solicitud antes de publicar y no publica si la chequera ya se envió o hay un envío en curso: devuelve `Chequera ya enviada` o `Envío de chequera en curso` en lugar de `Solicitud de envío en proceso`. Las sobrecargas anteriores delegan con `jobId = null` y `origen = MANUAL` ([MailChequeraService.java])
- `EnvioChequerasService` corta temprano las filas con `enviado = 1` en la vista del padrón: la tarea queda `OMITIDA` con código `YA_ENVIADA`, sin consultar deuda ni publicar (el ledger sigue siendo la autoridad final) ([EnvioChequerasService.java], [EnvioChequeraGateway.java], [EnvioChequeraGatewayAdapter.java])
- **fix(chequera/envio)**: el acuse deja de pisar una tarea ya `ENVIADA`. `registrarTarea` no reemplaza `ENVIADA` por `ENCOLADA` cuando el sender confirmó antes de que el worker registrara el encolado, y el acuse por solicitud (`registrarAcuse(jobId, chequeraId, estado, enviado, mensaje)`) ignora un acuse tardío de error sobre una tarea `ENVIADA`; los contadores del job se recalculan en cada acuse ([EnvioJobService.java], [JpaEnvioJobRepositoryAdapter.java], [JpaEnvioJobTareaRepository.java], [EnvioJobRepository.java])

### Notes

- **DDL externo** (`ddl-auto: none`): ejecutar `docs/sql/V436__chequera_envio_solicitud.sql` (idempotente, `CREATE TABLE IF NOT EXISTS`) antes de desplegar. Sin dependencias nuevas, sin `@Query` ni `@RequestParam` nuevos.
- El evento de Kafka sólo suma campos y las rutas existentes no cambian; los endpoints nuevos son internos del sender. Capacidad pública aditiva ⇒ incremento **minor** (`12.13.0` → `12.14.0`).
- Verificación sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

> Based on `git diff HEAD` (staged, 2026-11-26): 32 archivos, +1316/−13 antes de esta documentación —`chequera_envio_solicitud` (DDL `V436`), los archivos nuevos del ledger en el slice `chequera/envio` (modelo, puertos, servicio, entidad, mapper, repositorio, adaptador, controller y DTOs), `SendChequeraEvent`, `MailChequeraService`, `EnvioChequerasService`, `EnvioJobService`, los adaptadores/repositorios del job y 4 suites de prueba—.

## [12.13.0] - 2026-11-25

### Added

- **feat(client/haberes)**: autenticación servicio-a-servicio contra `haberes-core-service`. `HaberesServiceTokenFeignConfig` —configuración Feign por cliente, deliberadamente sin `@Configuration`— lee `HABERES_SERVICE_TOKEN` y, si no está vacía, agrega `Authorization: Bearer <token>` a cada llamada; no pisa un `Authorization` ya presente y, con la variable ausente o en blanco, no envía cabecera, así el comportamiento anterior se mantiene. `CargoTipoClient` (`/api/haberes/core/cargotipo`) y `CursoClient` (`/api/haberes/core/curso`) la declaran en `configuration`, de modo que el token no se propaga a los demás clientes Feign de Tesorería ([HaberesServiceTokenFeignConfig.java], [CargoTipoClient.java], [CursoClient.java])
- Documentación: `HABERES_SERVICE_TOKEN` queda descrita en README §Variables de Entorno.

### Changed

- `CursoCargoContratadoDtoMapper` (slice `contratos/cursoCargoContratado`, que usa ambos clientes para completar `CursoHaberes` y `CargoTipo`) consulta haberes autenticado cuando el entorno define el token; sin cambios en rutas, DTOs ni respuestas.

### Notes

- Sin DDL externo, sin dependencias nuevas, sin `@Query` ni `@RequestParam`. No hay endpoints, DTOs ni permisos nuevos: las llamadas salientes sólo suman la cabecera cuando el operador configura `HABERES_SERVICE_TOKEN` ⇒ capacidad de configuración aditiva ⇒ incremento **minor** (`12.12.0` → `12.13.0`).

> Based on `git diff HEAD` (staged, 2026-11-25): 3 archivos, +33/−2 antes de esta documentación —`HaberesServiceTokenFeignConfig` nuevo y la anotación `@FeignClient` de `CargoTipoClient`/`CursoClient`—. Verificación sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## [12.12.0] - 2026-11-24

### Added

- **Libro Diario en JSON** (#545), slice nuevo `contable/movimientoConsulta`: `POST /api/tesoreria/core/movimientoConsulta/libroDiario` (también `/movimientoConsulta/libroDiario`) recibe `{desde, hasta}` y devuelve los asientos del rango (fecha y orden) con sus líneas y totales, y los totales del rango. Cada línea trae `numeroCuenta`, `nombreCuenta`, `comprobante`, `proveedor`, `concepto` y `debe` o `haber` (el otro lado es `null`). Orden: fecha, orden, ítem e `id`. Compone los application services de `cuentaMovimiento`, `cuenta`, `comprobante` y `proveedor`; los nombres se resuelven una vez por pedido ([MovimientoConsultaController.java], [ConsultarLibroDiarioUseCaseImpl.java], [RangoContable.java], [LibroDiario.java], [AsientoDiario.java], [LineaDiario.java], [MovimientoConsultaExceptionHandler.java])
- Fechas: se toma el día de calendario de cada fecha tal como llega, con su offset y cualquier hora; el rango consultado es `[00:00Z de desde, 00:00Z del día siguiente a hasta)`. `RangoFechasRequest` lee las fechas sin pasarlas a UTC (`ADJUST_DATES_TO_CONTEXT_TIME_ZONE` desactivado) para no correr el día ([RangoFechasRequest.java])
- Rechazos con cuerpo `{status, error, codigo, message}`: `400 FECHAS_REQUERIDAS`, `400 FECHA_FUERA_DE_RANGO` (fechas fuera del `datetime` de MySQL: `desde` o `hasta` antes de 1000-01-01 o después de 9999-12-30), `400 CUERPO_INVALIDO` (JSON roto o fecha sin hora ni offset), `409 DESDE_POSTERIOR`, `409 RANGO_DEMASIADO_LARGO` cuando el rango supera `app.contabilidad.consulta.max-dias` (por defecto 400 días: un ejercicio completo entra; evita contar toda la historia en cada pedido) y `409 DEMASIADOS_MOVIMIENTOS` cuando supera `app.contabilidad.consulta.max-lineas` (por defecto 100.000). El conteo se hace antes de leer y la lectura trae como mucho `tope + 1` líneas (`Limit` de Spring Data), en la misma transacción de solo lectura: líneas agregadas entre el conteo y la lectura no pasan el tope ([TopeMovimientos.java], [MovimientoConsultaException.java], [MovimientoConsultaExceptionHandler.java])
- Slice `contable/cuentaMovimiento`: casos de uso `FindLineasByFechaContableUseCase` y `CountByFechaContableUseCase` con `LineaMovimiento` y la proyección cerrada `LineaMovimientoProjection` sobre las consultas derivadas `findAllByFechaContableGreaterThanEqualAndFechaContableLessThan` (con `Sort` y `Limit`) y `countBy...`; una sola consulta sin las relaciones de la entidad, sin `@Query` ([LineaMovimiento.java], [LineaMovimientoProjection.java], [JpaCuentaMovimientoRepository.java], [JpaCuentaMovimientoRepositoryAdapter.java], [CuentaMovimientoService.java])
- Slice `compras/proveedor`: caso de uso `GetNombresByProveedorIdsUseCase` con `ProveedorNombre` y la proyección `ProveedorNombreProjection` (`findAllByProveedorIdIn`): razón social por id sin cargar la cuenta del proveedor ([ProveedorNombre.java], [ProveedorNombreProjection.java], [JpaProveedorRepository.java], [ProveedorService.java])
- Tests `ConsultarLibroDiarioUseCaseImplTest`, `MovimientoConsultaControllerTest`, `LineasPorRangoPersistenceTest` (H2, cuenta las sentencias SQL) y `LineasPorRangoAdapterTest` (H2, orden y mapeo de cada columna)
- Diagrama nuevo `docs/hexagonal-movimientoConsulta.mmd`; `hexagonal-cuentaMovimiento.mmd` y `hexagonal-proveedor.mmd` suman los casos de uso nuevos

### Changed

- **Auditoría**: `AuditRequestFilter` no registra el evento `REQUEST` de las consultas que usan POST para mandar el filtro en el cuerpo (`POST /balance/mayor/consulta`, `/balance/sumasysaldos/consulta` y `/movimientoConsulta/libroDiario`, rutas exactas cortas y largas) cuando no cambian filas. Si cambian alguna (Sumas y Saldos recalcula grados de `plancta`), se auditan con su usuario y endpoint; con `change-events` apagado no se pueden contar las filas y también se auditan. El contexto de auditoría se arma siempre, así los eventos `CHANGE` conservan el actor. Antes cada consulta escribía una fila `INSERT` en `audit_outbox` ([AuditRequestFilter.java], [AuditRequestFilterConsultaTest.java])
- `bootstrap.yml` declara los topes del Libro Diario: `app.contabilidad.consulta.max-lineas` (`TESORERIA_CONTABILIDAD_CONSULTA_MAX_LINEAS`, 100.000) y `max-dias` (`TESORERIA_CONTABILIDAD_CONSULTA_MAX_DIAS`, 400). `TopeMovimientos` los valida al arrancar ([TopeMovimientosTest.java])

### Notes

- Sin DDL externo, sin dependencias nuevas y sin `@Query`. Los contratos existentes no cambian; la auditoría deja de registrar las consultas POST de solo lectura.

> Based on `git diff` contra `develop` (`1cd832f5`): 35 archivos nuevos (slice `movimientoConsulta`, casos de uso y proyecciones en `cuentaMovimiento` y `proveedor`, siete tests y el diagrama `hexagonal-movimientoConsulta.mmd`) y 10 de código modificados (puertos, adaptadores, repositorios JPA y servicios de `cuentaMovimiento` y `proveedor`, `AuditRequestFilter` y `bootstrap.yml`). Endpoint JSON nuevo (capacidad pública aditiva) ⇒ incremento **minor** (`12.11.0` → `12.12.0`).

## [12.11.0] - 2026-11-24

### Added

- **feat(chequeras)**: consultas de **borradores abiertos** por facultad y sede para la exportación de planillas: `GET /api/tesoreria/core/emision/chequera/borradores/resumen/lectivo/{lectivoId}` (facultad, sede y cantidad de borradores `ABIERTO`) y `GET .../borradores/sede/facultad/{facultadId}/lectivo/{lectivoId}/geografica/{geograficaId}` (borradores enriquecidos con cuotas, alternativas y aranceles). La sede se deriva del tipo de chequera porque `chequera_borrador` no persiste `geografica_id`; el resumen y el listado usan consultas derivadas y agregan en el servicio, sin `@Query` ni `@RequestParam`.
- **feat(chequeras)**: clave de catálogo `chequeras.consultas.detalleCuotasBorrador` en `permisos.yaml` y en `docs/sql/V435__consultas_detalle_cuotas_borrador_permiso.sql` (idempotente, sin asignar roles ni usuarios). Los endpoints de lectura quedan sin `@RequierePermiso` porque los consume `tesoreria-report` servicio-a-servicio.

### Fixed

- **fix(chequeras)**: al generar un borrador de emisión, las cuotas toman los vencimientos del **diseño vigente** (`lectivo_cuota`) aunque la chequera ya esté emitida. `BorradorFactory.refrescarDesdeDiseno` copiaba las fechas sólo si `importe1Borrador` era cero —condición que nunca se cumplía, porque el importe se completa antes en la misma pasada—, así que un borrador de reparación conservaba los vencimientos viejos de `chequera_cuota` (por ejemplo, 09/12/2026, 08/01/2027 y 08/02/2027 cuando el diseño ya decía 10/12/2026, 11/01/2027 y 10/02/2027). Las cuotas **pagadas, de baja o compensadas no se modifican en nada** (ni fechas, ni importes, ni arancel/beca/descuento); las editadas a mano en el borrador conservan sus valores. Al emitir, los vencimientos alineados se escriben en la chequera.

### Notes

- **DDL externo** (`ddl-auto: none`): `docs/sql/V435__consultas_detalle_cuotas_borrador_permiso.sql` sólo siembra la fila del catálogo `permiso` (idempotente, con rollback documentado); no toca esquema ni asignaciones de roles/usuarios. Las dos rutas nuevas son aditivas y no modifican rutas ni DTOs existentes; la clave `chequeras.consultas.detalleCuotasBorrador` se sincroniza desde `permisos.yaml` y queda sin asignar ⇒ **minor** (`12.10.1` → `12.11.0`).
- Sin dependencias nuevas, sin `@Query` ni `@RequestParam` nuevos. El borrador no persiste `geografica_id`: la sede se deriva de `tipo_chequera.geografica_id` y el resumen/listado agregan en el servicio.

> Based on `git diff HEAD` (staged, 2026-11-24): 20 archivos, +761/−23 antes de esta documentación; slice `chequera/emision` (nuevos `BorradorConsultaController`, `BorradorConsultaService`, los puertos `ListarBorradoresSedeUseCase`/`ResumenBorradoresLectivoUseCase` con sus implementaciones, el modelo `BorradorSede` y el DTO `FacultadSedeBorradorResponse`; dos consultas derivadas nuevas en `JpaBorradorChequeraRepository`), `BorradorEmisionService.enriquecerParaConsulta`, `BorradorCuota.protegida()` con el alineado de vencimientos en `BorradorFactory.refrescarDesdeDiseno`, `permisos.yaml`, DDL `V435` (catálogo) y 3 archivos de test con 14 casos (2 test nuevos y 6 casos nuevos en `BorradorFactoryTest`). Los endpoints, DTO, permiso y consultas son aditivos y el endpoint existente no cambia ⇒ **minor**. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); el diagrama tocado se validó con `mmdc`.

## [12.10.1] - 2026-11-23

### Changed

- **refactor(hexagonal)**: el árbol hexagonal deja de escribir SQL a mano. Los adaptadores que todavía usaban `JdbcTemplate`/`JdbcClient` o sentencias textuales pasan a JPA —derived queries, Criteria con proyección de tupla y `@IdClass`—, sin `@Query` nuevos y sin `@RequestParam`:
  - **`compras/correlativo`** (paquete interno nuevo): `ReservaCorrelativoAnual` con `SecuenciaAnual`/`SecuenciaAnualRepository` reemplaza el `INSERT ... LAST_INSERT_ID` de los cuatro correlativos anuales (pedido, cotización, formalización de OC y recepción). Asegura la fila del ejercicio en una transacción `REQUIRES_NEW` —sólo la primera vez; la clave primaria resuelve la carrera— y entrega el siguiente número con `SELECT ... FOR UPDATE` en la transacción del llamador, así el número vuelve si la operación de negocio hace rollback: la misma garantía de atomicidad que la sentencia anterior ([ReservaCorrelativoAnual.java]).
  - **`contable/asientoIngreso`**: `JpaIngresoItemRepositoryAdapter` + `IngresoItemEntity` (`@Immutable`, `@IdClass` sobre `(iit_acred, iit_tpa_id, iit_item)` porque `iit_id` no es único) leen `ingreso_items` con el mismo orden del legacy. Nuevo puerto `AsientoIngresoReferenciaRepository` (adaptador con Criteria y tupla) resuelve **en bloque** el lectivo de cada serie —vigente y, sólo para las que falten, reemplazo— y las cuentas de imputación de todas las facultades del día: un día de 500 pagos hacía 500 búsquedas de serie y 500 de imputación. La escritura de `chequera_pago_asiento` pasa a `deleteAllByFechaAndTipoPago` (derived delete) + `createAll` (`saveAll`), y `ChequeraPagoAsiento.chequeraPago`/`chequeraPagoReemplazo` quedan en `LAZY` ([RegenerarAsientoIngresoUseCaseImpl.java], [JpaAsientoIngresoReferenciaRepositoryAdapter.java], [JpaChequeraPagoAsientoEscrituraRepositoryAdapter.java]).
  - **`chequera/envio`**: el padrón se lee con Criteria sobre la vista `vw_chequera_alta` (`ChequeraEnvioAltaEntity`, sólo lectura) con los mismos joins —persona y tipo de chequera obligatorios; domicilio y arancel opcionales—, `retenida` en bloque desde `chequera_serie` y el mismo orden por apellido, nombre y serie ([JpaChequeraEnvioAltaReaderAdapter.java]).
  - **`compras/pedidos`**: `JpaEjercicioActualAdapter` resuelve el ejercicio con `GetEjercicioByFechaUseCase` (el año sale de `fechaInicio`, igual que el `YEAR()` anterior); `JpaCompraRecepcionPedidoAdapter` encadena formalización→pedido en dos lecturas; `JpaPedidoItemsPendientesAdapter` replica el `NOT EXISTS` de ítems sin cotización vigente con subquery y proyección de tupla; `JpaCompraCotizacionRepositoryAdapter` resuelve pedidos del proceso, cobertura de ítems y suma estimada con subqueries Criteria ([JpaEjercicioActualAdapter.java], [JpaCompraRecepcionPedidoAdapter.java], [JpaPedidoItemsPendientesAdapter.java], [JpaCompraCotizacionRepositoryAdapter.java]).
  - **`compras/proveedorMovimiento`**: `JpaTrazaContableOrdenPagoRepositoryAdapter` consulta cada rama de la traza por `MvP_ID` y consolida en memoria —deduplicado por `id`, suma `±importe` por cuenta, descarte de netos cero y nombre de cuenta en bloque— en lugar de la vista `vw_trazaContablePagosConsolidada` con su `UNION` de cinco vistas ([JpaTrazaContableOrdenPagoRepositoryAdapter.java]).
  - **`contable/asiento`**: `JpaAsientoOrdenMaximoRepositoryAdapter` siembra el máximo con Criteria sobre `asiento`, `movcon`, `ingreso_asiento`, `valores` y los cierres del ejercicio ([JpaAsientoOrdenMaximoRepositoryAdapter.java]).
  - **`personas/persona`**: `JpaPersonaSugerenciaRepositoryAdapter` resuelve con Criteria y tupla el `EXISTS` sobre `chequera_serie`/`usuario_chequera_facultad`, los `LIKE` por término y el ranking por prefijo del apellido ([JpaPersonaSugerenciaRepositoryAdapter.java]).
- **refactor(audit)**: `AuditManualChange.sequence` se elimina —ya no hay correlativos fuera de JPA— y `src/test/resources/audit-coverage-exceptions.txt` queda sin excepciones; `AuditCoverageGuard` sigue bloqueando las escrituras que salteen el ciclo de vida de JPA ([AuditManualChange.java]).
- **perf(contable/asientoIngreso)**: medido en desarrollo sobre la regeneración de un día: 45–66 s y 5.255 sentencias → 14–17 s y ~2.700 sentencias (2.036 son el borrado/alta fila por fila con `IDENTITY` y 509 el N+1 de `chequera_cuota` que ya traía `PagoService.getPagos`). `bootstrap.yml` suma `rewriteBatchedStatements=true` en la URL del datasource y `hibernate.jdbc.batch_size` (`APP_HIBERNATE_JDBC_BATCH_SIZE`, 50 por defecto) con `order_inserts`/`order_updates` ([bootstrap.yml]).

### Fixed

- **fix(contable/asientoIngreso)**: la regeneración da de baja `chequera_pago_asiento` por día/tipo y no por pago, así que también limpia las filas huérfanas de pagos que ya no existen y las que quedaron con hora (Mercado Pago previo al 2026-11-21), que `/pago/items` no sumaba y los reportes legacy sí ([ChequeraPagoAsientoRepository.java]).

### Added

- **docs/sql**: `V433__movcon_asientos_mixtos.sql` (+ `rollback_V433.sql`) separa los comprobantes que compartían un mismo asiento de `movcon`: el ingreso (`MCo_TCo_ID = 3`) es dueño cuando participa; los bloques completos (2+ líneas y saldo cero) se mueven a un asiento nuevo con sus referencias y los de ajuste se reetiquetan sin tocar importes, respaldando las filas afectadas en `bk_*` y creando `uk_movcon_fecha_nrocomp_item`. `V434__chequera_pago_asiento_indice_fecha.sql` agrega el índice `(tipo_pago_id, fecha)` de `chequera_pago_asiento` (3,5 M de filas). Ambos son idempotentes por chequeo en `information_schema`.
- Tests: `ReservaCorrelativoAnualTest` y las IT de contraste que usan el SQL anterior como oráculo —`ChequeraEnvioAltasIT`, `CompraLecturasIT`, `PedidoItemsPendientesIT`, `TrazaContableOrdenPagoIT` y `AsientoOrdenMaximoIT`—, más los ajustes de `RegenerarAsientoIngresoUseCaseImplTest` a los puertos nuevos.

### Notes

- **DDL externo** (`ddl-auto: none`): `V433` (modifica datos: respaldo en `bk_*` y `rollback_V433.sql` documentado) y `V434` (índice de lectura). Sin dependencias nuevas, sin endpoints, DTOs ni permisos nuevos: el contrato público no cambia. Refactor interno + performance + reparación de datos ⇒ incremento **patch** (`12.10.0` → `12.10.1`).
- `docs/auditoria.md`, `docs/README.md` y `docs/hexagonal-compraPedidoSecuencia.mmd` dejan de citar `LAST_INSERT_ID`/`AuditManualChange.sequence`, que ya no existen.

> Based on `git diff HEAD` (staged, 2026-11-23): 80 archivos, +3089/−761 antes de esta documentación; 11 adaptadores `Jdbc*` eliminados (`JdbcChequeraEnvioAltaReaderAdapter`, `JdbcIngresoItemRepositoryAdapter`, `JdbcTrazaContableOrdenPagoRepositoryAdapter`, `JdbcAsientoOrdenMaximoRepositoryAdapter`, `JdbcPersonaSugerenciaRepositoryAdapter`, `EjercicioActualJdbcAdapter`, `PedidoItemsPendientesJdbcAdapter`, `CompraRecepcionPedidoJdbcAdapter` y los tres `*SecuenciaJdbcAdapter` de cotización, formalización y recepción), paquete nuevo `compras/correlativo`, puertos `AsientoIngresoReferenciaRepository` y `SecuenciaAnualRepository`, entidades `IngresoItemEntity`/`ChequeraEnvioAltaEntity` y las cuatro `*SecuenciaEntity`, DDL `V433`(+rollback)/`V434`, 7 tests (6 nuevos) y 10 diagramas `.mmd` + `docs/README.md`/`docs/auditoria.md` ajustados. No hay rutas, DTOs ni permisos nuevos y ninguna firma pública cambia ⇒ **patch**. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); los diagramas modificados se validaron con `mmdc`.

## [12.10.0] - 2026-11-21

### Added

- **chequera/envio**: envío masivo de chequeras por facultad y sede (migración de `frmCheqMail`), como job con un registro por operación —`CAPTURAR_CORREOS`, `EXTENDER_DEBITOS` y `MAILING`— sobre el padrón de altas (`vw_chequera_alta` + `chequera_serie.retenida`, en una sola consulta JDBC):
  - `GET /api/tesoreria/core/envio/chequera/altas/{lectivoId}/{facultadId}/{geograficaId}`, `POST /jobs`, `GET /jobs/{jobId}`, `POST /jobs/{jobId}/cancelar`, `POST /jobs/{jobId}/reintentar` y `GET /jobs/pendientes` ([EnvioChequeraController.java], [EnvioMasivoFacade.java], [EnvioJobService.java], [EnvioChequerasService.java], [EnvioJobWorker.java]).
  - Por fila: sin correo válido se omite (`SIN_CORREOS`/`OMITIDA`); con más de `umbralCuotasDeuda` cuotas impagas del lectivo (default 3, [RetencionPolicy.java]) se marca `retenida` y se envía notificación de deuda (`RETENIDA`); si no, se publica `SendChequeraEvent` con `bulk`/`actualizarCodigosBarras` (`ENCOLADA`) y `tesoreria-sender` confirma por `notificacion-resultado` tipo `CHEQUERA` (`ENVIADA`/`ERROR_SMTP`).
  - Worker `@Scheduled` con heartbeat, recuperación de jobs vencidos, cancelación y retención, configurable por `tesoreria.chequeras-envio.job.*`; un solo job activo por operación y etapa.
  - DDL externo `docs/sql/V430__chequeras_envio_job.sql` (`chequera_envio_job` y `chequera_envio_job_tarea`, idempotente) y permisos `chequeras.envio.consultar`/`.ejecutar`.
- **contable/asiento**: asignador de **orden contable** por fecha ([ReservarOrdenContableUseCase.java], [ReservarOrdenContableUseCaseImpl.java]): transacción `REQUIRES_NEW` con bloqueo de fila, reintentos ante conflicto de integridad y siembra del correlativo con el mayor orden de `asiento`, `movcon`, `ingreso_asiento` y `valores`; reemplaza el `1 + MAX(...)` en todos los flujos de asiento. DDL externo `docs/sql/V431__contable_asiento_secuencia.sql`.
- **contable/asientoApertura**: asiento de apertura (migración de `frmAsientoApertura`) con `POST .../asientoApertura/{ejercicioId}/preview` (clona el cierre del ejercicio anterior e invierte Debe/Haber) y `POST .../asientoApertura/{ejercicioId}` (alta con vínculo `Asiento Apertura` y `comprobanteId = 1`, rechazando ejercicios bloqueados) ([AsientoAperturaService.java], [AsientoAperturaController.java]); permisos `contable.asiento_apertura.calcular`/`.generar`.
- **contable/asientoCierre**: asientos de cierre (migración de `frmAsientoCierreRtdo` y `frmAsientoCierreActPas`) con variantes `RESULTADO` y `ACTIVO_PASIVO`: saldo (debe − haber) del período por cuenta de cierre, sentido invertido y sólo líneas con saldo distinto de cero; `GET|POST .../asientoCierre/{ejercicioId}/resultado[/preview]` y `.../activo-pasivo[/preview]` ([AsientoCierreService.java], [AsientoCierreController.java]); permisos `contable.asiento_cierre.calcular`/`.generar`.
- **contable/asientoManual**: asiento contable manual (migración de `frmAsiento`/`clsCtlContable.saveAsiento`) con alta (`POST /api/tesoreria/core/asientoManual`, número manual opcional que no puede pisar un asiento existente), consulta y baja por `{fecha}/{orden}`, y precarga de líneas desde planilla XLS con Apache POI (`POST /importar`, columnas `cuenta`/`debe`/`haber`) ([AsientoManualService.java], [AsientoManualController.java]); permisos `contable.asiento_manual.*`.
- **pagos/ordenPago**: orden de pago de proveedores (migración de `frmProvPagos` + `clsCtlCompras.savePago`) con `POST /api/tesoreria/core/pagos/ordenPago/preview`, `POST` y `GET /{proveedorMovimientoId}`: prefijo = ejercicio, numeración manual (con guarda de existencia), por última OP o por último comprobante (`aplicaPendiente`), un asiento por valor bajo el vínculo `Pago {prefijo}-{número} - {razón social} ({cuit})` y reconstrucción automática no destructiva de los asientos de facturas y entregas ([OrdenPagoService.java], [OrdenPagoPreparador.java], [AsientoPropuestoBuilder.java]); la notificación usa `NotificacionOrdenPagoPort` con adaptador legacy ([OrdenPagoNotificacionAdapter.java]).
- **pagos/ordenPagoDirecta**: orden de pago directa (migración de `frmPagoLibre` + `clsCtlCompras.saveDirecto`) con `POST .../pagos/ordenPagoDirecta/preview` y `POST`: gastos al debe y obligación `20101090099` al haber bajo el vínculo `Asiento OP Directa`, un asiento por valor y la regla del legacy que fuerza un asiento nuevo cuando el valor comparte fecha y orden con el encabezado ([OrdenPagoDirectaPreparador.java]).
- **pagos/trazaContable**: reconstrucción de la traza contable de una OP (migración de `frmReconstruirAsiento` + `clsCtlOPago.reconstructContable`) con `GET .../pagos/trazaContable/{proveedorMovimientoId}` (dry-run) y `POST .../reconstruir`: diff multiconjunto por comprobante, detección de asientos compartidos (`requiereForzar`) y creación sólo de los asientos faltantes de facturas, entregas y valores ([TrazaContableCalculator.java], [TrazaContableService.java]); permisos `pagos.traza.consultar`/`.reconstruir`.
- **pagos/facturaCompra**: factura de compra (migración de `clsCtlCompras.saveCompra` + `clsCtlArticulo.saveCompra`) con `POST /api/tesoreria/core/pagos/factura`, `GET /{proveedorMovimientoId}` y `GET /existe/{proveedorId}/{comprobanteId}/{prefijo}/{numeroComprobante}`: líneas por artículo con el signo de `comprobante.debita`, vínculo `Factura de Compra {prefijo}-{número}`, concepto `Fac: {prefijo}-{número}` y alta firmada en `proveedor_articulo`; rechaza duplicados por proveedor + comprobante + prefijo + número ([FacturaCompraService.java]); permisos `pagos.factura.crear`/`.consultar`.
- Slices de apoyo para las órdenes de pago: `pagos/valorMovimiento`, `pagos/proveedorValor`, `pagos/proveedorPago`, `pagos/entrega` y `contable/bancoMovimiento`, más el caso de uso `GetProveedorArticulosByProveedorMovimientoIdUseCase` en `compras/proveedorArticulo`.
- Permisos nuevos en `src/main/resources/permisos.yaml` para envío de chequeras, asientos manuales/apertura/cierre, facturas, órdenes de pago, traza contable, costos y valores.
- Tests de los slices nuevos y de los flujos modificados: `EnvioChequerasServiceTest`, `EnvioMasivoFacadeTest`, `GetChequeraEnvioAltasUseCaseImplTest`, `ChequeraEnvioAltaTest`, `RetencionPolicyTest`, `EnvioChequeraControllerTest`, `ReservarOrdenContableUseCaseImplTest`, `AsientoAperturaServiceTest`, `AsientoCierreServiceTest`, `AsientoManualServiceTest`, `DeleteAsientoUseCaseImplTest`, `FacturaCompraServiceTest`, `TrazaContableCalculatorTest`, `CreateOrdenPagoUseCaseImplTest`, `CreateOrdenPagoDirectaUseCaseImplTest`, `AsientoPropuestoBuilderTest`/`AsientoPropuestoBuilderDirectaTest` y `AsientoInflacionServiceTest`, además de los ajustes en las suites de `asientoIngreso`, `cuentaMovimiento` y `NotificacionResultadoListener`.

### Changed

- La numeración de asientos deja de calcularse con `1 + MAX(...)`: `ContabilidadService.nextAsiento` queda `@Deprecated` y delega en `ReservarOrdenContableUseCase`, y usan el asignador `AsientoInflacionService`, la regeneración de asiento de ingreso, `CostoService`, la orden de pago y la factura de compra ([ContabilidadService.java], [AsientoInflacionService.java]).
- `SendChequeraEvent` suma `bulk` y `actualizarCodigosBarras` (aditivo, con default `false`), y `MailChequeraService` expone una sobrecarga que los propaga; la firma anterior sigue delegando con `false`/`false` ([SendChequeraEvent.java], [MailChequeraService.java]).
- `NotificacionResultadoListener` correlaciona también las referencias tipo `CHEQUERA` y registra el acuse por fila del job de envío, además de `PERSONA_SUSPENDIDO` ([NotificacionResultadoListener.java]).
- La baja de asiento pasa a ser por comprobante (`DeleteAsientoUseCase.deleteAsiento(fecha, orden, comprobanteId)`): sólo borra las líneas propias y aborta con `AsientoConflictoException` si el asiento está compartido; `AsientoInflacionController`, `CostoController` y `AsientoManualController` la traducen a `409` ([DeleteAsientoUseCase.java], [CuentaMovimientoService.java]).
- La regeneración del asiento de ingreso re-reserva el orden cuando el mapa lo comparte con otro comprobante, borra sólo las líneas del comprobante de ingreso (abortando si hay ajenas), guarda `chequera_pago_asiento.fecha` como día contable y filtra el resumen por `comprobanteId = 3`; deja de usar `ContabilidadService` ([RegenerarAsientoIngresoUseCaseImpl.java], [AsientoIngresoResumenBuilder.java]).
- `SheetService` ignora las líneas `movcon` que no son del comprobante de ingreso, y `AsientoInflacionService` crea/actualiza la cabecera `asiento` con vínculo `Asiento Inflación` y borra únicamente sus líneas ([SheetService.java], [AsientoInflacionService.java]).
- `chequera/chequeraSerie` suma `MarcarRetenidaUseCase`, que escribe sólo `retenida` (sin pasar por el PUT completo) para el envío masivo; `compras/proveedorMovimiento` suma `GetLastProveedorMovimientoByComprobanteUseCase` y helpers de numeración; `contable/ejercicio` suma `GetEjercicioByFechaUseCase` y `EjercicioNoEncontradoException`.

### Fixed

- `permisos.yaml` no parseaba: la entrada de `contable.asiento_manual.crear` había quedado dentro de un comentario (`# --- Contable: asiento manual ---  - aplicacion: TESORERIA`), de modo que sus claves se sumaban como duplicados del permiso anterior y el arranque del servicio fallaba al cargar el manifiesto. El archivo vuelve a ser una secuencia válida de 66 claves.
- `docs/sql/V432__movcon_unicidad.sql` renumera los `(MCo_Fecha, MCo_NroComp, MCo_Item)` duplicados al final de su asiento (sin borrar líneas ni alterar importes) y agrega `uk_movcon_fecha_nrocomp_item`, que el nuevo esquema de asientos necesita para no repetir ítems.

### Notes

- **DDL externo** (`ddl-auto: none`): `V430__chequeras_envio_job.sql`, `V431__contable_asiento_secuencia.sql` y `V432__movcon_unicidad.sql`. Sin dependencias nuevas (el `pom.xml` sólo cambia de versión) y sin `@Query` ni `@RequestParam` nuevos.
- Los contratos existentes no cambian: todo lo nuevo son rutas, DTOs, permisos y tablas aditivas; los flags de `SendChequeraEvent` son opcionales. Por eso el incremento es **minor** (`12.9.0` → `12.10.0`).

> Based on `git diff HEAD` (staged, 2026-11-21): 332 archivos, +14522/−82 antes de esta documentación; slices nuevos `chequera/envio`, `contable/asiento` (secuencia), `contable/asientoApertura`, `contable/asientoCierre`, `contable/asientoManual`, `contable/bancoMovimiento`, `pagos/ordenPago`, `pagos/facturaCompra`, `pagos/proveedorPago`, `pagos/proveedorValor`, `pagos/valorMovimiento`, `pagos/entrega` y `compras/proveedorArticulo`; rutas nuevas en `/api/tesoreria/core/{envio/chequera,asientoApertura,asientoCierre,asientoManual,pagos/ordenPago,pagos/ordenPagoDirecta,pagos/trazaContable,pagos/factura}`; DDL `V430`/`V431`/`V432`; 6 slices existentes ampliados y el listener de correo con acuse de chequeras. Rutas y DTOs existentes intactos + capacidades nuevas ⇒ incremento **minor**. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); los diagramas se validaron con `mmdc` y `permisos.yaml` se parseó con `js-yaml`.

## [12.9.0] - 2026-11-19

### Added

- **Sumas y saldos en JSON** (`controller/facade/BalanceController`, capa legacy a propósito como el mayor): `POST /api/tesoreria/core/balance/sumasysaldos/consulta` (también `/balance/sumasysaldos/consulta`) recibe `{desde, hasta}` y devuelve una fila por cuenta imputable (grado 5, también las sin movimientos) con saldo inicial de débitos/créditos, débitos y créditos del período, saldo deudor/acreedor y los totales por columna; valida que ambas fechas caigan en el mismo ejercicio (`MayorConsultaException`) ([BalanceController.java], [SumasSaldosService.java], [SumasSaldosFila.java], [SumasSaldosRequest.java], [SumasSaldosResponse.java], [SaldosCuenta.java])
- `ContabilidadService.saldosPorCuenta`: saldo inicial y movimientos del período de todas las cuentas en tres consultas agrupadas (apertura del ejercicio, movimientos anteriores al período y período), con la clave de cuenta normalizada ([ContabilidadService.java])
- Slice `contable/cuentaMovimiento`: caso de uso `SumarPorCuentaUseCase` y consulta derivada `findAllByFechaContableBetweenAndApertura` con proyección cerrada (sólo cuenta, sentido e importe) y suma por cuenta en el adaptador (`debita = 1` debe, `debita = 0` haber), sin `@Query` ([SumaCuenta.java], [MovimientoImporteProjection.java], [SumarPorCuentaUseCase.java], [SumarPorCuentaUseCaseImpl.java], [CuentaMovimientoRepository.java], [JpaCuentaMovimientoRepository.java], [JpaCuentaMovimientoRepositoryAdapter.java], [CuentaMovimientoService.java])
- **chequera/emision**: aviso bloqueante `SIN_ARANCEL_TIPO` en el borrador cuando no hay tipo de arancel, con `ReglasEmision.LECTIVO_ARANCELES_HABILITADOS = 37` como umbral del combo ([ReglasEmision.java], [BorradorEmisionService.java])
- Tests `SumasSaldosServiceTest` y `ContabilidadSaldosPorCuentaTest`, más casos nuevos en `BorradorEmisionServiceTest` (herencia y reparación del arancel, combo filtrado) y `EmisionChequeraServiceTest` (emisión sin arancel y herencia desde la serie)

### Changed

- El Excel `GET /balance/sumasysaldos/{desde}/{hasta}` usa el mismo cálculo por lotes (`SumasSaldosService.filas`): pasa de hasta 3 consultas por cuenta a 3 consultas en total. Las columnas, los importes y la regla de saldo no cambian; se siguen listando todas las cuentas de grado 5, también las sin movimientos ([BalanceService.java])
- **chequera/emision**: `arancelTipos` del borrador respeta `cboArancelTipo` del legacy: con `lectivoId >= 37` sólo ofrece los tipos con `habilitado = 1` (`ArancelTipoService.findAllHabilitados`); con lectivos viejos ofrece todos. El arancel que ya tiene el borrador se agrega siempre, aunque hoy esté deshabilitado, para no dejar el combo sin su valor actual ([BorradorEmisionService.java], [ArancelTipoService.java])
- `CuentaPersistenceTest` y `BalanceControllerMayorTest` se adaptan a los colaboradores nuevos

### Fixed

- **chequera/emision**: el borrador deja de nacer con `arancelTipoId = 0`. Si el request no trae un arancel válido se hereda el de la serie (`resolverArancelTipo`), y un borrador `ABIERTO` que quedó en `0` se repara al retomarlo (`heredarArancelDeLaSerie`: copia el arancel de la chequera y reconstruye las cuotas con `BorradorFactory`, igual que «Guardar»), porque `chequera_serie.ChS_ArT_ID` y `chequera_cuota.arancel_tipo_id` son FK a `arancel_tipo` ([BorradorEmisionService.java])
- **chequera/emision**: la emisión resuelve el arancel antes de escribir (`resolverArancelTipo`): hereda el de la serie existente cuando el borrador trae `0`, valida que exista en `arancel_tipo` y, si no hay arancel, falla con `EmisionException(SIN_ARANCEL_TIPO)` ⇒ `422` en lugar del `500` de integridad referencial. El `arancel_tipo_id` de la cuota tampoco persiste el `0` del borrador (`arancelTipoDeCuota`) ([EmisionChequeraService.java], [EmisionExceptionHandler.java])

### Notes

- **Corrección de documentación**: la refactorización de sumas y saldos (merge #537) se había anotado en el `CHANGELOG` bajo un encabezado `[12.6.0] - 2026-11-18` duplicado y fuera de orden, sin bump de versión. Su contenido queda en esta release, que además normaliza el archivo en orden descendente.
- Sin DDL externo, sin dependencias nuevas y sin `@Query` nuevos. Los contratos existentes no cambian: se agrega un endpoint y se corrigen reglas de negocio de la emisión.

> Based on `git diff HEAD` (staged, 2026-11-19) + `git diff` de `bb55b628` (merge #537, ya en `develop`): el diff local toca `BorradorEmisionService`, `EmisionChequeraService`, `ReglasEmision` y sus dos tests (285 inserciones, 12 borrados); el balance aporta `BalanceController` (`POST /sumasysaldos/consulta`), `SumasSaldosService`/`SumasSaldosFila`/`SumasSaldosRequest`/`SumasSaldosResponse`, `SaldosCuenta`, `ContabilidadService.saldosPorCuenta`, `BalanceService` y el caso de uso `SumarPorCuentaUseCase` en `contable/cuentaMovimiento`. Un endpoint JSON nuevo (capacidad pública aditiva) + correcciones de la emisión ⇒ incremento **minor** (`12.8.0` → `12.9.0`). Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); los diagramas se validaron con `mmdc`.

## [12.8.0] - 2026-11-18

### Added

- **chequera/emision**: reparación masiva de **chequeras incompletas** (migración de `frmIncompletas` de `prjChequera`), como job de dos etapas dentro del slice existente:
  - `POST /api/tesoreria/core/emision/chequera/incompletas/borradores` (`202`): crea el job de la etapa `BORRADORES` a partir de `lectivoId`, `facultadId`, `geograficaId` y `claseChequeraId` (los cuatro obligatorios) más `soloNoEnviadas` y una lista opcional `chequeraIds` para una reparación puntual. El padrón sale de la vista `vw_chequera_incompleta` (misma consulta que la pantalla, ya expuesta por `GET /chequeraSerie/incompletas/{lectivoId}/{facultadId}/{geograficaId}/clase/{claseChequeraId}`), sin las series dadas de baja.
  - `POST .../job/{jobId}/emision` (`202`): etapa `EMISION` sobre los borradores del job de origen; con `borradorIds` emite sólo esos, sin él emite todos los que quedaron en `BORRADOR_CREADO`/`BORRADOR_REUTILIZADO`.
  - `GET .../job/{jobId}` (job + tareas), `POST .../job/{jobId}/cancelar` y `GET .../job/pendientes`. También responde en la ruta corta `/emision/chequera/incompletas`.
  - Etapa `BORRADORES`: por serie, crea o **reutiliza** el borrador abierto (sincronizando beca y `hpum` con la serie) y completa las cuotas con `FuenteCompletado.PLANTILLA`; no escribe en `chequera_*`. Etapa `EMISION`: emite con `forzarNueva=false` y clave de idempotencia `incompletas:{borradorId}`, y después extiende el débito con `ChequeraService.extendDebito` (una falla ahí se loguea y no revierte la emisión, igual que el legacy).
  - Omisiones registradas por tarea sin abortar el job: `SUSPENDIDO` (persona suspendida), `BAJA` (chequera de baja), `PAGADA` (totalmente paga), `SIN_DISENO` (sin diseño de cuotas para facultad/lectivo/tipo), `BORRADOR_NO_ABIERTO`; los errores de negocio quedan en la tarea como `codigo` + `mensaje`.
  - Worker `@Scheduled` en el executor propio `chequerasIncompletasJobExecutor` (1 hilo, cola 1): reclama un job pendiente, procesa tarea por tarea en su propia transacción, sostiene `heartbeat`, reencola jobs vencidos y cancela entre tareas. Retención de finalizados a los 30 días (cron `04:50`). Config con defaults: `tesoreria.chequeras-incompletas.job.{delay-ms:5000, recovery-delay-ms:300000, stale-minutes:15, retention-days:30}`.
  - Sólo un job activo por etapa: dos altas simultáneas responden `409 INCOMPLETAS_JOB_ACTIVO`.
- `GET /api/tesoreria/core/emision/chequera/borradores/{borradorId}/impresion`: snapshot `BorradorImpresion` (persona, facultad, tipo, lectivo, arancel, alternativa, beca, `hpum`, `fecha` y cuotas con vencimientos e importes del borrador, más `total` de lo adeudado) para que `tesoreria-sender` imprima el borrador con la leyenda BORRADOR. Sólo se permite sobre borradores `ABIERTO` (`409 BORRADOR_NO_ABIERTO`). Sin `@RequierePermiso`: lo consume el sender servicio-a-servicio y la pantalla que lo dispara ya está protegida.
- `BorradorResponse` suma `personaApellido`, `personaNombre`, `lectivoNombre`, `geograficaId` y `geograficaNombre` (campos aditivos, resueltos en `BorradorEmisionService.enriquecer`; si el catálogo no los encuentra quedan en `null`). `CrearBorradorRequest` acepta `becaResolucion`, `becaFecha`, `becaUserId` y `hpum`.
- Permisos `chequeras.incompletas.consultar` y `chequeras.incompletas.generar` en `permisos.yaml`, aplicados con `@RequierePermiso` en los endpoints nuevos del job.
- DDL (externo, `ddl-auto: none`): `docs/sql/V428__chequeras_incompletas_job.sql` crea `chequera_incompleta_job` y `chequera_incompleta_job_tarea` (`CREATE TABLE IF NOT EXISTS`, FK con `ON DELETE CASCADE` y único por `job_id` + `chequera_id`); `docs/sql/V429__descartar_borradores_duplicados.sql` deja un único borrador `ABIERTO` por chequera (y por persona/lectivo cuando la chequera todavía no existe), con tabla temporal y `estado = 'DESCARTADO'`.
- Tests: `CompletarChequerasIncompletasServiceTest` (padrón, omisiones, creación/reutilización del borrador, emisión + `extendDebito`), `IncompletasChequerasFacadeTest` (filtros, job activo, padrón vacío, emisión selectiva, cancelación) y `EmisionChequeraServiceTest` (preservación de beca/`hpum` y login en `usuario_id`); se amplía `BorradorEmisionServiceTest` (beca/`hpum` de la serie y reutilización del borrador abierto).

### Changed

- **Un solo borrador abierto por chequera**: `BorradorEmisionService.crearBorrador` devuelve el borrador `ABIERTO` existente en lugar de crear un duplicado —por serie (`facultad`, `tipo`, `chequeraSerieId`) o, cuando la chequera todavía no existe, por persona/documento/lectivo/facultad/tipo— sin recalcular sus cuotas, para no perder ediciones. Se agregan las consultas derivadas `findFirstBy…OrderByBorradorIdDesc` en `JpaBorradorChequeraRepository` y `findAbiertoBySerie`/`findAbiertoByNueva` al puerto `BorradorChequeraRepository`.
- Beca y `hpum` del borrador se preservan desde la serie cuando el request no los trae (una reparación de una chequera existente ya no borra la beca ni recalcula sin ella).
- La emisión sobre una serie existente **sincroniza** `chequera_total` y `chequera_alternativa` (actualiza la fila del producto y agrega las faltantes, conservando el importe pagado) en lugar de borrarlas y recrearlas; se agrega un `flush` explícito antes de las alternativas porque Hibernate ejecuta los `INSERT` antes de los `DELETE` del mismo flush.
- `chequera_serie.usuario_id` guarda el **login** (FK a `usuario.login`), resuelto desde `SolicitudEmision.usuarioLogin` (jobs), desde `usuarioId` vía `UsuarioService`, o desde el login del borrador sólo si existe en `usuario`; nunca el id numérico, y `NULL` cuando no se puede resolver.
- `EmisionExceptionHandler`: `INCOMPLETAS_JOB_ACTIVO` e `INCOMPLETAS_JOB_NO_CANCELABLE` → `409`; `INCOMPLETAS_JOB_INEXISTENTE` → `404`; el resto de los códigos nuevos (`INCOMPLETAS_FILTRO_INCOMPLETO`, `INCOMPLETAS_SIN_TAREAS`, `INCOMPLETAS_SIN_BORRADORES`) → `422`.

### Notes

- **Antes de desplegar**: aplicar `V428` y `V429` (`ddl-auto: none`). `V428` es aditivo; `V429` es una limpieza única e idempotente de borradores duplicados.
- Los números `V426`/`V427` ya quedaron usados por la release `12.7.1` (renombre de columnas del borrador); por eso esta release empieza en `V428`. Sin dependencias nuevas y sin `@Query` nuevos.
- Diagrama actualizado: [`docs/hexagonal-emisionChequera.mmd`](docs/hexagonal-emisionChequera.mmd).

> Based on `git diff HEAD` (staged, 2026-11-18): 31 archivos nuevos y 14 modificados de producción del slice `hexagonal/chequera/emision` (45 archivos), 4 tests (3 nuevos), `docs/sql/V428__chequeras_incompletas_job.sql`, `docs/sql/V429__descartar_borradores_duplicados.sql` y `permisos.yaml`. Todo lo nuevo son endpoints, permisos, tablas y job del slice; `BorradorResponse`/`CrearBorradorRequest` sólo suman campos y la emisión existente mantiene rutas y JSON ⇒ incremento **minor** (`12.7.1` → `12.8.0`). Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); el diagrama se validó con `mmdc`.

## [12.7.1] - 2026-11-17

### Added

- `docs/sql/V426__chequera_borrador_sin_prefijo.sql` y `docs/sql/V427__chequera_borrador_cuota_sin_prefijo.sql`: renombran las columnas de las dos tablas del borrador en las bases donde se crearon con prefijo. Son idempotentes (guard por `information_schema`: si `chb_id`/`chbc_id` ya no existe, el script no hace nada) y usan `CHANGE COLUMN` con el tipo completo porque `RENAME COLUMN` recién existe desde MySQL 8.0. Se aplican `V426` (padre) antes de `V427` (hija); la FK `fk_chequera_borrador_cuota_borrador` se conserva.

### Changed

- **chequera/emision**: `BorradorChequeraEntity` y `BorradorCuotaEntity` mapean las columnas sin prefijo en `chequera_borrador` y `chequera_borrador_cuota`. Las PK pasan a `chequera_borrador_id` y `chequera_borrador_cuota_id`, el resto pierde `chb_`/`chbc_` y los ordinales de vencimientos e importes van al final (`vencimiento_1`, `importe_original_1`, `importe_borrador_1`, y 2/3), para no dejar columnas que empiecen con dígito. El `@Version` del borrador queda en `version`; el *optimistic locking* no cambia.
- `docs/sql/V423__chequera_borrador_emision.sql` queda con los nombres definitivos: aplica a instalaciones nuevas, no a bases que ya tengan la tabla creada con prefijo.

### Notes

- **Antes de desplegar**: en bases que ya tengan `V423` aplicado, ejecutar `V426` y luego `V427` (`ddl-auto: none`). No cambian rutas, DTOs, JSON, permisos ni tablas ajenas al borrador. Aplicado en `tesium` el 2026-11-17.

> Based on `git diff HEAD` (staged, 2026-11-17): renombre de columnas en `BorradorChequeraEntity` (29 `@Column`; `emitido_at` queda igual) y `BorradorCuotaEntity` (25, incluido el `@JoinColumn` de `borrador_id` y la `@UniqueConstraint`), `V423` reescrito con los nombres definitivos y los scripts nuevos `V426`/`V427`. Sólo cambia la persistencia interna de dos tablas propias del slice `chequera/emision`; no toca rutas, DTOs, JSON, permisos ni dependencias ⇒ incremento **patch** (`12.7.0` → `12.7.1`).

## [12.7.0] - 2026-11-17

### Added

- **Asiento Ingreso** (`hexagonal/contable/asientoIngreso`), migración de `frmAsientoIngreso` de `tesoreria.vb6`:
  - `GET /api/tesoreria/core/asientoIngreso/{fecha}/{tipoPagoId}` (alias `/asientoIngreso/...`): totales, cuadre, orden contable, `vinculo` y líneas con nombre de cuenta del asiento de una fecha y un tipo de pago. Fechas como `yyyy-MM-ddT00:00:00Z`, igual que el legacy.
  - `POST /api/tesoreria/core/asientoIngreso/{fecha}/{tipoPagoId}/regenerar`: reproduce `clsCtlPagos.regenerarAsientoIngreso` en una sola transacción. Reutiliza el `ordenContable` de `ingreso_asiento`, borra el asiento anterior, regenera `chequera_pago_asiento` por pago (debe por `facultadpagocuenta`, haber por `lectivo_total_imp`), consolida `movcon` desde `/pago/items` + `ingreso_items` y devuelve las cuentas faltantes. Valida ejercicio y todas las cuentas de pago antes de escribir (el legacy abortaba en el primer pago con un `MsgBox`).
  - `POST /api/tesoreria/core/asientoIngreso/masivo/{fechaDesde}/{fechaHasta}` (202), `GET .../masivo/{jobId}` y `POST .../masivo/{jobId}/cancelar`: job persistido (días × tipos de pago) procesado por un worker con heartbeat, recuperación de jobs vencidos, cancelación entre tareas y retención de finalizados. DDL `docs/sql/V425__contable_asiento_ingreso_job.sql`.
  - Sin `@Query` nuevos. Reusa `ContabilidadService`, `PagoService.getPagos/getItems`, `ChequeraPagoAsientoService`, `FacultadPagoCuentaService`, `LectivoTotalImputacionService` y `ChequeraSerie(Reemplazo)Service`.
- `ingreso_items` se lee con `JdbcClient` (tabla legacy sin PK simple e `iit_importe` `double`).
- Permisos `contable.asiento_ingreso.consultar`, `.regenerar` y `.masivo` en `permisos.yaml`, con `@RequierePermiso` en los endpoints nuevos.
- Auditoría: `CuentaMovimientoEntity`, `AsientoEntity` y `ChequeraPagoAsiento` se resumen con `AuditBulkScope` por tarea; `AsientoIngresoJobEntity` y `AsientoIngresoJobTareaEntity` quedan excluidos.
- Configuración nueva en `bootstrap.yml`: `tesoreria.asiento-ingreso.max-dias` (tope de días del rango masivo, 366 por defecto) y `tesoreria.asiento-ingreso.job.{delay-ms,recovery-delay-ms,stale-minutes,retention-days}`; `TESORERIA_AUDIT_EXCLUDED_ENTITIES` excluye las dos entidades del job.
- Tests del caso de uso de regeneración, del resumen, del alta del masivo y del controller.
- **Semilla de roles como código** (`hexagonal/usuarios/rol`), sin REST nuevo:
  - `src/main/resources/roles.yaml` (fuente de verdad) declara `ADMIN_TESORERIA`, `OPERADOR_CHEQUERAS`, `OPERADOR_COMPRAS_PAGOS` y `CONSULTA_EXTERNO` con su matriz; `permisos` acepta claves exactas y comodines (`*`, `modulo.*`).
  - `RolManifestLoader`, `SyncRolesUseCase`/`SyncRolesUseCaseImpl` y `RolesManifestSyncRunner` (`@Order(2)`, después del manifiesto de permisos) crean los roles faltantes, actualizan `descripcion`/`activo` y **reconcilian `rol_permiso` sólo para los roles declarados**; los roles creados desde la UI no se tocan y las excepciones por usuario siguen en `usuario_permiso`. El manifiesto vacío se rechaza y una clave exacta inexistente aborta el arranque.
  - `findByAplicacionAndNombre` derivado en el puerto `RolRepository` y en `JpaRolRepository` (sin `@Query`), y `PermisoManifestSyncRunner` pasa a `@Order(1)` para que las claves existan antes de asignarlas.
  - Config `app.roles.manifest` y `app.roles.manifest-sync.{enabled,dry-run}` (`APP_ROLES_MANIFEST*`). DDL offline/idempotente `docs/sql/V424__roles_semilla.sql` (espeja la matriz, crea las tablas RBAC si faltan y no crea claves de permiso).
  - Tests `RolManifestLoaderTest` y `SyncRolesUseCaseImplTest`.

### Fixed

- `FacultadPagoCuentaException` usaba `{}` en `MessageFormat` (inválido): lanzaba `IllegalArgumentException` en lugar del rechazo de negocio al faltar la cuenta de pago.

### Notes

- **Antes de desplegar**: aplicar `V424` y `V425` (`ddl-auto: none`). No se modifican tablas existentes. Mantener `permisos.yaml` completo: el primer arranque reconcilia `rol_permiso` de los roles semilla y **quita** las claves que el rol tenga y `roles.yaml` no declare.

> Based on `git diff HEAD` (staged, 2026-11-17): 57 archivos nuevos de producción y 6 tests en `hexagonal/contable/asientoIngreso`, 7 archivos nuevos del slice `usuarios/rol`, `roles.yaml`, `permisos.yaml`, `bootstrap.yml`, `ChequeraPagoAsientoRepository`, `ChequeraSerieControlRepository`, `IngresoAsientoRepository`, `FacultadPagoCuentaException` y `V424`/`V425`. Sólo agrega slice, endpoints, claves de permiso y semilla de roles, sin cambiar contratos existentes ⇒ incremento **minor** (`12.6.0` → `12.7.0`). Sin dependencias nuevas; el DDL nuevo es aditivo.

## [12.6.0] - 2026-11-17

### Added

- **Emisión individual de chequeras** (`hexagonal/chequera/emision`), migración de `frmImpChequera` de `tesoreria.vb6`:
  - `GET /api/tesoreria/core/emision/chequera/contexto/{personaId}/{documentoId}/{lectivoId}`: persona, domicilio (con validez de mails), deuda vs. `setup.cuotasPermitidas`, series del lectivo (con pagada, última emisión, sede, arancel y baja) y permisos efectivos.
  - Las chequeras dadas de baja no se pueden editar ni emitir: `409 CHEQUERA_DE_BAJA` al crear el borrador sobre una serie de baja y al emitir sin forzar una nueva.
  - `POST /borradores`, `GET|PUT|DELETE /borradores/{id}`, `GET /borradores/pendientes`, `POST /borradores/{id}/completar` (`DISENO|PLANTILLA|GUARDADAS`), `POST /borradores/{id}/politica/{productoId}/{alternativaId}/{cuotaId}` y `POST /borradores/{id}/emision`.
  - Borrador persistido con *optimistic locking* (`version`), idempotencia por `claveIdempotencia` y retención diaria a 30 días.
  - Emisión transaccional: numeración con bloqueo pesimista (`chequera_serie_control`), alta/actualización de `chequera_serie`, cuotas con código de barras RapiPago de 50 dígitos + i2of5, `chequera_total`, `chequera_alt`, `debito.fechaVencimiento`, pagos y `track`.
  - Reglas de paridad en `ReglasEmision` y `BorradorFactory` (beca con producto 2 excluido, `calculaBeca`, manual/compensada/pagada, descuento por pago en término, corte 202108, redondeo `HALF_UP` a 2 decimales, validación de importes/vencimientos).
  - Errores estructurados (`{codigo, mensaje}`): `DEUDA_EXCEDIDA`, `SIN_PERMISO_OVERRIDE`, `MOTIVO_OVERRIDE_REQUERIDO`, `BORRADOR_DESACTUALIZADO`, `CUOTA_INCONSISTENTE`, etc.
- DDL `docs/sql/V423__chequera_borrador_emision.sql` (`chequera_borrador`, `chequera_borrador_cuota`).
- Permisos `chequeras.emision.individual` y `chequeras.emision.forzar` en `permisos.yaml`.
- `BorradorResponse` incluye `facultadNombre` y `tipoChequeraNombre`, resueltos en `BorradorEmisionService.enriquecer` (el nombre se omite, sin romper la respuesta, si el catálogo no lo encuentra).
- Tests `ReglasEmisionTest`, `CodigoI2of5Test`, `BorradorFactoryTest` (cuotas inmutables), `BorradorEmisionServiceTest` (nombres de facultad y tipo de chequera en el borrador) y `EmisionDtoMapperTest`.
- `UpdateChequeraSerieUseCaseImpl` ahora copia HPUM y datos de beca (antes el `PUT` los descartaba).

### Fixed

- Las cuotas que en la chequera real están **pagadas, dadas de baja, compensadas o marcadas como manual** ya no se pueden modificar desde el borrador: `CuotaDto.editable` viene en `false` y un cambio real sobre ellas responde `409 CUOTA_INMUTABLE` (un payload con los mismos valores se acepta sin tocar nada). El candado de origen se persiste en `bloqueado`; editar una cuota en el borrador ya no la bloquea para las siguientes ediciones (antes `bloqueado` se recalculaba desde `manual`).
- `incluyeBarras` arranca en **false** al crear un borrador (el legacy deja `chkCodigoBarras` destildado) y la lectura del borrador ya no lo fuerza a `true` cuando la columna viene nula.

### Notes

- El descuento por pago en término se aplica después de beca/arancel; en el legacy lo pisaba el recálculo.
- **Antes de desplegar**: aplicar `V423` (`ddl-auto: none`); son tablas nuevas (`chequera_borrador`, `chequera_borrador_cuota`) y no se modifican las existentes.

> Based on `git diff HEAD` (staged, 2026-11-17): 46 archivos nuevos de producción y 5 tests en `hexagonal/chequera/emision`, más `UpdateChequeraSerieUseCaseImpl`, `LectivoAlternativaRepository`/`LectivoAlternativaService`, `permisos.yaml` (`chequeras.emision.*`) y `V423`. Sólo agrega slice, rutas y claves de permiso; `UpdateChequeraSerieUseCaseImpl` completa campos que antes no copiaba sin cambiar su firma ⇒ incremento **minor** (`12.5.0` → `12.6.0`). Sin dependencias nuevas; el DDL nuevo es aditivo.

## [12.5.1] - 2026-11-16

### Fixed

- **Asiento de la reimpresión de facturas y notas de crédito** (`GET /proveedorMovimiento/{id}/impresion-compra`): el asiento se netea por cuenta. Se suma el debe y el haber de cada cuenta del comprobante y sólo se informa la diferencia, en el debe si es positiva y en el haber si es negativa. Las cuentas que se compensan (mismo importe en el debe y en el haber) ya no se imprimen, y `totalDebe` y `totalHaber` salen de las líneas netas. Antes se informaban todas las líneas ligadas al comprobante, con la misma cuenta repetida en las dos columnas. Por ejemplo, la factura `0007-00118482` pasa de 4 líneas a 2 (`40102010005 … RECT` al debe y `20101090099 Obligaciones a Pagar` al haber, 364.893,02 en cada columna). Orden de las líneas: primero el debe y después el haber.
- Tests de `GetCompraImpresionUseCaseImplTest`: nota de crédito y factura con una cuenta compensada, cuenta con importes distintos en debe y haber, y respaldo por fecha y orden contable.

## [12.5.0] - 2026-11-13

### Added

- **Datos de impresión de facturas y notas de crédito de compras** (`hexagonal/compras/proveedorMovimiento`): `GET /proveedorMovimiento/{proveedorMovimientoId}/impresion-compra` (también `/api/tesoreria/core/proveedorMovimiento/{id}/impresion-compra`) devuelve el comprobante listo para imprimir («Ingreso de Comprobante de Compras» del legacy, `rptIngresoCompra`): cabecera (`comprobanteDescripcion`, `numero` `0000-00000000`, `prefijo` y `numeroComprobante` sueltos, `fechaComprobante`, `fechaAnulacion`, `concepto`, `importe` con su signo), proveedor (`razonSocial`, `domicilio`, `cuit`), `detalle` de artículos (`articulo`, `concepto`, `cantidad`, `precioUnitario`, `precioFinal`) y el asiento contable del comprobante, con todas las líneas ligadas a él en `movcon.proveedormovimiento_id` como hace el reporte de VB6 (`fechaContable`, `ordenContable`, `asiento` con `numeroCuenta`, `nombreCuenta`, `debe` y `haber`, el debe primero, con `totalDebe` y `totalHaber`). `404` si el comprobante no existe y `409` si es una orden de pago (esa se pide en `/impresion`). Una nota de crédito sale con los importes negativos tal como están guardados.
- `GetCompraImpresionUseCase` y su implementación (reutilizan `ProveedorArticuloService` y `FindAllByAsientoUseCase`, este último sólo como respaldo si el comprobante no tiene líneas ligadas), modelo `CompraImpresion`, excepción `ComprobanteEsOrdenPagoException` y `CompraImpresionResponse`.
- Slice `cuentaMovimiento`: `FindAllByProveedorMovimientoIdUseCase` (+ impl), `findAllByProveedorMovimientoId` en el puerto `CuentaMovimientoRepository`, `JpaCuentaMovimientoRepository` y su adaptador (consulta derivada, sin SQL nativo).
- Tests `GetCompraImpresionUseCaseImplTest` y tres casos nuevos en `ProveedorMovimientoControllerTest`.

## [12.4.0] - 2026-11-12

### Added

- **Datos de impresión de la orden de pago** (`hexagonal/compras/proveedorMovimiento`): `GET /proveedorMovimiento/{proveedorMovimientoId}/impresion` (también `/api/tesoreria/core/proveedorMovimiento/{id}/impresion`) devuelve la orden lista para imprimir: cabecera (`numero` `0000-00000000`, más `prefijo` y `numeroComprobante` sueltos, `fechaComprobante`, `concepto`, `fechaAnulacion`), datos del proveedor (`razonSocial`, `domicilio`, `cuit`), los `comprobantes` que cancela (`importe` del comprobante e `importeAplicado` por la orden) con `totalComprobantes`, los `valores` con `totalValores` y la `traza` contable consolidada por cuenta (`numeroCuenta`, `nombreCuenta`, `debe`, `haber`, debe primero) con `totalDebe` y `totalHaber`. `404` si el comprobante no existe y `409` si no es una orden de pago (la impresión de facturas y notas de crédito llega después). El `/detalle` que consume la pantalla no cambia.
- `GetOrdenPagoImpresionUseCase` y su implementación (reutilizan `ProveedorComprobanteService.findAllByOrdenPagoId` y `ProveedorValorService`), modelo `OrdenPagoImpresion`, puerto de salida `TrazaContableOrdenPagoRepository` con el adaptador `JdbcTrazaContableOrdenPagoRepositoryAdapter`, excepción `ComprobanteNoImprimibleException` y `OrdenPagoImpresionResponse`.
- Tests `GetOrdenPagoImpresionUseCaseImplTest` y tres casos nuevos en `ProveedorMovimientoControllerTest`.

## [12.3.0] - 2026-11-10

### Added

- **Mayor en JSON** (`controller/facade/BalanceController` y `service/facade/mayor`): `POST /api/tesoreria/core/balance/mayor/consulta` (también `/balance/mayor/consulta`) devuelve el mayor de una o varias cuentas en un rango de fechas que puede abarcar uno o más ejercicios consecutivos. Las cuentas se indican por lista (`cuentas`, una o varias) o por rango (`cuentaDesde`–`cuentaHasta`, sólo cuentas no integradoras), nunca ambas. La respuesta trae un bloque por cuenta ordenado por número con saldo inicial (`debe`, `haber`, `saldo`), movimientos con el ejercicio de cada línea, saldo acumulado, totales y saldo final.
- **`MayorConsultaService`** (capa legacy, `service/facade/mayor`) con las reglas del mayor. Se mantiene la regla actual de `BalanceService.makeMayor`: el saldo inicial es el del ejercicio de `desde`, el período se consulta con `apertura = 0` y el saldo acumulado continúa corrido a lo largo de todo el rango.
- **`BalanceExceptionAdvice`**: rechazos con cuerpo `{status, error, codigo, message}` — `FECHAS_REQUERIDAS` (400); `SELECCION_INVALIDA`, `DESDE_POSTERIOR`, `FUERA_DE_EJERCICIO`, `EJERCICIOS_NO_CONSECUTIVOS` y `RANGO_SIN_CUENTAS` (409); `CUENTA_INEXISTENTE` (404). No hay límite de cuentas ni de fechas.
- Tests `MayorConsultaServiceTest` y `BalanceControllerMayorTest`.

### Changed

- `BalanceController` suma `POST /mayor/consulta` sobre las rutas que ya expone desde `12.2.0` (`/balance` y `/api/tesoreria/core/balance`); los `GET` de Excel no cambian de contrato.

> Based on git diff: archivos nuevos `service/facade/mayor/*` y `controller/facade/BalanceExceptionAdvice`, y cambios en `BalanceController` (endpoint nuevo) y su test de slice. La exportación a Excel del mayor nuevo la genera `report-service`; `GET /balance/mayor/{numeroCuenta}/{desde}/{hasta}` y `GET /balance/sumasysaldos/{desde}/{hasta}` no se modificaron. Todo es aditivo (endpoint nuevo sobre rutas existentes, ningún DTO ni contrato previo cambia) ⇒ incremento **minor** de SemVer (`12.2.0` → `12.3.0`, `pom.xml`). Sin dependencias nuevas ni cambios de esquema. Pendiente de confirmar con Contabilidad que el rango excluye cuentas integradoras.

## [12.2.0] - 2026-11-10

### Added

- **Consulta de comprobantes de proveedor** (`hexagonal/compras/proveedorMovimiento`, rutas corta `/proveedorMovimiento` y larga `/api/tesoreria/core/proveedorMovimiento`):
  - `GET /proveedor/{proveedorId}/{desde}/{hasta}/{geograficaId}` devuelve el listado «Movimientos Proveedor» con `importe`, `cancelado` y `saldo` ya calculados, más `anulable`, `motivosNoAnulable` y `requierePrivilegioOp`. Con `geograficaId > 0` filtra por sede. Incluye los comprobantes anulados (marcados con `YA_ANULADA`), ordena por fecha descendente y, a igual fecha, las órdenes de pago primero (paridad con el legacy) y resuelve los costos asignados del listado en una sola consulta (`findAllByProveedorMovimientoIds`), sin N+1.
  - `GET /{proveedorMovimientoId}/detalle` devuelve `tipo` (`FACTURA` u `ORDEN_PAGO`), la cabecera, los pagos aplicados de una factura o los valores que integran una orden de pago y el estado de anulación (`habilitada`, `motivos`, `requierePrivilegioOp`); `404` si el comprobante no existe.
  - Modelos de dominio `ProveedorMovimientoResumen`, `ProveedorMovimientoDetalle` y `AnulacionComprobante` (motivos de contrato `YA_ANULADA`, `COSTOS_ASIGNADOS`, `REQUIERE_PRIVILEGIO_OP`), puertos de entrada `GetProveedorMovimientosByProveedorAndFechaRangeUseCase` y `GetProveedorMovimientoDetalleUseCase`, el helper `ComprobanteFormato` (número `0000-00000000`, misma regla que `modConv.formatNumComprobante`) y los DTOs `ProveedorMovimientoResumenResponse`, `ProveedorMovimientoDetalleResponse`, `ProveedorPagoAplicadoResponse`, `ProveedorValorResponse` y `AnulacionComprobanteResponse`.
  - El puerto de salida suma `findAllByProveedorIdAndFechaComprobanteBetween` y `findAllByProveedorIdAndFechaComprobanteBetweenAndGeograficaId`, resueltos con métodos derivados de Spring Data (sin `@Query`).
- **Comando de anulación de comprobante** (`controller/facade/CompraController`): `DELETE /compra/comprobante/{proveedorMovimientoId}`, también en `/api/tesoreria/core/compra/comprobante/{proveedorMovimientoId}`, anotado `@RequierePermiso("pagos.comprobantes.anular")`. Revalida en el servidor las reglas que el legacy evaluaba en el cliente (ya anulada, costos asignados en `entrega_detalle` y privilegio de orden de pago `pagos.comprobantes.anular_op`) y ejecuta la misma cascada de `deleteComprobante`. Respuestas: `200 {"anulado": true}`, `409 {"motivos": [...]}`, `403` sin privilegio de orden de pago, `404` si el comprobante no existe y `406` ante un error no clasificado. La identidad llega por el header `X-User-Id` (el mismo que usa `RequierePermisoInterceptor`) hasta que exista JWT; sin header, una orden de pago no se puede anular.
- **Permisos**: se declaran en `src/main/resources/permisos.yaml` las claves `pagos.comprobantes.consultar`, `pagos.comprobantes.anular` y `pagos.comprobantes.anular_op` (módulo `pagos`). `anular_op` además se deriva del flag legacy `usuario.habilitaOpEliminacion` en `GetPermisosEfectivosUseCaseImpl.addLegacy`, para que quienes ya podían anular órdenes de pago conserven la capacidad. `pagos.comprobantes.consultar` queda declarada en el catálogo; ningún endpoint del backend la exige (los `GET` nuevos no llevan `@RequierePermiso`, igual que el resto del slice).
- **Alias largo de ruta en 51 controllers**: los controllers que sólo declaraban la ruta corta ahora exponen también `/api/tesoreria/core/...` (`@RequestMapping({"/x", "/api/tesoreria/core/x"})`) sin quitar la corta que consume el VB6 directo contra el puerto 8092. Son 42 controllers legacy del barrido y 6 de slices (`arancelPorcentaje`, `arancelTipo`, `chequeraSerie`, `chequeraTotal`, `contrato`, `cursoCargoContratado`), más `CompraController`, `ProveedorMovimientoController` y `BancariaController`.
- **Guardrail de rutas**: `ControllerRouteAliasTest` escanea los `@RestController` de `um.tesoreria.core` y falla si alguno no declara una ruta que empiece con `/api/tesoreria/core`; también exige `@RequestMapping` de clase y que el escaneo encuentre más de 100 controllers, para que el guardrail no quede vacío.
- Tests: `ControllerRouteAliasTest`, `CompraControllerTest`, `CompraServiceAnularComprobanteTest`, `GetProveedorMovimientoDetalleUseCaseImplTest`, `GetProveedorMovimientosByProveedorAndFechaRangeUseCaseImplTest` y `ProveedorMovimientoControllerTest`; se amplía `BancariaControllerTest` con las dos rutas y el `404`.

### Fixed

- **Bancaria**: `BancariaController` atiende `/bancaria` y `/api/tesoreria/core/bancaria`. El gateway enruta `/api/tesoreria/core/**` sin quitar el prefijo, así que sin el alias todas las rutas de cuentas bancarias respondían `404` desde el frontend; `/bancaria` no cambia para el VB6. Nota de las dos rutas en `docs/gestion-cuentas-bancarias.md`.
- **Compras**: `CompraService.deleteComprobante` desacopla (`EntityManager.detach`) el `ProveedorMovimientoEntity` antes del borrado en bloque de `proveedor_articulo`. `movprov` carga la colección EAGER `proveedorArticulos` y el flush encontraba instancias ya eliminadas, por lo que el borrado fallaba con `TransientPropertyValueException`.

### Changed

- `docs/hexagonal-proveedorMovimiento.mmd` a v12.2.0: modelos `ProveedorMovimientoResumen`/`ProveedorMovimientoDetalle`/`AnulacionComprobante`, los casos de uso 14 y 15, `ComprobanteFormato` y las dependencias legacy `EntregaDetalleService`, `ProveedorPagoService` y `ProveedorValorService`.
- `AGENTS.md` §5: la regla de rutas pasa a exigir el alias largo en todos los controllers (el gateway sólo enruta `/api/tesoreria/core/**`) y se corrigen las filas que decían "short only".

> Basado en `git diff 0df12806` (commit `chore(release): preparar versión 12.1.0`) hasta HEAD `dbbe7b4c` más el índice staged —84 archivos, +1691/−57 antes de esta documentación de release: 74 bajo `src/main` (+938/−51: 15 altas y 59 modificadas, incluido `permisos.yaml` con +19), 7 tests (+715: 6 clases nuevas y `BancariaControllerTest` ampliado), `AGENTS.md` (+6/−6), `docs/hexagonal-proveedorMovimiento.mmd` (+30) y `docs/gestion-cuentas-bancarias.md` (+2)— y el código real de `ProveedorMovimientoController`, `GetProveedorMovimientosByProveedorAndFechaRangeUseCaseImpl`, `GetProveedorMovimientoDetalleUseCaseImpl`, `ProveedorMovimientoDtoMapper`, `CompraController.anularComprobante`, `CompraService.anularComprobante`/`deleteComprobante`, `GetPermisosEfectivosUseCaseImpl`, `ControllerRouteAliasTest` y `permisos.yaml`. Todo es aditivo: las rutas cortas se conservan, ningún DTO ni ruta existente cambia y las claves nuevas sólo actúan sobre endpoints nuevos ⇒ incremento **minor** de SemVer (`12.1.0` → `12.2.0`, `pom.xml`). Sin dependencias nuevas ni cambios de esquema. **Notas de despliegue**: no hay DDL; al arrancar, `PermisoManifestSyncRunner` inserta o actualiza las tres claves nuevas (se puede simular con `POST /api/tesoreria/core/permiso/sync` y `{"dryRun": true}`) y `permisos.yaml` debe seguir completo, porque el manifiesto retira con `activo = 0` las claves del catálogo que no figuren en el archivo. El `DELETE` nuevo exige `pagos.comprobantes.anular` sólo con `app.permissions.enforce` activo, y para órdenes de pago el servicio pide `pagos.comprobantes.anular_op` resuelto vía `X-User-Id` (se hereda del flag legacy `habilitaOpEliminacion`). Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); `docs/hexagonal-proveedorMovimiento.mmd` se validó con `mmdc`. Fecha de release tomada del día en curso del entorno de trabajo (2026-11-10).

## [12.1.0] - 2026-11-09

### Added

- **Autorizantes de envío (contexto independiente)** (`hexagonal/compras/autorizanteEnvio`): el vínculo usuario ↔ dependencias deja de vivir en el slice del pedido y pasa a un agregado `AutorizanteEnvio(usuarioId, Set<dependenciaId>)` con casos de uso `Get`/`Reemplazar`/`Asignar`/`Quitar`/`List`. La fachada compone el conjunto completo y el adaptador JPA aplica el diff de altas y bajas en una transacción, auditado por los listeners de `Auditable`.
- REST en `/api/tesoreria/core/compras/autorizanteEnvio`: `GET /usuario/{usuarioId}`, `PUT /usuario/{usuarioId}` con `{ dependenciaIds: [...] }` (reemplazo atómico del conjunto), `POST`/`DELETE /usuario/{usuarioId}/dependencia/{dependenciaId}` y `GET` de listado. Las escrituras exigen `@RequierePermiso("compras.autorizantes.configurar")`.
- Nueva clave de catálogo `compras.autorizantes.configurar` en `src/main/resources/permisos.yaml` y script idempotente `docs/sql/V422__compras_autorizante_envio.sql`, que crea `compra_autorizante_envio_dependencia` (PK `(usuario_id, dependencia_id)`), copia los datos de `compra_pedido_autorizante_dependencia` si existe y siembra el permiso.
- Alias deprecado `CompraPedidoAutorizanteLegacyController` en `/api/tesoreria/core/compraPedidoAutorizante` durante una release, para el despliegue escalonado de compras-service y del frontend.
- Diagrama `docs/hexagonal-autorizanteEnvio.mmd` y suites `AutorizanteEnvioTest`, `AutorizanteEnvioUseCasesTest`, `AutorizanteEnvioDtoMapperTest` y `JpaAutorizanteEnvioRepositoryAdapterTest`.

### Fixed

- **Pool de conexiones**: `spring.datasource.hikari.minimum-idle` baja a `10` (antes, al no declararse, Hikari lo igualaba a `maximum-pool-size: 100`). El pool sigue pudiendo crecer hasta 100 bajo demanda, pero en reposo sólo mantiene 10 conexiones y libera cupo en MySQL para el resto del stack.

### Removed

- El slice `hexagonal/compras/pedidos/compraPedidoAutorizante` (clases, DTOs, adaptador y tests). La tabla `compra_pedido_autorizante_dependencia` se conserva como respaldo hasta completar la migración.

> Based on `git diff HEAD` (staged; HEAD `b891a43e`, merge del PR #511; 53 archivos bajo `src` —30 altas, 21 bajas y 2 modificados—, +1152/−570, más `src/main/resources/bootstrap.yml`, `src/main/resources/permisos.yaml` y el script `docs/sql/V422__compras_autorizante_envio.sql`, +55) y el código real de `AutorizanteEnvioController`, `CompraPedidoAutorizanteLegacyController`, `AutorizanteEnvioService`, el agregado `AutorizanteEnvio`, `JpaAutorizanteEnvioRepositoryAdapter`, `AutorizanteEnvioDependenciaEntity extends Auditable` y `docs/sql/V422__compras_autorizante_envio.sql`. El cambio es **compatible con la API pública**: las rutas nuevas son aditivas y el alias `/api/tesoreria/core/compraPedidoAutorizante` conserva las tres rutas de `7.0.0` (`GET /dependencias/{autorizanteId}`, `POST`, `DELETE /{autorizanteId}/{dependenciaId}`) y el mismo contrato `{ autorizanteId, dependenciaIds[] }`; el retiro del slice viejo es interno y la reducción de `minimum-idle` es configuración. Por el criterio del repo corresponde incremento **minor** de SemVer (`12.0.0` → `12.1.0`, `pom.xml`). Sin dependencias nuevas. **Notas de despliegue**: aplicar `docs/sql/V422__compras_autorizante_envio.sql` antes de desplegar (crea la tabla nueva, copia las filas de `compra_pedido_autorizante_dependencia` si existe y siembra la clave `compras.autorizantes.configurar`); `permisos.yaml` debe seguir completo, porque el arranque retira con `activo = 0` las claves del catálogo que no figuren en el archivo. El alias deprecado se retirará en una release posterior junto con la tabla anterior. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); el diagrama nuevo se validó con `mmdc` 11.15.0. Fecha de release tomada del día en curso del entorno de trabajo (2026-11-09).

## [12.0.0] - 2026-11-09

### Added

- **Autoridad de presupuesto / usuarios por perfil** (`hexagonal/compras/pedidos/compraAutoridadUsuario`): `GET /api/tesoreria/core/compraAutoridadUsuario/asignaciones` devuelve todas las asignaciones usuario ↔ perfil con `login`, `nombre` y `activo`, para mostrarlas en la tabla de perfiles de la pantalla **Autoridades de presupuesto**. Compone `UsuarioService.findByUserId` del slice `usuarios/usuario`; si el usuario no existe en el padrón, los datos personales quedan en `null`. No agrega DDL: usa `compra_autoridad_usuario` y la tabla `usuario`.
- **Consultas de chequeras:** nueva clave de catálogo `chequeras.consultas.detalleCuotas` ("Descargar el detalle de cuotas por facultad y sede en formato horizontal o vertical") declarada en `src/main/resources/permisos.yaml` y sembrada de forma idempotente por `docs/sql/V420__consultas_detalle_cuotas_permiso.sql`; el script no asigna roles ni usuarios.
- **Usuarios:** `GET /api/tesoreria/core/usuario/search/{texto}` busca por login o nombre con el texto en la ruta, sin query params, para los clientes nuevos; delega en la misma búsqueda de `GET /usuario/search?q=`, que se mantiene para el resto de los consumidores.
- Tests: `GetAsignacionesUseCaseImpl`, `JpaCompraAutoridadUsuarioAdapter.findAll`, `CompraAutoridadUsuarioService.getAsignaciones`, mapper y controller de asignaciones; `UsuarioController.searchPorTexto`; y actualización de los tests de compras a las rutas y a la terminología nuevas.

### Changed

- **Compras sin query params (cambio incompatible de rutas).** Se refactorizaron los endpoints del circuito de compras para recibir los filtros por ruta o por cuerpo:
  - `compraCotizacion`: `GET /pendientes?ejercicioId=&dependenciaIds=` → `POST /pendientes` con cuerpo `{ "ejercicioId": …, "dependenciaIds": [ … ] }`; `GET /proveedores-pendientes?ejercicioId=` → `GET /proveedores-pendientes/{ejercicioId}` (y `GET /proveedores-pendientes` para todos los ejercicios).
  - `compraCotizacionTramo`: `GET /minimo?ejercicioId=&monto=` → `GET /minimo/{ejercicioId}/{monto}`.
  - `compraFormalizacion`: `GET /pendientes?ejercicioId=` → `GET /pendientes/{ejercicioId}` (y `GET /pendientes` para el ejercicio en curso); `GET /compraFormalizacion` deja de aceptar `ejercicioId`, `proveedorId`, `fechaDesde` y `fechaHasta` (los filtros quedan en `POST /search`).
  - `compraRecepcion`: `GET /pendientes?ejercicioId=` → `GET /pendientes/{ejercicioId}` (y `GET /pendientes` para el ejercicio en curso); `GET /compraRecepcion` deja de aceptar `ejercicioId`, `compraFormalizacionId`, `resultado`, `fechaDesde` y `fechaHasta` (los filtros quedan en `POST /search`).
  - Los consumidores deben migrar las URLs y el método; las llamadas viejas responden `405` (`/pendientes` de cotizaciones), `404` (`/minimo`) o `200` ignorando el filtro (`/compraFormalizacion`, `/compraRecepcion`, `/proveedores-pendientes`, `/pendientes` de formalización y recepción con query param).
- **Pedido de compra:** presentar un pedido sin monto conocido ahora lo deja en `PENDIENTE_ENVIO` (bandeja del autorizante), que puede aprobarlo igual; la estimación la carga el dpto. de compras en `EN_REVISION_COMPRAS`. `montoConocido` queda como dato informativo. Migración idempotente en `docs/sql/V421__compras_sin_pendiente_estimacion.sql` (mueve las filas existentes y registra el cambio en el historial). Sin cambios de esquema.
- **Terminología de compras:** los mensajes de error, el historial del pedido y las descripciones del manifiesto de permisos pasan de "cotización/cotizaciones" a "presupuesto/presupuestos" (`compras.cotizaciones.*`, `compras.adjudicacion.autorizar`). Las claves de permiso, las clases y los valores persistidos no cambian.

### Removed

- **`CompraPedidoEstado.PENDIENTE_ESTIMACION`:** se elimina del enum y de `esEditable()`. Los pedidos guardados en ese estado se migran a `PENDIENTE_ENVIO` con `docs/sql/V421__compras_sin_pendiente_estimacion.sql`; el campo `estado` ya no emite ese valor a los clientes.

> Based on `git diff HEAD` (staged; HEAD `f655a977`, merge del PR #509; 42 archivos, +374/−80 —39 bajo `src` + 2 scripts SQL + el borrador de este CHANGELOG; no incluye README, `docs/README.md`, `AGENTS.md`, `pom.xml` ni los diagramas de esta actualización—: 2 scripts SQL —`V420__consultas_detalle_cuotas_permiso.sql` y `V421__compras_sin_pendiente_estimacion.sql`—, 5 archivos nuevos y 21 modificados en `src/main/java` bajo `hexagonal/compras/pedidos` y `hexagonal/usuarios/usuario`, `src/main/resources/permisos.yaml`, 12 tests modificados y el borrador de este CHANGELOG) y el código real de `CompraAutoridadUsuarioService`/`GetAsignacionesUseCaseImpl`/`JpaCompraAutoridadUsuarioAdapter.findAll`, los cuatro controladores de compras (`CompraCotizacionController`, `CompraCotizacionTramoController`, `CompraFormalizacionController`, `CompraRecepcionController`), `CompraPedido`/`CompraPedidoEstado`/`CompraPedidoService`, `UsuarioController.searchPorTexto` y `permisos.yaml`. El cambio de método/URL y la eliminación de `PENDIENTE_ESTIMACION` son incompatibles con la API y el contrato públicos (mismo criterio que `9.0.0`): incremento **major** de SemVer (`11.9.0` → `12.0.0`, `pom.xml`). Sin dependencias nuevas ni cambios de esquema. **Notas de despliegue**: aplicar `docs/sql/V420__consultas_detalle_cuotas_permiso.sql` (clave de catálogo) y `docs/sql/V421__compras_sin_pendiente_estimacion.sql` (migración de pedidos) antes de desplegar; `permisos.yaml` debe seguir completo, porque el arranque retira con `activo = 0` las claves del catálogo que no figuren en el archivo. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); los diagramas modificados (`hexagonal-compraAutoridadUsuario`, `hexagonal-compraCotizacion`, `hexagonal-compraCotizacionTramo`, `hexagonal-compraFormalizacion`, `hexagonal-compraRecepcion`, `hexagonal-usuario` y `hexagonal-permiso`) se validaron con `mmdc`. Fecha de release tomada del día en curso del entorno de trabajo (2026-11-09).

## [11.9.0] - 2026-11-07

### Added

- **Cobranzas / importación de rendiciones** (`hexagonal/cobranza/importacionPago`, base `/api/tesoreria/core/cobranza/importacion`, sólo ruta larga): `GET /canal`; `POST /{canal}/preview` y `POST /{canal}` (multipart) para PMC, Rapipago, PayPerTIC, PAGAR, Click de Pagos, Débito Directo y Débito VISA; `POST /pay-per-tic/archivo` (subida del XLSX); `POST /{canal}/{id}/reacreditar` (sólo Rapipago); `POST /buscar`; `GET /{id}`, `GET /{id}/no-registrados`, `GET /{id}/rechazos` y `DELETE /{id}`. El preview resuelve la cuota y la persona sin escribir; la importación es transaccional, deja una fila de `archivo_banco` por línea (las no imputadas quedan con `pasado = 0`), imputa rechazos de débito por `debito.archivoBancoId` y la eliminación borra cabecera, filas, pagos y reemplazos y recalcula las cuotas afectadas. Un archivo ya importado responde `409`. No agrega DDL: usa `archivo_importado`, `archivo_banco`, `debito`, `paypertic` y las tablas de reemplazo existentes.
- **Cobranzas / generación de archivos** (`hexagonal/cobranza/generacionArchivo`, base `/api/tesoreria/core/cobranza/generacion`, sólo ruta larga): `GET /canal`, `POST /{canal}/preview` (sólo lectura, con inconsistencias y excluidos), `POST /{canal}` (descarga con `Content-Disposition`), `POST /debito-directo/anulacion`, `POST /debito-visa/anulacion` y `POST /debito-directo/reprogramacion`. Los layouts de PMC (empresa 1417), Click de Pagos, Débito Directo, VISA y la facturación común se arman en memoria; PAGAR y PayPerTIC se delegan a `PagarFileGenerator`/`PayPerTicFileGenerator`. Generar un débito marca `debito.fechaEnvio`; la anulación omite los débitos que ya tienen pago; la reprogramación mueve `vencimiento1/2/3` y las fechas de los débitos asociados.
- **Pago manual** (`cobranza/pagoManual`, base `/api/tesoreria/core/cobranza/pago-manual`): `POST /` registra un pago manual y `DELETE /{chequeraPagoId}` lo elimina. El alta valida cuota activa, saldo (importe mayor que cero y no superior a la deuda), fecha no futura y sede (`geograficaId > 1` contra la serie); persiste con `tipoPagoId = 2`, recalcula `pagado` y `chequera_total` en la misma transacción. La baja sólo acepta pagos manuales y también recalcula.
- **Anulación de baja**: `POST /baja/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/anulacion` (alias `/api/tesoreria/core/baja/...`) elimina la fila de `baja`, desmarca las cuotas, limpia `debito.fechaBaja`, resetea `seguro.baja` y recalcula totales en una transacción; responde `404` si no hay baja vigente.
- **Resumen por número**: `GET /chequeraserie/bynumber/{facultadId}/{chequeraserieId}/resumen` (alias `/api/tesoreria/core/chequeraSerie/...`) devuelve las series con baja vigente y fecha, cantidad de cuotas pendientes e importe de deuda agregado, sin que el cliente haga N+1.
- **Permisos como código**: `src/main/resources/permisos.yaml` (inventario versionado `version: 1`), `PermisoManifestLoader` (valida `modulo.accion`, aplicación y campos), `SyncPermisosUseCaseImpl` (inserta, actualiza metadatos y retira con `activo = 0`; rechaza un manifiesto vacío) y `PermisoManifestSyncRunner`, que reconcilia al arrancar. `POST /api/tesoreria/core/permiso/sync` ejecuta lo mismo a demanda (`{ "dryRun": true }` muestra el diff) y requiere `@RequierePermiso("permisos.administrar")`.
- **Solicitudes de acceso** (`usuarios/solicitudAcceso`, base `/api/tesoreria/core/solicitudAcceso`): `POST /` (abierto), `GET /pendiente` y `PUT /{id}/resolver` (ambos con `@RequierePermiso("permisos.administrar")`) y `GET /usuario/{userId}`. Aprobar no otorga la clave: la asignación sigue siendo la pantalla de permisos. Tabla nueva `solicitud_acceso` (`docs/sql/V419__solicitud_acceso.sql`).
- **Datos de catálogo**: `docs/sql/V418__cobranzas_permisos.sql` inserta de forma idempotente las claves `chequeras.cobranzas.importar`, `.generar`, `.pagoManual`, `.baja` y `.consultar`; no asigna roles ni usuarios.
- **ChequeraPago**: puertos `DeleteChequeraPagoUseCase`, `UpdateChequeraPagoUseCase`, `FindPagosByArchivoUseCase` y `DeletePagosByArchivoUseCase`, con `findAllByArchivo`/`deleteAllByArchivo`/`deleteById` en el puerto de salida y métodos derivados en `JpaChequeraPagoRepository`.
- **Configuración**: `spring.servlet.multipart.max-file-size`/`max-request-size` (20 MB/25 MB, override `APP_MULTIPART_MAX_FILE_SIZE`/`APP_MULTIPART_MAX_REQUEST_SIZE`) para las importaciones; claves `app.permissions.enforce` (`APP_PERMISSIONS_ENFORCE`, `false`), `app.permissions.manifest` (`APP_PERMISSIONS_MANIFEST`), `manifest-sync.enabled` (`APP_PERMISSIONS_MANIFEST_SYNC_ENABLED`, `true`) y `manifest-sync.dry-run` (`APP_PERMISSIONS_MANIFEST_SYNC_DRY_RUN`, `false`).
- Tests: 24 clases nuevas (`ImportacionPagoServiceDebitoTest`, `ImportacionPagoServiceEliminarTest`, `ImportacionPagoServiceRapipagoTest`, `ImportacionPagoControllerTest`, los siete parser tests, `GeneracionArchivoServiceTest`, `GeneracionArchivoControllerTest`, los cuatro layout tests, `PagoManualServiceTest`, `PagoManualControllerTest`, `AnularBajaServiceTest`, `ChequeraSerieResumenServiceTest`, `SyncPermisosUseCaseImplTest`, `PermisoManifestLoaderTest` y `SolicitudAccesoUseCasesTest`); se amplían `PagoServiceTest`, `PermisoControllerTest` y `ChequeraSerieUsuarioControllerTest`.

### Changed

- `PagoService.marcarPago` (legacy) ya no implementa la marca: delega en `ChequeraPagoService.marcarPago`, que actualiza `chequera_cuota.pagado` y recalcula `chequera_total`. Si no existe la fila de total, deja un `warn` y continúa; antes el recálculo lanzaba la excepción.
- `ChequeraSerieDtoMapper` agrega el mapeo de `ChequeraSerieResumen` a `ChequeraSerieResumenResponse`.
- `DebitoRepository`, `ChequeraPagoReemplazoRepository` y `ChequeraCuotaReemplazoRepository` suman consultas derivadas por `archivo` y por clave de cuota para las importaciones y la eliminación.
- `src/test/resources/application.yml` desactiva la sincronización del manifiesto (`app.permissions.manifest-sync.enabled: false`) para no aplicarla en cada test de contexto.

> Based on `git diff HEAD` (staged; HEAD `7e66f205`, merge del PR #507; 229 archivos, +12 511/−45: 179 archivos Java nuevos bajo `src/main` —125 de `hexagonal/cobranza` (`importacionPago`, `generacionArchivo` y `pagoManual`), 20 de `usuarios/solicitudAcceso`, 9 de `usuarios/permiso`, 14 de `chequera/baja`, 8 de `chequera/chequeraPago` y 3 de `chequera/chequeraSerie`—, 24 tests nuevos, `src/main/resources/permisos.yaml`, tres diagramas `.mmd` de la feature, dos scripts SQL y 20 archivos modificados (`AGENTS.md`, `docs/README.md`, `bootstrap.yml`, `PagoService`, `ChequeraPagoService` y sus puertos/repositorios, `BajaController`/`BajaService`, `ChequeraSerieController`/mapper y tests) y el código real de `ImportacionPagoService`, `GeneracionArchivoService`, `PagoManualService`, `AnularBajaService`, `ChequeraSerieResumenService`, `SyncPermisosUseCaseImpl`, `PermisoManifestLoader`, `PermisoManifestSyncRunner` y los cuatro controladores nuevos). Todo es aditivo: no se elimina ni renombra ninguna ruta, DTO o campo existente; el gating nuevo sólo actúa sobre endpoints anotados y con `app.permissions.enforce` activo, y las claves de configuración tienen default ⇒ incremento **minor** de SemVer (`11.8.1` → `11.9.0`, `pom.xml`). **Notas de despliegue**: `V419` crea `solicitud_acceso` y `V418` inserta el catálogo de cobranzas (ambos externos al arranque, `ddl-auto: none`); al arrancar, el manifiesto retira con `activo = 0` toda clave del catálogo que no esté en `permisos.yaml`, por lo que el archivo debe estar completo (se puede simular con `manifest-sync.dry-run=true` o revisar con `POST /permiso/sync` y `dryRun`). Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); los diagramas nuevos y modificados (`hexagonal-cobranzaImportacion`, `hexagonal-cobranzaGeneracion`, `hexagonal-cobranzaOperativas`, `hexagonal-permiso`, `hexagonal-chequeraPago` y `hexagonal-solicitudAcceso`) se validaron con `mmdc`. Fecha de release tomada del día en curso del entorno de trabajo (2026-11-07).

## [11.8.1] - 2026-11-04

### Added

- Retención diferenciada del outbox de auditoría (`AuditOutboxSender.cleanup`): `tesoreria.audit.sent-retention-days` (7) purga las filas `SENT` por `sent_at` y `tesoreria.audit.failed-retention-days` (30) purga las `FAILED` por `next_attempt_at`, que es el momento del fallo porque `FAILED` no tiene columna propia de fecha. Antes las `FAILED` quedaban en la tabla para siempre.
- Aviso de entrega trabada: `tesoreria.audit.pending-warn-hours` (24) loguea un `warn` con la cantidad de filas `PENDING` más viejas que ese umbral y la fecha de la más antigua. No borra nada: los `PENDING` son eventos no entregados.
- Cortes de la limpieza configurables: `tesoreria.audit.cleanup-delay-ms` (`3600000`) y `tesoreria.audit.cleanup-initial-delay-ms` (`60000`). Nuevas variables `TESORERIA_AUDIT_SENT_RETENTION_DAYS`, `TESORERIA_AUDIT_FAILED_RETENTION_DAYS`, `TESORERIA_AUDIT_PENDING_WARN_HOURS`, `TESORERIA_AUDIT_CLEANUP_DELAY_MS` y `TESORERIA_AUDIT_CLEANUP_INITIAL_DELAY_MS`.
- `AuditOutboxSender.BatchResponse` modela la respuesta de `POST /api/tesoreria/auditoria/evento/lote` (`accepted`, `duplicates`, `rejected[].index/reason`).
- Tests: `AuditOutboxSenderCleanupTest` (retención de `SENT`/`FAILED`, `PENDING` intacto y tabla ausente sin excepción) y `AuditOutboxSenderResponseTest` (cuerpo vacío, no JSON, conteos ausentes o con tipos inválidos y rechazo sin `index`).

### Changed

- La limpieza del outbox deja de ser un cron diario a las 03:30 y pasa a `@Scheduled(fixedDelayString = "cleanup-delay-ms")` con `cleanup-initial-delay-ms`: un reinicio del contenedor ya no saltea la única ventana del día. Cada purga aísla su `SQLException`: un fallo de una no impide la otra ni el aviso de `PENDING`.
- `bootstrap.yml`: el default de desarrollo de `app.server` pasa de `10.147.20.20:3306` a `192.168.201.132:3306`; en despliegue sigue mandando `APP_SERVER`. `AGENTS.md` §8 se actualiza con el mismo valor.

### Fixed

- `AuditOutboxSender.handleSuccess` ya no da por entregado lo que no puede verificar. Sólo marca `SENT` cuando `accepted + duplicates + rejected == tamaño del lote` y los índices de rechazo caen dentro del lote; antes, una respuesta sin `rejected` o no interpretable marcaba **todas** las filas como enviadas y el evento se perdía sin rastro. Cuerpo vacío, no JSON, sin los tres conteos, con tipos inválidos o con un rechazo sin `index` devuelven el lote a `PENDING` con backoff, y a `FAILED` al alcanzar `max-attempts`.

> Based on `git diff HEAD` (staged; HEAD `47961416`, merge del PR #500; 6 archivos, +385/−31: `src/main/java/um/tesoreria/core/audit/AuditOutboxSender.java`, `AuditProperties.java`, `src/main/resources/bootstrap.yml`, `AGENTS.md` y los dos tests nuevos bajo `src/test/java/um/tesoreria/core/audit/`; `pom.xml` pasa de `11.8.0` a `11.8.1`) y el código real de `AuditOutboxSender` (`PURGE_SENT`, `PURGE_FAILED`, `STUCK_PENDING`, `BatchResponse.parse`, la guarda `covered() != rows.size()` y el chequeo de índices), `AuditProperties` (los cinco campos nuevos con sus defaults) y `sql/001_audit_outbox.sql` (columnas `sent_at`, `next_attempt_at`, `created`; sin DDL nuevo). No cambian rutas, DTO, contratos REST del servicio ni el esquema: el ajuste es interno del outbox, las claves nuevas tienen default y la retención usa columnas existentes ⇒ incremento **patch** de SemVer (`11.8.0` → `11.8.1`, `pom.xml`). **Nota de despliegue**: el servicio de auditoría debe responder el lote con `accepted`, `duplicates` y `rejected`; con cualquier otra forma de respuesta los lotes se reintentan hasta `max-attempts` y terminan en `FAILED` (antes se marcaban `SENT` a ciegas). Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); `docs/auditoria.mmd` validado con `mmdc`. Fecha de release tomada del día en curso del entorno de trabajo (2026-11-04).

## [11.8.0] - 2026-11-03

### Added

- `POST /localidad/` (alias `/api/tesoreria/core/localidad/`) da de alta una localidad con `LocalidadService.add`; hasta ahora el controller sólo tenía `POST /nombre` como consulta por nombre, sin alta.
- `POST /provincia/` (alias `/api/tesoreria/core/provincia/`) da de alta una provincia con `ProvinciaService.add`.
- Alias de ruta para el cliente de Gestión: `GET /materia/{facultadId}`, `GET /plan/{facultadId}` y `GET /cuentaMovimiento/{numeroCuenta}/{onlyOne}` (más la forma larga `/api/tesoreria/core/cuentaMovimiento/{numeroCuenta}/{onlyOne}`). Las rutas canónicas `/materia/facultad/{facultadId}`, `/plan/facultad/{facultadId}` y `/cuentaMovimiento/cuenta/{numeroCuenta}/{onlyOne}` no cambian.
- `GET /contratotool/reset/marca/temporal/{contratoId}` (alias `/api/core/contratotool/reset/marca/temporal/{contratoId}`) ejecuta `ContratoToolService.resetMarcaTemporal`: pone `marcaTemporal = 0` en los `ContratoPeriodo` marcados del contrato y guarda el lote en una transacción; sin períodos marcados no escribe.
- `CursoHaberes` suma `facultadId`, `geograficaId` y `nivelId`, campos del curso que devuelve `CursoClient` (`GET /api/haberes/core/curso/{cursoId}`) y que antes se descartaban al deserializar; el test los lee de un JSON con esas claves.
- Tests: 11 clases nuevas (`LocalidadControllerTest`, `ProvinciaControllerTest` con el alta y el body de Gestión, `MateriaControllerTest`, `PlanControllerTest`, `CuentaMovimientoControllerTest`, `ContratoToolControllerTest`, `ContratoToolServiceTest`, `UpdateChequeraSerieUseCaseImplTest`, `UpdateUsuarioUseCaseImplTest`, `CursoHaberesMappingTest` y `DeudaChequeraDtoSerializationTest`); `UsuarioControllerTest` suma `updateAceptaLaClaveLegacyModificaCHequera`.

### Changed

- `DeudaChequeraDto` emite además las claves `tipoChequeraId` y `chequeraSerieId` (`@JsonAnyGetter legacyIds()`) sin renombrar `tipochequeraId`/`chequeraserieId`: el cliente VB6 de Gestión lee la grafía camelCase y los consumidores actuales siguen recibiendo las claves originales. Un consumidor que valide el esquema de forma estricta verá dos claves extra.
- `UsuarioRequest` y `UsuarioAltaRequest` aceptan la clave legacy `modificaCHequera` (`@JsonAlias`) además de `modificaChequera`, con el mismo destino.

### Fixed

- `UpdateChequeraSerieUseCaseImpl` sólo cambia `version` si el payload la trae; antes un `PUT` sin `version` la persistía en `null`.
- `UpdateUsuarioUseCaseImpl` sólo cambia `googleMail` si el payload lo trae; antes un `PUT` sin el campo lo vaciaba.

> Based on `git diff HEAD` (staged; HEAD `46ddad88`, merge del PR #498; 25 archivos, +567/−5: 13 archivos modificados bajo `src/main`, 11 tests nuevos y `UsuarioControllerTest` ampliado) y el código real de `LocalidadController`/`ProvinciaController` (`@PostMapping("/")` sobre `LocalidadService.add`/`ProvinciaService.add`), `MateriaController`/`PlanController`/`CuentaMovimientoController` (`@GetMapping` con dos rutas y el mismo `@PathVariable`), `ContratoToolController`/`ContratoToolService.resetMarcaTemporal` (`findAllMarcadoByContrato` + `saveAll` en `@Transactional`), `CursoHaberes`, `DeudaChequeraDto.legacyIds`, `UsuarioRequest`/`UsuarioAltaRequest` (`@JsonAlias("modificaCHequera")`) y los dos casos de uso con guarda de `null`. Todo es aditivo o mantiene el contrato previo (las rutas canónicas siguen respondiendo, las claves nuevas del DTO se suman a las existentes y los `PUT` conservan el valor guardado cuando el campo falta) ⇒ incremento **minor** de SemVer (`11.7.0` → `11.8.0`, `pom.xml`). Sin DDL, sin dependencias nuevas y sin cambios de esquema. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); no se modificaron diagramas `.mmd` porque la estructura de los slices no cambia, así que no se ejecutó `mmdc`. Fecha de release tomada del día en curso del entorno de trabajo (2026-11-03).

## [11.7.0] - 2026-11-02

### Added

- Guaraní como segunda fuente en `GET /api/tesoreria/core/materiasInscriptas/{facultadId}/{tipoChequeraId}/{chequeraSerieId}`. SIUM queda primero. Guaraní devuelve una entrada por propuesta y versión de plan, ordenada por ambas claves.
- Cliente Feign `GuaraniCursadaClient` para el contrato de cursadas de B1 y slice `extern/guarani/cursada` con modelos propios, puerto de salida y adaptador. Core filtra las filas por igualdad con `Facultad.guaraniResponsableAcademica`.
- Sin cursadas de la facultad: `GUARANI/SIN_INSCRIPCION`. Falla de consulta, conversión o agrupado: `GUARANI/NO_DISPONIBLE`, sin alterar SIUM y con HTTP 200. Sin responsable académica: no se consulta Guaraní ni se agrega su fuente. Sin grado: lista vacía, sin consultar fuentes.

### Changed

- `GetMateriasInscriptasUseCaseImpl` convierte cada fuente por separado. En Guaraní, curso sale de `anioPlan`, carrera de `propuestaNombre`, plan de `planVersion` con el prefijo `Versión`, curso de inscripción de `anioCursada` y observaciones queda null. `OTRO` se convierte a null para el agrupador.
- El año solicitado a Guaraní es el año de `lectivo.fechaInicio`. Las cursadas con otro año académico quedan fuera aunque empiecen dentro del mismo año calendario. El documento sale de `serie.personaId.toPlainString()`.
- La clave interna del agrupador admite `periodoLectivo`. Guaraní elimina duplicados por facultad, versión de plan, actividad y período lectivo. SIUM conserva su clave previa. Las materias de fuentes distintas no se mezclan.
- El orden de códigos nulos de Guaraní se aplica solo a esa fuente. SIUM conserva su comparación previa: una materia sin código sola en un grupo se conserva; si falla la comparación de códigos en un grupo, la fuente queda en `NO_DISPONIBLE`.

> Based on git diff origin/develop y los archivos nuevos de `client/tesoreria/guarani` y `hexagonal/extern/guarani/cursada`. Se conserva la ruta y la forma del JSON del endpoint de materias aprobado en #487. Se agrega una fuente al contrato existente: incremento minor de `11.6.1` a `11.7.0`. La integración de #484 se aplica en `GetMateriasInscriptasUseCaseImpl`, según la decisión de implementación. Sin DDL ni cambios en guarani-service. Verificación: `mvn -B verify` pasó con 1387 tests, sin fallos, errores ni omitidos. Los tests con fixture B1 y servidores HTTP locales son simulaciones. En develop, el endpoint local de core respondió 200 con SIUM/OK y GUARANI/OK para una chequera existente; sus tres materias coincidieron con B1 después del agrupado. Otro caso real excluyó las tres cursadas de otra responsable y devolvió GUARANI/SIN_INSCRIPCION. La prueba posterior consultó Consul real con `passing` y sin propiedades URL de Feign: pasaron los dos casos de materias y un tercero no de grado sin llamadas a fuentes. Las cinco sesiones del core estuvieron en solo lectura. Se usó una pasarela de transporte hacia los puertos publicados de develop, sin modificar el catálogo ni las respuestas. No se verificó acceso directo desde la Mac a las direcciones anunciadas, ni cursadas Guaraní reales de grado (el caso positivo usa Ingreso).

## [11.6.1] - 2026-10-28

### Added

- `KafkaTopicsConfiguration.notificacionResultadoDltTopic` declara `notificacion-resultado.DLT` con retención de 14 días y `min.insync.replicas = min(2, replicas)`, igual que `payment-processed.DLT`. El listener ya derivaba a ese topic, pero no estaba declarado: sólo existía si el broker tenía `auto.create.topics.enable=true`, con la retención por defecto.
- `KafkaAutoconfiguracionTest` falla si `org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration` o `KafkaProperties` no están en el classpath: sin el módulo `spring-boot-kafka` no hay bean `KafkaAdmin` y los `NewTopic` quedan inertes.

### Changed

- `spring.kafka.bootstrap-servers` pasa a `${SPRING_KAFKA_BOOTSTRAP_SERVERS:kafka:9092}` (antes `kafka:9092` fijo): el broker se puede fijar por entorno.
- `spring.kafka.admin.fail-fast: true` y `spring.kafka.admin.modify-topic-configs: true`: el servicio ya no arranca si el broker no responde o no se pueden crear los topics, y a los topics existentes se les aplica la configuración declarada en los `NewTopic` (retención, `min.insync.replicas`). Antes seguía vivo sin topics y los DLT aparecían por auto-create, sin retención.
- Se quita `spring.kafka.consumer.key-deserializer` de `bootstrap.yml`: no tenía lectores, porque las dos factories de `KafkaConsumerConfig` reciben la instancia de `StringDeserializer`.
- `src/test/resources/application.yml` y `application-it.yml` excluyen `org.springframework.boot.kafka.autoconfigure.KafkaAutoConfiguration`: sin broker, los tests y los IT de lectura no intentan crear topics ni esperan el timeout de `KafkaAdmin`.

### Fixed

- `pom.xml` pasa de `org.springframework.kafka:spring-kafka` a `org.springframework.boot:spring-boot-starter-kafka` (4.1.2). En Spring Boot 4 la auto-configuración de Kafka vive en el módulo `spring-boot-kafka`; declarando sólo `spring-kafka` el proyecto compilaba, pero no había `KafkaAdmin` y los `NewTopic` de `KafkaTopicsConfiguration` no se aplicaban.
- `KafkaConsumerConfig` propaga `spring.kafka.consumer.auto-offset-reset` (default `earliest`) a las props de `consumerFactory` y `notificacionResultadoConsumerFactory`. El yml lo declaraba, pero las factories se arman a mano y no lo leían: el cliente caía en el default de Kafka (`latest`) y un grupo nuevo se salteaba los pagos ya publicados en `payment-processed`. Test: `propagaAutoOffsetResetAlClienteKafka`.
- `KafkaConsumerConfig` ya no pone `KEY_DESERIALIZER_CLASS_CONFIG`/`VALUE_DESERIALIZER_CLASS_CONFIG` en las props: las instancias se pasan al factory, y la clase declarada hacía que Kafka instanciara un `ErrorHandlingDeserializer` sin delegate, que falla al deserializar.
- `KafkaProducerConfig.producerFactory` ya no pone `KEY_SERIALIZER_CLASS_CONFIG`/`VALUE_SERIALIZER_CLASS_CONFIG`: se pasan las instancias (`StringSerializer` y `JacksonJsonSerializer`). Declarar la clase no tenía efecto y, si se quitaba la instancia, Kafka creaba el serializer con `addTypeInfo=true` y volvía a escribir `__TypeId__`.

> Based on `git diff HEAD` (staged; HEAD `9f48ae07`, merge del PR #493; 10 archivos, +102/−10: `pom.xml`, `configuration/KafkaConsumerConfig`, `KafkaProducerConfig`, `KafkaTopicsConfiguration`, `src/main/resources/bootstrap.yml`, los tests `KafkaAutoconfiguracionTest` (nuevo)/`KafkaConsumerConfigTest`/`KafkaTopicsConfigurationTest` y los dos `src/test/resources/*.yml`) y el código real de `KafkaTopicsConfiguration`, `KafkaConsumerConfig`, `KafkaProducerConfig` y `bootstrap.yml`. No hay cambios de URL, contrato REST, DTO ni esquema (sin DDL); no se agrega ni se retira ningún endpoint ⇒ incremento **patch** de SemVer (`11.6.0` → `11.6.1`, `pom.xml`), criterio de fixes del repo. La dependencia `spring-boot-starter-kafka` ya existe en la versión del parent (`spring-boot-kafka-4.1.2.jar` en el repositorio local contiene `org/springframework/boot/kafka/autoconfigure/KafkaAutoConfiguration` y su metadata declara `spring.kafka.admin.fail-fast` y `spring.kafka.admin.modify-topic-configs`). **Nota de despliegue**: con `fail-fast: true` el arranque falla si el broker no es alcanzable o si faltan permisos para crear topics; `modify-topic-configs: true` requiere permiso para alterar la configuración de los topics existentes. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); `mmdc` validó los `.mmd` tocados. Fecha de release tomada del día en curso del entorno de trabajo (2026-10-28).

## [11.6.0] - 2026-10-28

### Added

- `GET /api/tesoreria/core/materiasInscriptas/{facultadId}/{tipoChequeraId}/{chequeraSerieId}` devuelve las materias de grado inscriptas según SIUM. `GetMateriasInscriptasUseCaseImpl` carga la chequera (`ChequeraSerieService`) y su tipo (`TipoChequeraService`), consulta a la facultad con lectivo, geográfica, persona y documento de la chequera (`PendienteInfoFacultadService`), traduce el período con `PeriodoCursada.desde` y agrupa con `AgrupadorMaterias`.
- Resultados por caso: con inscripción `SIUM/OK` con cursos, períodos y materias; sin inscripción `SIUM/SIN_INSCRIPCION`; chequera sin clase o con `grado != 1` lista vacía sin llamar a la facultad; cualquier `RuntimeException` de la llamada, la conversión o el agrupado `SIUM/NO_DISPONIBLE` con HTTP 200 y cursos vacíos.
- El `warn` de `NO_DISPONIBLE` lleva facultad, chequera, clase de la excepción y status HTTP (`null` si no hubo respuesta). No lleva mensaje, cuerpo, URL ni stack trace; un test lo verifica.
- Chequera inexistente: `MateriasInscriptasController` responde `400` con `ChequeraSerieException`, igual que `GET chequera/estado`.
- Tests: 14 del use case, 1 web nuevo (`400`) y `MateriasInscriptasEnsambladoTest` (consumer real de `pendienteInfo`, use case, agrupador y mapper contra `materias-control.json`; y un servidor del JDK que responde a los 2 s con lectura de 500 ms, que exige que el servidor reciba el pedido, que la falla sea un `ResourceAccessException` y que la espera sea de al menos 450 ms).
- Diagramas `docs/hexagonal-materiasInscriptas.mmd` y `docs/hexagonal-pendienteInfo.mmd`; sección "Privacidad" en `TODOS.md` (logs existentes con datos personales).

### Changed

- `GetMateriasInscriptasUseCaseImpl` deja de devolver siempre `[]`: pasa de un constructor sin dependencias a tres services inyectados.
- `GET chequera/estado` no cambia y no llama a la facultad (`estadoChequera` sin diferencias en este release).

> Based on `git diff HEAD` (staged; HEAD `07075a84`, merge del PR #492; 13 archivos, +737/−14) y el código real de `chequera/materiasInscriptas/application/usecases/GetMateriasInscriptasUseCaseImpl`, `infrastructure/web/controller/MateriasInscriptasController` y de `extern/facultad/pendienteInfo`. La ruta, los DTO de respuesta y el agrupador no cambian respecto de #482 y #486; solo el 400 es un comportamiento nuevo, sin versión publicada previa (el stub de #482 no salió en un release) ⇒ incremento **minor**.

## [11.5.0] - 2026-10-27

### Added

- Auditoría transversal (paquete nuevo `um.tesoreria.core.audit`, 18 clases): captura eventos `REQUEST` desde `AuditRequestFilter` (correlación por `X-Request-Id`, actor por `X-User-Id` o `X-Usuario-Id`, login por `X-Usuario-Login`, IP por `X-Forwarded-For`) y eventos `CHANGE` desde `AuditEntityListener`, registrado en `AuditEventListenerRegistrar` sobre `POST_INSERT`/`POST_UPDATE`/`POST_DELETE` más un `FLUSH`. `AuditDiffBuilder` arma el diff de propiedades escalares (ignora asociaciones, colecciones y `created`/`updated`) con `beforeData`/`afterData` y lo trunca en `max-payload-chars`.
- Outbox transaccional `audit_outbox` con script `sql/001_audit_outbox.sql` (la aplicación no crea ni migra esquema): `AuditOutboxWriter` inserta con la conexión de la transacción de negocio, de modo que se confirman juntos el cambio y su evento; el evento `REQUEST` se escribe en una transacción nueva (`REQUIRES_NEW`) porque se emite después del negocio, incluso si hubo rollback.
- Envío al servicio de auditoría (`AuditOutboxSender`): lote configurable, reclamo por `claim_token` con lease de 60 s (sin `SKIP LOCKED`), backoff exponencial hasta `max-attempts`, `FAILED` para `400`/`401`/`403`/`422` y para los rechazos parciales que devuelve el lote, y limpieza diaria (03:30) de las filas `SENT` con más de 7 días. `POST {url}/api/tesoreria/auditoria/evento/lote` con `X-API-Key`.
- Modos `OFF`/`LOG`/`SEND` (`tesoreria.audit.mode`, default `SEND`) con interruptores `request-events`/`change-events` y `excluded-entities`; en tests la captura queda en `OFF`.
- Resumen de operaciones masivas: `AuditBulkService`, `AuditBulkScope` y `BulkContext` agrupan la generación de cuotas en un evento `SUMMARY` por entidad y operación. Umbral `bulk-min-rows` (default 20) y entidades `summary-entities` (`ChequeraCuotaEntity`, `ChequeraSerieEntity`, `ChequeraTotalEntity`); cableado en `JpaChequeraCuotaRepositoryAdapter.saveAll` como `alta-cuotas`. Las bajas nunca se resumen.
- `AuditManualChange` (`change(...)` y `sequence(...)`) para las escrituras que no pasan por JPA, usado por los cuatro correlativos anuales de compras (`CompraPedidoSecuencia`, `CompraCotizacionSecuencia`, `CompraFormalizacionSecuencia`, `CompraRecepcionSecuencia`), que siguen reservando con `LAST_INSERT_ID` y ahora emiten su `CHANGE` en la misma transacción.
- Guard estático `AuditCoverageGuard` y su test: recorren `src/main/java` y fallan si aparece una escritura que saltee el ciclo de vida de JPA sin declararse en `src/test/resources/audit-coverage-exceptions.txt`; una excepción sobrante también rompe el test. La allowlist vigente tiene sólo los cuatro correlativos, con motivo.
- `KafkaTopicsConfiguration`: declara los topics de los que el servicio es dueño (`send-chequera`, `send-cuota`, `send-correo` y `payment-processed.DLT` con retención de 14 días) con `app.kafka.topics.partitions`/`replicas` (`APP_KAFKA_TOPIC_PARTITIONS`/`APP_KAFKA_TOPIC_REPLICAS`) y `min.insync.replicas = min(2, replicas)`.
- `ProveedorPagoSincronizacionService` con `ProveedorPagoSincronizacionRepositoryCustom(Impl)` (Criteria API): resuelve los comprobantes con `fecha_pago` desincronizada y los guarda como entidades, así cada fila corregida emite su `CHANGE` con `beforeData`/`afterData`.
- Guía [Auditoría transversal](docs/auditoria.md) y diagrama `docs/auditoria.mmd`.

### Changed

- `compras/pedidos/compraAutoridadUsuario` y `compras/pedidos/compraPedidoAutorizante`: los adaptadores pasan de `JdbcTemplate` a JPA (`JpaCompraAutoridadUsuarioAdapter`, `JpaCompraPedidoAutorizanteAdapter`, con `CompraAutoridadUsuarioEntity` y `CompraPedidoAutorizanteDependenciaEntity` + `@IdClass`) y repositorios derivados, para que asignar o quitar quede auditado. Rutas, DTO y respuestas no cambian.
- `compras/facturaPendiente`: se elimina el `@Query` nativo `updateFechaPagoInProveedorPago` y su llamada desde `GetFacturasPendientesUseCaseImpl`. `SheetService.generateFacturasPendientes` sincroniza `fecha_pago` con JPA antes de leer: el reporte sale igual, pero la consulta de facturas pendientes ya no escribe. Cuando una orden de pago tiene varios valores, el Criteria toma el de menor `opv_orden` (el `UPDATE` nativo elegía uno cualquiera).
- Se quitan los `@Modifying` innecesarios de los deletes derivados en 29 repositorios (hexagonal, legacy y Kotlin) y los dos `@Query` de borrado masivo de `ProveedorArticuloRepository` y `ProveedorArticuloTrackRepository` pasan a métodos derivados: las bajas ahora disparan los listeners de auditoría.
- `ubicacionArticulo`: la baja de vínculos usa `deleteAllById` en lugar de `deleteAllByIdInBatch`, para que cada borrado pase por `em.remove` y quede auditado.

> Based on `git diff HEAD` (staged; HEAD `b32d6707`, merge del PR #480; 89 archivos, +3508/−369) y el código real de `src/main/java/um/tesoreria/core/audit/`, `configuration/KafkaTopicsConfiguration`, `service/ProveedorPagoSincronizacionService`, los adaptadores JPA de `compraAutoridadUsuario`/`compraPedidoAutorizante`, `src/main/resources/bootstrap.yml` y `src/test/resources/{application.yml,audit-coverage-exceptions.txt}`. Propuesta **minor** de SemVer (`11.4.0` → `11.5.0`, `pom.xml`): se agrega una capacidad nueva (auditoría con outbox, modos y resumen masivo) y topics propios, sin cambiar rutas, contratos REST, DTO ni respuestas existentes. Requiere DDL externo (`sql/001_audit_outbox.sql`) y las variables `TESORERIA_AUDIT_*`; sin ese script dejar el modo en `LOG`/`OFF`, porque `SEND` intenta escribir el outbox. Las migraciones JDBC→JPA y la limpieza de `@Query`/`@Modifying` son internas y mantienen las respuestas; el único cambio observable es que la lectura de facturas pendientes ya no normaliza `fecha_pago` por sí sola (lo hace la generación del reporte). Nuevas pruebas: `AuditCoverageGuardTest`, `AuditManualChangeTest`, `AuditMaskingTest`, `AuditTestModeTest`, `KafkaTopicsConfigurationTest` y los `JpaCompraAutoridadUsuarioAdapterTest`/`JpaCompraPedidoAutorizanteAdapterTest` que reemplazan a los `Jdbc*AdapterTest`. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); `docs/auditoria.mmd` validado con `mmdc`. Fecha de release tomada del día en curso del entorno de trabajo (2026-10-27).

## [11.4.0] - 2026-10-25

### Added

- Cuentas bancarias (#409): slice `contable/bancaria` con casos de uso de alta, edición y baja, `BancariaEntity` propia con columnas explícitas e historial #404 (entidad `bancaria`, clave `cub_id`) en la misma transacción. `BancariaController` suma `POST`, `PUT /{id}`, `DELETE /{id}`, `GET /{id}` y `GET /{id}/uso` (`{valores, libroBanco, eliminable}`); `GET /bancaria/` no cambia.
- Edición por presencia de campos: ausente conserva, `null` vacía (texto `''`, `proveedorId` en `NULL`); `numeroCuenta` en `null` es `400 CUENTA_REQUERIDA`. Precondición opcional `updated`: si no coincide con lo guardado, `409 CAMBIO_CONCURRENTE`.
- Validaciones: CUIT (módulo 11, se guarda con guiones) y CBU (22 dígitos con verificadores); textos de hasta 64 caracteres representables en latin1/cp1252; enteros exactos para `proveedorId` (1–32767), `numeroCuenta` (hasta 11 dígitos) y `bancariaId`; existencia de cuenta contable y proveedor por los puertos públicos de sus slices.
- Baja con `@Lock(PESSIMISTIC_WRITE)` y rechazo `409 EN_USO` con conteos si hay valores (`valores.val_cuentaorigen`) o movimientos de libro banco (`libro_banco.lib_cub_id`), con entidades de lectura mínimas y métodos derivados (sin SQL nativo). Solo una violación de FK se traduce a `409`.
- Guía [Cuentas bancarias](docs/gestion-cuentas-bancarias.md) y diagrama `docs/hexagonal-bancaria.mmd`; entrada en `TODOS.md` para migrar las lecturas y retirar `Bancaria.kt`.

### Changed

- La cuenta contable de una cuenta bancaria pasa a ser obligatoria en la API: `CompraService` la usa al pagar y fallaba con `NullPointerException` si faltaba. Las 16 cuentas de dev ya la tienen.
- Los errores de las rutas nuevas llevan cuerpo `{status, error, codigo, message}` (VB6 lo toma como rechazo); las respuestas de éxito no llevan `status`.

> Based on git diff contra `origin/develop` (`feb7267f`): slice `hexagonal/contable/bancaria`, `BancariaController` y `BancariaExceptionAdvice`. Propuesta **minor** (`11.2.0` → `11.4.0`): rutas nuevas, ninguna existente cambia. Sin DDL ni dependencias nuevas; requiere `gestion_escritura_historial` (#404). Verificación: `mvn test` (1272 pruebas, H2 y colaboradores simulados); `BancariaDevDbIT` (6 pruebas, dev con copias `TEMPORARY`); `BancariaDevE2E` (12 pruebas contra las tablas reales de dev vía relay: alta/edición/baja, FK real de MySQL, latin1, precondición `updated`, locks con espera en `INNODB_LOCK_WAITS` y mutantes sin lock; la base quedó idéntica y los `AUTO_INCREMENT` restaurados). Sin probar con el ejecutable VB6 ni con un pago real de `CompraService` (solo unitaria con Mockito). Diagrama Mermaid pendiente de validar en CI.

## [11.3.0] - 2026-10-25

### Added

- `GET /api/core/cursocargocontratado/periodo/{anho}/{mes}` (también publicado como `/cursocargocontratado/periodo/{anho}/{mes}`): devuelve todos los cursos-cargo contratados del período en una sola llamada. Reutiliza `CursoCargoContratadoService.findAllByPeriodo` y el derivado `JpaCursoCargoContratadoRepository.findAllByAnhoAndMes` que ya existían (sin `@Query`). Cambio aditivo: ninguna ruta existente cambia.
- Test `CursoCargoContratadoControllerTest` (`MockMvc` standalone sobre el controlador real con `service` simulado) que caracteriza la respuesta del endpoint de período: `200` y los campos `cursoCargoContratadoId`, `cursoId`, `cargoTipoId` y `horasSemanales`.

> Based on `git diff HEAD` (staged; HEAD `29dc554e`; el cambio funcional son 3 archivos, +86/−0: `CursoCargoContratadoController` con el nuevo `@GetMapping("/periodo/{anho}/{mes}")` de dos `@PathVariable`, el test nuevo en `src/test/java/um/tesoreria/core/controller/CursoCargoContratadoControllerTest.java` y este `CHANGELOG.md`; más la preparación de release en `pom.xml`, `README.md` y `docs/README.md`) y el código real de `CursoCargoContratadoController`, `CursoCargoContratadoService.findAllByPeriodo` y `JpaCursoCargoContratadoRepository.findAllByAnhoAndMes`. Sólo agrega un endpoint de lectura ⇒ incremento **minor** de SemVer (`11.2.1` → `11.3.0`, `pom.xml`). Sin DDL, sin dependencias nuevas y sin cambios en rutas, DTO ni respuesta de los endpoints existentes; el endpoint devuelve `CursoCargoContratadoEntity`, igual que las lecturas vigentes `findAllByPersona` y `findAllByCurso` del mismo slice. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`). Fecha de release tomada del día en curso del entorno de trabajo (2026-10-25).

## [11.2.1] - 2026-10-23

### Changed

- Actualización de dependencias (`pom.xml`): Spring Boot `4.1.1` → `4.1.2`, Spring Cloud `2025.1.3` → `2025.1.4`, Lombok `1.18.38` → `1.18.48`, MySQL Connector/J `26.7.0` → `26.10.0`, Guava `33.6.0-jre` → `33.7.2-jre`, Apache POI y POI-OOXML `5.5.1` → `6.0.0`, springdoc-openapi `3.1.0` → `3.1.1`, ModelMapper `3.2.6` → `3.2.8` y el plugin JaCoCo `0.8.13` → `0.8.15`. Kotlin `2.4.21`, OpenPDF `3.0.5` y json-path `3.0.0` no cambian.
- Consul (`bootstrap.yml`): `spring.cloud.consul.discovery.query-passing: true`, para que el descubrimiento (Feign/LoadBalancer) resuelva sólo instancias con los checks en `passing`. Se agrega junto al `health-check-path` de readiness y la poda por `health-check-critical-timeout`.

> Based on `git diff HEAD` (staged; HEAD `d1f9584b`; 2 archivos, +12/−10: `pom.xml` con diez versiones actualizadas —incluida la propiedad `lombok.version` y el plugin `jacoco-maven-plugin`— y `src/main/resources/bootstrap.yml` con `query-passing: true` bajo `spring.cloud.consul.discovery`) y el `pom.xml` real. Todo es interno/operativo: ninguna URL, contrato REST, DTO, respuesta ni esquema cambia, no hay dependencias nuevas (sólo versiones) y `spring.cloud.consul.discovery.query-passing` es configuración opcional con default `false`, así que el comportamiento previo se mantiene si no se despliega el archivo ⇒ incremento **patch** de SemVer (`11.2.0` → `11.2.1`, `pom.xml`). Sin DDL. El uso de POI en el código se limita a la API estable `ss.usermodel`/`XSSFWorkbook` (`BalanceService`, `SheetService`, `PayPerTicFileService`), revisado para el salto `5.5.1` → `6.0.0`; no se compiló. Actualizados `README.md` (§versión, Spring Boot, tabla de dependencias y badges) y `docs/dependencies.mmd`. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); `docs/dependencies.mmd` validado con `mmdc`. Fecha de release tomada del día en curso del entorno de trabajo (2026-10-23).

## [11.2.0] - 2026-10-22

### Added

- Ejercicios (#408): slice `contable/ejercicio` con casos de uso de alta, edición y baja, `EjercicioEntity` propia con columnas explícitas e historial #404 (entidad `ejercicio`, clave `eje_id`) en la misma transacción. `EjercicioController` queda como fachada de POST, PUT y DELETE; las lecturas no cambian.
- Alta del ejercicio siguiente: id `último + 1`, del 1 de marzo al último día de febrero y nombre `Ejercicio Económico <año>`; lo omitido se deriva y lo enviado tiene que coincidir. Límite `Year(último.fechaInicio) > Year(hoy) + 1` con el `Clock` inyectable. Insert estricto con `persist` + `flush`.
- Baja del último ejercicio de año futuro, con rechazo si hay movimientos (`movcon`) o asientos (`asiento`) en el período o una FK que lo referencia. Nuevos puertos públicos `ExistsByFechaContableBetweenUseCase` (`contable/cuentaMovimiento`) y `ExistsAsientoByFechaBetweenUseCase` (`contable/asiento`), con métodos derivados y sin SQL nativo.
- Guía [Ejercicios](docs/gestion-ejercicios.md) y diagrama `docs/hexagonal-ejercicio.mmd`.

### Changed

- `PUT /ejercicio/{id}` solo cambia `bloqueado` (0 o 1) y las órdenes contables; `null` conserva lo guardado. Nombre o fechas distintos de lo guardado responden `409` (`CAMPO_INMUTABLE`); antes el PUT reemplazaba toda la entidad y rellenaba con la fecha actual lo omitido. Sin cambio real no deja historial.
- Los rechazos de regla responden `409` con `{status, error, codigo, message}` (`SALTO`, `DUPLICADO`, `LIMITE_ALTA`, `NO_ES_ULTIMO`, `NO_FUTURO`, `EN_USO`, `CAMPO_INMUTABLE`); id inexistente `404` y cuerpo mal formado o `bloqueado` fuera de {0,1} `400`, siempre con JSON. `DELETE` de un id inexistente pasa de `204` a `404`.
- `POST` ya no es un upsert: antes `save` hacía merge sobre cualquier id; ahora el alta es un `INSERT` estricto y responde con el ejercicio derivado (id, fechas y nombre calculados). `PUT` de un id inexistente pasa de un error sin cuerpo (`EjercicioException`) a `404` con JSON; los errores se responden desde `EjercicioExceptionAdvice`, que cubre `EjercicioController` y `AsientoInflacionController`.
- Las respuestas de POST y PUT ya no incluyen `created` ni `updated`.
- Alta, baja y edición leen con `@Lock(PESSIMISTIC_WRITE)` (último ejercicio o fila editada); el alta, la edición y la baja reintentan (hasta 3 veces, con espera aleatoria) solo si MySQL revierte la transacción por deadlock (error 1213; el SQLState 40001 no distingue el lock wait timeout 1205); un lock wait timeout u otro fallo de bloqueo responde `409` con `codigo` `CONCURRENCIA`.
- Validaciones nuevas: órdenes contables entre 0 y 32767 (columna `smallint`), `bloqueado` entre 0 y 1 y `nombre` de hasta 128 caracteres → `400`; el alta exige continuidad con el período del último ejercicio (`409 SALTO`) y, con la tabla vacía, un primer período regular (1 de marzo al último día de febrero). Un `nombre` en blanco o un `ejercicioId` menor o igual a cero se toman como omitidos. `bloqueado` y las órdenes se leen como enteros exactos: un decimal (por ejemplo `0.9`) responde `400` en lugar de truncarse.
- `AsientoInflacionService` pasa a depender del caso de uso: sus endpoints pueden responder `409`/`404`/`400` con JSON del slice (antes un error sin cuerpo) y, como las demás escrituras, requieren `gestion_escritura_historial`.
- Se retiran `add`, `update` y `delete` de `EjercicioService` (legacy), sin usuarios desde que la escritura pasó al slice.
- `AsientoInflacionService` actualiza el ejercicio con `UpdateEjercicioUseCase` mandando solo la orden contable que cambia: ya no puede revertir un bloqueo y deja historial.

### Fixed

- `EjercicioBloqueadoException` usaba `{}` en `MessageFormat` y su constructor lanzaba `IllegalArgumentException`; ahora `ContabilidadService.saveAsiento` lanza la excepción esperada.

> Based on git diff contra `origin/develop` (`bcaba9a0`) y los archivos nuevos de #408: casos de uso Create/Update/Delete, `EjercicioSiguiente`, `JpaEjercicioRepositoryAdapter`, `EjercicioHistorialAdapter`, `EjercicioUsoAdapter`, `EjercicioController`, `AsientoInflacionService` y los puertos nuevos de movimientos y asientos. Propuesta **minor** (`11.1.0` → `11.2.0`): rutas y campos de entrada sin cambios y reglas de negocio nuevas con `409`; el PUT más estricto, el `404` del DELETE y la ausencia de `created`/`updated` en las respuestas de escritura pueden afectar a clientes que dependan del comportamiento anterior, a confirmar en la revisión. Sin dependencias nuevas ni DDL nuevo; requiere `gestion_escritura_historial` (#404). Verificación: `mvn test` (1153 pruebas, con colaboradores simulados en los tres consumidores del flag); `EjercicioDevDbIT` (9 pruebas, dev vía relay con copias `TEMPORARY`); `EjercicioDevE2E` (14 pruebas contra dev vía relay, con reloj simulado en 2026-10-21; la base quedó idéntica y los `AUTO_INCREMENT` restaurados). Sin probar con el ejecutable VB6 ni con `CompraService.anulateValor` y `AsientoInflacionService` de punta a punta (solo unitarias). Diagrama Mermaid pendiente de validar en CI. Detalles en `docs/gestion-ejercicios.md`.

## [11.1.0] - 2026-10-22

### Added

- `GET /api/tesoreria/core/usuario/login-sugerido/{nombre}/{apellido}` (alias corto `/usuario/login-sugerido/...`): devuelve `LoginSugeridoResponse` con el primer login disponible para ese nombre y apellido **sin crear nada**. `400` si el nombre o el apellido no aportan caracteres utilizables; `409` si todos los candidatos están tomados. Los valores viajan por path (el cliente URL-encodea espacios y tildes).
- `LoginGenerator` (dominio puro, sólo `java.*`): normaliza el texto (quita diacríticos —tildes y ñ—, pasa a minúsculas y descarta todo lo que no sea `[a-z0-9]`), arma la base como **primera letra del nombre + apellido completo** (`Juan Pérez` → `jperez`) y resuelve colisiones agregando letras del nombre una por una (`juperez`, `juaperez`, `juanperez`) y, agotado el nombre, sufijos numéricos `2..99` (`juanperez2`). `MAX_LENGTH = 15`, declarado como el largo de `usuario.login` en el esquema histórico (`varchar(15)`, según el javadoc de la clase; no verificado contra la base).
- `SugerirLoginUseCase` / `SugerirLoginUseCaseImpl` y `UsuarioRepository.existsByLoginIgnoreCase(String)` (derived query `existsByLoginIgnoreCase` en `JpaUsuarioRepository`, sin `@Query`), implementado en `JpaUsuarioRepositoryAdapter`.
- `UsuarioAltaRequest` y `LoginSugeridoResponse` en `infrastructure/web/dto`, con `UsuarioDtoMapper.toDomain(UsuarioAltaRequest)` que omite del builder los flags nulos (no fuerza `0`/`1`).
- `LoginNoDisponibleException` (`application/exception`) para el alta sin login posible; el controlador la traduce a `409 Conflict`.
- Tests: `LoginGeneratorTest` (normalización, base, escalado de letras, nombres compuestos, tope de 15 sin duplicados), `SugerirLoginUseCaseImplTest`, `CreateUsuarioUseCaseImplTest` (generación, salto de logins tomados, reintento ante colisión en el insert, login explícito respetado y duplicado, falta de apellido, candidatos agotados) y seis casos nuevos en `UsuarioControllerTest` (200/400/409 del endpoint de sugerencia y del alta).

### Changed

- `POST /api/tesoreria/core/usuario/usuario` pasa a recibir `UsuarioAltaRequest`: `login` deja de ser obligatorio (se genera a partir de `nombre` + nuevo campo `apellido`) y se mantiene la compatibilidad con los clientes previos, que siguen enviando `login` explícito y sin `apellido`. `password` y `nombre` son los únicos campos `@NotBlank`; el resto de los flags pasan a ser opcionales (antes `UsuarioRequest` los exigía con `@NotNull`) y se persisten sólo si vienen.
- Alta de usuario (`CreateUsuarioUseCaseImpl`): cuando el payload no trae `login` se generan candidatos con `LoginGenerator` y se guarda el primero libre; si trae `login` explícito se respeta tal cual y **no** se consulta la existencia. Un login explícito duplicado ahora responde `409` con mensaje claro en lugar de propagar `DataIntegrityViolationException`, y una colisión entre la verificación y el insert se reintenta con el candidato siguiente limpiando `userId` (el `IDENTITY` deja el id asignado en memoria y el `save` siguiente sería un `UPDATE`).
- Alta de usuario: si viene `apellido`, se persiste `usuario.nombre` como `"<nombre> <apellido>"` (en la base el nombre completo sigue viviendo en `nombre`). Sin `apellido` el comportamiento es el de antes. `Usuario` gana el campo `apellido`, que **no** es columna: sólo existe para generar el login y componer el nombre.
- `docs/hexagonal-usuario.mmd` a v11.1.0: `LoginGenerator`, `SugerirLoginUseCase`/`SugerirLoginUseCaseImpl`, `existsByLoginIgnoreCase` en los tres niveles de repositorio, `Usuario.apellido`, `UsuarioAltaRequest`, `LoginSugeridoResponse` y el endpoint `sugerirLogin`.

> Based on `git diff HEAD` (staged; HEAD `753e3fa8`; 19 archivos, +654/−7: 14 bajo `src/main` —6 nuevos y 8 modificados—, 4 bajo `src/test` —3 nuevos y `UsuarioControllerTest` ampliado— y `docs/hexagonal-usuario.mmd`) y el código real del slice `hexagonal/usuarios/usuario` (`LoginGenerator`, `CreateUsuarioUseCaseImpl`, `SugerirLoginUseCaseImpl`, `UsuarioController`, `UsuarioAltaRequest`, `UsuarioDtoMapper`, `JpaUsuarioRepositoryAdapter`/`JpaUsuarioRepository`). Todo es **aditivo**: el endpoint de sugerencia es nuevo y el alta conserva la URL, acepta los payloads previos y sigue respetando el `login` explícito; sólo se relajan validaciones y se agrega `apellido` ⇒ incremento **minor** de SemVer (`11.0.0` → `11.1.0`, `pom.xml`). Sin DDL (`apellido` no se persiste y el tope de 15 sólo replica el largo que el javadoc de `LoginGenerator` declara para `usuario.login`, `varchar(15)` del esquema histórico — no se verificó contra la base), sin dependencias nuevas y sin cambios en los consumidores legacy (`CreateUsuarioUseCase` sólo lo usa `UsuarioService.add`; `UsuarioLdapController` va por `UsuarioLdapService`). Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); `docs/hexagonal-usuario.mmd` validado con `mmdc`. Fecha de release tomada del día en curso del entorno de trabajo (2026-10-22).

## [11.0.0] - 2026-10-22

### Added

- `CorreoEventPublisher`: único punto de publicación de solicitudes de correo (`send-correo`, `send-chequera`, `send-cuota`); core deja de hablar SMTP.
- Contrato del correo genérico en el topic `send-correo`: envelope `CorreoEvent` (`eventType=CORREO`, `version=1`, `eventId` UUID, `occurredAt`, `payload`) con `CorreoPayload` (`remitente` lógico `CHEQUERA`/`RECIBO`/`NOTIFICACION`, `para`, `replyTo`, `asunto`, `cuerpo`, `html`, `referencia`) y `ReferenciaNotificacion` (`tipo`, `id`). La dirección del `From` no viaja en el evento: la resuelve el sender desde su configuración.
- `SendCuotaEvent` (topic `send-cuota`) con sólo el `chequeraCuotaId`: el sender resuelve los datos y compone el correo.
- `NotificacionResultadoEvent` y `NotificacionResultadoListener`: core marca `persona_suspendido.notificado = 1` **sólo** cuando el sender confirma que el correo salió (topic `notificacion-resultado`); con `enviado = false`, referencia ausente o id no numérico sólo registra `WARN` y no marca nada.
- Consumidor de `notificacion-resultado` en `KafkaConsumerConfig` (`notificacionResultadoConsumerFactory` + `notificacionResultadoKafkaListenerContainerFactory`, deserialización por tipo target sin `__TypeId__`) con el mismo `DefaultErrorHandler` de backoff exponencial y derivación a `notificacion-resultado.DLT`.
- `KafkaProducerConfigTest` (el serializer no emite `__TypeId__` y conserva todos los campos de `SendChequeraEvent` y del envelope `CorreoEvent`), `CorreoEventPublisherTest`, `NotificacionResultadoListenerTest`, `MailChequeraServiceTest` y la cobertura del consumidor de resultados en `KafkaConsumerConfigTest`.

### Changed

- **BREAKING** `GET /chequera/sendChequera/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}/{copiaInformes}`, `GET /chequera/sendCuota/{...}`, `GET /chequera/notificaDeudor/{personaId}/{documentoId}`, `GET /notificacion/notifyDeudorChequera/{...}`, `POST /notificacion/deudorSuspendido` y `GET /notificacion/pagoProveedor/{proveedorMovimientoId}` responden **`202 Accepted`** (antes `200 OK`) y el cuerpo de éxito pasa a `Solicitud de envío en proceso` (antes `Envío de Correo Ok!!`/`Envio de Correo Ok!`): el envío pasó a ser asíncrono. Las URLs y el tipo `String` del cuerpo no cambian, y `GET /notificacion/notaDeudorChequera/{...}` sigue respondiendo `200` porque es una vista previa síncrona del texto. Los consumidores que comparan `status == 200` o el texto exacto del mensaje deben aceptar cualquier `2xx` y tratar el texto como informativo.
- **BREAKING** el topic `send-chequera` deja de llevar el header `__TypeId__`: `KafkaProducerConfig` publica con un `JacksonJsonSerializer` con `setAddTypeInfo(false)` y el `ProducerFactory`/`KafkaTemplate` quedan tipados con ese serializer. El contrato del topic pasa a ser el JSON del evento (el consumidor resuelve por tipo target), no el FQCN `um.tesoreria.core.event.SendChequeraEvent`.
- `MailChequeraService` y `NotificacionService` publican eventos en lugar de enviar por SMTP: `notificaDeudor`, `notificaDeudorChequera` y `notifyPagoProveedor` responden `Solicitud de envío en proceso`, devuelven `ERROR: Sin correos para ENVIAR` cuando el domicilio/proveedor no tiene direcciones (antes intentaba enviar una lista vacía) y ya no declaran `MessagingException` en su firma ni en los controladores. `notaDeudorChequera` sigue siendo una vista previa síncrona.
- `NotificacionService.notifyDeudorSuspendido` deja de marcar `persona_suspendido.notificado = 1` de forma optimista antes de enviar: la marca la pone el resultado confirmado por el sender, así un fallo de SMTP ya no deja al alumno como notificado sin haber recibido nada.
- `MailChequeraService.sendCuota` resuelve el `chequeraCuotaId` con `ChequeraCuotaService.findByUnique` y publica en `send-cuota` (antes llamaba por HTTP al sender usando la tabla legacy `mail_sender`).
- `MailChequeraService.sendChequeraPreSpoter` compara contra la constante del mensaje de solicitud (`MENSAJE_ENVIO`): el flujo spoter deja de guardar `status = 0` siempre.
- `spring-boot-starter-mail` reemplazado por `jakarta.mail-api` (sólo lo usa `ToolService.mailValidate`); se elimina `spring.mail` y `app.mail` de `bootstrap.yml` y de los `application.yml`/`application-it.yml` de test, junto con el health indicator de mail. La clave `app.testing` queda sin lectores (sigue en `bootstrap.yml`, sin uso): la redirección de todos los correos a una casilla fija desaparece, porque el destino lo arma el sender.

### Removed

- `MailSender`, `MailSenderService`, `MailSenderRepository`, `MailSenderException` y `ChequeraClient`: la tabla `mail_sender` y el cliente Feign al sender quedan sin uso.

> Based on `git diff HEAD` scoped to code (HEAD `6bdc31da`; 28 archivos, +715/−431: 20 bajo `src/main` —7 modificados, 8 nuevos y 5 eliminados, incluido `bootstrap.yml`—, 7 bajo `src/test` —4 tests nuevos, `KafkaConsumerConfigTest` ampliado y los dos `application*.yml`— y `pom.xml`) y el código real de `configuration/KafkaProducerConfig` (bean `JacksonJsonSerializer` con `setAddTypeInfo(false)`, `ProducerFactory`/`KafkaTemplate` tipados), `configuration/KafkaConsumerConfig` (`notificacionResultadoConsumerFactory`, `notificacionResultadoKafkaListenerContainerFactory`, `NotificacionResultadoEvent` agregado al `DeadLetterPublishingRecoverer`, `destinoDlt` = `<topic>.DLT`), `service/CorreoEventPublisher` (topics `send-correo`/`send-chequera`/`send-cuota`), `event/` (`CorreoEvent`, `CorreoPayload`, `Remitente`, `ReferenciaNotificacion`, `SendCuotaEvent`, `NotificacionResultadoEvent`), `listener/NotificacionResultadoListener` (marca `notificado` sólo con `enviado = true` y referencia `PERSONA_SUSPENDIDO`), `service/facade/MailChequeraService` y `service/facade/NotificacionService` (`MENSAJE_ENVIO`, `MENSAJE_SIN_CORREOS`, `destinatarios`, sin `JavaMailSender`) y los controladores `facade/ChequeraController`/`facade/NotificacionController` (`ResponseEntity.accepted()` en los seis endpoints de envío, `ResponseEntity.ok()` en `notaDeudorChequera`), más los tests nuevos de esos contratos. Cambio de contrato de una API pública (status `200` → `202` y mensaje de éxito) y del wire de un topic existente (`send-chequera` sin `__TypeId__`) ⇒ incremento **major** de SemVer (`10.0.0` → `11.0.0`, `pom.xml`), mismo criterio que `5.0.0`/`6.0.0`/`10.0.0` para cambios incompatibles. Coordinación de despliegue: `tesoreria-sender-service` debe consumir `send-correo`/`send-cuota`/`send-chequera` por tipo target y publicar `notificacion-resultado` (con referencia `PERSONA_SUSPENDIDO`); sin ese consumidor los correos quedan publicados sin enviar. Sin DDL (`persona_suspendido.notificado` ya existe) y sin dependencias nuevas (`jakarta.mail-api` viene del BOM de Boot; `spring-boot-starter-mail` se retira). Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); `docs/sequence-notificacion-correo.mmd` y `docs/dependencies.mmd` validados con `mmdc`. Fecha de release tomada del día en curso del entorno de trabajo (2026-10-22).

## [10.0.0] - 2026-10-21

### Added

- `docs/sql/V417__mercado_pago_context_date_last_updated.sql` (idempotente): columna `mercado_pago_context.date_last_updated DATETIME(6) NULL` con el `date_last_updated` del pago en Mercado Pago.
- `MercadoPagoContext.dateLastUpdated` (dominio + entidad + mapper + `UpdateMercadoPagoContextUseCaseImpl`) y guarda `eventoDesactualizado` en `ProcessPaymentEventUseCaseImpl`: un evento con `dateLastUpdated` anterior al ya aplicado se descarta con `WARN` y no revierte el estado. Los eventos sin el campo (productor anterior) se aplican como siempre y no borran la marca.
- `PaymentProcessedEvent.source` (`WEBHOOK_V1` | `IPN_LEGACY` | `MANUAL`), campo **aditivo** del evento: el consumidor lo usa sólo en el `WARN` del evento descartado para saber por qué vía llegó la entrega. Un productor que no lo envía deja el campo en `null` sin efecto (fuente: `event/PaymentProcessedEvent.java`, `ProcessPaymentEventUseCaseImpl`).
- Tests de la guarda de orden: evento más viejo descartado, evento más nuevo persiste la marca y evento sin fecha no se descarta ni borra la marca.
- `docs/sql/V416__reserva_vacante_notificacion_pago.sql` (idempotente): columna `reserva_vacante.notificacion_pago TINYINT(1) NOT NULL DEFAULT 0`, la marca de idempotencia de la notificación de pago que consume `tesoreria-umhub-service`.
- Endpoints internos `POST /api/tesoreria/core/umhub/reservaVacante/{reservaVacanteId}/notificacion/claim` (devuelve `true` si esta instancia debe notificar) y `.../release` (el envío falló), más `ReclamarNotificacionPagoUseCase` con claim atómico por `SELECT ... FOR UPDATE` (`findWithLockByReservaVacanteId`).
- Test `ReclamarNotificacionPagoUseCaseImplTest`: primer claim gana, segundo es no-op, `liberar` vuelve la marca a 0, reserva inexistente falla.
- `docs/sql/V415__uk_chequera_pago_id_mp.sql` (idempotente, `ddl-auto: none`): índice único `uk_chequera_pago_id_mp (id_mercado_pago)`, última defensa contra dos entregas concurrentes del mismo pago de Mercado Pago. Incluye el `SELECT` de detección de duplicados previos (no borrarlos: se resuelven por reversa administrativa) y el rollback.
- `KafkaTemplate<String, byte[]> dltKafkaTemplate` en `KafkaProducerConfig`: el `DeadLetterPublishingRecoverer` publica los bytes originales cuando el record no se pudo deserializar; con el template JSON esos bytes terminaban en base64 dentro de un string.
- Tests `PaymentEventListenerTest`, `PagoServiceTest`, `ProcessPaymentEventUseCaseImplTest`, `ChequeraPagoEntityTest` y la cobertura de backoff/DLT en `KafkaConsumerConfigTest`.
- `POST /api/tesoreria/core/mercadopago/renovaciones` (body `RenovacionesCandidatosRequest`): candidatos a renovar el enlace de pago. Selección con Criteria API en `JpaMercadoPagoContextRepositoryCustomImpl`: contexto `activo=1` con cuota no nula, fecha de vencimiento publicada en la ventana (o `changed=1` en la banda de reintento de 30 días), cuota pendiente (`pagado/baja/compensada = 0`), un vencimiento posterior **vigente** y una sola fila por cuota (el contexto activo más reciente). Keyset por `(fechaVencimiento, mercadoPagoContextId)` para que MySQL recorra el índice. Devuelve contexto + cuota + `fechaVencimientoDestino`/`importeDestino`, sin el JSON de preferencia (~6 KB por fila).
- `PATCH /api/tesoreria/core/mercadopago/updateContext/{id}/preferencia`: actualización parcial que solo escribe `fechaVencimiento`, `importe`, `initPoint`, `preferenceId`, `preference`, `changed` y `lastVencimientoUpdated`. Evita el *lost update* del `PUT` completo sobre `status`/`importePagado` cuando se acredita un pago durante el barrido.
- `POST /api/tesoreria/core/mercadopago/sanitize/activeContexts` (body `SanitizacionContextosRequest`): sanitiza contextos activos duplicados por `chequeraCuotaId`, conservando el de mayor `mercadoPagoContextId` y desactivando el resto. Por defecto corre en `dryRun`.
- `VencimientoMercadoPagoResolver` centraliza la regla de qué vencimiento corresponde publicar (antes privada en `MercadoPagoCoreService`).
- Sanitización **online** de contextos duplicados en `FindActiveByChequeraCuotaIdUseCaseImpl`: al tocar una cuota con más de un contexto activo se conserva el de mayor id y se desactivan los anteriores, sin borrar filas (un pago tardío se sigue registrando porque el webhook resuelve el contexto por id).
- Índice `idx_activo_fecha_vencimiento (activo, fecha_vencimiento)` aplicado a mano en la base de desarrollo (no hay script en el repo para este índice, a diferencia de V415/V416/V417): la primera página del barrido pasa de ~50 s a 0,14 s. Sin el índice la consulta funciona igual, sólo más lenta.
- Tests de `FindRenovacionesUseCaseImpl` y `SanitizeActiveContextsUseCaseImpl`.

### Changed

- Idempotencia end-to-end de `payment-processed` (fase 2, notificación). `ReservaVacante` gana `notificacionPago` y el claim se resuelve con lock pesimista dentro de una transacción; `updateNotificacionPago` persiste **sólo** el flag, así el `update` de estado/importe/vencimiento que ya usa el pago de reservas no lo pisa (fuente: `ReservaVacanteEntity`, `ReservaVacanteMapper`, `JpaReservaVacanteRepository`, `ReclamarNotificacionPagoUseCaseImpl`, `ReservaVacanteController`).
- Idempotencia end-to-end de `payment-processed` (fase 1, core). `PagoService.registraPagoMP` **refuerza** la idempotencia por `idMercadoPago` que antes era sólo un pre-check con `try/catch`: ahora es `@Transactional`, valida que el contexto tenga `idMercadoPago`, busca el pago existente sin excepción de control de flujo y el índice único `uk_chequera_pago_id_mp` cubre la carrera de dos entregas concurrentes (sin capturar `DataIntegrityViolationException` dentro de la transacción: el conflicto revierte y el reintento de Kafka termina en no-op). El `@Transactional` también cubre el replay manual por `GET /api/tesoreria/core/pago/registra/pago/mercadopago/{mercadoPagoContextId}`. Un pago **distinto** sobre una cuota ya pagada se registra igual con `WARN` (doble pago real: se resuelve por reversa, no se descarta) (fuente: `PagoService.java`, `ChequeraPagoEntity.java`, `docs/sql/V415__uk_chequera_pago_id_mp.sql`).
- `PaymentEventListener` deja de capturar las excepciones del procesamiento: antes el offset se commiteaba y el evento se perdía. `KafkaConsumerConfig` pasa a reintentar con backoff exponencial (1 s × 2, 5 reintentos) y deriva a `payment-processed.DLT`; un JSON inválido va directo al DLT por no ser reintentable (fuente: `PaymentEventListener.java`, `KafkaConsumerConfig.java`, `KafkaProducerConfig.java`).
- `ProcessPaymentEventUseCaseImpl` extrae `aplicarDatosDelPago` (que además persiste `dateLastUpdated` sólo si el evento lo trae) y deja explícito en el javadoc que la idempotencia vive en los efectos y no en el `paymentId`: el caso de uso ya no cortaba los eventos repetidos y un refund o chargeback del mismo pago es una transición legítima que tiene que persistirse (fuente: `ProcessPaymentEventUseCaseImpl.java`).
- `GET /api/tesoreria/core/mercadoPagoContext/all/active/to/change` queda **legado y `@Deprecated`**: conserva su ventana de 90 días, pero ahora descarta los `chequeraCuotaId` nulos y los duplicados (los contextos de reserva de vacante abortaban el barrido del servicio de Mercado Pago). Lo reemplaza `POST /mercadopago/renovaciones`.
- `bootstrap.yml`: el chequeo de salud de Consul pasa a `/actuator/health/readiness` (antes el `/actuator/health` por defecto, que incluye los indicadores de base/Kafka) con `health-check-critical-timeout: 5m`, para que el servicio no se considere sano por depender de terceros y se pode si queda crítico más de cinco minutos (fuente: `src/main/resources/bootstrap.yml`).

### Removed

- `GET /api/tesoreria/core/mercadoPagoContext/all/active/cuota/id` (`FindAllActiveChequeraCuotaUseCase`) y `findAllByActivoOrderByMercadoPagoContextIdDesc`: no tenían consumidores en ningún servicio ni frontend.

> Based on `git diff HEAD` (HEAD `bcaba9a0`; 62 archivos de código, tests y SQL, +2093/−111: 51 bajo `src/main` con `bootstrap.yml`, 8 tests nuevos o ampliados y 3 scripts `docs/sql`) y el código real de los slices `mercadoPagoContext`, `umhub/reservaVacante`, `chequera/chequeraPago` más `configuration/` (Kafka), `listener/PaymentEventListener`, `service/facade/PagoService` y `service/facade/MercadoPagoCoreService`. Cada entrada se contrastó contra su archivo: los endpoints nuevos existen en `MercadoPagoCoreController` (`PATCH /updateContext/{id}/preferencia`, `POST /renovaciones`, `POST /sanitize/activeContexts`) y en `ReservaVacanteController` (`/{id}/notificacion/claim|release`); la consulta pesada es Criteria API en `JpaMercadoPagoContextRepositoryCustomImpl` (sin `@Query`); el DLT usa `ExponentialBackOff` de 5 intentos y `DeadLetterPublishingRecoverer` con los dos templates de `KafkaProducerConfig`; el `@Transactional` de `PagoService.registraPagoMP` y el índice `uk_chequera_pago_id_mp` están en el código y en `ChequeraPagoEntity`. **SemVer: major** (`9.7.0` → `10.0.0`, `pom.xml`) por el retiro de la ruta pública `GET /api/tesoreria/core/mercadoPagoContext/all/active/cuota/id` (`FindAllActiveChequeraCuotaUseCase` y `findAllByActivoOrderByMercadoPagoContextIdDesc`; sin referencias en este repo, el relevamiento de servicios y frontends es del autor del cambio): aunque nadie la use, quitar una URL expuesta es incompatible según el criterio del repo (mismo caso que `5.0.0`/`6.0.0`). El resto es aditivo: endpoints nuevos, campos nuevos al final de los records/DTOs y columnas con DDL idempotente. Sin dependencias nuevas. **Requiere aplicar V415, V416 y V417 antes de desplegar** (`ddl-auto: none`); el índice `idx_activo_fecha_vencimiento` se aplicó a mano en desarrollo y no tiene script en el repo. Verificación sin compilación ni tests por indicación del usuario; los `.mmd` de `mercadoPagoContext`, `reservaVacante` y `sequence-mercadopago-to-change` se actualizaron con la estructura real.

## [9.7.0] - 2026-10-20

### Added

- Plan de Cuentas (#407): `CuentaJerarquia` valida once dígitos enteros en grupos 1-2-2-2-4 sin huecos y calcula padre, ancestros, grados y rango por grado. `11010100000` termina en `11010109999`; no incluye cuentas hermanas.
- `GET /cuenta/sede/{geograficaId}/grado/{grado}` y alias `/api/tesoreria/core/cuenta/...`, con filtros exactos y orden por número de cuenta.
- Historial #404 del alta, las ediciones de integradoras, la edición y la baja dentro de sus transacciones; pruebas de dominio, casos de uso, adaptadores, persistencia y contrato HTTP; IT con copias `TEMPORARY` y E2E de concurrencia opt-in.

### Changed

- Alta: bloqueo de ancestros de raíz a padre antes de consultar movimientos; ancestro ausente, número inválido/duplicado o ancestro con movimientos → `409`. Insert estricto con `persist`, nunca merge; grados calculados e integradoras actualizadas atómicamente.
- Edición: fila bloqueada; `null` conserva, nombre vacío rechaza, sede `0` se guarda `NULL`; identidad conservada y grados recalculados; con hijas, `integradora` queda en 1. Se permite editar cuentas con movimientos.
- Baja: fila bloqueada, rechazo si tiene hijas o movimientos propios/en su rango, `delete` + `flush` y traducción de FK a `409`. Cuenta inexistente conserva `204` sin cuerpo. Todo rechazo de regla devuelve `{status,error,message}` para que VB6 reconozca el error.

### Fixed

- Recálculo de grados con entidades gestionadas y `@DynamicUpdate`: actualiza solo filas modificadas, sin reconstruir ni reinsertar cuentas borradas. `ContabilidadService` delega en Cuenta y conserva la limpieza de nombres sin merge y con bloqueo de escritura para no sobrescribir ediciones concurrentes.

> Based on git diff contra `origin/develop` (`e24920db`) y los archivos nuevos de #407: `CuentaJerarquia`, casos de uso Create/Update/Delete/RecalculaGrados, `JpaCuentaRepositoryAdapter`, repositorios derivados, `CuentaHistorialAdapter`, `CuentaController` y `ContabilidadService`. Propuesta **minor** (`9.6.3` → `9.7.0`) según el plan revisado: consulta aditiva y restricciones de negocio con nuevos `409`, conservando URL y campos existentes. Sin dependencias nuevas ni DDL nuevo; requiere `gestion_escritura_historial` (#404). Verificación: `mvn test` (1007 pruebas), MySQL dev vía relay con copias `TEMPORARY` (10 ejecutadas, 2 omitidas por corresponder a escenarios H2 de dos conexiones) y Mermaid validado. 8 E2E de concurrencia aprobados en dev vía relay, que fuerzan cada cruce y verifican el `LOCK WAIT` en `information_schema`; cada uno falla ante la regresión que protege (baja o alta sin bloqueo, recálculo sin `@DynamicUpdate` o con merge). La base quedó idéntica antes y después. Detalles en `docs/gestion-plan-cuentas.md`.

## [9.6.3] - 2026-10-20

### Fixed

- fix(compras/pedidos): `compra_pedido_item.referencia_web` pasa de `varchar(500)` a **`TEXT`**. `CompraPedidoItemEntity` declara la columna con `@Column(name = "referencia_web", length = 65535)` (antes `length = 500`), el mismo criterio que la propia entidad ya usa para `especificaciones` y que `CompraPedidoEntity` usa para `necesidad`. Motivo: las URLs de referencia de productos (marketplaces, buscadores) llevan parámetros de seguimiento y superan con facilidad los 500 caracteres, de modo que el valor quedaba limitado en la base (y con `sql_mode` estricto se rechaza con `Data too long for column 'referencia_web'`). Sin cambios de URL, DTOs ni contrato: `CompraPedidoItemRequest`/`CompraPedidoItemResponse`, el modelo de dominio `CompraPedidoItem` y `CompraPedidoItemMapper`/`CompraPedidoItemDtoMapper` siguen exponiendo `String referenciaWeb`; la lectura por JDBC de cotizaciones (`PedidoItemsPendientesJdbcAdapter` → `CompraCotizacionPendiente`/`CompraCotizacionPendienteResponse`) no se toca.

### Added

- docs: `docs/sql/V414__compras_referencia_web_text.sql` (idempotente, `ddl-auto: none`, base `tesium`): consulta `information_schema.COLUMNS` y, con `PREPARE`/`EXECUTE`, **agrega** `referencia_web TEXT NULL` si la columna no existe (bases creadas antes del slice de ítems) o la **modifica** a `TEXT` si ya existe como `varchar`. Requiere aplicarse antes de desplegar: sin el DDL, el límite de 500 caracteres sigue vigente en la base aunque la entidad ya espere `TEXT`.

> Basado en `git diff HEAD` (2 archivos: `CompraPedidoItemEntity.java` +1/−1 y `docs/sql/V414__compras_referencia_web_text.sql` nuevo, +23 líneas) y el código real del slice: `CompraPedidoItemEntity` (`@Column(name = "especificaciones", length = 65535)` como precedente en la misma tabla, `necesidad` con `length = 65535` en `CompraPedidoEntity`), `CompraPedidoItem`/`CompraPedidoItemRequest`/`CompraPedidoItemResponse` (el campo es `String`, sin `@Size` ni tope en el DTO), los dos mappers del slice y el consumidor de lectura `PedidoItemsPendientesJdbcAdapter` (`rs.getString("referencia_web")`). Es un fix de capacidad de una columna existente —sin rutas, DTOs, campos ni contratos REST nuevos o modificados— ⇒ incremento **patch** de SemVer (`9.6.2` → `9.6.3`, `pom.xml`). Sin dependencias nuevas. Cambio de esquema (`ddl-auto: none`, esquema externo): `compra_pedido_item.referencia_web` a `TEXT` (`V414`) — **requiere aplicarlo** antes de desplegar. Ningún diagrama cambia: `docs/hexagonal-compraPedidoItem.mmd` no modela tipos de columna y la estructura del slice sigue igual; `docs/README.md` actualiza el encabezado de versión y la línea del slice. Verificación **sin compilación ni tests por indicación del usuario** (no se ejecutó `mvn`) y **sin ejecutar el DDL** (no hay acceso a la base desde esta sesión; el script se revisó por lectura). Fecha de release tomada del día en curso del entorno de trabajo (2026-10-20).

## [9.6.2] - 2026-10-20

### Fixed

- fix(configuration): El consumidor de `payment-processed` deserializa por **tipo target** y deja de depender del header `__TypeId__` del productor. `KafkaConsumerConfig` construye `JacksonJsonDeserializer` con el constructor `(PaymentProcessedEvent.class, objectMapper, false)` (`useHeadersIfPresent = false`), así que el nombre de clase Java que publique `tesoreria-mercadopago-service` es irrelevante: el contrato del topic es el JSON del evento. Se elimina el `DefaultJacksonJavaTypeMapper` con el mapping fijo `um.tesoreria.mercadopago.service.domain.event.PaymentProcessedEvent → um.tesoreria.core.event.PaymentProcessedEvent` y su `setUseTypeMapperForKey(true)`, que resolvían por header: con cualquier otro FQN (por ejemplo el paquete nuevo `um.tesoreria.mercadopago.domain.event.PaymentProcessedEvent`) el deserializador fallaba y el `ErrorHandlingDeserializer` entregaba un valor nulo (el contenedor no tiene habilitado `checkDeserExWhenValueNull`), que `PaymentEventListener` registraba como error: el pago no se imputaba y los dos reintentos del `DefaultErrorHandler` (`FixedBackOff(1000L, 2)`) no lo recuperaban. Efecto lateral de seguridad: al no resolver tipos desde headers desaparece la deserialización arbitraria por `__TypeId__`, y el deserializador ya no necesita `spring.json.trusted.packages` (se retira el `addTrustedPackages("*")`).
- test(configuration): Nueva `KafkaConsumerConfigTest` (5 casos) sobre el deserializador real del `ConsumerFactory`: JSON sin headers de tipo, `__TypeId__` con el FQN del productor actual y `__TypeId__` de un paquete inexistente (ambos ignorados), campos nuevos tolerados (`schemaVersion`, `campoFuturo`, con `FAIL_ON_UNKNOWN_PROPERTIES` deshabilitado) y construcción del `kafkaListenerContainerFactory`.

### Changed

- changed(configuration): Los beans `consumerFactory()` y `kafkaListenerContainerFactory()` se tipan como `ConsumerFactory<String, PaymentProcessedEvent>` y `ConcurrentKafkaListenerContainerFactory<String, PaymentProcessedEvent>` (antes `Object`), coherentes con la firma de `PaymentEventListener.handlePaymentProcessed(PaymentProcessedEvent)`. No cambian topic, `group-id`, `bootstrap-servers`, reintentos ni `KafkaProducerConfig`; ninguna ruta ni contrato REST ni esquema se modifican. Las propiedades `spring.kafka.consumer.value-deserializer`, `spring.json.trusted.packages` y `spring.json.type.mapping` de `bootstrap.yml` quedan inertes para este listener, porque el `ConsumerFactory` se arma por código (no se tocó el archivo).
- docs: `AGENTS.md` §8 corregido para describir el consumidor real (tipo target, headers de tipo ignorados) en lugar de "trusted packages `*`".

> Basado en `git diff HEAD` acotado a `src/` (2 archivos, +120/−15 líneas: `KafkaConsumerConfig.java` +11/−15 y `KafkaConsumerConfigTest.java` +109 nuevo) y el código real: `KafkaConsumerConfig.consumerFactory()` (constructor de tres argumentos de `JacksonJsonDeserializer` verificable en `spring-kafka-4.1.1.jar` con `javap`; sin `DefaultJacksonJavaTypeMapper` ni `setUseTypeMapperForKey`), `PaymentEventListener` (`@KafkaListener` sobre `payment-processed`, grupo `tesoreria-core-group`, `containerFactory = "kafkaListenerContainerFactory"`), `PaymentProcessedEvent` (`@JsonIgnoreProperties(ignoreUnknown = true)`), `KafkaConsumerConfigTest` y `bootstrap.yml`. Es un fix de robustez del consumo de un evento existente —sin rutas, DTOs, campos ni esquema nuevos— ⇒ incremento **patch** de SemVer (`9.6.1` → `9.6.2`, `pom.xml`), con el mismo criterio que los parches anteriores. Sin dependencias nuevas (`spring-kafka` sigue viniendo del BOM de Boot 4.1.1). Ningún diagrama cambia: no hay slice hexagonal afectado (`docs/hexagonal-mercadoPagoContext.mmd` no modela la configuración de Kafka y sigue siendo válido) y `docs/deployment.mmd` sólo dibuja "App → Kafka" sin tipos ni headers; `docs/README.md` actualiza únicamente el encabezado de versión. Verificación **sin compilación ni tests por indicación del usuario** (no se ejecutó `mvn`); la firma del constructor usado se comprobó con `javap` sobre el jar local de `spring-kafka` 4.1.1. Fecha de release tomada del día en curso del entorno de trabajo (2026-10-20).

## [9.6.1] - 2026-10-18

### Changed

- chore(ci): El job `deploy` de `.github/workflows/deploy-staging.yml` **despliega a dos ambientes** desde el mismo push a `staging`, con una matriz de ambientes (`environment: [staging, staging-new]`, `fail-fast: false`): cada leg corre en el runner self-hosted etiquetado con ese ambiente (`runs-on: [self-hosted, linux, "${{ matrix.environment }}"]`), publica en el environment de GitHub homónimo (`environment.name: ${{ matrix.environment }}`) y se presenta en la UI con el ambiente en el nombre (`Deploy staging service (${{ matrix.environment }})`). Un fallo en un ambiente no cancela el otro. Se mantiene el gate de rama del job (`github.event_name == 'push' && github.ref == 'refs/heads/staging'`).
- chore(ci): Sin cambios en el resto del workflow: `verify` (`mvn -B verify`), `build-image` (una sola imagen publicada con el tag `${{ github.sha }}` y la caché `staging` de GHA) y el paso de despliegue, que en los dos ambientes sigue invocando `/data/docker/env-staging/deploy-tesoreria-core-staging.sh "${GITHUB_SHA}"`.

> Basado en `git diff HEAD` (1 archivo, `.github/workflows/deploy-staging.yml`, +7/−3 líneas) y el workflow completo leído en el repositorio: el job `deploy` (matriz de ambientes, `runs-on` y `environment` por leg, `name` con `${{ matrix.environment }}`) frente a `verify`/`build-image` y al paso `Deploy tesoreria core service`, que no cambian. Cambio interno de CI/CD que no modifica contratos, rutas, campos ni comportamiento de la API: incremento **patch** de SemVer (`9.6.0` → `9.6.1`, `pom.xml`), con el mismo criterio que el `4.1.1` del repo (cambios internos de CI/CD ⇒ patch) y sin dependencias nuevas ni cambios de esquema. `docs/deployment.mmd` no se modifica: describe el despliegue genérico (Cliente → LB → App → MySQL/Kafka/externos) y no enumera ambientes ni runners; ningún slice cambia de estructura, así que no hay diagrama hexagonal que sincronizar; `docs/README.md` sólo actualiza el encabezado de versión. Verificación **sin compilación por indicación del usuario** (no se ejecutó `mvn`: el cambio no toca código Java). Fecha de release tomada del día en curso del entorno de trabajo (2026-10-18).

## [9.6.0] - 2026-10-17

### Added

- feat(chequera/estadoChequera): **`estado` por cuota y `deuda` por producto** en `GET /api/tesoreria/core/chequera/estado/...`. Enum nuevo `EstadoCuota` (`BAJA`, `COMPENSADA`, `PAGADA`, `A_DEFINIR`, `VENCIDA`, `PENDIENTE`, evaluado en ese orden) en `CuotaEstado`/`CuotaEstadoResponse`, y `deuda = total - pagado` en `ProductoEstado`/`ProductoEstadoResponse`. "Hoy" es el día calendario argentino (`America/Argentina/Buenos_Aires`), con un bean `Clock` inyectado para probar el borde de las 21 a 24 h.

### Changed

- changed(chequera/estadoChequera): el endpoint lo consumen `report-service` y el frontend; Javadoc, `@Operation` y `docs/hexagonal-estadoChequera.mmd` actualizados. Cambio aditivo: ningún campo existente cambia.

> Basado en el diff de la rama contra `origin/develop` y el código real de `GetEstadoChequeraUseCaseImpl` (`estadoCuota`), `EstadoCuota`, `CuotaEstado`, `ProductoEstado` y sus Response/mapper. Todo es **aditivo** (campos nuevos al final de los records; ningún contrato existente cambia): incremento **minor** de SemVer (`9.5.1` → `9.6.0`, `pom.xml`). Sin dependencias ni cambios de esquema. Verificación: `mvn -B test` verde y prueba en vivo contra la base de desarrollo en dos chequeras reales (28 cuotas): `estado` coincide con un cálculo independiente sobre las filas de `chequera_cuota` y `deuda = total - pagado` en todos los productos. Sin probar aún contra `report-service` ni el frontend.

## [9.5.1] - 2026-10-17

### Fixed

- fix(chequera/chequeraSerie): `ChequeraSerieMapper.toEstadoUsuarioDomain` propaga `hpum` de la entidad al dominio (`entity.getHpum() != null ? entity.getHpum() : (byte) 0`). Ese mapper —usado sólo por `ChequeraSerieController.findAllByUsuario` (`GET /chequeraserie/usuario/{userId}/lectivo/{lectivoId}`) y `findAllByUsuarioAsignaciones` (`GET .../asignaciones`), alias `/api/tesoreria/core/chequeraSerie/...`, vía `JpaChequeraSerieRepositoryAdapter`) no mapeaba `hpum`, así que `ChequeraEstadoUsuarioResponse.from(ChequeraSerie)` (`getHpum() != null && getHpum() != 0`) devolvía siempre `false` aunque `chequera_serie.hpum` fuera 1. El campo se agregó a la respuesta en `9.5.0` y el otro mapper del slice (`toDomainModel`) ya lo mapeaba. El default `(byte) 0` replica el patrón de `enviado`/`retenida`/`flagPayperTic` del mismo mapper. Sin cambios de URL, contrato, campos ni esquema.
- test(chequera/chequeraSerie): Nueva `ChequeraSerieMapperTest` sobre `toEstadoUsuarioDomain`: `hpum = 1` ⇒ `1`, `hpum = 0` ⇒ `0`, `hpum` nulo ⇒ `0` y entidad nula ⇒ `null`. La prueba del controlador (`ChequeraSerieUsuarioControllerTest`) no cubría el mapper porque construye el dominio directamente.

> Basado en `git diff HEAD` (2 archivos, +79/−0 líneas: 1 en `ChequeraSerieMapper` y 78 en `ChequeraSerieMapperTest`) y el código real de `ChequeraSerieMapper.toEstadoUsuarioDomain` (línea `hpum` agregada, default `(byte) 0`) frente a `toDomainModel` (que ya mapeaba `hpum`), `JpaChequeraSerieRepositoryAdapter` (los cuatro únicos usos de `toEstadoUsuarioDomain`: `findAllByLectivoIdAndFacultadIdIn`, `...AndPersonaIdAndDocumentoId`, `...AndGeograficaIdInAndTipoChequeraIdIn` y `...AndGeograficaIdInAndTipoChequeraIdInAndPersonaIdAndDocumentoId`), `ChequerasPorUsuarioService`/`ChequerasPorUsuarioAsignadasService` (cada uno usa el par con/sin `personaId`) y `ChequeraEstadoUsuarioResponse.from` (`getHpum() != null && getHpum() != 0`, idéntico al `hpum` de `EstadoChequeraResponse`). Fix correctivo de un endpoint público existente (el flag `hpum` de la respuesta pasa a reflejar la columna), sin cambio de URL, contrato, campos ni esquema (`ddl-auto: none`: sólo se lee la columna existente `chequera_serie.hpum`): incremento **patch** de SemVer (`9.5.0` → `9.5.1`, `pom.xml`), mismo criterio que el parche de `deudaExamen` en `5.0.1`. Sin dependencias nuevas. `docs/hexagonal-chequeraSerie.mmd` sincronizado (título a v9.5.1; la estructura no cambia: la clase `ChequeraSerieMapper` y el método `toEstadoUsuarioDomain` ya estaban en el diagrama y el nodo `ChequeraEstadoUsuarioResponse` ya mostraba `+boolean hpum` desde `9.5.0`) y línea de `docs/README.md` actualizada. Verificación **sin compilación por indicación del usuario** (no se ejecutó `mvn`); `docs/hexagonal-chequeraSerie.mmd` validado con `mmdc`. Fecha de release tomada del día en curso del entorno de trabajo (2026-10-17).

## [9.5.0] - 2026-10-16

### Added

- feat(chequera/chequeraSerie): El contrato `ChequeraEstadoUsuarioResponse` — respuesta de los endpoints paginados `GET /chequeraserie/usuario/{userId}/lectivo/{lectivoId}` y `GET /chequeraserie/usuario/{userId}/lectivo/{lectivoId}/asignaciones` (alias `/api/tesoreria/core/chequeraSerie/...`) — incorpora el campo aditivo `hpum` (`boolean`, documentado con `@Schema`): `true` cuando `chequera_serie.hpum` no es nulo ni 0. Se deriva en `ChequeraEstadoUsuarioResponse.from(ChequeraSerie)` con la misma expresión que usa `GetEstadoChequeraUseCaseImpl` para el `hpum` de `EstadoChequeraResponse` (`getHpum() != null && getHpum() != 0`). Sin cambios de URL ni de campos existentes: un consumidor que ignore el campo no se ve afectado.
- test(chequera/chequeraSerie): `ChequeraSerieUsuarioControllerTest` cubre el campo nuevo en los dos endpoints: `$.content[0].hpum` `true` con la serie marcada (`hpum = 1`) y `false` sin marca HPUM.

### Changed

- chore(repo): integración de `graphify` (grafo de conocimiento del repositorio para agentes): plugin `.opencode/plugins/graphify.js`, atributo de merge `graphify-out/graph.json merge=graphify` en `.gitattributes`, `/graphify-out/` en `.gitignore` y sección "graphify" en `AGENTS.md`. Herramienta de desarrollo: sin cambios en el servicio, en sus dependencias Maven ni en el esquema.

> Basado en `git diff HEAD` (6 archivos, +84/−0 líneas: 2 en `ChequeraEstadoUsuarioResponse`, 3 en su prueba, 62 en el plugin `graphify.js`, 14 en `AGENTS.md` y 2 de configuración de repositorio) y el código real de `ChequeraEstadoUsuarioResponse` (componente `boolean hpum` con `@Schema` y `chequera.getHpum() != null && chequera.getHpum() != 0` en `from`), `ChequeraSerie.hpum` (`Byte`), `ChequeraSerieController.findAllByUsuario`/`findAllByUsuarioAsignaciones` (únicos consumidores, vía `ChequeraEstadoUsuarioPageResponse`) y `ChequeraSerieUsuarioControllerTest` (`hpum = 1` ⇒ `true`; sin marca ⇒ `false`). Un campo aditivo en la respuesta de endpoints existentes, sin cambio de URL ni de campo previo, es una capacidad pública backward-compatible: incremento **minor** de SemVer (`9.4.0` → `9.5.0`, `pom.xml`), con el mismo criterio que el `login` aditivo de `LoginResponse` en `4.6.0`. Sin dependencias nuevas ni cambios de esquema (`ddl-auto: none`: sólo se lee la columna existente `chequera_serie.hpum`). `docs/hexagonal-chequeraSerie.mmd` sincronizado (título a v9.5.0 y `+boolean hpum` en `ChequeraEstadoUsuarioResponse`) y línea de `docs/README.md` actualizada. Verificación **sin compilación por indicación del usuario** (no se ejecutó `mvn`); `docs/hexagonal-chequeraSerie.mmd` validado con `mmdc` (renderiza el nodo con `hpum`). Fecha de release tomada del día en curso del entorno de trabajo (2026-10-16).

## [9.4.0] - 2026-10-15

### Added

- feat(chequera/politicaArancelaria): **Sanitización de importes por arancel parcial en el recálculo de cuota**. Nuevo puerto de entrada `SanitizeChequeraCuotaArancelUseCase` y su implementación `SanitizeChequeraCuotaArancelUseCaseImpl`: resuelven el `arancelTipoId` (de la cuota o, en su defecto, de la serie) y el porcentaje de `arancel_porcentaje` por `(arancelTipoId, productoId)` (sin fila ⇒ factor 100%), emiten el diagnóstico de consistencia entre `importeN_original` y `lectivo_cuota.importeN` y reportan si corrigieron algún importe.
- feat(chequera/chequeraCuota): Nuevo método de dominio puro `ChequeraCuota.aplicarPorcentajeArancel(BigDecimal)`: normaliza `importe1/2/3 = importeNOriginal × porcentaje / 100` (escala 4, `RoundingMode.HALF_UP`), sin modificar `importeNOriginal` ni los vencimientos. Idempotente (con importes ya parciales el resultado no cambia).

### Changed

- changed(chequera/politicaArancelaria): El endpoint público `GET /api/tesoreria/core/politicaArancelaria/recalculate/cuota/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{productoId}/{alternativaId}/{cuotaId}/plazo/{plazo}` **ahora sanea y persiste**: antes de `resolveImporteReferencia`, `RecalculateCuotaByUniqueIndexUseCaseImpl` sanea la cuota en revisión y su cuota de referencia y **persiste cada una sólo si el cálculo no correspondía** (`ChequeraCuotaService.saveAll`); el recálculo (`importe3`/`vencimiento3`) sigue **sin persistirse** y sólo se devuelve en la respuesta. La URL y el contrato de `PoliticaArancelariaResponse` **no cambian** (compatible con el cliente VB6 que ya invoca el endpoint). `PoliticaArancelariaService.recalculateCuotaByUniqueIndex` pasa a `@Transactional`.
- changed(chequera/politicaArancelaria): Guardas de escritura: no se reescriben cuotas con `pagado`/`baja`/`compensada`/`manual` activos ni cuotas sintéticas sin `chequeraCuotaId` (fallback a `LectivoCuota`). `RecalculateCuotaByUniqueIndexUseCaseImpl` compone además `ChequeraSerieService` (para el `arancelTipoId`/`lectivoId` de la serie) y el nuevo puerto de saneamiento.

> Basado en `git diff HEAD` (10 archivos: 3 modificados + 7 nuevos, +1485 líneas) y el código real: `ChequeraCuota.aplicarPorcentajeArancel`/`calcularImporteArancel`, el puerto `SanitizeChequeraCuotaArancelUseCase.sanitize(ChequeraCuota, Integer, Integer)`, `SanitizeChequeraCuotaArancelUseCaseImpl` (resolución de porcentaje con default 100% vía `ArancelPorcentajeService.findByUnique`, diagnóstico `compararBase` contra `LectivoCuotaService.findByUniqueKey`, log `warn` de corrección), `RecalculateCuotaByUniqueIndexUseCaseImpl` (`sanitize`/`persistirSiCorregida`/`esPersistible` con las guardas, composición de `ChequeraSerieService.findByUnique`) y `PoliticaArancelariaService` (`@Transactional`). La composición cross-slice (`ArancelPorcentajeService`, `ChequeraSerieService`, `LectivoCuotaService`) se hace en la capa de aplicación, conforme al patrón del subdominio `chequera`. Cambio de comportamiento de un endpoint público (antes de sólo lectura) ⇒ incremento **minor** de SemVer (`9.3.0` → `9.4.0`, `pom.xml`). Sin dependencias nuevas ni cambios de esquema (`ddl-auto: none`; el saneo reusa columnas existentes). Verificación documentada en `docs/plan-sanitizacion-arancel-parcial-v2.md` §15: `mvn -B verify` **verde** (924 tests, 0 fallos; `ChequeraCuotaTest` 7 + `SanitizeChequeraCuotaArancelUseCaseImplTest` 6 + `RecalculateCuotaByUniqueIndexUseCaseImplTest` 6) y prueba end-to-end contra la base de desarrollo (`importe3 = 190000`; cuota 1 saneada a `162500/170625/178750` y cuota 8 a `190000/195700/201400`; `importeN_original` intactos; recálculo no persistido; idempotente). Fecha de release: día en curso del entorno (2026-10-15).

## [9.3.0] - 2026-10-14

### Added

- feat(compras/pedidos): **Recepción y conformidad (etapa 9) — entrega contra la Orden de Compra**. Nuevo slice `compraRecepcion` (subdominio `compras/pedidos`) que registra **una entrega/remito** contra una Orden de Compra: cabecera `compra_recepcion` (fecha, remito, resultado, intervención de Patrimonio, observación y usuario) y detalle `compra_recepcion_item` (cantidad recibida y resultado por ítem contratado de `compra_formalizacion_item`). Numeración propia `RC-AAAA-NNNNNN` (mecanismo `LAST_INSERT_ID`, §5/§14/§17). Endpoints en `/api/tesoreria/core/compraRecepcion`: `GET`, `POST /search`, `GET /{id}`, `GET /pendientes` (OCs del ejercicio con saldo pendiente, excluye las de pedidos ya `RECEPCIONADO`), `GET /por-formalizacion/{compraFormalizacionId}` (recepciones y **saldo derivado** por ítem) y `POST` (registra la entrega). El saldo **no se persiste**: se calcula `contratado − cubierto`.
- feat(compras/pedidos): **Cierre manual de la recepción** (`POST /compraRecepcion/formalizacion/{id}/cerrar`): exige motivo y deja los pedidos cubiertos en `RECEPCIONADO`, asentando el motivo en el historial del pedido (p. ej. cuando el proveedor no completará el saldo).
- feat(compras/pedidos): Estados nuevos `CompraPedidoEstado.RECEPCION_PARCIAL` y `RECEPCIONADO`, con las transiciones de dominio `CompraPedido.marcarRecepcionParcial`/`marcarRecepcionado()` y los casos de uso `MarcarRecepcionParcialCompraPedidoUseCase`/`MarcarRecepcionadoCompraPedidoUseCase`. Al registrar cada entrega, `CompraRecepcionService` recalcula los saldos y avanza los pedidos cubiertos (`COMPRA_PEDIDO_HISTORIAL` incluido); `marcarRecepcionParcial` sólo avanza desde `FORMALIZADO` (nunca retrocede) y `marcarRecepcionado` es idempotente con observación/actor opcionales.
- feat(compras/pedidos): Reglas de negocio de la recepción en el dominio/aplicación: el **resultado general** se deriva del peor resultado por ítem (`CompraRecepcionResultado.masGrave`), una cantidad `NO_CONFORME` **no cubre** el saldo contratado (`cubreSaldo()`), la cantidad recibida no puede superar el saldo del ítem y se exige al menos una cantidad mayor a cero; la **intervención de Patrimonio** (`INTERVENIDO`/`NO_CORRESPONDE`/`PENDIENTE`) es sólo registro (sin bloqueo ni alta patrimonial).
- docs: `docs/sql/V413__compras_recepcion.sql` (idempotente) con el DDL de `compra_recepcion_secuencia`, `compra_recepcion` y `compra_recepcion_item`, más el seed del permiso `compras.recepcionar`.
- docs: `docs/hexagonal-compraRecepcion.mmd` y actualización de `docs/hexagonal-compraPedido.mmd` (estados `RECEPCION_PARCIAL`/`RECEPCIONADO`).

> Basado en `git diff HEAD` (57 archivos: 5 modificados + 52 nuevos, +3146 líneas) del slice `compraRecepcion` y de los casos de uso de recepción de `compraPedido`, y el código real del slice nuevo (`CompraRecepcionController`/`CompraRecepcionService`/`CompraRecepcion`/`CompraRecepcionItem`/`CompraRecepcionResultado`/`CompraRecepcionPatrimonio`/`CompraRecepcionCriteria`/`CompraRecepcionPendiente`/`CompraRecepcionPendienteItem`/`CalculadoraSaldosRecepcion`, puertos de entrada `Create`/`GetById`/`List` y de salida `CompraRecepcionRepository`/`CompraRecepcionSecuenciaPort`/`CompraRecepcionPedidoPort`, adaptadores `JpaCompraRecepcionRepositoryAdapter`/`CompraRecepcionSecuenciaJdbcAdapter`/`CompraRecepcionPedidoJdbcAdapter`), los cambios de `compraPedido` (`CompraPedido.marcarRecepcionParcial`/`marcarRecepcionado`, `CompraPedidoEstado.RECEPCION_PARCIAL`/`RECEPCIONADO`, `MarcarRecepcionParcialCompraPedidoUseCase`/`MarcarRecepcionadoCompraPedidoUseCase` y sus impls, `CompraPedidoService.marcarRecepcionParcial`/`marcarRecepcionado`) y el script `docs/sql/V413__compras_recepcion.sql`. La composición cross-slice se hace en la capa de aplicación (`CompraRecepcionService` compone `CompraFormalizacionService` + `CompraPedidoService`) conforme al patrón del subdominio `pedidos`. Todo es **aditivo** (slice, endpoints, estados, tablas y clave de permiso nuevos; ningún contrato REST, URL ni campo existente modificado: los enums `CompraPedidoEstado` se persisten como texto, así que los valores nuevos no rompen los datos existentes): incremento **minor** de SemVer (`9.2.0` → `9.3.0`, `pom.xml`). Sin dependencias nuevas. Cambios de esquema (`ddl-auto: none`, esquema externo): tablas `compra_recepcion_secuencia`, `compra_recepcion` y `compra_recepcion_item` (`V413`). Verificación: `mvn -B verify` **verde** (873 tests, gates JaCoCo) y **prueba en vivo** contra la base de desarrollo (entrega parcial → `RECEPCION_PARCIAL`, exceso rechazado con `400`, entrega complementaria → `RECEPCIONADO`, cierre manual `204` y fachada `200`/`403`/`401` según permiso e identidad). Fecha de release tomada del día en curso del entorno de trabajo (2026-10-14).

## [9.2.1] - 2026-10-13

### Changed

- refactor(compras/articulo, ubicacionArticulo): el acceso a datos de los dos slices queda en JPA estándar, sin SQL nativo ni `@Query`, y sin cambios de API (mismas rutas, campos, códigos y cuerpos de error).
  - Lecturas con bloqueo: `@Lock(PESSIMISTIC_WRITE)` en métodos derivados (`JpaArticuloRepository.findWithLockByArticuloId`, `JpaUbicacionArticuloRepository.findWithLockByUbicacionArticuloId` y `findWithLockByArticuloIdOrderByUbicacionArticuloId`, este último con proyección de escalares). Se mantienen el orden artículo → vínculos, la lectura actual de los vínculos por `articulo_id` en la baja y la revalidación del par bajo bloqueo en la asignación.
  - Nuevo dialecto `um.tesoreria.core.configuration.MySQL57Dialect` (subclase de `MySQLDialect`, configurado en `bootstrap.yml` y `application-it.yml`): con MySQL 5.7, `PESSIMISTIC_WRITE` de Hibernate 7 generaba `FOR UPDATE OF <alias>`, que esa versión rechaza; el dialecto genera `FOR UPDATE`. Marcado como específico de MySQL.
  - Baja de vínculos con `deleteAllByIdInBatch` sobre las filas ya bloqueadas; id del vínculo con proyección derivada (`findIdByUbicacionIdAndArticuloId`, solo la columna id).
  - Referencias del artículo con `countByArticuloId` sobre entidades de solo lectura del slice (`EntregaDetalleReferenciaEntity`, `FacturaDetalleReferenciaEntity`).
  - `ArticuloRestricciones` y `UbicacionArticuloRestricciones` traducen por la excepción de Spring que corresponde al error del motor (`DuplicateKeyException`, `DataIntegrityViolationException`, `CannotAcquireLockException`, interbloqueo) más el tipo y nombre de restricción que extrae Hibernate, en lugar de los códigos de error de MySQL. El texto que la columna latin1 no admite (error 1366) no tiene equivalente portable: queda aislado y marcado como específico de MySQL.

> Basado en `git diff origin/develop` (21 archivos de código y pruebas, 5 de ellos nuevos, +466/−220, más documentación) y el código real de `JpaArticuloRepositoryAdapter`, `JpaReferenciasArticuloAdapter`, `JpaUbicacionArticuloRepositoryAdapter`, `ArticuloRestricciones`, `UbicacionArticuloRestricciones`, `JpaArticuloRepository`, `JpaUbicacionArticuloRepository`, las entidades nuevas de referencia y `MySQL57Dialect`. Refactor interno sin cambios de contrato REST, URL ni campos: incremento **patch** (`9.2.0` → `9.2.1`, `pom.xml`). Sin dependencias nuevas ni cambios de esquema. Verificación: `mvn test` (807 pruebas) y, a mano contra la base de desarrollo, `mvn -Pit verify` con IT y E2E (49 pruebas, incluida `GastosConcurrenciaDevE2E` con sus 10 casos sin cambios de expectativa); las pruebas que comparaban texto de SQL se adaptaron al SQL que genera Hibernate. Estado de `articulos`, `ubicacion_articulo` y `gestion_escritura_historial` (CHECKSUM, filas, AUTO_INCREMENT) igual antes y después. Fecha de release tomada del día en curso del entorno de trabajo (2026-10-13).

## [9.2.0] - 2026-10-12

### Added

- feat(compras/pedidos): **Formalización (etapa 8) — Orden de Compra**. Nuevo slice `compraFormalizacion` (subdominio `compras/pedidos`) que emite la OC desde una adjudicación (etapa 7): snapshotea proveedor, moneda, monto y condiciones (pago/entrega/garantía) de la oferta adjudicada —editables al formalizar— y su **detalle de ítems** (`compra_formalizacion_item`: cantidad y trazabilidad desde el proceso/ítem del pedido, precio/marca de la oferta). Numeración propia `OC-AAAA-NNNNNN` (mecanismo `LAST_INSERT_ID`, §5/§14) y `numeroExterno` opcional. Endpoints en `/api/tesoreria/core/compraFormalizacion`: `GET`, `POST /search`, `GET /{id}`, `GET /pendientes` (adjudicaciones sin OC) y `GET /por-cotizacion/{compraCotizacionId}`; el alta `POST` formaliza (una sola OC por adjudicación, `UNIQUE compra_adjudicacion_id`). Al formalizar, el proceso de cotización pasa a `FORMALIZADA` y los pedidos cubiertos a `FORMALIZADO` (gate de la recepción), con registros en el historial del pedido.
- feat(compras/pedidos): estados nuevos `CompraCotizacionEstado.FORMALIZADA` y `CompraPedidoEstado.FORMALIZADO`, con sus transiciones de dominio (`CompraCotizacion.formalizar`, `CompraPedido.marcarFormalizado`) y casos de uso (`FormalizarCompraCotizacionUseCase`, `MarcarFormalizadoCompraPedidoUseCase`); `marcarFormalizado` es idempotente en el servicio del pedido.
- docs: `docs/sql/V412__compras_formalizacion.sql` (idempotente) con el DDL de `compra_formalizacion`, `compra_formalizacion_item` y `compra_formalizacion_secuencia`, más el seed del permiso `compras.formalizar`.
- docs: `docs/hexagonal-compraFormalizacion.mmd` y actualización de `docs/hexagonal-compraCotizacion.mmd` (estado `FORMALIZADA`) y `docs/hexagonal-compraPedido.mmd` (estado `FORMALIZADO`).

> Basado en `git diff HEAD` (57 archivos, +2484/−5) y el código real del slice nuevo `compraFormalizacion` (`CompraFormalizacionController`/`CompraFormalizacionService`/`CompraFormalizacion`/`CompraFormalizacionCriteria`/`CompraFormalizacionItem`/`CompraFormalizacionPendiente`, puertos de entrada `Create`/`GetById`/`List` y de salida `CompraFormalizacionRepository`/`CompraFormalizacionSecuenciaPort`, adaptadores `JpaCompraFormalizacionRepositoryAdapter` y `CompraFormalizacionSecuenciaJdbcAdapter` con `LAST_INSERT_ID`), los cambios de `compraCotizacion` (`CompraCotizacion.formalizar`, `CompraCotizacionEstado.FORMALIZADA`, `FormalizarCompraCotizacionUseCase`, `CompraCotizacionService.formalizar`) y de `compraPedido` (`CompraPedido.marcarFormalizado`, `CompraPedidoEstado.FORMALIZADO`, `MarcarFormalizadoCompraPedidoUseCase`, `CompraPedidoService.marcarFormalizado`) y el script `docs/sql/V412__compras_formalizacion.sql`. La composición cross-slice se hace en la capa de aplicación (`CompraFormalizacionService` compone `CompraCotizacionService` + `CompraPedidoItemService`) conforme al patrón del subdominio `pedidos`. Todo es **aditivo** (slice, endpoints, estados, tablas y clave de permiso nuevos; ningún contrato REST, URL ni campo existente modificado: los enums `CompraCotizacionEstado`/`CompraPedidoEstado` se persisten como texto, así que los valores nuevos no rompen los datos existentes): incremento **minor** de SemVer (`9.1.0` → `9.2.0`, `pom.xml`). Sin dependencias nuevas. Cambios de esquema (`ddl-auto: none`, esquema externo): tablas `compra_formalizacion_secuencia`, `compra_formalizacion` y `compra_formalizacion_item` (`V412`). Verificación **sin compilación por indicación del usuario** (no se ejecutó `mvn`). Fecha de release tomada del día en curso del entorno de trabajo (2026-10-12).

## [9.1.0] - 2026-10-11

### Added

- feat(compras/pedidos): **Configuración de tramos de cotizaciones mínimas por monto**. Nuevo slice `compraCotizacionTramo` (subdominio `compras/pedidos`) con CRUD de tramos en `/api/tesoreria/core/compraCotizacionTramo` (`GET`, `GET /{id}`, `POST`, `PUT /{id}`, `DELETE /{id}`). Cada tramo fija un `topeMultiplico` (múltiplo de la referencia del ejercicio `compra_referencia`; nulo = tramo sin tope) y una `cantidadMinima`. Validación de negocio en alta/edición: cantidad entre 1 y 10, topes únicos y a lo sumo un tramo sin tope. La **resolución del mínimo para un monto** y la gestión de cotizaciones son etapas posteriores.
- feat(compras/pedidos): la cabecera del pedido incorpora `cantidadCotizacionesMinima` (`compra_pedido.cantidad_cotizaciones_minima`), mapeada en el dominio, la entidad y el DTO de respuesta como snapshot para la etapa de aplicación. No se completa todavía.
- docs: `docs/sql/V409__compras_cotizacion_tramos.sql` con el DDL de `compra_cotizacion_tramo`, la semilla de los tres tramos del prototipo (`≤2R→1`, `≤6R→2`, `>6R→3`, idempotente), la clave `compras.cotizaciones.configurar` y la columna `compra_pedido.cantidad_cotizaciones_minima` (idempotente).
- feat(compras/pedidos): **Aplicación del mínimo de cotizaciones** (etapa 6, fase A — `PLANIFICACION_COMPRAS.md` §14). El slice `compraCotizacionTramo` resuelve el mínimo combinando los tramos configurados con la referencia del ejercicio (`ResolverMinimoCotizaciones`), expuesto en `GET /api/tesoreria/core/compraCotizacionTramo/minimo?ejercicioId=&monto=` (`409 COTIZACIONES_NO_CONFIGURADAS` si no se puede resolver). Al estimar (`POST /compraPedido/{id}/estimar`) el pedido persiste el snapshot `cantidadCotizacionesMinima`; nuevo `GET /api/tesoreria/core/compraPedido/{id}/cotizaciones-minimas` (snapshot o cálculo vigente). La resolución al estimar es **best-effort**: si la configuración falta, el pedido igual se estima (el gate estricto se aplicará al armar el proceso de cotización).
- docs: `docs/sql/V410__compras_cotizaciones.sql` (etapa 6): tablas `compra_cotizacion_secuencia`, `compra_cotizacion`, `compra_cotizacion_item`, `compra_cotizacion_proveedor` y `compra_cotizacion_proveedor_item` (proceso de cotización, documento por proveedor y detalle de respuesta) y claves `compras.cotizaciones.gestionar` / `compras.cotizaciones.excepcion` (idempotente). La emisión del proceso y la carga de respuestas son la fase siguiente.
- feat(compras/pedidos): **Proceso de cotización** (etapa 6, fase B). Nuevo slice `compraCotizacion` con la cabecera del proceso (`compra_cotizacion`), los ítems combinados de varios pedidos (`compra_cotizacion_item`, con vínculo al ítem de origen para trazabilidad) y el documento por proveedor (`compra_cotizacion_proveedor`), en `/api/tesoreria/core/compraCotizacion`: `GET /` y `POST /search`, `GET /{id}`, `POST /`, `PUT /{id}`, `POST /{id}/enviar` (reserva `SC-AAAA-NNNNNN`, valida el mínimo o la excepción con motivo), `POST /{id}/anular` y `GET /pendientes` (ítems de pedidos `AUTORIZADO_PRESUPUESTO` que no integran un proceso vigente). El monto estimado del proceso y su mínimo de cotizaciones se calculan con la **suma** de los montos estimados de los pedidos combinados (D-COTZ-3). Nuevo estado del pedido **`EN_COTIZACION`** (se alcanza cuando todos sus ítems integran un proceso enviado). La carga de respuestas, la comparación y la recomendación son la fase 6C.
- feat(compras/pedidos): **Recepción, comparación y recomendación** (etapa 6, fase C). El proceso incorpora la respuesta por proveedor (`compra_cotizacion_proveedor_item`: precio por ítem del proceso) con `POST /compraCotizacion/{id}/proveedores/{cpId}/respuesta` y `.../no-cotiza`, la matriz de comparación `GET /{id}/comparacion`, la recomendación `POST /{id}/recomendar` (exige el mínimo de respuestas o la excepción; pasa el proceso a `RECOMENDADA`) y `POST /{id}/cerrar`. Al recomendar, los pedidos cubiertos pasan a **`PENDIENTE_ADJUDICACION`** (D-COTZ-10).
- feat(compras/pedidos): **Bandeja transversal "Cotizaciones pedidas"** (etapa 7, pieza A — `PLANIFICACION_COMPRAS.md` §15). Nuevo `GET /api/tesoreria/core/compraCotizacion/proveedores-pendientes?ejercicioId=`: aplana los documentos de proveedor en estado `ENVIADA` de todos los procesos (nº de proceso, proveedor, email, fecha de envío y los ítems del proceso) para cargar sus respuestas sin entrar proceso por proceso. Aditivo y sin DDL: reutiliza el listado por ejercicio (`findByCriteria`) y los ítems existentes; no cambia contratos previos.
- feat(compras/pedidos): **Adjudicación por monto** (etapa 7, pieza B). Nuevo `POST /compraCotizacion/{id}/adjudicar` (decisión `ADJUDICADA`/`DEVUELTA_A_COMPRAS`/`NO_ADJUDICADA` con oferta elegida, monto, autoridad y fundamento) y `GET /{id}/adjudicacion`; persiste el acto en la tabla nueva `compra_adjudicacion` (registro histórico con `limite_aplicado` como snapshot). Estados nuevos del proceso (`ADJUDICADA`, `DEVUELTA_A_COMPRAS`, `NO_ADJUDICADA`) y del pedido (`ADJUDICADO`): al adjudicar, los pedidos cubiertos avanzan a `ADJUDICADO`. Reutiliza el esquema de monto de §11 (`compra_referencia`/`compra_autoridad_*`); el límite lo valida la fachada (fail-closed). DDL en `docs/sql/V411__compras_adjudicacion.sql` (tabla + ensanche de `compra_cotizacion.estado` + seed de `compras.adjudicacion.autorizar`).

> Basado en `git diff HEAD` (137 archivos, +5937/−19) y el código real de los slices `compraCotizacion` (`CompraCotizacionController`/`CompraCotizacionService`/`CompraCotizacion`/`CompraCotizacionEstado`/`CompraAdjudicacion`), `compraCotizacionTramo` (`CompraCotizacionTramoController`/`CompraCotizacionTramoService`/`ResolutorMinimoCotizaciones`/`CompraCotizacionTramoValidator`), los cambios de `compraPedido` (`CompraPedidoController`/`CompraPedidoService`/`CompraPedido`/`CompraPedidoEstado`/`CompraPedidoResponse`) y los scripts `docs/sql/V409`/`V410`/`V411`. Todo es **aditivo** (slices, endpoints, estados, tablas, columnas y claves de permiso nuevos; ningún contrato REST, URL ni campo obligatorio existente modificado: `CompraPedidoResponse` sólo **suma** `cantidadCotizacionesMinima` y el enum `CompraPedidoEstado` se persiste como texto, así que los estados nuevos no rompen los datos existentes): incremento **minor** de SemVer (`9.0.0` → `9.1.0`, `pom.xml`). Sin dependencias nuevas. Cambios de esquema (`ddl-auto: none`, esquema externo): tablas `compra_cotizacion_tramo` (`V409`), `compra_cotizacion_secuencia`/`compra_cotizacion`/`compra_cotizacion_item`/`compra_cotizacion_proveedor`/`compra_cotizacion_proveedor_item` (`V410`) y `compra_adjudicacion` (`V411`), columna `compra_pedido.cantidad_cotizaciones_minima` (`V409`) y ensanche de `compra_cotizacion.estado` a `varchar(100)` (`V411`). Verificación **sin compilación por indicación del usuario** (no se ejecutó `mvn`). Fecha de release tomada del día en curso del entorno de trabajo (2026-10-11).

## [9.0.0] - 2026-10-10

### Added

- feat(usuarios/usuario): Administración de usuarios para el módulo administrador del frontend. Endpoints nuevos: `GET /usuario/searchTodos` y `GET /usuario/searchTodos/{texto}` (padrón que incluye inactivos), `GET /usuario/usuario/id/{userId}`, `PUT /usuario/usuario/{userId}/configuracion` (datos y flags sin tocar login ni clave), `PUT /usuario/usuario/{userId}/activo/{valor}` (habilitar/deshabilitar) y `PUT /usuario/usuario/{userId}/password` (reset de clave de administración). Nuevos puertos/casos de uso `FindTodosUsuariosBySearchUseCase`, `UpdateUsuarioConfiguracionUseCase`, `UpdateUsuarioEstadoUseCase` y `ResetUsuarioPasswordUseCase`; método `findAllBySearch` en `UsuarioRepository`; DTOs `UsuarioConfiguracionRequest` y `UsuarioPasswordRequest`; `UsuarioRequest` acepta `administrador`/`usuarioExterno` opcionales. Aditivo; el flujo de cambio de clave forzado agrega la columna `debe_cambiar_clave` (DDL `docs/sql/V408__usuario_debe_cambiar_clave.sql`), que el reset de administración marca en 1, que devuelven `UsuarioResponse`/`LoginResponse` y que `change-password` limpia al cambiarla el propio usuario; no se toca el PUT legacy.

- docs: Script `docs/sql/V406__compras_gastos_proveedores.sql` que siembra en el catálogo `permiso` las diez claves de las opciones "Gastos" y "Proveedores" del módulo de compras (`compras.gastos`; `compras.gastos.crear|editar|eliminar|imputar`; `compras.proveedores`; `compras.proveedores.crear|editar|eliminar|descargar`), idempotente con `ON DUPLICATE KEY UPDATE`. Las consume el frontend (`tesoreria-frontend`, app compras) en el menú (`ShellMenuItem.permiso`), la ruta (`permisoGuard`) y los botones (`*uiPermiso`). No hay cambios en `pom.xml` ni de contrato REST; la asignación a roles/usuarios es administración de datos y no se versiona.

- feat(compras/pedidos): Autorización previa por monto (etapa de autorización del proceso de pedido de presupuesto). Nuevos slices en el subdominio `compras/pedidos`:
  - `compraReferencia`: valor de referencia por ejercicio (`GET`/`PUT /api/tesoreria/core/compraReferencia/{ejercicioId}`).
  - `compraAutoridadPerfil`: perfiles de autoridad con `multiplico` (nulo = ilimitado) (`/api/tesoreria/core/compraAutoridadPerfil`).
  - `compraAutoridadUsuario`: asignación usuario ↔ perfil y **resolución del límite efectivo** `MAX(multiplico) × referencia` para un ejercicio (`/api/tesoreria/core/compraAutoridadUsuario`; `GET /limite/{usuarioId}/{ejercicioId}`).
- feat(compras/pedidos): Estados nuevos del circuito de presupuesto (`EN_REVISION_COMPRAS`, `PENDIENTE_AUTORIZACION_PRESUPUESTO`, `AUTORIZADO_PRESUPUESTO`) y transiciones en `compraPedido`: `aprobar` deja el pedido en `EN_REVISION_COMPRAS` (antes `ENVIADO`, conservado como deprecado para leer datos previos sin migrar); nuevas operaciones `POST /{id}/estimar`, `POST /{id}/autorizarPresupuesto` y `POST /{id}/rechazarPresupuesto`. El límite por monto **no** se valida en `core`: lo resuelve la fachada `tesoreria-compras` (fail-closed) contra el perfil de autoridad.
- docs: `docs/sql/V407__compras_presupuesto.sql` con el DDL de las tres tablas, el seed de las claves `compras.estimar` y `compras.presupuesto.autorizar`, la migración `ENVIADO → EN_REVISION_COMPRAS` y el ensanche de las columnas `estado`.
- docs: Nuevos diagramas `docs/hexagonal-compraReferencia.mmd`, `docs/hexagonal-compraAutoridadPerfil.mmd` y `docs/hexagonal-compraAutoridadUsuario.mmd` (registrados en `docs/script.js`, `docs/index.html` y `docs/README.md`); `hexagonal-compraPedido.mmd` actualizado a v9.0.0 (estados `EN_REVISION_COMPRAS`/`PENDIENTE_AUTORIZACION_PRESUPUESTO`/`AUTORIZADO_PRESUPUESTO`, `ENVIADO` deprecado y las operaciones `estimar`/`autorizarPresupuesto`/`rechazarPresupuesto`) y `hexagonal-usuario.mmd` actualizado a v9.0.0.

### Changed

- breaking(compras): Se eliminan los `@RequestParam` de los endpoints del proceso de compras: lo requerido pasa a `@PathVariable` y lo opcional/paginación a cuerpo de `POST` (criterio del repo), en coordinación con `tesoreria-compras` (feign) y `tesoreria-frontend`.
  - `articulo`: `GET /articulo/tipo/{tipo}/page?page&size` → `POST /articulo/tipo/{tipo}/page` con cuerpo `PageRequest{page,size}`.
  - `proveedor`: `GET /proveedor/page?page&size` → `POST /proveedor/page` con cuerpo `PageRequest`.
  - `compraPedido`: `GET /compraPedido?<filtros>` → `GET /compraPedido` sin parámetros (los filtros ya viven en `POST /compraPedido/search`); `POST /compraPedido/{id}/enviar?usuarioId=` → `POST /compraPedido/{id}/enviar` con cuerpo opcional `EnviarCompraPedidoRequest{usuarioId}`.
  - Nuevos `um.tesoreria.core.model.PageRequest` y `...compraPedido.infrastructure.web.dto.EnviarCompraPedidoRequest`. Sin cambios de esquema.

### Fixed

- fix(compras/pedidos): El estado `PENDIENTE_AUTORIZACION_PRESUPUESTO` (34 caracteres) excedía `varchar(30)` de `compra_pedido.estado` y `compra_pedido_historial.estado`, y `estimar`/`autorizarPresupuesto` fallaban con `Data truncation` (500). Se ensanchan ambas columnas a `varchar(100)` (`ALTER TABLE` en `V407`) y el `length` de las entidades `CompraPedidoEntity` y `CompraPedidoHistorialEntity`.

> Basado en `git diff --cached` (133 archivos, +4247/−35) y el código real de `ArticuloController`, `ProveedorController`, `CompraPedidoController`/`CompraPedidoService`/`CompraPedido`/`CompraPedidoEstado`, los slices nuevos `compraReferencia`/`compraAutoridadPerfil`/`compraAutoridadUsuario` (`CompraAutoridadUsuarioService` compone `CompraAutoridadPerfilService` + `CompraReferenciaService`, adaptador `JdbcCompraAutoridadUsuarioAdapter`), los cambios de `debeCambiarClave` en `auth`/`usuarios.usuario` y los scripts `docs/sql/V406`/`V407`/`V408`. Los cambios de método/URL/parámetros (`GET → POST` en `articulo`/`proveedor`, `GET /compraPedido` sin filtros y `enviar` por cuerpo) y el nuevo estado devuelto por `aprobar` (`EN_REVISION_COMPRAS` en lugar de `ENVIADO`) son **incompatibles con la API pública**: incremento **major** de SemVer (`8.0.0` → `9.0.0`, `pom.xml`), criterio del repo (`5.0.0`/`6.0.0`/`7.0.0`/`8.0.0`). Sin dependencias nuevas. Cambios de esquema (`ddl-auto: none`, esquema externo): tablas `compra_referencia`, `compra_autoridad_perfil`, `compra_autoridad_usuario` (`V407`), columna `usuario.debe_cambiar_clave` (`V408`) y ensanche de `compra_pedido.estado`/`compra_pedido_historial.estado` a `varchar(100)` (`V407`). Verificación **sin compilación por indicación del usuario** (no se ejecutó `mvn`). Fecha de release tomada del día en curso del entorno de trabajo (2026-10-10).

## [8.0.0] - 2026-10-08
### Changed
- breaking(compras/articulo): `POST /articulo/` nunca sobrescribe: un id existente responde `409 ARTICULO_ID_DUPLICADO` y la fila queda intacta (antes `save` hacía merge, pisaba el artículo y respondía `201`). El alta usa `persist` + `flush` y traduce el error de MySQL.
- breaking(compras/articulo): Validación en Java (`ArticuloReglas`) con `400 CAMPO_INVALIDO` y `campo`: `articuloId` obligatorio en el alta (1 a 2147483647), `tipo` obligatorio en el alta y dentro de `bien`/`gasto`, `directo`/`habilitado`/`inventariable` en {0,1}, largos de `nombre` (150), `descripcion` (64) y `unidad` (16), `precio` hasta 14 dígitos enteros, `numeroCuenta` entero de hasta 11 dígitos y **existente en el plan de cuentas**. Los decimales de `precio` de más se redondean a 2 (HALF_UP, como hacía MySQL). El nombre vacío y `numeroCuenta` nulo se aceptan.
- breaking(compras/articulo): `PUT /articulo/{id}` edita por fusión sobre la fila existente: un campo nulo o ausente significa "sin cambios" (antes reconstruía el artículo con los valores por defecto del builder y reseteaba `habilitado`, `tipo`, `nombre` y `numeroCuenta`). El id del cuerpo se ignora, `created`/`updated` no se pisan y `numeroCuenta` no se puede vaciar por PUT. La fila se lee con `SELECT ... FOR UPDATE` antes de aplicar los cambios.
- breaking(compras/articulo): Baja segura en `DELETE /articulo/{id}`: bloquea el artículo, cuenta sus usos en `entrega_detalle` y `movprov_detallefactura` (esta sin FK) y, si hay, responde `409 ARTICULO_REFERENCIADO` con `referencias: [{tabla, cantidad}]` sin borrar nada. Si está libre, borra sus vínculos de `ubicacion_articulo` y después el artículo en la misma transacción (`204`). Antes un artículo con entregas o vínculos daba `500` por la FK y uno usado solo en facturas se borraba dejando líneas huérfanas.
- breaking(ubicacionArticulo): `POST /ubicacionArticulo/` valida `ubicacionId`, `articuloId` y `numeroCuenta` (formato y existencia, en ese orden) con `400 CAMPO_INVALIDO` sin escribir; antes una referencia inexistente daba `500`. La asignación es idempotente por par en una transacción propia: si el vínculo existe se bloquea, se comprueba que siga siendo del par pedido (si otro lo reasignó, se reintenta sin tocarlo) y se le reemplaza la cuenta, si no se inserta; ante una inserción concurrente del mismo par o un interbloqueo se reintenta una vez. La respuesta trae ubicación, artículo y cuenta vigentes (antes podían venir nulas o desactualizadas).
- breaking(compras/articulo, ubicacionArticulo): Todos los errores de ambos controladores responden `application/problem+json` con `detail` en español, `codigo` y, si aplica, `campo`: `400 CUERPO_INVALIDO` (JSON mal formado o valor fuera del tipo), `400 PARAMETRO_INVALIDO`, `404 ARTICULO_NO_ENCONTRADO`/`UBICACION_ARTICULO_NO_ENCONTRADO` (antes cuerpo vacío), `409 CONFLICTO` (otra operación tiene la fila; espera de bloqueo vencida sin reintento), `415 TIPO_DE_CONTENIDO_NO_SOPORTADO` y `500 ERROR_INTERNO` sin SQL ni nombres de restricción (el detalle va al log). Los errores de MySQL 1062/1451/1452/1205/1213 se traducen por nombre de restricción (`ArticuloRestricciones`, `UbicacionArticuloRestricciones`), y el 1366 (texto que la columna latin1 no admite, por ejemplo un emoji) sale como `400 CAMPO_INVALIDO` con el campo en lugar de `500`.
### Added
- feat(compras/articulo, ubicacionArticulo): Historial #404 en la misma transacción: alta, edición (si algo cambió) y baja de `articulo` (clave `"{id}"`) y de `ubicacion_articulo` (clave `"{ubicacionId}:{articuloId}"`), incluida una baja por cada vínculo borrado con su artículo. Los valores guardan solo los campos de la fila (`ArticuloEstado`, `UbicacionArticuloEstado`); el "antes" sale de la lectura con bloqueo. Una edición o asignación que no cambia nada no escribe la fila y no se registra.
- feat(dependencias/ubicacion): Puerto público `GetUbicacionByIdUseCase` (con `UbicacionRepository.findById`).
- feat(ubicacionArticulo): Puerto público `DeleteUbicacionArticulosByArticuloUseCase` (`MANDATORY`): después de que la baja bloqueó el artículo, lee sus vínculos con una lectura con bloqueo por `articulo_id` (ve lo que otro confirmó mientras la baja esperaba y no toma un vínculo que otro pasó a otro artículo) y los borra.
- feat(compras/articulo): Puerto de salida `ReferenciasArticuloRepository` (`JpaReferenciasArticuloAdapter`) con los conteos explícitos de referencias.
- docs: `@Operation`/`@ApiResponse` en los endpoints de escritura y `@Schema` en `ArticuloRequest`/`UbicacionArticuloRequest`; guía `docs/gestion-articulo-ubicacion.md` con ejemplos ejecutados contra desarrollo; diagramas `hexagonal-articulo.mmd`, `hexagonal-ubicacionArticulo.mmd` y `hexagonal-ubicacion.mmd` reescritos para 8.0.0.
- test: Unitarias de casos de uso y `@WebMvcTest` de ambos controladores; `ArticuloDevDbIT` y `UbicacionArticuloDevDbIT` contra la base de desarrollo con tablas `TEMPORARY` (nombres de restricción leídos de `information_schema`, referencias reales, rollback conjunto con el historial real y con uno que falla); E2E a pedido `GastosDevE2E` (HTTP) y `GastosConcurrenciaDevE2E` (dos conexiones reales: ediciones concurrentes, inserción concurrente del par, espera vencida e interbloqueo real), aisladas con ids reservados y restauración verificada por CHECKSUM (`DevDbReservas`).

### Fixed
- fix(ubicacionArticulo): La asignación revalida ubicación y artículo en la fila bloqueada antes de modificar la cuenta. Si otro escritor reasignó el vínculo durante la espera, se reintenta en otra transacción sin modificar el par ajeno ni registrar historial para él.

> Basado en el diff de `JpaUbicacionArticuloRepositoryAdapter.save`: comprobación de ambos identificadores antes de copiar el estado anterior o cambiar la cuenta. La regresión se reprodujo con una fila simulada (tres casos de reasignación); la nueva E2E de reasignación durante la asignación queda pendiente de ejecutar contra MySQL de desarrollo.

#### Migración para consumidores (web Angular y VB6)

| Operación | Antes (7.0.0) | Ahora (8.0.0) | Qué hacer |
|---|---|---|---|
| `POST /articulo/` con id existente | `201`, pisaba el artículo | `409 ARTICULO_ID_DUPLICADO` | Pedir otro id con `GET /articulo/new`; ante un reintento incierto, leer `GET /articulo/{id}` |
| `POST`/`PUT` con datos inválidos o cuenta inexistente | `2xx` o `500` | `400 CAMPO_INVALIDO` con `campo` | Mostrar `detail` junto al campo |
| `PUT /articulo/{id}` con campos ausentes | Los reseteaba a valores por defecto | Los deja como estaban | Mandar solo lo que cambia; `0` explícito se aplica |
| `PUT /articulo/{id}` con `numeroCuenta: null` | Le quitaba la cuenta al artículo | Sin cambios (`200`): la cuenta queda | Hoy no hay forma de quitarle la cuenta a un artículo por la API; si un formulario lo ofrece, avisar |
| Dos escrituras a la vez sobre el mismo artículo o vínculo | `500` o gana la última sin aviso | La segunda espera; si espera demasiado, `409 CONFLICTO` | Releer y reintentar en unos segundos |
| `DELETE` de artículo usado en entregas o facturas | `500` o `204` dejando facturas huérfanas | `409 ARTICULO_REFERENCIADO` con `referencias` | No ofrecer la baja o usar `habilitado = 0` (el servicio no filtra por ese campo) |
| `DELETE` de artículo libre con vínculos | `500` (FK) | `204`, borra los vínculos | Nada |
| `POST /ubicacionArticulo/` con ubicación, artículo o cuenta inexistentes | `500` | `400 CAMPO_INVALIDO` con `campo` | Mostrar `detail` |
| 404 de artículo o vínculo | Cuerpo vacío | `ProblemDetail` con `codigo` | Leer `codigo` en lugar del cuerpo vacío |
| Cuerpo sin `application/json` | Error de Spring | `415` con `codigo` | Enviar `Content-Type: application/json` |
| `precio` con más de 2 decimales | MySQL redondeaba | Se redondea en Java igual (HALF_UP) | Nada; más de 14 enteros ahora es `400` |

Orden de despliegue: la tabla `gestion_escritura_historial` (script `docs/sql/V404__gestion_escritura_historial.sql`) tiene que existir **antes** de desplegar 8.0.0 en un ambiente: sin ella toda escritura de artículo o vínculo falla y se revierte. Hoy existe en desarrollo y no en producción. Matriz de compatibilidad web/VB6 por versión: a completar con el equipo.

Decisiones provisorias, hasta revisar `frmGasto` de VB6: se acepta el nombre vacío, la baja borra los vínculos del artículo en lugar de bloquearse por ellos, el chequeo de referencias aplica a cualquier tipo y no hay endpoint único artículo + asignación. Límite conocido: una línea de factura que otro escritor carga durante la baja no espera al bloqueo (sin FK) y puede quedar huérfana. Gana la última escritura en ediciones concurrentes (sin control de versión). Mientras dura una baja, la lectura con bloqueo de sus vínculos toma un bloqueo de brecha en el índice `articulo_id`: la asignación de un artículo con id vecino espera esos milisegundos, y un escritor externo con varias escrituras en una transacción puede recibir un interbloqueo.

> Basado en `git diff origin/develop...HEAD` (commits de #405 sobre `develop` 7.0.0; 39 archivos de `src/main`, 19 de `src/test`) y en el código real de `ArticuloController`, `UbicacionArticuloController`, los casos de uso de ambos slices, `ArticuloReglas`, `JpaArticuloRepositoryAdapter`, `JpaUbicacionArticuloRepositoryAdapter`, `JpaReferenciasArticuloAdapter` y los traductores de restricciones. Verificado contra la base de desarrollo (MySQL 5.7.43, `REPEATABLE-READ`) el 2026-10-08: 488 pruebas unitarias (con las de develop 7.0.0), 34 IT (entre ellas `ArticuloDevDbIT` 16 y `UbicacionArticuloDevDbIT` 7) y las E2E `GastosDevE2E` (5) y `GastosConcurrenciaDevE2E` (10) en verde, con la base idéntica (CHECKSUM, conteos y AUTO_INCREMENT) después de cada corrida. Cambia el comportamiento de rutas públicas existentes (códigos de estado y cuerpos de error): incremento major de SemVer (`7.0.0` → `8.0.0`, `pom.xml`). Sin dependencias nuevas ni cambios de esquema (lecturas nuevas sobre `entrega_detalle`, `movprov_detallefactura`, `ubicacion` y `plancta`, ya existentes).

## [7.0.0] - 2026-10-08
### Added
- feat(compras/pedidos/compraPedido): Nuevo endpoint `POST /api/tesoreria/core/compraPedido/search` con los filtros en el cuerpo (`CompraPedidoCriteriaRequest`: `estado`, `solicitanteId`, `dependenciaId`, `dependenciaIds`, `ejercicioId`, `fechaDesde`, `fechaHasta`), pensado para la bandeja del autorizante; el `GET /` (filtros por query) suma el parámetro opcional `dependenciaIds` (`List<Integer>`) además de `dependenciaId`. `CompraPedidoCriteria` gana el campo `dependenciaIds` y `JpaCompraPedidoRepositoryAdapter` lo traduce a `dependenciaId IN (...)` cuando viene no vacío.
- feat(compras/pedidos/compraPedido): Nuevo endpoint `POST /api/tesoreria/core/compraPedido/{compraPedidoId}/descartar` (cuerpo `DescartarCompraPedidoRequest { usuarioId, motivo }`) que deja el pedido como no presentado. `CompraPedido` gana `descartado(String motivo)` + `esDescartable()` (solo desde `BORRADOR` o `RECHAZADO`), respaldado por el nuevo puerto `DescartarCompraPedidoUseCase`/`DescartarCompraPedidoUseCaseImpl` y el estado `DESCARTADO`.
- feat(compras/pedidos/compraPedido): Nuevos campos de trazabilidad `fechaEnvio` (la fija `aprobar`), `rechazoMotivo` y `descartadoMotivo` en `CompraPedido`, `CompraPedidoEntity` (columnas `fecha_envio`, `rechazo_motivo`, `descartado_motivo`), `CompraPedidoResponse`, `CompraPedidoMapper` y `CompraPedidoDtoMapper`. El motivo del rechazo es obligatorio (`rechazar` lanza `IllegalStateException` → `409` sin él) y se limpia al volver a presentar un rechazado.
- feat(compras/pedidos/compraPedidoAutorizante): Nuevo slice bajo `compras/pedidos/` con las dependencias habilitadas por usuario autorizante: modelo `CompraPedidoAutorizante(autorizanteId, dependenciaId)`, puertos de entrada `GetDependenciasAutorizadasUseCase`/`AsignarDependenciaAutorizanteUseCase`/`QuitarDependenciaAutorizanteUseCase`, puerto de salida `CompraPedidoAutorizanteRepository`, servicio `CompraPedidoAutorizanteService` y adaptador `JdbcCompraPedidoAutorizanteAdapter` (SQL directo) sobre la tabla puente `compra_pedido_autorizante_dependencia`. REST en `/api/tesoreria/core/compraPedidoAutorizante`: `GET /dependencias/{autorizanteId}`, `POST` idempotente (`ON DUPLICATE KEY UPDATE`, cuerpo `{ autorizanteId, dependenciaId }`) y `DELETE /{autorizanteId}/{dependenciaId}`; los tres responden el `CompraPedidoAutorizanteResponse { autorizanteId, dependenciaIds[] }` y validan con `CompraPedidoAutorizanteException` (`400`).
- feat(compras/pedidos/compraPedidoHistorial): Nuevo slice bajo `compras/pedidos/` con la línea de tiempo de estados del pedido: modelo `CompraPedidoHistorial(compraPedidoHistorialId, compraPedidoId, estado, usuarioId, observacion, fecha)` (el estado se guarda como texto para no acoplar slices), puertos `RegistrarCompraPedidoHistorialUseCase`/`ListCompraPedidoHistorialUseCase`, puerto de salida `CompraPedidoHistorialRepository`, servicio `CompraPedidoHistorialService`, entidad `CompraPedidoHistorialEntity` sobre la tabla `compra_pedido_historial` y REST `GET /api/tesoreria/core/compraPedidoHistorial/{compraPedidoId}` (orden ascendente por fecha). `CompraPedidoService` registra el evento de forma **aditiva** en la misma transacción de `crear` (`BORRADOR`), `enviar` (`PENDIENTE_ESTIMACION`/`PENDIENTE_ENVIO`), `aprobar` (`ENVIADO`), `rechazar` (`RECHAZADO`) y `descartar` (`DESCARTADO`).
- test: Nuevas suites `CompraPedidoAutorizanteUseCasesTest`, `JdbcCompraPedidoAutorizanteAdapterTest`, `CompraPedidoAutorizanteDtoMapperTest`, `CompraPedidoHistorialUseCasesTest`, `CompraPedidoHistorialMapperTest` y `CompraPedidoHistorialDtoMapperTest`; se amplían `CompraPedidoTest` (máquina de estados `aprobar`/`rechazar`/`descartar`), `CompraPedidoUseCasesTest` (`Aprobar`/`Rechazar`/`Descartar`, actualización de negocio), `CompraPedidoServiceTest` (historial en cada transición, reutilización del número al reenviar) y `CompraPedidoMapperTest`.
- feat(docs): Nuevos diagramas `hexagonal-compraPedidoAutorizante.mmd` y `hexagonal-compraPedidoHistorial.mmd` (v7.0.0) registrados en el visor (`docs/script.js`, `docs/index.html`) y en `docs/README.md`; `hexagonal-compraPedido.mmd` actualizado a v7.0.0 (nuevos puertos `Aprobar`/`Descartar`, estados y composición con `CompraPedidoHistorialService`).

### Changed
- breaking(compras/pedidos/compraPedido): Se renombra el endpoint público `POST /api/tesoreria/core/compraPedido/{compraPedidoId}/autorizar` (cuerpo `AutorizarCompraPedidoRequest { autorizanteId }`) a `POST .../{compraPedidoId}/aprobar` (cuerpo `AprobarCompraPedidoRequest { autorizanteId }`). La URL vieja responde `404`: los clientes deben migrar a `/aprobar`. En correspondencia, `AutorizarCompraPedidoUseCase`/`AutorizarCompraPedidoUseCaseImpl` pasan a `AprobarCompraPedidoUseCase`/`AprobarCompraPedidoUseCaseImpl` (`aprobar`).
- breaking(compras/pedidos/compraPedido): `POST .../{compraPedidoId}/rechazar` deja de ser un `POST` sin cuerpo y pasa a exigir `RechazarCompraPedidoRequest { autorizanteId, motivo }` (motivo obligatorio): un cliente que lo invoque sin cuerpo recibe `400`. `RechazarCompraPedidoUseCase`/`RechazarCompraPedidoUseCaseImpl` pasan de `rechazar(compraPedidoId)` a `rechazar(compraPedidoId, autorizanteId, motivo)`.
- breaking(compras/pedidos/compraPedido): Se renombran los valores públicos de `CompraPedidoEstado`: `PENDIENTE_AUTORIZACION` → `PENDIENTE_ENVIO`, `AUTORIZADA` → `ENVIADO`, `RECHAZADA` → `RECHAZADO` y `ANULADA` → `DESCARTADO` (el enum viaja en `CompraPedidoResponse.estado` y en los filtros de `GET /`/`POST /search`). Un consumidor que lea o envíe los nombres viejos deja de coincidir.
- feat(compras/pedidos/compraPedido): El circuito de envío cambia: el solicitante **presenta** el pedido (`enviar`, `BORRADOR|RECHAZADO → PENDIENTE_ESTIMACION|PENDIENTE_ENVIO`), el autorizante **aprueba** (`aprobar`, `PENDIENTE_ENVIO → ENVIADO`, fija `autorizanteId` y `fechaEnvio`) o **rechaza** (`PENDIENTE_ENVIO → RECHAZADO`, vuelve al solicitante) y el solicitante puede corregir y volver a presentar un rechazado o descartarlo (`RECHAZADO → DESCARTADO`). La edición se permite en `BORRADOR`, `RECHAZADO`, `PENDIENTE_ESTIMACION` y `ACLARACION_REQUERIDA` (`esEditable`).
- feat(compras/pedidos/compraPedido): `POST .../{compraPedidoId}/enviar` suma el parámetro opcional `usuarioId` (queda en el historial) y **reutiliza el número** `PC-AAAA-NNNNNN` ya reservado cuando el pedido fue rechazado, de modo que un reenvío no consume un correlativo nuevo. El número se sigue asignando en el primer `enviar` (`compraPedidoSecuenciaService.reservarNumero`, sin cambios).

> Basado en `git diff --cached` (59 archivos, +1484/−102: 43 nuevos, 3 renombrados y 13 modificados; `pom.xml` solo cambia de versión, sin dependencias nuevas) y el código real de `CompraPedidoController`, `CompraPedido`/`CompraPedidoEstado`/`CompraPedidoCriteria`, `CompraPedidoService`, los casos de uso `Aprobar`/`Rechazar`/`Descartar`, `CompraPedidoEntity`/`CompraPedidoMapper`/`CompraPedidoDtoMapper`, y los slices nuevos `compraPedidoAutorizante` (`CompraPedidoAutorizanteService`, `JdbcCompraPedidoAutorizanteAdapter`, `CompraPedidoAutorizanteController`) y `compraPedidoHistorial` (`CompraPedidoHistorialService`, `JpaCompraPedidoHistorialRepositoryAdapter`, entidad/tabla `compra_pedido_historial`, `CompraPedidoHistorialController`), con las suites nuevas/ampliadas como evidencia. El renombre de `POST /autorizar` → `POST /aprobar` elimina una URL pública, `POST /rechazar` pasa a exigir cuerpo y los valores del enum `CompraPedidoEstado` cambian de nombre: cambios **incompatibles de API/contrato públicos** que por el criterio del repo (`5.0.0`/`6.0.0`) exigen incremento **major** de SemVer (`6.3.0` → `7.0.0`, `pom.xml`). Sin dependencias nuevas. Cambios de esquema (`ddl-auto: none`, esquema externo, sin `CREATE TABLE`/`ALTER` versionado en el repo): la tabla `compra_pedido` requiere las columnas `fecha_envio`, `rechazo_motivo` (`VARCHAR(500)`) y `descartado_motivo` (`VARCHAR(500)`), y deben existir las tablas `compra_pedido_historial` y `compra_pedido_autorizante_dependencia` antes de desplegar. Verificación **sin compilación por indicación del usuario** (no se ejecutó `mvn`). Fecha de release tomada del día en curso del entorno de trabajo (2026-10-08).

## [6.3.0] - 2026-10-07
### Added
- feat(usuarios/permiso, usuarios/rol, usuarios/rolPermiso, usuarios/usuarioRol, usuarios/usuarioPermiso): Nuevo subdominio de **permisos** en `hexagonal/usuarios/` (claves `modulo.accion`) con catálogo y asignación completos. Cinco slices nuevos que exponen solo la ruta larga: catálogo `permiso` (`GET /api/tesoreria/core/permiso/`, `GET/PUT/DELETE /api/tesoreria/core/permiso/{permisoId}`, `POST /api/tesoreria/core/permiso/`), roles `rol` (mismas cinco operaciones en `/api/tesoreria/core/rol`), matriz rol×permiso `rolPermiso` (`GET /rol/{rolId}`, `POST /` idempotente y `DELETE /rol/{rolId}/permiso/{permisoId}`), rol del usuario `usuarioRol` (`GET /user/{userId}`, `POST /` idempotente y `DELETE /user/{userId}/rol/{rolId}`) y override individual `usuarioPermiso` (`GET /user/{userId}`, `PUT /user/{userId}/permiso/{permisoId}` con body `{ otorgado: 1|0 }`, `DELETE /user/{userId}/permiso/{permisoId}`). Los `DELETE` de ids inexistentes responden `409` y el `PUT` de `permiso` inexistente también (`404` en `PUT` de `rol` inexistente); la clave del permiso **no puede duplicarse dentro de la misma aplicación** (`findByAplicacionAndClave`, `400` al crear y `409` al actualizar). Tablas `permiso`, `rol`, `rol_permiso`, `usuario_rol`, `usuario_permiso` (esquema gestionado fuera de la app, `ddl-auto: none`; no hay `CREATE TABLE` versionado en el repo).
- feat(usuarios/permisoEfectivo): Nuevo slice `permisoEfectivo` con `GET /api/tesoreria/core/permisoEfectivo/usuario/{userId}` que devuelve el bundle de claves efectivas (`PermisoEfectivoResponse { userId, permisos[] }`), ordenado y sin repetir (`404` si el usuario no existe). Compone **solo puertos de entrada** de otros slices (`GetUsuarioRolesByUserIdUseCase`, `GetRolPermisosByRolIdUseCase`, `GetUsuarioPermisosByUserIdUseCase`, `GetUsuarioByIdUseCase`): hereda de los roles, aplica los overrides (1 otorga, 0 revoca) y suma un **puente de compatibilidad** con los flags legacy de `usuario` (`administrador.panel`, `chequeras.imprimir`, `chequeras.numero_manual`, `chequeras.habilitar_eliminacion`, `chequeras.eliminar`, `chequeras.modificar`) sin migrar datos.
- feat(configuration/security): **PEP (Policy Enforcement Point) opt-in** para permisos: anotación `@RequierePermiso("<clave>")` + `RequierePermisoInterceptor` (identidad transitoria por header `X-User-Id` hasta que exista JWT/M3; spoofable, plomería de PEP, no seguridad definitiva) + `PermissionWebConfig`, que solo registra el interceptor cuando `app.permissions.enforce=true` (env `APP_PERMISSIONS_ENFORCE`). Desactivado por defecto: **ningún endpoint existente ni legacy cambia de comportamiento**; solo actúa sobre handlers anotados y responde `403` si falta la clave o la identidad. Regla documentada en `AGENTS.md` §11: nunca anotar endpoints legacy.
- feat(compras/pedidos/compraPedido): Nuevo slice del **pedido de compra** (`/api/tesoreria/core/compraPedido`, solo ruta larga): `GET /` con filtros opcionales (`estado`, `solicitanteId`, `dependenciaId`, `ejercicioId`, `fechaDesde`, `fechaHasta`), `GET /{compraPedidoId}`, `GET /numero/{numero}`, `POST /`, `PUT /{compraPedidoId}`, `POST /{compraPedidoId}/enviar`, `POST /{compraPedidoId}/autorizar` (body `{ autorizanteId }`) y `POST /{compraPedidoId}/rechazar`. Ciclo de vida en `CompraPedidoEstado` (nace `BORRADOR`; `enviar` pasa a `PENDIENTE_ESTIMACION` si `montoConocido=false` o a `PENDIENTE_AUTORIZACION` si es `true`; `autorizar` → `AUTORIZADA`; `rechazar` → `RECHAZADA`), editable en `BORRADOR`/`PENDIENTE_AUTORIZACION`/`ACLARACION_REQUERIDA`. El número público `PC-AAAA-NNNNNN` se asigna **recién al enviar** (un borrador no consume correlativo). `POST` responde `400` sin solicitante/dependencia o sin ejercicio abierto; `PUT/enviar/autorizar/rechazar` responden `404` si el pedido no existe y `409` si la transición no es válida. El ejercicio vigente se resuelve con SQL directo sobre la tabla `ejercicios` (`EjercicioActualJdbcAdapter`, para no acoplarse al modelo Kotlin legacy). El detalle vive en `compra_pedido_item` y la respuesta del pedido lo compone con los ítems ordenados.
- feat(compras/pedidos/compraPedidoItem): Nuevo slice del detalle del pedido; el alta/edición se hace siempre a través del pedido (`CompraPedidoItemService.reemplazarItems` borra y regraba preservando el orden) y expone solo `GET /api/tesoreria/core/compraPedidoItem/pedido/{compraPedidoId}`.
- feat(compras/pedidos/compraPedidoSecuencia): Nuevo slice del correlativo anual (puerto interno, sin REST): reserva atómica por `(ejercicioId, anio)` con `INSERT ... ON DUPLICATE KEY UPDATE ultimo_numero = LAST_INSERT_ID(ultimo_numero + 1)` sobre `compra_pedido_secuencia`, de modo que dos altas concurrentes del mismo ejercicio no repiten número; la reserva vive en la transacción del envío.
- feat(usuarios/usuario, auth): Campo aditivo `dependenciaId` en `Usuario`/`UsuarioEntity`/`UsuarioRequest`/`UsuarioResponse`/`UsuarioMapper`/`UpdateUsuarioUseCaseImpl` y en `UsuarioAuth`/`LoginResponse`/`AuthDtoMapper`/`UsuarioAuthMapper`. Se actualiza solo si viene no nulo, así el alta/edición previa no cambia de comportamiento; el JSON de `LoginResponse` suma una propiedad.
- feat(docs): Script `docs/sql/V405__compras_iniciar_pedido.sql` que siembra la clave `compras.iniciar_pedido` en el catálogo `permiso` (idempotente con `ON DUPLICATE KEY UPDATE`). `AGENTS.md` pasa a inglés y suma la sección §11 (permisos: catálogo, asignación y gating). No se versiona el `CREATE TABLE` de las tablas nuevas (permisos y pedidos): las gestiona la base fuera de la app (`ddl-auto: none`).
- test: 38 archivos nuevos bajo `src/test/java`, espejo de la estructura de los slices: `RequierePermisoInterceptorTest` (enforcement apagado no-op, anotación en método y clase, `403` sin identidad/clave, `403` cuando `PermisoEfectivoException`), unitarias de cada caso de uso CRUD de permisos, `@DataJpaTest` de los repositorios (`JpaPermisoRepositoryAdapterTest`, `JpaRolRepositoryAdapterTest`) y `@WebMvcTest` de los controladores (`PermisoControllerTest`, `RolControllerTest`, `PermisoEfectivoControllerTest`, etc.) más mappers; en compras, `CompraPedidoTest` (máquina de estados), `CompraPedidoUseCasesTest`, `CompraPedidoServiceTest`, `ReservarNumeroCompraPedidoUseCaseImplTest` y mappers.

> Basado en `git diff --cached` (218 archivos, +7021/−124: 206 nuevos y 12 modificados; sin cambios en `pom.xml` más allá de la versión, por lo que no hay dependencias nuevas) y el código real de los slices `hexagonal/usuarios/{permiso,rol,rolPermiso,usuarioRol,usuarioPermiso,permisoEfectivo}`, `configuration/security/{RequierePermiso,RequierePermisoInterceptor,PermissionWebConfig}`, `hexagonal/compras/pedidos/{compraPedido,compraPedidoItem,compraPedidoSecuencia}`, los cambios aditivos de `dependenciaId` en `usuarios/usuario` y `auth`, el `INSERT` de `docs/sql/V405__compras_iniciar_pedido.sql` y las 38 pruebas nuevas. Todos los cambios son **aditivos**: slices, endpoints, puertos, tablas y campos nuevos, gating **desactivado por defecto** y ningún contrato REST existente modificado o eliminado (el `dependenciaId` en `UsuarioResponse`/`LoginResponse` es una propiedad extra tolerada por los lectores JSON). No hay cambios de URL pública ni de dependencias: incremento **minor** de SemVer (`6.2.0` → `6.3.0`, `pom.xml`), criterio de releases aditivas del repo. Cambios de esquema: las tablas `permiso`/`rol`/`rol_permiso`/`usuario_rol`/`usuario_permiso` y `compra_pedido`/`compra_pedido_item`/`compra_pedido_secuencia` **no traen `CREATE TABLE` versionado** en este PR (esquema externo, `ddl-auto: none`): deben existir en la base antes de desplegar. Verificación **sin compilación por indicación del usuario** (no se ejecutó `mvn`). Fecha de release tomada del día en curso del entorno de trabajo (2026-10-07).

## [6.2.0] - 2026-10-05
### Added
- feat(gestion/escrituraHistorial): Historial transaccional de escrituras de Gestión (issue #404, sub-issue de #403). Nuevo puerto `RegistrarEscrituraHistorialUseCase` (`registrarAlta`, `registrarEdicion`, `registrarBaja`) que guarda, en la **misma transacción** de la operación de negocio (`Propagation.MANDATORY`: sin transacción activa lanza `IllegalTransactionStateException`), la operación, la entidad, la clave y los valores anterior/nuevo. Si la operación de negocio se revierte no queda evento, y si falla el registro del historial se revierte también la escritura de negocio. Sin actor verificado, sin consulta pública (no hay endpoint) y sin valores en los logs.
- feat(gestion/escrituraHistorial): Tabla `gestion_escritura_historial` (script `docs/sql/V404__gestion_escritura_historial.sql`, `CREATE TABLE IF NOT EXISTS`, utf8mb4), aplicada en la base de desarrollo el 2026-10-02. `fecha` la asigna MySQL (`DEFAULT CURRENT_TIMESTAMP(6)`), igual que los `Now()` de VB6: hora del servidor (-03). El evento es inmutable (`@Immutable`, repositorio sin update/delete, el adaptador rechaza ids existentes).
- feat(gestion/escrituraHistorial): Valores en JSON compacto con formato fijo: claves ordenadas, fechas ISO-8601 y decimales sin notación científica; `null` se guarda como `NULL` (anterior del alta, nuevo de la baja). Se rechazan entidades JPA, proxies lazy y colecciones de Hibernate en cualquier nivel del valor, incluso como clave de un `Map` (se pasa una copia del estado), claves de `Map` que no sean texto, enteros, enums o booleanos (al ordenarlas se pisarían), entidad de más de 128 caracteres, clave de más de 255 o `"null"`, y estados obligatorios nulos.
- test: `EscrituraHistorialDevDbIT` corre contra la base de desarrollo real (perfil `it`) sin dejar datos: crea la tabla del script y una copia de `proveedores` como tablas `TEMPORARY` de su única conexión y un `StatementInspector` hace fallar cualquier escritura de Hibernate sobre otra tabla. Cubre alta/edición/baja, edición con el adaptador real de Proveedor, rollback de negocio, fallo del historial que revierte el negocio, sin transacción, acentos/ñ, zona de la sesión y que la tabla real coincida con el script. Más pruebas unitarias del servicio y del serializer y `@DataJpaTest` en H2 (incluye rollback-only cuando el caller captura el error).
- docs: Contrato y guía de integración `docs/gestion-escritura-historial.md`, diagrama `hexagonal-escrituraHistorial.mmd` (registrado en el visor) y sección del README sobre el IT y su permiso `CREATE TEMPORARY TABLES`.

> Basado en `git diff origin/develop` (rama `feature/gestion-historial-escrituras-404` integrada con `develop` 6.1.0) y la ejecución de `.conductor/run-it.sh`: 219 pruebas unitarias y 11 IT en verde contra la base de desarrollo, verificada sin cambios después de cada corrida. Capacidad nueva y aditiva, sin cambios en contratos REST existentes ni dependencias: incremento minor de SemVer (`6.1.0` → `6.2.0`, `pom.xml`). La tabla nueva requiere aplicar el script manualmente (`ddl-auto: none`); cambios de esquema posteriores van en scripts `ALTER` nuevos.

## [6.1.0] - 2026-10-04
### Added
- feat(umhub/consulta): Nuevo slice hexagonal de solo lectura `hexagonal/umhub/consulta/` (puertos `GetConsultaPersonaUseCase`/`GetConsultaDeudaUseCase`, servicio de aplicación `ConsultaPersonaDeudaService`, controlador `ConsultaPersonaDeudaController` y DTOs filtrados `ConsultaPersonaResponse`/`ConsultaDeudaResponse` + `ConsultaDtoMapper`) con dos endpoints para el hub externo `tesoreria-umhub-service`: `GET /api/tesoreria/core/umhub/consulta/persona/{numeroDocumento}` — identidad, tipos de documento registrados bajo el número, contacto (`emailPersonal`, `emailInstitucional`, `telefono`, `movil`) y domicilio con provincia/localidad resueltas por nombre vía `ProvinciaService.findByUnique(facultadId, provinciaId)`/`LocalidadService.findByUnique(facultadId, provinciaId, localidadId)` (best-effort: `null` si no se resuelven o `facultadId` es nulo) — y `GET .../persona/{numeroDocumento}/deuda[?extended=true]` — deuda agregada por chequera y, en extendido, vencimientos con `init_point` de MercadoPago. Nunca exponen `password`/`cbu`/`cuit`/`uniqueId`/`hpum`/`guaraniPersona` (filtrados por DTO propio, sin tocar `PersonaResponse`) ni `emailPagador`/`laboral` (datos de terceros).
- feat(umhub/consulta): La consulta se hace **sólo por número de documento** (sin tipo): `GetConsultaPersonaUseCaseImpl` recorre `PersonaService.findAllByNumeroDocumento` (filas ordenadas por `documentoId`), toma la primaria (menor `documentoId`) y —regla anti-colisión— excluye con `log.warn` las filas cuyo apellido/nombre normalizado diverge de la primaria (colisión fortuita entre personas distintas). `GetConsultaDeudaUseCaseImpl` fusiona `GetDeudaPersonaUseCase.deudaByPersona`/`deudaByPersonaExtended` por cada tipo del mismo titular: `cuotas` sumadas, `deuda` acumulada (`setScale(2, HALF_UP)`, mismo criterio que el caso de uso base) y `deudas`/`vencimientos` concatenados sin solapamiento posible (cada serie pertenece a una fila `(número, tipo)`).
- feat(personas/persona): Nuevo método derivado `findAllByPersonaId(BigDecimal)` en `JpaPersonaRepository` + puerto `PersonaRepository` + `JpaPersonaRepositoryAdapter`; nuevo puerto de entrada `GetPersonasByNumeroUseCase` con `GetPersonasByNumeroUseCaseImpl` (ordena por `documentoId` ascendente y deja la primaria como primera fila) y método `findAllByNumeroDocumento` en `PersonaService`. Solo lectura; sin cambios de esquema.
- feat(umhub/consulta): Validación defensiva del número (`^\d{6,10}$`) en `ConsultaPersonaDeudaController` con `400`, y `404` (`"Persona no encontrada"`) cuando ninguna fila coincide — semántica propia de este slice; los endpoints internos viejos (`/persona/unique/...`) siguen devolviendo `400` por `PersonaException`, intocados.
- test: `GetConsultaPersonaUseCaseImplTest` (4 casos: identidad+tipos+contacto con 2 tipos, número sin personas → `Optional.empty`, titulares divergentes → sólo la primaria, fallo al resolver el nombre del tipo no rompe la consulta), `GetConsultaDeudaUseCaseImplTest` (3 casos: fusión multi-tipo suma cuotas/deuda y concatena series, `extended=true` conserva los vencimientos con `init_point` y no llama el modo base, persona inexistente → vacío sin calcular deuda) y `ConsultaPersonaDeudaControllerTest` (`@WebMvcTest`, 5 casos: contrato JSON verificado campo por campo —incluye `numeroPrefijo`/`numeroPosfijo` y nombres de provincia/localidad—, 404, 400 por número corto sin invocar el servicio, `extended=true` propagado y default `extended=false`).
- feat(docs): Nuevo diagrama `hexagonal-consulta.mmd` (v6.1.0) registrado en el visor (`docs/script.js`, `docs/index.html`) y en `docs/README.md`; `hexagonal-persona.mmd` actualizado a v6.1.0 reflejando el nuevo puerto `GetPersonasByNumeroUseCase` y el método `findAllByPersonaId` del repositorio.

> Basado en el código real de `ConsultaPersonaDeudaController`, `ConsultaPersonaDeudaService`, `GetConsultaPersonaUseCaseImpl` (regla de identidad), `GetConsultaDeudaUseCaseImpl`, los modelos de dominio `ConsultaPersona`/`ConsultaDomicilio`/`ConsultaDeuda`/`TipoDocumentoConsulta`, los DTOs y `ConsultaDtoMapper`, y las pruebas nuevas; verificando que los servicios consumidos (`DomicilioService.findFirstByPersonaId`/`DocumentoService.findByDocumentoId`/`GetDeudaPersonaUseCase`/`ProvinciaService.findByUnique`/`LocalidadService.findByUnique`) ya existían en `6.0.0` y que `pom.xml` sólo cambió de versión (sin nuevas dependencias). Todos los cambios son aditivos: slice, puerto, métodos de repositorio y endpoints nuevos; ningún contrato REST existente fue modificado o eliminado. Incremento minor de SemVer (`6.0.0` → `6.1.0`, `pom.xml`), criterio de releases aditivas del repo (`6.0.0` mayor fue por breaking change, no aplica aquí). Sin cambios de esquema (`ddl-auto: none`: lecturas sobre `persona`, `domicilio`, `documento`, `provincia`, `localidad`, `chequera_serie`, `chequera_cuota`, todas ya requeridas). Nota de arquitectura: el slice importa `Persona`, `Domicilio`, `Documento` y los DTOs `DeudaChequeraDto`/`VencimientoDto` de slices ajenas, además de los servicios legacy `ProvinciaService`/`LocalidadService` para resolver los nombres de provincia/localidad — precedentes: `ChequeraCuotaController` (su endpoint `calculateDeuda` ya responde con `DeudaChequeraDto`), `umhub/reservaVacante` (domain importa `Persona`/`Domicilio`) y `personas/domicilio` (`CaptureDomicilioUseCaseImpl` ya importa `ProvinciaService`/`LocalidadService`). Los endpoints quedan sin autenticación a nivel de core (como todo el servicio); la frontera de acceso es `tesoreria-umhub-service` con `X-API-Key`. Fecha: día en curso del entorno (2026-10-04).

## [6.0.0] - 2026-10-03
### Changed
- breaking(chequera/estadoChequera): El endpoint público `GET /api/tesoreria/core/chequera/estado/...` pierde el segmento `{debitoTipoId}`: la ruta es ahora `GET /api/tesoreria/core/chequera/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}` (eliminado el `@PathVariable Integer debitoTipoId` de `EstadoChequeraController`; `GetEstadoChequeraUseCase`/`GetEstadoChequeraUseCaseImpl`/`EstadoChequeraService` pasan de 5 a 4 argumentos). Un cliente que invoque la URL vieja de cinco segmentos recibirá 404: `report-service` debe migrar la llamada.
- feat(chequera/estadoChequera): `debitos[]` ahora trae los débitos de TODOS los tipos de la chequera (VISA + Débito Directo juntos, ya no filtrados por un único `debitoTipoId`): nuevo overload `DebitoService.findAllByChequera(facultadId, tipoChequeraId, chequeraSerieId)` sobre `DebitoRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId` con el mismo orden `productoId` → `alternativaId` → `cuotaId` ascendente. Cada débito suma el campo `tipoDebito` (nombre de `debito_tipo` vía el nuevo `DebitoTipoService.findByDebitoTipoId` + `DebitoTipoRepository`; queda `null` si el tipo no existe, capturado con `log.debug`) en el record `DebitoEstado` y en el contrato `DebitoEstadoResponse` propagado por `EstadoChequeraDtoMapper`, aditivo para la deserialización del `EstadoChequeraDto` de `report-service`.
- test: `GetEstadoChequeraUseCaseImplTest` migra el helper `estado()` a 4 argumentos, simula `DebitoTipoService` y estrena `tipoDebitoIsNullWhenTheDebitoTipoIsNotFound`; `EstadoChequeraControllerTest` actualiza la llamada a la ruta sin `{debitoTipoId}`.
### Removed
- remove(auth/changePassword): Se elimina en `ChangePasswordUseCaseImpl` el guard que bloqueaba el cambio de clave cuando el login empieza con `admin` (borrado el chequeo `safeLogin.startsWith("admin")` con su `log.warn` y el `IllegalArgumentException("ERROR: NO se puede Cambiar ESTA Clave")` que `AuthController` traducía a 400). `POST /api/tesoreria/core/auth/change-password` ahora permite cambiar la clave de cuentas administradoras superando las validaciones restantes, que siguen intactas y quedan renumeradas 1..3 (clave anterior correcta, `newPassword` no vacía y coincidente con `reClaveNueva`, usuario existente, clave nueva no duplicada en otro usuario). Se retira con el guard el test `changePassword_whenUserIsAdmin_throwsException`, sin reemplazo.

> Basado en `git diff 04df7cc9..HEAD` (commits incluidos: `84ce8611`, 14 archivos, +143/−40) y `git diff HEAD` (staged: 2 archivos, `ChangePasswordUseCaseImpl.java` +3/−10 y `ChangePasswordUseCaseImplTest.java` +0/−12) y el código real de `EstadoChequeraController`, `GetEstadoChequeraUseCase(Impl)`, `EstadoChequeraService`, `DebitoEstado`/`DebitoEstadoResponse`/`EstadoChequeraDtoMapper`, `DebitoService`/`DebitoRepository`, `DebitoTipoService`/`DebitoTipoRepository`/`DebitoTipoException`, `ChangePasswordUseCaseImpl` y `AuthController` (`catch IllegalArgumentException` → 400), con las pruebas `GetEstadoChequeraUseCaseImplTest`/`EstadoChequeraControllerTest` como evidencia del nuevo comportamiento. La eliminación del segmento `{debitoTipoId}` rompe la URL pública del endpoint (`404` para clientes viejos): cambio incompatible de API pública, incremento major de SemVer (`5.0.1` → `6.0.0`, `pom.xml`), criterio ya usado en `5.0.0` del repo; el retiro del guard `admin` es compatible hacia atrás para los llamadores que ya funcionaban y se registra en el mismo major. Sin cambios de dependencias ni de esquema (`ddl-auto: none`); los nuevos `DebitoTipoService`/`DebitoTipoRepository` sólo leen la tabla `debito_tipo` ya requerida. Diagramas: `docs/hexagonal-estadoChequera.mmd` y la línea de `docs/README.md` se actualizan porque ruta, firmas y campos cambiaron; `docs/hexagonal-auth.mmd` queda exacto (describe estructura, no menciona el guard `admin`). Verificación sin compilación por indicación del usuario. Fecha de release tomada del día en curso del entorno de trabajo (2026-10-03).

## [5.0.1] - 2026-10-01
### Fixed
- fix(personas/deudaExamen): Parche temporal en `GetDeudaExamenUseCaseImpl` — cuando el estado de tesorería de la persona en la facultad viene con `manual = 1`, el endpoint `GET /persona/deudaExamen/facultad/{facultadId}/persona/{personaId}/{documentoId}/fecha/{fechaExamen}` (alias `/api/tesoreria/core/persona/...`) ahora retorna de inmediato `autorizadoRendir=true`, `matriculaPagada=true`, `cuotasAdeudadas=0`, `importeAdeudado=0` y `habilitadoTesoreria=true`, sin evaluar chequeras (`chequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoId`), cuotas (`ChequeraCuotaService`) ni `setup`, y sin exigir el guard previo de `tesoreriaEstadoId > 0` ni `fechaTope >= fechaExamen - 1 día`. Antes del parche, una habilitación manual con `fechaTope` vencido (o registro con `manual=1` fuera del rango) seguía el cálculo de deuda y podía responder `habilitadoTesoreria=false` con deuda real en `cuotasAdeudadas`/`importeAdeudado`.
- fix(personas/deudaExamen): El contrato público no cambia (`DeudaExamen`/`DeudaExamenResponse` conservan los mismos cinco campos) y el comportamiento para `manual != 1` queda intacto, incluido el fallback `tesoreriaEstadoId=0` cuando `TesoreriaEstadoFacultadService.findByUnique` lanza `TesoreriaEstadoException`: `TesoreriaEstadoFacultad.manual` es `Byte` con `@Builder.Default = 0` y `TesoreriaEstadoFacultadMapper` sólo asigna `manual` si el valor remoto no es `nulo`, por lo que el unboxing `getManual() == 1` del nuevo branch es seguro en todos los caminos. El bloque va marcado en el código como provisorio ("Esto no debería estar acá, es un parche") y no trae pruebas nuevas: no existe `GetDeudaExamenUseCaseImplTest` (el caso de uso sigue sin cobertura directa de tests unitarios).

> Basado en `git diff HEAD` (staged: 1 archivo, `GetDeudaExamenUseCaseImpl.java`, +12/−0 líneas), `git log`/`git diff 7b33302f..HEAD` vacío (sin commits desde "chore(release): prepare version 5.0.0") y el código real de `GetDeudaExamenUseCaseImpl`, `TesoreriaEstadoFacultad` (`@Builder.Default` de `manual`), `TesoreriaEstadoFacultadMapper` (guard de nulos), `PersonaController` (ruta y respuesta `DeudaExamenResponse` inalteradas) y `docs/hexagonal-deudaExamen.mmd` (diagrama estructural sin cambios de clases ni dependencias, por lo que sigue siendo exacto y no se modifica). Un fix correctivo de comportamiento sobre un endpoint existente, sin cambios de contrato público, sin nuevas capacidades públicas, sin cambios de dependencias ni de esquema (`ddl-auto: none`) y sin cambios de arquitectura: incremento patch de SemVer (`5.0.0` → `5.0.1`, `pom.xml`). Verificación sin compilación por indicación del usuario. Fecha de release tomada del día en curso del entorno de trabajo (2026-10-01).

## [5.0.0] - 2026-09-30
### Added
- feat(chequera/estadoChequera): Nuevo slice hexagonal `estadoChequera` (issue #393) que arma el estado de una chequera como JSON para que `report-service` dibuje el PDF "Estado de Chequera". Endpoint REST `GET /api/tesoreria/core/chequera/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}/{debitoTipoId}` (mismos parámetros que el viejo PDF de core) que responde `EstadoChequeraResponse` — contrato deserializado por el DTO `EstadoChequeraDto` de `report-service`, los nombres de campo deben coincidir: `facultadId`, `facultadNombre`, `tipoChequeraId`, `tipoChequeraNombre`, `chequeraSerieId`, `personaId`, `personaApellido`, `personaNombre`, `arancelTipoDescripcion`, `lectivoNombre`, `becaPorcentaje` (fracción), `tipoImpresionNombre`, `alternativaId`, `hpum`, `productos[]`, `debitos[]`; 200 con el estado completo y 400 vía `ResponseStatusException` cuando la chequera no existe (`ChequeraSerieException`), verificado en `EstadoChequeraControllerTest`.
- feat(chequera/estadoChequera): Modelos de dominio (records) `EstadoChequera` (con `hpum` boolean derivado de `ChequeraSerie.hpum`), `ProductoEstado` (`productoId`, `nombre`, `tituloCuota`, `totalCuotas`, `total`/`pagado` oficiales y `cuotas`), `CuotaEstado` (`cuotaId`, `mes`, `anho`, `primerVencimiento`, `importe` y el primer pago `ordenPago`/`fechaPago`/`importePagado`/`referenciaPago`, nulos mientras esté impaga) y `DebitoEstado` (`cuotaId`, `importe`, `fechaVencimiento`, `cbu`, `fechaEnvio`, `rechazado`, `motivoRechazo`); puerto de entrada `GetEstadoChequeraUseCase` y servicio de aplicación `EstadoChequeraService`.
- feat(chequera/estadoChequera): `GetEstadoChequeraUseCaseImpl` replica las reglas de armado del PDF eliminado consumiendo servicios ya existentes: productos ordenados por `productoId` ascendente (`TreeMap`: Matrícula antes que Arancel), subtotales tomados de `chequera_total` sin recalcular, título y cantidad de cuotas de `chequera_alternativa` (fallback al nombre del producto y a las cuotas recibidas), primer pago de cada cuota por `chequeraService.findAllCuotaPagosByChequera` (`chequera_pago` es LEFT JOIN), encabezado opcional (facultad, titular, lectivo, tipo de arancel y tipo de impresión quedan en `null` si no se resuelven; chequera y tipo son obligatorios), importe de cada débito resuelto desde la cuota coincidente (`productoId`+`alternativaId`+`cuotaId`) porque `Debito` no tiene importe propio, `primerVencimiento` conserva su día calendario sin convertir el huso horario y las fechas de pago/vencimiento/envío del débito se normalizan a UTC.
- test: Nuevas pruebas `GetEstadoChequeraUseCaseImplTest` (11 casos: armado completo, orden de productos, subtotales oficiales, fallbacks de alternativa, cuotas impagas, fechas UTC, débitos sin importe propio) y `EstadoChequeraControllerTest` (200 con el JSON verificado campo por campo y 400 por chequera inexistente).
- test: Nuevas consultas SQL de repositorio bajo `@DataJpaTest` (H2) para los filtros liberados en `4.8.0`: cuatro casos en `JpaChequeraSerieUsuarioQueryTest` (excluye chequeras de clases no asignadas, muestra ambas clases cuando están asignadas, excluye sedes no asignadas y chequeras sin sede, y filtro de alumno cruzando facultad+sede+clase con `personaId`+`documentoId`) y nuevo `JpaTipoChequeraClaseQueryTest` (la traducción clase → `tipoChequeraId` vía `findAllByClaseChequeraIdIn` devuelve sólo los tipos de las clases asignadas y lista vacía sin clases), cobertura SQL que no existía hasta acá.
- feat(docs): Nuevo diagrama `hexagonal-estadoChequera.mmd` (v5.0.0) registrado en el visor (`docs/script.js`, `docs/index.html`) y en `docs/README.md`.

### Changed
- chore: Se retira `nohup.out` del control de versiones (registro de sesión en segundo plano trackeado por error en `1bb9dcce`, ≈4060 líneas de ruido) y se añade `/nohup.out` a `.gitignore` para que no vuelva a entrar.

### Removed
- breaking(chequera): Eliminado el endpoint público `GET /chequera/generateEstadoPdf/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}/{debitoTipoId}` de `ChequeraController` junto con `FormulariosToPdfService.generateEstadoChequeraPdf` y sus helpers (≈467 líneas): el dibujo del PDF "Estado de Chequera" pasa a `report-service` y los datos se consumen vía el nuevo `GET /api/tesoreria/core/chequera/estado/...`. Con él se retira `FormulariosToPdfServiceGenerateEstadoChequeraPdfTest`. `FormulariosToPdfService` deja de inyectar `ChequeraService`, `DebitoService`, `ChequeraTotalService`, `ChequeraAlternativaService`, `ArancelTipoService` y `TipoImpresionService`; los demás PDFs (`generateChequeraPdf`, `generateCuotaPdf`, `generateMatriculaPdf`) y sus endpoints quedan intactos.

> Basado en `git log 1724829d..HEAD` (commits `1bb9dcce` y `ed593cf2`), `git diff 1724829d..HEAD -- src/main` (15 archivos, +539/−779 líneas de código Java real), `git diff HEAD` (staged: 2 archivos de prueba, +132/−0 líneas, y retiro de `nohup.out` con su regla en `.gitignore`) y el código de `GetEstadoChequeraUseCaseImpl`, `EstadoChequeraController` (`@GetMapping` y manejo de `ChequeraSerieException`), los records de dominio y DTOs, `EstadoChequeraDtoMapper` y las pruebas nuevas, verificando que todos los servicios externos consumidos (`ChequeraSerieService.findByUnique`, `ChequeraService.findAllCuotaPagosByChequera`, `ChequeraTotalService.findAllByChequera`, `ChequeraAlternativaService.findByUnique`, `DebitoService.findAllByChequera`, `TipoImpresionService.findByTipoImpresionId`, etc.) ya existían en `4.8.0` y que `pom.xml` no cambió desde entonces (sin cambios de dependencias). La eliminación de un endpoint REST público (`generateEstadoPdf`) es un cambio incompatible de API pública y justifica un incremento major de SemVer (`4.8.0` → `5.0.0`), siguiendo el criterio del `4.0.0` del repo ("La eliminación de un endpoint público ... justifican un incremento major"); el slice `estadoChequera` en sí es aditivo. Sin cambios de esquema (`ddl-auto: none`: sólo se leen tablas ya usadas por el PDF eliminado y por `4.8.0`). Nota de despliegue: `report-service` debe consumir el endpoint JSON y generar el PDF; un consumidor del viejo `generateEstadoPdf` obtendrá 404 hasta migrar. Fecha de release tomada del día en curso del entorno de trabajo (2026-09-30).

## [4.8.0] - 2026-09-28
### Added
- feat(chequera/chequeraSerie): Nuevo endpoint paginado `GET /chequeraserie/usuario/{userId}/lectivo/{lectivoId}/asignaciones` (alias `/api/tesoreria/core/chequeraSerie/usuario/{userId}/lectivo/{lectivoId}/asignaciones`) que devuelve las chequeras del cruce de las tres asignaciones del usuario: facultad (`usuario_chequera_facultad`), sede geográfica (`usuario_chequera_geografica`) y clase de chequera (`usuario_chequera_clase_chequera`). Como la clase de chequera no es columna de `chequera_serie`, se traduce a los `tipoChequeraId` de los tipos pertenecientes a las clases asignadas (`tipo_chequera.clase_chequera_id`). Reutiliza el contrato existente `ChequeraEstadoUsuarioPageResponse` (`content`, `totalElements`, `number`, `size`, `totalPages`) de `ChequeraEstadoUsuarioResponse`; el filtro de alumno exige `personaId` + `documentoId` juntos, la página usa `page >= 0` y `size` 1..100 (defecto 20) con orden `chequeraId DESC`, la deuda vencida se calcula con `CalculateDeudaUseCase` y los parámetros inválidos o el filtro incompleto responden 400 vía `ChequerasPorUsuarioAsignadasService.InvalidQueryException`.
- feat(chequera/chequeraSerie): Nuevo servicio de aplicación `ChequerasPorUsuarioAsignadasService` (`findAll(Long, Integer, BigDecimal, Integer, int, int)`), que a diferencia de `ChequerasPorUsuarioService` —que sólo filtra por facultad— devuelve `Page.empty()` sin tocar el repositorio cuando el usuario no tiene asignaciones en CUALQUIER dimensión (facultad, sede, clase o los tipos derivados de la clase); las listas de ids se depuran con `filter(Objects::nonNull)` y `distinct()`.
- feat(chequera/chequeraSerie): Nuevas firmas paginadas en el puerto de salida `ChequeraSerieRepository` (`findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdIn` y `findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdInAndPersonaIdAndDocumentoId`, ambas `Page<ChequeraSerie>`), implementadas por `JpaChequeraSerieRepositoryAdapter` mapeando con `ChequeraSerieMapper.toEstadoUsuarioDomain` y derivadas en `JpaChequeraSerieRepository` con `@EntityGraph(attributePaths = {"facultad", "persona", "tipoChequera"})`.
- test: Nuevas pruebas `ChequerasPorUsuarioAsignadasServiceTest` (cruce de las tres dimensiones y cálculo de deuda, corto-circuitos sin acceso al repositorio por facultad/sede/clase/tipos vacíos, filtro de alumno por `personaId`+`documentoId`, rechazo del filtro parcial y de `size > 100`), `ChequerasPorUsuarioAsignadasIT` (perfil `it` sobre MySQL de solo lectura: total esperado por el cruce de las tres tablas de asignaciones y página vacía para un usuario con facultad pero sin sedes) y dos casos nuevos en `ChequeraSerieUsuarioControllerTest` (200 con `estadoDeuda`/`totalElements` y 400 por `size=101`).
- feat(docs): Diagrama `hexagonal-chequeraSerie.mmd` sincronizado con el código (v4.6.0 → v4.8.0: `ChequerasPorUsuarioAsignadasService`, las dos nuevas firmas paginadas del puerto, el método del controlador y sus dependencias) y su registro en `docs/README.md` actualizado.

> Basado en `git diff HEAD` (staged: 8 archivos, +489/−0 líneas) y en el código Java real de `ChequerasPorUsuarioAsignadasService`, `ChequeraSerieController` (ruta y respuestas `@ApiResponse`), `ChequeraSerieRepository`, `JpaChequeraSerieRepositoryAdapter`, `JpaChequeraSerieRepository` y las pruebas nuevas, verificando que las dependencias consumidas ya existen en `4.7.0` (`UsuarioChequeraFacultadService`, `UsuarioChequeraGeograficaService`, `UsuarioChequeraClaseChequeraService` con `findAllByUserId`, `TipoChequeraService.findAllByClaseChequeraIds` y `CalculateDeudaUseCase`). Un endpoint REST y una capacidad de consulta nuevas, backward-compatible y sin eliminación de APIs, corresponden a un incremento minor de SemVer (`4.7.0` → `4.8.0`, `pom.xml`). Sin cambios en contratos REST existentes (`ChequeraEstadoUsuarioResponse`/`ChequeraEstadoUsuarioPageResponse` conservan sus campos), sin cambios de dependencias y sin cambios de esquema (`ddl-auto: none`: la consulta sólo lee `chequera_serie`, `tipo_chequera` y las tablas `usuario_chequera_facultad`/`usuario_chequera_geografica`/`usuario_chequera_clase_chequera` ya requeridas en `4.7.0`). Fecha de release tomada del día en curso del entorno de trabajo (2026-09-28).

## [4.7.0] - 2026-09-26
### Added
- feat(usuarios/usuarioChequeraClaseChequera): Nuevo slice hexagonal `usuarioChequeraClaseChequera` (clases de chequera habilitadas por usuario, issue #385): modelo `UsuarioChequeraClaseChequera` (con `claseChequera` enriquecido), entidad `UsuarioChequeraClaseChequeraEntity` sobre la tabla `usuario_chequera_clase_chequera` con restricción única `uk_usuario_clase_chequera (userId, claseChequeraId)` y relación `@OneToOne` de solo lectura a `ClaseChequeraEntity`, puerto de salida `UsuarioChequeraClaseChequeraRepository`, puerto de entrada `GetUsuarioChequeraClaseChequerasByUserIdUseCase`, `UsuarioChequeraClaseChequeraService`, adaptador `JpaUsuarioChequeraClaseChequeraRepositoryAdapter`, mappers de persistencia y web, DTO `UsuarioChequeraClaseChequeraResponse` (anida `ClaseChequeraResponse`) y controlador REST `GET /api/tesoreria/core/usuarioChequeraClaseChequera/user/{userId}`.
- feat(usuarios/usuarioChequeraClaseChequera): Nuevos endpoints de administración `POST /api/tesoreria/core/usuarioChequeraClaseChequera/` (payload `UsuarioChequeraClaseChequeraRequest` con `userId` y `claseChequeraId` `@NotNull`; 400 vía `UsuarioChequeraClaseChequeraException`) y `DELETE /user/{userId}/claseChequera/{claseChequeraId}` (204; 404 si la asignación no existe). La creación es idempotente (si la asignación ya existe devuelve la existente) y valida las referencias consumiendo los puertos públicos `GetUsuarioByIdUseCase` y `GetClaseChequeraByIdUseCase`; el puerto de salida gana `findByUserIdAndClaseChequeraId`, `save` y `deleteByUserIdAndClaseChequeraId` (adaptador `@Transactional`).
- feat(usuarios/usuarioChequeraGeografica): Nuevo slice hexagonal completo `usuarioChequeraGeografica` (sedes geográficas por usuario): modelo `UsuarioChequeraGeografica` (con `geografica` enriquecido), entidad sobre `usuario_chequera_geografica` con restricción única `uk_usuario_geografica (userId, geograficaId)` y `@OneToOne` de solo lectura a `GeograficaEntity`, puertos de entrada `GetUsuarioChequeraGeograficasByUserIdUseCase`/`CreateUsuarioChequeraGeograficaUseCase`/`DeleteUsuarioChequeraGeograficaUseCase`, puerto de salida `UsuarioChequeraGeograficaRepository`, `UsuarioChequeraGeograficaService`, `UsuarioChequeraGeograficaException`, adaptador JPA `@Transactional`, mapper de persistencia (reutiliza `GeograficaMapper`), DTOs `UsuarioChequeraGeograficaRequest` (`userId`/`geograficaId` `@NotNull`) y `UsuarioChequeraGeograficaResponse` (anida `GeograficaResponse`), mapper web y controlador REST `GET /api/tesoreria/core/usuarioChequeraGeografica/user/{userId}`, `POST /` (idempotente, valida referencias vía `GetUsuarioByIdUseCase`/`GetGeograficaByIdUseCase`, 400) y `DELETE /user/{userId}/geografica/{geograficaId}` (204; 404 si no existía).
- feat(usuarios/usuarioChequeraFacultad): Nuevos endpoints de administración `POST /api/tesoreria/core/usuarioChequeraFacultad/` (payload `UsuarioChequeraFacultadRequest` con `userId` y `facultadId` `@NotNull`; creación idempotente que valida referencias vía `GetUsuarioByIdUseCase`/`GetFacultadByIdUseCase`; 400 vía `UsuarioChequeraFacultadException`) y `DELETE /user/{userId}/facultad/{facultadId}` (204; 404 si la asignación no existe); el puerto de salida `UsuarioChequeraFacultadRepository` gana `findByUserIdAndFacultadId`, `save` y `deleteByUserIdAndFacultadId` implementados por el adaptador (`@Transactional`) y `JpaUsuarioChequeraFacultadRepository`.
- feat(usuarios/usuario): Nuevo endpoint `GET /usuario/search?q=` (alias `/api/tesoreria/core/usuario/search`) que devuelve los usuarios activos cuyo `login` o `nombre` contiene el texto sin distinguir mayúsculas; con `q` vacío o ausente devuelve el padrón completo de activos. Soportado por los puertos de entrada `FindUsuariosBySearchUseCase` (`FindUsuariosBySearchUseCaseImpl` normaliza texto en blanco a `null`), el método `UsuarioRepository.findUsuariosBySearch`, la consulta JPQL de `JpaUsuarioRepository` (`activo = 1 AND (texto nulo OR login LIKE %texto% OR nombre LIKE %texto%)`) y `UsuarioService.search`.
- feat(usuarios/usuario): Nuevo puerto de entrada `GetUsuarioByIdUseCase` (`GetUsuarioByIdUseCaseImpl` sobre `UsuarioRepository.findByUserId`) y `UsuarioService.findByUserId`, expuestos como puerto público del slice para la validación de referencias de los slices de asignación `usuarioChequeraClaseChequera`/`usuarioChequeraFacultad`/`usuarioChequeraGeografica`.
- feat(usuarios/usuario): `Usuario`, `UsuarioEntity`, `UsuarioResponse` y sus mappers incorporan los campos `administrador` y `usuarioExterno` (`Byte`, por defecto `0`), propagados por `UsuarioMapper.toDomainModel`/`toEntity`/`updateEntity` y `UsuarioDtoMapper`.
- feat(auth): `LoginResponse` expone los flags de permisos `imprimeChequera`, `numeroOpManual`, `habilitaOpEliminacion`, `eliminaChequera`, `modificaChequera`, `administrador` y `usuarioExterno`, mapeados por `AuthDtoMapper` desde `UsuarioAuth`, que incorpora dichos campos (contrato JSON aditivo de `/auth`, `/auth/change-password` y `/auth/me/{userId}`).
- feat(chequera/claseChequera): Nuevo puerto de entrada `GetClaseChequeraByIdUseCase` (`GetClaseChequeraByIdUseCaseImpl`), método `findByClaseChequeraId` en el puerto `ClaseChequeraRepository` e implementado en `JpaClaseChequeraRepositoryAdapter`, y `ClaseChequeraService.findById` como capacidad pública del slice; el `ClaseChequeraController` ahora atiende también el alias de ruta `/api/tesoreria/core/clasechequera` (además de `/clasechequera`).
- test: Nuevas pruebas `UsuarioAuthMapperTest`, `JpaUsuarioAuthRepositoryAdapterTest`, `UsuarioFieldCompletenessTest`, `JpaUsuarioRepositoryAdapterTest`, `UsuarioChequeraGeograficaServiceTest`, `GetUsuarioChequeraGeograficasByUserIdUseCaseImplTest`, `JpaUsuarioChequeraGeograficaRepositoryAdapterTest`, `UsuarioChequeraGeograficaMapperTest`, `UsuarioChequeraGeograficaControllerTest` y `UsuarioChequeraGeograficaDtoMapperTest`; `ChangePasswordUseCaseImplTest` y `AuthDtoMapperTest` adaptados al update dirigido y a los nuevos flags.
- feat(docs): Nuevos diagramas `hexagonal-usuarioChequeraClaseChequera.mmd` y `hexagonal-usuarioChequeraGeografica.mmd` registrados en el visor (`docs/script.js`, `docs/index.html`); diagramas `hexagonal-usuario.mmd`, `hexagonal-claseChequera.mmd` y `hexagonal-usuarioChequeraFacultad.mmd` sincronizados con el código (v4.7.0) y título de `hexagonal-auth.mmd` actualizado.

### Changed
- refactor(auth): El puerto `UsuarioAuthRepository` reemplaza `save(UsuarioAuth)` por los updates dirigidos `updateLastLog(userId, lastLog)` (toca solo la columna `last_log`) y `updateCredentials(userId, password, nombre)` (UPDATE por dirty checking sobre la entidad managed; `nombre` solo si viene no nulo), implementados en `JpaUsuarioAuthRepositoryAdapter` con `@Transactional`. `LoginUseCaseImpl` y `ChangePasswordUseCaseImpl` usan estos métodos y devuelven el dominio en memoria, evitando el merge de fila completa que podía pisar columnas no modeladas; `UsuarioAuthMapper` elimina `toEntity` y su `toDomainModel` pasa a builder con los campos nuevos. Sin cambio en los contratos REST de `auth`.
- fix(usuarios/usuario): `PUT /usuario/{userId}` ahora es estricto: el controlador valida `@Valid` y `UsuarioRequest` exige `@NotNull` en `login`, `password`, `nombre`, `geograficaId`, `activo` y los cinco flags `Byte` (un payload parcial que antes se completaba implícitamente con `0`/`1` ahora responde 400). En correspondencia, `UpdateUsuarioUseCaseImpl` elimina los defaults `Objects.requireNonNullElse` y `JpaUsuarioRepositoryAdapter.save` actualiza vía entidad managed + `UsuarioMapper.updateEntity` con la regla "flag nulo = no se toca", preservando las columnas que el dominio no modela.
- docs: `hexagonal-usuario.mmd` (v4.5.0→v4.7.0), `hexagonal-claseChequera.mmd` (v3.39.0→v4.7.0, firmas reales del puerto `findAllByPosgrado`/`findAllByCurso`/`findAllByTitulo`/`findAllByTramite` + `findByClaseChequeraId` y `ClaseChequeraService.findById`) y `hexagonal-usuarioChequeraFacultad.mmd` (v4.5.0→v4.7.0) reflejan el código actual.

> Basado en `git diff HEAD` (staged: 84 archivos, +2057/−55 líneas) y `git diff 8554ba4..HEAD` (commit `af4a00a`: 18 archivos, +650 líneas, slice `usuarioChequeraClaseChequera`), el código Java real de `UsuarioChequeraGeograficaController`/`Service`/casos de uso, `CreateUsuarioChequeraClaseChequeraUseCaseImpl`, `CreateUsuarioChequeraFacultadUseCaseImpl`, `FindUsuariosBySearchUseCaseImpl`, `GetUsuarioByIdUseCaseImpl`, `JpaUsuarioRepositoryAdapter`, `UsuarioMapper`, `JpaUsuarioAuthRepositoryAdapter`, `LoginUseCaseImpl`, `ChangePasswordUseCaseImpl`, los DTOs y las pruebas nuevas, y `pom.xml` (versión `4.6.0` → `4.7.0`). Todos los endpoints REST son nuevos o aditivos (ninguno se elimina); los cambios rupturistas quedan en puertos internos de Java (`UsuarioAuthRepository`) y en el endurecimiento validable de `UsuarioRequest`, que se libera como minor siguiendo el criterio de releases anteriores del repo (`4.5.0`, `4.3.0`). Nota de despliegue (`ddl-auto: none`): requiere la tabla `usuario_chequera_geografica` (con única `userId+geograficaId`), las columnas `administrador` y `usuarioExterno` en `usuario`, y que la restricción única `uk_usuario_clase_chequera` exista en `usuario_chequera_clase_chequera`.

## [4.6.0] - 2026-09-24
### Added
- feat(chequera/chequeraSerie): Nuevo endpoint paginado `GET /chequeraserie/usuario/{userId}/lectivo/{lectivoId}` (alias `/api/tesoreria/core/chequeraSerie/...`) con las chequeras de las facultades asignadas al usuario. `ChequerasPorUsuarioService` resuelve las facultades vía `UsuarioChequeraFacultadService`, admite el filtro opcional de alumno (`personaId` + `documentoId`, ambos o ninguno; 400 si el filtro o cualquier parámetro es inválido), pagina (por defecto 20, máximo 100, orden `chequeraId DESC`) y calcula la deuda vencida de cada chequera con `CalculateDeudaUseCase`. El contrato `ChequeraEstadoUsuarioPageResponse` (`content`, `totalElements`, `number`, `size`, `totalPages`) contiene `ChequeraEstadoUsuarioResponse` con `titular` ("Apellido, Nombre"), nombres de facultad/tipo de chequera, `becaPorcentaje`, `importeDeuda`, `cuotasDeuda`, `estadoDeuda` (`CON_DEUDA_VENCIDA`/`SIN_DEUDA_VENCIDA`) y flags `asentado`/`enviado`/`retenida`.
- feat(chequera/chequeraSerie): Nuevas firmas paginadas en el puerto `ChequeraSerieRepository` (`findAllByLectivoIdAndFacultadIdIn` y `findAllByLectivoIdAndFacultadIdInAndPersonaIdAndDocumentoId`, ambas `Page<ChequeraSerie>`) implementadas por `JpaChequeraSerieRepository`/`JpaChequeraSerieRepositoryAdapter`, y nuevo método `ChequeraSerieMapper.toEstadoUsuarioDomain` que carga solo los nombres de `facultad`/`tipoChequera`/`persona` y normaliza `becaPorcentaje` nulo a `0`.
- feat(chequera/chequeraSerie): `becaPorcentaje` se expone en el estado JSON como fracción (`0.5` = 50%, documentado con `@Schema`) y en el PDF de estado como "Porcentaje de beca" (`movePointRight(2).stripTrailingZeros()` con `null` tratado como `0`).
- feat(chequera): Nuevo endpoint `GET /chequera/generateEstadoPdf/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}/{debitoTipoId}` que genera y descarga el PDF "Estado de Chequera" (`estado-chequera.pdf`) vía `FormulariosToPdfService.generateEstadoChequeraPdf`: encabezado con logo y título (sin línea de acento), datos del titular (titular, tipo de chequera, arancel, lectivo, porcentaje de beca, tipo de impresión), bloques de producto (Matrícula primero y luego Arancel) con columna del primer vencimiento contractual (`vencimiento1` en `dd/MM/yyyy`), planilla de débitos con su vencimiento y leyenda "NO VALIDO COMO COMPROBANTE DE PAGO"; responde 500 si la generación falla.
- feat(legacy/tipoImpresion): Nuevos modelo `TipoImpresion` (tabla `tipoimpresion`, columnas `tim_id`/`tim_nombre`), `TipoImpresionRepository.findByTipoImpresionId`, `TipoImpresionService` y `TipoImpresionException` para resolver el tipo de impresión en el encabezado del estado PDF.
- feat(personas/persona): Nuevo endpoint `GET /persona/sugerencias/usuario/{userId}?q=&limite=8` (alias `/api/tesoreria/core/persona/...`) con sugerencias de personas que tienen chequeras en las facultades asignadas al usuario. `PersonaSugerenciaService` valida `userId > 0`, `q` de hasta 120 caracteres con al menos 3 alfanuméricos y `limite` 1..20 (400 si es inválido) y divide `q` en términos (espacio o coma) que deben coincidir todos (AND). `JdbcPersonaSugerenciaRepositoryAdapter` consulta `persona`/`documento` con `EXISTS` sobre `chequera_serie` unido a `usuario_chequera_facultad` por `facultad_id = chs_fac_id`, `LIKE ... ESCAPE '!'` con `%`/`_` escapados y ranking que prioriza apellidos que empiezan con el primer término y luego los que lo contienen como palabra. Nuevo puerto de salida `PersonaSugerenciaRepository`, registro de dominio `PersonaSugerencia` y DTO `PersonaSugerenciaResponse`.
- feat(auth): Nuevo puerto de entrada `ChangePasswordUseCase` e `ChangePasswordUseCaseImpl` con validaciones en orden: clave nueva obligatoria ("ERROR: Falta CLAVE . . ."), coincidencia con `reClaveNueva` si viene ("ERROR: Claves NO Coinciden"), resolución del usuario por `userId` y luego `login` ("ERROR: Usuario NO Encontrado"), bloqueo de cuentas cuyo login empieza con "admin" ("ERROR: NO se puede Cambiar ESTA Clave"), verificación de la clave anterior con SHA-256 ("ERROR: Usuario NO Autenticado") y rechazo de claves ya usadas por otro usuario ("ERROR: Clave NO Válida"); al éxito actualiza el hash y el `nombre` opcional y persiste vía `UsuarioAuthRepository.save`. Expuesto en `POST /api/tesoreria/core/auth/change-password` con `ChangePasswordRequest` (`currentPassword`/`newPassword` con `@NotBlank`), errores de validación → 400.
- feat(auth): Nuevo endpoint `GET /api/tesoreria/core/auth/me/{userId}` que devuelve el `LoginResponse` del usuario (404 si no existe), soportado por `AuthService.findById` y el nuevo método del puerto `UsuarioAuthRepository.findById` implementado en `JpaUsuarioAuthRepositoryAdapter`.
- test: Nuevas pruebas `ChangePasswordUseCaseImplTest`, `AuthControllerTest`, `ChequerasPorUsuarioServiceTest`, `ChequeraSerieUsuarioControllerTest`, `JpaChequeraSerieUsuarioQueryTest`, `FormulariosToPdfServiceGenerateEstadoChequeraPdfTest` y `TipoImpresionServiceTest`; `AuthDtoMapperTest` extiende la cobertura al campo `login`.
- test/infra: Nuevo perfil Maven `it` (failsafe, `mvn -Pit verify`) que ejecuta los `*IT` (`ChequerasPorUsuarioIT`, `PersonaSugerenciasIT`) contra MySQL de solo lectura vía `application-it.yml` (`ddl-auto: none`, Consul/Kafka/mail deshabilitados, variables `IT_DB_*`); el README documenta su uso con un archivo `.env` ignorado por Git.
- feat(docs): Diagramas `hexagonal-auth.mmd`, `hexagonal-chequeraSerie.mmd` y `hexagonal-persona.mmd` sincronizados con el código (v4.6.0) y registro de `docs/README.md` actualizado.

### Changed
- feat(auth): `LoginResponse` incorpora el campo aditivo `login`, mapeado por `AuthDtoMapper` desde `UsuarioAuth`; `LoginRequest` añade `@NoArgsConstructor`/`@AllArgsConstructor` (el contrato JSON de `/auth` no cambia; los constructores habilitan `new LoginRequest(login, password)` en pruebas).
- fix(chequera): El encabezado del estado PDF elimina la línea de acento entre el logo/título y los datos del titular.
- chore(test): `src/test/resources/application.yml` reemplaza la contraseña SMTP hardcodeada por el placeholder `unused-test-password`.
- chore: `.gitignore` añade `/.conductor/`, `/.context/` y `/.env`.

> Basado en `git diff b3528dc..HEAD` (32 archivos, +1761/−4 líneas: PRs #378, #379 y #380 posteriores a v4.5.0), `git diff HEAD` (staged: 13 archivos, +404 líneas, slice `auth`), el código Java real de `ChequerasPorUsuarioService`, `PersonaSugerenciaService`/`JdbcPersonaSugerenciaRepositoryAdapter`, `FormulariosToPdfService.generateEstadoChequeraPdf`, `TipoImpresion`, `ChangePasswordUseCaseImpl`, los DTOs y pruebas, y `pom.xml` (versión `4.5.0` → `4.6.0`). Todos los cambios son endpoints, puertos, contratos JSON aditivos y capacidades nuevas sin ruptura ni eliminación de APIs públicas existentes (el `login` de `LoginResponse` es aditivo y `estadoDeuda`/`becaPorcentaje` aparecen solo en el nuevo DTO); corresponde un incremento minor de SemVer.

## [4.5.0] - 2026-09-23
### Added
- feat(usuarios/usuarioChequeraFacultad): Nuevo slice hexagonal `usuarioChequeraFacultad` migrado desde el legacy (`core/model`, `core/repository`, `core/service`, `core/controller`): modelo de dominio `UsuarioChequeraFacultad` (con `usuario` y `facultad` enriquecidos), puerto de entrada `GetUsuarioChequeraFacultadesByUserIdUseCase`, puerto de salida `UsuarioChequeraFacultadRepository`, `UsuarioChequeraFacultadService`, `UsuarioChequeraFacultadException`, entidad `UsuarioChequeraFacultadEntity` (misma tabla `usuario_chequera_facultad`, ahora con `@Table(name = ...)` explícito), adaptador `JpaUsuarioChequeraFacultadRepositoryAdapter`, repositorio Spring Data con `findAllByUserId`, mappers de persistencia y web, DTO `UsuarioChequeraFacultadResponse` y controlador REST `GET /api/tesoreria/core/usuarioChequeraFacultad/user/{userId}` (URL idéntica a la del controller legacy eliminado).
- feat(docs): Nuevo diagrama Mermaid `hexagonal-usuarioChequeraFacultad.mmd` y registro en el visor de documentación (`docs/script.js`, `docs/index.html`, `docs/README.md`).

### Changed
- refactor(usuarios/usuario): Reubicación del slice `usuario` de `hexagonal/usuario/` a `hexagonal/usuarios/usuario/` (movimiento de paquete sin cambios de comportamiento; rutas REST `/usuario` y `/api/tesoreria/core/usuario` y sus contratos permanecen intactos).
- refactor(legacy): Eliminación de `core/controller/UsuarioChequeraFacultadController`, `core/service/UsuarioChequeraFacultadService`, `core/repository/UsuarioChequeraFacultadRepository` y `core/model/UsuarioChequeraFacultad`, reemplazados por el nuevo slice hexagonal.
- refactor(auth): `UsuarioAuthMapper` y `JpaUsuarioAuthRepositoryAdapter` actualizan sus imports a `UsuarioEntity`/`JpaUsuarioRepository` en el nuevo paquete `hexagonal/usuarios/usuario/` (sin cambio de lógica).
- refactor(usuarioChequeraFacultad): La respuesta de `GET /api/tesoreria/core/usuarioChequeraFacultad/user/{userId}` se serializa ahora vía DTO: mantiene `usuarioChequeraFacultadId`, `userId`, `facultadId`, `created`, `updated`, `usuario` y `facultad`, pero `usuario` pasa a `UsuarioResponse` (ya no expone `password`) y `facultad` a `FacultadResponse` (campos idénticos a la entidad).
- docs: `hexagonal-usuario.mmd` sincronizado con el nuevo paquete `usuarios/usuario` (v4.5.0).

> Basado en `git diff HEAD` (staged: 49 archivos, +367/−168 líneas), el código Java del nuevo slice y las comparaciones de contenido de los archivos renombrados (solo cambios de paquete/import; la entidad conserva la misma tabla y el endpoint conserva la misma URL), `docs/script.js`/`docs/index.html` como pipeline explícito de diagramas, y `pom.xml` (versión `4.4.1` → `4.5.0`). La incorporación de un slice hexagonal nuevo con capa DTO corresponde a un incremento minor de SemVer (mismo patrón de las migraciones legacy→hexagonal `3.35.0`/`3.36.0`); la única diferencia observable en el payload es la exclusión de `password` en el usuario anidado, coherente con el contrato de `UsuarioResponse`.

## [4.4.1] - 2026-09-16
### Changed
- fix(personas/persona): Invariante de dominio para los números de documento: `numeroPrefijo`/`numeroPosfijo` no admiten `null`; `Persona.numeroOrEmpty` representa el valor ausente como cadena vacía y `SavePersonaUseCaseImpl.normalizarNumeros` lo aplica en `create` y `update` (valores nulos se persisten como `""`, los valores con contenido se conservan intactos).
- refactor(personas/persona): `Persona` implementa `Jsonifyable` y elimina su método `jsonify()` local en favor del método default de la interfaz (comportamiento idéntico: `Jsonifier.builder(this).build()`).
- test: Nuevas pruebas en `SavePersonaUseCaseImplTest` que cubren `create` y `update` con `numeroPrefijo`/`numeroPosfijo` nulos (se guardan vacíos) y con valor (se conservan).

> Basado en `git diff HEAD` (unstaged: `Persona.java`, `SavePersonaUseCaseImpl.java`, `SavePersonaUseCaseImplTest.java`) y `pom.xml` (versión `4.4.0` → `4.4.1`). No hay endpoints nuevos ni cambios de contrato REST ni de firmas de casos de uso; la normalización nulo→cadena vacía y la adopción de `Jsonifyable` son correcciones de comportamiento interno y refactors sin capacidad pública nueva, por lo que corresponde un incremento patch de SemVer.

## [4.4.0] - 2026-09-14
### Added
- feat(personas/persona): Nuevos campos `numeroPrefijo`, `numeroPosfijo` y `guaraniPersona` en `Persona`, `PersonaEntity`, `PersonaKey`, `PersonaKeyEntity` y los DTOs REST `PersonaRequest`/`PersonaResponse`, propagados por `PersonaMapper`, `PersonaKeyMapper` y `PersonaDtoMapper`; `PersonaEntity` pasa a construirse con `@Builder` en `PersonaMapper.toEntity`.
- feat(personas/persona): Nuevo `PersonaNombresNormalizer` (dominio) que normaliza `apellido` a mayúsculas completas (admite compuestos: "DE LA CRUZ") y `nombre` con iniciales en mayúscula por palabra separada por espacio o guión ("Juan Pablo", "María-Eugenia"), Unicode-aware y colapsando espacios múltiples; `SavePersonaUseCaseImpl` lo aplica en `create` y `update`.
- feat(guarani/alumnoGuarani): `PersonaGuarani` acepta `numeroPrefijo`/`numeroPosfijo`; `CreatePersonalesUseCaseImpl` persiste prefijo/posfijo y el id de Guarani (`guaraniPersona`) al crear la persona desde el payload de alumno.
- feat(guarani/alumnoGuarani): `CreatePersonalesUseCaseImpl` sincroniza con Guarani los datos pendientes de personas ya existentes (`numeroPrefijo`/`numeroPosfijo`/`guaraniPersona`) y de domicilios existentes (emails, teléfonos, observaciones), únicamente cuando el valor local está vacío.
- feat(guarani/alumnoGuarani): Extracción de datos de contacto por tipo de contacto Guarani: `MP` → `emailPersonal`, `MI` → `emailInstitucional` (con fallback a cualquier correo no-MI y a `emailTemporal`), teléfonos `C` → `movil`, `TF` → `telefono`, `TL` → `laboral` con formato `(codigoArea) numero`, fallback de números no clasificados y `otrosContactos` agregados a `observaciones` separados por `" | "`, todos limitados a 100 caracteres; se persisten al crear el domicilio.
- test: Nuevas pruebas `PersonaNombresNormalizerTest`, `SavePersonaUseCaseImplTest`, `CreatePersonalesUseCaseImplTest` (creación, sincronización, extracción de contactos y validación de documento) y `PersonaDtoMapperTest`; se extiende `PersonaKeyMapperTest` con los nuevos campos.
- feat(docs): Diagramas `hexagonal-persona.mmd` y `hexagonal-alumnoGuarani.mmd` sincronizados con el código (v4.4.0).

### Changed
- fix(chequera/chequeraSerie): `GET /chequeraserie/preuniversitario/guarani/lectivo/{lectivoId}/nroDocumento/{nroDocumento}/...` extrae la parte numérica de `nroDocumento` antes de construir el `BigDecimal` y responde 404 si carece de dígitos, en lugar de propagar un error de parseo por prefijos/posfijos incrustados.
- fix(guarani/alumnoGuarani): `CreatePersonalesUseCaseImpl` valida que `nroDocumento` sea numérico y retorna `result=false` con log de error si el cliente envía caracteres no dígitos, exigiendo prefijo/posfijo por separado.
- refactor(personas/persona): `PersonaEntity` e `PersonaKeyEntity` implementan `Jsonifyable` (eliminando `jsonify()` local en `PersonaEntity`); `PersonaKeyEntity` migra de `@Data` a `@Getter/@Setter` preservando `@AllArgsConstructor`/`@NoArgsConstructor`.
- chore: `SpoterService` adapta la construcción de `Persona` legacy al nuevo constructor de 14 argumentos.

> Basado en `git diff HEAD` (staged: `Persona.java`, `PersonaKey.java`, `PersonaNombresNormalizer.java`, `SavePersonaUseCaseImpl.java`, `PersonaEntity.java`, `PersonaKeyEntity.java`, `PersonaMapper.java`, `PersonaKeyMapper.java`, `PersonaRequest.java`, `PersonaResponse.java`, `PersonaDtoMapper.java`, `PersonaGuarani.java`, `CreatePersonalesUseCaseImpl.java`, `ChequeraSerieController.java`, `SpoterService.java` y las pruebas nuevas), el código Java y `pom.xml` (versión `4.3.1` → `4.4.0`). Las adiciones a los DTOs REST y los campos del payload de Guarani son aditivas y backward-compatible; la normalización de nombres y la sincronización Guarani son capacidades nuevas sin ruptura de contrato, por lo que corresponde un incremento minor de SemVer. Nota de despliegue: los nuevos campos requieren las columnas correspondientes en `persona` y las vistas `vw_persona_key`/buscadores que la base exponga.

## [4.3.1] - 2026-09-08
### Changed
- fix(chequera/politicaArancelaria): `RecalculateCuotaByUniqueIndexUseCaseImpl.resolveImporteReferencia` usa ahora `cuotaReferencia.getImporte1()` (importe original de la cuota de referencia) como importe base, en lugar de `getImporte3()` (importe vigente tras recalculos previos), evitando que ajustes anteriores arrastren e inflen el importe recalculado de la cuota vencida.

> Basado en `git diff HEAD` (staged: `RecalculateCuotaByUniqueIndexUseCaseImpl.java`) y `pom.xml` (versión `4.3.0` → `4.3.1`). No hay cambios de contrato REST ni de firmas de casos de uso; la corrección se limita a la resolución interna del importe de referencia y corresponde a un incremento patch de SemVer.

## [4.3.0] - 2026-09-02
### Added
- feat(chequera/chequeraSerie): La consulta de chequeras incompletas ahora filtra por clase de chequera. El endpoint `GET /chequeraserie/incompletas/{lectivoId}/{facultadId}/{geograficaId}` pasa a requerir el segmento adicional `clase/{claseChequeraId}`, y el nuevo parámetro se propaga por `GetChequeraSerieIncompletasUseCase`, `GetChequeraSerieIncompletasUseCaseImpl`, `ChequeraSerieService.findAllIncompletas` y `ChequeraSerieController.findAllIncompletas`.
  - `ChequeraIncompletaService` expone `findAllByLectivoIdAndFacultadIdAndGeograficaIdAndClaseChequeraId` en lugar del método anterior de tres parámetros.
  - `ChequeraIncompletaRepository` añade la consulta derivada `findAllByLectivoIdAndFacultadIdAndGeograficaIdAndTipoChequeraClaseChequeraId`, resolviendo la clase a través de la asociación `tipoChequera` de la vista `vw_chequera_incompleta`; se conserva el ordenamiento por `persona.apellido` y `persona.nombre`.
- feat(docs): Diagrama `hexagonal-chequeraSerie.mmd` sincronizado con el código (v4.3.0): el bloque `ChequeraSerieRepository` reemplaza métodos inexistentes (`findIncompletas`, `findAltas`, etc.) por las firmas reales del puerto; se corrigen las relaciones `uses` de `GetChequeraSerieAltasUseCaseImpl` (`ChequeraSerieAltaService`/`ChequeraSerieAltaFullService`), `GetChequeraSerieByCbuOrVisaUseCaseImpl` (`DebitoService`/`ChequeraKeyService`) y `GetChequeraSerieIncompletasUseCaseImpl` (`ChequeraIncompletaService`); nuevo namespace `view` con `ChequeraIncompletaService`, `ChequeraIncompletaRepository` y `ChequeraIncompleta`.

> Basado en `git diff HEAD` (staged: `ChequeraSerieService.java`, `GetChequeraSerieIncompletasUseCaseImpl.java`, `GetChequeraSerieIncompletasUseCase.java`, `ChequeraSerieController.java`, `ChequeraIncompleta.java`, `ChequeraIncompletaRepository.java`, `ChequeraIncompletaService.java`), el código Java y `pom.xml` (versión `4.2.1` → `4.3.0`). La extensión del endpoint GET con un segmento de ruta adicional replica el patrón ya liberado como minor en `3.38.0` (`/plazo/{dias}`), por lo que corresponde un incremento minor de SemVer.

## [4.2.1] - 2026-08-30
### Changed
- fix(personas/domicilio): `CaptureDomicilioUseCaseImpl` ahora omite las facultades cuyo dato externo no incluye correos (`esCapturable`: `emailPersonal` o `emailInstitucional` no vacíos), evitando persistir domicilios vacíos y continuando con la siguiente facultad; retorna `0` si ninguna facultad devolvió datos capturables.
- refactor(personas/domicilio): `Domicilio` y `DomicilioEntity` implementan `Jsonifyable`, eliminando sus métodos `jsonify()` locales en favor del método default de la interfaz.
- fix(personas/domicilio): `DomicilioFacultadConsumer.findByUnique` lee la respuesta como texto crudo y la parsea con `ObjectMapper`, registrando el body recibido; una respuesta no parseable lanza `IllegalStateException` en lugar de propagar un error de deserialización opaco.
- feat(docs): Actualizado el diagrama `hexagonal-domicilio.mmd` (v4.2.1): `Domicilio`/`DomicilioEntity` implementan `Jsonifyable` y se corrigen las firmas de `capture` en `DomicilioService` y `DomicilioController`.

> Basado en `git diff HEAD` (staged: `DomicilioFacultadConsumer.java`, `CaptureDomicilioUseCaseImpl.java`, `Domicilio.java`, `JpaDomicilioRepositoryAdapter.java`, `DomicilioEntity.java`, `DomicilioController.java`) y `pom.xml` (versión `4.2.0` → `4.2.1`). No hay endpoints nuevos ni cambios de contrato REST; la validación de correos y el parseo defensivo son correcciones de comportamiento interno, correspondientes a un incremento patch de SemVer.

## [4.2.0] - 2026-08-29
### Added
- feat(chequera/chequeraSerie): `GET /chequeraserie/{chequeraId}` y `GET /chequeraserie/extended/{chequeraId}` ahora exponen `ultimoEnvio` con la fecha del último envío de impresión (ajustada a UTC-3) obtenida de `ChequeraImpresionCabeceraService`, en paridad con las consultas `unique` y `persona`.

### Changed
- chore(deps): Actualización de Spring Boot de 4.1.0 a 4.1.1
- chore(deps): Actualización de Spring Cloud de 2025.1.2 a 2025.1.3
- refactor(chequera/chequeraSerie): `ChequeraSerieEntity` implementa `Jsonifyable`, eliminando su método `jsonify()` local en favor del método default de la interfaz.

> Basado en `git diff HEAD` (staged: `pom.xml`, `GetChequeraSerieByIdUseCaseImpl.java`, `ChequeraSerieEntity.java`), el endpoint `ChequeraSerieController` y `pom.xml` (versión `4.1.1` → `4.2.0`). La exposición de `ultimoEnvio` en respuestas existentes es backward-compatible y justifica un incremento minor de SemVer.

## [4.1.1] - 2026-08-17
### Changed
- fix(ci): Limitado el despliegue del servicio de develop a eventos `push` sobre la rama `develop`.
- feat(ci): Añadido workflow para verificar, construir, publicar y desplegar la imagen del servicio en staging.

> Basado en los workflows `.github/workflows/deploy-develop.yml` y `.github/workflows/deploy-staging.yml`, `git diff HEAD` y `pom.xml` (versión `4.1.0` → `4.1.1`). Los cambios son internos de CI/CD y no modifican contratos ni comportamiento de la API; corresponden a un incremento patch de SemVer.

## [4.1.0] - 2026-08-13
### Added
- feat(guarani/guaraniBeneficio): Añadida la consulta de beneficios por múltiples requisitos mediante `POST /api/tesoreria/core/guaraniBeneficio/requisitos`.
- feat(personas/legajo): Añadida la implementación hexagonal Java del módulo Legajo, con endpoints para consultar, crear y guardar legajos.
- test(chequera/chequeraSerie): Añadida una prueba para el flujo preuniversitario cuando no se pueden resolver las referencias requeridas.

### Changed
- refactor(chequera/chequeraSerie): Separada la resolución de datos, la gestión de legajos, la creación de detalles y las políticas del flujo de chequera preuniversitaria.
- refactor(personas/legajo): Migrado Legajo desde el modelo Kotlin y los componentes legacy a dominio, puertos, casos de uso, adaptador JPA y DTOs Java, conservando las rutas REST existentes.

> Basado en `git diff HEAD` (60 archivos modificados, +1312/-469 líneas), el código Java y los tests modificados, `git log` y `pom.xml` (versión `4.0.0` → `4.1.0`). La funcionalidad REST nueva y los refactors compatibles justifican un incremento minor de SemVer.

## [4.0.0] - 2026-08-11
### Added
- feat(guarani/alumno): Nuevo `PersonalesResultado` de dominio y DTO `PersonalesResponse` con `result`, `persona`, `domicilio` y `alumnoGuarani` para el alta de personales.
  - `CreatePersonalesUseCase` ahora retorna `PersonalesResultado` y `AlumnoGuaraniDtoMapper` expone `toPersonalesResponse`.

### Changed
- refactor(hexagonal): Reorganizados los módulos hexagonales bajo nuevos contextos, actualizando imports y consumidores (~200 archivos):
  - `contrato` y `cursoCargoContratado` → `hexagonal/contratos/`
  - `dependencia`, `facultad`, `geografica` y `ubicacion` → `hexagonal/dependencias/`
  - `domicilio` → `hexagonal/personas/`
  - Las rutas REST se mantienen intactas; el cambio es interno a los paquetes Java.
- breaking(guarani/alumno): `POST /api/tesoreria/core/guarani/alumno/create/personales` ahora responde `PersonalesResponse` (antes `Boolean`), incluyendo la persona y el domicilio creados.

### Removed
- breaking(guarani/alumno): Eliminado el endpoint `POST /api/tesoreria/core/guarani/alumno/desmarcar/enviadas` y el caso de uso `CheckAllPreuniversitarioWithoutChequera` que lo respaldaba.

> Basado en `git diff HEAD` (239 archivos, +715/−759 líneas), `git log`, el código Java/Kotlin modificado y `pom.xml` (versión `3.51.0` → `4.0.0`). La eliminación de un endpoint público y el cambio de contrato de respuesta de `/create/personales` justifican un incremento major de SemVer.

## [3.51.0] - 2026-08-08
### Added
- feat(auth): Añadido `geograficaId` a `LoginResponse` y completado su mapeo desde `UsuarioAuth`, permitiendo a los clientes identificar la geográfica del usuario autenticado.
- test(auth): Añadidas pruebas para el mapeo completo, el dominio nulo y la geográfica no encontrada.

> Basado en `LoginResponse.java`, `AuthDtoMapper.java`, `AuthDtoMapperTest.java` y `pom.xml` (versión `3.50.1` → `3.51.0`). No se modificaron dependencias principales.

## [3.50.1] - 2026-08-06
### Fixed
- fix(personas/documento): Restaurada la ruta corta `/documento` junto con `/api/tesoreria/core/documento`, manteniendo ambas rutas para compatibilidad de clientes.

### Changed
- feat(docs): Sincronizado `docs/hexagonal-documento.mmd` con el caso de uso de búsqueda por `guaraniTipoDocumento`.

> Basado en el cambio local de `DocumentoController.java`, el historial de release `3.50.0` y `pom.xml`. No se modificaron dependencias principales.

## [3.50.0] - 2026-08-05
### Added
- feat(chequera/chequeraSerie): Nueva consulta de chequera preuniversitaria desde datos de Guaraní mediante `GET /chequeraSerie/preuniversitario/...`.
- feat(guarani/alumno): Nuevo endpoint `POST /api/tesoreria/core/guarani/alumno/create/personales`.
- feat(guarani/guaraniUbicacion): Nuevo caso de uso para consultar una ubicación por su identificador Guaraní.
- feat(personas/documento): Nuevo caso de uso y endpoint `GET /documento/guaraniTipoDocumento/{guaraniTipoDocumento}`.

### Changed
- refactor(personas): Reubicados los módulos Persona y Documento bajo `hexagonal/personas`, con actualización de imports, servicios, adaptadores, DTOs y controladores.
- refactor(chequera): Migrados a Java los DTOs de integración relacionados con ChequeraSerie.
- feat(docs): Actualizados los diagramas Mermaid de Persona, Documento, Facultad, AlumnoGuarani, GuaraniUbicacion y ChequeraSerie.

> Basado en `git diff HEAD`, `git log`, el código Java/Kotlin modificado y `pom.xml` (versión `3.49.0` → `3.50.0`). No se detectaron cambios de dependencias principales.

## [3.49.0] - 2026-08-04
### Added
- feat(chequera/tipoChequera): Añadida la búsqueda `POST /tipoChequera/search/{geograficaId}`.
  - Reutiliza las condiciones de búsqueda, filtra por `geograficaId`, ordena por nombre y limita la respuesta a 50 registros.
- feat(guarani/guaraniPropuestaTipoChequera): Enriquecida la respuesta con el objeto `tipoChequera` relacionado, incluyendo el mapeo de persistencia y DTO.
- feat(docs): Actualizados los diagramas Mermaid de TipoChequera y GuaraniPropuestaTipoChequera a `v3.49.0`.

### Changed
- chore(observability): Añadidos logs de depuración en la consulta de estado de tesorería y en la obtención de deuda de examen.

> Basado en `git diff HEAD`, `git log`, el código Java modificado y `pom.xml` (versión `3.48.0` → `3.49.0`).

## [3.48.0] - 2026-08-03
### Added
- feat(guarani/guaraniPropuestaTipoChequera): Nuevo módulo hexagonal con CRUD REST bajo `/api/tesoreria/core/guaraniPropuestaTipoChequera`.
  - Persistencia sobre `guarani_propuesta_tipo_chequera`, con restricción única para `propuestaGuarani` y `lectivoId`.
  - Consulta por propuesta y lectivo, creación, actualización y eliminación.
- feat(chequera/tipoChequera): Añadido `SearchTipoChequeraUseCase` para la búsqueda `POST /tipoChequera/search`.
  - La consulta usa `vw_tipo_chequera_search`, aplica las condiciones sobre `search`, ordena por `nombre` y limita a 50 resultados.
  - La respuesta se mapea a `TipoChequeraSearchResponse`, desacoplando la vista legacy de la API.
- feat(docs): Añadido `docs/hexagonal-guaraniPropuestaTipoChequera.mmd` y registrado en la documentación generada.

### Changed
- chore(deps): Actualizado MySQL Connector/J de `9.7.0` a `26.7.0`.
- chore(deps): Actualizado Springdoc OpenAPI de `3.0.3` a `3.1.0`.
- refactor(docs): Actualizado el diagrama `hexagonal-chequeraTipoChequera.mmd` con el caso de uso de búsqueda y sus adaptadores.

> Basado en `git diff HEAD`, `git log`, los archivos Java modificados y `pom.xml` (versión `3.47.0` → `3.48.0`).

## [3.47.0] - 2026-08-02
### Added
- feat(guarani/guaraniUbicacion): Nuevo módulo hexagonal con CRUD REST bajo `/api/tesoreria/core/guaraniUbicacion`.
  - Modelo de dominio, entidad JPA sobre `guarani_ubicacion`, repositorio, adaptadores, mappers, DTOs y excepción propios.
  - Endpoints para listar, consultar por ID, crear, actualizar y eliminar ubicaciones Guarani.
- feat(guarani/guaraniBeneficio): Nuevo listado completo mediante `GET /api/tesoreria/core/guaraniBeneficio/`.
- feat(facultad): Nuevo endpoint `GET /facultad/con-responsable-academica` y consulta por `guaraniResponsableAcademica` no nulo.
- refactor(persona): Migración de `PersonaKey`, su vista/repositorio y DTOs relacionados a paquetes hexagonales Java.
- test(persona): Añadidos tests para `PersonaKeyMapper` y reemplazo de DTOs Kotlin.
- feat(docs): Añadido `docs/hexagonal-guaraniUbicacion.mmd` y referencias en la documentación generada.

### Changed
- refactor(chequera): Sustituidos DTOs Kotlin de integración por implementaciones Java en infraestructura web.
- refactor(persona): Actualizados servicios, casos de uso y controladores para consumir los nuevos tipos hexagonales.
- fix(ci): El paginado de GitHub no falla cuando la respuesta no contiene cabecera `Link`.

> Basado en `git diff HEAD`, `git log`, los archivos Java modificados y `pom.xml` (versión `3.46.0` → `3.47.0`).

## [3.46.0] - 2026-07-31
### Added
- feat(extern/tesoreriaEstado): Nuevo módulo TesoreriaEstadoFacultad con arquitectura hexagonal completa bajo `hexagonal/extern/facultad/tesoreriaEstado/`
  - Modelo de dominio: `TesoreriaEstadoFacultad` con campos `tesoreriaEstadoId`, `facultadId`, `personaId`, `documentoId`, `deuda`, `manual`, `importado`, `observaciones`, `fechaTope`, `uuid` (defaults con `@Builder.Default`)
  - Puerto de entrada: `FindTesoreriaEstadoByUniqueUseCase` con metodo `findByUnique(Integer, BigDecimal, Integer) Optional~TesoreriaEstadoFacultad~`
  - Puerto de salida: `TesoreriaEstadoRepository` con metodo `findByUnique(Integer, BigDecimal, Integer)` (implementado por consumer REST)
  - Caso de uso: `FindTesoreriaEstadoByUniqueUseCaseImpl` con delegacion al repositorio
  - Servicio de aplicacion: `TesoreriaEstadoFacultadService` con delegacion al caso de uso y `TesoreriaEstadoException` si no existe
  - Consumer REST: `TesoreriaEstadoFacultadConsumer` que consulta `GET /tesoreriaEstado/unique/{facultadId}/{personaId}/{documentoId}` en el servicio de facultad (404 → `Optional.empty()`)
  - DTO: `TesoreriaEstadoFacultadResponse`, Mapper: `TesoreriaEstadoFacultadMapper` con null-safety en campos default
  - Tests: `FindTesoreriaEstadoByUniqueUseCaseImplTest`, `TesoreriaEstadoFacultadConsumerTest`, `TesoreriaEstadoFacultadMapperTest`
- feat(config): Nueva configuracion `RestClientConfig` con bean `RestClient` compartido (`JdkClientHttpRequestFactory` con read timeout de 15 segundos)
- feat(extern/resolver): Nuevo `FacultadUrlResolver` que resuelve la URL base (`http://apiserver:apiport`) a partir de `facultadId` consultando `GetFacultadByIdUseCase`
- feat(persona/deudaExamen): Integracion con `TesoreriaEstadoFacultadService` en `GetDeudaExamenUseCaseImpl`
  - Reemplaza el parche temporal `matriculaPagada = true` por analisis de habilitacion manual
  - Si `manual == 1` y `fechaTope` posterior a `fechaExamen - 1 dia`, autoriza rendir y marca `habilitadoTesoreria = true`
  - Fallback a `TesoreriaEstadoFacultad` por defecto (`tesoreriaEstadoId = 0`) cuando no existe registro en el servicio de facultad
- feat(docs): Nuevo diagrama Mermaid `hexagonal-tesoreriaEstado.mmd` registrado en pipeline `script.js` e `index.html`
- feat(docs): Actualizado diagrama `hexagonal-deudaExamen.mmd` con dependencia `TesoreriaEstadoFacultadService` (v3.46.0)

### Changed
- refactor(extern): 19 consumers `*FacultadConsumer` migrados a nueva firma `(Integer facultadId, ...)`
  - Eliminado parametro `(String server, Long port)`; la URL base ahora se resuelve via `FacultadUrlResolver`
  - `RestClient` inyectado por constructor (antes `RestClient.create()` estatico) y URI templates con placeholders
  - Afecta: AlumnoExamen, Baja, Carrera, Domicilio, InscripcionDetalle, Inscripcion, Legajo, Localidad, Persona, Plan, PreInscripcion, PreTurno, Provincia y consumers de vistas (InscriptoCurso, LegajoKey, PersonaKey, PreunivCarrera, PreunivMatricResumen, PreunivResumen)
- refactor(controller): Migracion de ~80 controladores de inyeccion `@Autowired` a constructor con `@RequiredArgsConstructor` y `ResponseEntity.ok()` en lugar de `new ResponseEntity<>(..., HttpStatus.OK)`
- refactor(service): Migracion de ~70 servicios a inyeccion por constructor con `@RequiredArgsConstructor`
- refactor(domicilio): `CaptureDomicilioUseCaseImpl` y `GetDomicilioWithPagadorUseCaseImpl` actualizados a la nueva firma de consumers; null-safety en `facultad.getApiserver()`
- refactor(facade): `SincronizeService` simplificado (eliminada resolucion manual de facultad antes de llamar a consumers)

> Basado en analisis profundo de `git diff --cached HEAD` (168 archivos modificados, +1280/-806 lineas, incluyendo nuevo modulo TesoreriaEstado, RestClientConfig, FacultadUrlResolver, refactor de 19 consumers y migracion a constructor injection) y `pom.xml` (version 3.44.0 → 3.46.0; la release 3.45.0 no actualizo la version del pom.xml).

## [3.45.0] - 2026-07-29
### Added
- feat(guarani/guaraniBeneficio): Nuevo modulo GuaraniBeneficio con arquitectura hexagonal completa bajo `hexagonal/guarani/guaraniBeneficio/`
  - Modelo de dominio: `GuaraniBeneficio` con campos `guaraniBeneficioId`, `requisito`, `porcentajeBeneficio` (BigDecimal default ZERO)
  - Puertos de entrada (3): `CreateGuaraniBeneficioUseCase`, `GetGuaraniBeneficioByRequisitoUseCase`, `UpdateGuaraniBeneficioByRequisitoUseCase`
  - Puerto de salida: `GuaraniBeneficioRepository` con metodos `findByRequisito(Integer)` y `save(GuaraniBeneficio)`
  - Casos de uso: `CreateGuaraniBeneficioUseCaseImpl`, `GetGuaraniBeneficioByRequisitoUseCaseImpl`, `UpdateGuaraniBeneficioByRequisitoUseCaseImpl`
  - Servicio de aplicacion: `GuaraniBeneficioService` con delegacion a los 3 casos de uso
  - Adaptador JPA: `JpaGuaraniBeneficioRepositoryAdapter` con mapeo dominio <-> entidad
  - Entidad JPA: `GuaraniBeneficioEntity` con `@Table(name = "guarani_beneficio")` y Lombok
  - Repositorio JPA: `JpaGuaraniBeneficioRepository` con consulta `findByRequisito(Integer)`
  - Mapper: `GuaraniBeneficioMapper` para conversion entidad <-> dominio
  - Controlador REST: `GuaraniBeneficioController` con 3 endpoints:
    - `GET /api/tesoreria/core/guaraniBeneficio/requisito/{requisito}`
    - `POST /api/tesoreria/core/guaraniBeneficio/`
    - `PUT /api/tesoreria/core/guaraniBeneficio/requisito/{requisito}`
  - DTOs: `GuaraniBeneficioRequest`, `GuaraniBeneficioResponse`
  - DTO Mapper: `GuaraniBeneficioDtoMapper` para conversion DTO <-> dominio
  - Excepcion: `GuaraniBeneficioException` con constructores por defecto y con `requisito`
- feat(persona/deudaExamen): Parche temporal en `GetDeudaExamenUseCaseImpl` forzando `matriculaPagada = true`
  - Cambio en `GetDeudaExamenUseCaseImpl` linea 68-69: asignacion forzada de `matriculaPagada = true`

### Changed
- fix(ci): Mejorado manejo de respuestas no-array en pipeline de generacion de documentacion (`generate-docs.yml`)
  - Validacion `jq -e 'type == "array"'` antes de concatenar paginacion de API
  - Log de warning y break en caso de error de autenticacion/rate-limit
  - Previene corrupcion del archivo JSON cuando la API retorna error en lugar de array
- feat(docs): Nuevo diagrama Mermaid `hexagonal-guaraniBeneficio.mmd` registrado en pipeline `script.js` e `index.html`

> Basado en analisis profundo de `git diff HEAD` (20 archivos modificados, +377/-1 lineas, incluyendo nuevo modulo GuaraniBeneficio, parche en DeudaExamen y mejora CI) y `pom.xml` (version 3.44.0 -> 3.45.0).

## [3.44.0] - 2026-07-23
### Added
- feat(persona/deudaExamen): Enriquecimiento del modelo de dominio `DeudaExamen` con nuevos campos `importeAdeudado` y `habilitadoTesoreria`
  - `DeudaExamen.importeAdeudado` (BigDecimal): acumula el total adeudado sumando `importe1` de cuotas no pagadas y matriculas pendientes
  - `DeudaExamen.habilitadoTesoreria` (Boolean): indica si la persona esta habilitada en tesoreria para rendir examen
  - `GetDeudaExamenUseCaseImpl`: nueva logica de acumulacion con Streams (`BigDecimal::add`) para cuotas y matriculas
  - `DeudaExamenResponse`: nuevos campos `importe_adeudado` y `habilitado_tesoreria` con `@JsonProperty`
  - `PersonaDtoMapper.toDeudaExamenResponse()`: mapeo de nuevos campos del dominio al DTO

### Changed
- refactor(docs): Actualizados diagramas Mermaid `hexagonal-persona.mmd` y `hexagonal-deudaExamen.mmd` con nuevos campos y version v3.44.0

> Basado en analisis profundo de `git diff HEAD` (4 archivos modificados, +29 lineas, incluyendo nuevos campos en modelo DeudaExamen, logica de acumulacion y mapeo DTO) y `pom.xml` (version 3.43.0 -> 3.44.0).

## [3.43.0] - 2026-07-23
### Added
- feat(setup): Nuevo modulo Setup con arquitectura hexagonal completa bajo `hexagonal/setup/`
  - Modelo de dominio: `Setup` con campos `setupId`, `cuotasPermitidas`, `cuentaHonorariosPagar`
  - Puerto de entrada: `GetLastSetupUseCase` con metodo `getLastSetup() Optional~Setup~`
  - Puerto de salida: `SetupRepository` con metodo `findLast() Optional~Setup~`
  - Caso de uso: `GetLastSetupUseCaseImpl` con implementacion completa
  - Servicio de aplicacion: `SetupService` con metodos `findLast()` y `findLastOrFail()`
  - Adaptador JPA: `JpaSetupRepositoryAdapter` con mapeo dominio <-> entidad
  - Entidad JPA: `SetupEntity` con anotaciones Lombok y `@Table(name = "setup")`
  - Repositorio JPA: `JpaSetupRepository` con `findTopByOrderBySetupIdDesc()`
  - Mapper: `SetupMapper` para conversion entidad <-> dominio
  - Controlador REST: `SetupController` con endpoint `GET /setup/last`
  - DTOs: `SetupResponse` con campos del modelo de dominio
  - DTO Mapper: `SetupDtoMapper` para conversion dominio -> DTO
  - Excepcion: `SetupException` con constructores por defecto y con `setupId`
- feat(deudaExamen): Nuevo modulo DeudaExamen bajo `hexagonal/persona/`
  - Modelo de dominio: `DeudaExamen` con campos `autorizadoRendir`, `matriculaPagada`, `cuotasAdeudadas`
  - Puerto de entrada: `GetDeudaExamenUseCase` con metodo `getDeudaExamenByFacultadAndPersona(Integer, BigDecimal, Integer, OffsetDateTime)`
  - Caso de uso: `GetDeudaExamenUseCaseImpl` que valida matricula y cuotas adeudadas contra configuracion de Setup
  - DTOs: `DeudaExamenResponse` con campos del modelo de dominio
  - DTO Mapper: `PersonaDtoMapper.toDeudaExamenResponse()` para conversion dominio -> DTO
  - Nuevo endpoint en `PersonaController`: `GET /persona/deudaExamen/facultad/{facultadId}/persona/{personaId}/{documentoId}/fecha/{fechaExamen}`
- feat(chequeraCuota): Nuevo caso de uso `FindAllDebidasByProductoUseCase` para filtrar cuotas deudas por producto
  - Nuevo puerto de entrada: `FindAllDebidasByProductoUseCase` con metodo `findAllDebidasByProducto(Integer, Integer, Long, Integer, Integer, OffsetDateTime)`
  - Nuevo caso de uso: `FindAllDebidasByProductoUseCaseImpl` que filtra cuotas por facultad, tipo chequera, serie, alternativa, producto y fecha de referencia
  - Nuevo metodo `findAllDebidasByProducto()` en `ChequeraCuotaService`
  - Nueva consulta Spring Data en `JpaChequeraCuotaRepository`: `findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndProductoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan`

### Changed
- refactor(chequeraCuota): Nuevo parametro `OffsetDateTime referencia` en `FindAllDebidasUseCase.findAllDebidas()`
  - Cambio de usar `OffsetDateTime.now()` internamente a recibir la fecha de referencia como parametro
  - `FindAllDebidasUseCaseImpl` actualizado para usar el parametro `referencia` en lugar de `OffsetDateTime.now()`
  - `ChequeraCuotaService.findAllDebidas()` actualizado con nuevo parametro
- refactor(chequeraSerie): Nuevo metodo `findAllByFacultadIdAndPersonaIdAndDocumentoId()` en `ChequeraSerieService`
  - Wrapper sobre `getChequeraSerieByFacultadUseCase.getAllByFacultad()` para consistencia de API
- refactor(mailChequera): Refactorizacion de `MailChequeraService.buildDeudaChequeraTexto()` 
  - Cambio de concatenacion de strings a `StringBuilder` para mejor rendimiento
  - Actualizado para usar `findAllDebidas()` con parametro `OffsetDateTime.now()`
- refactor(persona): Refactorizacion de `FindDeudoresByLectivoUseCaseImpl`
  - Actualizado para usar `findAllDebidas()` con parametro `OffsetDateTime.now()`
- refactor(persona): Simplificado import de `MercadoPagoCoreService` en `GetDeudaPersonaUseCaseImpl`
- refactor(docs): Actualizados diagramas Mermaid `hexagonal-persona.mmd` (v3.43.0) con nuevo endpoint DeudaExamen
- feat(docs): Nuevos diagramas Mermaid `hexagonal-setup.mmd` y `hexagonal-deudaExamen.mmd`
- feat(docs): Registrados diagramas `hexagonal-setup.mmd` y `hexagonal-deudaExamen.mmd` en pipeline `script.js`

### Removed
- Eliminacion de `Setup.kt` (Kotlin legacy) del paquete `core/kotlin/model/`
- Eliminacion de `SetupRepository.java` (legacy) del paquete `core/repository/`
- Eliminacion de `SetupService.java` (legacy) del paquete `core/service/`
- Eliminacion de `SetupController.java` (legacy) del paquete `core/controller/`
- Eliminacion de `SetupException.java` (legacy) del paquete `core/exception/`

> Basado en analisis profundo de `git diff HEAD` (40 archivos modificados, +493/-187 lineas, incluyendo nuevo modulo Setup hexagonal, modulo DeudaExamen, caso de uso FindAllDebidasByProducto y refactorizaciones) y `pom.xml` (version 3.42.0 -> 3.43.0).

## [3.42.1] - 2026-07-22
### Fixed
- fix(politicaArancelaria): Corregida lógica de `resolveImporteReferencia` en `RecalculateCuotaByUniqueIndexUseCaseImpl`
  - Antes retornaba `cuotaReferencia.getImporte3()` siempre que la cuota en revisión fuera mayor al importe base
  - Ahora retorna `cuotaEnRevision.getImporte3()` para preservar importes customizados por el usuario
- fix(politicaArancelaria): Nuevo try-catch `LectivoCuotaException` en `resolveCuotaReferencia`
  - Cuando `LectivoCuotaService.findCuotaByFecha()` no encuentra cuota de referencia, crea un `LectivoCuota` con importes en cero
  - Previene `LectivoCuotaException` no controlada al no existir cuota lectiva para la fecha

### Changed
- chore(politicaArancelaria): Añadidos 3 statements de debug logging en `RecalculateCuotaByUniqueIndexUseCaseImpl`
  - `log.debug` para cuota en revisión, cuota referencia e importe referencia

> Basado en análisis profundo de `git diff HEAD` (1 archivo staged, +13/-3 líneas) y `pom.xml` (versión 3.42.0, cambios de nivel patch sobre v3.42.0).

## [3.42.0] - 2026-07-22
### Added
- feat(lectivoCuota): Nuevo caso de uso `FindLectivoCuotaByFechaUseCase` para buscar cuotas por fecha de vencimiento
  - Nuevo puerto de entrada: `FindLectivoCuotaByFechaUseCase` con método `findCuotaByFecha(facultadId, lectivoId, tipoChequeraId, productoId, alternativaId, fecha)`
  - Nuevo caso de uso: `FindLectivoCuotaByFechaUseCaseImpl` que filtra cuotas por `vencimiento2 >= fecha` y `importe2 > 0`
  - Nuevo método `findCuotaByFecha(...)` en `LectivoCuotaService` con delegación al caso de uso
- feat(lectivoCuota): Enriquecimiento del modelo de dominio `LectivoCuota` con formato ISO 8601
  - Añadida anotación `@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXX")` a campos `vencimiento1`, `vencimiento2`, `vencimiento3`
- feat(lectivoCuota): Nuevo método `findByFacultadIdAndLectivoIdAndTipoChequeraIdAndProductoIdAndAlternativaId` en `LectivoCuotaRepository`
  - Implementación en `JpaLectivoCuotaRepositoryAdapter` con consulta derivada `Vencimiento2GreaterThanEqualAndImporte2GreaterThan`
- feat(politicaArancelaria): Refactorización de `RecalculateCuotaByUniqueIndexUseCaseImpl`
  - `resolveCuotaReferencia`: ahora busca fallback en `LectivoCuotaService.findCuotaByFecha()` cuando falla `ChequeraCuotaService.getCuotaActual()`
  - `findCuotaEnRevisionFromLectivo`: usa `findCuotaByFecha()` en lugar de `findByUniqueKey()` para mayor precisión temporal
  - Resolución de `ahora` (OffsetDateTime.now()) una sola vez y pasada por parámetro

### Fixed
- fix(lectivoCuota): Nuevo constructor de `LectivoCuotaException` para 6 parámetros + fecha

### Changed
- refactor(docs): Actualizados diagramas Mermaid `hexagonal-lectivoCuota.mmd` y `hexagonal-politicaArancelaria.mmd` con nuevo use case y dependencias

> Basado en análisis profundo de `git diff HEAD` (11 archivos modificados, +113/-30 líneas) y `pom.xml` (versión 3.41.0 → 3.42.0).

## [3.41.0] - 2026-07-21
### Added
- feat(lectivoCuota): Nuevo módulo LectivoCuota con arquitectura hexagonal completa bajo `hexagonal/chequera/lectivoCuota/`
  - Modelo de dominio: `LectivoCuota` con campos `lectivoCuotaId`, `facultadId`, `lectivoId`, `tipoChequeraId`, `productoId`, `alternativaId`, `cuotaId`, `mes`, `anho`, `vencimiento1`, `importe1`, `vencimiento2`, `importe2`, `vencimiento3`, `importe3`, `tramoId`
  - Puertos de entrada (3): `FindLectivoCuotaByUniqueKeyUseCase`, `GetLectivoCuotasByFacultadLectivoTipoUseCase`, `GetLectivoCuotasByTipoUseCase`
  - Puerto de salida: `LectivoCuotaRepository` con métodos de consulta por facultad/lectivo/tipo y por unique key
  - Casos de uso: `FindLectivoCuotaByUniqueKeyUseCaseImpl`, `GetLectivoCuotasByFacultadLectivoTipoUseCaseImpl`, `GetLectivoCuotasByTipoUseCaseImpl`
  - Servicio de aplicación: `LectivoCuotaService` con delegación a 3 casos de uso
  - Adaptador JPA: `JpaLectivoCuotaRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `LectivoCuotaEntity` (migrada desde `LectivoCuota.java` legacy) con `@Table(name = "lectivo_cuota")` y `@Builder`
  - Repositorio JPA: `JpaLectivoCuotaRepository` con 3 consultas Spring Data derivadas
  - Mapper: `LectivoCuotaMapper` para conversión entidad ↔ dominio con null-safety
  - Excepción: `LectivoCuotaException` con constructores para 0, 1, 3 y 6 parámetros
- feat(politicaArancelaria): Fallback a `LectivoCuota` en `RecalculateCuotaByUniqueIndexUseCaseImpl` cuando no encuentra `ChequeraCuota`
  - Nuevo flujo: si `chequeraCuotaService.findByUnique()` lanza `ChequeraCuotaException`, busca la cuota actual desde `LectivoCuotaService` usando el lectivo vigente
  - Nuevo método `buildChequeraCuotaFromLectivo()`: construye `ChequeraCuota` a partir de `LectivoCuota` con importes y vencimientos
  - Extracción de métodos privados: `findCuotaEnRevision()`, `resolveCuotaReferencia()`, `resolveImporteReferencia()`, `findCuotaEnRevisionFromLectivo()`

### Changed
- refactor(lectivoCuota): Migración de `LectivoCuota.java` (legacy `core/model/`) a `LectivoCuotaEntity.java` (hexagonal)
  - Modelo de dominio puro: `LectivoCuota` en `hexagonal/chequera/lectivoCuota/domain/model/` con Lombok `@Builder`
  - Eliminación de `serialVersionUID` y migración de `@Data` a `@Getter`/`@Setter`
  - `@Table(name = "lectivo_cuota")` añadido para mapeo explícito de tabla
- refactor(lectivoCuota): Eliminación de `LectivoCuotaRepository.java` (legacy `core/repository/`)
- refactor(lectivoCuota): Eliminación de `LectivoCuotaService.java` (legacy `core/service/`) con `@Autowired`
- refactor(preuniversitarioChequera): Actualizado import de `LectivoCuota` de `core.model` a `hexagonal.chequera.lectivoCuota.domain.model`
- refactor(spoter): Actualizado import de `LectivoCuota` de `core.model` a `hexagonal.chequera.lectivoCuota.domain.model`
- refactor(plantillaArancel): Cambio de `LectivoCuotaRepository` a `JpaLectivoCuotaRepository` y de `LectivoCuota` a `LectivoCuotaEntity`
- fix(chequeraCuotaException): Corregido mensaje de error con 7 parámetros a 6 (parámetro sobrante eliminado)
- fix(chequeraCuotaException): Eliminado `serialVersionUID` obsoleto

### Removed
- Eliminación de `LectivoCuota.java` (legacy) del paquete `core/model/`
- Eliminación de `LectivoCuotaRepository.java` (legacy) del paquete `core/repository/`
- Eliminación de `LectivoCuotaService.java` (legacy, 30 líneas) del paquete `core/service/`

> Basado en análisis profundo de `git diff HEAD` (21 archivos modificados, +383/-90 líneas, incluyendo nuevo módulo hexagonal LectivoCuota + refactorización de PoliticaArancelaria con fallback) y `pom.xml` (versión 3.40.0 → 3.41.0).

## [3.40.0] - 2026-07-20
### Added
- feat(chequeraPago): Enriquecimiento del modelo de dominio `ChequeraPago` con asociaciones a `TipoPago`, `Producto` y `ChequeraCuota`
  - Nuevos campos `TipoPago tipoPago`, `Producto producto`, `ChequeraCuota chequeraCuota` en el modelo de dominio `ChequeraPago`
  - `ChequeraPagoMapper`: inyecta `ProductoMapper` y `ChequeraCuotaMapper` para mapeo completo desde entidad JPA
  - `ChequeraPagoMapper.toDomain()`: mapea `tipoPago`, `producto` y `chequeraCuota` desde la entidad
  - `ChequeraPagoResponse`: expone los 3 objetos asociados en respuestas REST
  - `ChequeraPagoDtoMapper.toResponse()`: mapea las asociaciones del dominio al DTO

> Basado en análisis profundo de `git diff HEAD` (4 archivos staged, +21/-0 líneas, incluyendo enriquecimiento del modelo ChequeraPago con 3 asociaciones) y `pom.xml` (versión 3.38.0 → 3.40.0).

## [3.39.0] - 2026-07-20
### Added
- feat(claseChequera): Nuevo campo `tramite` (Byte) en el modelo de dominio `ClaseChequera`
  - `ClaseChequera.tramite`: campo para identificar chequeras de tipo trámite
  - `ClaseChequeraEntity.tramite`: persistencia con valor por defecto `0`
  - `ClaseChequeraRequest`/`ClaseChequeraResponse`: expone el campo en API REST
  - `ClaseChequeraMapper`: mapeo bidireccional del campo `tramite`
  - `ClaseChequeraDtoMapper`: mapeo del campo `tramite` en DTOs
- feat(claseChequera): Nuevo caso de uso `GetAllClaseChequeraByTramiteUseCase`
  - Nuevo puerto de entrada: `GetAllClaseChequeraByTramiteUseCase` con método `getAllClaseChequeraByTramite()`
  - Nuevo caso de uso: `GetAllClaseChequeraByTramiteUseCaseImpl` que filtra por `tramite = (byte) 1`
  - Nuevo método `findAllByTramite(Byte)` en `ClaseChequeraRepository`, `JpaClaseChequeraRepository` y `JpaClaseChequeraRepositoryAdapter`
  - Nuevo método `findAllByTramite()` en `ClaseChequeraService` con delegación al caso de uso
  - Nuevo endpoint: `GET /claseChequera/tramite` retorna todas las chequeras de tipo trámite

### Changed
- refactor(claseChequeraEntity): `ClaseChequeraEntity` implementa `Jsonifyable` en lugar de definir `jsonify()` manualmente
  - Eliminación del método `jsonify()` en `ClaseChequeraEntity` (ahora se hereda de la interfaz `Jsonifyable`)
  - Importación de `um.tesoreria.core.util.Jsonifyable`

### Fixed
- fix(docs): Registrado diagrama `hexagonal-politicaArancelaria.mmd` en pipeline `script.js` (faltaba en la lista de diagramas)

> Basado en análisis profundo de `git diff HEAD` (13 archivos staged, +66/-5 líneas, incluyendo nuevo campo tramite, caso de uso y endpoint en módulo ClaseChequera) y `pom.xml` (versión 3.38.0 → 3.39.0).

## [3.38.0] - 2026-07-19
### Added
- feat(chequeraCuota): Nuevo caso de uso `GetCuotaActualUseCase` para obtener la cuota vigente por fecha
  - Nuevo puerto de entrada: `GetCuotaActualUseCase` con método `getCuotaActual(Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, OffsetDateTime fechaActual)`
  - Nueva implementación: `GetCuotaActualUseCaseImpl` que filtra cuotas por vencimiento (`vencimiento1` o `vencimiento2` anterior a `fechaActual`) y resuelve `chequeraId` si es null
  - Dependencia cruzada con `ChequeraSerieService` para resolver `chequeraId` faltante
  - Nuevo endpoint en `ChequeraCuotaController`: `GET /chequeraCuota/cuotaActual/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{productoId}/{alternativaId}`
  - Nuevo método `getCuotaActual()` en `ChequeraCuotaService` con delegación al caso de uso y `ChequeraCuotaException` en caso de no encontrar cuota
  - Nuevo constructor `ChequeraCuotaException(facultadId, tipoChequeraId, chequeraSerieId, productoId, alternativaId)` para errores de búsqueda por 5 claves
- feat(politicaArancelaria): Nuevo parámetro `plazo` (días) en endpoint de recálculo de cuota
  - Endpoint actualizado: `GET /api/tesoreria/core/politicaArancelaria/recalculate/cuota/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{productoId}/{alternativaId}/{cuotaId}/plazo/{dias}`
  - Nuevo DTO `PoliticaArancelariaResponse` con 28 campos (chequeraCuota completa + importes originales)
  - Nuevo `PoliticaArancelariaDtoMapper` para conversión dominio `ChequeraCuota` → DTO
  - `RecalculateCuotaByUniqueIndexUseCaseImpl` refactorizado: compara `importe3` con cuota de referencia (`getCuotaActual`), actualiza `importe3` y `vencimiento3` con `plazo` días
  - `RecalculateCuotaByUniqueIndexUseCase` interface actualizada con parámetro `Integer plazo`
- feat(mercadoPago): Nuevos endpoints batch para gestión de contextos MercadoPago
  - `GET /mercadoPagoCore/makeContextsChequera/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}`: crea contextos MP para todas las cuotas pendientes de una chequera
  - `PUT /mercadoPagoCore/updateContexts`: actualiza una lista de contextos MP en batch
  - `MercadoPagoCoreService.makeContextsChequera()`: itera cuotas pendientes, valida disponibilidad, crea/actualiza contextos y retorna `List<UMPreferenceMPDto>`
  - `MercadoPagoCoreService.updateContexts()`: delega a `mercadoPagoContextService.saveAll()`
- feat(chequeraCuota): Enriquecimiento del `@EntityGraph` en `findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId`
  - Agregadas asociaciones anidadas: `tipoChequera.geografica`, `tipoChequera.claseChequera`, `chequeraSerie.facultad`, `chequeraSerie.tipoChequera`, `chequeraSerie.persona`, `chequeraSerie.domicilio`, `chequeraSerie.lectivo`, `chequeraSerie.arancelTipo`, `chequeraSerie.geografica`
  - Mejora rendimiento: evita `LazyInitializationException` en consultas que usan `findAllByChequeraAlternativa`

### Fixed
- fix(docs): Eliminación de namespaces vacíos en 20 diagramas Mermaid
  - Removidos bloques `namespace infrastructure { }` vacíos que causaban `Syntax Error` en Mermaid v10+
  - Afecta diagramas: alumnoGuarani, articulo, campanha, chequeraCuota, chequeraPago, chequeraProducto, chequeraSerie, chequeraTipoChequera, chequeraTotal, claseChequera, contrato, dependencia, documento, domicilio, facturaPendiente, facultad, lectivo, lectivoTotalImputacion, mercadoPagoContext, persona, reservaVacante, usuario
- fix(docs): Agregado sanitizador en `script.js` para eliminar namespaces vacíos al vuelo antes de renderizar
- fix(chequeraCuota): Comentado log verbose de `findAllByChequeraAlternativa` en `JpaChequeraCuotaRepositoryAdapter` (reducir ruido en logs de producción)

> Basado en análisis profundo de `git diff HEAD` (39 archivos staged, +284/-160 líneas, incluyendo nuevos use cases, endpoints batch MercadoPago, parámetro plazo en politicaArancelaria y limpieza de diagramas) y `pom.xml` (versión 3.37.0 → 3.38.0).

## [3.37.0] - 2026-07-17
### Added
- feat(chequeraPago): Nuevo módulo ChequeraPago con arquitectura hexagonal completa bajo `hexagonal/chequera/chequeraPago/`
  - Modelo de dominio: `ChequeraPago` con campos `chequeraPagoId`, `chequeraCuotaId`, `facultadId`, `tipoChequeraId`, `chequeraSerieId`, `productoId`, `alternativaId`, `cuotaId`, `orden`, `mes`, `anho`, `fecha`, `acreditacion`, `importe`, `path`, `archivo`, `observaciones`, `archivoBancoId`, `archivoBancoIdAcreditacion`, `verificador`, `tipoPagoId`, `idMercadoPago`, y método `getCuotaKey()`
  - Puertos de entrada (12): `CreateChequeraPagoUseCase`, `DeletePagosByChequeraUseCase`, `FindPagosByChequeraUseCase`, `FindPagosByCuotaUseCase`, `FindPagosByFacultadAndTipoChequeraAndLectivoUseCase`, `FindPagosByTipoPagoAndFechaAcreditacionUseCase`, `FindPagosByTipoPagoAndFechaPagoUseCase`, `FindPagosPendientesFacturaUseCase`, `GetChequeraPagoByIdMercadoPagoUseCase`, `GetChequeraPagoByIdUseCase`, `GetNextOrdenUseCase`, `IsPagadoUseCase`
  - Puerto de salida: `ChequeraPagoRepository` con 12 métodos de consulta, CRUD y eliminación
  - Servicio de aplicación: `ChequeraPagoService` con delegación a 12 casos de uso
  - Adaptador JPA: `JpaChequeraPagoRepositoryAdapter` con mapeo dominio ↔ entidad y lógica de auto-relleno de `chequeraCuotaId`
  - Entidad JPA: `ChequeraPagoEntity` con restricción única `(chp_fac_id, chp_tch_id, chp_chs_id, chp_pro_id, chp_alt_id, chp_cuo_id, chp_orden)` y relaciones `@OneToOne` a `TipoPago`, `ProductoEntity`, `ChequeraCuotaEntity`
  - Repositorio JPA: `JpaChequeraPagoRepository` con 9 consultas Spring Data derivadas
  - Mapper: `ChequeraPagoMapper` para conversión entidad ↔ dominio
  - Controlador REST: `ChequeraPagoController` con rutas `/chequeraPago` y `/api/tesoreria/core/chequeraPago`, 8 endpoints: `GET /pendientesFactura/{fechaPago}`, `GET /chequera/{facultadId}/{tipoChequeraId}/{chequeraSerieId}`, `GET /fecha/acreditacion/{tipoPagoId}/{fechaAcreditacion}`, `GET /fecha/pago/{tipoPagoId}/{fechaPago}`, `GET /pagos/facultad/{facultadId}/tipoChequera/{tipoChequeraId}/lectivo/{lectivoId}`, `GET /{chequeraPagoId}`, `POST /`, `GET /search/id/mercado/pago/{idMercadoPago}`
  - DTOs: `ChequeraPagoRequest` (6 campos `@NotNull`), `ChequeraPagoResponse`
  - DTO Mapper: `ChequeraPagoDtoMapper` para conversión DTO ↔ dominio
  - Excepción: `ChequeraPagoException` movida de `core/exception/` a `hexagonal/chequera/chequeraPago/application/exception/`
- feat(chequeraTotal): Nuevo módulo ChequeraTotal con arquitectura hexagonal completa bajo `hexagonal/chequera/chequeraTotal/`
  - Modelo de dominio: `ChequeraTotal` con campos `chequeraTotalId`, `facultadId`, `tipoChequeraId`, `chequeraSerieId`, `productoId`, `total`, `pagado`
  - Puertos de entrada (5): `CreateChequeraTotalUseCase`, `DeleteChequeraTotalUseCase`, `FindAllTotalByChequeraUseCase`, `FindByUniqueChequeraTotalUseCase`, `UpdateChequeraTotalUseCase`
  - Puerto de salida: `ChequeraTotalRepository` con 6 métodos de CRUD
  - Servicio de aplicación: `ChequeraTotalService` con delegación a 5 casos de uso
  - Adaptador JPA: `JpaChequeraTotalRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `ChequeraTotalEntity` con restricción única `(cht_fac_id, cht_tch_id, cht_chs_id, cht_pro_id)`
  - Repositorio JPA: `JpaChequeraTotalRepository` con 4 consultas Spring Data derivadas
  - Mapper: `ChequeraTotalMapper` para conversión entidad ↔ dominio
  - Controlador REST: `ChequeraTotalController` con ruta `/chequeratotal`, 1 endpoint: `GET /chequera/{facultadId}/{tipochequeraId}/{chequeraserieId}`
  - DTO: `ChequeraTotalResponse`
  - DTO Mapper: `ChequeraTotalDtoMapper` para conversión dominio → DTO
  - Excepción: `ChequeraTotalException` movida de `core/exception/` a `hexagonal/chequera/chequeraTotal/application/exception/`
- feat(politicaArancelaria): Nuevo módulo PoliticaArancelaria bajo `hexagonal/chequera/politicaArancelaria/`
  - Puerto de entrada: `RecalculateCuotaByUniqueIndexUseCase` con método `recalculateCuota()` que retorna `ChequeraCuota`
  - Servicio de aplicación: `PoliticaArancelariaService` con delegación al caso de uso
  - Caso de uso: `RecalculateCuotaByUniqueIndexUseCaseImpl` que delega a `ChequeraCuotaService.findByUnique()`
  - Controlador REST: `PoliticaArancelariaController` con ruta `/api/tesoreria/core/politicaArancelaria`, endpoint `GET /recalculate/cuota/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{productoId}/{alternativaId}/{cuotaId}`
  - Dependencia cross-module: `ChequeraCuotaService` del módulo `chequeraCuota`
- feat(docs): Nuevos diagramas Mermaid `hexagonal-chequeraPago.mmd`, `hexagonal-chequeraTotal.mmd`, `hexagonal-politicaArancelaria.mmd`

### Changed
- refactor(chequeraPago): Migración de `ChequeraPago.kt` (Kotlin legacy, 187 líneas) a `ChequeraPago.java` (dominio hexagonal)
  - Modelo de dominio puro: eliminación de anotaciones JPA y relaciones de persistencia del modelo de dominio
  - Builder pattern migrado de `ChequeraPago.Builder()` (manual) a Lombok `@Builder`
  - Método `getCuotaKey()` preservado como lógica de dominio
- refactor(chequeraTotal): Migración de `ChequeraTotal.java` (legacy `core/model/`) a `ChequeraTotal.java` (dominio hexagonal)
  - Modelo de dominio puro: eliminación de anotaciones JPA del modelo de dominio
  - Nuevo `@Data` + `@Builder` con Lombok para constructores
- refactor(lectivo): `Lectivo` y `LectivoEntity` implementan `Jsonifyable` en lugar de definir `jsonify()` manualmente
  - Eliminación de métodos `jsonify()` en `Lectivo.java` y `LectivoEntity.java`
  - Importación de `um.tesoreria.core.util.Jsonifyable`
- refactor(lectivo): `LectivoRequest` y `LectivoResponse` migrados de `@Data` a `@Getter`/`@Setter` para consistencia
- refactor(lectivo): Refactorizado method reference en `JpaLectivoRepositoryAdapter.findAllByPersona()` de lambda a `ChequeraSerieEntity::getLectivoId`
- refactor(facade): `ChequeraService` actualizado para usar nuevos servicios hexagonales `ChequeraPagoService` y `ChequeraTotalService`
  - Cambio de `chequeraPagoService.deleteAllByFacultadIdAndTipochequeraIdAndChequeraserieId()` a `chequeraPagoService.deleteByChequera()`
  - Cambio de `chequeraPagoService.findAllByChequera(..., chequeraCuotaService)` a `chequeraPagoService.findAllByChequera(...)` (sin dependencia explícita de ChequeraCuotaService)
- refactor(facade): `PagoService` actualizado para usar nuevos servicios hexagonales
  - Cambio de `ChequeraPago.Builder()` a `ChequeraPago.builder()` (Lombok)
  - Cambio de `chequeraPagoService.add(pago, chequeraCuotaService)` a `chequeraPagoService.create(pago)`
  - Cambio de `chequeraPagoService.isPagado(..., chequeraCuotaService)` a `chequeraPagoService.isPagado(...)`
- refactor(facade): `SpoterService` actualizado para usar `ChequeraTotal.builder()` en lugar de constructor manual `new ChequeraTotal(null, ...)`
- refactor(chequeraCuota): Eliminación de modelo `ChequeraPago` duplicado del paquete `chequeraCuota/domain/model/`
- refactor(chequeraCuota): Eliminación de `ChequeraCuotaMapper` legacy del paquete `chequeraCuota/infrastructure/persistence/mapper/`
- refactor(chequeraCuota): Renombrado de `FindAllByChequeraAlternativaUseCaseImpl` a `FindAllCuotasByChequeraUseCaseImpl`
- refactor(chequeraCuota): `ChequeraCuota` eliminado de imports innecesarios en múltiples casos de uso
- refactor(chequeraCuota): `ChequeraCuotaResponse` y `ChequeraCuotaRequest` migrados de `@Data` a `@Getter`/`@Setter`
- refactor(chequeraCuota): `ChequeraCuotaRepository` actualizado con firma `FindAllCuotasByChequeraUseCase`
- refactor(facturacionElectronica): `FacturacionElectronica.chequeraPago` cambiado de tipo `ChequeraPago` (Kotlin legacy) a `ChequeraPagoEntity` (hexagonal)
- refactor(chequeraPagoAsiento): `ChequeraPagoAsiento.chequeraPago` cambiado de tipo `ChequeraPago` (Kotlin legacy) a `ChequeraPagoEntity` (hexagonal)
- refactor(docs): Namespace restructuring en 20 diagramas Mermaid existentes (flattened nested namespaces para mejor compatibilidad con parsers Mermaid v10+)

### Removed
- Eliminación de `ChequeraPago.kt` (Kotlin legacy, 187 líneas) del paquete `core/kotlin/model/`
- Eliminación de `ChequeraPagoRepository.java` (legacy) del paquete `core/repository/`
- Eliminación de `ChequeraPagoService.java` (legacy, 188 líneas) del paquete `core/service/`
- Eliminación de `ChequeraPagoController.java` (legacy) del paquete `core/controller/`
- Eliminación de `ChequeraPagoException.java` (legacy) del paquete `core/exception/`
- Eliminación de `ChequeraTotalRepository.java` (legacy) del paquete `core/repository/`
- Eliminación de `ChequeraTotalService.java` (legacy, 66 líneas) del paquete `core/service/`
- Eliminación de `ChequeraTotalController.java` (legacy) del paquete `core/controller/`
- Eliminación de `ChequeraTotalException.java` (legacy) del paquete `core/exception/`
- Eliminación de `ChequeraCuotaMapper.java` legacy del paquete `chequeraCuota/infrastructure/persistence/mapper/`

> Basado en análisis profundo de `git diff HEAD` (104 archivos staged, +1927/-859 líneas, incluyendo migración de ChequeraPago y ChequeraTotal a arquitectura hexagonal + nuevo módulo PoliticaArancelaria + refactoring de Lectivo) y `pom.xml` (versión 3.36.0 → 3.37.0).

## [3.36.0] - 2026-07-17
### Added
- feat(compras/proveedorMovimiento): Nuevo módulo ProveedorMovimiento con arquitectura hexagonal completa bajo `hexagonal/compras/proveedorMovimiento/`
  - Modelo de dominio: `ProveedorMovimiento` con campos `proveedorMovimientoId`, `proveedorId`, `nombreBeneficiario`, `comprobanteId`, `fechaComprobante`, `fechaVencimiento`, `prefijo`, `numeroComprobante`, `netoSinDescuento`, `descuento`, `neto`, `importe`, `cancelado`, `fechaContable`, `ordenContable`, `concepto`, `fechaAnulacion`, `conCargo`, `solicitaFactura`, `geograficaId`
  - Asociaciones de dominio: `Comprobante`, `Proveedor`, `Geografica`, `List<ProveedorArticulo>`, `List<ProveedorPago>`
  - Puertos de entrada (13): `CreateProveedorMovimientoUseCase`, `UpdateProveedorMovimientoUseCase`, `DeleteProveedorMovimientoUseCase`, `GetProveedorMovimientoByIdUseCase`, `GetProveedorMovimientoByOrdenPagoUseCase`, `GetLastProveedorMovimientoByOrdenPagoUseCase`, `GetProveedorMovimientosByIdsUseCase`, `GetProveedorMovimientosByProveedorUseCase`, `GetProveedorMovimientosByComprobanteAndFechaRangeUseCase`, `GetProveedorMovimientosEliminablesUseCase`, `GetProveedorMovimientosAsignablesUseCase`, `GetProveedorMovimientosDisponiblesUseCase`, `GetProveedorMovimientoIdsForCostAdjustmentUseCase`
  - Puerto de salida: `ProveedorMovimientoRepository` con métodos CRUD y búsquedas complejas
  - Servicio de aplicación: `ProveedorMovimientoService` con delegación a 13 casos de uso
  - Adaptador JPA: `JpaProveedorMovimientoRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `ProveedorMovimientoEntity` con anotaciones Lombok
  - Repositorio JPA: `JpaProveedorMovimientoRepository` con consultas especializadas
  - Mapper: `ProveedorMovimientoMapper` para conversión entidad ↔ dominio
  - Controlador REST: `ProveedorMovimientoController` con endpoints `GET /proveedorMovimiento/eliminables/{ejercicioId}`, `GET /proveedorMovimiento/asignables/{proveedorId}/{desde}/{hasta}/{geograficaId}/{todos}`, `GET /proveedorMovimiento/{proveedorMovimientoId}`, `GET /proveedorMovimiento/ordenPago/{prefijo}/{numeroComprobante}`, `GET /proveedorMovimiento/lastOrdenPago/{prefijo}`, `POST /proveedorMovimiento/`
  - DTOs: `ProveedorMovimientoRequest`, `ProveedorMovimientoResponse`
  - DTO Mapper: `ProveedorMovimientoDtoMapper` para conversión DTO ↔ dominio
  - Excepción: `ProveedorMovimientoException` movida de `core/exception/` a `hexagonal/compras/proveedorMovimiento/application/exception/`
- feat(compras/comprobante): Nuevo módulo Comprobante con arquitectura hexagonal completa bajo `hexagonal/comprobante/`
  - Modelo de dominio: `Comprobante` con campos `comprobanteId`, `descripcion`, `tipoTransaccionId`, `ordenPago`, `aplicaPendiente`, `cuentaCorriente`, `debita`, `diasVigencia`, `facturacionElectronica`, `comprobanteAfipId`, `puntoVenta`, `letraComprobante`
  - Puertos de entrada (6): `GetAllComprobantesUseCase`, `GetAllComprobantesByOrdenPagoUseCase`, `GetAllComprobantesByTipoTransaccionIdUseCase`, `GetAllComprobantesByOrdenPagoAndTipoTransaccionIdUseCase`, `GetComprobanteByTipoTransaccionIdUseCase`, `GetComprobanteByIdUseCase`
  - Puerto de salida: `ComprobanteRepository` con métodos de consulta
  - Servicio de aplicación: `ComprobanteService` con delegación a 6 casos de uso
  - Adaptador JPA: `JpaComprobanteRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `ComprobanteEntity` con anotaciones Lombok
  - Repositorio JPA: `JpaComprobanteRepository` con consultas por ID y tipo
  - Mapper: `ComprobanteMapper` para conversión entidad ↔ dominio
  - Controlador REST: `ComprobanteController` con rutas `/comprobante` y `/api/tesoreria/core/comprobante`
  - DTOs: `ComprobanteResponse`
  - DTO Mapper: `ComprobanteDtoMapper` para conversión dominio → DTO
  - Excepción: `ComprobanteException` movida de `core/exception/` a `hexagonal/comprobante/application/exception/`
- feat(contable/cuentaMovimiento): Nuevo módulo CuentaMovimiento con arquitectura hexagonal completa bajo `hexagonal/contable/cuentaMovimiento/`
  - Modelo de dominio: `CuentaMovimiento` con campos `cuentaMovimientoId`, `fechaContable`, `ordenContable`, `item`, `numeroCuenta`, `debita`, `comprobanteId`, `concepto`, `importe`, `proveedorId`, `numeroAnulado`, `version`, `proveedorMovimientoId`, `proveedorMovimientoIdOrdenPago`, `apertura`, `trackId`, e implementa `Jsonifyable`
  - Asociaciones de dominio: `Cuenta`, `Proveedor`, `Comprobante`, `ProveedorMovimiento` (movimiento y orden de pago), `Track`
  - Puertos de entrada (11): `CreateCuentaMovimientoUseCase`, `UpdateCuentaMovimientoUseCase`, `FindByCuentaMovimientoIdUseCase`, `FindAllByNumeroCuentaUseCase`, `FindAllByAsientoUseCase`, `FindAllByNumeroCuentaAndFechaContableBetweenAndAperturaUseCase`, `FindLastByFechaUseCase`, `DeleteByCuentaMovimientoIdUseCase`, `DeleteAllByCuentaMovimientoIdInUseCase`, `DeleteAsientoUseCase`
  - Puerto de salida: `CuentaMovimientoRepository` con métodos CRUD, búsquedas y eliminación por asiento
  - Servicio de aplicación: `CuentaMovimientoService` con delegación a 10 casos de uso y métodos transaccionales
  - Adaptador JPA: `JpaCuentaMovimientoRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `CuentaMovimientoEntity` con anotaciones Lombok
  - Repositorio JPA: `JpaCuentaMovimientoRepository` con consultas por cuenta, asiento y rango de fechas
  - Mapper: `CuentaMovimientoMapper` para conversión entidad ↔ dominio
  - Controlador REST: `CuentaMovimientoController` con rutas `/cuentaMovimiento` y `/api/tesoreria/core/cuentaMovimiento`
  - DTOs: `CuentaMovimientoRequest`, `CuentaMovimientoResponse`
  - DTO Mapper: `CuentaMovimientoDtoMapper` para conversión DTO ↔ dominio
  - Excepción: `CuentaMovimientoException` movida de `core/exception/` a `hexagonal/contable/cuentaMovimiento/application/exception/`
- feat(track): Nuevo módulo Track con arquitectura hexagonal completa bajo `hexagonal/track/`
  - Modelo de dominio: `Track` con campos `trackId`, `descripcion`, implementa `Jsonifyable`
  - Puertos de entrada (4): `CreateTrackUseCase`, `GetAllTracksUseCase`, `GetTrackByIdUseCase`, `DeleteTrackUseCase`
  - Puerto de salida: `TrackRepository` con métodos CRUD
  - Servicio de aplicación: `TrackService` con delegación a 4 casos de uso
  - Adaptador JPA: `JpaTrackRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `TrackEntity` con anotaciones Lombok
  - Repositorio JPA: `JpaTrackRepository` con consultas por ID
  - Mapper: `TrackMapper` para conversión entidad ↔ dominio
  - Controlador REST: `TrackController` con rutas `/track` y `/api/tesoreria/core/track`, endpoints `GET /`, `GET /{trackId}`, `POST /`, `DELETE /{trackId}`
  - DTOs: `TrackRequest`, `TrackResponse`
  - DTO Mapper: `TrackDtoMapper` para conversión DTO ↔ dominio
  - Excepción: `TrackException`
- feat(docs): Nuevos diagramas Mermaid para módulos ProveedorMovimiento, Comprobante, CuentaMovimiento y Track

### Changed
- refactor(compras): Reorganización de módulos Articulo, Proveedor y FacturaPendiente bajo `hexagonal/compras/`
  - `hexagonal/articulo/` → `hexagonal/compras/articulo/` (paquete completo migrado)
  - `hexagonal/proveedor/` → `hexagonal/compras/proveedor/` (paquete completo migrado)
  - `hexagonal/facturaPendiente/` → `hexagonal/compras/facturaPendiente/` (paquete completo migrado)
  - Eliminación de interfaces de puertos legacy en `hexagonal/articulo/domain/ports/in/` y `hexagonal/proveedor/domain/ports/in/`
  - Creación de nuevos puertos de entrada en ubicaciones correctas bajo `compras/`
  - Nuevos repositorios: `ArticuloKeyRepositoryCustom`, `JpaProveedorSearchRepositoryCustom`
  - Actualización de imports en servicios facade: `SheetService`, `CompraService`, `ProveedorSearchService`, `ProcessBajaService`
- refactor(chequera): Reorganización del módulo Baja bajo `hexagonal/chequera/baja/`
  - `hexagonal/baja/` → `hexagonal/chequera/baja/` (paquete completo migrado)
  - Actualización de imports en `ProcessBajaService`, `SheetService`
- refactor(compras/proveedor): `ProveedorException` movida de `core/exception/` a `hexagonal/compras/proveedor/application/exception/`
- refactor(legacy): Eliminación de controllers legacy `ComprobanteController.java`, `CuentaMovimientoController.java`, `ProveedorMovimientoController.java` del paquete `core/controller/`
- refactor(legacy): Eliminación de servicios legacy `ComprobanteService.java`, `CuentaMovimientoService.java`, `ProveedorMovimientoService.java`, `TrackService.java` del paquete `core/service/`
- refactor(legacy): Eliminación de repositorios legacy `ComprobanteRepository.java`, `CuentaMovimientoRepository.java`, `ProveedorMovimientoRepository.java`, `TrackRepository.java` del paquete `core/repository/`
- refactor(kotlin): Eliminación de modelos Kotlin legacy `Comprobante.kt`, `CuentaMovimiento.kt`, `ProveedorMovimiento.kt`, `Track.kt` del paquete `core/kotlin/model/`
- refactor(model): Actualización de modelos Kotlin `Entrega.kt`, `EntregaDetalle.kt`, `ProveedorArticulo.kt`, `ProveedorArticuloTrack.kt`, `ProveedorPago.kt`, `ProveedorValor.kt` para usar nuevos paquetes hexagonales
- refactor(facade): Actualización de imports en servicios facade: `AsientoInflacionService`, `BalanceService`, `CompraService`, `ContabilidadService`, `CostoService`, `NotificacionService`, `ProcessBajaService`, `SheetService`
- refactor(model): Actualización de `FacturacionElectronica.java`, `AsignacionCostoDto.java`, `CostoParameterDto.java`, `CuentaMovimientoAsiento.java` para nuevos paquetes
- refactor(docs): Actualización de diagramas Mermaid existentes (baja, articulo, proveedor, facturaPendiente) con versiones y referencias de paquetes actualizadas

### Removed
- Eliminación de `ComprobanteController.java` (legacy) del paquete `core/controller/`
- Eliminación de `CuentaMovimientoController.java` (legacy) del paquete `core/controller/`
- Eliminación de `ProveedorMovimientoController.java` (legacy) del paquete `core/controller/`
- Eliminación de `Comprobante.kt` (Kotlin legacy) del paquete `core/kotlin/model/`
- Eliminación de `CuentaMovimiento.kt` (Kotlin legacy) del paquete `core/kotlin/model/`
- Eliminación de `ProveedorMovimiento.kt` (Kotlin legacy) del paquete `core/kotlin/model/`
- Eliminación de `Track.kt` (Kotlin legacy) del paquete `core/kotlin/model/`
- Eliminación de `ComprobanteService.java` (legacy) del paquete `core/service/`
- Eliminación de `CuentaMovimientoService.java` (legacy) del paquete `core/service/`
- Eliminación de `ProveedorMovimientoService.java` (legacy) del paquete `core/service/`
- Eliminación de `TrackService.java` (legacy) del paquete `core/service/`
- Eliminación de `ComprobanteRepository.java` (legacy) del paquete `core/repository/`
- Eliminación de `CuentaMovimientoRepository.java` (legacy) del paquete `core/repository/`
- Eliminación de `ProveedorMovimientoRepository.java` (legacy) del paquete `core/repository/`
- Eliminación de `TrackRepository.java` (legacy) del paquete `core/repository/`

> Basado en análisis profundo de `git diff HEAD` (200+ archivos staged, incluyendo reestructuración masiva de módulos + 4 nuevos módulos hexagonales + eliminación de legacy Kotlin/Java) y `pom.xml` (versión 3.35.0 → 3.36.0).

## [3.35.0] - 2026-07-16
### Changed
- refactor(usuario): Migración completa del módulo Usuario a arquitectura hexagonal
  - Modelo de dominio: `Usuario` con campos `userId`, `login`, `password`, `nombre`, `geograficaId`, `imprimeChequera`, `numeroOpManual`, `habilitaOpEliminacion`, `eliminaChequera`, `modificaChequera`, `lastLog`, `googleMail`, `activo`
  - Puertos de entrada (6): `CreateUsuarioUseCase`, `FindUsuarioByGoogleMailUseCase`, `FindUsuarioByLoginUseCase`, `FindUsuarioByPasswordUseCase`, `UpdateLastLogUseCase`, `UpdateUsuarioUseCase`
  - Puerto de salida: `UsuarioRepository` con métodos CRUD y búsquedas
  - Casos de uso: Implementaciones completas en `application/usecases/`
  - Servicio de aplicación: `UsuarioService` con delegación a casos de uso
  - Adaptador JPA: `JpaUsuarioRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `UsuarioEntity` reemplazando `Usuario.kt` (Kotlin legacy)
  - Repositorio JPA: `JpaUsuarioRepository` con consultas específicas
  - Mapper: `UsuarioMapper` para conversión entidad ↔ dominio
  - Controlador REST: `UsuarioController` con endpoints CRUD
  - DTOs: `UsuarioRequest`, `UsuarioResponse`
  - DTO Mapper: `UsuarioDtoMapper` para conversión DTO ↔ dominio
  - Excepción: `UsuarioException` movida a `hexagonal/usuario/application/exception/`
- refactor(usuario): Eliminación de `Usuario.kt` (Kotlin legacy) del paquete `core/kotlin/model/`
- refactor(usuario): Eliminación de `UsuarioRepository.java` (legacy) del paquete `core/repository/`
- refactor(usuario): Eliminación de `UsuarioService.java` (legacy) del paquete `core/service/`
- refactor(usuario): Eliminación de `UsuarioController.java` (legacy) del paquete `core/controller/`
- refactor(auth): Actualización de `UsuarioAuthMapper` para usar `UsuarioEntity` en lugar de `Usuario` legacy
- refactor(auth): Actualización de `JpaUsuarioAuthRepositoryAdapter` para usar `JpaUsuarioRepository` en lugar de `UsuarioRepository` legacy
- refactor (model): Actualización de `UsuarioChequeraFacultadEntity` para usar `UsuarioEntity` en lugar de `Usuario` legacy

### Added
- feat(docs): Nuevo diagrama Mermaid `hexagonal-usuario.mmd` para el módulo Usuario

> Basado en análisis profundo de `git diff HEAD` (30 archivos staged, +1000/-200 líneas, incluyendo migración completa del módulo Usuario a hexagonal) y `pom.xml` (versión 3.34.0 → 3.35.0).

## [3.34.0] - 2026-07-10
### Added
- feat(chequeraCuota): Enriquecimiento del modelo de dominio `ChequeraCuota` con nuevas asociaciones a `Facultad` y `TipoChequera`
  - Nuevos campos `Facultad facultad` y `TipoChequera tipoChequera` en `ChequeraCuota` domain model
  - `ChequeraCuotaMapper.toDomain()`: mapeo de nuevas asociaciones desde `FacultadMapper` y `TipoChequeraMapper` inyectados
  - `ChequeraCuotaResponse`: expone objetos `Facultad` y `TipoChequera` en respuestas REST
  - `ChequeraCuotaDtoMapper.toResponse()`: mapeo de nuevas asociaciones del dominio al DTO
  - Actualización de constructores en `PreuniversitarioChequeraService` y `SpoterService` con parámetros null para las nuevas asociaciones
- feat(facultad): Nuevo campo `guaraniResponsableAcademica` (Integer) en el módulo Facultad
  - `Facultad` domain model: nuevo campo `guaraniResponsableAcademica`
  - `FacultadEntity`: persistencia del campo con mapeo JPA automático
  - `FacultadMapper.toDomain()`: mapeo del nuevo campo
  - `FacultadResponse`: expone el campo en respuestas REST
  - `FacultadDtoMapper.toResponse()`: mapeo del nuevo campo al DTO
- feat(util): Nueva interfaz `Jsonifyable` con método `jsonify()` por defecto
  - Interfaz `Jsonifyable` en `core/util/` con implementación por defecto que delega a `Jsonifier.builder(this).build()`
  - `ChequeraCuota` ahora implementa `Jsonifyable`, eliminando la implementación manual de `jsonify()`

### Changed
- refactor(chequeraCuota): `ChequeraCuota` implementa `Jsonifyable` en lugar de definir `jsonify()` manualmente
  - Eliminación del método `jsonify()` en `ChequeraCuota.java` (ahora se hereda de la interfaz)
  - `GetChequeraCuotaByUniqueUseCaseImpl`: añadido `@Slf4j` y logging debug con `jsonify()`

### Fixed
- fix(mappers): Null-safety en 16 mappers de persistencia hexagonal
  - `toEntity()`: Cambio de `return Entity.builder()...build()` a builder intermedio con validación `!= null` antes de setear cada campo
  - `updateEntity()`: Añadidas validaciones `!= null` antes de cada `setField()` en `ChequeraCuotaMapper`
  - Afecta: `ArticuloMapper`, `ArancelPorcentajeMapper`, `ArancelTipoMapper`, `ChequeraCuotaMapper`, `ChequeraSerieMapper`, `ClaseChequeraMapper`, `ProductoMapper`, `TipoChequeraMapper`, `CuentaMapper`, `ContratoMapper`, `DependenciaMapper`, `DocumentoMapper`, `DomicilioMapper`, `LectivoMapper`, `MercadoPagoContextMapper`, `ProveedorMapper`
  - Previene `NullPointerException` en persistencia cuando campos opcionales del dominio son nulos

> Basado en análisis profundo de `git diff HEAD` (16 archivos staged, +200/-161 líneas) y `pom.xml` (versión 3.33.0 → 3.34.0).

## [3.33.1] - 2026-07-06
### Fixed
- fix(docs): Corregida sintaxis de genéricos en 20 diagramas Mermaid de arquitectura hexagonal y secuencia
  - Cambio de `~` (tilde) a `<>` (angle brackets) para tipos genéricos: `List~Documento~` → `List<Documento>`, `Optional~Facultad~` → `Optional<Facultad>`, `ResponseEntity~List~Foo~~` → `ResponseEntity<List<Foo>>`
  - Afecta a todos los diagramas `hexagonal-*.mmd` y `sequence-consulta-articulos.mmd`
  - Sincroniza la sintaxis con la especificación estándar Mermaid (v10+), mejorando la compatibilidad con parsers y herramientas de renderizado

> Basado en `git diff HEAD` (20 archivos modificados, +431/-431 líneas, corrección únicamente sintáctica en diagramas de documentación). Sin cambios en código de aplicación.

## [3.33.0] - 2026-07-06
### Added
- feat(documento): Nuevo módulo Documento con arquitectura hexagonal completa
  - Modelo de dominio: `Documento` con campos `documentoId`, `nombre`
  - Puertos de entrada (2): `GetAllDocumentosUseCase`, `GetDocumentoByIdUseCase`
  - Puerto de salida: `DocumentoRepository` con métodos `findAll()`, `findById(Integer)`
  - Casos de uso: `GetAllDocumentosUseCaseImpl`, `GetDocumentoByIdUseCaseImpl`
  - Servicio de aplicación: `DocumentoService` con métodos `findAll()`, `findByDocumentoId(Integer)`
  - Adaptador JPA: `JpaDocumentoRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `DocumentoEntity` reemplazando `Documento.kt` (Kotlin legacy)
  - Repositorio JPA: `JpaDocumentoRepository` con consulta `findByDocumentoId`
  - Mapper: `DocumentoMapper` para conversión entidad ↔ dominio
  - Controlador REST: `DocumentoController` con endpoints `GET /documento/` y `GET /documento/{documentoId}`
  - DTOs: `DocumentoRequest`, `DocumentoResponse`
  - DTO Mapper: `DocumentoDtoMapper` para conversión DTO ↔ dominio
  - Excepción: `DocumentoException` movida a `hexagonal/documento/application/exception/`
- feat(preuniversitario): Integración de `DocumentoService` en `PreuniversitarioChequeraService.create()`
  - Validación de `tipoDocumento` > 1 contra BD antes de asignar documentoId
  - Fallback a documentoId=1 si el tipo de documento no existe en la base de datos
  - Previene errores de integridad referencial al crear chequeras desde Guarani con tipos de documento no registrados
- feat(docs): Nuevo diagrama Mermaid `hexagonal-documento.mmd` para el módulo Documento

### Removed
- Eliminación de `Documento.kt` (Kotlin legacy) del paquete `core/kotlin/model/`
- Eliminación de `DocumentoRepository.java` (legacy) del paquete `core/repository/`
- Eliminación de `DocumentoService.java` (legacy) del paquete `core/service/`
- Eliminación de `DocumentoController.java` (legacy) del paquete `core/controller/`

> Basado en análisis profundo de `git diff HEAD` (21 archivos, +337/-120 líneas, incluyendo migración completa del módulo Documento a hexagonal + integración en PreuniversitarioChequeraService) y `pom.xml` (versión 3.32.2 → 3.33.0).

## [3.32.2] - 2026-07-05
### Fixed
- fix(domicilio): Null-safety en campos email de `JpaDomicilioRepositoryAdapter` y `DomicilioMapper`
  - `JpaDomicilioRepositoryAdapter.update()`: Asigna string vacío si `emailPersonal` o `emailInstitucional` es null al actualizar domicilio
  - `DomicilioMapper.toEntity()`: Asigna string vacío si `emailPersonal` o `emailInstitucional` es null en el mapeo a entidad
  - Previene `NullPointerException` en persistencia de domicilios cuando los campos email no están informados

> Basado en análisis profundo de `git diff HEAD` (2 archivos modificados, +8/-8 líneas) y `pom.xml` (versión 3.32.1 → 3.32.2).

## [3.32.1] - 2026-07-05
### Fixed
- fix(preuniversitario): Null-safety en creación de persona/domicilio y envío de chequera preuniversitaria
  - `PreuniversitarioChequeraService.create()`: Envuelve `personaService.create(persona)` en try-catch con `PersonaException`, retornando null si falla
  - `PreuniversitarioChequeraService.create()`: Envuelve `domicilioService.create(domicilio)` en try-catch con `DomicilioException`, retornando null si falla
  - `CreatePreuniversitarioUseCaseImpl.createPreuniversitario()`: Agrega null-guard para `chequeraSerie`, retornando `alumnoGuarani` sin enviar mail si la chequera no se pudo crear
  - Previene `NullPointerException` y envío de chequeras incompletas cuando la creación de persona o domicilio falla desde Guarani

> Basado en análisis profundo de `git diff HEAD` (2 archivos modificados, +17/-0 líneas) y `pom.xml` (versión 3.32.0 → 3.32.1).

## [3.32.0] - 2026-07-05
### Added
- feat(mercadopagoContext): Integración de pago MercadoPago con ReservaVacante en `ProcessPaymentEventUseCaseImpl`
  - Nuevo flujo condicional: si `MercadoPagoContext.reservaVacanteId != null`, procesa el pago como reserva de vacante
  - Al recibir evento `approved`, busca la `ReservaVacante` vía `ReservaVacanteService.findReservaVacante(UUID)` y actualiza su estado a `"pagado"`
  - Nuevo campo `reservaVacanteId` (UUID) en `PaymentProcessedEvent` para identificar la reserva en el evento de pago
  - Nueva dependencia `ReservaVacanteService` inyectada en `ProcessPaymentEventUseCaseImpl`
- feat(reservaVacante): Nuevo `UpdateReservaVacanteUseCase` con implementación completa
  - Nuevo puerto de entrada: `UpdateReservaVacanteUseCase` con método `update(ReservaVacante, UUID)`
  - Nueva implementación: `UpdateReservaVacanteUseCaseImpl` con actualización de campos `estado`, `importe`, `vencimiento`
  - Nuevo método `updateReservaVacante(ReservaVacante, UUID)` en `ReservaVacanteService`
  - Nuevo método `update(ReservaVacante, UUID)` en `ReservaVacanteRepository` (interfaz y adaptador JPA)

> Basado en análisis profundo de `git diff HEAD` (8 archivos modificados, +68/-15 líneas, incluyendo cambios en `ProcessPaymentEventUseCaseImpl`, `ReservaVacanteService`, `UpdateReservaVacanteUseCase` y adaptador JPA) y `pom.xml` (versión 3.31.0 → 3.32.0).

## [3.31.0] - 2026-07-03
### Added
- feat(lectivoTotalImputacion): Nuevo caso de uso `FindAllByLectivoUseCase` y endpoint `GET /lectivo/{lectivoId}`
  - Nuevo puerto de entrada: `FindAllByLectivoUseCase` con método `findAllByLectivo(Integer lectivoId)`
  - Nueva implementación: `FindAllByLectivoUseCaseImpl`
  - Nuevo método `findAllByLectivo(Integer)` en `LectivoTotalImputacionRepository`
  - Nuevo endpoint: `GET /api/tesoreria/core/lectivototalimputacion/lectivo/{lectivoId}`
  - Nueva ruta alternativa: `/api/tesoreria/core/lectivototalimputacion` como base path
- feat(lectivoTotalImputacion): Enriquecimiento del modelo de dominio con asociaciones a `Facultad`, `Lectivo`, `TipoChequera`, `Producto` y `Cuenta`
  - `LectivoTotalImputacion` domain model: nuevos campos `facultad`, `lectivo`, `tipoChequera`, `producto`, `cuenta`
  - `LectivoTotalImputacionEntity`: corregida anotación `@JoinColumn` de `columnDefinition` a `name` (fix)
  - `LectivoTotalImputacionResponse`: expone objetos completos de asociaciones en respuestas REST
  - `LectivoTotalImputacionDtoMapper.toResponse()`: mapea nuevas asociaciones del dominio al DTO
  - `LectivoTotalImputacionMapper`: ahora con `@RequiredArgsConstructor` e inyección de 5 mappers de dominio
  - Refactorizado `toDomain()` para mapear asociaciones desde entidades JPA a modelos de dominio
- feat(lectivoTotalImputacion): Refactorización de `ResponseEntity` API en controller
  - Migración de `new ResponseEntity<>(..., HttpStatus.OK)` a `ResponseEntity.ok(...)`
  - Migración de `new ResponseEntity<>(HttpStatus.NOT_FOUND)` a `ResponseEntity.notFound().build()`
- feat(tests): Nuevos tests unitarios y de integración para el módulo LectivoTotalImputacion (8 tests)
  - `LectivoTotalImputacionControllerTest`: controller REST con MockMvc
  - `LectivoTotalImputacionServiceTest`: service con mocking de casos de uso
  - `FindAllByLectivoUseCaseImplTest`, `AddLectivoTotalImputacionUseCaseImplTest`, `FindAllByTipoUseCaseImplTest`, `FindByProductoUseCaseImplTest`, `UpdateLectivoTotalImputacionUseCaseImplTest`: casos de uso individuales
  - `JpaLectivoTotalImputacionRepositoryAdapterTest`, `JpaLectivoTotalImputacionRepositoryTest`: integración con BBDD H2
  - `LectivoTotalImputacionMapperTest`, `LectivoTotalImputacionDtoMapperTest`: mappers
- feat(deps): Nuevas dependencias de test `spring-boot-starter-data-jpa-test` y `spring-boot-starter-webmvc-test`
- fix(test): Agregado `INIT=SET REFERENTIAL_INTEGRITY FALSE` en H2 test URL para evitar violaciones de FK

> Basado en análisis profundo de `git diff HEAD` (25 archivos modificados, +1071/-14 líneas) y `pom.xml` (versión 3.30.0 → 3.31.0).

## [3.30.0] - 2026-07-01
### Added
- feat(producto): Nuevo módulo Producto con arquitectura hexagonal completa
  - Modelo de dominio: `Producto` con campos `productoId`, `nombre` y método `jsonify()`
  - Puertos de entrada (2): `GetAllProductosUseCase`, `GetProductoByIdUseCase`
  - Puerto de salida: `ProductoRepository` con métodos CRUD
  - Casos de uso: `GetAllProductosUseCaseImpl`, `GetProductoByIdUseCaseImpl`
  - Servicio de aplicación: `ProductoService` con integración a `ProductoTipoChequeraRepository`
  - Adaptador JPA: `JpaProductoRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `ProductoEntity` reemplazando `Producto.kt` (Kotlin legacy)
  - Controlador REST: `ProductoController` con endpoints CRUD
  - DTOs: `ProductoRequest`, `ProductoResponse`
  - DTO Mapper: `ProductoDtoMapper`
  - Excepción: `ProductoException`
- feat(tipoChequera): Nuevo módulo TipoChequera con arquitectura hexagonal completa
  - Modelo de dominio: `TipoChequera` con 11 campos, relaciones a `Geografica` y `ClaseChequera`, método `jsonify()`
  - Puertos de entrada (11): CRUD completo + `GetAllTipoChequeraAsignable`, `GetAllTipoChequeraByClaseChequera`, `GetAllTipoChequeraByFacultadAndGeografica`, `MarkTipoChequera`, `UnmarkTipoChequera`
  - Puerto de salida: `TipoChequeraRepository` con 11 métodos
  - Casos de uso: 11 implementaciones individuales
  - Servicio de aplicación: `TipoChequeraService` con integración a `TipoChequeraSearchService`
  - Entidad JPA: `TipoChequeraEntity` reemplazando `TipoChequera.kt` (Kotlin legacy)
  - Controlador REST: `TipoChequeraController` con 9 endpoints
  - DTOs: `TipoChequeraRequest`, `TipoChequeraResponse`
  - DTO Mapper: `TipoChequeraDtoMapper`
  - Excepción: `TipoChequeraException`
- feat(lectivo): Nuevo módulo Lectivo con arquitectura hexagonal completa
  - Modelo de dominio: `Lectivo` con campos `lectivoId`, `nombre`, `fechaInicio`, `fechaFinal` y método `jsonify()`
  - Puertos de entrada (8): CRUD + `GetAllLectivosReverse`, `GetAllLectivosByPersona`, `GetLectivoByFecha`, `GetLastLectivo`
  - Puerto de salida: `LectivoRepository` con 8 métodos
  - Casos de uso: 8 implementaciones individuales
  - Servicio de aplicación: `LectivoService`
  - Entidad JPA: `LectivoEntity` reemplazando `Lectivo.kt` (Kotlin legacy)
  - Controlador REST: `LectivoController` con 7 endpoints
  - DTOs: `LectivoRequest`, `LectivoResponse`
  - DTO Mapper: `LectivoDtoMapper`
  - Excepción: `LectivoException`
- feat(lectivoTotalImputacion): Nuevo módulo LectivoTotalImputacion con arquitectura hexagonal completa
  - Modelo de dominio: `LectivoTotalImputacion` con campos `lectivoTotalImputacionId`, `facultadId`, `lectivoId`, `tipoChequeraId`, `productoId`, `cuenta`
  - Puertos de entrada (4): `AddLectivoTotalImputacionUseCase`, `FindAllByTipoUseCase`, `FindByProductoUseCase`, `UpdateLectivoTotalImputacionUseCase`
  - Puerto de salida: `LectivoTotalImputacionRepository` con 5 métodos
  - Casos de uso: 4 implementaciones individuales
  - Entidad JPA: `LectivoTotalImputacionEntity` reemplazando `LectivoTotalImputacion.java` (legacy)
  - Controlador REST: `LectivoTotalImputacionController` con endpoints GET/POST/PUT
  - DTOs: `LectivoTotalImputacionRequest`, `LectivoTotalImputacionResponse`
  - DTO Mapper: `LectivoTotalImputacionDtoMapper`
  - Excepción: `LectivoTotalImputacionException`
- feat(arancelTipo): Migración completa a casos de uso individuales con arquitectura hexagonal
  - 8 nuevos casos de uso: `CreateArancelTipoUseCaseImpl`, `DeleteArancelTipoUseCaseImpl`, `GetAllArancelTiposUseCaseImpl`, `GetAllHabilitadosUseCaseImpl`, `GetArancelTipoByIdCompletoUseCaseImpl`, `GetArancelTipoByIdUseCaseImpl`, `GetLastArancelTipoUseCaseImpl`, `GetNewArancelTipoUseCaseImpl`, `UpdateArancelTipoUseCaseImpl`
  - Nuevos puertos de entrada (9) correspondientes
  - Nuevo puerto de salida: `ArancelTipoRepository` con métodos CRUD y búsquedas
  - Nuevo repositorio JPA: `JpaArancelTipoRepositoryAdapter`
  - Nuevos DTOs: `ArancelTipoRequest`, `ArancelTipoResponse`
  - Nuevo mapper: `ArancelTipoDtoMapper`, `ArancelTipoMapper` (persistencia)
- feat(arancelPorcentaje): Migración completa a casos de uso individuales con arquitectura hexagonal
  - 4 nuevos casos de uso: `AddArancelPorcentajeUseCaseImpl`, `FindAllByArancelTipoIdUseCaseImpl`, `FindByUniqueUseCaseImpl`, `UpdateArancelPorcentajeUseCaseImpl`
  - Nuevos puertos de entrada (4) correspondientes
  - Nuevo puerto de salida: `ArancelPorcentajeRepository`
  - Nuevo repositorio JPA: `JpaArancelPorcentajeRepositoryAdapter`
  - Nuevos DTOs: `ArancelPorcentajeRequest`, `ArancelPorcentajeResponse`
  - Nuevo mapper: `ArancelPorcentajeMapper`, `ArancelPorcentajeDtoMapper`
- feat(claseChequera): Nuevo módulo ClaseChequera con arquitectura hexagonal completa
  - Modelo de dominio: `ClaseChequera` con campos `claseChequeraId`, `nombre`, `preuniversitario`, `grado`, `posgrado`, `curso`, `secundario`, `titulo`, y método `jsonify()`
  - Puertos de entrada (4): `GetAllClaseChequeraUseCase`, `GetAllClaseChequeraByCursoUseCase`, `GetAllClaseChequeraByPosgradoUseCase`, `GetAllClaseChequeraByTituloUseCase`
  - Puerto de salida: `ClaseChequeraRepository` con métodos CRUD y búsquedas por tipo
  - Casos de uso: Implementaciones completas en `application/usecases/`
  - Servicio de aplicación: `ClaseChequeraService` con delegación a casos de uso
  - Adaptador JPA: `JpaClaseChequeraRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `ClaseChequeraEntity` (Java) reemplazando `ClaseChequeraEntity.kt` (Kotlin)
  - Repositorio JPA: `JpaClaseChequeraRepository`
  - Controlador REST: `ClaseChequeraController` con endpoints GET
  - DTOs: `ClaseChequeraRequest`, `ClaseChequeraResponse`
  - DTO Mapper: `ClaseChequeraDtoMapper` para conversión DTO ↔ dominio
  - Excepción: `ClaseChequeraException`
- feat(chequeraCuota): Migración completa a casos de uso individuales con arquitectura hexagonal
  - 20 nuevos casos de uso en `application/usecases/`: `CalculateTotalCuotasActivasUseCaseImpl`, `CalculateTotalCuotasPagadasUseCaseImpl`, `DeleteAllByChequeraUseCaseImpl`, `FindAllByChequeraAlternativaConImporteUseCaseImpl`, `FindAllByChequeraAlternativaUseCaseImpl`, `FindAllByChequeraIdsUseCaseImpl`, `FindAllCuotasByChequeraUseCaseImpl`, `FindAllByFacultadTipoChequeraSerieIdsUseCaseImpl`, `FindAllDebidasUseCaseImpl`, `FindAllInconsistenciasUseCaseImpl`, `FindAllPendientesBajaUseCaseImpl`, `FindAllPendientesUseCaseImpl`, `FindAllPeriodosLectivoUseCaseImpl`, `GetChequeraCuotaByIdUseCaseImpl`, `GetChequeraCuotaByUniqueUseCaseImpl`, `GetOneActivaImpagaPreviaUseCaseImpl`, `SaveAllChequeraCuotasUseCaseImpl`, `UpdateBarrasUseCaseImpl`, `UpdateChequeraCuotaUseCaseImpl`
  - Nuevos puertos de entrada (20) correspondientes en `domain/ports/in/`
  - Nuevos DTOs: `ChequeraCuotaRequest`, `ChequeraCuotaResponse`
  - Nueva capa web: `ChequeraCuotaDtoMapper` para conversión DTO ↔ dominio
  - Nuevo `ChequeraCuotaCalculoDeudaService` con lógica de cálculo de deuda separada
  - Modelo de dominio enriquecido: nuevos campos `importe1Original`, `importe2`, `importe2Original`, `importe3`, `importe3Original`, `vencimiento2`, `vencimiento3`, `codigoBarras`, `i2Of5`, `manual`, `tramoId`, `arancelTipoId`, relaciones a `Producto` y `ChequeraSerie`, método `jsonify()`
  - `ChequeraCuotaDeudaService` refactorizado y simplificado con `@RequiredArgsConstructor` y `.peek()`
  - `ChequeraCuotaService` simplificado: lógica delegada a casos de uso individuales
  - `ChequeraCuotaException` movido a `hexagonal/chequera/chequeraCuota/application/exception/`
- feat(chequeraSerie): Migración completa a casos de uso individuales con arquitectura hexagonal
  - 15 nuevos casos de uso en `application/usecases/`: `CreateChequeraSerieUseCaseImpl`, `DeleteChequeraSerieUseCaseImpl`, `GetChequeraSerieAltasUseCaseImpl`, `GetChequeraSerieByCbuOrVisaUseCaseImpl`, `GetChequeraSerieByFacultadUseCaseImpl`, `GetChequeraSerieByIdUseCaseImpl`, `GetChequeraSerieByNumberUseCaseImpl`, `GetChequeraSerieLectivoIdsByPersonaUseCaseImpl`, `GetChequeraSerieByUniqueUseCaseImpl`, `GetChequeraSerieIncompletasUseCaseImpl`, `GetChequeraSerieSpecialQueriesUseCaseImpl`, `GetResumenLectivoUseCaseImpl`, `MarkSentUseCaseImpl`, `SetPayPerTicUseCaseImpl`, `UpdateChequeraSerieUseCaseImpl`
  - Nuevos puertos de entrada (15) correspondientes en `domain/ports/in/`
  - Nuevo puerto de salida: `ChequeraSerieRepository` con métodos completos CRUD y búsquedas
  - NUEvos DTOs: `ChequeraSerieRequest`, `ChequeraSerieResponse`
  - Nueva capa web: `ChequeraSerieDtoMapper` para conversión DTO ↔ dominio
  - Nuevo adaptador JPA: `JpaChequeraSerieRepositoryAdapter` con mapeo dominio ↔ entidad
  - Modelo de dominio enriquecido: nuevos campos (`arancelTipoId`, `cursoId`, `asentado`, `geograficaId`, `fecha`, `cuotasPagadas`, `observaciones`, `algoPagado`, `tipoImpresionId`, `flagPayperTic`, `usuarioId`, `enviado`, `retenida`, `version`, `hpum`, `becaPorcentaje`, `becaResolucion`, `becaFecha`, `becaUserId`), relaciones a (`ArancelTipo`, `Domicilio`, `Facultad`, `Geografica`, `Lectivo`, `Persona`, `TipoChequera`), campos transient (`cuotasDeuda`, `importeDeuda`, `ultimoEnvio`), métodos `getPersonaKey()`, `getFacultadKey()`, `jsonify()`
  - `ChequeraSerieException` movido a `hexagonal/chequera/chequeraSerie/application/exception/`
  - `PreuniversitarioChequeraService` actualizado para usar nuevos casos de uso

### Changed
- refactor(package): Reorganización masiva de módulos bajo paquete `hexagonal/chequera/`
  - `hexagonal/arancelTipo/` → `hexagonal/chequera/arancelTipo/`
  - `hexagonal/arancelPorcentaje/` → `hexagonal/chequera/arancelPorcentaje/`
  - `hexagonal/chequeraCuota/` → `hexagonal/chequera/chequeraCuota/`
  - `hexagonal/chequeraSerie/` → `hexagonal/chequera/chequeraSerie/`
  - `hexagonal/producto/` → `hexagonal/chequera/producto/`
  - `hexagonal/tipoChequera/` → `hexagonal/chequera/tipoChequera/`
  - Actualizadas todas las referencias de imports en todos los archivos del proyecto
- refactor(chequeraCuota): `ChequeraCuotaService` simplificado, lógica delegada a 20+ casos de uso individuales
- refactor(chequeraSerie): `ChequeraSerieService` simplificado, lógica delegada a 15+ casos de uso individuales
- refactor(chequeraSerie): `ChequeraSerieMapper` movido a `hexagonal/chequera/chequeraSerie/infrastructure/persistence/mapper/`
- refactor(lectivo): Migración completa del módulo Lectivo a arquitectura hexagonal con Java
  - Eliminación de `Lectivo.kt` (Kotlin) del paquete `core/kotlin/model/`
  - `LectivoService` y `LectivoController` movidos de `core/service|controller/` a `hexagonal/lectivo/`
- refactor(lectivoTotalImputacion): Migración completa del módulo LectivoTotalImputacion a arquitectura hexagonal con Java
  - Eliminación de `LectivoTotalImputacion.java` (legacy) del paquete `core/model/`
  - Nuevo controlador REST, DTOs, mapper y excepción en `hexagonal/lectivoTotalImputacion/`
- refactor(producto): Migración completa del módulo Producto a arquitectura hexagonal con Java
  - Eliminación de `Producto.kt` (Kotlin) del paquete `core/kotlin/model/`
  - `ProductoService` y `ProductoController` movidos a `hexagonal/chequera/producto/`
- refactor(tipoChequera): Migración completa del módulo TipoChequera a arquitectura hexagonal con Java
  - Eliminación de `TipoChequera.kt` (Kotlin) del paquete `core/kotlin/model/`
  - `TipoChequeraService` y `TipoChequeraController` movidos a `hexagonal/chequera/tipoChequera/`
- refactor(arancelTipo): Migración completa a casos de uso individuales con repositorio y mapper propios
  - Nuevo `JpaArancelTipoRepositoryAdapter`, `ArancelTipoMapper`, `ArancelTipoDtoMapper`, DTOs Request/Response
- refactor(arancelPorcentaje): Migración completa a casos de uso individuales con repositorio y mapper propios
  - Nuevo `JpaArancelPorcentajeRepositoryAdapter`, `ArancelPorcentajeMapper`, `ArancelPorcentajeDtoMapper`, DTOs Request/Response
- refactor(cuenta): Reorganización de paquete a `hexagonal/contable/cuenta/`
  - Actualización de referencias cruzadas con módulo Contable
- refactor(controller): `ChequeraController.java` actualizado con nuevas referencias de paquetes
- refactor(facade): `BalanceService`, `ChequeraService`, `CompraService`, `ContabilidadService`, `CostoService`, `FormulariosToPdfService`, `MailChequeraService`, `MercadoPagoCoreService`, `PagarFileService`, `PayPerTicFileService`, `ProcessBajaService`, `SheetService`, `SincronizeService`, `SpoterService` actualizados para usar nuevas referencias hexagonales
- refactor(exception): `ChequeraCuotaException`, `ChequeraSerieException`, `ArancelTipoException`, `ArancelPorcentajeException`, `AsientoException`, `ProductoException`, `TipoChequeraException`, `LectivoException`, `LectivoTotalImputacionException` movidos de `core/exception/` a sus módulos hexagonales
- refactor(mapper): `ChequeraSerieMapper.java` actualizado con nuevos campos y mapeos
- refactor(jsonify): Métodos `jsonify()` añadidos a modelos de dominio `ChequeraCuota`, `ChequeraSerie`, `ClaseChequera`, `Producto`, `TipoChequera`, `Lectivo`, y entidades JPA correspondientes para logging estructurado

### Removed
- Eliminación de `ChequeraCuotaDeudaService.java` legacy (`core/service/view/`)
- Eliminación de módulos Kotlin legacy: `ClaseChequeraEntity.kt`, `ClaseChequera.kt`, `Lectivo.kt`, `Producto.kt`, `TipoChequera.kt`
- Eliminación de repositorios legacy: `ClaseChequeraRepository.java`, `LectivoRepository.java`, `LectivoTotalImputacionRepository.java`, `ProductoRepository.java`, `TipoChequeraRepository.java`
- Eliminación de servicios legacy: `ClaseChequeraService.java`, `LectivoService.java`, `LectivoTotalImputacionService.java`, `ProductoService.java`, `TipoChequeraService.java`, `ChequeraCuotaService.java`
- Eliminación de controladores legacy: `ClaseChequeraController.java`, `LectivoController.java`, `LectivoTotalImputacionController.java`, `ProductoController.java`, `TipoChequeraController.java`, `ArancelPorcentajeController.java`
- Eliminación de `LectivoTotalImputacion.java` (modelo legacy) del paquete `core/model/`

### Added
- feat(docs): Nuevos diagramas Mermaid para módulos Producto, TipoChequera, Lectivo, LectivoTotalImputación, ClaseChequera; actualizados ChequeraCuota (a classDiagram con 20+ casos de uso) y ChequeraSerie (de flowchart a classDiagram con 15+ casos de uso)

> Basado en análisis profundo de `git diff HEAD` (146 archivos, +4387/-1264 líneas, incluyendo migración masiva de 6 módulos a hexagonal + paquete contable) y `pom.xml` (versión 3.29.0 → 3.30.0).

## [3.29.0] - 2026-06-26
### Added
- feat(Tool): Nuevos mappings de propuesta a facultadId en `Tool.convert2Tesium()`
  - Nuevas propuestas: 70, 111, 125-134 → facultad 1; 72, 121-123 → facultad 2; 74, 120 → facultad 3; 75, 112-118 → facultad 4; 68, 124 → facultad 5
  - Eliminados mappings legacy: propuestas 109, 73, 108 reemplazados por valores actualizados
  - Amplía compatibilidad con nuevas sedes/carreras del sistema Guarani
- feat(chequeraSerie): Nuevo `PreuniversitarioChequeraService` en `hexagonal/chequeraSerie/application/service/`
  - Lógica de creación de chequera preuniversitaria extraída de `CreatePreuniversitarioUseCaseImpl`

### Changed
- refactor(arancelTipo): Migración completa del módulo ArancelTipo a arquitectura hexagonal (Java)
  - Eliminación de `ArancelTipo.kt` (Kotlin) del paquete `core/kotlin/model/`
  - Creación de `ArancelTipoEntity.java` con anotaciones Lombok (`@Getter`, `@Setter`, `@Builder`) en `hexagonal/arancelTipo/infrastructure/persistence/entity/`
  - Creación de `JpaArancelTipoRepository.java` en `hexagonal/arancelTipo/infrastructure/persistence/repository/`
  - `ArancelTipoService` movido de `core/service/` a `hexagonal/arancelTipo/application/service/`
  - `ArancelTipoException` movido de `core/exception/` a `hexagonal/arancelTipo/application/exception/`
  - `ArancelTipoController` movido de `core/controller/` a `hexagonal/arancelTipo/infrastructure/web/controller/`
  - Referencias actualizadas en `ChequeraSerieReemplazo.kt`, `ChequeraSerieAlta.kt`, `ChequeraSerieAltaFull.kt`, `ChequeraIncompleta.java`, `ChequeraKey.java`, `ChequeraPreuniv.java`, `SheetService.java`, `ChequeraService.java`
- refactor(arancelPorcentaje): Migración completa del módulo ArancelPorcentaje a arquitectura hexagonal (Java)
  - Eliminación de `ArancelPorcentaje.kt` (Kotlin) del paquete `core/kotlin/model/`
  - Creación de `ArancelPorcentajeEntity.java` en `hexagonal/arancelPorcentaje/infrastructure/persistence/entity/`
  - Creación de `JpaArancelPorcentajeRepository.java` en `hexagonal/arancelPorcentaje/infrastructure/persistence/repository/`
  - Nuevo `ArancelPorcentajeService` en `hexagonal/arancelPorcentaje/application/service/`
  - Nuevo `ArancelPorcentajeController` en `hexagonal/arancelPorcentaje/infrastructure/web/controller/`
  - Referencias actualizadas en `PlantillaArancelService.java`
- refactor(asiento): Migración completa del módulo Asiento a arquitectura hexagonal (Java)
  - Eliminación de `Asiento.kt` (Kotlin) del paquete `core/kotlin/model/`
  - Creación de `AsientoEntity.java` con Lombok Builder en `hexagonal/asiento/infrastructure/persistence/entity/`
  - Creación de `JpaAsientoRepository.java` en `hexagonal/asiento/infrastructure/persistence/repository/`
  - `AsientoService` movido de `core/service/` a `hexagonal/asiento/application/service/`
  - `AsientoException` movido de `core/exception/` a `hexagonal/asiento/application/exception/`
  - Referencias actualizadas en `ContabilidadService.java`, `CostoService.java`
  - Migración de `Asiento.Builder()` interno a `AsientoEntity.builder()` de Lombok
- refactor(alumnoGuarani): Simplificación del mapper y extracción de lógica de creación de chequera
  - Eliminación de 7 DTOs de infraestructura: `ContactoGuarani.java`, `DocumentoPrincipalGuarani.java`, `PersonaGuarani.java`, `PropuestaGuarani.java`, `PropuestaTipoGuarani.java`, `TipoDocumentoGuarani.java`, `UbicacionGuarani.java`
  - `AlumnoGuaraniDtoMapper` simplificado: eliminados 7 métodos privados de mapeo recursivo DTO → dominio
  - `CreatePreuniversitarioUseCaseImpl` delegado a `PreuniversitarioChequeraService`
  - Modelo de dominio `AlumnoGuarani`: campo `alumnoId` renombrado a `alumno`; nuevo campo `cantidadReadmisiones`
- refactor(baja): `BajaException` movido a `hexagonal/baja/application/exception/`
- refactor(chequeraSerie): `ChequeraSerieMapper` movido de `core/util/` a `hexagonal/chequeraSerie/infrastructure/web/mapper/`
- refactor(articulo): `ArticuloException` movido a `hexagonal/articulo/application/exception/`
- chore(logging): Añadido `@Slf4j` y logging con `\n\n` en `AlumnoGuaraniDtoMapper`, `MailChequeraService`, `AsientoService`

### Removed
- Eliminación de repositorios legacy: `ArancelPorcentajeRepository.java`, `ArancelTipoRepository.java`, `AsientoRepository.java`
- Eliminación de servicio legacy: `ArancelPorcentajeService.java`
- Eliminación de controladores legacy: `ArancelPorcentajeController.java`

> Basado en análisis profundo de `git diff HEAD` (64 archivos modificados, +693/-1075 líneas, incluyendo cambios locales en Tool.java) y `pom.xml` (versión 3.28.0 → 3.29.0).

## [3.28.0] - 2026-06-23
### Added
- feat(guarani): Nuevo módulo `alumnoGuarani` con arquitectura hexagonal para integración con sistema Guarani
  - Nuevo modelo de dominio `AlumnoGuarani` (aggregate root) con relaciones a `PersonaGuarani`, `PropuestaGuarani`, `UbicacionGuarani`
  - Nuevos modelos de dominio: `PersonaGuarani`, `DocumentoPrincipalGuarani`, `TipoDocumentoGuarani`, `ContactoGuarani`, `UbicacionGuarani`, `PropuestaGuarani`, `PropuestaTipoGuarani`
  - Nuevo puerto de entrada: `CreatePreuniversitarioUseCase` con método `createPreuniversitario(AlumnoGuarani)`
  - Nuevo puerto de entrada: `CheckAllPreuniversitarioWithoutChequeraUseCase` con método `desmarcarEnviados(List<AlumnoDeteccionRequest>)`
  - Nuevo caso de uso: `CreatePreuniversitarioUseCaseImpl` con orquestación completa de creación de chequera preuniversitaria (Persona, Domicilio, ChequeraSerie, ChequeraTotal, ChequeraAlternativa, ChequeraCuota)
  - Nuevo caso de uso: `CheckAllPreuniversitarioWithoutChequeraUseCaseImpl` para detección de preuniversitarios sin chequera
  - Nuevo servicio de aplicación: `AlumnoGuaraniService` como fachada de casos de uso
  - Nuevo controlador REST: `AlumnoGuaraniController` con endpoints:
    - `POST /api/tesoreria/core/guarani/alumno/create/preuniversitario`
    - `POST /api/tesoreria/core/guarani/alumno/desmarcar/enviadas`
  - Nuevos DTOs: `AlumnoGuaraniRequest`, `AlumnoDeteccionRequest`, `ChequeraContextFromGuaraniInternal`, y DTOs para cada sub-modelo Guarani
  - Nuevo mapper: `AlumnoGuaraniDtoMapper` para conversión DTO ↔ dominio (202 líneas, mapeo recursivo de árbol anidado)
- feat(guarani): Nueva utilidad `Tool.convert2Tesium()` para conversión de ubicación/propuesta Guarani a contexto Tesoreria (geograficaId, facultadId, tipoChequeraId)

### Changed
- chore(deps): Eliminada dependencia `spring-boot-starter-log4j2` (versionada explícitamente 4.1.0) — gestionada por Spring Boot parent POM 4.1.0
- refactor(geografica): Actualización en `JpaGeograficaRepositoryAdapter` para compatibilidad con nuevo módulo
- refactor(mail): Ajuste menor en `MailChequeraService` (3 líneas modificadas)

> Basado en análisis profundo de `git diff HEAD` (29 archivos modificados, +1205/-12 líneas) y `pom.xml` (versión 3.27.0 → 3.28.0).

## [3.27.0] - 2026-06-19
### Added
- feat(reservaVacante): Extended `vencimiento` from 2 to 60 days in `CreateReservaVacanteUseCaseImpl.createReservaVacante()`
  - `plusDays(2)` → `plusDays(60)` for more flexible reservation window
- feat(reservaVacante): Custom `importe` override from `ReservaVacanteRequest`
  - If `importe` is non-null and non-zero in the request, it overrides `Campanha.getValorReserva()`
  - New `BigDecimal importe` field in `ReservaVacanteRequest` DTO
  - Enables manual importe specification per reservation
- feat(reservaVacante): Added `jsonify()` structured logging method to `ReservaVacanteRequest` DTO
- chore(logging): Added `jsonify()` debug log of `ReservaVacanteRequest` in `CreateReservaVacanteUseCaseImpl`

### Fixed
- fix(domicilio): Added missing `@JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ssXX")` annotation to `fecha` field in `Domicilio`, `DomicilioRequest`, and `DomicilioResponse`
  - Completes ISO 8601 compliance for Domicilio module (was missed in v3.26.1)

> Basado en análisis profundo de `git diff HEAD --cached` (5 archivos modificados, +15/-2 líneas) y `pom.xml` (versión 3.26.1 → 3.27.0).

## [3.26.1] - 2026-06-18
### Fixed
- fix(core): Extendida corrección ISO 8601 a todas las entidades del proyecto (61 archivos)
  - Migración del patrón `@JsonFormat` de `yyyy-MM-dd'T'HH:mm:ssZ` a `yyyy-MM-dd'T'HH:mm:ssXX` en todos los modelos Java y Kotlin del proyecto
  - Afecta modelos de dominio, entidades JPA, DTOs y vistas en los paquetes `model/`, `kotlin/model/` y `hexagonal/*/entity/`
  - Garantiza cumplimiento completo con el estándar ISO 8601 (incluye el separador `:` en el offset de zona horaria)

### Changed
- refactor(core): Unificado formato de fecha ISO 8601 en modelos restantes no cubiertos en v3.26.0
  - `model/`: ChequeraClase, ChequeraCuotaPersona, ChequeraIncompleta, ChequeraKey, ChequeraPagoReemplazo, ContratoFactura, CuentaMovimientoAsiento, CuentaSearch, CuotaDeuda, CuotaDeudaPayPerTic, Debito, DomicilioHistorico, DomicilioKey, FacturacionElectronica, IngresoAsiento, LegajoKey, LectivoCuota, PayPerTic, TipoPagoFechaAcreditacion, TipoPagoFechaPago
  - `kotlin/model/`: Asiento, BancoMovimiento, ChequeraCuotaReemplazo, ChequeraEliminada, ChequeraImpresionCabecera, ChequeraImpresionDetalle, ChequeraPago, ChequeraPagoAsiento, ChequeraSerieReemplazo, CuentaMovimiento, Ejercicio, Entrega, Lectivo, Legajo, Plan, ProveedorMovimiento, ProveedorPago, Usuario, ValorMovimiento, ChequeraCuotaDto, ChequeraSerieDto, LectivoDto, AsientoInternal, ClickPagosEntity, ChequeraCuotaDeuda, ChequeraSerieAlta, ChequeraSerieAltaFull
  - `kotlin/model/dto/`: ChequeraCuotaDto, ChequeraSerieDto, LectivoDto
  - `extern/model/dto/`: InscripcionDto
  - Entidades hexagonales: BajaEntity, ChequeraSerieEntity, ContratoEntity, CuentaEntity, DomicilioEntity, MercadoPagoContextEntity

> Basado en análisis profundo de `git diff HEAD` (61 archivos modificados, +115/-115 líneas) y `pom.xml` (versión 3.26.0 → 3.26.1).

## [3.26.0] - 2026-06-15
### Added
- feat(mercadopagoContext): New `FindActiveByReservaVacanteIdUseCase` for retrieving active MP context by `reservaVacanteId` (UUID)
  - New input port: `FindActiveByReservaVacanteIdUseCase` with method `findActiveByReservaVacanteId(UUID)`
  - New use case: `FindActiveByReservaVacanteIdUseCaseImpl` with delegation to repository
  - New repository method: `findByReservaVacanteIdAndActivo(UUID, Byte)` in `MercadoPagoContextRepository`
  - New JPA method: `findByReservaVacanteId(UUID)` in `JpaMercadoPagoContextRepository`
  - Adapter method: `findByReservaVacanteIdAndActivo()` in `JpaMercadoPagoContextRepositoryAdapter`
- feat(mercadopagoContext): New `PreferenceVacanteClient` Feign client for creating vacante preferences via `tesoreria-mercadopago-service`
- feat(mercadopagoContext): Added `jsonify()` method to `MercadoPagoContext` domain model for structured logging
- feat(reservaVacante): MercadoPago integration on reservation creation
  - `CreateReservaVacanteUseCaseImpl` now creates MP context via `MercadoPagoCoreService.createContextVacante()` and preference via `PreferenceVacanteClient.createPreference()`
  - New `createContextVacante()` and `buildResponseVacante()` methods in `MercadoPagoCoreService`
- feat(reservaVacante): Added `Campanha campanha` domain field to `ReservaVacante` model for enriched responses
- feat(reservaVacante): Enhanced `ReservaVacanteResponse` with `initPoint` from MercadoPagoContext and reorganized `estado` field
  - `ReservaVacanteDtoMapper` injects `MercadoPagoContextService` to resolve `initPoint` for each response
  - Field order: `estado` moved before `importe`, new `initPoint` field added
- feat(reservaVacante): `FindReservaVacanteUseCaseImpl` enriches domain model with `Campanha` association and structured `jsonify()` logging

### Changed
- refactor(mercadopagoContext): Renamed `makeContext()` → `makeContextCuota()` in both `MercadoPagoCoreService` and `MercadoPagoCoreController` for semantic clarity
  - Updated `MercadoPagoCoreController.makeContext()` caller
  - Updated `GetDeudaPersonaUseCaseImpl` reference
- fix(chequeraCuota): Consolidated ISO 8601 date format pattern from `yyyy-MM-dd'T'HH:mm:ssZ` to `yyyy-MM-dd'T'HH:mm:ssXX` across all entities
  - `ChequeraCuotaEntity`: 3 `@JsonFormat` patterns updated
  - `MercadoPagoContext`: 4 `@JsonFormat` patterns updated (fechaVencimiento, lastVencimientoUpdated, fechaPago, fechaAcreditacion)
  - `MercadoPagoContextDto`: 1 `@JsonFormat` pattern updated
  - `ReservaVacante`, `ReservaVacanteEntity`, `ReservaVacanteResponse`: new `@JsonFormat` with correct pattern
- fix(mercadopagoContext): Corrected `isCuotaAvailable()` logic from `!=` to `==` comparisons for `pagado`, `baja`, `compensada` fields
- refactor(reservaVacante): Removed `@Transactional` from `CreateReservaVacanteUseCaseImpl`
- refactor(dto): `UMPreferenceMPDto` extended with `ReservaVacante` field alongside `ChequeraCuotaEntity`
- refactor(reservaVacante): `PreferenceClient.createPreference()` method signature simplified to single line
- chore(logging): Added `@Slf4j` and structured `jsonify()` logging in `ReservaVacanteDtoMapper`

> Basado en análisis profundo de `git diff HEAD` (21 archivos modificados, +166/-19 líneas) y `pom.xml` (versión actual 3.25.0).

## [3.25.0] - 2026-06-15
### Added
- feat(mercadoPagoContext): New `reservaVacanteId` (UUID) field and domain associations `ChequeraCuota`/`ReservaVacante`
  - `MercadoPagoContext.domain.model.MercadoPagoContext`: new fields `reservaVacanteId`, `chequeraCuota` (domain), `reservaVacante` (domain)
  - `MercadoPagoContextEntity`: new field `reservaVacanteId`, `@OneToOne` associations to `ChequeraCuotaEntity` and `ReservaVacanteEntity`
  - `MercadoPagoContextMapper`: bidirectional mapping of new fields, injection of `ChequeraCuotaMapper` and `ReservaVacanteMapper`
  - `MercadoPagoContextRequest`/`MercadoPagoContextResponse`: expose `reservaVacanteId` in API
  - `MercadoPagoContextDtoMapper`: mapping of `reservaVacanteId` and domain associations between DTOs and domain
- feat(chequeraCuota): New Java `ChequeraCuotaEntity` replacing Kotlin `ChequeraCuotaEntity.kt`
  - `ChequeraCuotaEntity.java` in `hexagonal/chequeraCuota/infrastructure/persistence/entity/` with Lombok annotations (`@Getter`, `@Setter`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`)
  - Extends `Auditable`, maps to `chequera_cuota` table with `@Table` and `@UniqueConstraint`
  - `ChequeraCuotaMapper.toDomain()` updated to use the new Java entity instead of Kotlin entity
  - All references updated across 20+ files (services, controllers, facade services)

### Changed
- refactor(chequeraSerie): Moved `ChequeraSerie` domain model from `hexagonal/chequeraCuota/domain/model/` to correct module `hexagonal/chequeraSerie/domain/model/`
  - Package renamed from `um.tesoreria.core.hexagonal.chequeraCuota.domain.model` to `um.tesoreria.core.hexagonal.chequeraSerie.domain.model`
  - Updated imports in `ChequeraCuotaService`, `CalculateDeudaUseCase`, `GetDeudaPersonaUseCaseImpl`, `ChequeraSerieMapper`
  - Resolves cross-module domain model misplacement
- refactor(chequeraCuota): Replace all legacy Kotlin imports (`ChequeraCuotaEntity.kt`) with new Java entity imports across ~30 files
  - `ChequeraCuotaService`, `ChequeraPagoService`, `ChequeraSerieAltaFullService`, `ChequeraCuotaDeudaService`
  - `ChequeraService`, `FormulariosToPdfService`, `MailChequeraService`, `MercadoPagoCoreService`, `ProcessBajaService`, `SpoterService`
  - `ChequeraCuotaRepository`, `UMPreferenceMPDto`, `ClickPagosEntity`, `ChequeraCuotaDeuda.kt`, `ChequeraPagoEntity.kt`
- refactor(chequeraCuota): `ChequeraCuotaService.update()` migrated from `.Builder()` pattern to Lombok `.builder()` pattern

> Basado en análisis profundo de `git diff HEAD` (30+ archivos modificados/renombrados, +410/-230 líneas), `pom.xml` (versión 3.24.0 → 3.25.0) y cambios locales staged no commiteados.

## [3.24.0] - 2026-06-15
### Added
- feat(reservaVacante): Nuevo `FindReservaVacanteUseCase` con endpoint `GET /{reservaVacanteId}`
  - Nuevo puerto de entrada: `FindReservaVacanteUseCase` con método `findByReservaVacanteId(UUID)`
  - Nuevo caso de uso: `FindReservaVacanteUseCaseImpl` que busca reserva + persona + domicilio
  - Nuevo endpoint en `ReservaVacanteController`: `GET /api/tesoreria/core/umhub/reservaVacante/{reservaVacanteId}`
  - Integración con `PersonaService` y `DomicilioService` para enriquecer respuesta
- feat(reservaVacante): Nuevos campos `importe` (BigDecimal) y `vencimiento` (OffsetDateTime) en modelo de dominio `ReservaVacante`
  - `ReservaVacante.domain.model.ReservaVacante`: nuevos campos `importe` y `vencimiento`
  - `ReservaVacanteEntity`: persistencia de `importe` y `vencimiento`
  - `ReservaVacanteMapper`: mapeo bidireccional de `importe` y `vencimiento`
  - `ReservaVacanteResponse`: expone `importe` y `vencimiento` en respuestas REST
  - `CreateReservaVacanteUseCaseImpl`: importe obtenido de `Campanha.getValorReserva()`, vencimiento calculado como 2 días desde ahora (fin del día, UTC-3)
- feat(campanha): Nuevo campo `valorReserva` (BigDecimal) en modelo de dominio `Campanha`
  - `Campanha.domain.model.Campanha`: nuevo campo `valorReserva` para importe de reserva
  - `CampanhaEntity`: persistencia del campo `valorReserva`
  - `CampanhaMapper`: mapeo bidireccional de `valorReserva` entre entidad y dominio
  - `CampanhaRequest`/`CampanhaResponse`: exponen `valorReserva` en API REST
  - `CampanhaDtoMapper`: mapeo de `valorReserva` entre DTOs y dominio
  - `JpaCampanhaRepositoryAdapter.update()`: actualización parcial del campo `valorReserva`

### Changed
- refactor(domicilio): Migración completa del módulo Domicilio a arquitectura hexagonal
  - `Domicilio` (modelo Kotlin) reemplazado por `Domicilio` (modelo de dominio Java) en `hexagonal/domicilio/domain/model/`
  - `DomicilioService` movido de `core/service/` a `hexagonal/domicilio/application/service/`
  - Método `add(Domicilio, boolean)` renombrado a `create(Domicilio)` con firma simplificada
  - Método `update(Domicilio, Long, boolean)` cambiado a `update(Long, Domicilio)` (cambio de orden de parámetros)
  - `DomicilioException` movido de `core/exception/` a `hexagonal/domicilio/application/exception/`
  - Actualización de referencias en `MailChequeraService`, `NotificacionService`, `PayPerTicFileService`, `SincronizeService`, `SpoterService`
- refactor(persona): Migración del modelo `PersonaEntity` a modelo de dominio `Persona` en arquitectura hexagonal
  - `PersonaEntity` → `Persona` domain model en `hexagonal/persona/domain/model/`
  - Método `add(PersonaEntity)` renombrado a `create(Persona)` con retorno `Persona`
  - Actualización de referencias en `PayPerTicFileService`, `SpoterService`
- refactor(mercadoPagoContext): Migración completa del módulo MercadoPagoContext a arquitectura hexagonal
  - `MercadoPagoContext` movido de `core/model/` a `hexagonal/mercadoPagoContext/domain/model/`
  - `MercadoPagoContextService` movido de `core/service/` a `hexagonal/mercadoPagoContext/application/service/`
  - Actualización de referencias en `MercadoPagoCoreService`, `PagoService`
- refactor(chequeraCuota): Renombrado de `ChequeraCuota` (Kotlin) a `ChequeraCuotaEntity` (Java) en múltiples servicios
  - `ProcessBajaService`, `ChequeraCuotaDeudaService`, `ChequeraSerieAltaFullService`, `SpoterService` actualizados
- refactor(logging): Eliminación de métodos privados de logging con serialización Jackson manual
  - `MailChequeraService`: 7 métodos `log*()` eliminados, reemplazados por `jsonify()` inline
  - `SpoterService`: 8 métodos `log*()` eliminados, reemplazados por `Jsonifier` utilitaria
- refactor(payPerTic): Migración de `PayPerTicFileService` de inyección `@Autowired` a `@RequiredArgsConstructor`
  - Mejora de tipos: `Integer` → `int` en variables de bucle y contadores
  - Reemplazo de `e.printStackTrace()` por `log.error(e.getMessage())`
  - Simplificación de catch: unificación de excepciones `FileNotFoundException` + `IOException` → solo `IOException`
- refactor(sincronize): `SincronizeService` actualizado para usar nueva API de `DomicilioService` hexagonal
  - Cambio de `findFirstByPersonaId()` (retorno directo) a `orElse(new Domicilio())`
  - Cambio de `add(domicilio, true)` a `create(domicilio)` y `update(domicilio, domicilioId, true)` a `update(domicilioId, domicilio)`
- chore(banner): Simplificación del banner de texto de consola en `banner.txt`
- refactor(notificacion): `NotificacionService` actualizado para usar modelos de dominio hexagonales
  - `DomicilioException` importado desde nuevo paquete hexagonal
  - `Domicilio` importado desde modelo de dominio hexagonal
  - `DomicilioEntity` importado desde entidad JPA hexagonal
- chore(deps): Actualización de dependencias principales
  - `spring-boot-starter-log4j2`: 4.0.5 → 4.1.0
  - `mysql-connector-j`: 9.6.0 → 9.7.0
  - `guava`: 33.5.0-jre → 33.6.0-jre
  - `springdoc-openapi`: 3.0.2 → 3.0.3
  - `openpdf`: 3.0.3 → 3.0.5
  - Nueva propiedad `lombok.version`: 1.18.38
  - Eliminado `commons-lang3` de `dependencyManagement` (gestionado por Spring Boot parent POM)

> Basado en análisis profundo de `git diff HEAD` (archivos modificados en working tree), `git log` y `pom.xml` (versión 3.23.0 → 3.24.0).

## [3.23.0] - 2026-06-13
### Added
- feat(campanha): Nuevo campo `created` (LocalDateTime) en modelo de dominio `Campanha`
  - `Campanha.domain.model.Campanha`: nuevo campo `created` para fecha de creación
  - `CampanhaResponse`: expone el campo `created` en respuestas REST
  - `CampanhaMapper`: mapeo bidireccional del campo `created` entre entidad y dominio
  - `CampanhaDtoMapper`: mapeo del campo `created` de dominio a DTO de respuesta

### Changed
- refactor(campanha): Actualización parcial (partial update) en `JpaCampanhaRepositoryAdapter.update()`
  - Cambio de reemplazo completo de entidad a carga de entidad existente con actualización selectiva de campos no nulos
  - `CampanhaEntity.setCreated()` invocado explícitamente en `CampanhaMapper.toEntity()` para preservar el campo `created`

> Basado en análisis profundo de `git diff HEAD` (5 archivos modificados, +20/-8 líneas).

## [3.22.0] - 2026-06-13
### Added
- feat(campanha): Nuevo módulo Campanha con arquitectura hexagonal completa
  - Modelo de dominio: `Campanha` con campos `campanhaId` (UUID), `nombre`, `activa`
  - Puertos de entrada (5): `CreateCampanhaUseCase`, `GetCampanhaByIdUseCase`, `GetAllCampanhasUseCase`, `UpdateCampanhaUseCase`, `DeleteCampanhaUseCase`
  - Puerto de salida: `CampanhaRepository` con métodos CRUD completos
  - Casos de uso: Implementaciones completas en `application/usecases/` con inyección de dependencias
  - Servicio de aplicación: `CampanhaService` con delegación a casos de uso y retornos `Optional`
  - Adaptador JPA: `JpaCampanhaRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `CampanhaEntity` con herencia de `Auditable` y mapeo a tabla `campanha`
  - Repositorio JPA: `JpaCampanhaRepository` con consultas por identificación
  - Mapper: `CampanhaMapper` para conversión entidad ↔ dominio
  - Controlador REST: `CampanhaController` con endpoints CRUD bajo `GET/POST/PUT/DELETE /api/tesoreria/umhub/campanha/`
  - DTOs: `CampanhaRequest` y `CampanhaResponse`
  - DTO Mapper: `CampanhaDtoMapper` para conversión DTO ↔ dominio
  - Excepción: `CampanhaException` para manejo de errores del dominio

### Changed
- chore(deps): Actualización de Spring Boot de 4.0.6 a 4.1.0
- chore(deps): Actualización de Kotlin de 2.3.21 a 2.4.0
- chore(deps): Actualización de Spring Cloud de 2025.1.0 a 2025.1.2
- refactor(service): Migración de `ChequeraIncompletaService` de inyección `@Autowired` a `@RequiredArgsConstructor` con campo `final`

> Basado en análisis profundo de `git diff HEAD` (25 archivos modificados, +488/-6 líneas) y cambios en `pom.xml`, `ChequeraIncompletaService`, y nuevo módulo `hexagonal/umhub/campanha/`.

## [3.21.2] - 2026-05-28
### Fixed
- fix(model): Add `@Serial` annotation to `serialVersionUID` in serializable model classes
  - `PersonaBeneficiario`, `ChequeraIncompleta`, `ChequeraKey`, `ChequeraPreuniv` now use `@Serial` for proper serialization metadata

### Changed
- refactor(model): Rename `personaEntity` field to `persona` in model classes for naming consistency
  - `PersonaBeneficiario`, `ChequeraIncompleta`, `ChequeraKey`, `ChequeraPreuniv`: field `personaEntity` → `persona`
  - `SheetService`: Updated references from `getPersonaEntity()` → `getPersona()` to match renamed field
  - Consistency with `ContratoEntity` naming convention established in v3.20.0

> Basado en análisis profundo de `git diff HEAD` (5 archivos modificados, +17/-9 líneas).

## [3.21.1] - 2026-05-21
### Fixed
- fix(tables): Add missing `@Table(name = ...)` annotations to `BajaEntity` and `ChequeraSerieEntity` for explicit table mapping
  - `BajaEntity` now has `@Table(name = "baja")` for consistent ORM mapping
  - `ChequeraSerieEntity` now has `@Table(name = "chequera_serie")` for explicit table reference
- fix(chequeraSerie): Exclude soft-deleted chequeras in `findLastPreuniversitario` query
  - Method changed from `findFirstBy...` (single result) to `findAllBy...` (list)
  - Filters out chequeras with associated baja records via `BajaService.findAllByChequeraIdIn()`
  - Prevents returning "dada de baja" chequeras as the last preuniversitario record

### Changed
- chore(deps): Remove explicit version pin for `commons-lang3` (managed by Spring Boot parent POM 4.0.6)

> Basado en análisis profundo de `git diff HEAD` (5 archivos modificados, +21/-10 líneas) y cambios en `pom.xml`, `BajaEntity`, `ChequeraSerieEntity`, `ChequeraSerieService`, `JpaChequeraSerieRepository`.

## [3.21.0] - 2026-05-21
### Changed
- refactor(chequeraSerie): Migración completa del módulo ChequeraSerie a arquitectura hexagonal con Java
  - Eliminación de `ChequeraSerie.kt` (Kotlin) del paquete `core/kotlin/model/`
  - Creación de `ChequeraSerieEntity.java` en `hexagonal/chequeraSerie/infrastructure/persistence/entity/` con anotaciones Lombok (`@Getter`, `@Setter`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`)
  - Creación de `JpaChequeraSerieRepository.java` en `hexagonal/chequeraSerie/infrastructure/persistence/repository/`
  - `ChequeraSerieService` movido de `core/service/` a `hexagonal/chequeraSerie/application/service/`
  - `ChequeraSerieController` movido de `core/controller/` a `hexagonal/chequeraSerie/infrastructure/web/controller/`
  - Eliminación de `ChequeraSerieRepository.java` legacy del paquete `core/repository/`
  - Actualización de referencias de `ChequeraSerie` a `ChequeraSerieEntity` en `PersonaService`, `ChequeraCuota.kt`, `ChequeraCuotaReemplazo.kt`, `ChequeraCuotaDeuda.kt`, `ChequeraCuotaService`, `ChequeraPagoService`, `LectivoService`, y servicios facade (`SheetService`, `ChequeraService`, `FormulariosToPdfService`, `MailChequeraService`, `PayPerTicFileService`, `ProcessBajaService`, `SincronizeService`, `SpoterService`, `TipoChequeraSedeService`)
  - Actualización de `ChequeraSerieMapper` para mapear desde `ChequeraSerieEntity`
  - Actualización de `Debito.java` para usar `ChequeraSerieEntity`
- refactor(baja): Migración completa del módulo Baja a arquitectura hexagonal con Java
  - Eliminación de `Baja.kt` (Kotlin) del paquete `core/kotlin/model/`
  - Creación de `BajaEntity.java` en `hexagonal/baja/infrastructure/persistence/entity/` con anotaciones Lombok
  - Creación de `JpaBajaRepository.java` en `hexagonal/baja/infrastructure/persistence/repository/`
  - `BajaService` movido de `core/service/` a `hexagonal/baja/application/service/`
  - `BajaController` movido de `core/controller/` a `hexagonal/baja/infrastructure/web/controller/`
  - Eliminación de `BajaRepository.java` legacy del paquete `core/repository/`
  - Actualización de referencias en `ChequeraCuotaController`, `ProcessBajaController`, `ProcessBajaService`, `ChequeraService`

> Basado en análisis profundo de `git diff HEAD` (34 archivos modificados, +598/-554 líneas).

## [3.20.0] - 2026-05-20
### Changed
- refactor(contrato): Renombrado de campo `personaEntity` a `persona` en `ContratoEntity`
  - Campo de relación `@ManyToOne` renombrado de `personaEntity` a `persona` para consistencia de nomenclatura
  - Actualización de `SheetService` para usar `getPersona()` en lugar de `getPersonaEntity()` al generar hojas de cálculo de contratos
- refactor(chequeraSerie): Renombrado de campo `personaEntity` a `persona` en vistas `ChequeraSerieAlta` y `ChequeraSerieAltaFull`
  - Campo de relación renombrado en ambos modelos Kotlin para consistencia con `ContratoEntity`
  - `ChequeraSerieAltaFullService` actualizado con null-safe `Objects.requireNonNull(getPersona())` en logging

> Basado en análisis profundo de `git diff HEAD` (5 archivos modificados, +8/-7 líneas).

## [3.19.1] - 2026-05-18
### Fixed
- fix(chequeraCuota): Agregado filtro `baja=0` en consulta de cuotas filtradas para excluir registros soft-deleted
  - Nueva query `findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndBajaAndImporte1GreaterThan` en `ChequeraCuotaRepository`
  - `ChequeraCuotaService.findAllCuotasFiltradas()` actualizado para usar la nueva query con `baja = (byte) 0`
  - La query anterior sin filtro `baja` podía retornar registros con soft-delete, causando resultados inconsistentes
  - Método anterior comentado y reemplazado por nueva implementación con filtro de baja

> Basado en análisis profundo de `git diff HEAD` (2 archivos modificados, +12/-2 líneas).

## [3.19.0] - 2026-05-13
### Added
- feat(contrato): Nuevo módulo Contrato con arquitectura hexagonal completa
  - Modelo de dominio: `Contrato` con campos `contratoId`, `personaId`, `documentoId`, `desde`, `facultadId`, `planId`, `materiaId`, `geograficaId`, `cargoMateriaId`, `primerVencimiento`, `cargo`, `montoFijo`, `canonMensual`, `canonMensualSinAjuste`, `hasta`, `canonMensualLetras`, `canonTotal`, `canonTotalLetras`, `meses`, `mesesLetras`, `ajuste`, y método `jsonify()`
  - Puertos de entrada (9): `CreateContratoUseCase`, `DeleteContratoUseCase`, `GetAllContratosAjustablesUseCase`, `GetAllContratosByFacultadUseCase`, `GetAllContratosByPersonaUseCase`, `GetAllContratosVigentesUseCase`, `GetContratoByIdUseCase`, `SaveAllContratosUseCase`, `UpdateContratoUseCase`
  - Puerto de salida: `ContratoRepository` con métodos `create`, `findById`, `findAllByFacultad`, `findAllAjustable`, `findAllVigente`, `findAllByPersona`, `update`, `saveAll`, `deleteById`
  - Casos de uso: Implementaciones completas en `application/usecases/` con inyección de dependencias
  - Servicio de aplicación: `ContratoService` con delegación a casos de uso y retornos `Optional`
  - Adaptador JPA: `JpaContratoRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `ContratoEntity` con anotaciones Lombok (`@Getter`, `@Setter`, `@Builder`), herencia de `Auditable`, y `@Builder.Default` para campos con valores por defecto
  - Repositorio JPA: `JpaContratoRepository` con consultas por facultad, persona, ajustable, vigente
  - Mapper: `ContratoMapper` para conversión entidad ↔ dominio
  - Controlador REST: `ContratoController` con endpoints `GET /contrato/ajustable/{referencia}`, `GET /contrato/vigente/{referencia}`, `GET /contrato/persona/{personaId}/{documentoId}`, `GET /contrato/{contratoId}`, `PUT /contrato/{contratoId}`, `PUT /contrato/`
  - DTOs: `ContratoRequest` para entrada y `ContratoResponse` para respuestas HTTP
  - DTO Mapper: `ContratoDtoMapper` para conversión DTO ↔ dominio

### Changed
- refactor(contrato): Migración completa de módulo Contrato a arquitectura hexagonal
  - Eliminación de `Contrato.java` (modelo legacy) del paquete `core/model/` → renombrado a `ContratoEntity.java` en `hexagonal/contrato/infrastructure/persistence/entity/`
  - Eliminación de `ContratoRepository.java` del paquete `core/repository/`
  - Eliminación de `ContratoService.java` del paquete `core/service/`
  - Eliminación de `ContratoController.java` del paquete `core/controller/`
  - Actualización de referencias en `ContratoPeriodo.java`, `ContratoFacturaService.java`, `ContratoToolService.java`, `SheetService.java`, `CursoCargoContratadoResponse.java`, `CursoCargoContratadoDtoMapper.java` para usar la nueva estructura hexagonal
  - `ContratoToolService` y `ContratoFacturaService` actualizados para usar `ContratoService` hexagonal con `Optional` y manejo de `ContratoException`
  - `SheetService`: líneas comentadas de datos de persona reactivadas usando `contratoPeriodo.getContrato().getPersonaEntity()`
- refactor(contrato): Migración de `ContratoEntity` de `@Data` a `@Getter`/`@Setter`/`@Builder` para consistencia con otros módulos hexagonales

> Basado en análisis profundo de `git diff HEAD` (39 archivos, +793/-229 líneas).

## [3.18.0] - 2026-05-09
### Added
- feat(facultad): Nuevo módulo Facultad con arquitectura hexagonal completa
  - Modelo de dominio: `Facultad` con campos `facultadId`, `nombre`, `codigoempresa`, `server`, `dbadm`, `dsn`, `cuentacontable`, `apiserver`, `apiport`, `fechaAuditoria`, `usuarioAuditoria`
  - Puertos de entrada: `GetAllFacultadesUseCase`, `GetFacultadByIdUseCase`, `GetFacultadesFiltradasUseCase`
  - Puerto de salida: `FacultadRepository` con métodos `findAll()`, `findAllIn(List<Integer>)`, `findById(Integer)`
  - Casos de uso: `GetAllFacultadesUseCaseImpl`, `GetFacultadByIdUseCaseImpl`, `GetFacultadesFiltradasUseCaseImpl`
  - Servicio de aplicación: `FacultadService` con métodos `findAll()`, `findFacultades()`, `findByFacultadId(Integer)`, y métodos legacy view `findAllByLectivoId`, `findAllByPersona`, `findAllByDisenho`
  - Adaptador JPA: `JpaFacultadRepositoryAdapter` con mapeo dominio ↔ entidad y orden por `facultadId`
  - Entidad JPA: `FacultadEntity` con anotaciones Lombok, herencia de `Auditable`, y mapeo a tabla `facultad`
  - Repositorio JPA: `JpaFacultadRepository` con métodos `findAllByFacultadIdIn(List<Integer>)` y `findByFacultadId(Integer)`
  - Mapper: `FacultadMapper` para conversión entidad → dominio
  - Controlador REST: `FacultadController` con endpoints `GET /facultad/`, `GET /facultad/facultades`, `GET /facultad/{facultadId}`, y legacy view endpoints `GET /facultad/lectivo/{lectivoId}`, `GET /facultad/bypersona/{personaId}/{documentoId}/{lectivoId}`, `GET /facultad/disenho/{lectivoId}/{geograficaId}`
  - DTO: `FacultadResponse` para respuestas HTTP con datos completos de facultad
  - DTO Mapper: `FacultadDtoMapper` para conversión dominio → DTO

### Changed
- refactor(facultad): Migración completa de módulo Facultad a arquitectura hexagonal
  - Eliminación de `Facultad.kt` (modelo Kotlin) del paquete `core/kotlin/model/`
  - Eliminación de `FacultadRepository.java` del paquete `core/repository/`
  - Eliminación de `FacultadService.java` del paquete `core/service/`
  - Eliminación de `FacultadController.java` del paquete `core/controller/`
  - Actualización de referencias de `um.tesoreria.core.kotlin.model.Facultad` a `um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.entity.FacultadEntity` en todos los modelos, servicios y controladores que dependían de la entidad legacy (~20+ archivos afectados)

> Basado en análisis profundo de `git diff HEAD` (archivos creados, eliminados y modificados, incluyendo cambios locales no commiteados).

## [3.17.0] - 2026-05-08
### Added
- feat(dependencia): Nuevo módulo Dependencia con arquitectura hexagonal completa
  - Modelo de dominio: `Dependencia` con campos `dependenciaId`, `nombre`, `acronimo`, `facultadId`, `geograficaId`, `cuentaHonorariosPagar`, `fechaAuditoria`, `usuarioAuditoria`, relaciones a `Facultad`, `Geografica`, `Cuenta`, y método `getSedeKey()`
  - Puertos de entrada: `GetAllDependenciasUseCase`, `GetDependenciaByIdUseCase`, `UpdateDependenciaUseCase`
  - Puerto de salida: `DependenciaRepository` con métodos `findAll()`, `findById(Integer)`, `save(Dependencia)`
  - Casos de uso: `GetAllDependenciasUseCaseImpl`, `GetDependenciaByIdUseCaseImpl`, `UpdateDependenciaUseCaseImpl`
  - Servicio de aplicación: `DependenciaService` con métodos `findAll()`, `findByDependenciaId(Integer)`, `update(Integer, Dependencia)`
  - Adaptador JPA: `JpaDependenciaRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `DependenciaEntity` con anotaciones Lombok, relaciones `@OneToOne` a `Facultad`, `GeograficaEntity`, `CuentaEntity`, y herencia de `Auditable`
  - Repositorio JPA: `JpaDependenciaRepository` con métodos `findAllByOrderByNombre()` y `findByDependenciaId(Integer)`
  - Mapper: `DependenciaMapper` para conversión dominio ↔ entidad con inyección de `GeograficaMapper` y `CuentaMapper`
  - Controlador REST: `DependenciaController` con endpoints `GET /dependencia/`, `GET /dependencia/{dependenciaId}`, `PUT /dependencia/{dependenciaId}`
  - DTOs: `DependenciaRequest` para entrada y `DependenciaResponse` para respuestas HTTP con datos completos de relaciones
  - DTO Mapper: `DependenciaDtoMapper` para conversión entre DTOs y modelo de dominio
  - Refactorización de `UbicacionEntity` para usar nueva estructura

### Changed
- refactor(dependencia): Migración completa de módulo Dependencia a arquitectura hexagonal
  - Eliminación de `Dependencia.kt` (modelo Kotlin) del paquete `core/kotlin/model/`
  - Eliminación de `DependenciaRepository.java` del paquete `core/repository/`
  - Eliminación de `DependenciaService.java` del paquete `core/service/`
  - Eliminación de `DependenciaController.java` del paquete `core/controller/`

### Fixed
- fix(proveedor): Manejo de campos nulos en creación y actualización de proveedores
  - Validación de `emailInterno` en `CreateProveedorUseCaseImpl.createProveedor()` con asignación a string vacío si es nulo
  - Validación de `emailInterno` en `UpdateProveedorUseCaseImpl.updateProveedor()` con asignación a string vacío si es nulo
  - Validación de `habilitado` en `CreateProveedorUseCaseImpl.createProveedor()` con asignación a `(byte) 0` si es nulo
  - Validación de `habilitado` en `UpdateProveedorUseCaseImpl.updateProveedor()` con asignación a `(byte) 0` si es nulo

### Changed
- refactor(proveedor): Migración de `ProveedorRequest` de `@Data` a `@Getter`/`@Setter`/`@Builder` para consistencia
  - Nuevas anotaciones: `@Getter`, `@Setter`, `@NoArgsConstructor`, `@AllArgsConstructor`, `@Builder` reemplazando `@Data`

> Basado en análisis profundo de `git diff HEAD` (25 archivos modificados, +421/-197 líneas, incluyendo cambios locales no commiteados).

## [3.16.0] - 2026-05-07
### Added
- feat(articulo): Enriquecimiento de respuestas con objeto `Cuenta` vía `CuentaService`
  - Nuevo campo `Cuenta cuenta` en `ArticuloSearchResponse` para incluir datos de cuenta asociada
  - Nuevo campo `articuloId` en `ArticuloRequest` para especificar ID en creación
  - Los endpoints `GET /articulo/{id}`, `POST /articulo/search` y `GET /articulo/page` ahora resuelven y adjuntan el objeto `Cuenta` completo cuando `numeroCuenta` está presente

### Changed
- refactor(articulo): Cambio de `@Data` a `@Getter`/`@Setter` en `Articulo` para mayor control de mutabilidad
- refactor(articulo): Renombrado de campo `cuenta` a `numeroCuenta` en `ArticuloSearch`, `ArticuloKey`, `ArticuloSearchResponse` y mappers para claridad semántica
  - Compatibilidad BD asegurada vía `@Column(name = "cuenta")` en `ArticuloKey`
- refactor(articulo): Migración de `@Data` a `@Getter`/`@Setter` + `@Serial` en `ArticuloKey`
- refactor(dto): Uso de importación `OffsetDateTime` en lugar de FQCN en `ArticuloSearch` y `ArticuloSearchResponse`

> Basado en análisis profundo de `git diff HEAD` (8 archivos modificados, +72/-27 líneas).

## [3.15.0] - 2026-05-07
### Added
- feat(facturaPendiente): Nuevo módulo FacturaPendiente con arquitectura hexagonal completa
  - Modelo de dominio: `FacturaPendiente` con campos `proveedorMovimientoId`, `razonSocial`, `cuit`, `cbu`, `fechaComprobante`, `fechaVencimiento`, `observaciones`, `comprobante`, `debita`, `prefijo`, `numeroComprobante`, `importeFactura`, `importePagado`
  - Puerto de entrada: `GetFacturasPendientesUseCase` con método `getFacturasPendientes(OffsetDateTime, OffsetDateTime)`
  - Puerto de salida: `FacturaPendienteRepository` con métodos `updateFechaPagoInProveedorPago()`, `findFacturasPendientes(OffsetDateTime, OffsetDateTime)`
  - Caso de uso: `GetFacturasPendientesUseCaseImpl` con lógica de negocio
  - Servicio de aplicación: `FacturaPendienteService` con método `findAllFacturasPendientesBetweenDates`
  - Adaptador JPA: `JpaFacturaPendienteRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `FacturaPendienteEntity` con anotaciones Lombok e `@Immutable`
  - Repositorio JPA: `JpaFacturaPendienteRepository` con consultas nativas SQL
- feat(sheet): Actualización de `SheetService` para nuevos campos en hojas de cálculo
  - Agregado campo `cbu` en generación de hojas de facturas pendientes
  - Agregado campo `fechaVencimiento` con formato UTC
  - Agregado campo `observaciones` (concepto de factura)

### Changed
- refactor(facturaPendiente): Migración completa a arquitectura hexagonal
  - Eliminación de `FacturaPendiente.kt` (Kotlin) de `core/kotlin/model/view/`
  - Eliminación de `FacturaPendienteService.java` de `core/service/view/`
  - Migración de `FacturaPendienteRepository.kt` a Java en `hexagonal/facturaPendiente/infrastructure/persistence/repository/`
  - Actualización de `SheetService` para usar nuevo servicio hexagonal `FacturaPendienteService`
  - Migración de uso de `jsonify()` a utilitaria `Jsonifier` en `SheetService`

### Removed
- Eliminación de tests obsoletos `ChequeraCuotaControllerTest.java`, `ProveedorMovimientoControllerTest.java`

> Basado en análisis profundo de `git diff HEAD` (13 archivos modificados, +120/-156 líneas).

## [3.14.0] - 2026-05-06

El formato está basado en [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
y este proyecto adhiere a [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [3.14.0] - 2026-05-06
### Added
- feat(ubicacion): Nuevo módulo Ubicacion con arquitectura hexagonal
  - Modelo de dominio: `Ubicacion` con campos `ubicacionId`, `nombre`, `dependenciaId`, `geograficaId`
  - Puertos de entrada: `GetAllUbicacionesUseCase`, `GetUbicacionesBySedeUseCase`
  - Puerto de salida: `UbicacionRepository` con métodos `findAll()`, `findAllByGeograficaId(Integer)`
  - Casos de uso: `GetAllUbicacionesUseCaseImpl`, `GetUbicacionesBySedeUseCaseImpl`
  - Servicio de aplicación: `UbicacionService` con métodos `findAll()`, `findAllBySede(Integer)`
  - Adaptador JPA: `JpaUbicacionRepositoryAdapter` con mapeo a entidad JPA
  - Mapper: `UbicacionMapper` para conversión dominio ↔ entidad
  - Entidad JPA: `UbicacionEntity` con anotaciones Lombok y relación a `DependenciaEntity`
  - Controlador REST: `UbicacionController` con endpoints GET
  - DTO: `UbicacionResponse` para respuestas HTTP
- feat(ubicacionArticulo): Nuevo módulo UbicacionArticulo con arquitectura hexagonal
  - Modelo de dominio: `UbicacionArticulo` con relaciones a `Ubicacion`, `Articulo`, `Cuenta`
  - Puertos de entrada: `GetAllUbicacionArticulosUseCase`, `GetUbicacionArticuloUseCase`, `GetUbicacionArticulosByArticuloUseCase`, `SaveUbicacionArticuloUseCase`
  - Puerto de salida: `UbicacionArticuloRepository` con métodos CRUD y búsquedas
  - Casos de uso: `GetAllUbicacionArticulosUseCaseImpl`, `GetUbicacionArticuloUseCaseImpl`, `GetUbicacionArticulosByArticuloUseCaseImpl`, `SaveUbicacionArticuloUseCaseImpl`
  - Servicio de aplicación: `UbicacionArticuloService` con métodos `findAll()`, `save()`, `findAllByArticuloId()`, `getByUbicacionAndArticulo()`
  - Adaptador JPA: `JpaUbicacionArticuloRepositoryAdapter` con lógica de upsert usando `findByUbicacionIdAndArticuloId`
  - Mapper: `UbicacionArticuloMapper` con mapeo de relaciones anidadas
  - Entidad JPA: `UbicacionArticuloEntity` con restricción única `(ubicacionId, articuloId)`
  - Controlador REST: `UbicacionArticuloController` con endpoints CRUD
  - DTOs: `UbicacionArticuloRequest`, `UbicacionArticuloResponse`

### Changed
- refactor(core): `SheetService` actualizado para usar nuevos modelos de dominio
- refactor(model): `Entrega.kt` actualizado con cambios en modelo
- refactor(model): `FacturaPendiente.kt` actualizado con nuevos campos
- refactor(dto): `AsignacionCostoDto` y `CostoParameterDto` actualizados para usar modelos de dominio
- refactor(legacy): Eliminación de controladores legacy `UbicacionController.java` y `UbicacionArticuloController.java` del paquete `core/controller/`
- refactor(legacy): Eliminación de servicios legacy `UbicacionService.java` y `UbicacionArticuloService.java` del paquete `core/service/`
- refactor(legacy): Eliminación de repositorios legacy `UbicacionRepository.java` y `UbicacionArticuloRepository.java` del paquete `core/repository/`

> Basado en análisis profundo de `git diff HEAD` (47 archivos modificados, +723/-246 líneas).

## [3.13.0] - 2026-05-05
### Added
- feat(articulo): Completitud de migración hexagonal y nuevas funcionalidades (commit afbeb02)
  - Nuevo puerto de entrada: `GetPaginatedArticulosUseCase` con método `getPaginated(int page, int size)`
  - Nuevo caso de uso: `GetPaginatedArticulosUseCaseImpl` con implementación de paginación usando `Pageable`
  - Nuevo caso de uso: `SearchArticulosUseCaseImpl` para búsqueda de artículos por criterio
  - Nuevo modelo: `ArticuloSearch` para criterios de búsqueda con campo `search`
  - Nuevos métodos en `ArticuloRepository`: `findPaginated(Pageable)`, `search(String criterio)`
  - Nuevo endpoint en `ArticuloController`: `GET /articulo/page?page=X&size=Y` que retorna `PaginatedResponse<ArticuloResponse>`
  - Nuevo endpoint en `ArticuloController`: `GET /articulo/search?criterio=X`
  - Nuevo DTO: `ArticuloSearchResponse` para respuestas de búsqueda
- feat(proveedor): Mejoras en módulo Proveedor
  - Actualización de `ProveedorSearch` con nuevos campos para búsquedas avanzadas
  - Nuevos endpoints en `ProveedorController` para búsquedas

### Changed
- refactor(articulo): Reorganización de paquetes
  - `ArticuloKey.java`, `ArticuloKeyRepository.java`, `ArticuloKeyRepositoryCustom.java` movidos de `core/` a `hexagonal/articulo/infrastructure/persistence/repository/`
  - Mappers actualizados para soportar nuevos modelos

### Removed
- `ArticuloKeyService.java` eliminado (funcionalidad movida a casos de uso específicos)

> Basado en análisis profundo de `git diff HEAD` (24 archivos modificados, +160/-45 líneas) y commits afbeb02, 4b9e84e.

## [3.12.0] - 2026-05-04
### Added
- feat(articulo): Completitud de migración de módulo Artículo a arquitectura hexagonal
  - Nuevos modelos de dominio: `Articulo` y `ArticuloSearch` con Lombok
  - Puertos de entrada: `CreateArticuloUseCase`, `DeleteArticuloUseCase`, `GetAllArticulosUseCase`, `GetArticuloByIdUseCase`, `GetNewArticuloUseCase`, `SearchArticulosUseCase`, `UpdateArticuloUseCase`
  - Puerto de salida: `ArticuloRepository` con métodos CRUD completos
  - Casos de uso: Implementaciones completas en `application/usecases/`
  - Servicio de aplicación: `ArticuloService` refactorizado con inyección de casos de uso
  - Adaptador JPA: `JpaArticuloRepositoryAdapter` con implementación completa
  - Mappers: `ArticuloMapper` (dominio ↔ JPA) y `ArticuloDtoMapper` (dominio ↔ DTO)
  - DTOs: `ArticuloRequest`, `ArticuloResponse`, `ArticuloSearchResponse`
  - Controlador REST: `ArticuloController` migrado con endpoints CRUD y manejo de `ResponseEntity`
- refactor(core): `CostoParameterDto` y `CostoParameterService` actualizados para usar modelo de dominio `Articulo`

### Changed
- refactor(articulo): Reestructuración de paquetes a arquitectura hexagonal
- `JpaArticuloRepository` simplificado a solo consultas específicas
- `ArticuloController` migrado a DTOs y `ArticuloDtoMapper`

> Basado en análisis profundo de `git diff HEAD` (25 archivos modificados).

## [3.11.0] - 2026-05-03
### Added
- feat(articulo): Migración de módulo Artículo a arquitectura hexagonal
  - Nueva entidad JPA: `ArticuloEntity` en `hexagonal/articulo/infrastructure/persistence/entity/` con anotaciones Lombok
  - Nuevo repositorio: `JpaArticuloRepository` con métodos `findByArticuloId`, `findTopByOrderByArticuloIdDesc`
  - Nuevo servicio de aplicación: `ArticuloService` en `hexagonal/articulo/application/service/`
  - Nuevo controlador REST: `ArticuloController` en `hexagonal/articulo/infrastructure/web/controller/` con `@RequiredArgsConstructor`
  - Relación `@OneToOne` con `CuentaEntity` en `ArticuloEntity`

### Changed
- refactor(articulo): Migración completa de módulo Artículo a arquitectura hexagonal
  - Eliminación de `Articulo.kt` (modelo Kotlin) del paquete `core/kotlin/model/`
  - Eliminación de `ArticuloRepository.java` del paquete `core/repository/`
  - Eliminación de `ArticuloService.java` del paquete `core/service/`
  - Eliminación de `ArticuloController.java` del paquete `core/controller/`
  - Actualización de referencias en `EntregaDetalle.kt`, `ProveedorArticulo.kt`, `UbicacionArticulo.java`, `AsignacionCostoDto.java`, `CostoParameterDto.java`, `CostoParameterService.java`
- fix(auth): Corrección de espacio extra en `ResponseStatusException` en `AuthController`

> Basado en análisis profundo de `git diff HEAD` (14 archivos modificados, +156/-98 líneas).

## [3.10.0] - 2026-05-03
### Added
- feat(proveedor): Mejora de modelo de datos y refactorización de DTOs en módulo Proveedor
  - Nuevo campo `cbu` en `ProveedorSearch`, `ProveedorSearchEntity`, `ProveedorResponse` y `ProveedorSearchResponse`
  - Nuevo campo `Cuenta cuenta` (objeto dominio) en `ProveedorResponse` y `ProveedorSearchResponse` para incluir datos de cuenta asociada
  - Renombrado de campo `cuenta` a `numeroCuenta` en `ProveedorSearch`, `ProveedorSearchEntity` y `ProveedorSearchResponse`

### Changed
- refactor(proveedor): Refactorización de DTOs para usar patrón Builder de Lombok
  - `ProveedorResponse` y `ProveedorSearchResponse` ahora usan `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`
  - `ProveedorDtoMapper.toResponse()` y `toSearchResponse()` refactorizados para usar `builder()` en lugar de setters manuales
  - Cambio de `@Data` a `@Getter`/`@Setter` en `ProveedorSearchEntity`, `ProveedorResponse` y `ProveedorSearchResponse`
  - `ProveedorMapper` actualizado para mapear nuevos campos (`numeroCuenta`, `cbu`)

> Basado en análisis profundo de `git diff HEAD` (6 archivos modificados, +67/-44 líneas).

## [3.9.0] - 2026-05-02
### Added
- feat(proveedor): Implementación de paginación en módulo Proveedor
  - Nuevo puerto de entrada: `GetPaginatedProveedoresUseCase` con método `getPaginatedProveedores(int page, int size)`
  - Nuevo modelo genérico: `PaginatedResponse<T>` para respuestas paginadas (data, totalElements, totalPages, currentPage, pageSize)
  - Nuevo caso de uso: `GetPaginatedProveedoresUseCaseImpl` con implementación de paginación
  - Nuevo método en puerto de salida `ProveedorRepository`: `findAll(Pageable pageable)`
  - Actualización de `JpaProveedorRepositoryAdapter` con soporte para paginación vía `Page<ProveedorEntity>`
  - Nuevo endpoint en `ProveedorController`: `GET /proveedor/page?page=X&size=Y` que retorna `PaginatedResponse<ProveedorResponse>`
  - Actualización de `ProveedorService` con método `getPaginated(int page, int size)`

> Basado en análisis profundo de `git diff HEAD` (7 archivos modificados, +101 líneas).

## [3.8.0] - 2026-05-02
### Added
- feat(cuenta): Implementación completa de casos de uso CRUD para módulo Cuenta
  - Nuevos casos de uso: `CreateCuentaUseCase`, `DeleteCuentaUseCase`, `GetAllCuentasUseCase`, `GetCuentaByCuentaContableIdUseCase`, `GetCuentaByNumeroCuentaUseCase`, `RecalculaGradosUseCase`, `SaveAllCuentasUseCase`, `SearchCuentasUseCase`, `UpdateCuentaUseCase`
  - Nuevos DTOs: `CuentaRequest`, `CuentaResponse`, `CuentaSearchResponse`
  - Nuevo mapper: `CuentaDtoMapper` para conversión dominio ↔ DTO
  - Controlador `CuentaController` actualizado con todos los endpoints REST
- feat(proveedor): Mejora de módulo Proveedor con búsqueda avanzada
  - Nueva entidad `ProveedorSearchEntity` para búsquedas
  - Nuevo repositorio `JpaProveedorSearchRepository` con consultas personalizadas
  - Refactorización de paquetes: adaptador movido a `infrastructure/persistence/adapter/`

### Changed
- refactor(service): Actualización de `BalanceService`, `ContabilidadService`, `SheetService` para usar nuevas estructuras hexagonales
- refactor(proveedor): Reestructuración de paquetes de Proveedor (adaptador movido a `infrastructure/persistence/adapter/`)
- refactor(model): Actualización de `Ejercicio.kt` con cambios en modelo

> Basado en análisis profundo de `git diff HEAD` (47 archivos modificados, +894/-447 líneas).

## [3.7.0] - 2026-05-02
### Added
- feat(hexagonal): Nuevo módulo Cuenta con arquitectura hexagonal
  - Entidad JPA: `CuentaEntity` en `hexagonal/cuenta/infrastructure/persistence/entity/` con anotaciones Lombok
  - Repositorio: `CuentaRepository` en `hexagonal/cuenta/infrastructure/persistence/repository/` con métodos de consulta personalizados
  - Servicio de aplicación: `CuentaService` en `hexagonal/cuenta/application/service/` con lógica de negocio
  - Controlador REST: `CuentaController` en `hexagonal/cuenta/infrastructure/web/controller/` con endpoints REST
  - Métodos de consulta: `findAllByGradoAndNumeroCuentaGreaterThan`, `findAllByNumeroCuentaIn`, `findAllByGradoAndNumeroCuentaBetween`
  - Métodos de búsqueda: `findByNumeroCuenta`, `findByCuentaContableId`
  - Operaciones CRUD: `add`, `update`, `delete`, `saveAll`
  - Utilidad: `recalculaGrados()` para recalcular grados de cuentas
  - Integración con `CuentaSearchService` para búsquedas avanzadas

### Changed
- refactor(cuenta): Migración de módulo Cuenta a arquitectura hexagonal
  - Eliminación de `Cuenta.kt` (modelo Kotlin) del paquete `core/kotlin/model/`
  - Eliminación de `CuentaRepository.java` del paquete `core/repository/`
  - Eliminación de `CuentaService.java` del paquete `core/service/`
  - Eliminación de `CuentaController.java` del paquete `core/controller/`
  - Creación de estructura hexagonal en `hexagonal/cuenta/` con capas domain, application, infrastructure
  - Actualización de `BalanceService`, `CompraService`, `ContabilidadService` para usar nueva estructura
  - Migración de modelos Kotlin a Java: `Articulo.kt`, `Bancaria.kt`, `BancoMovimiento.kt`, `CuentaMovimiento.kt`, `Dependencia.kt`, `SetupEntity.kt`, `Valor.kt`
  - Actualización de `UbicacionArticulo.java` y `CuentaMovimientoAsiento.java` para usar nuevas entidades
  - `CuentaEntity` con relación `@OneToOne` a `GeograficaEntity`
  - Uso de `Auditable` como clase base para auditoría

> Basado en análisis profundo de `git diff HEAD` (19 archivos modificados, +161/-146 líneas).

## [3.6.0] - 2026-05-02
### Added
- feat(hexagonal): Nuevo módulo Auth con arquitectura hexagonal para autenticación
  - Modelo de dominio: `UsuarioAuth` con validación de login/password (SHA-256)
  - Caso de uso: `LoginUseCaseImpl` con lógica de autenticación robusta y manejo de mayúsculas/minúsculas
  - Servicio de aplicación: `AuthService` como fachada del dominio
  - Adaptador JPA: `JpaUsuarioAuthRepositoryAdapter` con `UsuarioAuthMapper`
  - Controlador REST: `AuthController` con endpoint de login
  - DTOs: `LoginRequest` y `LoginResponse` para entrada/salida
- feat(hexagonal): Nuevo módulo Geografica con arquitectura hexagonal
  - Modelo de dominio: `Geografica` para entidades geográficas
  - Casos de uso: `GetAllGeograficasUseCase`, `GetGeograficaByIdUseCase`, `GetGeograficasBySedeUseCase`
  - Servicio de aplicación: `GeograficaService` con integración a `GeograficaLectivoService`
  - Adaptador JPA: `JpaGeograficaRepositoryAdapter` con `GeograficaEntity`
  - Controlador REST: `GeograficaController` migrado a arquitectura hexagonal
  - DTO: `GeograficaResponse` para respuestas HTTP
- feat(hexagonal): Implementación completa del módulo Proveedor con arquitectura hexagonal
  - Modelos de dominio: `Proveedor` y `ProveedorSearch` con Lombok (`@Getter`, `@Setter`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`)
  - Puertos de entrada (Input Ports): `CreateProveedorUseCase`, `DeleteProveedorUseCase`, `GetAllProveedoresUseCase`, `GetLastProveedorUseCase`, `GetProveedorByCuitUseCase`, `GetProveedorByIdUseCase`, `SearchProveedoresUseCase`, `UpdateProveedorUseCase`
  - Puerto de salida (Output Port): `ProveedorRepository` con métodos `create`, `findByProveedorId`, `findByCuit`, `findLast`, `findAll`, `findAllByStrings`, `update`, `deleteById`
  - Casos de uso (Use Cases): Implementaciones completas en `application/usecases/` con inyección de dependencias
  - Servicio de aplicación: `ProveedorService` refactorizado para usar casos de uso con `Optional<Proveedor>` en retornos
  - Adaptador JPA: `JpaProveedorRepositoryAdapter` con implementación completa de `ProveedorRepository`
  - Mapper de persistencia: `ProveedorMapper` para conversión entre `Proveedor`/`ProveedorSearch` y entidades JPA
  - Mapper de DTO: `ProveedorDtoMapper` para conversión entre dominio y DTOs
  - DTOs: `ProveedorRequest`, `ProveedorResponse`, `ProveedorSearchResponse` para entrada/salida
  - Controlador REST: `ProveedorController` migrado completamente con manejo de `ResponseEntity<ProveedorResponse>` y `Optional`

### Changed
- refactor(model): Migración de `Geografica.kt` (Kotlin) a `GeograficaEntity.java`
  - Eliminación de modelo Kotlin en paquete `core/kotlin/model/`
  - Creación de entidad JPA en `hexagonal/geografica/infrastructure/persistence/entity/`
  - Actualización de `CursoHaberes.java` para usar `GeograficaEntity` en lugar de `Geografica`
- refactor(proveedor): Reestructuración completa de paquetes de Proveedor a arquitectura hexagonal
  - Migración de servicios y repositorios al paquete `hexagonal/proveedor/`
  - Nuevos modelos de dominio (`Proveedor`, `ProveedorSearch`) reemplazando `ProveedorEntity` en capa de dominio
  - `ProveedorService` refactorizado: retornos cambiados a `Optional<Proveedor>`, uso de casos de uso
  - `ProveedorController` refactorizado: uso de DTOs (`ProveedorRequest`, `ProveedorResponse`, `ProveedorSearchResponse`) y `ProveedorDtoMapper`
  - `JpaProveedorRepository` simplificado: solo interfaces de consulta, lógica movida a `JpaProveedorRepositoryAdapter`
  - Mappers agregados: `ProveedorMapper` (dominio ↔ JPA), `ProveedorDtoMapper` (dominio ↔ DTO)
  - Servicios externos (`NotificacionService`, `SheetService`) actualizados para usar nueva estructura

> Basado en análisis profundo de `git diff HEAD` (30 archivos modificados, +699/-165 líneas).
