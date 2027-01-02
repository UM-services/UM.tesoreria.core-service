# Servicio Core de Tesorería

[![Java](https://img.shields.io/badge/Java-25-blue.svg)](https://www.java.com/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2.0-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-2026.0.0-brightgreen.svg)](https://spring.io/projects/spring-cloud)
[![OpenFeign](https://img.shields.io/badge/OpenFeign-brightgreen.svg)](https://spring.io/projects/spring-cloud-openfeign)
[![Maven](https://img.shields.io/badge/Maven-3.8.8+-orange.svg)](https://maven.apache.org/)
[![MySQL](https://img.shields.io/badge/MySQL-blue.svg)](https://www.mysql.com/)
[![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-black.svg)](https://kafka.apache.org/)
[![JUnit](https://img.shields.io/badge/JUnit-6.0.3-green.svg)](https://junit.org/)
[![Docker](https://img.shields.io/badge/Docker-blue.svg)](https://www.docker.com/)
[![GitHub Actions](https://img.shields.io/badge/GitHub%20Actions-CI-2088FF?logo=githubactions&logoColor=white)](https://github.com/UM-services/UM.tesoreria.core-service/actions)
![Spring Data JPA](https://img.shields.io/badge/Spring%20Data%20JPA-Hibernate-6DB33F?logo=spring&logoColor=white)
![Prometheus](https://img.shields.io/badge/Prometheus-metrics-E6522C?logo=prometheus&logoColor=white)
![Apache POI](https://img.shields.io/badge/Apache%20POI-6.0.0-blue)
[![Springdoc OpenAPI](https://img.shields.io/badge/Springdoc%20OpenAPI-3.3.0-brightgreen.svg)](https://springdoc.org/)
![Spring Security](https://img.shields.io/badge/Spring%20Security-JWT-6DB33F?logo=springsecurity&logoColor=white)
[![Versión](https://img.shields.io/badge/versión-17.1.0-blue.svg)]()

## Descripción

Servicio core para la gestión de tesorería, implementado con Spring Boot 4.2.0.

**Versión actual (SemVer): 17.1.0**

## Novedades 17.1.0 (verificado en código)

- **feat(compras/compra)**: eliminación de órdenes de pago **anuladas** (`frmEliminarOrdenPago`) en `/api/tesoreria/core/pagos/ordenPago/eliminables` con la clave nueva `pagos.orden_pago.eliminar`: `GET /{ejercicioId}` (candidatas de la sede del usuario, marca de ejercicio bloqueado), `DELETE /{proveedorMovimientoId}` y `POST /{ejercicioId}/eliminar` (hasta 200 órdenes, una transacción por orden). Vive en `compras/compra` junto a `CompraService.deleteComprobante`, que se reutiliza sin cambios (libera de cada factura sólo lo aplicado por la orden).
- Antes de escribir bloquea la orden, sus aplicaciones y sus facturas (id ascendente) y rechaza sin efectos (409 con código): orden vigente o que no es OP, ejercicio cerrado (orden, anulación, facturas, valores, libro banco), asiento propio o que la referencia en `movcon`, asiento o contraasiento de un valor, libro banco conciliado o con asiento, valor compartido o no anulado, costos asignados y factura con saldo incoherente. Bloqueo vencido → `CONFLICTO_CONCURRENCIA`; integridad inesperada → `CONFLICTO_INTEGRIDAD`.
- **fix(pagos/ordenPago)**: el alta bloquea primero las facturas que cancela (`OrdenPagoReferenciaGateway.bloquearMovimientos`) y valida que cada asiento que va a grabar cuadre (422 sin efectos); el preview usa el mismo criterio y un bloqueo vencido en el alta responde 409.
- **Seguridad 17.0.0**: los tres endpoints exigen JWT y `@RequierePermiso("pagos.orden_pago.eliminar")` sin `permitirServicio` (un token de servicio recibe 403); el alcance por sede va por `OrdenPagoEliminacionSedePort`/`OrdenPagoEliminacionSedeAdapter` sobre `SedeAccessValidator`.
- Puertos públicos nuevos: `LockProveedorPagosByProveedorMovimientoIdPagoUseCase` (`pagos/proveedorPago`), `ExistsByProveedorMovimientoReferenciaUseCase` (`contable/cuentaMovimiento`) y `LockProveedorMovimientosByIdsUseCase` (`compras/proveedorMovimiento`); los bloqueos son consultas derivadas con `@Lock`, sin `@Query`. Sin DDL ni cambios de rutas existentes.

> Basado en `git diff` contra develop 17.0.0 (`29cb5e19`, 2027-01-02): endpoints y permiso nuevos, alta más estricta sin cambio de contrato ⇒ **minor** (`17.0.0` → `17.1.0`).

## Novedades 17.0.0 (verificado en código)

- **breaking(configuration/security)**: perímetro real con `spring-boot-starter-security` + `spring-boot-starter-oauth2-resource-server`. `CoreSecurityConfig` exige JWT en todas las rutas salvo la allowlist pública (`/actuator/health`, `/error`, `/api/tesoreria/core/auth/login`, `/jwks`, `/refresh`, `/logout` y `/service-token`); respuestas `401`/`403` en JSON. El header `X-User-Id`/`X-Usuario-Id` ya no se acepta como identidad si falta JWT. **Todo cliente debe enviar `Authorization: Bearer`**; los servicios internos usan token de servicio.
- **breaking(auth)**: se elimina `PUT /usuario/password` y la búsqueda por contraseña (`FindUsuarioByPasswordUseCase`); el login sólo busca por `login` y devuelve el mismo `401` para usuario inexistente, clave incorrecta o inactivo. Se eliminan `app.security.internal-token`/`APP_INTERNAL_TOKEN`, `X-Internal-Token` y `app.permissions.enforce`/`APP_PERMISSIONS_ENFORCE`.
- **feat(auth)**: contraseñas **Argon2id** (`PasswordHasher`, parámetros `app.security.password.argon2.*`); los hashes SHA-256 históricos se verifican y se rehashean en el próximo login exitoso. `docs/sql/V459__auth_password_argon2id.sql` amplía `usuario.password` a `VARCHAR(255)`.
- **feat(auth)**: refresh token opaco con rotación de un solo uso (`RefreshTokenService`, tabla `auth_refresh_token` de `docs/sql/V460__auth_refresh_token.sql`). `POST /auth/login`, `/auth/refresh` (requiere cookie `refresh_token` + header `X-Refresh-Request: 1`) y `/auth/logout`; cookie `HttpOnly`, `SameSite=Strict`, path `/api/tesoreria/core/auth`. Reuso de token rotado revoca la familia; `change-password` revoca todas las sesiones y emite una nueva.
- **feat(auth)**: access token de `900` s por defecto (`APP_JWT_TTL_SECONDS`), audiencias `APP_JWT_AUDIENCES` (default `tesoreria,tesoreria-core`), claves RSA PEM configurables (`APP_JWT_PRIVATE_KEY_LOCATION`, `APP_JWT_PUBLIC_KEY_LOCATION`, `APP_JWT_PREVIOUS_PUBLIC_KEY_LOCATIONS`, `APP_JWT_REQUIRE_CONFIGURED_KEY`), `kid` por thumbprint RFC 7638 y JWKS con clave activa + anteriores. En local, sin clave configurada, se sigue generando un par efímero.
- **feat(auth)**: bloqueo de login por usuario (`LoginAttemptService`, 5 intentos/15 min por defecto; `429` y eventos `SECURITY_EVENT`).
- **feat(configuration/security)**: tokens de servicio por cliente/audiencia (`POST /api/tesoreria/core/auth/service-token`, `app.security.service-clients`, TTL 300 s, `role SERVICE`); los clientes Feign a facturador, Mercado Pago y Guaraní los usan vía `InternalServiceTokenFeignConfig`/`ServiceTokenService`.
- **feat(configuration/security)**: `@PublicoEndpoint`, `@AutenticadoEndpoint` y `@RequierePermiso` (con `permitirServicio`), `RequierePermisoInterceptor` fail-closed, `ScopeEnforcementInterceptor`/`ScopeValidator` (sede/facultad) y `SecurityCoverageGuardTest` que exige clasificar todos los handlers REST y usar claves existentes en `permisos.yaml`.
- **feat(usuarios/permisos)**: `permisos.yaml` suma claves `administrador.usuarios.*` y de módulos (`chequeras.*`, `compras.*`, `contable.*`, `contratados.*`, `pagos.*`, `personas.*`, `sistema.*`, `umhub.*`, `auditoria.consultar`, `aura.checkout.generar`, `facturador.*`, `report.*`, `sender.*`); `roles.yaml` suma `AUDITORIA_LECTURA`, `OPERADOR_FACTURACION` y permisos en roles existentes. `GET /permisoEfectivo/usuario/{userId}` exige token propio o rol `ADMIN_TESORERIA`.
- **breaking(configuration)**: actuator expone sólo `health,info` (health probes, `show-details: never`), sin `prometheus`; Swagger/OpenAPI queda deshabilitado por defecto (`APP_SWAGGER_ENABLED=false`); la base exige `APP_SERVER`/`APP_USER`/`APP_PASSWORD` sin defaults; logging default `info` (`APP_LOGGING`).
- **DDL**: aplicar `docs/sql/V459__auth_password_argon2id.sql` y `docs/sql/V460__auth_refresh_token.sql` antes de desplegar (`ddl-auto: none`).
- **Diagramas**: nuevos/actualizados `docs/security-perimeter.mmd`, `docs/hexagonal-auth.mmd`, `docs/hexagonal-usuario.mmd`, `docs/hexagonal-permisoEfectivo.mmd`, `docs/dependencies.mmd`, `docs/hexagonal-guaraniCursada.mmd` y `docs/auditoria.mmd`.
- **Verificación no ejecutada en este flujo**: pruebas realizadas previamente por el usuario. No se ejecutaron `mvn`, tests, builds ni linters.

> Basado en `git diff HEAD` (árbol de trabajo, 2027-01-01; 241 archivos de código/configuración previos a esta preparación documental): seguridad JWT de perímetro, refresh/Argon2id, tokens de servicio, permisos obligatorios por endpoint y alcance, y endurecimiento de configuración; respecto de `16.2.1` es **major** (`16.2.1` → `17.0.0`) porque cierra endpoints, elimina `PUT /usuario/password` y retira el token interno/configuración previa.

## Novedades 16.2.1 (verificado en código)

- **fix(pagos/ordenPago)**: el texto del listado de órdenes de pago vuelve a ignorar tildes: beneficiario, concepto, titular y número de valor se filtran en la base, con Criteria en el slice dueño de cada tabla, y no en memoria. Entre slices viajan sólo ids acotados al ejercicio.
- **fix(pagos/ordenPago)**: un período con sólo órdenes de pago directas ya no responde 500.
- **Tests**: `OrdenPagoConsultaIT` (contra MySQL), `JpaValorMovimientoIdsQueryTest` y `JpaProveedorValorReferenciaQueryTest`.
- **Sin cambios de rutas, contrato, permisos, orden ni DDL.** Diagramas actualizados: `docs/hexagonal-ordenPago.mmd` y `docs/hexagonal-proveedorMovimiento.mmd`.

> Basado en `git diff origin/develop` (2026-12-31, develop en 16.2.0): corrección sin cambios de API pública ⇒ **patch** (`16.2.0` → `16.2.1`).

## Novedades 16.2.0 (verificado en código)

- **feat(contable/asientoInflacion)**: `POST /api/tesoreria/core/asientoInflacion/{ejercicioId}/{variante}` (rutas cortas `/asientoinflacion` y `/asientoInflacion`) con variante `resultado` o `bienes-uso`; calcula y graba el asiento en un solo paso y responde el resumen (`fecha`, `orden`, `vinculo`, `totalDebe`, `totalHaber`, `cuadra`, `lineas`). Variante desconocida → `400`, ejercicio inexistente → `404`, ejercicio bloqueado → `409` sin grabar nada.
- **refactor(contable/asientoInflacion)**: `AsientoInflacionService` unifica el cálculo de ambas variantes (`GenerarAsientoInflacionUseCase`), conserva orden por primera aparición de cuenta y el orden contable existente; `AsientoInflacionException` local, `AsientoInflacionDtoMapper` y DTOs de respuesta. Los GET `/resultado/{ejercicioId}` y `/bienesuso/{ejercicioId}` conservan su `204`.
- **Tests**: `AsientoInflacionControllerTest` y nuevos casos en `AsientoInflacionServiceTest`.
- **Sin cambios de DDL ni de los GET existentes.** Diagrama actualizado: `docs/hexagonal-asientoInflacion.mmd`.

> Basado en `git diff HEAD` (árbol de trabajo, 2026-12-31, sin commits; base `16.1.0`): nuevo endpoint `POST` con resumen y validaciones, sin cambios de contratos existentes ni DDL ⇒ **minor** (`16.1.0` → `16.2.0`). No ejecutado: pruebas realizadas previamente por el usuario.

- **feat(pagos/ordenPago)**: listado de órdenes de pago con `POST /api/tesoreria/core/pagos/ordenPago/search` (permiso `pagos.orden_pago.consultar`; comprobante 6 dentro del ejercicio, con al menos un valor, filtros por proveedor, fechas, número de valor y texto; un usuario de sede sólo ve su sede) y `PUT /api/tesoreria/core/pagos/ordenPago/{id}/datos` (permiso nuevo `pagos.orden_pago.editar`; sólo actualiza beneficiario y concepto).
- La consulta y la edición usan `OrdenPagoConsultaGatewayAdapter` y puertos públicos de los slices dueños (`compras/proveedorMovimiento`, `pagos/proveedorValor`, `pagos/valorMovimiento`, `compras/proveedor` y `contable/ejercicio`), sin entidad duplicada sobre `movprov`, sin SQL manual/JDBC ni `@Formula`.
- Sin cambios de DDL ni de rutas existentes.

> Basado en `git diff origin/develop` (2026-12-31, develop en 16.0.8): feature aditiva en `pagos/ordenPago` con dos endpoints nuevos y un permiso nuevo ⇒ **minor** (`16.0.8` → `16.1.0`).

## Novedades 16.0.8 (verificado en código)

- **fix(chequera/politicaArancelaria)**: `PoliticaArancelariaCalculoService` conserva el `importe3` registrado cuando no hay referencia y el importe saneado desde `importe3Original` quedaría por debajo; la regla devuelta pasa a `IMPORTE_CONSERVADO` y sólo se renueva el vencimiento (`vencimiento3Propuesto`). Si el saneado es igual o mayor al registrado se mantiene `SIN_REFERENCIA`; la guarda de orden contra `importe2` sigue usando `IMPORTE_REGISTRADO`. Sin cambios de rutas, DTOs, contratos REST, permisos, DDL ni dependencias.
- **Tests**: `PoliticaArancelariaCalculoServiceTest` agrega casos sin referencia con saneado menor e igual al registrado y con referencia menor al registrado; `PoliticaArancelariaPersonaServiceTest` verifica que conserva importe, renueva fecha, guarda y marca contextos pendientes con `IMPORTE_CONSERVADO`.
- **Verificación no ejecutada en este flujo**: pruebas realizadas previamente por el usuario. No se ejecutaron `mvn`, tests, builds ni linters. Verificación Mermaid: 154/154 `docs/*.mmd` validados con `mmdc 11.15.0` y 154/154 diagramas renderizados como SVG visible en Chrome headless sobre el visor HTTP local (`http://127.0.0.1:8766/index.html`), 0 SVG de error, sin excepciones ni promesas rechazadas (sólo 404 esperados de `dependency-tree.txt`, `issues.json`, `milestones.json` y `prs.json`). GitHub Pages aún sirve la publicación previa.

> Basado en `git diff HEAD` (árbol de trabajo, 2026-12-30; sin commits): 3 archivos en `src` (+75/−3); `PoliticaArancelariaCalculoService` conserva el `importe3` registrado sin referencia cuando el saneado queda por debajo (`IMPORTE_CONSERVADO`) y `pom.xml` fija `16.0.8`; corrección de cálculo sin cambio de API pública ni capacidad nueva ⇒ **patch** (`16.0.7` → `16.0.8`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 16.0.7 (verificado en código)

- **fix(docs)**: `docs/dependencies.mmd` entrecomilla la etiqueta `Spring Security OAuth2 JOSE (JWT RS256)` para que Mermaid CLI y el visor rendericen el diagrama sin error de sintaxis; `dependencies.mmd` ya estaba registrado en `docs/index.html`/`docs/script.js`.
- **fix(test)**: `src/test/resources/application.yml` usa una base H2 en memoria única por contexto de Spring (`jdbc:h2:mem:tesium_test_${random.uuid}`) para que el `create-drop` de un `@DataJpaTest` no vacíe la base de otro contexto en la misma JVM. Sin cambios en `src/main/java`.
- **Sin cambios de rutas, alias, contratos REST, permisos, dependencias, configuración de producción ni DDL**.
- **Verificación no ejecutada en este flujo**: pruebas realizadas previamente por el usuario. No se ejecutaron `mvn`, tests, builds ni linters. Verificación Mermaid: 154/154 `docs/*.mmd` validados con `mmdc 11.15.0` (workflow: `11.12.0`) y 154/154 diagramas renderizados como SVG visible en Chrome headless sobre el visor HTTP local (`http://127.0.0.1:8765/index.html`), 0 SVG de error, sin excepciones ni promesas rechazadas (sólo 404 esperados de `dependency-tree.txt`, `issues.json`, `milestones.json` y `prs.json`). GitHub Pages aún sirve la publicación previa.

> Basado en `git diff HEAD` (árbol de trabajo, 2026-12-24; sin commits): 2 archivos (+4/−2); `docs/dependencies.mmd` con la etiqueta `Spring Security OAuth2 JOSE (JWT RS256)` entrecomillada y `src/test/resources/application.yml` con base H2 única por contexto (`${random.uuid}`); `pom.xml` fija `16.0.7`; corrección de documentación/visor y de aislamiento de tests, sin cambio de API pública ni capacidad nueva ⇒ **patch** (`16.0.6` → `16.0.7`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 16.0.6 (verificado en código)

- **Estado final del refactor hexagonal (2026-12-24)**: todas las allowlists shrink-only quedaron en **0/0/0** entradas (`cross-slice-baseline.txt` 2 líneas de cabecera; `controller-entity-baseline.txt` y `query-annotation-baseline.txt` 1 línea cada una). No quedan fuentes `.kt`, paquetes `legacy/` ni `controller/`/`service/`/`repository/` raíz; **152 slices con capas** bajo `hexagonal/` y `Auditable` es la única clase de `model/`. `CrossSliceArchitectureGuardTest` valida capas reconocidas, dominio puro y prohíbe `client/`/`configuration/` en `application/` y `@EntityGraph`.
- **Cierre de limpieza cross-slice (2026-12-22 a 2026-12-24)**: se retiraron las 165 entradas restantes de `cross-slice-baseline.txt` en `auth`, `contratos/*`, `cobranza/*`, `personas/*`, `chequera/*`, `compras/*`, `contable/*`, `dependencias/*`, `guarani/*`, `mercadoPagoContext`, `pagos/*`, `umhub/consulta` y `usuarios/*`; modelos/DTOs/mappers locales, gateways outbound y puertos públicos en los slices dueños, preservando rutas, permisos, transacciones, DDL y JSON; sin `@Query`, SQL manual, `@EntityGraph` ni `@RequestParam` nuevos.
- **fix(contratos/cursoCargoContratado)**: `CursoCargoContratadoService` se movió de `application.service/` a `application/service/`, usa `CursoCargoContratadoRepository` y excepción local, y controller/mapper trabajan con dominio conservando `created`, `updated`, `periodo` y `contratadoPersona`.
- **refactor(guard y gateways finales)**: `SecuenciaAnual`, `SecuenciaAnualRepository` y `ReservaCorrelativoAnual` quedaron en `domain`/`infrastructure` de `compras/correlativo`; se agregaron `MercadoPagoPreferenceGateway`/`Adapter` y `EnvioSedeAccessGateway`/`Adapter`; `CrossSliceArchitectureGuardTest` exige capas reconocidas en todo archivo bajo `hexagonal/`.
- **refactor(legacy/json)**: eliminados los paquetes raíz muertos `core/extern/` (25 clases) y `core/exception/` (17 clases), los 5 modelos residuales no `Auditable` de `core/model/` y `Jsonifier`/`Jsonifyable` (0 métodos `jsonify()`); se quitó la dependencia y el bean `ModelMapper`. Mapeos explícitos en `ChequeraGatewayAdapter`, `ObjectMapper` de Spring inyectado en `AsientoIngresoJobMapper` y `JsonFacturacionAdapter`, y helper compartido en `KafkaConsumerConfig`.
- **test/docs/build**: tests reubicados a los paquetes de sus slices y `src/test/resources/application.yml` con `spring.jpa.open-in-view: false`; `docs/index.html`/`docs/script.js` registran los 154 `.mmd` (137 hexagonales, 41 contenedores/entradas nuevas); Dockerfile runtime-only con `.dockerignore` y JAR como artefacto en los workflows (`surefire.forkCount=2` en CI).
- **Sin cambios de rutas, alias, contratos REST, permisos, configuración obligatoria ni DDL**.
- **Verificación no ejecutada en este flujo**: pruebas realizadas previamente por el usuario. No se ejecutaron `mvn`, tests, builds ni linters. Verificación Mermaid local: 154/154 diagramas renderizados como SVG visible en Chrome headless sobre el visor HTTP local; 0 SVG de error; sin errores de consola ni promesas rechazadas (sólo 404 esperados de `dependency-tree.txt`, `issues.json`, `milestones.json` y `prs.json`).

> Basado en `git diff HEAD` (árbol de trabajo, 2026-12-24; sin commits): 773 archivos (400 modificados, 307 agregados, 50 eliminados y 16 renombrados); limpieza cross-slice completa hasta allowlists **0/0/0** (`2/1/1` líneas), guard de capas y gateways finales (`MercadoPagoPreferenceGateway`, `EnvioSedeAccessGateway`), `CursoCargoContratadoService` reubicado en `application/service/`; eliminados `core/extern/`, `core/exception/`, modelos muertos de `core/model/`, `ModelMapper`, `Jsonifier` y `Jsonifyable`; mapeos explícitos sin Jackson en `ChequeraGatewayAdapter`, `AsientoIngresoJobMapper` con `ObjectMapper` inyectado y `KafkaConsumerConfig` deduplicado; tests reubicados, perfil de tests con `open-in-view: false` y visor de documentación con los 154 diagramas; `pom.xml` fija `16.0.6`; sin cambio de API pública ni capacidad nueva ⇒ **patch** (`16.0.5` → `16.0.6`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 16.0.5 (verificado en código)

- **fix(persistencia JPA)**: se eliminaron las **10 consultas con `@EntityGraph`** de `src/main/java` (4 repositorios) y se reemplazaron por proyecciones Criteria/read models o fetch explícito con mapeo dentro de transacción (`JpaChequeraCuotaRepositoryCustomImpl`, `JpaChequeraCuotaDeudaRepositoryCustomImpl`, `JpaChequeraPagoRepositoryCustomImpl`, `JpaChequeraSerieRepositoryCustomImpl`, `JpaChequeraCuotaRepositoryAdapter`, `JpaChequeraCuotaDeudaRepositoryAdapter`, `JpaChequeraPagoRepositoryAdapter`). Evita `LazyInitializationException` con `spring.jpa.open-in-view: false`; `CrossSliceArchitectureGuardTest.noSeUsanAnotacionesEntityGraph` impide reintroducir la anotación. Nuevas guías `docs/persistencia-jpa-sin-sesion.md` y `docs/plan-eliminar-entitygraph.md`; `AGENTS.md` actualizado.
- **refactor(chequera/chequeraCuota)** (20 entradas retiradas de la allowlist): dominio puro con read models locales (`ChequeraCuotaFacultad`, `ChequeraCuotaTipoChequera`, `ChequeraCuotaProducto`, `ChequeraCuotaChequeraSerie` y anidados, `DeudaChequera`, `DeudaData`, `ChequeraCuotaSerieClave`); `ChequeraCuotaEntity`/`ChequeraCuotaMapper` escalares; `ChequeraCuotaReferenciaGateway`/`Adapter` y enrichers `ChequeraCuotaSerieEnricher`/`ChequeraCuotaDeudaEnricher` (`ObjectProvider`); consultas Criteria/derivadas sobre claves de serie con el nuevo `GetChequeraSerieClavesUseCase`; `DeudaChequeraResponse` conserva el JSON y los alias legacy (`tipoChequeraId`, `chequeraSerieId`).
- **refactor(chequera/chequeraSerie)** (23 entradas retiradas): `ChequeraSerieEntity` escalar y enriquecimiento por puertos públicos con `ChequeraSerieReferenciasResolver`; gateways `ChequeraSerieGateway`/`PreuniversitarioChequeraGateway` con adaptadores sobre puertos públicos; dominio sin imports de Spring en `ChequeraSerieOrden`/`ChequeraSeriePageRequest`/`ChequeraSeriePage`.
- **refactor(compras/pedidos)** (23 entradas: `compraCotizacion` 6, `compraFormalizacion` 4, `compraPedido` 5, `compraPedidoSecuencia` 3, `compraRecepcion` 5): gateways outbound con read models locales (`CompraPedidoItemDatos`, `CotizacionProcesoDatos`, `CompraFormalizacionDatos`, etc.) y puertos públicos nuevos (`CompraPedidoTransicionUseCase`, `FindPedidosAutorizadosUseCase`, `SumMontoEstimadoByPedidoIdsUseCase`, `CompraPedidoItemDatosUseCase`, `CompraCotizacionProcesoUseCase`, `CompraFormalizacionProcesoUseCase`, `ResolverMinimoCotizacionesUseCase`, `ReservarCorrelativoAnualUseCase` en `compras/correlativo`); correlativos anuales con reserva atómica compartida; `CompraPedidoController` y DTOs con ítems locales conservando el JSON.
- **refactor(contable)** (35 entradas retiradas): `asiento` (3), `cuentaMovimiento` (5), `asientoIngreso` (6), `asientoApertura` (4), `asientoCierre` (4), `asientoManual` (4), `movimientoConsulta` (3) y `lectivoTotalImputacion` (4) sin deuda cross-slice; modelos/DTOs/mappers locales, entidades/mappers escalares y gateways outbound (`AsientoAperturaGateway`, `AsientoCierreGateway`, `AsientoManualGateway`, `AsientoIngresoGateway`, `CuentaMovimientoEntregaGateway`, `MovimientoConsultaGateway`) sobre puertos públicos; `AsientoManualConflictoException` local conserva el `409 CONFLICTO`; `AperturaResponse`/`CierreResponse`/`AsientoManualResponse` y `LectivoTotalImputacionResponse` conservan el JSON.
- **allowlists de arquitectura**: `cross-slice-baseline.txt` queda en **165 entradas** (`167` líneas; 99 retiradas respecto de `16.0.4`); `controller-entity-baseline.txt` y `query-annotation-baseline.txt` vacías (0 entradas). `AGENTS.md`, `docs/README.md` y `docs/plan-refactor-hexagonal-slices.md` actualizados.
- **fix(docs)**: `docs/hexagonal-movimientoConsulta.mmd` actualizado y registrado en `docs/script.js`/`docs/index.html` (contenedor `hexagonal-movimientoConsulta`); diagramas actualizados: `hexagonal-asiento.mmd`, `hexagonal-asientoApertura.mmd`, `hexagonal-asientoCierre.mmd`, `hexagonal-asientoIngreso.mmd`, `hexagonal-asientoManual.mmd`, `hexagonal-chequeraCuota.mmd`, `hexagonal-chequeraPago.mmd`, `hexagonal-chequeraSerie.mmd`, `hexagonal-compraCotizacion.mmd`, `hexagonal-compraCotizacionTramo.mmd`, `hexagonal-compraFormalizacion.mmd`, `hexagonal-compraPedido.mmd`, `hexagonal-compraPedidoItem.mmd`, `hexagonal-compraPedidoSecuencia.mmd`, `hexagonal-compraRecepcion.mmd`, `hexagonal-consultas.mmd`, `hexagonal-cuentaMovimiento.mmd` y `hexagonal-lectivoTotalImputacion.mmd`.
- **Sin cambios de rutas, alias, contratos REST, permisos, configuración obligatoria ni DDL**; sin `@Query`, SQL escrito a mano, `@EntityGraph` ni `@RequestParam` nuevos.
- **Verificación no ejecutada en este flujo**: pruebas realizadas previamente por el usuario. No se ejecutaron `mvn`, tests, builds ni linters.

> Basado en `git diff HEAD` (árbol de trabajo, 2026-12-22): 434 archivos (+12569/−3759); eliminación de `@EntityGraph` en `src/main/java` y limpieza de deuda cross-slice en 11 slices (99 entradas retiradas de `cross-slice-baseline.txt`: 264 → 165), con proyecciones/read models, gateways outbound y DTOs locales que preservan rutas, permisos y JSON; `pom.xml` fija `16.0.5`; sin cambio de API pública ni capacidad nueva ⇒ **patch** (`16.0.4` → `16.0.5`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 16.0.4 (verificado en código)

- **refactor(chequera/eliminacion)** (3 entradas retiradas de la allowlist): `DesasignarChequeraUseCaseImpl` y `EliminarChequeraUseCaseImpl` dependen de `ChequeraEliminacionGateway`/`ChequeraEliminacionGatewayAdapter` sobre `GetChequeraSerieByUniqueUseCase`, `UpdateChequeraSerieUseCase`, `ExistsPagosByChequeraUseCase` y `ChequeraFacadeUseCase`; `ChequeraEliminacionController` usa `ChequeraSerieEliminacionException` local (mismos `404`) y evita importar el modelo `Usuario`. Se conservan `409` con pagos, desasignación, permisos y validación de sede.
- **refactor(chequera/reemplazo)** (3 entradas retiradas): `ChequeraReemplazoService`, `ChequeraReemplazoStore` y `ChequeraReemplazoController` usan `ChequeraReemplazoGateway` con adaptadores sobre puertos públicos (serie, totales, alternativas, cuotas, pagos, control y fachada). Se agregan `ReemplazoChequeraSolicitud`, `ControlReemplazo`, `ChequeraSerieReemplazoNoEncontradaException` y los puertos públicos `CrearChequeraSerieReemplazoUseCase`, `RestaurarChequeraCuotasReemplazoUseCase` y `CrearChequeraPagoReemplazoUseCase`, más `addControl`/`updateControl` en `ChequeraSerieControlUseCase`; se conservan copia/restauración en tablas `*_reemplazo`, control, validaciones, `409/400/404`, permisos y JSON.
- **refactor(chequera/proceso)** (2 entradas retiradas): `ProcesoChequeraService` y `ProcesoChequeraWorker` usan `ProcesoChequeraGateway`/`ProcesoChequeraGatewayAdapter` sobre los nuevos puertos públicos `AlcanceLockUseCase`, `GeneracionProcesoUseCase` y `EnvioProcesoUseCase`, más `GetUsuarioByIdUseCase`. Se conservan bloqueo por alcance, transición de estados, manejo de `GENERACION_SIN_BORRADORES`/`ENVIO_SIN_TAREAS`, worker, limpieza de bloqueos, purga, cancelación/reanudación, permisos y respuestas.
- **refactor(chequera/chequeraCuota, personas/persona)**: se agrega la proyección liviana `ChequeraCuotaDeudaPersona` y el puerto público `FindCuotasDeudaPersonaUseCase`/`FindCuotasDeudaPersonaUseCaseImpl`, con consulta Criteria de proyección de tupla en `JpaChequeraCuotaRepositoryCustomImpl` (sin `@Query` ni SQL manual); `GetDeudaPersonaUseCaseImpl` lo consume y `ChequeraCuotaService` deja de exponer `findAllByChequeraIds`/`findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIds`. Se conservan filtros, orden, importe, nombre de producto y JSON de deuda. Se agrega `RestaurarChequeraCuotasReemplazoUseCase` para restaurar cuotas del reemplazo.
- **allowlists de arquitectura**: `cross-slice-baseline.txt` queda en **264 entradas** (`266` líneas); `controller-entity-baseline.txt` y `query-annotation-baseline.txt` quedan vacías (0 entradas). `CrossSliceArchitectureGuardTest` en verde según el trabajo previo.
- **Sin cambios de rutas, alias, contratos REST, permisos, configuración obligatoria ni DDL**; sin `@Query`, SQL escrito a mano ni `@RequestParam` nuevos.
- **Documentación**: `docs/README.md` y `docs/plan-refactor-hexagonal-slices.md` actualizados; diagramas nuevos `docs/hexagonal-eliminacion.mmd`, `docs/hexagonal-reemplazo.mmd` y `docs/hexagonal-proceso.mmd`; actualizados `docs/hexagonal-chequeraCuota.mmd`, `docs/hexagonal-chequeraEliminacion.mmd`, `docs/hexagonal-chequeraReemplazo.mmd` y `docs/hexagonal-chequeraProceso.mmd`; los nuevos diagramas incorporados a `docs/script.js`/`docs/index.html`.
- **fix(docs)**: corregido el visor de GitHub Pages: se agregaron los contenedores faltantes (`hexagonal-asientoSueldos`, `hexagonal-compraRecepcion`, `hexagonal-consultas`, `hexagonal-contratados`), `docs/script.js` tolera contenedores faltantes/fallas parciales con `Promise.allSettled` y acepta comentarios `%%` antes de la cabecera Mermaid; verificado localmente con Chrome headless: 111 diagramas renderizados en conjunto como SVG y el restante (`hexagonal-tesoreriaEstado.mmd`) en prueba aislada tras habilitar comentarios `%%` iniciales.
- **Verificación no ejecutada en este flujo**: pruebas realizadas previamente por el usuario. El trabajo previo reporta `mvn clean test` con **2760 tests** en verde y verificación con contenedor reconstruido (`GET /api/tesoreria/core/chequeraCuotaReemplazo/chequera/1/2/999999/1` → `200 []`; `/api/tesoreria/core/proceso/chequera/procesos/pendientes` y `/lectivo/37` → `200 []`; `/procesos/999999999` → `404 PROCESO_INEXISTENTE`; `/api/tesoreria/core/chequera/estado/4/401/2303/1` sin cambios).

> Basado en `git diff HEAD` (staged, 2026-12-22): refactor interno de los slices `chequera/eliminacion`, `chequera/reemplazo` y `chequera/proceso` (8 entradas retiradas de la allowlist) y de `chequera/chequeraCuota`/`personas/persona`; se reemplazaron imports cross-slice/legacy por gateways outbound, read models/solicitudes locales, puertos públicos y excepciones locales, preservando rutas, permisos, transacciones, validaciones, status y JSON; `pom.xml` fija `16.0.4`; sin cambios de API pública ni capacidad nueva ⇒ **patch** (`16.0.3` → `16.0.4`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 16.0.3 (verificado en código)

- **refactor(hexagonal)**: se completó el refactor hexagonal de los slices legacy (Fases 0–5 y limpiezas residuales); no quedan paquetes `legacy/` en `hexagonal/` y las allowlists de arquitectura quedaron en **272/0/0** entradas (`cross-slice-baseline.txt` / `controller-entity-baseline.txt` / `query-annotation-baseline.txt`).
- **chore(deps)**: se eliminaron las 69 fuentes Kotlin legacy (`.kt`) reescritas a Java y se retiraron de `pom.xml` `kotlin-stdlib`, `jackson-module-kotlin` y `kotlin-maven-plugin` con sus plugins auxiliares; el proyecto queda sólo en Java 25.
- **fix(umhub/reservaVacante)**: la creación de la preferencia de Mercado Pago salió de la transacción (`ReservaVacanteRegistroService` commitea persona/domicilio/reserva/contexto y `CreateReservaVacanteUseCaseImpl` crea la preferencia después del commit, con compensación `preferencia_fallida` si falla).
- **Sin cambios de rutas, alias, contratos REST, permisos, configuración obligatoria ni DDL** en el alcance del refactor; se preservan los JSON legacy y los status de los controllers migrados. Sin `@Query`, SQL escrito a mano ni `@RequestParam` nuevos.
- Documentación actualizada: `docs/README.md`, `docs/plan-refactor-hexagonal-slices.md`, `docs/dependencies.mmd` y los diagramas `docs/hexagonal-*.mmd` afectados (nuevos y actualizados).
- **Verificación no ejecutada en este flujo**: pruebas realizadas previamente por el usuario.

> Basado en `git diff HEAD` (staged, 2026-12-21): 2747 archivos, +71509/−30509; `pom.xml` retira Kotlin y fija `16.0.3`; `CHANGELOG.md` promueve `[Unreleased]` a `16.0.3`; `README.md`, `docs/README.md` y diagramas actualizados. Sin cambios de API pública ni capacidad nueva; refactor interno + fix ⇒ **patch** (`16.0.2` → `16.0.3`). No ejecutado: pruebas realizadas previamente por el usuario.

## Eliminación de Kotlin (2026-12-19)

- Se migraron los **69 archivos `.kt` legacy** a Java; no quedan fuentes Kotlin en `src`.
- Los 69 archivos legacy fueron migrados a Java y luego integrados a los slices hexagonales en las Fases 0–4 y las partes 1–3c, 4a, 4b, 5a y 5b (cortes 1, 2, 3 y 4) de la Fase 5; no quedan paquetes `legacy/` en `hexagonal/`.
- `pom.xml` ya no declara `kotlin-stdlib`, `jackson-module-kotlin` ni `kotlin-maven-plugin` (ni los plugins `kotlin-maven-allopen`, `kotlin-maven-noarg` y `kotlin-maven-lombok`).
- Verificado con `mvn clean test`: **2451 tests sin fallos**. Sin cambios de endpoints, contratos REST, configuración obligatoria ni DDL.

## Novedades limpieza punto 5 (cierre de `estadoChequera` y `extern/facultad/pendienteInfo`) — 2026-12-21

- **`chequera/estadoChequera`** (5 entradas retiradas): dominio/application sin imports cross-slice.
  - Read models locales `ChequeraSerieEstado`, `PersonaEstado`, `HabilitacionTesoreriaEstado`, `HabilitacionTesoreriaSolicitud`, `AlternativaEstado`, `CuotaPagoEstado`, `PagoEstado`, `DebitoChequeraEstado` y `RecalcularPagoEstado`.
  - Nuevos gateways outbound `EstadoChequeraGateway` y `RecalcularPagadoGateway`; adaptadores `EstadoChequeraGatewayAdapter` y `RecalcularPagadoGatewayAdapter` sobre los puertos públicos de chequeraSerie, chequeraCuota (`CalculateDeudaUseCase`), facultad, tipoChequera, persona, lectivo, arancelTipo, chequera (`ChequeraFacadeUseCase`), chequeraAlternativa, débito, débito tipo, tesorería estado y chequeraPago (`FindPagosByChequeraUseCase`/`MarcarPagoCuotaUseCase`).
  - `GetEstadoChequeraUseCaseImpl`, `FindHabilitacionDeudorUseCaseImpl`, `SaveHabilitacionDeudorUseCaseImpl` y `RecalcularPagadoUseCaseImpl` dependen sólo de sus gateways/`TipoImpresionNombrePort`/`Clock`; `EstadoChequeraController` usa excepciones locales `ChequeraSerieEstadoException` (mismos `400/404`) y `TesoreriaEstadoGatewayException` (`502`). Se preservan el contrato JSON que consume `report-service`, el orden de productos, cuotas, débitos, fechas UTC y la habilitación de deudor.
  - Se agrega `SaveTesoreriaEstadoUseCase`/`SaveTesoreriaEstadoUseCaseImpl` en `extern/facultad/tesoreriaEstado` y `ChequeraDebitoUseCase.findAllByChequera` en `cobranza/debito`.
- **`extern/facultad/pendienteInfo`** (1 entrada retirada): `PendienteInfoFacultadConsumer` usa `GetFacultadUrlUseCase` en lugar de `FacultadUrlResolver`; se actualiza `MateriasInscriptasEnsambladoTest`.
- **Verificación**: `mvn clean test`: **2755 tests** en verde; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only **272/0/0** entradas (`274/1/1` líneas). Tests nuevos: `EstadoChequeraGatewayAdapterTest` (3), `RecalcularPagadoGatewayAdapterTest` (1) y casos extra en `FindHabilitacionDeudorUseCaseImplTest`/`EstadoChequeraControllerTest`; actualizados `Find/Save/Recalcular/GetEstadoChequeraUseCaseImplTest`, `EstadoChequeraControllerTest` y `PendienteInfoFacultadConsumerTest`. Docker reconstruido y verificación con datos reales: JSON idéntico en `GET /api/tesoreria/core/chequera/estado/4/401/2303/1` y status/error preservados en `/estado/1/2/999999/1` (`400`) y `/estado/4/401/2303/habilitacionDeudor` (`403`). Diagramas actualizados: `docs/hexagonal-estadoChequera.mmd` y `docs/hexagonal-pendienteInfo.mmd`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

## Novedades limpieza punto 4 (facturación electrónica y facultad) — 2026-12-21

- **`chequera/facturacionElectronica`** (2 entradas retiradas): `ReciboFacturacionElectronica` usa el enum local `EstadoEnvioFacturacion`; `FacturacionElectronicaDataAdapter` compone los puertos públicos de `chequeraSerie`, `chequeraPago`, `comprobante` y `facturacionElectronicaEnvio` (más `FacturacionElectronicaService` propio) y deja de importar servicios/modelos/entidades de otros slices. Se agregan los puertos públicos `FindChequeraDeReciboUseCase` y `SedeAccessUseCase`.
- **`chequera/facturacionElectronicaAutomatica`** (2 entradas retiradas): `PagoFacturableAdapter` usa `FindPagosFacturablesCandidatosUseCase` (nuevo puerto público en `chequeraPago`, con `PagoFacturableCandidatoRepositoryAdapter` por Criteria sobre `ChequeraPagoEntity`), `TrabajoFacturacionRepository.findChequeraPagoIdsEnCola`, `GetChequeraPagoByIdUseCase`, `GetComprobanteByIdUseCase` y `FacturacionElectronicaPublicUseCase`; conserva filtros, exclusión de facturados/en cola, orden y límite. Se eliminan `PagoFacturableCriteriaRepository`/`Impl` y el test de integración pasa a ejercitar `PagoFacturableRepository`.
- **`chequera/facturacionElectronicaEnvio`** (2 entradas retiradas): `EnvioFacturacionService` depende de `EnvioFacturacionGateway` (`EnvioFacturacionGatewayAdapter` sobre `FindChequeraDeReciboUseCase`/`SedeAccessUseCase` y `ChequeraEnvioFacturacion` local); `EnvioFacturacionConsultaUseCaseImpl` queda separado para evitar el ciclo de beans; el controller conserva `404` con `EnvioFacturacionNotFoundException` local en lugar de la excepción de otro slice.
- **`dependencias/facultad`** (2 entradas retiradas): `FacultadService`/`FacultadController` usan `FacultadException` local (mismo mensaje `Cannot find Facultad <id>` y `400`); se agrega el puerto público `GetFacultadUrlUseCase` con la misma resolución `apiserver`/`apiport` (puerto 80 por defecto). Los consumidores que capturaban la excepción legacy pasan a capturar `RuntimeException` sin importar el paquete legacy.
- **`extern/facultad/tesoreriaEstado`** (2 entradas retiradas): dominio `TesoreriaEstadoFacultad` puro sin `Jsonifyable`; `TesoreriaEstadoFacultadConsumer` usa `GetFacultadUrlUseCase` en lugar de `FacultadUrlResolver`; se adapta el log de `GetDeudaExamenUseCaseImpl`.
- **Verificación**: `mvn clean test`: **2750 tests** en verde; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only **278/0/0** entradas (`280/1/1` líneas). Tests nuevos: `GetFacultadUrlUseCaseImplTest`, `FindChequeraDeReciboUseCaseImplTest` y `EnvioFacturacionGatewayAdapterTest`. Docker reconstruido y verificación con datos reales: JSON idéntico en `GET /api/tesoreria/core/facultad/`, `/facultad/1`, `/api/tesoreria/core/facturacionElectronica/552914`, `/pago/2824305`, `/pago/2824305/existe`, `/api/tesoreria/core/chequera/facturacionElectronica/automatica/estado` y `POST /api/tesoreria/core/chequera/facturacionElectronica/automatica/trabajos`; los `400/403` conservan status, error y mensaje (timestamp variable). Diagramas actualizados: `docs/hexagonal-facturacionElectronica.mmd`, `docs/hexagonal-facturacionElectronicaAutomatica.mmd`, `docs/hexagonal-facturacionElectronicaEnvio.mmd`, `docs/hexagonal-facultad.mmd` y `docs/hexagonal-tesoreriaEstado.mmd`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

## Novedades limpieza punto 3 (slices chicos: compras/pedidos, arancelCalculo, materiasInscriptas y asientoSueldos) — 2026-12-21

- **`compras/pedidos/compraAutoridadUsuario`** (1 entrada retirada): `CompraAutoridadUsuarioService` usa `CompraAutoridadUsuarioGateway` con read models locales (`PerfilAutoridadResumen`, `ReferenciaAutoridad`, `UsuarioAutoridadResumen`) y `CompraAutoridadUsuarioGatewayAdapter` sobre `GetPerfilByIdUseCase`, `GetReferenciaByEjercicioUseCase` y `GetUsuarioByIdUseCase`. Se conservan validaciones, límite `MAX(multiplico) × referencia`, fail-closed y JSON de asignaciones/límite.
- **`compras/pedidos/compraCotizacionTramo`** (1 entrada retirada): `CompraCotizacionTramoService` usa `CompraCotizacionTramoGateway` con `ReferenciaCotizacion` local y `CompraCotizacionTramoGatewayAdapter` sobre `GetReferenciaByEjercicioUseCase`; se conservan validaciones, resolución del mínimo y endpoints.
- **`chequera/arancelCalculo`** (2 entradas retiradas): `CalcularArancelUseCaseImpl` usa `ArancelCalculoGateway` con read models locales (`ChequeraSerieArancel`, `TipoChequeraArancel`, `FacultadArancel`, `LectivoArancel`, `GuaraniUbicacionArancel`) y `ArancelCalculoGatewayAdapter` sobre los puertos públicos de chequeraSerie, tipoChequera, facultad, lectivo y guaraníUbicación. `ArancelCalculoController` traduce la serie inexistente con la excepción local `ArancelCalculoException` a `404`; se conservan cálculo, advertencias y JSON.
- **`chequera/materiasInscriptas`** (2 entradas retiradas): `GetMateriasInscriptasUseCaseImpl` usa `MateriasInscriptasGateway` con read models locales SIUM/Guaraní y `MateriasInscriptasGatewayAdapter` sobre los puertos públicos de chequeraSerie, tipoChequera, pendienteInfo, facultad, lectivo y cursada Guaraní. Se agregó `FindInscripcionesGuaraniUseCase` en `extern/guarani/cursada`; `MateriasInscriptasController` usa la excepción local `MateriasInscriptasException` para el `400`. Se conservan ambas fuentes, agrupado, warnings seguros y JSON.
- **`contable/asientoSueldos`** (2 entradas retiradas): `AsientoSueldosService` usa `AsientoSueldosGateway` con `AsientoSueldosCabecera`/`AsientoSueldosMovimiento` locales y `AsientoSueldosGatewayAdapter` sobre puertos públicos de asiento, cuentaMovimiento, cuenta y reserva de orden. Se amplió `AsientoHeaderUseCase` (`find`, `update`, `deleteById` y `Header`) y `DeleteAsientoUseCase` (`deleteAsientoComprobante` con mensaje de conflicto); el controller mantiene `409 CONFLICTO` mediante `AsientoSueldosConflictoException` local. Se conservan vínculo, borrado acotado, validación de cuentas y JSON.
- **Verificación**: `mvn clean test`: **2746 tests** en verde; `CrossSliceArchitectureGuardTest` en verde. Allowlists shrink-only **288/0/0** entradas (`290/1/1` líneas). Docker reconstruido y verificación con datos reales: JSON idéntico en `GET /api/tesoreria/core/compraAutoridadUsuario/asignaciones`, `/compraAutoridadUsuario/1`, `/limite/1/1`, `GET /api/tesoreria/core/compraCotizacionTramo`, `POST /api/tesoreria/core/arancel/calculo` (`{"facultadId":2,"tipoChequeraId":2,"chequeraSerieId":31516}`), `GET /api/tesoreria/core/materiasInscriptas/2/2/31516` y `GET /api/tesoreria/core/asientoSueldos/2026-10-31T00:00:00Z/38`; los `404/409` conservan status, error y mensaje (el timestamp es variable y el orden de campos de `Map.of` puede variar entre JVMs). Diagramas actualizados: `hexagonal-compraAutoridadUsuario.mmd`, `hexagonal-compraCotizacionTramo.mmd`, `hexagonal-arancelCalculo.mmd`, `hexagonal-materiasInscriptas.mmd` y `hexagonal-asientoSueldos.mmd`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

## Novedades 2026-12-21 — fix(umhub/reservaVacante) preferencia Mercado Pago fuera de la transacción (verificado en código)

- **Causa**: `CreateReservaVacanteUseCaseImpl` ejecutaba `@Transactional` la llamada HTTP a `tesoreria-mercadopago-service`; la fila `mercado_pago_context` aún no commiteada no era visible para el callback `PATCH /api/tesoreria/core/mercadopago/updateContext/{id}/preferencia`, que respondía 500 y hacía fallar el alta completa.
- **Solución**: nueva frontera transaccional `ReservaVacanteRegistroService` que persiste persona/domicilio reserva y contexto de Mercado Pago y commitea antes de volver. `CreateReservaVacanteUseCaseImpl` quedó no transaccional: crea la preferencia después del commit y, si falla, compensa marcando la reserva como `preferencia_fallida` y propaga el error. `mercadoPagoContext` separa `CreateReservaVacanteContextUseCase` y `SendReservaVacantePreferenceUseCase`; el payload hacia Mercado Pago mantiene el contrato anterior.
- **Verificación**: `mvn -o -Dtest='CreateReservaVacanteUseCaseImplTest,ReservaVacanteRegistroServiceTest,ReservaVacantePreferenceGatewayAdapterTest,CreateReservaVacanteContextUseCaseImplTest,SendReservaVacantePreferenceUseCaseImplTest,MercadoPagoCoreServiceTest,CrossSliceArchitectureGuardTest' test` en verde (25 tests). Sin cambios de rutas, DTOs de API, `@RequestParam`, `@Query` ni SQL manual; allowlists sin cambios. Diagrama actualizado: `docs/hexagonal-reservaVacante.mmd`.

## Novedades limpieza punto 3 (cierre de `umhub/reservaVacante` y `pagos/facturaCompra`) — 2026-12-21

- **`umhub/reservaVacante` sin deuda en la allowlist** (6 entradas retiradas):
  - Dominio puro `ReservaVacante` (sin `Jsonifyable` ni anotaciones Jackson) con read models locales `CampanhaReserva`, `PersonaReserva`, `DomicilioReserva` y `SolicitudReservaVacante`; `ReservaVacanteEntity` queda escalar, sin asociaciones JPA a `PersonaEntity`/`CampanhaEntity`.
  - Nuevos puertos outbound `ReservaVacanteGateway` y `ReservaVacantePreferenceGateway` con adaptadores `ReservaVacanteGatewayAdapter` (sobre los puertos públicos de persona, domicilio, campaña y `FindActiveByReservaVacanteIdUseCase`) y `ReservaVacantePreferenceGatewayAdapter` (sobre `CreateReservaVacantePreferenceUseCase`). La preferencia se separa en su propio gateway para no crear un ciclo con `ProcessPaymentEventUseCase`; el payload que viaja a `tesoreria-mercadopago-service` conserva los campos y formatos de fecha anteriores.
  - `CreateReservaVacanteUseCaseImpl`, `FindReservaVacanteUseCaseImpl`, `ReservaVacanteService` y `ReservaVacanteDtoMapper` ya no importan servicios/modelos de otros slices; `ReservaVacanteController` mapea `ReservaVacanteRequest` a `SolicitudReservaVacante`. Se conservan validaciones, default de persona/domicilio, importe, vencimiento a 60 días, transacción y JSON de respuesta.
  - Puertos públicos agregados: `GetPersonaByUniqueUseCase.findOptionalByUnique`, `CreatePersonaReservaVacanteUseCase` (persona), `CreateDomicilioReservaVacanteUseCase` (domicilio) y `CreateReservaVacantePreferenceUseCase` (mercadoPagoContext).
- **`pagos/facturaCompra` sin deuda en la allowlist** (6 entradas retiradas):
  - `FacturaCompraService` depende de `FacturaCompraGateway`; `FacturaCompraGatewayAdapter` compone los puertos públicos de proveedor, comprobante, proveedorMovimiento, proveedorArticulo, articulo, asiento, cuenta y cuentaMovimiento. Se agregaron `FindProveedorMovimientoByComprobanteUseCase`, `CreateProveedorMovimientoFacturaUseCase`, `CreateProveedorArticuloFacturaUseCase` y `GetCuentasByNumeroCuentaInUseCase` en los slices dueños.
  - Read models locales `ProveedorFactura`, `ComprobanteFactura`, `ArticuloFactura`, `ProveedorMovimientoFactura`, `ProveedorMovimientoFacturaCommand`, `ProveedorArticuloFactura`, `CuentaMovimientoFactura`, `FacturaCompraAsientoLinea` y DTO `FacturaCompraAsientoLineaResponse`; `FacturaCompraDetalle`/`FacturaCompraResultado`/respuestas y mapper dejan de importar modelos/DTOs de `contable/asiento`.
  - Se preservan validaciones y mensajes, factor de signo por `comprobante.debita`, numeración reservada, vínculo, concepto de línea, alta firmada de `proveedor_articulo`, detalle y transacción.
- **Verificación**: `mvn clean test`: **2728 tests** en verde (12 nuevos netos: casos de creación/consulta/mapeo de ReservaVacante y adaptadores+mapeos de FacturaCompra). Allowlists shrink-only **296/0/0** entradas (`298/1/1` líneas). Verificación con datos reales: JSON idéntico en `GET /api/tesoreria/core/umhub/reservaVacante/6cf253c9-2fd6-4367-99c3-fbcb37e23ddd`, `GET /api/tesoreria/core/pagos/factura/105654`, `/existe/2399/4/6/171` y `/comprobante/2399/4/6/171`. Diagramas actualizados: `hexagonal-reservaVacante.mmd` y nuevo `hexagonal-facturaCompra.mmd`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

## Novedades limpieza punto 3 (asignaciones de chequera en `usuarios/`) — 2026-12-21

- **`usuarios/usuarioChequeraFacultad`, `usuarios/usuarioChequeraGeografica` y `usuarios/usuarioChequeraClaseChequera` sin deuda en la allowlist**:
  - Dominios escalares con read models locales `UsuarioResumen`, `FacultadResumen`, `GeograficaResumen` y `ClaseChequeraResumen`; entidades JPA sin asociaciones cross-slice; mappers de persistencia sólo escalares.
  - Nuevos gateways outbound con adaptadores sobre los puertos públicos `GetUsuarioByIdUseCase`, `GetFacultadByIdUseCase`, `GetAllFacultadesUseCase`, `GetGeograficaByIdUseCase`, `GetAllGeograficasUseCase`, `GetClaseChequeraByIdUseCase` y `GetAllClaseChequeraUseCase`.
  - Los casos de uso validan referencias y enriquecen los listados en bloque (sin N+1): un lookup de usuario y un `findAllFacultades`/`findAllGeograficas`/`findAllClasesChequera` por listado. `Create...UseCaseImpl` devuelve la asignación enriquecida con los read models locales.
  - Las respuestas usan DTOs locales `UsuarioResumenResponse`, `FacultadResumenResponse`, `GeograficaResumenResponse` y `ClaseChequeraResumenResponse` con los mismos campos y orden que los DTOs anteriores; los mappers web ya no importan DTOs de otros slices.
- **Verificación**: `mvn clean test`: **2716 tests** en verde (7 nuevos netos: 9 de Facultad, 2 de adaptadores y 2 casos de ausencia de catálogo en Geográfica/ClaseChequera; se ajustaron tests de mappers existentes). Allowlists shrink-only **308/0/0** entradas (`310/1/1` líneas). Verificación con datos reales: JSON idéntico en `GET /api/tesoreria/core/usuarioChequeraFacultad/user/5`, `/usuarioChequeraGeografica/user/5` y `/usuarioChequeraClaseChequera/user/5`. Diagramas actualizados: `hexagonal-usuarioChequeraFacultad.mmd`, `hexagonal-usuarioChequeraGeografica.mmd` y `hexagonal-usuarioChequeraClaseChequera.mmd`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

## Novedades limpieza punto 3 (asignaciones de permisos en `usuarios/`) — 2026-12-21

- **`usuarios/rolPermiso`, `usuarios/usuarioRol` y `usuarios/usuarioPermiso` sin deuda en la allowlist**:
  - Dominios escalares con read models locales `RolResumen` y/o `PermisoResumen`; `RolPermisoEntity`, `UsuarioRolEntity` y `UsuarioPermisoEntity` sin asociaciones JPA cross-slice; mappers de persistencia sólo escalares.
  - Nuevos gateways outbound `RolPermisoCatalogoGateway`, `UsuarioRolCatalogoGateway` y `UsuarioPermisoCatalogoGateway`, implementados por adaptadores sobre los puertos públicos `GetRolByIdUseCase`, `GetAllRolesUseCase`, `GetPermisoByIdUseCase`, `GetAllPermisosUseCase` y `GetUsuarioByIdUseCase`.
  - Los casos de uso validan referencias y enriquecen el JSON anidado en bloque (`findAllRoles` / `findAllPermisos` una vez por listado, sin N+1): `CreateRolPermisoUseCaseImpl`, `GetRolPermisosByRolIdUseCaseImpl`, `CreateUsuarioRolUseCaseImpl`, `GetUsuarioRolesByUserIdUseCaseImpl`, `SetUsuarioPermisoUseCaseImpl` y `GetUsuarioPermisosByUserIdUseCaseImpl`.
  - Las respuestas usan DTOs locales `RolResumenResponse`/`PermisoResumenResponse` con los mismos campos y orden que el JSON anterior; `RolPermisoDtoMapper`, `UsuarioRolDtoMapper` y `UsuarioPermisoDtoMapper` ya no importan DTOs de otros slices.
- **Verificación**: `mvn clean test`: **2709 tests** en verde (9 nuevos: 3 tests de adaptadores de catálogo y 6 de enriquecimiento/ausencia de catálogo en casos de uso de consulta). Allowlists shrink-only **326/0/0** entradas (`328/1/1` líneas). Verificación con datos reales: JSON idéntico en `GET /api/tesoreria/core/usuarioRol/user/5`, `/usuarioPermiso/user/5`, `/rolPermiso/rol/2` y `/permisoEfectivo/usuario/5`. Diagramas actualizados: `hexagonal-rolPermiso.mmd`, `hexagonal-usuarioRol.mmd` y `hexagonal-usuarioPermiso.mmd`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

## Novedades limpieza punto 3 (entidades escalares y gateways outbound) — 2026-12-21

- **Entidades JPA sin asociaciones de otros slices**: `CuentaEntity`, `GuaraniUbicacionEntity` y `SetupEntity` dejan de mapear asociaciones no usadas; `UbicacionEntity` queda escalar y `JpaUbicacionRepositoryAdapter` resuelve `geograficaId` y filtra por sede con `GetDependenciaByIdUseCase` (cacheando por dependencia); `UbicacionMapper` ya no deriva la geográfica.
- **`cobranza/pagoManual` sin deuda**: `PagoManualService` depende de `PagoManualGateway`; `PagoManualGatewayAdapter` compone `GetChequeraCuotaByIdUseCase`, `FindPagosByCuotaUseCase`, `GetNextOrdenUseCase`, `GetChequeraPagoByIdUseCase`, `DeleteChequeraPagoUseCase`, `MarcarPagoCuotaUseCase`, `GetChequeraSerieByUniqueUseCase` y el nuevo puerto público `CreateChequeraPagoManualUseCase` de `chequeraPago` (conserva `observaciones`, `path`, `archivo` y `verificador`). Read models locales: `CuotaPagoManual` y `PagoManualNuevo`.
- **`consultas` sin deuda**: `ChequerasConsultasUseCaseImpl` usa `ChequerasConsultasGateway` con read models locales (`ChequeraSerieReporteConsulta`, `BajaReporteConsulta`, `LegajoConsulta`, `TipoChequeraConsulta`, `ClaseChequeraConsulta`); `ChequerasConsultasGatewayAdapter` compone los puertos públicos de chequeraSerie, baja, persona, legajo, facultad, tipoChequera, claseChequera, geográfica, lectivo, plan y carrera. `BajaConsultaUseCase` suma `findReporteByLectivoAndGeografica`.
- **`usuarios/rol` y `usuarios/permisoEfectivo` sin deuda**: `SyncRolesUseCaseImpl` usa `CatalogoPermisosGateway` y `RolPermisoSyncGateway` con sus adaptadores; `GetPermisosEfectivosUseCaseImpl` usa `PermisoEfectivoGateway` con read models locales y adaptador. Se agregó el puerto público `RolPermisoSyncUseCase` en `usuarios/rolPermiso` (find/add/remove por rol).
- **Verificación**: `mvn clean test`: **2700 tests** en verde (3 nuevos: `PagoManualGatewayAdapterTest` y `ChequerasConsultasUseCaseImplTest` ×2). Allowlists shrink-only **344/0/0** entradas (`346/1/1` líneas). JSON idéntico en `GET /api/tesoreria/core/consultas/chequeras/curso/14`, `/ubicacion/`, `/ubicacion/sede/1`, `/guaraniUbicacion/`, `/setup/last` y `/cuenta/`. Diagramas actualizados: `hexagonal-consultas.mmd`, `hexagonal-cobranzaOperativas.mmd`, `hexagonal-permisoEfectivo.mmd`, `hexagonal-rol.mmd`, `hexagonal-rolPermiso.mmd` y `hexagonal-ubicacion.mmd`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

## Novedades limpieza punto 3 (cierre de `ubicacionArticulo`) — 2026-12-21

- **`ubicacionArticulo` quedó sin deuda en `cross-slice-baseline.txt`** (se retiraron sus 7 entradas):
  - El dominio `UbicacionArticulo` quedó sólo con los campos escalares (`ubicacionArticuloId`, `ubicacionId`, `articuloId`, `numeroCuenta`); se agregaron read models locales (`UbicacionArticuloDetalle`, `UbicacionArticuloUbicacion`, `UbicacionArticuloArticulo`, `UbicacionArticuloCuenta`) con los mismos campos anidados y getters que el contrato anterior.
  - `UbicacionArticuloEntity` y `UbicacionArticuloMapper` dejaron de declarar/mappear asociaciones JPA de otros slices; `JpaUbicacionArticuloRepositoryAdapter` sólo persiste/lee columnas escalares.
  - Nuevos puertos de salida `UbicacionArticuloReferenciasGateway` y `RegistroHistorialUbicacionArticuloPort`, implementados por `UbicacionArticuloReferenciasGatewayAdapter` (compone `GetUbicacionByIdUseCase`, `GetArticuloByIdUseCase` y `GetCuentaByNumeroCuentaUseCase`) y `RegistroHistorialUbicacionArticuloAdapter` (delega en `RegistrarEscrituraHistorialUseCase`). Los casos de uso de aplicación ya no importan puertos/servicios de otros slices.
  - Los casos de uso de consulta/alta devuelven `UbicacionArticuloDetalle`; `UbicacionArticuloResponse`/`UbicacionArticuloDtoMapper` conservan el mismo JSON anidado de `ubicacion`, `articulo` y `cuenta`. `OrdenPagoPreparador` y `CostoParameterGatewayAdapter` consumen los read models locales con los mismos getters.
  - `UbicacionArticuloEstado` pasó a `domain/model` (mismos campos del historial #404).
- Allowlists shrink-only: **352/0/0** entradas (`354/1/1` líneas). `mvn clean test`: **2697 tests** en verde (2 nuevos: `UbicacionArticuloReferenciasGatewayAdapterTest`). Diagrama actualizado: `docs/hexagonal-ubicacionArticulo.mmd`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

## Novedades limpieza punto 3 (corte de slices chicos) — 2026-12-21

- **`chequera/claseChequera`**: el dominio `ClaseChequera` deja de implementar `Jsonifyable` y de importar utilidades legacy; el endpoint y su DTO conservan el JSON.
- **`chequera/lectivoCuota`**: el dominio `LectivoCuota` queda puro (sin `Jsonifyable` ni anotaciones Jackson `@JsonFormat`); los mappers/entidad mantienen el formato de fechas y se adaptaron los logs de `RecalculateCuotaByUniqueIndexUseCaseImpl`.
- **`lectivo`**: el dominio `Lectivo` deja de implementar `Jsonifyable`; `JpaLectivoRepositoryAdapter.findAllByPersona` reemplaza el acceso directo a `JpaChequeraSerieRepository`/`ChequeraSerieEntity` por el puerto público `GetChequeraSerieLectivoIdsByPersonaUseCase`, conservando el orden descendente por `lectivoId`. Tests nuevos: `JpaLectivoRepositoryAdapterTest` y `GetChequeraSerieLectivoIdsByPersonaUseCaseImplTest`.
- **`track`**: el dominio `Track` deja de implementar `Jsonifyable`; el endpoint y su DTO no cambian.
- En ese corte quedaba pendiente de decisión `ubicacionArticulo` (7 entradas): su dominio y DTO anidaban modelos de `Articulo`, `Cuenta` y `Ubicacion`, y sus casos de uso importaban puertos/servicios de otros slices; se resolvió en el cierre siguiente con read models locales y gateways outbound.
- Allowlists shrink-only: **359/0/0** entradas (`361/1/1` líneas). `mvn clean test`: **2695 tests** en verde (2 nuevos: `JpaLectivoRepositoryAdapterTest` y `GetChequeraSerieLectivoIdsByPersonaUseCaseImplTest`). Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

## Novedades limpieza punto 3 (cierre de `BajaEntity` en `chequera/baja`) — 2026-12-21

- **`chequera/baja` quedó sin deuda en `cross-slice-baseline.txt`**:
  - `BajaEntity` conserva sólo columnas escalares y ya no importa entidades de otros slices ni declara asociaciones `@OneToOne`; se eliminó la proyección `BajaReporteProjection` y `JpaBajaRepository` usa la consulta derivada `findAllByLectivoId`.
  - `JpaBajaRepositoryAdapter` filtra las bajas por la geográfica de su chequera serie mediante el puerto público `GetChequeraSerieByIdUseCase`, tanto para el listado como para el reporte.
  - `BajaLegacyJsonAdapter` reconstruye el JSON legacy anidado (facultad, tipoChequera con geográfica/clase, lectivo, persona, chequeraSerie con sus asociaciones, claves y auditorías) a partir de `BajaRepository` y los puertos públicos `GetFacultadByIdUseCase`, `GetTipoChequeraByIdUseCase`, `GetLectivoByIdUseCase`, `GetPersonaByUniqueUseCase` y `GetChequeraSerieByIdUseCase`. En alta/edición (`toJson`) conserva las asociaciones en `null` como antes.
  - Los dominios `Facultad`, `Geografica`, `ClaseChequera`, `Lectivo`, `Persona`, `Domicilio`, `TipoChequera` y `ChequeraSerie` exponen sus campos de auditoría mediante métodos ocultos para Jackson (`createdAudit()`/`updatedAudit()`/`setAudit(...)`) y sus mappers los completan, sin alterar el JSON de otros endpoints.
- Allowlists shrink-only: **364/0/0** entradas (`366/1/1` líneas). `mvn clean test`: **2693 tests** en verde (3 nuevos: `BajaLegacyJsonAdapterTest` ×2 y `JpaBajaRepositoryAdapterTest` ×1). Verificación con datos reales: `GET /api/tesoreria/core/baja/unique/1/1/236` responde `200` con JSON idéntico al fixture anterior (mismas claves, valores y orden). Diagrama actualizado: `hexagonal-baja.mmd`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

## Novedades limpieza punto 3 (corte inicial: ArancelTipo y Baja) — 2026-12-21

- **`chequera/arancelTipo`** quedó sin deuda en `cross-slice-baseline.txt`: `ArancelTipoService` dejó de depender de `JpaArancelTipoRepository`/`ArancelTipoEntity` y ahora compone los use cases públicos del slice (`GetAllArancelTipos`, `GetAllHabilitados`, `GetArancelTipoById`, `GetArancelTipoByIdCompleto`, `GetLastArancelTipo`, `CreateArancelTipo`, `UpdateArancelTipo`, `DeleteArancelTipo`). El dominio `ArancelTipo` incorpora `created`/`updated` y el controller responde con DTOs del slice conservando el contrato JSON (incluidos los campos de auditoría).
- **`chequera/baja`**: se redujo la deuda de 5 a 1 entrada:
  - `BajaService` pasó a depender del puerto `BajaRepository` (dominio `Baja`, `BajaReporte`) implementado por `JpaBajaRepositoryAdapter`/`BajaMapper`; se mantienen las operaciones de consulta, alta, edición y baja lógica/borrado con el mismo comportamiento.
  - `AnularBajaService` usa el puerto de salida `AnulacionBajaGateway` (`AnulacionBajaGatewayAdapter` sobre los puertos públicos de `chequeraCuota` y `chequeraTotal`), sin importar servicios de otros slices.
  - `JpaDebitoBajaRepositoryAdapter` consume `ProcesoBajaDebitoUseCase` en vez de `DebitoService`/modelo `Debito`.
  - `BajaController` conserva el JSON legacy (incluidas asociaciones EAGER) mediante `BajaJsonUseCase`/`BajaLegacyJsonAdapter` y `BajaRequest`/`BajaDtoMapper`.
  - En ese corte quedaba pendiente en `chequera/baja` sólo `BajaEntity` (mapeaba asociaciones JPA hacia entidades de otros slices para reproducir el JSON anidado histórico); se resolvió en el corte de cierre siguiente.
- Allowlists shrink-only: **365/0/0** entradas (`367/1/1` líneas). `mvn clean test`: **2690 tests** en verde (sin tests nuevos netos; se actualizaron `ArancelTipoControllerTest`, `BajaControllerTest`, `AnularBajaServiceTest`, `GeneracionBorradoresServiceTest`, `CompletarChequerasIncompletasServiceTest`, `GetEstadoChequeraUseCaseImplTest`, `BorradorEmisionServiceTest` y `EmisionChequeraServiceTest`). Diagramas actualizados: `hexagonal-arancelTipo.mmd` y `hexagonal-baja.mmd`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

## Novedades limpieza punto 2 — eliminación de `@Query` legacy (verificado en código y datos reales, 2026-12-21)

- Se eliminaron las 9 anotaciones `@Query` de los 5 archivos de `query-annotation-baseline.txt` (incluida la totalmente calificada `@org.springframework.data.jpa.repository.Query` de `updateLastLog`, ahora detectada también por el guard):
  - `JpaChequeraCuotaRepository`: `findCuotaPeriodosByLectivoId` pasa a Criteria con proyección de tupla en `JpaChequeraCuotaRepositoryCustomImpl`; las dos consultas con `LEFT JOIN FETCH producto` pasan a queries derivadas con `@EntityGraph(attributePaths = {producto})`.
  - `JpaChequeraSerieRepository`: `findAllFacultadSedeByLectivo` pasa a Criteria con proyección de tupla en `JpaChequeraSerieRepositoryCustomImpl`.
  - `JpaFacturaPendienteRepository` (SQL nativo) y su entidad de proyección se retiraron; `JpaFacturaPendienteRepositoryAdapter` compone ahora los puertos públicos de `proveedorMovimiento` (proyección ligera `FacturaPendienteMovimiento`), `proveedor` (`ProveedorDatosFacturaPendiente`), `comprobante` y `proveedorPago` (lote por facturas y fecha de pago), replicando filtros, agregación de pagos y orden por proveedor/fecha.
  - `JpaProveedorMovimientoRepository`: se eliminó el SQL nativo de ajuste de costos; el adapter compone datos públicos de `pagos/entrega` (Criteria propio sobre entrega/detalle), `proveedorArticulo`, `cuentaMovimiento` (claves `fecha/orden` de `movcon`) y una proyección ligera de fechas de `movprov`, manteniendo las condiciones `>= 2023-03-01`, `anulada = 0`, `fecha != fechaContable` y el orden ascendente de ids.
  - `JpaUsuarioRepository`: las dos búsquedas con `LIKE` dinámico pasan a Criteria en `JpaUsuarioRepositoryCustomImpl`; `updateLastLog` deja de ser un `UPDATE` textual y actualiza la entidad gestionada (sólo `lastLog`, preservando flags).
- `query-annotation-baseline.txt` queda **vacía** (0 entradas, sólo cabecera); allowlists shrink-only **369/0/0** entradas (`371/1/1` líneas). El guard ahora detecta también anotaciones `@Query` totalmente calificadas.
- **Verificación con datos reales**: `/chequeraCuota/periodos/lectivo/37` (18 filas), `/chequeraserie/resumen/lectivo/37` (21), `/usuario/searchTodos` (56) y `/usuario/search/ana` (3) devuelven JSON idéntico al anterior; `GetFacturasPendientesUseCase` devuelve las mismas 5815 filas para 2025 (mismos valores por fila, el orden entre ties de igual proveedor/fecha no está definido por el SQL anterior); `GetProveedorMovimientoIdsForCostAdjustmentUseCase` devuelve el mismo conjunto (vacío en los datos locales, igual que el SQL anterior).
- `mvn clean test`: **2690 tests** en verde (3 nuevos: `JpaFacturaPendienteRepositoryAdapterTest` ×2 y caso de ajuste de costo en `JpaProveedorMovimientoRepositoryAdapterTest`). Diagramas actualizados: `docs/hexagonal-facturaPendiente.mmd`, `docs/hexagonal-proveedorMovimiento.mmd`, `docs/hexagonal-usuario.mmd`, `docs/hexagonal-chequeraCuota.mmd` y `docs/hexagonal-chequeraSerie.mmd`. Sin cambios de rutas, permisos, configuración ni DDL; sin SQL escrito a mano nuevo; sin cambio de `16.0.2` en `pom.xml` por ahora.

## Novedades limpieza punto 1 — controllers sin entidades (verificado en código, 2026-12-21)

- Se migraron los **7 controllers** que aún importaban entidades/modelos raíz a DTOs y mappers propios, conservando rutas y JSON:
  - `ArancelTipoController`: `ArancelTipoRequest`/`ArancelTipoResponse` (con `created`/`updated`) y `ArancelTipoDtoMapper` mapean a/desde la entidad del slice.
  - `BajaController`: `BajaRequest` + `BajaDtoMapper`; las respuestas legacy de baja con asociaciones se serializan como `JsonNode` desde el mapper, manteniendo el contrato.
  - `ChequeraCuotaController`: `CuotaPeriodoResponse`; `CuotaPeriodoDto` raíz pasó a `CuotaPeriodo` en el dominio del slice (también actualizado el constructor JPQL existente).
  - `ChequeraSerieController`: `FacultadSedeChequeraResponse`; `FacultadSedeChequeraDto` raíz pasó a `FacultadSedeChequera` en el dominio del slice (también actualizado el constructor JPQL existente).
  - `ArticuloController` y `ProveedorController`: `ArticuloPageRequest`/`ArticuloPaginatedResponse` y `ProveedorPageRequest`/`ProveedorPaginatedResponse` reemplazan los modelos raíz `PageRequest`/`PaginatedResponse` en los controllers, con el mismo JSON.
  - `CursoCargoContratadoController`: `CursoCargoContratadoRequest`/`CursoCargoContratadoRegistroResponse` + `ContratadoPersonaResponse` y métodos en `CursoCargoContratadoDtoMapper`; se preserva `periodo`, `created`, `updated` y `contratadoPersona`.
- `controller-entity-baseline.txt` queda **vacía** (sólo cabecera); `cross-slice-baseline.txt` baja a **369 entradas** (371 líneas). Eliminados `model/internal/CuotaPeriodoDto` y `model/internal/FacultadSedeChequeraDto` de raíz.
- `mvn clean test`: **2687 tests** en verde (8 nuevos: `ArancelTipoControllerTest` 3, `BajaControllerTest` 2, `ChequeraCuotaControllerTest` 1 y casos nuevos en `ArticuloControllerTest`/`ChequeraSerieUsuarioControllerTest`). Diagramas actualizados: `docs/hexagonal-baja.mmd`, `docs/hexagonal-proveedor.mmd`, `docs/hexagonal-chequeraSerie.mmd` y `docs/hexagonal-arancelTipo.mmd`. Sin cambios de rutas, permisos, configuración ni DDL; sin `@Query`, SQL manual ni `@RequestParam` nuevos; sin cambio de `16.0.2` en `pom.xml` por ahora.

## Novedades limpieza residual de vistas legacy (verificado en código, 2026-12-20)

- **Vistas raíz eliminadas**: se migraron los últimos modelos/repositorios `model/view` y `repository/view` a sus slices:
  - `ProductoTipoChequera` (vista `vw_producto_tipochequera`): dominio, `ProductoTipoChequeraRepository` (puerto), entidad `@Immutable`, mapper, repositorio derivado, adaptador y `FindAllProductoTipoChequeraByTipoChequeraUseCase` en `chequera/producto`; `ProductoService` y `ProductoController` usan el caso de uso y el DTO `ProductoTipoChequeraResponse` (mismo JSON, incluidos `created`/`updated`).
  - `ArancelTipoLectivo` (vista `vw_aranceltipo_lectivo`): dominio, puerto, entidad `@Immutable`, mapper, repositorio derivado, adaptador y `GetArancelTipoLectivoByLectivoIdUseCase` en `chequera/arancelTipo`; el endpoint `/lectivo/{lectivoId}` responde `ArancelTipoLectivoResponse` con el mismo contrato y conserva la consulta del lectivo actual y el anterior.
  - `CuotaActiva` (vista `vw_cuotasActivas`): dominio, puerto `CuotaActivaRepository`, entidad `@Immutable` con `@IdClass`, mapper, repositorio derivado y adaptador en `consultas`; `ConsolidadoEmisionUseCaseImpl` compone `ConsolidadoCatalogoGateway`/`Adapter` sobre los puertos públicos de facultad, lectivo, tipo de chequera y geográfica.
- Se retiraron `ProductoService`, `ProductoController` y `ConsolidadoEmisionUseCaseImpl` de la allowlist cross-slice y `ProductoController` de controller-entity; también se limpió `jsonify()` de los dominios `Producto` y `ArancelTipo` (sin consumidores). Allowlists shrink-only: **379/7/5** entradas (`381/8/6` líneas).
- `mvn clean test`: **2679 tests** en verde (3 nuevos: `FindAllProductoTipoChequeraByTipoChequeraUseCaseImplTest`, `GetArancelTipoLectivoByLectivoIdUseCaseImplTest` y `ConsolidadoCatalogoGatewayAdapterTest`). Diagramas actualizados: `docs/hexagonal-consultas.mmd`, `docs/hexagonal-arancelTipo.mmd` y `docs/hexagonal-chequeraProducto.mmd`. Sin cambios de rutas, contratos REST, permisos, configuración ni DDL; sin cambio de `16.0.2` en `pom.xml` por ahora.

## Novedades Fase 5 (parte 5b-6: reportes Sheet y cierre de vistas legacy) del refactor hexagonal (verificado en código, 2026-12-20)

- **Reportes `sheet`** (`hexagonal/sheet`): nuevo slice con `SheetUseCase`/`SheetService` (generación XLSX con Apache POI preservando hojas, columnas y cálculos legacy), `SheetGateway`/`SheetGatewayAdapter` (compone puertos públicos de todos los slices), `SheetData`, `SheetFacultadClient` + `SheetFacultadResponses` (RestClient con resolución de URL por `GetFacultadByIdUseCase`) y `SheetController` con las mismas rutas `/sheet` + `/api/tesoreria/core/sheet` (13 endpoints; `POST /generatedeuda/{facultadId}/{lectivoId}/{soloDeudores}` mantiene el body `List<Integer>`). `RecibosEmitidosReportAdapter` consume `SheetUseCase.generarLibroIvaXlsx`.
- **Vistas migradas y raíz eliminada**: `ChequeraIncompleta`, `ChequeraKey`, `ChequeraPreuniv` y `ChequeraClase` pasaron a `chequera/chequeraSerie` (dominios, entidades de vista escalares, `ChequeraViewMapper`, repositorios/adaptadores y use cases; `ChequeraIncompletaRepositoryAdapter` enriquece persona y filtra por `GetAllTipoChequeraByClaseChequeraUseCase`; `ChequeraPreunivRepositoryAdapter` enriquece nombres); `ChequeraCuotaPersona` pasó a `chequera/chequeraCuota` (modelo/entidad/mapper/repositorio/adaptador/use case). Se eliminaron los modelos/repositorios/servicios/excepciones raíz y el `SheetController`/`SheetService` raíz.
- **Puertos públicos nuevos**: `PersonaKeyQueryUseCase`, `BajaConsultaUseCase`, `TipoPagoFechaAcreditacionUseCase`, `FacturacionElectronicaReportUseCase` y `EnvioFacturacionConsultaUseCase`. `GetChequeraSerieIncompletasUseCaseImpl`, `GetChequeraSerieByCbuOrVisaUseCaseImpl`, `ChequeraSerieService`, `ChequeraSerieController` y `CompletarChequerasIncompletasService` usan los nuevos dominios/puertos.
- `mvn clean test`: **2676 tests** en verde (7 nuevos: `SheetControllerTest`, `ChequeraViewsUseCasesTest` y `ChequeraCuotaPersonaUseCaseImplTest`; `SheetServiceLibroIvaTest` movido al slice `sheet`); allowlists shrink-only `385/8/5` entradas (`387/9/6` líneas); `RecibosEmitidosReportAdapter` y tres entradas más retiradas de `cross-slice-baseline.txt`. Diagramas nuevos: `docs/hexagonal-sheet.mmd` y `docs/hexagonal-chequeraVistas.mmd`. Sin cambios de rutas, contratos REST, permisos, configuración ni DDL; sin cambio de `16.0.2` en `pom.xml` por ahora.

## Novedades Fase 5 (parte 5b-5: contratos y sincronización) del refactor hexagonal (verificado en código, 2026-12-20)

- **Contratos** (`contratos/contrato`): `ContratoFactura` (modelo, repositorio JPA, `ContratoFacturaUseCase`/`Service`, `ContratoFacturaController` con `/contratofactura` + alias), `ContratoPeriodo` (modelo/repositorio/servicio/controller `/contratoperiodo` + alias), `ContratoExcluido` (`/contratoexcluido` + alias), `ContratoEnvioResumen`/`ContratoEnvioRepositoryAdapter` con Criteria y proyección de tupla sobre `ContratoFacturaEntity` (equivalente a `vw_contEnvios`, sin SQL escrito a mano), `ContratoToolController/Service`, `ContratoAcreditacion`/`ContratoAcreditacionService` y `ContratoRioService`, con DTOs/mappers y `ContratoExternoGateway`/`Adapter` para persona, beneficiario, domicilio, provincia, documento, facultad, geográfica y curso cargo contratado.
- **Sincronización** (`chequera/sincronizacion`): nuevo slice con `SincronizeController` (`/sincronize` + alias, mismas rutas `institucional`, `carreraalumno` y `carrera`), `SincronizeUseCase`/`SincronizeService`, `SincronizacionGateway`/`Adapter` y `SincronizacionFacultadClient` (RestClient con resolución de URL vía `GetFacultadByIdUseCase`); se preservan la actualización de email institucional, la creación de plan/carrera/legajo faltantes y la paridad de los consumidores de facultad. Puertos públicos nuevos en `personas/domicilio`, `personas/legajo`, `personas/persona`, `academico/plan` y `academico/carrera`.
- **Spoter** (`chequera/spoter`): nuevo slice con `SpoterUseCase`/`SpoterService`, `SpoterGateway`/`Adapter` y el puente `LegacyChequeraGatewayAdapter` movido a `chequera/chequera/infrastructure/adapter`; se preservan control/serie/totales/alternativas/cuotas, códigos de barras y el ajuste de vencimientos vencidos. Puertos públicos nuevos en `chequeraSerie`, `chequeraTotal`, `chequeraAlternativa` y `chequeraCuota`.
- `mvn clean test`: **2669 tests** en verde; allowlists shrink-only 389/8/5 entradas. Diagramas nuevos: `docs/hexagonal-contratoFactura.mmd`, `docs/hexagonal-sincronizacion.mmd` y `docs/hexagonal-spoter.mmd`; actualizado `docs/hexagonal-contratados.mmd`.

## Novedades Fase 5 (parte 5b-4: inflación, bajas y vistas asociadas) del refactor hexagonal (verificado en código, 2026-12-20)

- Nuevo slice `contable/asientoInflacion`: `AsientoInflacionController` (`/asientoinflacion` + alias; GET `/resultado/{ejercicioId}` y `/bienesuso/{ejercicioId}`), `AsientoInflacionUseCase`/`Service`, `AsientoInflacionGateway`/`AsientoInflacionGatewayAdapter`, modelos propios y `AsientoInflacionConflictoException`; `EjercicioExceptionAdvice` pasó a `contable/ejercicio`.
- Slice `chequera/baja`: `ProcessBajaController/Service` migrado con `BajaProceso`, `ProcessBajaUseCase`, `ProcessBajaGateway`/`Adapter`, DTO/mapper y puertos públicos `ProcesoBajaChequeraCuotaUseCase` y `ProcesoBajaDebitoUseCase`; mismos `400`/`404`, `makeBaja`/`undoBaja` y `POST` de anulación.
- Vistas y modelos migrados a sus slices: `CuentaMensual` y `CuentaSearch` (`contable/cuenta`), `CuentaMovimientoAsiento` (`contable/cuentaMovimiento`), `DomicilioKey` (`personas/domicilio`), `LegajoKey` (`personas/legajo`), `IngresoPeriodo` (`contable/ingresoPeriodo`), `OrdenPagoEntregado` (`pagos/ordenPago`), `PlantillaArancel` (`chequera/plantillaArancel`) y `TipoChequeraLectivoSede`/`TipoChequeraSede`/`TipoChequeraSearch` (`chequera/tipoChequera`).
- `CuotaDeuda` (modelo/repositorio raíz sin consumidores) fue eliminada; `SheetService`, `ChequerasConsultasUseCaseImpl`, `JpaCuentaRepositoryAdapter`, `CuentaMovimientoService`, `CuotaReferenciaService` y `BorradorEmisionService` consumen los slices/puertos nuevos. Sin cambios de rutas, status, permisos, configuración ni DDL.
- `mvn clean test`: **2647 tests** en verde; allowlists shrink-only 389/8/5 entradas. Diagramas nuevos: `docs/hexagonal-asientoInflacion.mmd`, `docs/hexagonal-ingresoPeriodo.mmd` y `docs/hexagonal-plantillaArancel.mmd`; actualizados `docs/hexagonal-cuenta.mmd`, `docs/hexagonal-cuentaMovimiento.mmd`, `docs/hexagonal-baja.mmd`, `docs/hexagonal-domicilio.mmd` y `docs/hexagonal-chequeraTipoChequera.mmd`.

## Novedades Fase 5 (parte 5b-3: PayPerTic y archivo) del refactor hexagonal (verificado en código, 2026-12-20)

- Nuevo slice `cobranza/payPerTic`: `PayPerTicController` (`/paypertic` + alias) y `PayPerTicFileController` (`/payperticfile` + alias), con DTOs/mapper web, `PayPerTicUseCase`/`Service`, `PayPerTicFileUseCase`/`Service` y `CuotaDeudaPayPerTicUseCase`/`Service`.
- Persistencia JPA propia de `paypertic` y de la vista `vw_cuota_deuda_ppt` (entidades, mapper, repositorios derivados sin `@Query` y adaptadores).
- `PayPerTicFileGateway`/`PayPerTicFileGatewayAdapter` componen los puertos públicos `GetChequeraSerieByUniqueUseCase`, `GetChequeraAlternativaByUniqueUseCase`, `GetPersonaByUniqueUseCase` y `GetDomicilioByUniqueUseCase`; el servicio preserva el XLSX de generación y la importación de rendiciones.
- `JpaPayPerTicRendicionRepositoryAdapter`, `PayPerTicFileGeneratorAdapter`, `ImportacionPagoController` y `JpaCuotaDeudaRepositoryAdapter` consumen los puertos públicos del slice; se retiraron de raíz `PayPerTicController/Service/Repository/Model/Exception`, `PayPerTicFileController/Service`, `CuotaDeudaPayPerTicService/Repository/Model` y sus entradas de allowlist.
- `mvn clean test`: **2635 tests** en verde; allowlists shrink-only 397/10/6 entradas. Diagrama nuevo: `docs/hexagonal-payPerTic.mmd`; actualizados `docs/hexagonal-cobranzaGeneracion.mmd` y `docs/hexagonal-cobranzaImportacion.mmd`.
- División pendiente de 5b: `5b-4` inflación/bajas/vistas y `5b-5` contratos/sincronización (completadas), `5b-6` Sheet y cierre de vistas legacy (detalle en `docs/plan-refactor-hexagonal-slices.md`).

## Novedades Fase 5 (parte 5b-2: sistema base y archivos) del refactor hexagonal (verificado en código, 2026-12-20)

- Nuevo slice `contable/lectivoTotal`: `LectivoTotalController` (`/lectivototal` + alias), `LectivoTotalUseCase`/`Service`, dominio, JPA (`lectivo_total`), excepción y DTOs/mapper.
- `contable/asientoIngreso` integra `IngresoAsiento`: modelo, `IngresoAsientoUseCase`/`Service`, puerto/repositorio/entidad/mapper/adapter y `IngresoAsientoException`; `JpaIngresoAsientoMapaRepositoryAdapter` y `JpaAsientoOrdenMaximoRepositoryAdapter` usan la nueva persistencia.
- Nuevo slice `sistema/tipoImpresion`: modelo/puerto/servicio/JPA (`tipoimpresion`) y `TipoImpresionNombrePort`/`Adapter` en `estadoChequera` para desacoplar `GetEstadoChequeraUseCaseImpl`.
- Nuevo slice `chequera/pagarFile`: `PagarFileController` (`/pagarfile` + alias), `PagarFileUseCase`/`Service`, `PagarFileDeuda`, gateway sobre `ChequeraCuotaDeudaQueryUseCase` (sobrecarga paginada) y `PagarFileGeneratorAdapter` adaptado; se preserva el ZIP y los totales.
- `mvn clean test`: **2622 tests** en verde; allowlists shrink-only 398/10/6 entradas. Diagramas nuevos: `docs/hexagonal-lectivoTotal.mmd`, `docs/hexagonal-tipoImpresion.mmd`, `docs/hexagonal-pagarFile.mmd`; actualizado `docs/hexagonal-asientoIngreso.mmd`.
- División pendiente de 5b: `5b-3` PayPerTic/archivo, `5b-4` inflación/bajas/vistas, `5b-5` contratos/sincronización, `5b-6` Sheet y cierre de vistas legacy (detalle en `docs/plan-refactor-hexagonal-slices.md`).

## Novedades Fase 5 (parte 5b — sistema, corte 1) del refactor hexagonal (verificado en código, 2026-12-20)

- Nuevos slices `sistema/ldap` (`UsuarioLdapController`, `UsuarioLdapService`, `InfoLdapService`, modelos/entidades/repositorios/adapters y DTOs propios), `sistema/tool` (`ToolController`, `ToolService`/`ToolUseCase`) y `contable/coeficienteInflacion` (`CoeficienteInflacionController`, `CoeficienteInflacionService`/`UseCase`, persistencia JPA con consulta derivada `findByAnhoAndMes` sin `@Query`).
- `BancariaController`/`BancariaExceptionAdvice`, `BancoMovimientoController` y `EjercicioController` pasaron a sus slices; `ContratadoPersonaController`, `OrdenPagoDetalleController` y `TipoChequeraFacultadLectivoGeograficaCantidadController` usan los servicios de consulta de sus slices y se retiraron sus wrappers raíz.
- `JpaChequeraEnvioAltaReaderAdapter`, `JpaEnvioBandejaReaderAdapter` y `ValidadorEmailAdapter` consumen `ToolUseCase`; `AsientoInflacionService` consume el slice `contable/coeficienteInflacion`; se retiró `LegacyJsonMapper`.
- `mvn clean test`: **2618 tests** en verde; allowlists shrink-only `402/11/7` líneas (400/10/6 entradas). Diagramas nuevos: `docs/hexagonal-ldap.mmd`, `docs/hexagonal-tool.mmd` y `docs/hexagonal-coeficienteInflacion.mmd`.
- **Pendiente del corte**: `SheetController/Service` y vistas legacy, contratos (`ContratoFactura/Periodo/Tool/Acreditacion/Rio`), `PayPerTic`/`PayPerTicFile`, `AsientoInflacionController/Service`, `ProcessBaja`, `PagarFile`, `Sincronize`, `Spoter`/`LegacyChequeraGatewayAdapter`, `LectivoTotal`, `IngresoAsiento`, `TipoImpresion` y views/controllers restantes; detalle en `CHANGELOG.md` y `docs/plan-refactor-hexagonal-slices.md`.

## Novedades Fase 5 (parte 5a: personas y notificaciones) del refactor hexagonal (verificado en código, 2026-12-20)

- Nuevos slices `personas/personaBeneficiario`, `personas/personaSuspendido`, `personas/postal` y `notificacion`, con dominio, puertos, aplicación, persistencia JPA, DTOs/mapper y controllers propios.
- Se preservaron las rutas, alias, status, mensajes y JSON legacy de `/personaBeneficiario`, `/personaSuspendido`, `/postal` y `/notificacion` (incluidos los `202`/`200` de notificación y los `400` de negocio de beneficiario/suspendido).
- `NotificacionGateway`/`NotificacionGatewayAdapter` componen los puertos públicos de domicilio, facultad, personaSuspendido, proveedorMovimiento, proveedor, comprobante, proveedorValor, valorMovimiento y valor, con `PublicarCorreoUseCase` implementado por `CorreoEventPublisher`; `GetDomicilioByUniqueUseCase` suma `findOptionalByUnique`.
- `ContratoAcreditacionService`, `SheetService`, `NotificacionResultadoListener` y `NotificacionOrdenPagoAdapter` (movido a `pagos/ordenPago/infrastructure/adapter`) consumen los puertos nuevos.
- Retirados de raíz controllers, services, modelos, repositorios, excepciones y `NotificacionService`/`NotificacionExamenService`/`OrdenPagoNotificacionAdapter` del cluster; tests nuevos/movidos a los slices.
- `mvn clean test`: **2613 tests** en verde; allowlists `401/10/7`. Diagramas nuevos: `docs/hexagonal-personaBeneficiario.mmd`, `docs/hexagonal-personaSuspendido.mmd`, `docs/hexagonal-postal.mmd` y `docs/hexagonal-notificacion.mmd`.

## Novedades Fase 5 (parte 4b: reportes contables — balance, mayor y sumas y saldos) del refactor hexagonal (verificado en código, 2026-12-20)

- Nuevo slice `contable/balance` con `BalanceController` (mismas rutas `/balance` y `/api/tesoreria/core/balance` para el Excel y las consultas JSON), `BalanceExceptionAdvice`, `BalanceService`, `MayorConsultaService`, `SumasSaldosService`, `MayorConsultaException` y modelos/DTOs propios.
- `ContabilidadReportesGateway`/`ContabilidadReportesGatewayAdapter` componen los puertos públicos de contabilidad, ejercicio, cuenta, cuentaMovimiento, comprobante, proveedorPago, proveedorMovimiento, valorMovimiento, proveedorValor y valor; `ContabilidadUseCase` suma overloads por `LocalDate`.
- Retirados de raíz `BalanceController`, `BalanceExceptionAdvice`, `BalanceService`, `MayorConsultaService`, `MayorConsultaException`, DTOs de mayor y `SumasSaldosService`/fila/request/response; tests movidos a `contable/balance` y `CuentaPersistenceTest` actualizado.
- `mvn clean test`: **2585 tests** en verde; allowlists `401/10/7`. Diagrama nuevo: `docs/hexagonal-balance.mmd`.

## Novedades Fase 5 (parte 4a: base contable) del refactor hexagonal (verificado en código, 2026-12-20)

- Nuevo slice `contable/contabilidad` con `ContabilidadController` (mismas rutas `/contabilidad` y `/api/tesoreria/core/contabilidad`), `ContabilidadService`/`ContabilidadUseCase`, `ContabilidadGateway`/`ContabilidadGatewayAdapter`, `SaldosCuenta`, `EjercicioContable`, `AsientoContable`, `CuentaMovimientoData`, `ProveedorMovimientoData`, `EntregaData`, `ContabilidadCalculos`, `ContableException` y `EjercicioBloqueadoException`.
- El gateway compone los puertos públicos de ejercicio, asiento, cuentaMovimiento, comprobante, proveedorMovimiento, proveedorArticulo y entrega; el servicio conserva saldos iniciales/período, saldos agrupados por cuenta, bloqueo por ejercicio, asientos, contraasiento, eliminación y ajuste de asiento de costo.
- `BalanceService`, `MayorConsultaService`, `SumasSaldosService`, `SumasSaldosFila` y `RegenerarAsientoIngresoUseCaseImpl` actualizados para consumir el slice nuevo y sus modelos (`EjercicioContable`/`SaldosCuenta`).
- Retirados de raíz `ContabilidadController`, `ContabilidadService`, `SaldosCuenta`, `ContableException` y `EjercicioBloqueadoException`; tests movidos/ampliados a `contable/contabilidad`.
- `mvn clean test`: **2585 tests** en verde; allowlists `401/10/7`. Diagrama nuevo: `docs/hexagonal-contabilidad.mmd`.

## Novedades Fase 5 (parte 3c: fachada Chequera, correo, PDF y control de series) del refactor hexagonal (verificado en código, 2026-12-20)

- Nuevo slice `chequera/chequera` con `ChequeraController` (mismas rutas `/chequera` y `/api/tesoreria/core/chequera`), `ChequeraService` (`ChequeraFacadeUseCase`), `MailChequeraService` (`MailChequeraUseCase`), `FormulariosToPdfService`, `CorreoEventPublisher` y DTOs/mapper web propios.
- `ChequeraGateway`/`ChequeraGatewayAdapter` compone los puertos públicos de los slices dueños (series, cuotas, pagos, alternativas, totales, control, eliminadas, débitos, catálogos, Spoter, domicilio, legajo/carrera y contexto Mercado Pago); `LegacyChequeraGateway` queda sólo como puente temporal para Spoter/sincronización de carrera.
- `ChequeraSerieControl` (modelo, puerto, servicio, repositorio, entidad, mapper y adapter) pasó a `chequera/chequeraSerie`; `ChequeraImpresionProperties`, `ChequeraImpresionSnapshotComparator` y `TrackChequeraImpresionUseCaseImpl` pasaron a `chequera/impresion`.
- Se movieron los DTOs root `ChequeraCuotaPagosDto`, `ChequeraDetailDto`, `ChequeraPagoDto` y `MercadoPagoContextDto` (este último a `mercadoPagoContext/infrastructure/web/dto`); se retiraron controllers/services/DTOs root de la fachada y `CorreoEventPublisher` root.
- `mvn clean test`: **2577 tests** en verde; allowlists shrink-only `401/10/7` (4 entradas obsoletas retiradas). Diagrama nuevo: `docs/hexagonal-chequera.mmd`.

## Novedades Fase 5 (parte 3b: pagos, Mercado Pago, valores de OP y tarjetas MP) del refactor hexagonal (verificado en código, 2026-12-20)

- Nuevo slice `pagos/pago` (`PagoController`, `PagoService`, `PagoGateway`, `PagoGatewayAdapter`, DTOs y mapper propios): conserva `/api/tesoreria/core/pago/...`, la unificación de pagos/reemplazos, los ítems de asiento y la idempotencia del registro de pagos de Mercado Pago.
- `PagosValoresController` pasó a `compras/compra` con `PagoValorRequest` propio y `CompraGateway.existsValorMovimientoByBanco`; se conservaron validaciones, preview y permiso `pagos.valores.editar`.
- `MercadoPagoCoreController`/`MercadoPagoCoreService` pasaron a `mercadoPagoContext`, con `ChequeraCuotaCorePort`/`ChequeraCuotaCoreAdapter` y DTOs propios; `ProcessPaymentEventUseCase` usa `PagoConsultaUseCase`.
- Nuevo slice `chequera/tipoChequeraMercadoPagoCreditCard` con dominio, JPA, servicio y controller legacy.
- `mvn clean test`: **2571 tests** en verde; allowlists sin cambios (`cross-slice-baseline.txt` 405 entradas, `controller-entity-baseline.txt` 10, `query-annotation-baseline.txt` 7). Diagramas nuevos: `docs/hexagonal-pago.mmd`, `docs/hexagonal-mercadoPagoCore.mmd` y `docs/hexagonal-tipoChequeraMercadoPagoCreditCard.mmd`.

## Novedades Fase 5 (parte 3a: facturación electrónica, débito y tipo pago fecha) del refactor hexagonal (verificado en código, 2026-12-20)

- Se migraron a capas hexagonales el CRUD de recibos de facturación electrónica (modelo, repositorio, servicio, controller y puertos de auditoría/envío), `ChequeraFacturacionElectronicaController`, `ReciboMessageCheckController` y `ChequeraMessageCheckController`, preservando rutas, alias, status y el `@RequestParam` preexistente de `findAllByPeriodo`.
- Se crearon los slices `cobranza/debito` (modelo, persistencia, servicio y todas las rutas de `/debito`) y `pagos/tipoPagoFecha` (vistas de acreditación/pago, regla de Mercado Pago 18 y `/tipopagofecha`). Se actualizaron `SheetService`, `PagoFacturableAdapter`, `FindPagosPendientesFacturaUseCaseImpl` y los consumidores de débito.
- `mvn clean test`: **2566 tests** en verde; allowlists sin cambios (`cross-slice-baseline.txt` 405 entradas, `controller-entity-baseline.txt` 10, `query-annotation-baseline.txt` 7). Diagramas nuevos: `docs/hexagonal-facturacionElectronicaRecibos.mmd`, `docs/hexagonal-debito.mmd` y `docs/hexagonal-tipoPagoFecha.mmd`.

## Novedades Fase 5 (parte 2: compras/proveedores) del refactor hexagonal (verificado en código, 2026-12-20)

- Se crearon los slices `compras/compra` (comandos de comprobantes, valores, órdenes de pago, costos y asignaciones) y `compras/costoParameter` (`GET /costoParameter/` con DTOs propios y JSON anidado preservado). `CompraGateway`/`CompraGatewayAdapter` conectan los comandos con los puertos públicos de proveedorMovimiento, proveedorArticulo, proveedorPago, proveedorValor, valorMovimiento, bancoMovimiento, entrega, track, asiento, cuentaMovimiento, comprobante, bancaria, valor y permisoEfectivo.
- Se migraron a sus slices `ProveedorPagoSincronizacionService` (+ puerto/caso de uso/adaptador de consulta sin Criteria cruzado), `ValorController`, `ValorMovimientoController`, `ProveedorValorController` y `CostoParameterController`; se preservaron rutas, alias, status, permisos (`pagos.comprobantes.anular`, `pagos.comprobantes.anular_op`) y el JSON legacy de valores y movimientos. Se retiraron los controllers/services/repositorios/excepciones/DTOs raíz del cluster y `ProveedorSearchService` sin consumidores.
- `mvn clean test`: **2560 tests** en verde; allowlists sin cambios (`cross-slice-baseline.txt` 405 entradas, `controller-entity-baseline.txt` 10 y `query-annotation-baseline.txt` 7). Diagramas nuevos: `docs/hexagonal-compra.mmd` y `docs/hexagonal-costoParameter.mmd`. Detalle completo en `CHANGELOG.md` y `docs/plan-refactor-hexagonal-slices.md`.

## Novedades Fase 5 (parte 1: académico/dependencias) del refactor hexagonal (verificado en código, 2026-12-20)

- Se completaron los slices `academico/materia`, `dependencias/localidad`, `dependencias/provincia` y `dependencias/facultadPagoCuenta`, con controllers/DTOs/mappers conservando rutas, alias, status y mensajes legacy (`ProvinciaController` mantiene su `@RequestParam("nombre")` preexistente).
- Las vistas `CarreraKey`, `FacultadLectivo`, `FacultadLectivoSede`, `FacultadPersona` y `GeograficaLectivo` pasaron a sus slices dueños con puertos, casos de uso, persistencia y endpoints propios.
- Los consumidores cruzados usan puertos/adaptadores: `FacultadPagoCuentaPort` en `contable/asientoIngreso`, `UbicacionDomicilioPort` en `personas/domicilio` y `UbicacionNombrePort` en `umhub/consulta`; se retiraron los modelos/servicios/controller/repositorios raíz del cluster.
- `mvn clean test`: **2556 tests** en verde; `cross-slice-baseline.txt` 409 → 407 líneas (405 entradas), `controller-entity-baseline.txt` 12 → 10 entradas y `query-annotation-baseline.txt` 7. Detalle completo en `CHANGELOG.md` y `docs/plan-refactor-hexagonal-slices.md`.

## Novedades Fase 4 del refactor hexagonal (verificado en código, 2026-12-20)

- Se eliminaron los 10 archivos `legacy/` de los 6 slices de alto fan-in (`contable/ejercicio`, `contable/bancaria`, `contable/bancoMovimiento`, `pagos/valorMovimiento`, `pagos/proveedorPago`, `pagos/proveedorValor`) y se retiraron los servicios/repositorios raíz duplicados; los consumidores legacy usan los slices y puertos públicos.
- Se preservaron rutas y JSON legacy de `Ejercicio`, `Bancaria`, `Valor`, `ValorMovimiento` y `ProveedorValor`, incluidos anidamientos y auditoría; `ValorMovimiento` conserva fecha y orden del contraasiento de anulación. `PagoAplicado`/`ValorAplicado` son read models del detalle de movimientos de proveedor.
- `mvn clean test`: **2526 tests** en verde; `cross-slice-baseline.txt` 411 → **409** (2 entradas obsoletas retiradas), `controller-entity-baseline.txt` 12 y `query-annotation-baseline.txt` 7. Detalle completo en `CHANGELOG.md` y `docs/plan-refactor-hexagonal-slices.md`.

## Novedades Fase 3 del refactor hexagonal (verificado en código, 2026-12-19)

- Se eliminaron los 14 archivos `legacy/` de los 6 slices acoplados (`chequera/reemplazo`, `chequera/chequeraSerie`, `cobranza/importacionPago`, `compras/proveedorArticulo`, `compras/proveedorMovimiento`, `pagos/entrega`) y se migraron a capas hexagonales propias los read models, puertos, casos de uso, persistencia, DTOs/mappers y controllers asociados.
- `ChequeraSerieAlta`/`ChequeraSerieAltaFull`/`SpoterData` quedaron como read models con IDs/escalares; `ClickPagosLinea` usa `chequeraCuotaId`; `ProveedorArticulo` referencia `articuloId` y resuelve el artículo por puerto público; `ProveedorArticuloTrack` y `ProveedorComprobante` guardan sólo IDs; `Entrega`/`EntregaDetalle` tienen dominio propio con IDs; `CostoService`/`ordenPago` no usan entidades ni agregan `@RequestParam`.
- `mvn clean test`: **2504 tests** en verde; `cross-slice-baseline.txt` 415 → 411 y `controller-entity-baseline.txt` 13 → 12. Detalle completo en `CHANGELOG.md` y `docs/plan-refactor-hexagonal-slices.md`.

## Novedades 16.0.2 (verificado en código)

- **fix(contable/cuentaMovimiento)**: `DeleteAsientoUseCaseImpl` valida las líneas antes de borrar y lanza `AsientoConflictoException` sin borrar nada si el asiento tiene líneas de más de un comprobante o documento (`proveedorMovimientoId`), o si mezcla líneas de factura con líneas de asignación de costos (concepto normalizado `asignacion de costos`). El borrado por comprobante mantiene el rechazo de líneas ajenas y suma el de la mezcla factura/asignación cuando el comprobante no es el `1` genérico.
- **fix(contable/asiento)**: `JpaAsientoOrdenMaximoRepositoryAdapter` agrega los punteros contables de `movprov` (`ProveedorMovimientoEntity`) y `entrega` (`EntregaEntity`) al máximo que siembra la secuencia `contable_asiento_secuencia`, además de `asiento`, `movcon`, `ingreso_asiento`, `valores` y los cierres del ejercicio. Evita reutilizar un orden ya referenciado por una factura o asignación aunque no tenga filas en `asiento`/`movcon`.
- **fix(contable/facade)**: `ContabilidadService.deleteAsiento(fecha, orden)` valida el ejercicio (inexistente o bloqueado ⇒ `EjercicioBloqueadoException`, devuelve `false`), borra con `CuentaMovimientoService.deleteAsiento` y elimina la cabecera `asiento` si existe. `saveAsiento` deja de invocar `deleteAsientoDesde`, que borraba la cabecera recién creada y dejaba `movcon` huérfano; el orden ya viene reservado y libre por `ReservarOrdenContableUseCase`.
- **fix(controller/facade/CompraController)**: los comandos legacy de comprobantes, valores y orden de pago traducen `AsientoConflictoException` a `409 Conflict` (en `anulateComprobante` con cuerpo `{error: ASIENTO_CONFLICTO, message}`) en lugar del error genérico.
- **fix(pagos/facturaCompra)**: `FacturaCompraService` completa `proveedorMovimientoId` en las líneas de cuenta movimiento que genera.
- **fix(pagos/ordenPago)**: `FacturaAsientoValidator` valida que los punteros contables de factura y entrega apunten a asientos reales y propios; `OrdenPagoPreparador.preparar` informa `Factura ... con asiento contable inválido` / `Asignación de costos ... con asiento contable inválido`, y `contextoDe` descarta el orden inválido para que la reconstrucción lo regenere.
- **fix(pagos/trazaContable)**: `TrazaContableCalculator` decide la propiedad de líneas por documento (`proveedorMovimientoId`) y distingue asignaciones de costos, usando las facturas de pago vía `ProveedorPagoService`; `AsientoPropuestoBuilder.fechaDe` conserva la fecha contable del hijo aunque el orden esté vencido o inválido.
- Tests: `DeleteAsientoUseCaseImplTest`, `FacturaAsientoValidatorTest` (nueva), `TrazaContableCalculatorTest`, `FacturaCompraServiceTest`, `AsientoOrdenMaximoIT` y `EjercicioBloqueadoConsumidoresTest`.

> Basado en `git diff HEAD` (staged, 2026-12-18): 16 archivos, +608/−47 —10 de `src/main` (incluido `FacturaAsientoValidator`) y 6 suites de `src/test`— más `pom.xml`, `CHANGELOG.md`, `README.md`, `docs/README.md` y los diagramas `hexagonal-asiento.mmd`, `hexagonal-cuentaMovimiento.mmd`, `hexagonal-ordenPago.mmd` y `hexagonal-trazaContable.mmd`. Sin endpoints nuevos ni cambios de contrato exitoso; correcciones de consistencia contable, validación de punteros, borrado seguro y `409` ante conflicto en endpoints legacy existentes ⇒ **patch** (`16.0.1` → `16.0.2`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 16.0.1 (verificado en código)

- **fix(personas/deudaExamen)**: `GetDeudaExamenUseCaseImpl` consulta el legajo (`FindLegajoByUniqueUseCase`) cuando no hay chequeras en el lectivo corriente; si la carrera tiene `chequeraunica == 1`, busca las chequeras de lectivo `<=` el corriente ordenadas por `lectivoId` descendente (`ChequeraSerieService.findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqual`, derivada `findAllByPersonaIdAndDocumentoIdAndFacultadIdAndLectivoIdLessThanEqualOrderByLectivoIdDesc`). Sin flag/legajo/carrera se mantiene el fallback previo; sin cambios de ruta, contrato, esquema ni dependencias.
- Tests: se amplía `GetDeudaExamenUseCaseImplTest` con 8 escenarios (flag ausente, carrera nula, serie anterior con deuda cero/arancel vencido/matrícula impaga y habilitación manual vigente). Diagrama `docs/hexagonal-deudaExamen.mmd` actualizado con `FindLegajoByUniqueUseCase`.

> Basado en `git diff HEAD` (staged, 2026-12-17): 8 archivos, +256/−11 —`ChequeraSerieService`/`GetChequeraSerieLectivoIdsByPersonaUseCase(Impl)`/`ChequeraSerieRepository` con la derivada nueva, `GetDeudaExamenUseCaseImpl` con el fallback por `Carrera.chequeraunica` y `GetDeudaExamenUseCaseImplTest`— más `pom.xml`, `CHANGELOG.md`, `README.md`, `docs/README.md` y `docs/hexagonal-deudaExamen.mmd`. Fix correctivo sobre endpoint existente sin cambios de contrato ⇒ **patch** (`16.0.0` → `16.0.1`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 16.0.0 (verificado en código)

- **feat(chequera/facturacionElectronicaEnvio)**: **slice nuevo** bajo `chequera/` con base `/api/tesoreria/core/chequera/facturacionElectronica/envio` (sólo ruta larga) y cola persistente `facturacion_electronica_envio` con estados `PENDIENTE`, `ENVIANDO`, `ENVIADA`, `ERROR_TRANSITORIO` y `ERROR_DEFINITIVO`:
  - `POST /reclamar` (body opcional `{lote, leaseSegundos}`, defaults 50 y 300, rangos 1..500 y 1..3600): reclama en lote por prioridad y antigüedad con lock pesimista por fila y emite `leaseToken`/`leaseHasta`; incrementa `intentos`.
  - `POST /{facturacionElectronicaId}/resultado` (`leaseToken`, `estado`, `errorCodigo`, `errorMensaje`, `proximoIntento`): valida que el lease siga vigente (`409` en conflicto, `404` si no existe el envío; `ERROR_TRANSITORIO` exige `proximoIntento`).
  - `POST /{facturacionElectronicaId}/reenviar` (permiso `chequeras.facturacionElectronica.enviar`, alcance por sede): reencola como `PENDIENTE` prioritario y reinicia intentos/errores; `409` si el envío está `ENVIANDO`.
  - `GET /resumen` (permiso `chequeras.facturacionElectronica.consultar`, alcance global): contadores por estado, prioritarios, pendiente más antiguo, próximo intento, último enviado y últimos diez errores.
- **feat(chequera/facturacionElectronica)**: el detalle de la chequera expone por recibo `estadoEnvio`, `intentosEnvio`, `proximoIntentoEnvio`, `enviadoAt`, `errorEnvioCodigo`, `errorEnvioMensaje` y `actualizadoEnvio`; al persistir una factura electrónica (alta individual o lote) se crea en la misma transacción su fila de envío `PENDIENTE` si falta.
- **fix(recibos-emitidos/libro IVA)**: `SheetService` lee el estado desde la cola de envío y la columna 11 del XLSX pasa de «Enviada» (`Sí`/`No`) a «Estado Envío».
- **BREAKING refactor(facturacionElectronica)**: se elimina el envío legacy (`POST /api/tesoreria/core/chequera/facturacionElectronica/recibo/{id}/enviar`, `GET /facturacionElectronica/pendientes`, `FacturadorReciboClient`), `FacturacionElectronica` deja de mapear `enviada`/`retries` y `ReciboFacturacionElectronicaResponse` reemplaza `enviada`/`retries` por los campos de envío. **BREAKING refactor(personas/persona)**: se retira `GET /api/tesoreria/core/persona/pendientes/preuniversitario/{facultadId}/{lectivoId}/{geograficaId}` y la clave `chequeras.pendientes.preuniversitario`; queda sólo el listado de grado.
- **DDL**: `docs/sql/V456__facturacion_electronica_envio.sql` crea `facturacion_electronica_envio` con backfill desde `enviada`/`retries`; `docs/sql/V457__facturacion_electronica_legacy_envio_limpieza.sql` elimina `enviada` y `retries` de `facturacion_electronica` (aplicar tras desplegar core, facturador, sender y frontend nuevos).
- Tests: suites nuevas `EnvioFacturacionServiceTest`, `EnvioFacturacionControllerTest` y `EnvioFacturacionRepositoryAdapterTest`; `SheetServiceLibroIvaTest` y `FacturacionElectronicaChequeraControllerTest` actualizadas, y retiro de las suites del envío legacy y de pendientes preuniversitarios. Diagramas nuevo/actualizados `docs/hexagonal-facturacionElectronicaEnvio.mmd`, `docs/hexagonal-facturacionElectronica.mmd` y `docs/hexagonal-persona.mmd` registrados en el visor.

> Basado en `git diff HEAD` (staged, 2026-12-17): 59 archivos, +1670/−552 —slice nuevo `facturacionElectronicaEnvio`, refactor del envío en `facturacionElectronica`, `FacturacionElectronicaService`/`SheetService`, retiro de pendientes preuniversitarios en `personas/persona`/`permisos.yaml`, scripts `docs/sql/V456`/`V457` y suites de `src/test`— más `pom.xml`, `CHANGELOG.md`, `README.md`, `docs/README.md`, los diagramas y el visor en esta preparación. Se eliminan endpoints públicos y campos del contrato de recibo (`enviada`/`retries`) ⇒ **major** (`15.1.0` → `16.0.0`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 15.1.0 (verificado en código)

- **feat(chequera/facturacionElectronicaAutomatica)**: **slice nuevo** bajo `chequera/` con base `/api/tesoreria/core/chequera/facturacionElectronica/automatica` (sólo ruta larga). Gestiona una **cola persistente** de facturación electrónica sobre `facturacion_electronica_trabajo` y `facturacion_electronica_intento`:
  - `GET /estado` (permiso `chequeras.facturacionElectronica.consultar`): contadores por estado (`PENDIENTE`, `EN_PROCESO`, `EMITIDA`, `ERROR_TRANSITORIO`, `RECHAZADA`, `REQUIERE_REVISION`) y `ultimoEmitido`.
  - `POST /trabajos` (mismo permiso; filtro opcional por body `{estado,page,size}`, `size` 1..100): listado paginado.
  - `POST /procesar` (permiso `.procesar`; body opcional `{limite}`, default 20): procesa la cola y devuelve `{procesados, emitidas, rechazadas, transitorias, revision, omitidas, circuitOpen}`.
  - `POST /trabajo/{trabajoId}/reintentar` (permiso `.reintentar`): vuelve a `PENDIENTE` con intentos/errores en cero; `400` si está `EN_PROCESO` o `EMITIDA`.
  - `POST /trabajo/{trabajoId}/reconciliar` (permiso `.reconciliar`): sólo `REQUIERE_REVISION`; consulta AFIP por el número esperado, valida resultado `A`, documento e importe, y registra/emite la factura.
  - `POST /backfill` (permiso `.backfill`; body `{fechaDesde, fechaHasta, limite}`): encola pagos históricos elegibles (por defecto 90 días, límite 500).
- **feat(chequera/facturacionElectronicaAutomatica)**: `DetectorFacturacionService` selecciona por Criteria API sólo IDs de `chequera_pago` con `tipoPagoId > tipoPagoMinimo` (default 2), sin factura previa ni trabajo en cola. `EmisionFacturacionService` reclama trabajos con lock pesimista, registra cada intento con `numeroEsperado` y emite vía Feign a `tesoreria-facturador-service` (`FacturadorFacturacionClient`: `POST /api/tesoreria/facturador/emitir`, `GET /api/tesoreria/facturador/consultar/{tipoAfip}/{puntoVenta}/{numeroComprobante}`). Rechazo AFIP/4xx → `RECHAZADA`; timeout/indeterminado → `REQUIERE_REVISION`; transitorio → `ERROR_TRANSITORIO` con backoff `1,5,15,60,360` min y `REQUIERE_REVISION` al agotar 8 intentos; circuit breaker tras 5 fallos (pausa 10 min). El alta exitosa persiste en `facturacion_electronica` (`enviada = 0`, `retries = 0`).
- **feat(chequera/facturacionElectronicaAutomatica)**: `FacturacionElectronicaAutomaticaWorker` corre detección periódica (cron cada 5 min), reconciliación diaria (04:00), worker de cola (cada 5 s, lote 100) y recuperación de leases vencidos (`stale-minutes` 5); activo salvo `app.testing=true`. Propiedades en `FacturacionElectronicaAutomaticaProperties` (`tesoreria.facturacion-electronica.automatica`). `bootstrap.yml` agrega variables `TESORERIA_FACTURACION_AUTOMATICA_*`.
- **feat(permisos)** / **DDL**: 4 claves nuevas en `permisos.yaml` (`chequeras.facturacionElectronica.procesar`, `.reintentar`, `.reconciliar`, `.backfill`) y `docs/sql/V455__facturacion_electronica_automatica_permisos.sql`; `docs/sql/V454__facturacion_electronica_automatica.sql` crea las dos tablas nuevas sin tocar `facturacion_electronica`.
- Tests: suites nuevas `DetectorFacturacionServiceTest`, `EmisionFacturacionServiceTest`, `PagoFacturableCriteriaRepositoryImplTest`, `PreparadorFacturacionTest` y `FacturacionElectronicaAutomaticaControllerTest`; diagrama nuevo `docs/hexagonal-facturacionElectronicaAutomatica.mmd` registrado en el visor.

> Basado en `git diff HEAD` (staged, 2026-12-16): 64 archivos, +3794/−0 —57 archivos de `src/main` (54 nuevos en `src/main/java` del slice `facturacionElectronicaAutomatica` y `FacturadorFacturacionClient`, la modificación de `FacturacionElectronicaRepository`, y `bootstrap.yml`/`permisos.yaml`), 5 suites nuevas en `src/test` y los scripts `docs/sql/V454`/`V455`— más `pom.xml`, `CHANGELOG.md`, `README.md`, `docs/README.md`, `docs/hexagonal-facturacionElectronicaAutomatica.mmd`, `docs/index.html` y `docs/script.js` en esta preparación. Todo aditivo (endpoints nuevos, tablas nuevas, permisos nuevos) ⇒ **minor** (`15.0.1` → `15.1.0`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 15.0.1 (verificado en código)

- **fix(contable/asientoIngreso)**: el worker del job masivo (`AsientoIngresoJobWorker`) pasa a regenerar a través de `AsientoIngresoService` en lugar de invocar directamente `RegenerarAsientoIngresoUseCase`, y se elimina su manejo local de `DataIntegrityViolationException`. Así el masivo comparte con la regeneración individual el reintento único ante clave duplicada en `ingreso_asiento`/`asiento` o bloqueo pesimista, y el duplicado en `chequera_pago_asiento` se registra como `REGENERACION_FALLIDA` con el mensaje del servicio (sin reintento).
- Tests: suite nueva `AsientoIngresoJobWorkerTest` (reintento ante duplicado de `asiento` que termina en `GENERADO` y duplicado en `chequera_pago_asiento` registrado como `REGENERACION_FALLIDA` en un solo intento).
- Diagrama: `docs/hexagonal-asientoIngreso.mmd` refleja que el worker regenera vía `AsientoIngresoService`.

> Basado en `git diff HEAD` (staged, 2026-12-16): 4 archivos, +124/−26 —`AsientoIngresoService` (javadoc), `AsientoIngresoJobWorker`, la suite nueva `AsientoIngresoJobWorkerTest` y `docs/hexagonal-asientoIngreso.mmd`— más `pom.xml`, `README.md`, `docs/README.md` y `CHANGELOG.md` en esta preparación. Sin cambios de rutas, DTOs, contratos, configuración, dependencias, permisos ni DDL; es un fix interno sin capacidad pública nueva ⇒ **patch** (`15.0.0` → `15.0.1`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 15.0.0 (verificado en código)

- **feat(chequera/facturacionElectronica)**: **slice nuevo** bajo `chequera/` con base `/api/tesoreria/core/chequera/facturacionElectronica` (sólo ruta larga), protegido por 5 claves nuevas (`chequeras.facturacionElectronica.consultar`, `.delegar`, `.eliminar`, `.enviar` y `.recibosEmitidos`). `GET /{facultadId}/{tipoChequeraId}/{chequeraSerieId}` devuelve la delegación fiscal, los recibos y los pagos de la chequera; `PUT`/`DELETE .../delegacion` crea/actualiza o elimina los datos fiscales (CUIT sin guiones, e-mail validado, Condición IVA restringida a los 6 valores históricos); `POST /recibo/{facturacionElectronicaId}/enviar` reenvía el recibo por Feign a `tesoreria-facturador-service` (`GET /api/tesoreria/facturador/sendOne/recibo/{id}`, responde `502` si falla); `POST /recibos-emitidos` con `{fechaDesde,fechaHasta}` genera el XLSX del libro IVA (sólo usuarios con alcance global). La validación de sede reutiliza `SedeAccessValidator` (`validarChequera`/`validarAlcanceGlobal`).
- **BREAKING fix(baja/processBaja)**: `GET /processBaja/undo/{facultadId}/{tipoChequeraId}/{chequeraSerieId}` (y su alias `/api/tesoreria/core/processBaja/undo/...`) pasa a **`POST`**. Un consumidor que siga usando `GET` deja de funcionar. `ProcessBajaService.makeBaja` responde `400` ante baja/fecha/identificadores nulos y `404` si la chequera serie no existe (antes `IllegalArgumentException`/error de FK `500`).
- **feat(configuration/security)**: `JwtIdentityRequestFilter` + `JwtIdentityConfiguration` exponen el `sub` numérico del JWT válido como `X-User-Id`/`X-Usuario-Id` y pisan cualquier header enviado por el cliente (evita spoofing), manteniendo el header original como fallback para legacy/VB6 o llamadas internas sin JWT. `JwtConfiguration.jwtDecoder` valida además emisor (`app.jwt.issuer`, default `tesoreria-core`) y vigencia con `JwtValidators.createDefaultWithIssuer`.
- **fix(chequera/politicaArancelaria)**: las cuotas sintéticas armadas desde `lectivo_cuota` completan `chequeraSerieId`, `mes`, `anho` y `tramoId`, y el recálculo de código de barras se omite si falta identidad, importes o vencimientos en lugar de fallar con `DecimalFormat.format(null)` (`500`).
- **fix(umhub/reservaVacante)**: `CreateReservaVacanteUseCaseImpl` valida `tipoDocumento`, `campanhaId` y `numeroDocumento` antes de persistir o llamar a Mercado Pago (`400` ante faltantes o documento sin dígitos) y la creación pasa a ser `@Transactional`.
- **fix(recibos-emitidos/libro IVA)**: `SheetService` separa `generarLibroIvaWorkbook`/`generarLibroIvaXlsx` (bytes en memoria para el endpoint), tolera nulos y chequeras/comprobantes ausentes completando celdas vacías en vez de fallar, y `generateLibroIva` conserva la escritura a archivo en `path.files`.
- **DDL**: `docs/sql/V453__facturacion_electronica_permisos.sql` siembra de forma idempotente las 5 claves de catálogo (sólo datos, sin esquema ni asignación a roles/usuarios); también están en `permisos.yaml`.
- Tests: suites nuevas `FacturacionElectronicaChequeraControllerTest`, `GetDetalleFacturacionElectronicaUseCaseImplTest`, `SaveDelegacionFacturacionElectronicaUseCaseImplTest`, `DeleteDelegacionFacturacionElectronicaUseCaseImplTest`, `EnviarReciboFacturacionElectronicaUseCaseImplTest`, `GenerarRecibosEmitidosUseCaseImplTest`, `JwtIdentityRequestFilterTest`, `SheetServiceLibroIvaTest`, `ProcessBajaServiceTest` y `CreateReservaVacanteUseCaseImplTest`; se amplían las dos suites de `politicaArancelaria`.

> Basado en `git diff HEAD` (staged, 2026-12-15): 73 archivos, +3113/−73 —59 archivos nuevos y modificados de `src/main` (slice `facturacionElectronica`, filtro de identidad JWT, `SedeAccessValidator`, `ProcessBaja`, `SheetService`, `politicaArancelaria`, `reservaVacante`, `permisos.yaml` y el cliente Feign del facturador), 12 suites bajo `src/test` (10 nuevas), `docs/sql/V453__facturacion_electronica_permisos.sql` y `.github/workflows/generate-docs.yml`— más `pom.xml`, `README.md`, `docs/README.md`, `docs/hexagonal-facturacionElectronica.mmd` (nuevo), `docs/hexagonal-auth.mmd`, `docs/index.html` y `docs/script.js` en esta preparación. La ruta de `undo` de `processBaja` cambia de `GET` a `POST` ⇒ **major** (`14.3.1` → `15.0.0`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 14.3.1 (verificado en código)

- **chore(deps)**: Spring Boot `4.1.2` → `4.2.0` y Spring Cloud `2025.1.4` → `2026.0.0`; springdoc-openapi `3.1.1` → `3.3.0`, OpenPDF `3.0.5` → `4.0.0`, Guava `33.7.2-jre` → `33.8.0-jre` y JaCoCo `0.8.15` → `0.8.16`. Se retiran los overrides que el BOM ya gestiona (Kotlin, Lombok, MySQL Connector/J, json-path y commons-fileupload) y la dependencia `jackson-datatype-jsr310`.
- **refactor(configuration)**: migración completa a **Jackson 3** (`tools.jackson`): `JacksonException` reemplaza a `JsonProcessingException`, y `ValueSerializer`/`ValueSerializerModifier`/`SerializationContext` a `JsonSerializer`/`BeanSerializerModifier`/`SerializerProvider`. Sólo quedan las anotaciones `com.fasterxml.jackson.annotation`, que Jackson 3 conserva.
- **fix(configuration)**: los `JsonMapper` construidos a mano desactivan `FAIL_ON_NULL_FOR_PRIMITIVES` (Jackson 3 lo activa por defecto) para conservar la semántica de `spring.jackson.deserialization.fail-on-null-for-primitives: false`; `JacksonEscrituraValorSerializer` fija `FAIL_ON_EMPTY_BEANS`, ISO-8601 y la detección de claves duplicadas, así que el JSON guardado en el historial de escrituras no cambia.
- Sin cambios de rutas, DTOs, contratos, configuración obligatoria ni DDL; sin dependencias nuevas (sólo versiones y la coordenada `tools.jackson.module:jackson-module-kotlin`).

> Basado en `git diff HEAD` (staged, 2026-12-14): 41 archivos, +228/−185 —30 de `src/main`, 9 suites de `src/test`, `pom.xml` y `AGENTS.md`— más esta documentación (`README.md`, `docs/README.md`, `docs/dependencies.mmd` y la versión del `pom.xml`). Todo interno ⇒ **patch** (`14.3.0` → `14.3.1`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 14.3.0 (verificado en código)

- **feat(auth)**: **JWT de sesión real** (RS256). `JwtConfiguration` genera el par RSA al arrancar y expone `JwtEncoder`/`JwtDecoder`; `JwtTokenService` emite `sub`, `login`, `nombre`, `geograficaId`, `dependenciaId`, `facultadId`, `responsableAcademicaId` y `roles` (los permisos no viajan en el token: se resuelven contra `permisoEfectivo`). `LoginResponse` deja de devolver el token ficticio y suma `facultadId` y `guaraniResponsableAcademica`; `GET /api/tesoreria/core/auth/jwks` publica el JWKS. Configuración `app.jwt.*` (`APP_JWT_ISSUER`, `APP_JWT_AUDIENCE`, `APP_JWT_TTL_SECONDS`).
- **Cambio de comportamiento**: `GET /api/tesoreria/core/auth/me/{userId}` exige ahora un `Bearer` cuyo `sub` sea el `userId` (`401`/`403`) y no renueva sesión. La auditoría (`AuditRequestFilter`) toma actor y login del JWT y sólo usa los headers `X-User-Id`/`X-Login` como respaldo.
- **feat(chequera/arancelCalculo)**: slice nuevo para calcular el **tipo de arancel de grado por semestre** con datos de Guaraní: `POST /api/tesoreria/core/arancel/calculo` (por facultad/tipo/serie, sólo grado) y `POST /api/tesoreria/core/arancel/calculo/lote`, con el permiso `chequeras.arancel.calcular`. Regla: `limite = (cantidad + 1) / 2`, `COMPLETO` si las cursadas alcanzan el límite, `PARCIAL` si no y `SIN_DATOS` sin información; las materias anuales suman en ambos semestres.
- **feat(chequera/estadoChequera)**: **habilitación manual de deudores** (paridad con `frmEstChequera`): `GET`/`PUT .../estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/habilitacionDeudor` con permiso `chequeras.habilitarDeudor`, deuda calculada en el servidor y escritura de `tesestado`/`tesestadoh` en la facultad; `400` con observaciones o fecha inválidas y `502` si la facultad no responde. `GetDeudaExamenUseCaseImpl` deja de autorizar con sólo `manual = 1`: la fecha tope debe cubrir el examen (inclusive).
- **feat(guarani)**: seguridad del módulo nuevo: filtro de defensa en profundidad para escrituras de `guaraniUbicacion` (`guarani.ubicaciones.administrar`), propagación del JWT del usuario en `GuaraniCursadaClient` con respaldo `X-Internal-Token`, cliente `GuaraniArancelClient` de servicio, 9 claves `guarani.*` en `permisos.yaml` y los roles `ADMIN_GUARANI`/`OPERADOR_GUARANI`/`OPERADOR_PREUNIVERSITARIO`/`CONSULTA_GUARANI` en `roles.yaml` (`docs/sql/V452__guarani_permisos_roles.sql` como camino offline).
- Tests: suites nuevas `CalcularArancelUseCaseImplTest`, `ArancelCalculoControllerTest`, `FindHabilitacionDeudorUseCaseImplTest`, `SaveHabilitacionDeudorUseCaseImplTest` y `GetDeudaExamenUseCaseImplTest`; se amplían las de auth, estado de chequera, consumidor de tesorería-estado y auditoría.

> Basado en `git diff HEAD` (staged, 2026-12-12): 64 archivos, +2597/−43 —JWT de auth, filtro de Guaraní, slice `arancelCalculo`, habilitación de deudor, clientes Feign, configuración, catálogos de permisos/roles y 11 suites (5 nuevas)— más `docs/sql/V452__guarani_permisos_roles.sql`, `pom.xml`, `README.md`, `docs/README.md` y los diagramas `hexagonal-auth.mmd`, `hexagonal-estadoChequera.mmd` y `hexagonal-arancelCalculo.mmd` (registrado en el visor), y los 4 archivos del commit `6f8c157a` (Santander efectivo). Endpoints y campos aditivos; `/me` pasa a exigir el token que el login ya devuelve ⇒ **minor** (`14.2.0` → `14.3.0`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 14.2.0 (verificado en código)

- **feat(chequera/emision)**: **preview de "Aplicar P.A."** en `POST /api/tesoreria/core/emision/chequera/borradores/{borradorId}/politica/preview/{productoId}/{alternativaId}/{cuotaId}` (permiso `chequeras.emision.individual`). Responde `requiereSeleccionReferencia`, `puedeElegirReferencia`, `motivo`, `referenciaActual` y `tiposReferencia[]` (tipo, nombre, sede, alternativa, valor y `disponible`) sin modificar el borrador; la sede se valida con `sedeEmision` y el borrador debe estar abierto.
- **feat(chequera/emision)**: **referencia manual** en `POST .../politica/{productoId}/{alternativaId}/{cuotaId}/referencia/{tipoChequeraReferenciaId}`, protegida por la clave nueva `chequeras.emision.politica.referencia_tipo` (sin la clave responde `403 SIN_PERMISO_REFERENCIA`). El header opcional `X-User-Id` identifica al usuario, igual que en la edición de cuotas bloqueadas.
- **feat(chequera/emision)**: `CuotaReferenciaService` centraliza la referencia para la P.A. del borrador y la automática. Busca la cuota real de la **misma serie** (mismo producto; para Matrícula, 50 % del Arancel si no hay Matrícula) y sólo cae al diseño `lectivo_cuota` del lectivo corriente de la misma alternativa. Cachea la carga y los porcentajes de arancel; la corrida masiva la invalida. Los candidatos manuales se listan desde la vista `vw_tipochequera_lectivo_sede` por facultad/sede.
- **fix(chequera/emision)**: se elimina la referencia "de cualquier producto de la misma serie" (`LEGACY`) y la búsqueda en otras chequeras del alumno; la cuota seleccionada, las vencidas y los valores no positivos nunca se usan como referencia.
- **Refactor**: `ReferenciaCuotaResolver` (dominio puro) concentra el orden de búsqueda; `PoliticaArancelariaReferenciaService` y `PoliticaArancelariaElegibilidad.esActual` se eliminan y `PoliticaArancelariaCalculoService.calcular` deja de recibir la lista de cuotas de la alternativa.
- Tests: suites nuevas `CuotaReferenciaServiceTest` y `ReferenciaCuotaResolverTest`; `BorradorEmisionServiceTest` suma `aplicaPoliticaConTipoDeReferenciaElegido` y `previewPoliticaDevuelveCandidatosSiNoHayReferenciaYPermiso`.

> Basado en `git diff HEAD` (staged, 2026-12-11): 34 archivos, +1454/−482 —25 archivos de `src/main` (11 nuevos y 1 baja), 7 suites (2 nuevas) y los diagramas de `emisionChequera` y `politicaArancelaria`— más `pom.xml` en esta preparación. Sin DDL, sin cambios en las rutas existentes y con endpoints y campos aditivos ⇒ **minor** (`14.1.0` → `14.2.0`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 14.1.0 (verificado en código)

- **feat(chequera/emision)**: nueva clave de permiso `chequeras.emision.editarImportes` que permite editar importes y vencimientos de las cuotas **bloqueadas por origen manual** en el borrador de emisión. `PUT /api/tesoreria/core/emision/chequera/borradores/{borradorId}` acepta el header opcional `X-User-Id`, resuelve las claves efectivas con `GetPermisosEfectivosUseCase` y `BorradorFactory.aplicarEdiciones` recibe el flag `puedeEditarBloqueadas`.
- **Límite del override**: sólo se destraba el candado manual (`bloqueado` sin `protegida()`). Las cuotas pagadas, de baja o compensadas siguen respondiendo `CUOTA_INMUTABLE`, la cuota editada conserva `manual = 1` y `bloqueado = 1`, y sin `X-User-Id` el candado no se destraba.
- **Aditivo**: `ContextoEmisionResponse.Permisos` expone `puedeEditarImportes` para habilitar la edición en el frontend; `EmisionChequeraUseCase`/`EmisionChequeraFacade` suman la sobrecarga `actualizarBorrador(borradorId, data, usuarioId)` y conservan la de dos argumentos.
- Tests: `BorradorEmisionServiceTest` (+3: con clave, sin clave y sin usuario) y `BorradorFactoryTest` (+3: con permiso sobre bloqueada, sin permiso y permiso sobre protegida).

> Basado en `git diff HEAD` (staged, 2026-12-11): 11 archivos, +161/−14 —9 bajo `src/main` (servicios, façade, puerto, controller, DTOs, mapper y `permisos.yaml`) y 2 suites bajo `src/test`— más `pom.xml` en esta preparación. Sin DDL, sin cambios de rutas y con un campo aditivo en el contexto ⇒ **minor** (`14.0.1` → `14.1.0`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 14.0.1 (verificado en código)

- **fix(baja)**: `POST /processBaja/make` normaliza `egresado` nulo a `0` antes de guardar la baja (evita el 500 por `Column 'egresado' cannot be null`).
- **fix(chequera/emision)**: el alta de una **serie nueva** vuelve a emitir: la emisión persiste `chequera_total` y `chequera_alternativa` (con `flush`) antes de insertar las cuotas, respetando la cadena de FK (`serie → total → alternativa → cuota`); `chs_cur_id` y `chs_observ` nunca se envían en `null` (curso `0` y observaciones vacías).
- **fix(chequera/emision)**: `regenerarAlternativas` sincroniza **todas las alternativas del diseño**, indexadas por `producto.alternativa`; antes sólo procesaba la elegida y usaba `productoId` como clave, dejando las cuotas de las otras alternativas sin fila padre.
- **fix(chequera/emision)**: el numerador (`JpaNumeradorChequeraAdapter`) reserva en `chequera_serie_control` con `0` en las columnas `csc_*_nueva` (`NOT NULL`), corre en transacción propia (`REQUIRES_NEW`) y reintenta hasta 5 veces si otra transacción tomó el número; sólo al agotar los intentos informa `CONFLICTO_NUMERACION`, y los errores de integridad que no son de numeración ya no se muestran como conflicto.
- Tests: `EmisionChequeraServiceTest` suma `emiteUnaChequeraNuevaConObservacionesVaciaYCursoCero` e `insertaTotalesYAlternativasAntesDeLasCuotasEnUnaSerieNueva`; suite nueva `JpaNumeradorChequeraAdapterTest` (5 casos).

> Basado en `git diff HEAD` (staged, 2026-12-10): 4 archivos, +376/−26 —`EmisionChequeraService` y `JpaNumeradorChequeraAdapter` en `src/main`, `EmisionChequeraServiceTest` ampliado y `JpaNumeradorChequeraAdapterTest` nuevo en `src/test`— más `pom.xml` en esta preparación. Sin cambios de rutas, contratos ni DDL ⇒ **patch** (`14.0.0` → `14.0.1`). No ejecutado: pruebas realizadas previamente por el usuario.

## Novedades 14.0.0 (verificado en código)

- **BREAKING feat(chequera/emision)**: `POST /api/tesoreria/core/emision/chequera/borradores/{borradorId}/emitir` **exige `alternativaConfirmada: true`**. `EmitirBorradorRequest` y `SolicitudEmision` suman el campo y `EmisionChequeraService` responde `422 ALTERNATIVA_NO_CONFIRMADA` si falta o es falso; los jobs de incompletas y de generación masiva lo envían en `true` porque usan la alternativa ya guardada. Un cliente actual que omita el flag ya no puede emitir. Además, tras crear/actualizar la serie se verifica que `chequera_serie.alternativa_id` coincida con la del borrador y, si no, se aborta con `SIN_ALTERNATIVA`.
- **fix(chequera/emision)**: la beca distingue `null` de `0`. `null` hereda la beca de la serie; `0` explícito **limpia la beca completa** (porcentaje, resolución, fecha y usuario), tanto al reconstruir el borrador como al actualizarlo. Revierte el criterio de 13.7.0, donde el `0` heredaba la beca y una beca quitada dejaba resolución y fecha.
- **fix(chequera/emision)**: el PDF del borrador (`ObtenerBorradorImpresionUseCaseImpl`) imprime sólo las cuotas de la alternativa seleccionada y `BorradorChequera.totalBorrador()` suma sólo esa alternativa (nueva sobrecarga `totalBorrador(Integer)`); con alternativa nula se conserva el total histórico.
- **fix(chequera/estadoChequera)**: `total`, `pagado` y `deuda` por producto se calculan con las cuotas de la **alternativa pedida** en lugar de `chequera_total` (global y sin distinción de alternativas). Una alternativa en `$0` ya no muestra el total de la otra; el caso de uso deja de inyectar `ChequeraTotalService`. Nombres de campos y ruta sin cambios, pero `report-service` verá importes distintos (los correctos).
- **fix(chequera/envio)**: `MailChequeraService.sendChequera` persiste en `chequera_serie` la alternativa recibida cuando difiere de la guardada antes de publicar `send-chequera`, para que el comprobante muestre la misma que se cobra.
- **feat(chequera/envio/auditoria)**: los eventos `IMPRESION` de la auditoría suman `becaPorcentaje`, `becaResolucion` y `becaFecha` (aditivos, tomados de `ChequeraImpresionCabecera`).
- Tests: `BorradorEmisionServiceTest` (18, con `trataElCeroExplicitoComoSinBecaYNoHeredaLaSerie` y `actualizarConCeroLimpiaLaBecaCompleta`), `EmisionChequeraServiceTest` (13, con `persisteLaAlternativaElegidaEnLaSerieAntesDeEmitir` y `rechazaLaEmisionSiElOperadorNoConfirmaLaAlternativa`), `ObtenerBorradorImpresionUseCaseImplTest`, `BorradorChequeraTest`, `JpaAuditoriaEnvioReaderAdapterTest` y `GetEstadoChequeraUseCaseImplTest` (17, con `unaAlternativaEnCeroNoHeredaElTotalDeLaOtraAlternativa`).

> Basado en `git diff HEAD` (staged, 2026-12-10): 22 archivos, +404/−77 antes de esta documentación —16 archivos de `src/main` (emisión, estado de chequera, auditoría de envío y envío manual) y 6 suites de prueba (2 nuevas)— más `pom.xml` en esta preparación. La emisión individual pasa a exigir un flag nuevo (`422` si falta) y el estado de chequera cambia los importes que devuelve ⇒ **major** (`13.13.0` → `14.0.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.13.0 (verificado en código)

- **feat(consultas)**: **consolidado de emisión de chequeras** en `GET /api/tesoreria/core/consultas/chequeras/consolidado/{anho}/{mes}/{plazo}` (sólo ruta larga, `ConsolidadoEmisionController`). Devuelve `ConsolidadoEmisionChequera[]` agrupado y ordenado por facultad, lectivo, tipo de chequera y sede, con `emitidas`, `totalEmitido`, `cobradas` y `totalCobrado`; lo consume `tesoreria-report` para el XLSX y el PDF.
- **Fuente**: vista legacy `vw_cuotasActivas` leída como entidad `@Immutable` con `@IdClass` (`CuotaActiva`, `CuotaActivaPk`) por la derivada `CuotaActivaRepository.findAllByMesAndAnho`. Sin DDL nuevo.
- **Regla**: `emitidas`/`totalEmitido` suman cada cuota activa del período con `importe1`; `cobradas`/`totalCobrado` sólo cuentan cuando hay `fechaPago` y los días de calendario entre `vencimiento1` y `fechaPago` no superan el `plazo` pedido. Un `plazo` nulo equivale a `0` y una cuota impaga nunca cuenta como cobrada.
- **fix(chequera/emision)**: la reconstrucción de un borrador abierto conserva el `chequeraCuotaId` de las cuotas (clave `producto.alternativa.cuota`) y la emisión resuelve la cuota real de la serie cuando el borrador perdió el vínculo. Evita el `500` por `Duplicate entry ... ChC_Fac_ID` al reintentar cuotas ya persistidas.
- **Permisos**: clave `chequeras.consultas.consolidado` en `permisos.yaml` (pantalla y endpoint público de report); el endpoint interno no lleva `@RequierePermiso` porque `report-service` no envía identidad.
- Tests: `ConsolidadoEmisionUseCaseImplTest` (2), `BorradorEmisionServiceTest` (17) y `EmisionChequeraServiceTest` (11).

> Basado en `git diff HEAD` (staged, 2026-12-09): 13 archivos, +617/−1 antes de esta documentación —endpoint, puerto, modelo y caso de uso del consolidado, entidad/vista `CuotaActiva` con su PK y repositorio derivado, clave de permiso y las dos correcciones de emisión con sus pruebas— más `pom.xml` en esta preparación. Ruta y modelo aditivos ⇒ **minor** (`13.12.1` → `13.13.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.12.1 (verificado en código)

- **fix(mercadoPagoContext)**: el **barrido de preferencias pendientes** sólo corta por errores consecutivos ante fallas transitorias. `PREFERENCIA_NO_ENCONTRADA` (Mercado Pago respondió sin preferencia, falla determinista del link) sigue sumando al contador `errores` pero ya no dispara el corte `ERRORES`; sólo `ERROR` (excepción, timeout, persistencia no confirmada) alimenta `erroresConsecutivos` y respeta `max-errores-consecutivos`.
- **fix(mercadoPagoContext)**: `ConsistenciaCuotaContextoPolicy.destinoVigente` exige importe positivo: un destino con importe `0` o negativo responde `SIN_VENCIMIENTO_VIGENTE` y no llama a Mercado Pago ni actualiza el contexto.
- Tests: `PreferenciasPendientesSweepServiceTest` (9, incluye `unaPreferenciaNoEncontradaNoCortaLaCorrida`), `VerificarConsistenciaCuotaUseCaseImplTest` (16, incluye `destinoConImporteCeroNoSePublica`) y `ConsistenciaCuotaContextoPolicyTest` (7, con importe `0` y negativo en el caso de destino vigente).

> Basado en `git diff HEAD` (staged, 2026-12-08): 5 archivos, +45/−11 antes de esta documentación —corte del barrido limitado a `ERROR` transitorio y destino vigente con importe positivo, con sus pruebas— más `pom.xml` en esta preparación. Sin rutas, contratos, configuración, DDL, permisos ni dependencias nuevas; el diagrama del módulo no cambia ⇒ **patch** (`13.12.0` → `13.12.1`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.12.0 (verificado en código)

- **feat(mercadoPagoContext)**: **consistencia entre la cuota y su contexto de Mercado Pago** en `/api/tesoreria/core/mercadoPagoContext`. `POST /consistencia/cuota/{chequeraCuotaId}` con `{dryRun}` opcional compara el par `(vencimiento, importe)` del contexto activo con el que corresponde publicar según `VencimientoMercadoPagoResolver`; si difiere y hay preferencia, la actualiza conservando el mismo `init_point` y, si no la hay, deja el contexto `changed = 1` para el barrido. Nunca crea preferencias y responde `404` si la cuota no existe. `POST /preferencias/pendientes/run` dispara el barrido a demanda y `GET /preferencias/pendientes` cuenta la cola.
- **feat(mercadoPagoContext)**: **barrido diario de preferencias pendientes** (`PreferenciasPendientesSweepService`): consume la cola `changed = 1` con keyset, semáforo por instancia, `throttle`, máximo por corrida, presupuesto de tiempo y corte por errores consecutivos; es idempotente y lo fallido permanece para la próxima corrida. El `PreferenciasPendientesScheduler` corre a las 05:00 (`America/Argentina/Buenos_Aires`), no se registra con `app.testing=true` y está apagado por defecto (`tesoreria.mercadopago.preferencias.enabled=false`).
- **Regla de consistencia**: `ConsistenciaCuotaContextoPolicy` compara la fecha por instante y el importe por `compareTo`, trata un `changed = 1` como inconsistente aunque los valores coincidan y no publica un destino con vencimiento pasado. `EstadoConsistencia` distingue `CONSISTENTE`, `INCONSISTENTE`, `ACTUALIZADO`, `CREADO`, `SIN_CONTEXTO`, `SIN_PREFERENCIA`, `SIN_VENCIMIENTO_VIGENTE`, `CUOTA_NO_APLICA`, `CUOTA_NO_ENCONTRADA`, `PREFERENCIA_NO_ENCONTRADA` y `ERROR`.
- **feat(chequera/politicaArancelaria)**: el endpoint manual `POST /api/tesoreria/core/politicaArancelaria/persona/{personaId}` devuelve, además del resultado de la P.A., las preferencias verificadas: `preferenciasVerificadas`, `preferenciasActualizadas`, `preferenciasConsistentes`, `preferenciasOmitidas`, `preferenciasError` y `preferencias[]`. `PoliticaArancelariaPersonaCompletaService` corre después del commit con un presupuesto de 120 s (`tesoreria.politica-arancelaria.persona.preferencias-timeout-ms`); un fallo de una preferencia no revierte la P.A. y el `dryRun` no llama a Mercado Pago.
- **feat(chequera/politicaArancelaria)**: la P.A. manual y masiva marca con `changed = 1` los contextos activos de las cuotas corregidas y crea un contexto pendiente cuando la cuota no tenía; el barrido diario es la red de reintento. El `dryRun` no marca contextos.
- **Configuración**: `tesoreria.mercadopago.preferencias.*` (`enabled`, `cron`, `zone`, `page-size`, `throttle-ms`, `max-por-corrida`, `timeout-ms`, `max-errores-consecutivos`, con env vars `TESORERIA_PREFERENCIAS_SWEEP_*`) y `tesoreria.politica-arancelaria.persona.preferencias-timeout-ms` (`TESORERIA_POLITICA_ARANCELARIA_PERSONA_PREFERENCIAS_TIMEOUT_MS`).
- Tests: `VerificarConsistenciaCuotaUseCaseImplTest` (15), `ConsistenciaCuotaContextoPolicyTest` (7), `PreferenciasPendientesSweepServiceTest` (8), `PreferenciasPendientesSchedulerTest` (2), `PoliticaArancelariaPersonaCompletaServiceTest` (5) y `PoliticaArancelariaPersonaServiceTest` ampliado (8 en total).

> Basado en `git diff HEAD` (staged, 2026-12-08): 36 archivos, +2168/−6 antes de esta documentación —verificación de consistencia, cola con barrido diario y executor, endpoint manual de P.A. con preferencias, marcado de contextos pendientes, DTO/mappers y seis suites de prueba— más `pom.xml` en esta preparación. Sin dependencias, DDL, permisos, `@Query`, SQL ni `@RequestParam` nuevos; rutas, campos y configuración aditivos ⇒ **minor** (`13.11.0` → `13.12.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.11.0 (verificado en código)

- **feat(chequera/politicaArancelaria)**: **P.A. automática sobre deuda vencida** en `/api/tesoreria/core/politicaArancelaria` (sólo ruta larga). `POST /persona/{personaId}` con `{documentoId, dryRun}` opcional aplica la P.A. a todas las cuotas vencidas de la persona (cualquier lectivo) y devuelve contadores y detalle antes/después; `POST /masiva` con `{lectivoId, facultadId, geograficaId, dryRun}` responde `202` y crea una corrida sobre el padrón de altas (una tarea por persona + documento, `409 CORRIDA_EN_CURSO` si ya hay una activa); `GET /masiva/{jobId}`, `POST /masiva/{jobId}/detalle` (`{estado, afterDetalleId, size}`, paginado por keyset), `POST /masiva/{jobId}/cancelar` y `GET /masiva/pendientes` consultan y controlan la corrida.
- **Cálculo**: sólo toca el tercer importe. Sanea `importe3` desde `importe3Original` con la beca de la serie y el porcentaje de `arancel_porcentaje` (100 % si falta) y toma como referencia la cuota actual del mismo producto, la de cualquier producto de la serie (paridad legacy), el diseño del lectivo corriente o el Arancel al 50 % para Matrícula; deja `importe3 = max(saneado, referencia)` y `vencimiento3 = hoy + 10 días`, marca la cuota `manual = 1` y recalcula `codigoBarras`/`i2Of5`. Se omiten las cuotas pagadas, de baja, compensadas, con pago registrado, con borrador abierto, de lectivo futuro o con fechas/importes base desordenados; cada cuota se relee con lock pesimista y se revalida.
- **Corrida masiva**: worker `@Scheduled` con reclamo bajo `@Lock` pesimista, ejecutor de un hilo, páginas de 200, heartbeat, recuperación a los 30 minutos, purga a los 90 días y disparador diario a las 02:30 (`America/Argentina/Buenos_Aires`). El disparador no se registra con `app.testing=true` y queda apagado por defecto (`tesoreria.politica-arancelaria.masiva.enabled=false`); no duplica una corrida activa ni una real del mismo día.
- **Performance y auditoría**: proyecciones livianas para cuota, serie, pago y padrón (sin EAGER ni N+1) con derivadas nuevas, sin `@Query`; las tres entidades `PoliticaArancelaria*` se excluyen de la auditoría como datos operativos del job y cada tarea resume sus cambios de `chequera_cuota` con un `AuditBulkScope` (`politica-arancelaria`).
- **Permisos y DDL**: claves `chequeras.politica.consultar` y `chequeras.politica.ejecutar` en `permisos.yaml`, aplicadas con `@RequierePermiso` (gating opt-in, `APP_PERMISSIONS_ENFORCE` off por defecto). `docs/sql/V451__politica_arancelaria_masiva.sql` crea `politica_arancelaria_job`, `politica_arancelaria_job_tarea` y `politica_arancelaria_detalle` y siembra las claves y su asignación a `ADMIN_TESORERIA`, `OPERADOR_CHEQUERAS` y `OPERADOR_SEDE` (DDL externo, idempotente, con rollback documentado).
- **Configuración**: `tesoreria.politica-arancelaria.masiva.*` (`enabled`, `cron`, `zone`, `dry-run`, `plazo-dias`, `page-size`, `throttle-ms`, `stale-minutes`, `retention-days`, `delay-ms`, `recovery-delay-ms`), cada una con su env var `TESORERIA_POLITICA_ARANCELARIA_MASIVA_*`.
- Tests: `PoliticaArancelariaCalculoServiceTest` (7), `PoliticaArancelariaPersonaServiceTest` (5) y `PoliticaArancelariaElegibilidadTest` (7).

> Basado en `git diff HEAD` (staged, 2026-12-07): 71 archivos, +3924/−1 antes de esta documentación —P.A. automática con job, worker, scheduler y detalle antes/después, cálculo con beca/arancel y referencia, proyecciones en `chequeraCuota`/`chequeraSerie`/`chequeraPago`/`vw_chequera_alta`, dos permisos, tres entidades excluidas de auditoría, `docs/sql/V451`, el diagrama del módulo y tres suites de prueba— más `pom.xml` en esta preparación. Sin dependencias, `@Query`, SQL manual ni `@RequestParam` nuevos; rutas, tablas, permisos y configuración aditivos, activados explícitamente ⇒ **minor** (`13.10.0` → `13.11.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.10.0 (verificado en código)

- **feat(chequera/chequeraCuota)**: **recálculo de códigos de barras**. `POST /api/tesoreria/core/chequeraCuota/{chequeraCuotaId}/recalcular-barras` (alias corto `/chequeraCuota/...`) recalcula `codigoBarras` e `i2Of5` sin mover fechas ni importes; exige importe y los tres vencimientos y responde `422` con el motivo si están desordenados. `POST /recalcular-barras/lote` con `{chequeraCuotaIds}` procesa hasta 2000 cuotas, continúa ante fallas y devuelve `{procesadas, recalculadas, omitidas[]}`. `PUT /{chequeraCuotaId}` actualiza la cuota completa validando el orden de vencimientos e importes y recalcula el código (`400`/`404` con `{status, message}` vía `ChequeraCuotaExceptionHandler`).
- **feat(chequera/chequeraCuota)**: la consulta de inconsistencias por período evalúa las reglas legacy sobre una proyección liviana y sólo carga las cuotas afectadas (sin el N+1 de las asociaciones EAGER); el contrato de `GET .../inconsistencias/{desde}/{hasta}` no cambia.
- **feat(chequera/chequeraPago)**: `POST /api/tesoreria/core/chequeraPago/pendientesFactura/rango` (alias corto) recibe `{fechaDesde, fechaHasta}` y devuelve en una sola llamada los pagos sin factura del rango, reemplazando el recorrido día por día del facturador; consulta las facturas en bloques de 1000 y rechaza un rango invertido.
- **feat(cobranza/generacionArchivo)**: `GET /api/tesoreria/core/cobranza/generacion/inconsistencias/{desde}/{hasta}` devuelve las inconsistencias de un período sin previsualizar un canal, con `severidad`, `causa` y la `referencia` identificatoria (facultad, tipo, chequera, sede, lectivo, persona, producto, cuota, vencimiento e importe) y la regla de 49× el importe original. El bloqueo por código de barras responde `422` con `{status, message, total, truncado, inconsistencias[]}` (hasta 500) en lugar de un texto plano.
- **feat(chequera/emision)**: **Aplicar P.A.** replica la regla del legacy sobre el borrador (`PoliticaArancelariaBorradorService`): sanea desde el diseño con beca y arancel, toma una cuota de referencia del mismo período, aplica la regla Matrícula/Arancel al 50 % del `importe1Original` y deja `importe3 = max(saneado, referencia)`. Las cuotas pagadas, de baja o compensadas se rechazan con `CUOTA_NO_APLICA_POLITICA`; `BorradorResponse.Cuota` suma `politicaAplicable` y `politicaRequiereConfirmacion`.
- **feat(facturacionElectronica)**: `GET /api/tesoreria/core/facturacionElectronica/pago/{chequeraPagoId}/existe` (idempotencia) y `POST .../lote` (hasta 500 comprobantes en una transacción con un único evento de auditoría `SUMMARY/BULK`).
- **perf(audit)**: `skip-request-when-change` (default `true`) evita el `REQUEST` redundante cuando la request ya dejó eventos `CHANGE`; el sender usa `batch-size` 200 cada 500 ms y `FacturacionElectronica` se resume en `summary-entities`.
- **Base de datos**: `docs/sql/V450__uk_facturacion_electronica_chequera_pago.sql` agrega la clave única de `facturacion_electronica.chequera_pago_id` contra la doble emisión; es DDL externo (`ddl-auto: none`) y el script explica cómo verificar duplicados antes de aplicarlo.
- Tests: `RecalcularBarrasUseCaseImplTest` (2), `RecalcularBarrasLoteUseCaseImplTest` (2), `PoliticaArancelariaBorradorServiceTest` (7), `BorradorCuotaTest` (6), `FacturacionElectronicaServiceTest` (3) y ampliaciones en `BorradorEmisionServiceTest`, `EmisionDtoMapperTest`, `FindPagosPendientesFacturaUseCaseImplTest`, `GeneracionArchivoServiceTest`, `GeneracionArchivoControllerTest` y `AuditRequestFilterConsultaTest`.

> Basado en `git diff HEAD` (staged, 2026-12-06): 62 archivos, +2315/−93 antes de esta documentación —recálculo de barras y proyección de inconsistencias en `chequeraCuota`, pendientes de factura por rango en `chequeraPago`, política arancelaria completa en `emision`, inconsistencias enriquecidas en `cobranza/generacionArchivo`, idempotencia y alta masiva en `facturacionElectronica`, ajustes de auditoría, `V450`, dos diagramas y once suites de prueba— más `pom.xml` en esta preparación. Sin dependencias, permisos, `@Query`, SQL ni `@RequestParam` nuevos; rutas y campos aditivos ⇒ **minor** (`13.9.0` → `13.10.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.9.0 (verificado en código)

- **feat(contratos/cursoCargoContratado)**: **catálogo de cursos y tipos de cargo** para la asignación de contratados en `/api/tesoreria/core/contratado/catalogo` (sólo ruta larga): `GET /cargotipo` (`cargoTipoId`, `nombre`, `aCargo`), `GET /curso/{facultadId}/{geograficaId}` (`cursoId`, `nombre`, `facultadId`, `geograficaId`, `anual`, `semestre1`, `semestre2`) y `POST /curso/{facultadId}/{geograficaId}/buscar` con un array JSON opcional de palabras. El core resuelve el catálogo contra `haberes-core-service` a través del puerto `CatalogoHaberesPort` y el adaptador `FeignCatalogoHaberesAdapter`; `CargoTipoClient` suma `findAll()` y `CursoClient` las dos lecturas nuevas.
- La búsqueda recorta espacios y descarta términos vacíos; sin términos devuelve el catálogo completo de la sede. Un `FeignException` de Haberes (incluidos sus `401`/`403`) se traduce a `503 {"detail": "..."}` con `CatalogoNoDisponibleException`, para que el navegador no lo confunda con una sesión vencida.
- Tests: `ContratadoCatalogoServiceTest` (4), `FeignCatalogoHaberesAdapterTest` (4) y `ContratadoCatalogoControllerTest` (4, `@WebMvcTest` + `MockMvcTester`).

> Basado en `git diff HEAD` (staged, 2026-12-03): 13 archivos, +528/−0 antes de esta documentación —clientes de Haberes, puerto, servicio, adaptador, controller, excepción, dos DTOs, mapper y tres suites de prueba— más `pom.xml` en esta preparación. Sin dependencias, DDL, permisos, `@Query`, SQL ni `@RequestParam` nuevos; tres rutas de lectura nuevas ⇒ **minor** (`13.8.0` → `13.9.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.8.0 (verificado en código)

- **feat(pagos/valores)**: `PagosValoresController` (facade legacy, migración de `frmProvValor`) agrega `POST /pagos/ordenPago/{proveedorMovimientoId}/valores/preview` y `POST .../valores` con el alias largo `/api/tesoreria/core/pagos/ordenPago` y permiso `pagos.valores.editar`: el preview devuelve las líneas Debe/Haber y el cuadre sin persistir y el alta delega el asiento en `CompraService.addValores`. Valida el comprobante como OP, la cuenta del proveedor, la cuenta del valor/bancaria y del banco, el importe distinto de cero, el total contra el importe de la OP (tolerancia `0.005`) y los valores repetidos o ya emitidos; responde `422 {error: "VALIDACION", errores[]}` y `404` si la OP no existe.
- **feat(pagos/facturaCompra)**: `GET /api/tesoreria/core/pagos/factura/comprobante/{proveedorId}/{comprobanteId}/{prefijo}/{numeroComprobante}` (ruta corta `/pagos/factura`, permiso `pagos.factura.consultar`) resuelve la factura por su clave de unicidad con `ProveedorMovimientoService.findByComprobante` y comparte el detalle de `consultar(Long)`; sin coincidencia responde `FACTURA_INEXISTENTE`.
- **feat(pagos/valorMovimiento)**: `ValorMovimientoService.existsByBanco(valorId, numero, bancariaIdOrigen)` sobre el nuevo derivado `existsByValorIdAndNumeroAndBancariaIdOrigen` del puerto, repositorio y adaptador.
- **feat(pagos/ordenPago)**: `OrdenPagoPreparador` y `OrdenPagoDirectaPreparador` rechazan con `ERROR: Valor YA Emitido (n)` los valores repetidos en el request y los ya existentes con la misma tripleta valor/número/banco, antes de persistir.
- **feat(pagos/ordenPago)**: el `nombreTitular` del valor se completa cuando llega vacío: en la OP de proveedor desde `ordenCheque` (o `razonSocial`); en la OP directa desde el `nombreBeneficiario` de la solicitud. Un titular informado sigue teniendo prioridad.
- Tests: `PagosValoresControllerTest` (alta con titular del proveedor y `422` sin persistir), `FacturaCompraServiceTest` (consulta por comprobante e inexistente) y `BorradorFactoryTest` (`chequeraCuotaId` de la cuota persistida).

> Basado en `git diff HEAD` (staged, 2026-12-03): 15 archivos, +574/−3 antes de esta documentación —`PagosValoresController`, consulta de `facturaCompra` por comprobante, derivado `existsByValorIdAndNumeroAndBancariaIdOrigen` con `ValorMovimientoService.existsByBanco`, validación de valores ya emitidos en `OrdenPagoPreparador`/`OrdenPagoDirectaPreparador`, titular por defecto en los dos `CreateOrdenPago*UseCaseImpl` y tres suites de prueba—. Sin dependencias, DDL, permisos, `@Query` ni `@RequestParam` nuevos; hay tres rutas nuevas y capacidad nueva ⇒ **minor** (`13.7.0` → `13.8.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.7.0 (verificado en código)

- **feat(chequera/emision)**: `ContextoEmisionResponse.Serie` suma tres campos aditivos de la beca de la serie —`becaPorcentaje`, `becaResolucion` y `becaFecha`— que `SerieEmision` y `EmisionDtoMapper` propagan desde `chequera_serie`; se exponen en `null` cuando la serie no tiene beca.
- **feat(chequera/emision)**: la fuente `PLANTILLA` refresca los importes originales de las cuotas existentes desde el diseño vigente y marca `modificado = 1` (las protegidas y las manuales no se tocan); las demás fuentes conservan la base original y sólo completan los ceros. Las cuotas faltantes de la plantilla pasan por `nuevaDesdePlantilla` y aplican la beca con `ReglasEmision.aplicarBecaYArancel`.
- **feat(chequera/chequeraCuota)**: `ChequeraCuota.aplicarBecaYPorcentajeArancel` compone beca y arancel (`importeN = original * (1 - beca) * porcentaje / 100`, `HALF_UP` a 2 decimales); el producto 2 (matrícula) nunca lleva beca y una beca negativa equivale a cero.
- **fix(chequera/politicaArancelaria)**: el saneamiento de arancel recibe la beca de la serie y la aplica junto con el porcentaje parcial; antes una cuota con beca parecía "importe completo" y quedaba a precio de lista.
- **fix(chequera/emision)**: el `becaPorcentaje = 0` del request se interpreta como "no informado" cuando la serie ya tiene beca (el cliente web viejo mandaba `0` y la resolución se heredaba); un valor explícito distinto de cero sigue teniendo prioridad.
- **fix(chequera/chequeraPago)**: las consultas por día usan tope exclusivo en la medianoche siguiente (`GreaterThanEqual`/`LessThan`) en lugar de `23:59:59.999999999` con `Between`, para no incluir los pagos de las 00:00 del día siguiente al redondear a `DATETIME(0)`.
- **fix(contable/asientoIngreso)**: un duplicado en `chequera_pago_asiento` (`CPA_Fac_ID`) ya no se reintenta; `ClavesDuplicadas` lo distingue y la API responde `409 REGENERACION_FALLIDA` (también en el job), mientras los demás errores de integridad y los bloqueos pesimistas se siguen reintentando una vez.
- Tests: cuatro casos de beca en `ChequeraCuotaTest`, saneamiento con beca en `SanitizeChequeraCuotaArancelUseCaseImplTest`/`RecalculateCuotaByUniqueIndexUseCaseImplTest`, herencia y plantilla en `BorradorEmisionServiceTest`, refresco/protección en `BorradorFactoryTest`, campos de contexto en `EmisionDtoMapperTest`, tope exclusivo en las dos suites de `chequeraPago` y duplicados en `AsientoIngresoServiceTest`/`AsientoIngresoExceptionAdviceTest`.

> Basado en `git diff HEAD` (staged, 2026-12-03): 30 archivos, +849/−71 antes de esta documentación —método de beca en `ChequeraCuota`, saneamiento/recálculo con `becaPorcentaje`, herencia y plantilla con beca en `BorradorEmisionService`, refresco en `BorradorFactory`/`DatosConstruccion`, campos aditivos en `SerieEmision`/`ContextoEmisionResponse`/`EmisionDtoMapper`, tope exclusivo en las consultas de `chequeraPago` y `ClavesDuplicadas` en `asientoIngreso`—. Sin dependencias, DDL, permisos, `@Query` ni `@RequestParam` nuevos; no hay rutas nuevas y los campos de contexto son aditivos ⇒ **minor** (`13.6.2` → `13.7.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.6.2 (verificado en código)

- **fix(contable/asiento)**: `ReservarOrdenContableUseCaseImpl` contrasta **en cada reserva** la secuencia `contable_asiento_secuencia` con el máximo real de la fecha (`asiento`, `movcon`, `ingreso_asiento`, `valores` y los cierres del ejercicio) y reserva `max(último, máximo) + 1`, en lugar de sembrar el máximo sólo al crear la fila. El legacy VB6 y los slices de compras escriben el orden sin registrar el número en la secuencia, así que el valor guardado podía quedar atrás y entregar un número ya usado; ahora la reserva salta al máximo real, registra un `warn` con el atraso y nunca retrocede por debajo de lo reservado, para no pisar una reserva simultánea que todavía no escribió sus líneas.
- **fix(contable/asientoIngreso)**: la regeneración decide antes de abrir la transacción si hay algo que generar leyendo `ingreso_items` (sólo lectura) junto con los pagos; sin ambos no reserva orden ni crea el mapa (el legacy gastaba un número) y omite las lecturas de catálogo. Si existía un mapa, borra su asiento propio y el mapa cuando el orden no tiene líneas ajenas (`comprobanteId = 3`), o sólo el mapa si el orden lo ocupa otro comprobante, y siempre limpia las líneas huérfanas de `chequera_pago_asiento` del día/tipo.
- **fix(contable/asientoIngreso)**: el orden reservado se valida con `ordenDisponible` y se re-reserva hasta 3 veces si el legacy calculó el mismo número entre la reserva y la escritura, antes de fallar con `REGENERACION_FALLIDA`; un mapa con `ordenContable` nulo también se re-reserva, y los `ingreso_items` se leen una sola vez antes de la transacción.
- Tests: dos casos nuevos en `ReservarOrdenContableUseCaseImplTest` (atraso de la secuencia y no retroceso) y tres en `RegenerarAsientoIngresoUseCaseImplTest` (sin movimientos sin reserva, limpieza del asiento y mapa existentes, y re-reserva con orden ocupado).

> Basado en `git diff HEAD` (staged, 2026-12-02): 4 archivos, +202/−17 antes de esta documentación —`ReservarOrdenContableUseCaseImpl`, `RegenerarAsientoIngresoUseCaseImpl` y sus dos suites de prueba—. Sin dependencias, DDL, permisos, `@Query` ni `@RequestParam` nuevos; no hay rutas, DTOs ni campos nuevos ⇒ **patch** (`13.6.1` → `13.6.2`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.6.1 (verificado en código)

- **fix(chequera/chequeraCuota)**: `calculateCodigoBarras` redondea cada importe con la semántica de `CLng` (al par más cercano) antes de formatear y de restar, en lugar de redondear la diferencia: el 2do y 3er importe del código pasan a ser `CLng(importeN) − CLng(importeN−1)`, con paridad para 2-359-2550 (`09517`) y 2-519-367 (`343762`). `updateBarras` calcula además `i2Of5` junto con `codigoBarras`.
- **fix(chequera/chequeraCuota)**: `UpdateChequeraCuotaUseCaseImpl` recalcula código de barras e `i2Of5` al actualizar la cuota (con importes, `importe1 > 0` y los tres vencimientos) y descarta el código que venga en el request: es un dato derivado.
- **fix(chequera/politicaArancelaria)**: el saneamiento de arancel y el recálculo por índice único recalculan el código de barras después de modificar importes o vencimientos, para no persistir o devolver un código viejo.
- **fix(chequera/envio)**: el reenvío manual refresca los códigos de barras sólo cuando se pide imprimir con código, y el gateway pasa ese flag como `actualizarCodigosBarras` al sender (antes iba fijo en `true`). El `ChequeraController` legacy deja de llamar a `updateBarras` antes de `sendChequera`/`sendCuota`.
- **feat(cobranza/generacionArchivo)**: `FacturacionBarcodeValidator` compara el código de barras persistido (52 dígitos, prefijo GIRE `255`) con facultad, tipo, serie, producto, mes, año, cuota, importes, diferencias y vencimientos; la previsualización de PMC/Click de Pagos informa las inconsistencias y la generación se bloquea con `422` si alguna boleta lo tiene inválido. `GeneracionArchivoExceptionHandler` expone `status` y `message` en el cuerpo del error.
- `CodigoI2of5` pasa de `hexagonal/chequera/emision/domain/service` a `core/util` porque ahora también lo usa `chequeraCuota`.

> Basado en `git diff HEAD` (staged, 2026-12-02): 20 archivos, +630/−28 antes de esta documentación —redondeo `CLng` e `i2Of5`, recálculo del código al actualizar/sanear/recalcular cuotas, refresco condicional en el reenvío y su gateway, retiro del refresco anticipado en el facade legacy, validador de códigos de barras, handler de errores del slice y siete suites de prueba nuevas o ampliadas—. Sin dependencias, DDL, permisos, `@Query` ni `@RequestParam` nuevos; no hay rutas ni campos nuevos ⇒ **patch** (`13.6.0` → `13.6.1`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.6.0 (verificado en código)

- **feat(chequera/envio)**: la **auditoría de envíos** (`POST /api/tesoreria/core/envio/chequera/auditoria`, también `/envio/chequera/auditoria`) devuelve tres campos aditivos en `AuditoriaEnvioResponse`: `facultadNombre`, `lectivoNombre` y `solicitudEstado`. Los nombres se resuelven desde la serie (`serie.getFacultad().getNombre()` / `serie.getLectivo().getNombre()`) y quedan en `null` cuando la asociación no está cargada; `solicitudEstado` expone el nombre del estado del ledger `chequera_envio_solicitud` (`PENDIENTE`, `ENVIANDO`, `ENVIADO`, `FALLIDO`, `OMITIDA`, …) o `null` si la chequera todavía no tiene solicitud, para que la pantalla pueda hacer polling del envío en curso sin deducirlo del estado agregado.
- **feat(chequera/envio)**: el modelo de dominio `AuditoriaEnvio`, el adaptador `JpaAuditoriaEnvioReaderAdapter`, el DTO `AuditoriaEnvioResponse` y el `AuditoriaEnvioDtoMapper` propagan los tres campos; `docs/hexagonal-chequeraEnvio.mmd` actualiza la clase `AuditoriaEnvio`.
- Tests: tres casos nuevos en `JpaAuditoriaEnvioReaderAdapterTest` —nombres de facultad/lectivo/tipo de chequera, `solicitudEstado = ENVIADO` y `null` cuando la chequera no tiene ledger—.

> Basado en `git diff HEAD` (staged, 2026-12-02): 6 archivos, +61/−0 antes de esta documentación —`AuditoriaEnvio`, `JpaAuditoriaEnvioReaderAdapter`, `AuditoriaEnvioResponse`, `AuditoriaEnvioDtoMapper`, `JpaAuditoriaEnvioReaderAdapterTest` y `docs/hexagonal-chequeraEnvio.mmd`—. Sin dependencias, DDL, permisos, `@Query` ni `@RequestParam` nuevos; sólo se agregan campos aditivos a un DTO de respuesta existente ⇒ **minor** (`13.5.0` → `13.6.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.5.0 (verificado en código)

- **feat(chequera/envio)**: **auditoría de envíos por documento** en `POST /api/tesoreria/core/envio/chequera/auditoria` (también `/envio/chequera/auditoria`), con el permiso `chequeras.auditoria.consultar`. Recibe `{personaId, documentoId, lectivoId, geograficaId}` y devuelve una fila por chequera del documento con `enviado`, estado, último envío, destinatarios y la lista de eventos; combina la bitácora nueva, el ledger, las tareas del masivo, las confirmaciones del sender agrupadas por día y las impresiones. La sede la acota `SedeAccessValidator`.
- **feat(chequera/envio)**: **bitácora append-only `chequera_envio_evento`** con cada transición del envío (`SOLICITUD`, `REENVIO`, `ENVIADO`, `FALLIDO`, `OMITIDO`), el operador y el intento; el ledger conserva una solicitud por chequera y la bitácora el historial completo.
- **feat(chequera/envio)**: **reenvío manual** en `POST /envio/chequera/reenvio` y `POST /api/tesoreria/core/envio/chequera/auditoria/reenviar` (permiso `chequeras.envio.ejecutar`): crea o reactiva la solicitud aunque figure `ENVIADO`, refresca los códigos de barras y publica el envío individual; es también el camino del botón de envío de la emisión individual.
- **fix(chequera/envio)**: si el ledger ya tenía la chequera como enviada o el envío está en curso, la tarea del masivo se cierra como `OMITIDA` (`YA_ENVIADA`/`EN_CURSO`) en lugar de quedar `ENCOLADA` esperando un acuse que nunca llega; `ENVIO_EN_CURSO` responde `409`.
- **feat(usuarios/permisos)**: clave nueva `chequeras.auditoria.consultar`, separada de `chequeras.envio.ejecutar` para que consultar no habilite a reenviar. El gating sigue siendo opt-in con `APP_PERMISSIONS_ENFORCE` e identidad transitoria por `X-User-Id`, y los endpoints legacy no cambian.

> Basado en `git diff HEAD` (staged, 2026-12-02): 47 archivos, +2085/−17 antes de esta documentación —slice de auditoría de envíos, bitácora `chequera_envio_evento`, reenvío manual, `EnvioPublicacion` en el gateway, ajuste del masivo, permiso `chequeras.auditoria.consultar`, SQL `V449` y cuatro suites de prueba nuevas más dos ampliadas—. Sin dependencias, `@Query`, `@RequestParam` ni SQL a mano nuevos; todo lo nuevo es aditivo ⇒ **minor** (`13.4.0` → `13.5.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.4.0 (verificado en código)

- **feat(contable/asientoSueldos)**: slice nuevo **asiento de sueldos de haberes** (migración de `frmAsiento.frm` de bonos.vb6) en `/api/tesoreria/core/asientoSueldos` y su ruta corta `/asientoSueldos`: `POST` registra o reemplaza el asiento, `GET /{fecha}/{orden}` lo consulta y `DELETE /{fecha}/{orden}` lo elimina. Escribe líneas con `comprobanteId = 1` y vínculo `Asiento de Sueldos MM/AAAA`, reserva el orden si no se indica número, valida que las cuentas existan y sólo borra las líneas del comprobante: un asiento con otro vínculo se rechaza con `409 ORDEN_AJENO`. `cuadra` es informativo (no bloquea), como el legacy; sin `@RequierePermiso` porque lo consume `haberes-core` por Feign.
- **feat(contratados/ajuste)**: **ajuste masivo de cánones** (legacy `frmContratoAjustar`) en `POST /api/tesoreria/core/contratotool/ajuste/preview` y `POST .../ajuste`, con el permiso `contratados.ajuste.ejecutar`: proyecta `canonMensual = CLng(canonMensualSinAjuste × (1 + pct/100))` (`HALF_EVEN`) sobre los contratos ajustables, responde `ContratoAjusteResponse` con canon actual/sin ajuste/nuevo, totales y cantidad, y sólo escribe el canon del contrato (los períodos generados no se recalculan).
- **feat(contratados/rio)**: `GET /api/tesoreria/core/contratotool/rio/{referencia}` (permiso `contratados.ajuste.exportar`) genera la planilla XLSX **«Generar Río»** de alta de beneficiarios con los contratos vigentes y las 24 columnas del export legacy; resuelve persona, domicilio, provincia, tipo de documento y sede, usa sucursal por sede (`1 → 467`, `2 → 262`) y resuelve el CUIT sólo para el archivo, sin escribir el dato de la persona.
- **feat(contratados/santander)**: **archivo Santander de contratados** (legacy `frmGenSantander`) con `GET .../contratotool/acreditacion/preview/{fecha}/{envio}/{anho}/{mes}`, `POST .../acreditacion/generar/...` (permiso `contratados.santander.generar`) y `DELETE .../acreditacion/{fecha}/{envio}` (permiso `contratados.santander.anular`). Suma las facturas pendientes de las personas con CBU Santander (`072`), rechaza con motivo («Factura excluida», «Sin importe pendiente», «CBU no Santander», «CUIT inválido», «CBU inválido»), aplica la delegación de beneficiario y emite el TXT de 650 caracteres (producto `013`, CRLF, windows-1252); al generar deja todas las facturas pendientes de la persona con `pendiente = 0`, acreditación y envío.
- **feat(contratados/envios)**: `GET /api/tesoreria/core/contratofactura/envios/{desde}/{hasta}` (permiso `contratados.factura.consultar`) devuelve `ContratoEnvioResumen` (acreditación, envío, cantidad y total acreditado) con Criteria y proyección de tupla —equivalente a la vista `vw_contEnvios`, sin SQL escrito a mano—; `GET .../contratofactura/envio/{fecha}/{envio}` lista las facturas de un envío.
- **feat(contratos/contrato)**: `GET /contrato/facultad/{facultadId}/{geograficaId}` lista los contratos de una facultad y sede. **fix**: `JpaContratoRepositoryAdapter.update` hace merge, así un `PUT` parcial ya no blanquea importes, letras, `ajuste` ni `hasta`.
- **feat(hexagonal/comprobante)**: `GET /comprobante/tipoTransaccion/{tipoTransaccionId}` devuelve los comprobantes del tipo de transacción sin orden de pago, con la paridad de `fillComboFacturasTipo(combo, 3, 2)` del legacy para la carga de facturas de contratados.
- **feat(usuarios/permisos)**: diez claves `contratados.*` en `permisos.yaml` y rol semilla `OPERADOR_CONTRATOS` en `roles.yaml`; `docs/sql/V448__contratados_permisos.sql` es el equivalente offline (sólo datos de catálogo). El gating sigue siendo opt-in con `APP_PERMISSIONS_ENFORCE` e identidad transitoria por `X-User-Id`, y los endpoints legacy no cambian.

> Basado en `git diff HEAD` (staged, 2026-12-01): 42 archivos, +2293/−12 antes de esta documentación —slice `contable/asientoSueldos`, ajuste de cánones y planilla Río, archivo Santander de contratados, `CuitTool`/`SantanderContratosLayout`, consultas de envíos y facturas, `GET /contrato/facultad/...`, comprobantes por tipo de transacción, merge en el adapter de contratos, `permisos.yaml`/`roles.yaml`, SQL `V448` y dos diagramas nuevos—. Sin dependencias, `@Query`, `@RequestParam` ni SQL a mano nuevos; todo lo nuevo es aditivo y el merge relaja una pérdida de datos ⇒ **minor** (`13.3.0` → `13.4.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.3.0 (verificado en código)

- **feat(chequera/consultas)**: slice nuevo `consultas` en `/api/tesoreria/core/consultas` con reportes JSON y XLSX: morosidad mensual (`/morosidad/mensual/{facultadId}/{lectivoId}/{anho}/{mes}/{plazo}`) y global (`/morosidad/global/{facultadId}/{lectivoId}/{plazo}`), chequeras de grado por carrera (`/chequeras/carrera/{lectivoId}/{geograficaId}`), bajas por carrera (`/chequeras/bajas-carrera/{lectivoId}/{geograficaId}`), por curso (`/chequeras/curso/{lectivoId}`) y deudores por período (`/deudores/periodo/{anho}/{mes}/{geograficaId}/{detalle}`), cada uno con su variante `/xlsx`. Todos devuelven el modelo genérico `ConsultaReporte` (título, columnas y filas) y los que llevan sede la validan con `SedeAccessValidator`. Permisos nuevos `chequeras.consultas.*`.
- **feat(personas/persona)**: `GET /api/tesoreria/core/persona/pendientes/grado/{facultadId}/{lectivoId}/{geograficaId}/{curso}` y `.../pendientes/preuniversitario/{facultadId}/{lectivoId}/{geograficaId}` listan los alumnos sin chequera (descartan legajos de intercambio) con plan, carrera, curso y observaciones; `GET /api/tesoreria/core/persona/deudores/detalle/{facultadId}/{lectivoId}/{geograficaId}/{cuotas}/tipo/{tipoChequeraId}` devuelve los deudores con cantidad de cuotas e importe, con una sola consulta de cuotas vencidas por facultad, lectivo y sede.
- **feat(chequera/chequeraPago)**: `GET /chequeraPago/planilla/facultad/{facultadId}/tipoChequera/{tipoChequeraId}/lectivo/{lectivoId}/geografica/{geograficaId}` devuelve una fila plana por pago (`ChequeraPagoPlanilla`) con nombres de facultad, tipo, lectivo y sede, persona, correos, importe y tipo de pago; `geograficaId` nulo o `<= 0` abarca todas las sedes.
- **feat(chequera/estadoChequera)**: `POST /chequera/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/recalcularPagado` (permiso `chequeras.modificar`) vuelve a marcar el `pagado` de cada cuota con pagos registrados y recalcula los totales, con paridad con «Recalcular Pagado» del legacy; responde la cantidad de cuotas recalculadas y no crea ni borra pagos.
- **feat(chequera/envio)**: **bandeja de control de envíos** en `POST /api/tesoreria/core/envio/chequera/bandeja/resumen` (contadores por facultad y sede: enviadas, pendientes, sin correo, fallidas, omitidas y job activo) y `POST .../items` (detalle paginado con estado, motivo, fecha, origen e intentos), con `chequeras.envio.consultar`; combina `vw_chequera_alta` con `chequera_envio_solicitud` y la sede la resuelve `SedeAccessValidator.resolverGeografica` (un operador de sede sólo ve la suya). Sin DDL nuevo.
- **feat(usuarios/permisos)**: diez claves `chequeras.*` nuevas en `permisos.yaml` y `contable.mayor.consultar`, que `OPERADOR_SEDE` recibe en `roles.yaml`; `docs/sql/V444`–`V447` son el equivalente offline (sólo datos de catálogo). Los endpoints nuevos siguen siendo opt-in con `APP_PERMISSIONS_ENFORCE` e identidad transitoria por `X-User-Id`, y los legacy no cambian.

> Basado en `git diff HEAD` (staged, 2026-12-01): 92 archivos, +4178/−1 antes de esta documentación —slice nuevo `consultas`, reportes de pendientes y deudores en `personas/persona`, planilla de pagos, `recalcularPagado`, bandeja de envíos, `resolverGeografica`, proyecciones de reporte en `chequeraCuota`/`chequeraSerie`/`baja`/`ChequeraCuotaDeudaRepository`, `permisos.yaml`/`roles.yaml`, SQL `V444`–`V447`, un diagrama nuevo y siete actualizados—. Sin dependencias, `@Query`, `@RequestParam` ni SQL a mano nuevos; todo lo nuevo es aditivo ⇒ **minor** (`13.2.0` → `13.3.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.2.0 (verificado en código)

- **feat(chequera/reemplazo)**: **reemplazo de chequeras** en el slice nuevo `chequera/reemplazo`. `POST /api/tesoreria/core/chequera/reemplazo` (permiso `chequeras.reemplazo.ejecutar`, `204`) copia la chequera completa —serie, totales, alternativas, cuotas y pagos— a las tablas `*_reemplazo`, marca `chequera_serie_control.reemplazada = 1` con la chequera destino y borra las filas reales sin marcarla eliminada; `POST .../deshacer/{chequeraReemplazoId}` (permiso `chequeras.reemplazo.deshacer`) restaura la chequera desde las tablas de reemplazo; `GET .../reemplazadas/{personaId}/{documentoId}/{lectivoId}` (permiso `chequeras.reemplazo.consultar`) lista los reemplazos de la persona. Exige chequeras distintas, de la misma persona y del mismo lectivo (`400`), rechaza un origen ya reemplazado (`409`) y responde `404` si falta la chequera o el reemplazo.
- **feat(chequera/eliminacion)**: eliminación y desasignación en el slice nuevo `chequera/eliminacion`. `DELETE /api/tesoreria/core/chequera/eliminar/{facultadId}/{tipoChequeraId}/{chequeraSerieId}` (permiso `chequeras.eliminar`) elimina sólo si no hay pagos (`409` si los hay) y conserva el control legacy; `POST .../desasignar/{facultadId}/{tipoChequeraId}/{chequeraSerieId}` (permiso `chequeras.modificar`) deja persona y documento en `0`, incluso con pagos.
- **feat(configuration/security)**: `SedeAccessValidator` valida la sede en los endpoints **nuevos**. Con `X-User-Id` resuelve al usuario: administrador o `geograficaId` `0`/`1` opera sobre cualquier sede; el resto sólo sobre su sede (`403` si no coincide). Los endpoints legacy no cambian.
- **feat(chequera/chequeraPago)**: `ExistsPagosByChequeraUseCase` y `ChequeraPagoService.tienePagos` sobre el derivado `existsByFacultadIdAndTipoChequeraIdAndChequeraSerieId`, condición que bloquea la eliminación.
- **feat(usuarios/roles)**: rol semilla `OPERADOR_SEDE` en `roles.yaml` y permisos nuevos `chequeras.estado.consultar`, `chequeras.porPersona.consultar`, `chequeras.estadoSinPersona.consultar` y `chequeras.reemplazo.consultar`/`.ejecutar`/`.deshacer` en `permisos.yaml`, con scripts offline `docs/sql/V440`–`V443` (sólo datos de catálogo; sin DDL de esquema).
- **fix(chequera/emision)**: la emisión ya no falla con `SIN_CURSO`; resuelve el curso del borrador, de la serie existente o de la inscripción y guarda `0` como el legacy cuando no hay dato.

> Basado en `git diff HEAD` (staged, 2026-11-30): 48 archivos, +2246/−31 antes de esta documentación —slices nuevos `chequera/reemplazo` y `chequera/eliminacion`, `SedeAccessValidator`, `existsByChequera` en `chequera/chequeraPago`, extracción `deleteRowsByChequera` en el facade legacy, curso `0` en `chequera/emision`, `permisos.yaml`/`roles.yaml`, SQL `V440`–`V443`, dos diagramas nuevos y la secuencia de reemplazo actualizada—. Sin dependencias, `@Query` ni `@RequestParam` nuevos; todo lo nuevo es aditivo y la emisión relaja una validación previa ⇒ **minor** (`13.1.0` → `13.2.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 13.1.0 (verificado en código)

- **feat(chequera/proceso)**: **proceso encadenado «emitir borradores y enviar»** por lote, en el slice nuevo `chequera/proceso`. `POST /api/tesoreria/core/proceso/chequera/procesos` (`202`, también `/proceso/chequera/procesos`) crea **un proceso por cada par facultad + sede** recibido y lo avanza asíncronamente: EMISIÓN → EXTENDER_DÉBITOS → MAILING. Se suman `GET .../procesos/pendientes`, `GET .../procesos/lectivo/{lectivoId}` (últimos 50), `GET .../procesos/{procesoId}` (con el estado de los tres jobs hijos), `POST .../procesos/{procesoId}/cancelar` y `POST .../procesos/{procesoId}/reanudar`. Estados `PENDIENTE`/`EMITIENDO`/`EXTENDIENDO`/`ENVIANDO`/`COMPLETADO`/`CANCELADO`/`ERROR` y errores `{codigo, mensaje}`: `422 PROCESO_FILTRO_INCOMPLETO`, `422 PROCESO_CLASE_NO_ENVIABLE` (sólo clases 2 y 5, las que publica el padrón de envío), `409 PROCESO_ALCANCE_EN_CURSO`, `409 PROCESO_NO_CANCELABLE`, `409 PROCESO_NO_REANUDABLE` y `404 PROCESO_INEXISTENTE`. El worker `@Scheduled` no ejecuta el trabajo: crea los jobs hijos de generación y envío (`iniciarEmisionDirectaInterna`, `iniciarInterno`) y hace polling liviano con `resumen`, limitando los mailings simultáneos. Tablas `chequera_proceso` y `chequera_alcance_lock` de `docs/sql/V439__chequera_proceso.sql`; permisos nuevos `chequeras.proceso.consultar` y `chequeras.proceso.ejecutar`; diagrama [`hexagonal-chequeraProceso.mmd`](docs/hexagonal-chequeraProceso.mmd).
- **feat(chequera/alcance)**: **bloqueo por alcance** (lectivo + facultad + sede) con `UNIQUE` en `chequera_alcance_lock` y tipo `GENERACION`/`ENVIO`/`PROCESO`. Dos alcances distintos corren en paralelo; el mismo queda serializado entre los tres flujos. Los jobs liberan el bloqueo al completar, cancelar o fallar sólo si son sus dueños, y el proceso combinado lo conserva durante sus tres fases.
- **changed(chequera)**: la exclusividad de los trabajos masivos pasa de «un job activo en todo el sistema» a **un trabajo por alcance**: generación, incompletas y envío responden `409` con `GENERACION_ALCANCE_EN_CURSO` o `ENVIO_ALCANCE_EN_CURSO` sólo si ese lectivo + facultad + sede está ocupado (antes se rechazaba por cualquier job activo). Los workers pasan a dos slots con ejecutores de 2 hilos y cola 8, y la emisión directa suma `FiltroGeneracion.soloClasesEnviables` para limitarse a las clases 2 y 5. `docs/sql/V439__chequera_proceso.sql` es DDL externo obligatorio antes de usar el proceso.

> Basado en `git diff HEAD` (staged, 2026-11-29): 60 archivos, +2204/−85 antes de esta documentación —slices nuevos `chequera/proceso` y `chequera/alcance`, ajustes de bloqueo y concurrencia en `chequera/emision` y `chequera/envio`, `permisos.yaml`, DDL `V439`, el diagrama `hexagonal-chequeraProceso` y sus pruebas—. Sin dependencias, `@Query` ni `@RequestParam` nuevos; rutas y DTOs existentes intactos y la exclusividad por alcance sólo relaja una restricción previa ⇒ **minor** (`13.0.0` → `13.1.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario. El diagrama nuevo se validó con `mmdc`.

## Novedades 13.0.0 (verificado en código)

- **feat(chequera/emision)**: **generación masiva de borradores** sobre el padrón de altas de una facultad y sede y **emisión previa al envío**, en dos etapas asíncronas. `POST /api/tesoreria/core/emision/chequera/generacion/preview` muestra el padrón; `POST .../borradores` (`202`) crea o reutiliza un borrador por serie sin escribir en `chequera_*`; `POST .../job/{jobId}/emision` (`202`) emite esos borradores y `POST .../emision` (`202`) emite directamente los borradores abiertos del filtro para la pantalla de envío; se suman `GET .../job/{jobId}`, `POST .../job/{jobId}/cancelar` y `GET .../job/pendientes`. El job persiste en `chequera_generacion_job`/`_tarea` (`docs/sql/V437__chequera_generacion_job.sql`) con heartbeat, reencolado, retención y worker de un hilo. Permisos nuevos: `chequeras.generacion.borradores` y `chequeras.generacion.emision`; forzar deuda exige `chequeras.emision.forzar` y motivo. Omite series de baja, pagadas o sin diseño de cuotas.
- **feat(chequera/emision)**: pantalla «Borradores abiertos» con `POST .../borradores/listado` (paginado liviano sin cuotas, permiso `chequeras.emision.individual`) y `GET .../borradores/count/facultad/{facultadId}/lectivo/{lectivoId}/geografica/{geograficaId}` (permiso `chequeras.envio.consultar`). `BorradorResponse` suma `usuarioId`.
- **feat(mercadopago)**: `POST /api/tesoreria/core/mercadopago/preference/{chequeraCuotaId}` crea (o devuelve) el contexto y pide la preferencia a Mercado Pago sólo si falta o cambió. `CuotaLockRegistry` serializa el trabajo por cuota. `TESORERIA_MERCADOPAGO_PREFERENCE_ON_DEUDA` (`true` por defecto) mantiene que el GET de deuda cree la preferencia; con `false`, la deuda es sólo lectura y el cliente pide la preferencia por el `POST`.
- **breaking(chequera/envio)**: **se retira la retención por deuda**. El `MAILING` envía siempre la chequera si la serie no fue enviada y tiene correo válido; desaparecen `RetencionPolicy`, `DeudaEnvio`, `MarcarRetenidaUseCase` y los métodos `deuda`/`marcarRetenida`/`notificarDeuda` del gateway. El padrón y el job dejan de exponer `retenida` y `umbralCuotasDeuda`. `docs/sql/V438__limpiar_retenidas.sql` limpia una vez `chequera_serie.retenida = 1`; la columna se conserva porque la lee `report-service`.
- **fix(chequera/chequeraCuota)**: las lecturas ya no escriben `chequeraId`; un job de backfill corrige las cuotas nulas en páginas. **fix(chequera)**: un reprint con el mismo contenido actualiza la fecha del último snapshot en lugar de duplicar cabecera y detalles, y se conservan como máximo `TESORERIA_CHEQUERA_IMPRESION_MAX_HISTORY` (10) snapshots por chequera. **fix(audit)**: `BigDecimal` y `OffsetDateTime` se comparan por valor/instante, se excluyen los snapshots de impresión y el lote baja a 50 filas.

> Basado en `git diff HEAD` (staged, 2026-11-28): 111 archivos, +4267/−570 antes de esta documentación —generación masiva en `chequera/emision` (DDL `V437`, job, worker, endpoints y permisos), retiro de la retención por deuda en `chequera/envio` (DDL `V438`), backfill de `chequera/chequeraCuota`, snapshots de impresión, preferencia explícita de Mercado Pago, ajustes de auditoría, `bootstrap.yml`, `permisos.yaml` y los diagramas de emisión y envío—. DDL externo obligatorio antes del despliegue; sin dependencias, `@Query` ni `@RequestParam` nuevos. El retiro de campos de DTOs públicos y del comportamiento de retención hace el cambio incompatible con los consumidores actuales ⇒ **major** (`12.14.0` → `13.0.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 12.14.0 (verificado en código)

- **feat(chequera/envio)**: ledger idempotente del envío de chequeras en la tabla nueva `chequera_envio_solicitud` (`docs/sql/V436__chequera_envio_solicitud.sql`). Hay una sola solicitud por chequera (`UNIQUE chequera_id`, `dedupe_key = CHEQUERA:{chequeraId}`) con estado `PENDIENTE`, `ENVIANDO`, `ENVIADO`, `FALLIDO`, `OMITIDA`, `SIN_CORREOS`, `SIN_CUOTAS` o `RETENIDA`, `intentos`, `lock_hasta`, `enviado_at` y `ultimo_error`: una reentrega de Kafka, un doble clic o un job repetido no vuelven a mandar el correo. El reclamo es atómico con lock pesimista y se limita por `tesoreria.chequeras-envio.solicitud.max-intentos` (3) y `...lock-seconds` (120), ambos con default en código.
- **Endpoints internos del ledger**: `POST /api/tesoreria/core/envio/chequera/solicitud` (alta idempotente), `POST .../{solicitudId}/claim`, `POST .../{solicitudId}/sent`, `POST .../{solicitudId}/failed`, `POST .../{solicitudId}/omitida` y `GET .../{solicitudId}`, con las rutas cortas equivalentes. Sin `@RequierePermiso`: los consume `tesoreria-sender` por red interna. `marcarEnviado` cierra en una transacción el estado, `chequera_serie.enviado`, el `ChequeraMessageCheck` y el acuse de la tarea del job.
- **Evento `send-chequera`**: `SendChequeraEvent` suma `solicitudId`, `chequeraId` y `jobId` (aditivo; un evento sin `solicitudId` sigue siendo válido y el sender crea o recupera la solicitud). `MailChequeraService.sendChequera` crea la solicitud antes de publicar y no publica si la chequera ya se envió (`Chequera ya enviada`) o hay un envío en curso (`Envío de chequera en curso`).
- **fix(chequera/envio)**: las filas con `enviado = 1` del padrón se cortan como `OMITIDA/YA_ENVIADA`, y el acuse ya no degrada una tarea `ENVIADA` (ni `registrarTarea` la pisa con `ENCOLADA` ni un acuse tardío de error la cambia); los contadores del job se recalculan en cada acuse.

> Basado en `git diff HEAD` (staged, 2026-11-26): 32 archivos, +1316/−13 antes de esta documentación —DDL `V436`, los archivos nuevos del ledger en el slice `chequera/envio` (modelo, puertos, servicio, entidad, mapper, repositorio, adaptador, controller y DTOs), `SendChequeraEvent`, `MailChequeraService`, `EnvioChequerasService`, `EnvioJobService` y 4 suites de prueba—. DDL externo obligatorio antes del despliegue; sin dependencias, `@Query` ni `@RequestParam` nuevos ⇒ **minor** (`12.13.0` → `12.14.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 12.13.0 (verificado en código)

- **feat(client/haberes)**: las llamadas Feign a `haberes-core-service` pueden autenticarse con un token de servicio. `HaberesServiceTokenFeignConfig` lee `HABERES_SERVICE_TOKEN` y agrega `Authorization: Bearer <token>` a `CargoTipoClient` y `CursoClient`; si la variable no está definida o está en blanco no envía la cabecera, y tampoco pisa un `Authorization` ya presente. La clase no lleva `@Configuration`, así que la configuración se aplica sólo a los clientes que la declaran y no se propaga al resto de los clientes Feign de Tesorería.
- Sin endpoints, DTOs, permisos, DDL ni dependencias nuevas. Los datos de `CursoHaberes` y `CargoTipo` que completa `CursoCargoContratadoDtoMapper` no cambian; con `HABERES_SERVICE_TOKEN` vacío el comportamiento es el anterior.

> Basado en `git diff HEAD` (staged, 2026-11-25): 3 archivos, +33/−2 antes de esta documentación —`HaberesServiceTokenFeignConfig` nuevo y la anotación `@FeignClient` de `CargoTipoClient`/`CursoClient`—. Capacidad de configuración aditiva (cabecera saliente opcional) ⇒ **minor** (`12.12.0` → `12.13.0`). Sin compilación ni tests por indicación del usuario: las pruebas fueron realizadas previamente por el usuario.

## Novedades 12.12.0 (verificado en código)

- **feat(contable/movimientoConsulta)**: Libro Diario en JSON (#545). `POST /api/tesoreria/core/movimientoConsulta/libroDiario` (también `/movimientoConsulta/libroDiario`) con `{desde, hasta}` devuelve los asientos del rango ordenados por fecha y orden, cada uno con sus líneas (cuenta, nombre de cuenta, comprobante, proveedor, concepto, debe o haber) y sus totales, y los totales del rango. Toma el día de calendario de cada fecha tal como llega, con su offset y cualquier hora. Rechazos: `400 FECHAS_REQUERIDAS`, `400 FECHA_FUERA_DE_RANGO`, `400 CUERPO_INVALIDO`, `409 DESDE_POSTERIOR`, `409 RANGO_DEMASIADO_LARGO` cuando el rango supera `app.contabilidad.consulta.max-dias` (400 días por defecto) y `409 DEMASIADOS_MOVIMIENTOS` cuando supera `app.contabilidad.consulta.max-lineas` (100.000 por defecto). La lectura trae como mucho `tope + 1` líneas, en la misma transacción de solo lectura que el conteo.
- **feat(contable/cuentaMovimiento)**: lectura de todas las cuentas en un rango con proyección cerrada (`LineaMovimientoProjection`) y conteo previo; una sola consulta, sin cargar las seis relaciones de la entidad.
- **fix(audit)**: las consultas por POST (`/balance/mayor/consulta`, `/balance/sumasysaldos/consulta`, `/movimientoConsulta/libroDiario`) no dejan evento `REQUEST` en `audit_outbox` cuando no cambian filas; si cambian alguna, se auditan con su usuario. Los topes del Libro Diario quedan declarados en `bootstrap.yml` (`TESORERIA_CONTABILIDAD_CONSULTA_MAX_LINEAS`, `TESORERIA_CONTABILIDAD_CONSULTA_MAX_DIAS`).
- **feat(compras/proveedor)**: razón social por id en una consulta (`ProveedorNombreProjection`), sin cargar la cuenta del proveedor.

> Basado en `git diff` contra `develop` (`1cd832f5`): slice nuevo `hexagonal/contable/movimientoConsulta`, casos de uso `FindLineasByFechaContableUseCase`/`CountByFechaContableUseCase` en `contable/cuentaMovimiento` y `GetNombresByProveedorIdsUseCase` en `compras/proveedor`, con sus pruebas. Endpoint JSON nuevo (aditivo) ⇒ **minor** (`12.11.0` → `12.12.0`). Sin DDL, dependencias ni `@Query` nuevos.

## Novedades 12.11.0 (verificado en código)

- **feat(chequera/emision)**: consultas de **borradores abiertos** por facultad y sede para la exportación de planillas, en `BorradorConsultaController` (bajo `/api/tesoreria/core/emision/chequera/borradores`):
  - `GET /resumen/lectivo/{lectivoId}` → `FacultadSedeBorradorResponse` (`facultadId`, `facultad`, `geograficaId`, `geografica`, `cantidad`) con los borradores `ABIERTO` agregados por facultad y sede, ordenados por facultad y sede.
  - `GET /sede/facultad/{facultadId}/lectivo/{lectivoId}/geografica/{geograficaId}` → `BorradorResponse` enriquecidos con cuotas, alternativas y aranceles (`BorradorEmisionService.enriquecerParaConsulta`, sin avisos ni contexto), ordenados por apellido y nombre con collator es-AR.
  - La sede **se deriva del tipo de chequera** (`tipo_chequera.geografica_id`) porque `chequera_borrador` no persiste `geografica_id`; el resumen usa `BorradorSede` como referencia mínima y ambos endpoints agregan en el servicio con consultas derivadas nuevas en `JpaBorradorChequeraRepository` (sin `@Query` ni `@RequestParam`). Ninguno lleva `@RequierePermiso`: los consume `tesoreria-report` servicio-a-servicio.
  - Permiso de la pantalla: `chequeras.consultas.detalleCuotasBorrador` en `permisos.yaml`, sembrado por `docs/sql/V435__consultas_detalle_cuotas_borrador_permiso.sql` (sólo catálogo, idempotente, con rollback documentado; sin asignar roles ni usuarios). Diagrama: [`hexagonal-emisionChequera.mmd`](docs/hexagonal-emisionChequera.mmd).
- **fix(chequera/emision)**: el borrador de reparación toma los **vencimientos del diseño vigente** (`lectivo_cuota`) aunque la chequera ya esté emitida. `BorradorFactory.refrescarDesdeDiseno` copiaba las fechas sólo si `importe1Borrador` era cero —condición que no se cumplía porque el importe se completa antes en la misma pasada—, así que conservaba los vencimientos viejos de `chequera_cuota`. Ahora alinea mes, año y vencimientos con el diseño (sólo pisa `vencimiento2`/`vencimiento3` cuando el diseño los trae) y **no toca** las cuotas pagadas, de baja o compensadas (`BorradorCuota.protegida()`, aplicado también al arancel, la beca y el descuento por pago en término) ni las editadas a mano en el borrador. Al emitir, los vencimientos alineados se escriben en la chequera.

> Basado en `git diff HEAD` (staged, 2026-11-24): 20 archivos, +761/−23 antes de esta documentación. Slice `chequera/emision` (controlador, servicio de consulta, dos puertos de entrada con sus implementaciones, `BorradorSede`, `FacultadSedeBorradorResponse` y dos consultas derivadas), `enriquecerParaConsulta` en `BorradorEmisionService`, `BorradorCuota.protegida()` y el alineado de fechas en `BorradorFactory`, `permisos.yaml`, DDL `V435` de catálogo y 3 archivos de test con 14 casos (2 test nuevos; 6 casos nuevos en `BorradorFactoryTest`). Todo lo nuevo es aditivo (dos rutas `GET`, un DTO de resumen, una clave de permiso y el script de catálogo) y el comportamiento previo no cambia de contrato ⇒ **minor** (`12.10.1` → `12.11.0`). Sin dependencias nuevas, sin `@Query` ni `@RequestParam` nuevos. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`).

## Novedades 12.10.1 (verificado en código)

- **refactor(hexagonal)**: el árbol hexagonal queda sin SQL escrito a mano. Los adaptadores que todavía usaban `JdbcTemplate`/`JdbcClient` (once eliminados y el del correlativo del pedido reescrito) se reemplazan por JPA (derived queries, Criteria con proyección de tupla y `@IdClass`): padrón de envío sobre `vw_chequera_alta`, lecturas de `ingreso_items` y de referencias del asiento de ingreso, traza contable de la OP, siembra del orden contable, sugerencias de persona, ejercicio actual, ítems pendientes de cotizar, pedido de origen de la recepción y los correlativos anuales de compras. Sin `@Query` nuevos y sin cambios en rutas, DTOs, permisos ni firmas públicas.
  - **Correlativos anuales**: el `INSERT ... LAST_INSERT_ID` de pedido/cotización/formalización/recepción pasa a `ReservaCorrelativoAnual` (fila del ejercicio creada en `REQUIRES_NEW`, entrega del número con `SELECT ... FOR UPDATE` en la transacción del llamador; el número vuelve con el rollback). `AuditManualChange.sequence` se retira y `audit-coverage-exceptions.txt` queda sin excepciones.
  - **Asiento de ingreso**: lectivos de serie y reemplazo y cuentas de imputación se resuelven en bloque (antes una búsqueda por pago); la baja de `chequera_pago_asiento` es por día/tipo con derived delete y el alta con `saveAll`. Medido en desarrollo: 45–66 s / 5.255 sentencias → 14–17 s / ~2.700, además de `rewriteBatchedStatements` y `hibernate.jdbc.batch_size` (50) en `bootstrap.yml`.
  - **Traza contable de la OP**: se consulta cada rama por `MvP_ID` y se consolida en memoria en lugar de la vista `vw_trazaContablePagosConsolidada`.
  - DDL externo: `docs/sql/V433__movcon_asientos_mixtos.sql` (+ `rollback_V433.sql`) separa comprobantes mezclados en un mismo asiento de `movcon` y crea `uk_movcon_fecha_nrocomp_item`; `docs/sql/V434__chequera_pago_asiento_indice_fecha.sql` agrega el índice `(tipo_pago_id, fecha)`.
  - Diagramas: [`hexagonal-asientoIngreso.mmd`](docs/hexagonal-asientoIngreso.mmd), [`hexagonal-asiento.mmd`](docs/hexagonal-asiento.mmd), [`hexagonal-chequeraEnvio.mmd`](docs/hexagonal-chequeraEnvio.mmd), [`hexagonal-persona.mmd`](docs/hexagonal-persona.mmd) y los de `compras/pedidos`.

> Basado en `git diff HEAD` (staged, 2026-11-23): 80 archivos, +3089/−761 antes de esta documentación. Se eliminan 11 adaptadores `Jdbc*`, se agrega el paquete interno `compras/correlativo` (`ReservaCorrelativoAnual`, `SecuenciaAnual`, `SecuenciaAnualRepository`), los puertos `AsientoIngresoReferenciaRepository` y los `Jpa*` de reemplazo, las entidades `IngresoItemEntity`, `ChequeraEnvioAltaEntity`, las cuatro `*SecuenciaEntity`, cinco IT de contraste con el SQL anterior como oráculo y `ReservaCorrelativoAnualTest`. Nada de eso cambia el contrato público (sin endpoints, DTOs ni permisos nuevos) ⇒ **patch** (`12.10.0` → `12.10.1`). Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); los diagramas tocados se validaron con `mmdc`.

## Novedades 12.10.0 (verificado en código)

- **feat(chequera/envio)**: envío masivo de chequeras por facultad y sede (migración de `frmCheqMail`) como job persistido por operación (`CAPTURAR_CORREOS`, `EXTENDER_DEBITOS`, `MAILING`). `GET /api/tesoreria/core/envio/chequera/altas/{lectivoId}/{facultadId}/{geograficaId}`, `POST /jobs`, `GET /jobs/{jobId}`, `POST /jobs/{jobId}/cancelar`, `POST /jobs/{jobId}/reintentar` y `GET /jobs/pendientes`. Por fila: sin correo válido se omite (`SIN_CORREOS`); con más cuotas impagas del lectivo que el umbral (`RetencionPolicy`, default 3) se marca `retenida` y se envía notificación de deuda; si no, se publica `SendChequeraEvent` (`bulk`, `actualizarCodigosBarras`) y el acuse llega por `notificacion-resultado` tipo `CHEQUERA`. Worker `@Scheduled` con heartbeat, recuperación, cancelación y retención. DDL: `docs/sql/V430__chequeras_envio_job.sql`. Permisos `chequeras.envio.consultar`/`.ejecutar`. Diagrama: [`hexagonal-chequeraEnvio.mmd`](docs/hexagonal-chequeraEnvio.mmd).
- **feat(contable/asiento)**: asignador de **orden contable** por fecha (`ReservarOrdenContableUseCase`, transacción `REQUIRES_NEW` con bloqueo de fila, reintentos y siembra del correlativo con el mayor orden de `asiento`, `movcon`, `ingreso_asiento` y `valores`) que reemplaza el `1 + MAX(...)` en todos los flujos de asiento; `ContabilidadService.nextAsiento` queda `@Deprecated` delegando en él. DDL: `docs/sql/V431__contable_asiento_secuencia.sql`. Diagrama: [`hexagonal-asiento.mmd`](docs/hexagonal-asiento.mmd).
- **feat(contable)**: asientos de **apertura** (`frmAsientoApertura`: clona el cierre anterior, invierte Debe/Haber, vínculo `Asiento Apertura`) y de **cierre** (`frmAsientoCierreRtdo`/`frmAsientoCierreActPas`, variantes `RESULTADO` y `ACTIVO_PASIVO` con el saldo del período invertido y sólo líneas no nulas), más **asiento manual** (`frmAsiento`/`clsCtlContable.saveAsiento`: alta con número manual opcional que no puede pisar un asiento, consulta y baja por `{fecha}/{orden}`, precarga de líneas desde XLS con POI). Rutas `.../asientoApertura/{ejercicioId}[/preview]`, `.../asientoCierre/{ejercicioId}/{resultado|activo-pasivo}[/preview]` y `.../asientoManual[/{fecha}/{orden}][/importar]`; permisos `contable.asiento_apertura.*`, `contable.asiento_cierre.*` y `contable.asiento_manual.*`. Diagramas: [`hexagonal-asientoApertura.mmd`](docs/hexagonal-asientoApertura.mmd), [`hexagonal-asientoCierre.mmd`](docs/hexagonal-asientoCierre.mmd), [`hexagonal-asientoManual.mmd`](docs/hexagonal-asientoManual.mmd).
- **feat(pagos/ordenPago)**: orden de pago de proveedores (`frmProvPagos` + `clsCtlCompras.savePago`) con `POST .../pagos/ordenPago/preview`, `POST` y `GET /{proveedorMovimientoId}` — numeración manual/por última OP/por comprobante (`aplicaPendiente`), un asiento por valor bajo `Pago {prefijo}-{número} - {razón social} ({cuit})`, reconstrucción no destructiva de facturas y entregas y notificación por `NotificacionOrdenPagoPort`; orden de pago **directa** (`frmPagoLibre`, obligación `20101090099` al haber, vínculo `Asiento OP Directa`) y **traza contable** (`frmReconstruirAsiento`: dry-run, diff por comprobante, detección de asientos compartidos y creación sólo de los faltantes). Rutas `.../pagos/ordenPago`, `.../pagos/ordenPagoDirecta` y `.../pagos/trazaContable`; permisos `pagos.orden_pago.*` y `pagos.traza.*`. Diagramas: [`hexagonal-ordenPago.mmd`](docs/hexagonal-ordenPago.mmd), [`hexagonal-ordenPagoDirecta.mmd`](docs/hexagonal-ordenPagoDirecta.mmd), [`hexagonal-trazaContable.mmd`](docs/hexagonal-trazaContable.mmd).
- **feat(pagos/facturaCompra)**: factura de compra (`clsCtlCompras.saveCompra` + `clsCtlArticulo.saveCompra`) con `POST .../pagos/factura`, `GET /{proveedorMovimientoId}` y `GET /existe/...`: líneas por artículo con el signo de `comprobante.debita`, vínculo `Factura de Compra {prefijo}-{número}`, alta firmada en `proveedor_articulo` y rechazo de duplicados. Slices de apoyo: `pagos/{valorMovimiento,proveedorValor,proveedorPago,entrega}`, `contable/bancoMovimiento` y `GetProveedorArticulosByProveedorMovimientoIdUseCase` en `compras/proveedorArticulo`.
- **fix(contable)**: la baja de asiento pasa a ser por comprobante (`deleteAsiento(fecha, orden, comprobanteId)`): sólo borra las líneas propias y responde `409` con `AsientoConflictoException` si el asiento es compartido; la regeneración de asiento de ingreso re-reserva el orden ocupado, borra sólo el comprobante 3 y guarda `chequera_pago_asiento.fecha` como día contable; `SheetService` ignora líneas ajenas y `AsientoInflacionService` crea la cabecera con vínculo `Asiento Inflación`.
- **fix(docs/sql)**: `docs/sql/V432__movcon_unicidad.sql` renumera los `(MCo_Fecha, MCo_NroComp, MCo_Item)` duplicados al final de su asiento (sin borrar líneas ni cambiar importes) y agrega `uk_movcon_fecha_nrocomp_item`. Además se corrigió `permisos.yaml`, que no parseaba porque una entrada había quedado dentro de un comentario (66 claves válidas).

> Basado en `git diff HEAD` (staged, 2026-11-21): 332 archivos, +14522/−82 antes de esta documentación; slices nuevos `chequera/envio`, `contable/asiento` (secuencia), `contable/asientoApertura`, `contable/asientoCierre`, `contable/asientoManual`, `contable/bancoMovimiento`, `pagos/ordenPago`, `pagos/facturaCompra`, `pagos/proveedorPago`, `pagos/proveedorValor`, `pagos/valorMovimiento`, `pagos/entrega` y `compras/proveedorArticulo`, más ampliaciones en `chequera/chequeraSerie`, `compras/proveedorMovimiento`, `contable/ejercicio`, `contable/cuentaMovimiento` y `contable/asientoIngreso`; DDL `V430`/`V431`/`V432`. Todo lo nuevo es aditivo (rutas, DTOs, permisos y tablas) y los flags de `SendChequeraEvent` son opcionales ⇒ **minor** (`12.9.0` → `12.10.0`). Sin dependencias nuevas, sin `@Query` ni `@RequestParam` nuevos. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); los diagramas se validaron con `mmdc`.

## Novedades 12.9.0 (verificado en código)

- **feat(balance)**: sumas y saldos en JSON. `POST /api/tesoreria/core/balance/sumasysaldos/consulta` (también `/balance/sumasysaldos/consulta`) con `{desde, hasta}` devuelve una fila por cuenta imputable (grado 5, también sin movimientos) con saldo inicial de débitos/créditos, débitos y créditos del período, saldo deudor/acreedor y totales por columna; valida que ambas fechas caigan en el mismo ejercicio (`MayorConsultaException`). El cálculo vive en `SumasSaldosService` y `ContabilidadService.saldosPorCuenta`, no en el front.
- **perf(contable)**: `ContabilidadService.saldosPorCuenta` obtiene todas las cuentas en tres consultas agrupadas (apertura del ejercicio, movimientos anteriores al período y período) mediante el caso de uso `SumarPorCuentaUseCase` del slice `contable/cuentaMovimiento` (consulta derivada `findAllByFechaContableBetweenAndApertura` con proyección cerrada, suma en el adaptador, sin `@Query`). El Excel `GET /balance/sumasysaldos/{desde}/{hasta}` usa el mismo cálculo: pasa de hasta 3 consultas por cuenta a 3 en total, con las mismas columnas, importes y regla de saldo.
- **fix(chequera/emision)**: el borrador no nace más con `arancelTipoId = 0`. Si el request no trae un arancel válido se hereda el de la serie y un borrador `ABIERTO` que quedó en `0` se repara al retomarlo (copia el arancel de la chequera y reconstruye las cuotas con `BorradorFactory`, igual que «Guardar»), porque `chequera_serie.ChS_ArT_ID` y `chequera_cuota.arancel_tipo_id` son FK a `arancel_tipo`. La emisión valida el arancel antes de escribir: hereda el de la serie existente, verifica que exista y responde `422 SIN_ARANCEL_TIPO` en lugar del `500` de integridad referencial; el `arancel_tipo_id` de la cuota tampoco persiste el `0`.
- **feat(chequera/emision)**: aviso bloqueante `SIN_ARANCEL_TIPO` en el borrador y combo de aranceles acorde al legacy: con `lectivoId >= 37` (`ReglasEmision.LECTIVO_ARANCELES_HABILITADOS`) sólo se ofrecen los tipos con `habilitado = 1`; con lectivos viejos, todos. El arancel ya elegido por el borrador se ofrece siempre, aunque hoy esté deshabilitado. Sin DDL, dependencias ni `@Query` nuevos.

> Basado en `git diff HEAD` (staged, 2026-11-19) más el diff de `bb55b628` (merge #537, ya en `develop`): 5 archivos locales del slice `hexagonal/chequera/emision` (+285/−12, incluidos sus dos tests) y, del balance, `BalanceController` (`POST /sumasysaldos/consulta`), `SumasSaldosService`/`SumasSaldosFila`/`SumasSaldosRequest`/`SumasSaldosResponse`, `SaldosCuenta`, `ContabilidadService.saldosPorCuenta`, `BalanceService` y `SumarPorCuentaUseCase` en `contable/cuentaMovimiento`. Endpoint JSON nuevo (aditivo) + correcciones de emisión ⇒ **minor** (`12.8.0` → `12.9.0`). Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); los diagramas se validaron con `mmdc`.

## Novedades 12.8.0 (verificado en código)

- **feat(chequera/emision)**: reparación masiva de **chequeras incompletas** (migración de `frmIncompletas`), job de dos etapas en el slice existente:
  - `POST /api/tesoreria/core/emision/chequera/incompletas/borradores` (`202`) arma el padrón con `lectivoId`, `facultadId`, `geograficaId` y `claseChequeraId` (los cuatro obligatorios), `soloNoEnviadas` y `chequeraIds` opcional; `POST .../job/{jobId}/emision` (`202`) emite todos los borradores del job o sólo los `borradorIds` indicados; `GET .../job/{jobId}`, `POST .../job/{jobId}/cancelar` y `GET .../job/pendientes`. Ruta corta: `/emision/chequera/incompletas`.
  - Etapa `BORRADORES`: crea o reutiliza el borrador abierto (sincronizando beca y `hpum` con la serie) y completa las cuotas con `PLANTILLA`, sin escribir en `chequera_*`. Etapa `EMISION`: emite con `forzarNueva=false` + clave de idempotencia `incompletas:{borradorId}` y extiende el débito; una falla en `extendDebito` se loguea y no revierte la emisión, como el legacy.
  - Omisiones por tarea sin abortar el job: `SUSPENDIDO`, `BAJA`, `PAGADA`, `SIN_DISENO` y `BORRADOR_NO_ABIERTO`. Worker `@Scheduled` en el executor `chequerasIncompletasJobExecutor` con heartbeat, reencolado de vencidos, cancelación entre tareas y retención de 30 días (`tesoreria.chequeras-incompletas.job.*`, con defaults). Un solo job activo por etapa (`409 INCOMPLETAS_JOB_ACTIVO`).
  - DDL: `docs/sql/V428__chequeras_incompletas_job.sql` (tablas `chequera_incompleta_job` y `chequera_incompleta_job_tarea`) y `docs/sql/V429__descartar_borradores_duplicados.sql` (un solo borrador `ABIERTO` por chequera). Permisos `chequeras.incompletas.consultar` y `chequeras.incompletas.generar`.
- **feat(chequera/emision)**: `GET /api/tesoreria/core/emision/chequera/borradores/{borradorId}/impresion` devuelve el snapshot `BorradorImpresion` para que `tesoreria-sender` imprima la leyenda BORRADOR; sólo sobre borradores `ABIERTO` (`409`) y sin `@RequierePermiso` (consumo servicio-a-servicio).
- **refactor(chequera/emision)**: **un solo borrador abierto por chequera**. `crearBorrador` retoma el borrador `ABIERTO` de la serie —o, si la chequera no existe, el de la misma persona/documento/lectivo/facultad/tipo— en lugar de duplicarlo y sin recalcular cuotas; beca y `hpum` se preservan desde la serie cuando el request no los trae. La emisión sobre una serie existente **sincroniza** `chequera_total` y `chequera_alternativa` (conserva lo pagado) en vez de borrar y recrear, y `chequera_serie.usuario_id` guarda el login (FK a `usuario.login`), nunca el id numérico.
- `BorradorResponse` suma `personaApellido`, `personaNombre`, `lectivoNombre`, `geograficaId` y `geograficaNombre`; `CrearBorradorRequest` acepta `becaResolucion`, `becaFecha`, `becaUserId` y `hpum` (campos aditivos). Diagrama: [`hexagonal-emisionChequera.mmd`](docs/hexagonal-emisionChequera.mmd).

> Basado en `git diff HEAD` (staged, 2026-11-18): 31 archivos nuevos y 14 modificados de producción del slice `hexagonal/chequera/emision`, 4 tests (3 nuevos), `docs/sql/V428..V429` y `permisos.yaml`. Endpoints, permisos, tablas y job nuevos; `BorradorResponse`/`CrearBorradorRequest` sólo suman campos y los contratos existentes de emisión no cambian ⇒ **minor** (`12.7.1` → `12.8.0`). `V426`/`V427` quedaron usados por `12.7.1`, por eso esta release usa `V428`/`V429`. Verificación sin compilación ni tests por indicación del usuario; el diagrama se validó con `mmdc`.

## Novedades 12.7.1 (verificado en código)

- **refactor(chequera/emision)**: las tablas del borrador de chequera quedan sin prefijo en las columnas. `BorradorChequeraEntity` y `BorradorCuotaEntity` mapean PK `chequera_borrador_id` y `chequera_borrador_cuota_id`; el resto pierde `chb_`/`chbc_` y los ordinales de vencimientos e importes van al final (`vencimiento_1`, `importe_original_1`, `importe_borrador_1`, y 2/3). El `@Version` del borrador queda en `version`, sin cambios en el *optimistic locking*.
- `docs/sql/V423__chequera_borrador_emision.sql` queda con los nombres definitivos (instalaciones nuevas). Para bases donde la tabla ya existía con prefijo: aplicar `V426__chequera_borrador_sin_prefijo.sql` y después `V427__chequera_borrador_cuota_sin_prefijo.sql`, idempotentes y con `CHANGE COLUMN` (compatible con MySQL 5.7, donde no existe `RENAME COLUMN`); la FK `fk_chequera_borrador_cuota_borrador` se conserva.
- Sin cambios de API: rutas, DTOs, JSON y permisos intactos. Diagrama: [`hexagonal-emisionChequera.mmd`](docs/hexagonal-emisionChequera.mmd).

> Basado en `git diff HEAD` (staged, 2026-11-17): `BorradorChequeraEntity` (29 `@Column` renombradas), `BorradorCuotaEntity` (25, más `@JoinColumn` y `@UniqueConstraint`), `V423` reescrito y los scripts nuevos `V426`/`V427`. Sólo cambia la persistencia interna de dos tablas del slice `chequera/emision` ⇒ **patch**. Verificación sin compilación ni tests por indicación del usuario; el diagrama se validó con `mmdc`.

## Novedades 12.7.0 (verificado en código)

- **feat(contable/asientoIngreso)**: migración de `frmAsientoIngreso` de `tesoreria.vb6` como slice `hexagonal/contable/asientoIngreso`:
  - `GET /api/tesoreria/core/asientoIngreso/{fecha}/{tipoPagoId}` (también `/asientoIngreso/{fecha}/{tipoPagoId}`): totales, cuadre, orden contable, `vinculo` y líneas con nombre de cuenta del asiento de una fecha y un tipo de pago; las fechas se reciben como `yyyy-MM-ddT00:00:00Z`, igual que el legacy.
  - `POST .../{fecha}/{tipoPagoId}/regenerar`: reproduce `clsCtlPagos.regenerarAsientoIngreso` en una transacción. Reutiliza el `ordenContable` de `ingreso_asiento` (con `@Lock` pesimista), borra el asiento anterior, regenera `chequera_pago_asiento` por pago (debe por `facultadpagocuenta`, haber por `lectivo_total_imp`), consolida `movcon` y devuelve las cuentas faltantes. Valida el ejercicio y todas las cuentas de pago antes de escribir.
  - `POST .../masivo/{fechaDesde}/{fechaHasta}` (`202`), `GET .../masivo/{jobId}` y `POST .../masivo/{jobId}/cancelar`: job persistido (días × tipos de pago) con una tarea por combinación, worker `@Scheduled` en executor propio (`asientoIngresoJobExecutor`), heartbeat, recuperación de jobs vencidos, cancelación entre tareas y retención de finalizados. DDL: `docs/sql/V425__contable_asiento_ingreso_job.sql`.
  - Permisos `contable.asiento_ingreso.consultar`, `.regenerar` y `.masivo` con `@RequierePermiso`; auditoría con `AuditBulkScope` por tarea (`CuentaMovimientoEntity`, `AsientoEntity`, `ChequeraPagoAsiento`) y las dos entidades del job excluidas. Sin `@Query` nuevos. Diagrama: [`hexagonal-asientoIngreso.mmd`](docs/hexagonal-asientoIngreso.mmd).
- **feat(usuarios/rol)**: semilla de roles como código. `src/main/resources/roles.yaml` declara `ADMIN_TESORERIA`, `OPERADOR_CHEQUERAS`, `OPERADOR_COMPRAS_PAGOS` y `CONSULTA_EXTERNO` (claves exactas y comodines `*`/`modulo.*`); `RolesManifestSyncRunner` (`@Order(2)`, después de `PermisoManifestSyncRunner`, que pasa a `@Order(1)`) crea los roles faltantes, actualiza `descripcion`/`activo` y reconcilia `rol_permiso` sólo para los declarados, sin tocar los roles creados desde la UI. Manifiesto vacío ⇒ se rechaza; clave exacta inexistente ⇒ aborta el arranque. DDL offline idempotente: `docs/sql/V424__roles_semilla.sql`. Diagrama: [`hexagonal-rol.mmd`](docs/hexagonal-rol.mmd).
- **fix(exception)**: `FacultadPagoCuentaException` usaba `{}` en `MessageFormat`, que es inválido y lanzaba `IllegalArgumentException` en lugar del rechazo de negocio al faltar la cuenta de pago; ahora usa `{0}/{1}`.
- **config**: `tesoreria.asiento-ingreso.max-dias` y `tesoreria.asiento-ingreso.job.*` (delay, recuperación, staleness, retención); `app.roles.manifest` y `app.roles.manifest-sync.*`; `TESORERIA_AUDIT_EXCLUDED_ENTITIES`.

> Basado en `git diff HEAD` (staged; 142 archivos, +9426/−3 antes de esta documentación): código real de `EmisionChequeraController`, `AsientoIngresoController`, `AsientoIngresoJobWorker`, `SyncRolesUseCaseImpl`, `RolesManifestSyncRunner`, `roles.yaml`, `permisos.yaml`, `bootstrap.yml` y los tres scripts `docs/sql/V423..V425`. Todo es aditivo (slices, endpoints y claves nuevas; ningún contrato existente cambia) ⇒ incremento **minor**. El `pom.xml` estaba en `12.3.0` porque las releases `12.4.0`–`12.6.0` se documentaron sin bump; este release lo alinea en **`12.7.0`**. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); los diagramas se validaron con `mmdc`.

## Novedades 12.6.0 (verificado en código)

- **feat(chequera/emision)**: emisión individual de chequeras (migración de `frmImpChequera`), slice `hexagonal/chequera/emision`:
  - `GET /api/tesoreria/core/emision/chequera/contexto/{personaId}/{documentoId}/{lectivoId}`: persona, domicilio con validez de mails, deuda contra `setup.cuotasPermitidas`, series del lectivo (pagada, última emisión, sede, arancel, baja) y permisos efectivos.
  - `POST /borradores`, `GET|PUT|DELETE /borradores/{id}`, `GET /borradores/pendientes`, `POST /borradores/{id}/completar` (`DISENO|PLANTILLA|GUARDADAS`), `POST /borradores/{id}/politica/preview/{productoId}/{alternativaId}/{cuotaId}`, `POST /borradores/{id}/politica/{productoId}/{alternativaId}/{cuotaId}`, `POST /borradores/{id}/politica/{productoId}/{alternativaId}/{cuotaId}/referencia/{tipoChequeraReferenciaId}` y `POST /borradores/{id}/emision`. El controlador responde también en `/api/tesoreria/core/emisionChequera`.
  - Borrador persistido con *optimistic locking* (`version`), idempotencia por `claveIdempotencia` y retención diaria a 30 días (`BorradorRetentionJob`). Emisión transaccional con numeración bajo bloqueo pesimista (`chequera_serie_control`), cuotas con código de barras RapiPago de 50 dígitos + i2of5, `chequera_total`, `chequera_alt`, `debito.fechaVencimiento`, pagos y `track`.
  - Reglas de paridad en `ReglasEmision`/`BorradorFactory` y errores estructurados `{codigo, mensaje}` (`DEUDA_EXCEDIDA`, `CHEQUERA_DE_BAJA`, `CUOTA_INMUTABLE`, `BORRADOR_DESACTUALIZADO`, `SIN_PERMISO_OVERRIDE`, etc.). Las cuotas pagadas, dadas de baja, compensadas o manuales no se pueden editar desde el borrador.
  - DDL: `docs/sql/V423__chequera_borrador_emision.sql`; permisos `chequeras.emision.individual`, `chequeras.emision.forzar`, `chequeras.emision.editarImportes` y `chequeras.emision.politica.referencia_tipo`. `UpdateChequeraSerieUseCaseImpl` ahora copia HPUM y datos de beca (antes el `PUT` los descartaba).
  - Diagrama: [`hexagonal-emisionChequera.mmd`](docs/hexagonal-emisionChequera.mmd).

> Basado en `git diff HEAD` del slice `hexagonal/chequera/emision` (46 archivos de producción y 5 tests), `UpdateChequeraSerieUseCaseImpl`, `LectivoAlternativa(Repository|Service)`, `permisos.yaml` y `V423`. Todo es aditivo (slice y rutas nuevas; `UpdateChequeraSerieUseCaseImpl` sólo completa campos que antes quedaban sin copiar y no cambia la firma) ⇒ **minor**.

## Novedades 12.5.0 (verificado en código)

- **feat(compras/proveedorMovimiento)**: `GET /proveedorMovimiento/{proveedorMovimientoId}/impresion-compra` (también `/api/tesoreria/core/proveedorMovimiento/{id}/impresion-compra`) devuelve facturas y notas de crédito listas para imprimir («Ingreso de Comprobante de Compras»): cabecera con `prefijo`/`numeroComprobante`, proveedor, detalle de artículos y asiento contable con `totalDebe`/`totalHaber`. `404` si no existe y `409` si es una orden de pago.
- **feat(contable/cuentaMovimiento)**: `FindAllByProveedorMovimientoIdUseCase` y consulta derivada por `proveedorMovimientoId` (sin SQL nativo).

> Basado en `git show 4bd6e4ca` (PR #527): `GetCompraImpresionUseCaseImpl`, `CompraImpresion`, `CompraImpresionResponse`, `ComprobanteEsOrdenPagoException` y el endpoint nuevo de `ProveedorMovimientoController`. Aditivo ⇒ **minor**.

## Novedades 12.4.0 (verificado en código)

- **feat(compras/proveedorMovimiento)**: `GET /proveedorMovimiento/{proveedorMovimientoId}/impresion` (también `/api/tesoreria/core/proveedorMovimiento/{id}/impresion`) devuelve la orden de pago lista para imprimir: cabecera, proveedor, comprobantes cancelados, valores y traza contable consolidada por cuenta con totales. `404` si no existe y `409` si no es una orden de pago.
- **feat(contable/cuentaMovimiento)**: `TrazaContableOrdenPagoRepository` con adaptador JDBC.

> Basado en `git show 7a7876a4` (PR #525): `GetOrdenPagoImpresionUseCaseImpl`, `OrdenPagoImpresion`, `OrdenPagoImpresionResponse`, `ComprobanteNoImprimibleException` y el adaptador `JdbcTrazaContableOrdenPagoRepositoryAdapter`. Aditivo ⇒ **minor**.

## Novedades 12.2.0 (verificado en código)

- **feat(compras/proveedorMovimiento)**: consulta de comprobantes de proveedor bajo `/api/tesoreria/core/proveedorMovimiento` (y la ruta corta `/proveedorMovimiento`): `GET /proveedor/{proveedorId}/{desde}/{hasta}/{geograficaId}` devuelve el listado con `importe`/`cancelado`/`saldo` calculados, `anulable`, `motivosNoAnulable` y `requierePrivilegioOp` (incluye anulados, ordena por fecha descendente y órdenes de pago primero, y resuelve los costos asignados sin N+1); `GET /{proveedorMovimientoId}/detalle` devuelve `FACTURA` con los pagos aplicados u `ORDEN_PAGO` con sus valores, más el estado de anulación. Diagrama: [`hexagonal-proveedorMovimiento.mmd`](docs/hexagonal-proveedorMovimiento.mmd).
- **feat(pagos)**: `DELETE /compra/comprobante/{proveedorMovimientoId}` (y `/api/tesoreria/core/compra/comprobante/{...}`) anula un comprobante revalidando en el servidor las reglas del legacy (ya anulada, costos asignados, privilegio de orden de pago) y responde `200`, `409` con los motivos, `403`, `404` o `406`. Exige `pagos.comprobantes.anular` (con `app.permissions.enforce` activo) y, para órdenes de pago, `pagos.comprobantes.anular_op` resuelto por el header `X-User-Id`.
- **feat(usuarios/permiso)**: nuevas claves `pagos.comprobantes.consultar`, `pagos.comprobantes.anular` y `pagos.comprobantes.anular_op` en `src/main/resources/permisos.yaml`; `anular_op` también se deriva del flag legacy `habilitaOpEliminacion`. Sin DDL: el manifiesto reconcilia el catálogo al arrancar.
- **fix(bancaria)**: `BancariaController` atiende también `/api/tesoreria/core/bancaria`; sin el alias el gateway devolvía `404` en todas las rutas de cuentas bancarias.
- **fix(compras)**: el borrado de un comprobante desacopla la entidad `movprov` antes del borrado en bloque de sus artículos (fallaba con `TransientPropertyValueException` por la colección EAGER).
- **feat(rutas)**: 51 controllers que sólo declaraban la ruta corta exponen ahora el alias `/api/tesoreria/core/...` sin perder la corta que usa el VB6; `ControllerRouteAliasTest` falla el build si un controller no declara la ruta larga.

> Basado en `git diff 0df12806` (release `12.1.0`) hasta HEAD `dbbe7b4c` más el índice staged (84 archivos, +1691/−57 antes de esta documentación de release) y el código real de los controllers, casos de uso y `permisos.yaml` citados. Todo es aditivo (las rutas cortas se conservan y ningún contrato existente cambia) ⇒ incremento **minor** (`12.1.0` → `12.2.0`). Sin dependencias nuevas ni cambios de esquema. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); el diagrama modificado se validó con `mmdc`.

## Novedades 12.1.0 (verificado en código)

- **feat(compras/autorizanteEnvio)**: nuevo contexto independiente para las dependencias habilitadas de los autorizantes de envío. Agregado `AutorizanteEnvio(usuarioId, Set<dependenciaId>)`, API `GET`/`PUT /api/tesoreria/core/compras/autorizanteEnvio/usuario/{usuarioId}` y `POST`/`DELETE /.../usuario/{usuarioId}/dependencia/{dependenciaId}`, más `GET` de listado. Persistencia en `compra_autorizante_envio_dependencia` (`docs/sql/V422__compras_autorizante_envio.sql`), permiso `compras.autorizantes.configurar` para las escrituras y alias deprecado de `/compraPedidoAutorizante` durante una release. El slice `compras/pedidos/compraPedidoAutorizante` se elimina.
- **fix(config)**: `spring.datasource.hikari.minimum-idle: 10` en `bootstrap.yml`; el pool sigue creciendo hasta 100 bajo demanda pero deja de retener 100 conexiones ociosas.
- **docs**: nuevo diagrama `hexagonal-autorizanteEnvio.mmd` (v12.1.0) registrado en el visor y en `docs/README.md`; reemplaza a `hexagonal-compraPedidoAutorizante.mmd`.

> Basado en `git diff HEAD` (staged; HEAD `b891a43e`; 53 archivos bajo `src` —30 altas, 21 bajas, 2 modificados—, +1152/−570, más `bootstrap.yml`, `permisos.yaml` y `docs/sql/V422__compras_autorizante_envio.sql`, +55) y el código real de los dos controladores del slice, `AutorizanteEnvioService`, el agregado `AutorizanteEnvio` y `JpaAutorizanteEnvioRepositoryAdapter`. Las rutas nuevas son aditivas y el alias `/api/tesoreria/core/compraPedidoAutorizante` conserva rutas y contrato, por lo que el cambio es compatible con la API pública ⇒ incremento **minor** de SemVer (`12.0.0` → `12.1.0`). Sin dependencias nuevas. **Antes de desplegar**: aplicar `V422` (tabla nueva + copia de la anterior + clave de catálogo) y mantener `permisos.yaml` completo. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); el diagrama nuevo se validó con `mmdc`.

## Novedades 12.0.0 (verificado en código)

- **breaking(compras/pedidos)**: los endpoints del circuito de compras dejan de usar query params. Migración de rutas (mismo host):
  - `compraCotizacion`: `GET /pendientes?ejercicioId=&dependenciaIds=` → `POST /pendientes` con `{ "ejercicioId": …, "dependenciaIds": [ … ] }`; `GET /proveedores-pendientes?ejercicioId=` → `GET /proveedores-pendientes/{ejercicioId}` (sin filtro: `GET /proveedores-pendientes`).
  - `compraCotizacionTramo`: `GET /minimo?ejercicioId=&monto=` → `GET /minimo/{ejercicioId}/{monto}`.
  - `compraFormalizacion`: `GET /pendientes?ejercicioId=` → `GET /pendientes/{ejercicioId}`; el `GET` de la colección deja de aceptar filtros (usar `POST /search`).
  - `compraRecepcion`: `GET /pendientes?ejercicioId=` → `GET /pendientes/{ejercicioId}`; el `GET` de la colección deja de aceptar filtros (usar `POST /search`).
- **breaking(compras/pedidos/compraPedido)**: se elimina `CompraPedidoEstado.PENDIENTE_ESTIMACION`. Presentar un pedido sin monto conocido lo deja en `PENDIENTE_ENVIO` y la estimación se carga en `EN_REVISION_COMPRAS`; `montoConocido` queda como dato informativo. La migración de filas existentes está en `docs/sql/V421__compras_sin_pendiente_estimacion.sql`.
- **feat(compras/pedidos/compraAutoridadUsuario)**: `GET /api/tesoreria/core/compraAutoridadUsuario/asignaciones` lista las asignaciones usuario ↔ perfil con `login`, `nombre` y `activo`, componiendo `UsuarioService.findByUserId`; sin DDL nuevo.
- **feat(usuarios/usuario)**: `GET /api/tesoreria/core/usuario/search/{texto}` busca por login o nombre con el texto en la ruta, sin query params; el legacy `GET /usuario/search?q=` se mantiene.
- **feat(usuarios/permiso)**: nueva clave `chequeras.consultas.detalleCuotas` en `permisos.yaml`, sembrada por `docs/sql/V420__consultas_detalle_cuotas_permiso.sql` (sólo catálogo, sin asignar roles ni usuarios).
- **changed(compras)**: mensajes de error, historial y descripciones de permisos pasan de "cotización/cotizaciones" a "presupuesto/presupuestos"; las claves, las clases y los valores persistidos no cambian.
- **docs**: `docs/sql/V420__consultas_detalle_cuotas_permiso.sql` y `docs/sql/V421__compras_sin_pendiente_estimacion.sql`; diagramas `hexagonal-compraAutoridadUsuario`, `hexagonal-compraCotizacion`, `hexagonal-compraCotizacionTramo`, `hexagonal-compraFormalizacion`, `hexagonal-compraRecepcion`, `hexagonal-usuario` y `hexagonal-permiso` a v12.0.0.

> Basado en `git diff HEAD` (staged; HEAD `f655a977`; 42 archivos de código y SQL, +374/−80, más esta documentación de release) y el código real de los controladores y slices citados. El cambio de método/URL y la eliminación de `PENDIENTE_ESTIMACION` son incompatibles con la API/contrato públicos ⇒ incremento **major** de SemVer (`11.9.0` → `12.0.0`). Sin dependencias nuevas ni cambios de esquema. **Antes de desplegar**: aplicar `V420` (clave de catálogo) y `V421` (migración de pedidos) y mantener `permisos.yaml` completo. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); los diagramas modificados se validaron con `mmdc`.

## Novedades 11.9.0 (verificado en código)

- **feat(cobranza/importacionPago)**: importación de rendiciones de PMC, Rapipago, PayPerTIC, PAGAR, Click de Pagos, Débito Directo y Débito VISA bajo `/api/tesoreria/core/cobranza/importacion` (canales, preview sin escritura, importación transaccional por archivo, re-acreditación de Rapipago, no registrados, rechazos de débito y eliminación con recálculo de cuotas). No agrega DDL. Diagrama: [`hexagonal-cobranzaImportacion.mmd`](docs/hexagonal-cobranzaImportacion.mmd).
- **feat(cobranza/generacionArchivo)**: generación y preview de archivos de facturación y débito bajo `/api/tesoreria/core/cobranza/generacion`, con layouts PMC (empresa 1417), Click de Pagos, Débito Directo, VISA y facturación común en memoria; PAGAR y PayPerTIC se delegan a los generadores existentes. Incluye anulación de envíos de débito y reprogramación de vencimientos. Diagrama: [`hexagonal-cobranzaGeneracion.mmd`](docs/hexagonal-cobranzaGeneracion.mmd).
- **feat(cobranza/pagoManual)**: alta y baja de pagos manuales en `/api/tesoreria/core/cobranza/pago-manual`, con validación de saldo, fecha y sede y recálculo de la cuota y de los totales en la misma transacción.
- **feat(chequera/baja)**: `POST /baja/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/anulacion` revierte una baja completa (cuotas, débitos, seguro y totales) en una transacción.
- **feat(chequera/chequeraSerie)**: `GET /chequeraserie/bynumber/{facultadId}/{chequeraserieId}/resumen` agrega baja vigente, cuotas pendientes e importe de deuda por serie. Detalle de estas tres operativas: [`hexagonal-cobranzaOperativas.mmd`](docs/hexagonal-cobranzaOperativas.mmd).
- **feat(usuarios/permiso)**: inventario `src/main/resources/permisos.yaml` sincronizado al arrancar y a demanda con `POST /api/tesoreria/core/permiso/sync` (`{"dryRun":true}`); las claves ausentes del manifiesto se retiran con `activo = 0`, nunca se borran. Diagrama: [`hexagonal-permiso.mmd`](docs/hexagonal-permiso.mmd).
- **feat(usuarios/solicitudAcceso)**: bandeja de solicitudes de acceso en `/api/tesoreria/core/solicitudAcceso`; `GET /pendiente` y `PUT /{id}/resolver` requieren `permisos.administrar`. Tabla nueva `solicitud_acceso` (`docs/sql/V419__solicitud_acceso.sql`). Diagrama: [`hexagonal-solicitudAcceso.mmd`](docs/hexagonal-solicitudAcceso.mmd).
- **changed(config)**: límite multipart de 20 MB por archivo y 25 MB por request (override `APP_MULTIPART_MAX_FILE_SIZE`/`APP_MULTIPART_MAX_REQUEST_SIZE`) y nuevas claves `APP_PERMISSIONS_ENFORCE`, `APP_PERMISSIONS_MANIFEST`, `APP_PERMISSIONS_MANIFEST_SYNC_ENABLED` y `APP_PERMISSIONS_MANIFEST_SYNC_DRY_RUN`.
- **changed(chequera/chequeraPago)**: `PagoService.marcarPago` delega en `ChequeraPagoService.marcarPago`; el recálculo de `chequera_total` tolera la ausencia de la fila (warning) en lugar de fallar.

> Basado en `git diff HEAD` (staged; HEAD `7e66f205`; 229 archivos, +12 511/−45) y el código real de los slices nuevos y de los controladores citados. Todo es aditivo (no se elimina ni renombra ninguna ruta, DTO o campo) ⇒ incremento **minor** de SemVer (`11.8.1` → `11.9.0`). **Antes de desplegar**: aplicar `docs/sql/V419__solicitud_acceso.sql` y revisar que `permisos.yaml` esté completo, porque el arranque retira con `activo = 0` las claves del catálogo que no figuren en el archivo (simular con `manifest-sync.dry-run=true`). Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); los diagramas nuevos y modificados se validaron con `mmdc`.

## Novedades 11.8.1 (verificado en código)

- **fix(audit)**: `AuditOutboxSender` sólo marca `SENT` cuando la respuesta de `POST /evento/lote` confirma cada evento del lote (`accepted + duplicates + rejected == tamaño del lote` y rechazos con índice dentro del lote). Antes, un cuerpo vacío, no interpretable o sin `rejected` marcaba todas las filas como enviadas y el evento se perdía sin rastro; ahora el lote vuelve a `PENDING` con backoff y termina en `FAILED` al llegar a `max-attempts`.
- **feat(audit)**: retención del outbox con dos plazos: `SENT` se purga a los 7 días (`sent_at`) y `FAILED` a los 30 (`next_attempt_at`, el momento del fallo); antes las `FAILED` quedaban para siempre. Además, un `warn` avisa si hay `PENDING` sin entregar hace más de 24 h, sin borrarlos.
- **changed(audit)**: la limpieza deja de correr una vez por día a las 03:30 y pasa a `fixedDelay` (`cleanup-delay-ms`, 1 h) con `cleanup-initial-delay-ms`, para que un reinicio no saltee la ventana. Nuevas variables `TESORERIA_AUDIT_SENT_RETENTION_DAYS`, `TESORERIA_AUDIT_FAILED_RETENTION_DAYS`, `TESORERIA_AUDIT_PENDING_WARN_HOURS`, `TESORERIA_AUDIT_CLEANUP_DELAY_MS` y `TESORERIA_AUDIT_CLEANUP_INITIAL_DELAY_MS`.
- **chore(config)**: el default de desarrollo de `app.server` en `bootstrap.yml` pasa a `192.168.201.132:3306`; en despliegue manda `APP_SERVER`.

> Basado en `git diff HEAD` (staged; HEAD `47961416`; 6 archivos, +385/−31: `AuditOutboxSender`, `AuditProperties`, `bootstrap.yml`, `AGENTS.md` y los dos tests nuevos `AuditOutboxSenderCleanupTest`/`AuditOutboxSenderResponseTest`) y el código real del sender. Sin cambios de rutas, DTO ni esquema ⇒ incremento **patch** de SemVer (`11.8.0` → `11.8.1`). **Ojo al desplegar**: el servicio de auditoría debe responder `accepted`/`duplicates`/`rejected`, o los lotes terminan en `FAILED`. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`).

## Novedades 11.8.0 (verificado en código)

- **feat(localidad, provincia)**: altas `POST /localidad/` y `POST /provincia/` (también con el prefijo `/api/tesoreria/core/...`), sobre los `add` que ya existían en sus services. El `POST /localidad/nombre` previo sigue siendo una consulta.
- **feat(contratotool)**: `GET /contratotool/reset/marca/temporal/{contratoId}` (alias `/api/core/contratotool/...`) pone `marcaTemporal = 0` en lote a los `ContratoPeriodo` marcados del contrato, en una transacción; sin períodos marcados no escribe.
- **feat(compatibilidad con Gestión)**: alias de ruta `GET /materia/{facultadId}`, `GET /plan/{facultadId}` y `GET /cuentaMovimiento/{numeroCuenta}/{onlyOne}`; las rutas canónicas `/materia/facultad/...`, `/plan/facultad/...` y `/cuentaMovimiento/cuenta/...` siguen respondiendo igual. `UsuarioRequest`/`UsuarioAltaRequest` aceptan la clave legacy `modificaCHequera` (`@JsonAlias`) y `DeudaChequeraDto` suma `tipoChequeraId`/`chequeraSerieId` sin renombrar `tipochequeraId`/`chequeraserieId`.
- **feat(contratos/cursoCargoContratado)**: `CursoHaberes` suma y deserializa `facultadId`, `geograficaId` y `nivelId`, que devuelve `CursoClient` de haberes.
- **fix**: un `PUT` de chequera serie sin `version` y un `PUT` de usuario sin `googleMail` ya no borran el valor guardado.

> Basado en `git diff HEAD` (staged; HEAD `46ddad88`; 25 archivos, +567/−5: 13 en `src/main`, 11 tests nuevos y `UsuarioControllerTest` ampliado) y el código real de los controladores, `ContratoToolService`, `CursoHaberes`, `DeudaChequeraDto` y los dos casos de uso. Todo es aditivo o conserva el contrato previo ⇒ incremento **minor** de SemVer (`11.7.0` → `11.8.0`). Sin DDL ni dependencias nuevas. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`).

## Novedades 11.7.0 (verificado en código)

El endpoint separado `GET /api/tesoreria/core/materiasInscriptas/{facultadId}/{tipoChequeraId}/{chequeraSerieId}` consulta SIUM y Guaraní para chequeras de grado. SIUM queda primero. Guaraní agrega una entrada por propuesta y versión de plan de la responsable académica de la facultad. Si no hay responsable configurada, se consulta solo SIUM. Cada fuente conserva su estado y sus grupos. Una falla de Guaraní produce `NO_DISPONIBLE` para esa fuente y mantiene HTTP 200.

Core solicita a B1 el año de `lectivo.fechaInicio`. No incluye cursadas de otro año académico, como ingreso del año siguiente que comienza en el año calendario anterior. Sin cambios de esquema ni de la forma del JSON. Diagramas: [Guaraní cursadas](docs/hexagonal-guaraniCursada.mmd) y [Materias inscriptas](docs/hexagonal-materiasInscriptas.mmd). Los tests con el fixture sintético de B1 prueban simulación, no cursadas reales de grado.

## Novedades 11.6.1 (verificado en código)
- **fix(configuration)**: `pom.xml` usa `spring-boot-starter-kafka` en lugar de `spring-kafka`. En Spring Boot 4 la auto-configuración vive en `spring-boot-kafka`: sin ella no había `KafkaAdmin` y los `NewTopic` de `KafkaTopicsConfiguration` no se aplicaban (los topics existían sólo por `auto.create.topics.enable`, sin retención). `KafkaAutoconfiguracionTest` lo vigila.
- **fix(configuration)**: los dos consumers propagan `spring.kafka.consumer.auto-offset-reset` (default `earliest`); antes el yml lo declaraba pero las factories armadas a mano no lo leían y el cliente caía en `latest`, salteando pagos en un grupo nuevo. También se quitan las clases `KEY/VALUE_SERIALIZER|DESERIALIZER_CLASS` de las props: las instancias ya se pasan al factory.
- **feat(kafka)**: `notificacion-resultado.DLT` se declara con retención de 14 días (antes dependía del auto-create del broker).
- **changed(configuration)**: `SPRING_KAFKA_BOOTSTRAP_SERVERS` permite fijar el broker (default `kafka:9092`) y `spring.kafka.admin.fail-fast`/`modify-topic-configs` quedan en `true`: si el broker no responde o faltan permisos de topics, el servicio **no arranca**. Ver la nota de despliegue en el `CHANGELOG`.

> Basado en `git diff HEAD` (staged; HEAD `9f48ae07`; 10 archivos, +102/−10: `pom.xml`, tres clases de `configuration/`, `bootstrap.yml`, tres tests y los dos yml de test) y el código real de `KafkaTopicsConfiguration`, `KafkaConsumerConfig`, `KafkaProducerConfig` y `bootstrap.yml`. Sin cambios de URL, contrato, DTO ni esquema ⇒ incremento **patch** de SemVer (`11.6.0` → `11.6.1`). Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); `docs/sequence-notificacion-correo.mmd` validado con `mmdc`.

## Novedades 11.6.0 (verificado en código)
- **feat(chequera/materiasInscriptas)**: `GET /api/tesoreria/core/materiasInscriptas/{facultadId}/{tipoChequeraId}/{chequeraSerieId}` devuelve las materias de grado inscriptas según SIUM, agrupadas por curso y período, en lugar de la lista vacía. Chequera inexistente: `400`. Chequera que no es de grado: `200` con `[]` y sin llamar a la facultad. Facultad sin servidor o con falla: `200` con `SIUM/NO_DISPONIBLE`. Sin inscripción: `SIUM/SIN_INSCRIPCION`.
- **feat(extern/facultad/pendienteInfo)**: consulta de la inscripción en la facultad (`/pendienteinfo`) con nombres de materia por `/materia/unique` (tope de 10 llamadas y 3 s).
- **changed**: `GET chequera/estado` no cambia ni llama a la facultad. Diagramas nuevos [`hexagonal-materiasInscriptas.mmd`](docs/hexagonal-materiasInscriptas.mmd) y [`hexagonal-pendienteInfo.mmd`](docs/hexagonal-pendienteInfo.mmd).

## Novedades 11.5.0 (verificado en código)
- **feat(audit)**: Auditoría transversal en el paquete `core/audit`: eventos `REQUEST` (filtro HTTP con correlación y actor) y `CHANGE` (listeners de Hibernate con `beforeData`/`afterData`, enmascarado por campo y truncado), escritos en el outbox transaccional `audit_outbox` junto con el cambio de negocio y enviados por lotes al servicio de auditoría con reclamo por token, backoff y limpieza diaria. Modos `OFF`/`LOG`/`SEND` (`TESORERIA_AUDIT_MODE`) y resumen `SUMMARY` para la generación masiva de cuotas. Requiere el script `sql/001_audit_outbox.sql`. Guía: [Auditoría transversal](docs/auditoria.md).
- **feat(kafka)**: `KafkaTopicsConfiguration` declara `send-chequera`, `send-cuota`, `send-correo` y `payment-processed.DLT` (retención 14 días); particiones y réplicas por entorno (`APP_KAFKA_TOPIC_PARTITIONS`/`APP_KAFKA_TOPIC_REPLICAS`, default `1`).
- **changed**: `compraAutoridadUsuario` y `compraPedidoAutorizante` pasan de `JdbcTemplate` a JPA para que asignar o quitar quede auditado (rutas y respuestas iguales); la normalización de `fecha_pago` de facturas pendientes deja de ser un `UPDATE` nativo y la hace `ProveedorPagoSincronizacionService` (JPA + Criteria) antes de generar el reporte; se quitan `@Modifying` innecesarios y los dos `@Query` de borrado masivo de artículos de proveedor. `AuditCoverageGuard` (test) impide que vuelvan las escrituras fuera de JPA. Sin cambios de API: el único efecto visible es que la consulta de facturas pendientes ya no escribe por sí sola (lo hace la generación del reporte).

## Novedades 11.4.0 (verificado en código)
- **feat(contable/bancaria)**: Cuentas bancarias (#409): alta, edición por presencia de campos (ausente conserva, `null` vacía) y baja bloqueada si hay valores o movimientos de libro banco (`409 EN_USO` con conteos). Rutas nuevas `GET /bancaria/{id}` y `GET /bancaria/{id}/uso`; `GET /bancaria/` no cambia. Validación de CUIT, CBU, textos latin1 y enteros exactos; precondición opcional `updated` (`409 CAMBIO_CONCURRENTE`); historial #404 en la misma transacción y `@Lock` en PUT y DELETE.
- **changed**: la cuenta contable es obligatoria en la API (`CompraService` la necesita al pagar). Errores en JSON con `status` y `codigo`. Reglas y límites: [guía de Cuentas bancarias](docs/gestion-cuentas-bancarias.md). Sin DDL nuevo.

## Novedades 11.3.0 (verificado en código)
- **feat(contratos/cursoCargoContratado)**: `GET /api/core/cursocargocontratado/periodo/{anho}/{mes}` (alias `/cursocargocontratado/periodo/{anho}/{mes}`) devuelve en una sola llamada todos los cursos-cargo contratados del período. Reutiliza `CursoCargoContratadoService.findAllByPeriodo` y el derivado `JpaCursoCargoContratadoRepository.findAllByAnhoAndMes` (sin `@Query`); ninguna ruta existente cambia. Sin DDL ni dependencias nuevas.
- **test**: `CursoCargoContratadoControllerTest` caracteriza el endpoint (`200` y los campos `cursoCargoContratadoId`, `cursoId`, `cargoTipoId` y `horasSemanales`) con `MockMvc` standalone y el `service` simulado.

> Basado en `git diff HEAD` (staged; HEAD `29dc554e`; el cambio funcional son 3 archivos, +86/−0: el controlador del slice `contratos/cursoCargoContratado` con el endpoint de período, el test nuevo y `CHANGELOG.md`; más la preparación de release en `pom.xml`, este `README.md` y `docs/README.md`) y el `pom.xml` real. Todo es aditivo: se suma un `GET` de lectura y no cambia ninguna URL, DTO ni respuesta existente ⇒ incremento **minor** de SemVer (`11.2.1` → `11.3.0`). El endpoint devuelve `CursoCargoContratadoEntity`, como las lecturas vigentes del mismo controlador. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`).

## Novedades 11.2.1 (verificado en código)
- **chore(deps)**: actualización de dependencias: Spring Boot 4.1.2, Spring Cloud 2025.1.4, Lombok 1.18.48, MySQL Connector/J 26.10.0, Guava 33.7.2-jre, Apache POI 6.0.0 (`poi` y `poi-ooxml`), springdoc-openapi 3.1.1, ModelMapper 3.2.8 y JaCoCo 0.8.15. Sin dependencias nuevas ni cambios de API: Kotlin, OpenPDF y json-path no cambian.
- **changed(configuration)**: `spring.cloud.consul.discovery.query-passing: true` en `bootstrap.yml`: el descubrimiento por Consul (Feign/LoadBalancer) resuelve sólo instancias con los checks en `passing`. Es opcional (default `false`), así que no obliga a redeploys coordinados.

> Basado en `git diff HEAD` (staged; HEAD `d1f9584b`; 2 archivos, +12/−10: `pom.xml` con diez versiones actualizadas y `bootstrap.yml` con `query-passing`) y el `pom.xml` real. Sin cambios de URL, contrato, DTO ni esquema ⇒ incremento **patch** de SemVer (`11.2.0` → `11.2.1`). Sin DDL y sin dependencias nuevas. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); `docs/dependencies.mmd` validado con `mmdc`.

## Novedades 11.2.0 (verificado en código)
- **feat(contable/ejercicio)**: Ejercicios (#408): alta del ejercicio siguiente (1 de marzo a último día de febrero, id `último + 1`, límite relativo al año actual con `Clock`), baja solo del último ejercicio de año futuro y sin movimientos, asientos ni referencias, y cambio de `bloqueado` y órdenes contables conservando el resto. Historial #404 en la misma transacción; `@Lock` sobre el último ejercicio o la fila editada.
- **changed(controller)**: `EjercicioController` es fachada de POST, PUT y DELETE del nuevo slice, con rechazos `409`/`404`/`400` en JSON (`codigo`). El PUT ya no reemplaza la entidad completa: nombre o fechas distintos responden `409`. `DELETE` inexistente responde `404`; POST y PUT ya no devuelven `created`/`updated`. Las lecturas no cambian.
- **fix**: `AsientoInflacionService` ya no puede reabrir un ejercicio bloqueado; `EjercicioBloqueadoException` ya se puede construir (el `{}` de `MessageFormat` lanzaba `IllegalArgumentException`).
- Reglas, errores y diferencias frente a VB6: [guía de Ejercicios](docs/gestion-ejercicios.md). Sin DDL nuevo; requiere el historial #404 existente.

## Novedades 11.1.0 (verificado en código)
- **feat(usuarios/usuario)**: login automático en el alta. `POST /usuario/usuario` (alias `/api/tesoreria/core/usuario/usuario`) acepta `UsuarioAltaRequest`: `login` deja de ser obligatorio y se genera como **primera letra del nombre + apellido** normalizados (`Juan Pérez` → `jperez`); ante colisión agrega letras del nombre (`juperez`, `juaperez`, `juanperez`) y después sufijos numéricos (`juanperez2`…), con tope de 15 caracteres (el largo de `usuario.login`). Si el payload trae `login` explícito **se respeta tal cual** (clientes previos sin `apellido` siguen funcionando) y el duplicado responde `409` en vez de `500`. Con `apellido` presente, `usuario.nombre` se persiste como `"<nombre> <apellido>"`; `apellido` no es columna.
- **feat(usuarios/usuario)**: `GET /usuario/login-sugerido/{nombre}/{apellido}` devuelve `{ "login": "..." }` con el primer login libre sin crear nada (`400` si nombre/apellido no aportan caracteres, `409` si todos los candidatos están tomados). `password` y `nombre` quedan como únicos campos obligatorios del alta; los flags que antes exigía `UsuarioRequest` pasan a ser opcionales y se persisten sólo si vienen.

> Basado en `git diff HEAD` (staged; HEAD `753e3fa8`; 19 archivos, +654/−7: 14 bajo `src/main` —6 nuevos, 8 modificados—, 4 bajo `src/test` —3 tests nuevos y `UsuarioControllerTest` ampliado— y `docs/hexagonal-usuario.mmd`) y el código real de `LoginGenerator`, `CreateUsuarioUseCaseImpl`, `SugerirLoginUseCaseImpl`, `UsuarioController`, `UsuarioAltaRequest`, `LoginSugeridoResponse`, `UsuarioDtoMapper` y `existsByLoginIgnoreCase` en `UsuarioRepository`/`JpaUsuarioRepository`/`JpaUsuarioRepositoryAdapter`. Todo es **aditivo** (endpoint nuevo; el alta conserva la URL y acepta los payloads previos con `login` explícito) ⇒ incremento **minor** de SemVer (`11.0.0` → `11.1.0`, `pom.xml`). Sin DDL (`apellido` no se persiste; el tope de 15 replica el largo que el javadoc de `LoginGenerator` declara para `usuario.login`, sin verificar contra la base) y sin dependencias nuevas. `CreateUsuarioUseCase` sólo lo consume `UsuarioService.add`, así que el legacy (`UsuarioLdapController` → `UsuarioLdapService`) no cambia. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); `docs/hexagonal-usuario.mmd` validado con `mmdc`. Fecha de release tomada del día en curso del entorno de trabajo (2026-10-22).

## Novedades 11.0.0 (verificado en código)
- **breaking(mail, notificacion)**: los seis endpoints de envío (`GET /chequera/sendChequera/...`, `GET /chequera/sendCuota/...`, `GET /chequera/notificaDeudor/{personaId}/{documentoId}`, `GET /notificacion/notifyDeudorChequera/...`, `POST /notificacion/deudorSuspendido` y `GET /notificacion/pagoProveedor/{proveedorMovimientoId}`) responden **`202 Accepted`** con `Solicitud de envío en proceso` en lugar de `200 OK` con `Envío de Correo Ok!!`: el envío pasó a ser asíncrono. URLs y cuerpo `String` no cambian; `GET /notificacion/notaDeudorChequera/...` sigue en `200` porque es vista previa síncrona. Los clientes que comparan `status == 200` o el texto exacto deben aceptar cualquier `2xx`. Es el motivo del **major**.
- **breaking(configuration)**: el topic `send-chequera` deja de llevar el header `__TypeId__` (`KafkaProducerConfig` con `JacksonJsonSerializer` y `setAddTypeInfo(false)`). El contrato del topic es el JSON del evento y el consumidor resuelve por tipo target, no por el FQCN `um.tesoreria.core.event.SendChequeraEvent`.
- **feat(mail)**: `CorreoEventPublisher` es el único punto de publicación: core deja de hablar SMTP. Topics nuevos `send-correo` (envelope `CorreoEvent` con `eventType=CORREO`, `version`, `eventId`, `occurredAt` y `CorreoPayload`: `remitente` lógico `CHEQUERA`/`RECIBO`/`NOTIFICACION`, `para`, `replyTo`, `asunto`, `cuerpo`, `html`, `referencia`) y `send-cuota` (`SendCuotaEvent` con sólo el `chequeraCuotaId`; el sender resuelve los datos y arma la plantilla). `sendChequera`, `sendCuota`, `notificaDeudor`, `notificaDeudorChequera`, `notifyDeudorSuspendido` y `notifyPagoProveedor` publican y devuelven `Solicitud de envío en proceso`, o `ERROR: Sin correos para ENVIAR` cuando no hay direcciones.
- **feat(notificacion)**: el resultado del envío vuelve por `notificacion-resultado` (`NotificacionResultadoEvent` + `NotificacionResultadoListener`, consumidor propio en `KafkaConsumerConfig` con backoff exponencial y `notificacion-resultado.DLT`) y **sólo entonces** se marca `persona_suspendido.notificado = 1`, con la referencia `PERSONA_SUSPENDIDO`. Antes la marca era optimista: un fallo de SMTP dejaba al alumno como notificado sin haber recibido nada.
- **changed(configuration)**: `spring-boot-starter-mail` se reemplaza por `jakarta.mail-api` (sólo lo usa `ToolService.mailValidate`) y se eliminan `spring.mail`, `app.mail` y el health indicator de mail de `bootstrap.yml` y de los yml de test. `app.testing` queda sin lectores (la redirección a una casilla fija desaparece; el destino lo arma el sender).
- **removed(legacy)**: `MailSender`, `MailSenderService`, `MailSenderRepository`, `MailSenderException` y `ChequeraClient` (Feign al sender): la tabla `mail_sender` y ese cliente quedan sin uso. También se versiona el `.mmd` nuevo del flujo y se corrige `AGENTS.md` (el sender ya no se llama por Feign).

> Basado en `git diff HEAD` de código (HEAD `6bdc31da`; 28 archivos, +715/−431: 20 bajo `src/main` —7 modificados, 8 nuevos, 5 eliminados, incluido `bootstrap.yml`—, 7 bajo `src/test` —4 tests nuevos, `KafkaConsumerConfigTest` ampliado y los dos `application*.yml` de test— y `pom.xml`) y el código real de `KafkaProducerConfig`/`KafkaConsumerConfig`, `CorreoEventPublisher`, los `event/`, `NotificacionResultadoListener`, `MailChequeraService`/`NotificacionService` y los controladores `facade/ChequeraController`/`facade/NotificacionController`. Cambio de contrato público (status `200` → `202`, mensaje de éxito) y del wire de un topic existente ⇒ incremento **major** de SemVer (`10.0.0` → `11.0.0`, `pom.xml`), criterio del repo para breaking (igual que `5.0.0`/`6.0.0`/`10.0.0`). Sin DDL (`persona_suspendido.notificado` ya existe) y sin dependencias nuevas. **Requiere desplegar el consumidor** de `send-correo`/`send-cuota`/`send-chequera` que publique `notificacion-resultado`: sin él los correos quedan publicados y no se envían. Verificación sin compilación ni tests por indicación del usuario (no se ejecutó `mvn`); `docs/sequence-notificacion-correo.mmd` y `docs/dependencies.mmd` validados con `mmdc`. Fecha de release tomada del día en curso del entorno de trabajo (2026-10-22).

## Novedades 10.0.0 (verificado en código)
- **breaking(mercadoPagoContext)**: se retira `GET /api/tesoreria/core/mercadoPagoContext/all/active/cuota/id` (`FindAllActiveChequeraCuotaUseCase` y `findAllByActivoOrderByMercadoPagoContextIdDesc`), sin consumidores conocidos (no hay referencias en este repo; el relevamiento de servicios y frontends es del autor del cambio). Es el único cambio incompatible y el que fija el **major**. `GET /api/tesoreria/core/mercadoPagoContext/all/active/to/change` sigue vivo pero queda `@Deprecated` y ahora descarta `chequeraCuotaId` nulos y duplicados (los contextos de reserva de vacante abortaban el barrido).
- **feat(mercadoPagoContext)**: `POST /api/tesoreria/core/mercadopago/renovaciones` (body opcional `RenovacionesCandidatosRequest`: `hoy`, `lookbackDias`, `reintentos`, `afterFecha`, `afterId`, `size` 1-500) devuelve contexto + cuota + `fechaVencimientoDestino`/`importeDestino`, sin el JSON de preferencia. Selección con Criteria API en `JpaMercadoPagoContextRepositoryCustomImpl`: contexto activo, cuota pendiente, un vencimiento posterior vigente, una fila por cuota (el contexto activo más reciente) y keyset por `(fechaVencimiento, mercadoPagoContextId)`. `VencimientoMercadoPagoResolver` centraliza la regla de qué vencimiento publicar.
- **feat(mercadoPagoContext)**: `PATCH /api/tesoreria/core/mercadopago/updateContext/{id}/preferencia` escribe **sólo** `fechaVencimiento`, `importe`, `initPoint`, `preferenceId`, `preference`, `changed` y `lastVencimientoUpdated` (evita el *lost update* del `PUT` completo sobre `status`/`importePagado`), y `POST /api/tesoreria/core/mercadopago/sanitize/activeContexts` desactiva duplicados por cuota conservando el de mayor id, con `dryRun` por defecto. La misma sanitización corre **online** en `FindActiveByChequeraCuotaIdUseCaseImpl` (no borra filas: un pago tardío se sigue registrando porque el webhook resuelve el contexto por id).
- **fix(configuration, listener)**: `PaymentEventListener` ya no se traga las excepciones (antes el offset se commiteaba y el evento se perdía). `KafkaConsumerConfig` reintenta con backoff exponencial (1 s × 2, 5 intentos) y deriva a `payment-processed.DLT`; un JSON inválido va directo al DLT; `KafkaProducerConfig` agrega `dltKafkaTemplate` (`byte[]`) para republicar el record crudo sin base64.
- **fix(service/facade)**: `PagoService.registraPagoMP` refuerza la idempotencia por `idMercadoPago` (antes un pre-check con `try/catch`): `@Transactional`, validación de `idMercadoPago` presente, búsqueda del pago existente y respaldo con el índice único `uk_chequera_pago_id_mp`; un pago **distinto** sobre una cuota ya pagada se registra igual con `WARN` (doble pago real → reversa). `ProcessPaymentEventUseCaseImpl` extrae `aplicarDatosDelPago`, descarta eventos desordenados con `dateLastUpdated` anterior al aplicado y deja explícito que la idempotencia vive en los efectos, no en el `paymentId` (un refund/chargeback se sigue persistiendo).
- **feat(umhub/reservaVacante)**: claim de la notificación de pago con `SELECT ... FOR UPDATE` y `POST /api/tesoreria/core/umhub/reservaVacante/{id}/notificacion/claim|release`; `updateNotificacionPago` persiste sólo el flag.
- **docs**: `docs/sql/V415__uk_chequera_pago_id_mp.sql`, `docs/sql/V416__reserva_vacante_notificacion_pago.sql` y `docs/sql/V417__mercado_pago_context_date_last_updated.sql` (idempotentes, con detección previa y rollback). **Aplicarlos antes de desplegar**: con `ddl-auto: none` la aplicación no crea esas columnas/índices. El índice `idx_activo_fecha_vencimiento` (barrido de 50 s a 0,14 s) se aplicó a mano en desarrollo y no tiene script en el repo.

> Basado en `git diff HEAD` (HEAD `bcaba9a0`; 62 archivos de código, tests y SQL, +2093/−111) y el código real de los slices `mercadoPagoContext`, `umhub/reservaVacante`, `chequera/chequeraPago`, `configuration/`, `listener/PaymentEventListener`, `service/facade/PagoService` y `service/facade/MercadoPagoCoreService`. Retiro de una URL expuesta ⇒ incremento **major** de SemVer (`9.7.0` → `10.0.0`, `pom.xml`), criterio del repo para breaking (igual que `5.0.0`/`6.0.0`); el resto es aditivo. Sin dependencias nuevas. Verificación sin compilación ni tests por indicación del usuario; los `.mmd` de `mercadoPagoContext`, `reservaVacante` y `sequence-mercadopago-to-change` se actualizaron y validaron con Mermaid CLI.

## Novedades 9.7.0 (verificado en código)
- **feat(contable/cuenta)**: Plan de Cuentas (#407): jerarquía de once dígitos validada en servidor; alta, integradoras e historial #404 en una transacción. Edición parcial con `null` = conservar y sede `0` = sin sede (`NULL`). Baja rechazada si hay hijas, movimientos en el rango o referencias protegidas por FK, con `409` y cuerpo JSON para VB6.
- **feat(contable/cuenta)**: Consulta aditiva `GET /cuenta/sede/{geograficaId}/grado/{grado}` y alias largo `/api/tesoreria/core/cuenta/...`, con coincidencia exacta de sede y grado y orden por número.
- **fix(contable/cuenta)**: Recálculo sobre entidades gestionadas, sin `saveAll`/merge: no vuelve a insertar cuentas borradas durante el balance. La limpieza de nombres con `\r\n` se conserva mediante una actualización de entidades gestionadas.
- Compatibilidad y datos detectados en dev: [guía del Plan de Cuentas](docs/gestion-plan-cuentas.md). Sin DDL nuevo; requiere el historial #404 existente.

## Novedades 9.6.3 (verificado en código)
- **fix(compras/pedidos)**: `compra_pedido_item.referencia_web` pasa de `varchar(500)` a **`TEXT`** (`CompraPedidoItemEntity` con `@Column(length = 65535)`, igual que `especificaciones` en la misma entidad y `necesidad` en `CompraPedidoEntity`). Las URLs de referencia de marketplaces/buscadores con parámetros de seguimiento superan con facilidad los 500 caracteres, así que el valor quedaba limitado en la base (y con `sql_mode` estricto se rechaza con `Data too long for column 'referencia_web'`). Sin cambios de URL, DTOs ni contrato (`String referenciaWeb` en `CompraPedidoItemRequest`/`CompraPedidoItemResponse`).
- **docs**: `docs/sql/V414__compras_referencia_web_text.sql` (idempotente, `ddl-auto: none`): agrega la columna como `TEXT` si no existe o la migra desde `varchar`, vía `information_schema.COLUMNS` + `PREPARE`/`EXECUTE`. **Aplicarlo antes de desplegar**: sin el DDL la base mantiene el tope de 500.

> Basado en `git diff HEAD` (2 archivos: `CompraPedidoItemEntity.java` +1/−1 y `docs/sql/V414__compras_referencia_web_text.sql` nuevo, +23 líneas) y el código real del slice (`CompraPedidoItemEntity`, `CompraPedidoItemEntity.especificaciones` con `length = 65535`, `CompraPedidoEntity.necesidad`, DTOs sin `@Size`, mappers y `PedidoItemsPendientesJdbcAdapter`). Fix de capacidad de una columna existente, sin cambios de API pública ⇒ incremento **patch** de SemVer (`9.6.2` → `9.6.3`, `pom.xml`). Sin dependencias nuevas. Cambio de esquema (`V414`) que requiere aplicarse antes de desplegar. Ningún diagrama cambia (la estructura del slice es la misma). Verificación sin compilación ni tests por indicación del usuario; el DDL no se ejecutó contra la base.

## Novedades 9.6.2 (verificado en código)
- **fix(configuration)**: El consumidor de `payment-processed` deserializa por **tipo target** y ya no depende del header `__TypeId__`: `KafkaConsumerConfig` usa `new JacksonJsonDeserializer<>(PaymentProcessedEvent.class, objectMapper, false)`. Se elimina el `DefaultJacksonJavaTypeMapper` con el mapping fijo del FQN `um.tesoreria.mercadopago.service.domain.event.PaymentProcessedEvent`, que hacía fallar el consumo cuando el productor publicaba otro nombre de clase (p. ej. el paquete nuevo `um.tesoreria.mercadopago.domain.event`): el valor llegaba nulo y el pago no se imputaba (`PaymentEventListener` sólo lo logueaba; los dos reintentos del `DefaultErrorHandler` no aplican a un valor ya nulo). De paso, al ignorar headers de tipo desaparece la deserialización arbitraria por `__TypeId__`.
- **changed(configuration)**: `consumerFactory()` y `kafkaListenerContainerFactory()` se tipan con `PaymentProcessedEvent` (antes `Object`). Sin cambios de topic, grupo, reintentos, rutas, contratos REST ni esquema; `KafkaProducerConfig` no se toca.
- **test(configuration)**: `KafkaConsumerConfigTest` cubre JSON sin headers, `__TypeId__` del productor actual y de un paquete inexistente (ignorados), campos nuevos tolerados y la construcción del container factory.

> Basado en `git diff HEAD` (2 archivos, +120/−15 líneas: `KafkaConsumerConfig.java` y `KafkaConsumerConfigTest.java` nuevo) y el código real de `KafkaConsumerConfig`, `PaymentEventListener` (`@KafkaListener` sobre `payment-processed`) y `PaymentProcessedEvent`. Fix interno sin cambio de API pública ⇒ incremento **patch** de SemVer (`9.6.1` → `9.6.2`, `pom.xml`). Sin dependencias nuevas. Verificación sin compilación por indicación del usuario; la firma del constructor de `JacksonJsonDeserializer` se comprobó con `javap` sobre `spring-kafka-4.1.1.jar`.

## Novedades 9.6.1 (verificado en código)
- **chore(ci)**: El job `deploy` de `.github/workflows/deploy-staging.yml` **despliega a dos ambientes** con el mismo push a `staging`, mediante una matriz (`environment: [staging, staging-new]`, `fail-fast: false`): cada leg corre en el runner self-hosted etiquetado con ese ambiente (`runs-on: [self-hosted, linux, "${{ matrix.environment }}"]`) y usa el environment de GitHub homónimo (`environment.name: ${{ matrix.environment }}`), con el ambiente en el nombre del job (`Deploy staging service (${{ matrix.environment }})`). Un fallo en un ambiente no cancela el otro; `verify`, la publicación de la imagen y el script de despliegue no cambian.
- **docs**: `docs/README.md` sólo actualiza el encabezado de versión; `docs/deployment.mmd` no cambia porque no enumera ambientes ni runners.

> Basado en `git diff HEAD` (1 archivo, `.github/workflows/deploy-staging.yml`, +7/−3 líneas) y el workflow completo. Los cambios son internos de CI/CD y no modifican contratos, rutas, campos ni comportamiento de la API: incremento **patch** de SemVer (`9.6.0` → `9.6.1`, `pom.xml`), mismo criterio que `4.1.1`. Sin dependencias nuevas ni cambios de esquema. Verificación sin compilación por indicación del usuario (el cambio no toca código Java).

## Novedades 9.6.0 (verificado en código)
- **feat(chequera/estadoChequera)**: `GET /api/tesoreria/core/chequera/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}` suma dos campos **aditivos**: `estado` en cada cuota (enum serializado como string: `BAJA`, `COMPENSADA`, `PAGADA`, `A_DEFINIR`, `VENCIDA`, `PENDIENTE`) y `deuda` en cada producto (`total - pagado`, con el mismo criterio null -> 0 de `chequera_total`). El `estado` se evalúa en ese orden y gana la primera regla que se cumple; "hoy" es el día calendario de `America/Argentina/Buenos_Aires` (no UTC) y se compara contra el día de `primerVencimiento`. Así `report-service` (PDF) y el frontend muestran lo mismo: los cálculos viven en el backend.
- **changed(chequera/estadoChequera)**: el endpoint lo consumen ahora `report-service` **y** el frontend. Ningún campo existente cambia de orden ni de significado; los consumidores que no conocen los campos nuevos los ignoran. No se tocan `chequera/cuotas/pagos` ni `chequeraCuota/deuda` (los usa el sistema legacy).
- **feat(configuration)**: Bean `Clock` (zona `America/Argentina/Buenos_Aires`) en `TesoreriaConfiguration`, inyectado por constructor en `GetEstadoChequeraUseCaseImpl` para probar el borde de las 21 a 24 h.
- **docs**: `docs/hexagonal-estadoChequera.mmd` con `EstadoCuota`, `CuotaEstado.estado` y `ProductoEstado.deuda`.

> Basado en el diff de la rama contra `origin/develop` y el código real de `GetEstadoChequeraUseCaseImpl` (`estadoCuota`), `EstadoCuota`, `CuotaEstado`, `ProductoEstado` y sus Response/mapper. Todo es **aditivo** (campos nuevos al final de los records; ningún contrato existente cambia): incremento **minor** de SemVer (`9.5.1` → `9.6.0`, `pom.xml`). Sin dependencias ni cambios de esquema. Verificación: `mvn -B test` verde y prueba en vivo contra la base de desarrollo en dos chequeras reales (28 cuotas): `estado` coincide con un cálculo independiente sobre las filas de `chequera_cuota` y `deuda = total - pagado` en todos los productos. Sin probar aún contra `report-service` ni el frontend.

## Novedades 9.5.1 (verificado en código)
- **fix(chequera/chequeraSerie)**: `ChequeraSerieMapper.toEstadoUsuarioDomain` **propaga `hpum`** de la entidad al dominio (`null ⇒ (byte) 0`). Ese mapper —sólo usado por `GET /chequeraserie/usuario/{userId}/lectivo/{lectivoId}` y `GET .../lectivo/{lectivoId}/asignaciones`, alias `/api/tesoreria/core/chequeraSerie/...`— no mapeaba `hpum`, así que la insignia `hpum` de `ChequeraEstadoUsuarioResponse` quedaba en `false` aunque `chequera_serie.hpum` fuera 1 (el campo se agregó a la respuesta en `9.5.0` y el otro mapper del slice, `toDomainModel`, ya lo mapeaba). Sin cambios de URL, contrato ni campos.
- **test(chequera/chequeraSerie)**: Nueva `ChequeraSerieMapperTest`: `hpum = 1` ⇒ `1`, `hpum = 0` ⇒ `0`, `hpum` nulo ⇒ `0` y entidad nula ⇒ `null`.

> Basado en `git diff HEAD` (2 archivos, +79/−0 líneas: 1 en `ChequeraSerieMapper`, 78 en `ChequeraSerieMapperTest`) y el código real de `ChequeraSerieMapper.toEstadoUsuarioDomain` (línea `hpum` agregada), `JpaChequeraSerieRepositoryAdapter` (los cuatro usos del mapper y su consumidor `ChequerasPorUsuarioService`/`ChequerasPorUsuarioAsignadasService`) y `ChequeraEstadoUsuarioResponse.from` (`getHpum() != null && getHpum() != 0`). Fix correctivo sobre endpoints existentes, sin cambio de URL, contrato, campos ni esquema ⇒ incremento **patch** de SemVer (`9.5.0` → `9.5.1`, `pom.xml`). Sin dependencias nuevas. Verificación sin compilación por indicación del usuario; `docs/hexagonal-chequeraSerie.mmd` validado con `mmdc`.

## Novedades 9.5.0 (verificado en código)
- **feat(chequera/chequeraSerie)**: El contrato `ChequeraEstadoUsuarioResponse` —respuesta de las chequeras por usuario (`GET /chequeraserie/usuario/{userId}/lectivo/{lectivoId}` y `.../lectivo/{lectivoId}/asignaciones`, alias `/api/tesoreria/core/chequeraSerie/...`)— incorpora el campo aditivo `hpum` (`boolean`): `true` cuando `chequera_serie.hpum` no es nulo ni 0. Se deriva en `ChequeraEstadoUsuarioResponse.from(ChequeraSerie)` con el mismo criterio que el `hpum` de `EstadoChequeraResponse` (`getHpum() != null && getHpum() != 0`). Aditivo: no cambia ninguna URL ni campo existente.
- **chore(repo)**: integración de `graphify` (grafo de conocimiento del repositorio para agentes): `.opencode/plugins/graphify.js`, `.gitattributes` (`graphify-out/graph.json merge=graphify`), `/graphify-out/` en `.gitignore` y sección "graphify" en `AGENTS.md`. Sin impacto en el servicio.

> Basado en `git diff HEAD` (6 archivos, +84/−0 líneas) y el código real de `ChequeraEstadoUsuarioResponse` (`hpum` con `@Schema` y su derivación en `from`), `ChequeraSerieController.findAllByUsuario`/`findAllByUsuarioAsignaciones` y `ChequeraSerieUsuarioControllerTest`. Un campo aditivo en la respuesta de endpoints existentes (sin cambio de URL ni de campo previo) ⇒ incremento **minor** de SemVer (`9.4.0` → `9.5.0`, `pom.xml`). Sin dependencias nuevas ni cambios de esquema. Verificación sin compilación por indicación del usuario; `docs/hexagonal-chequeraSerie.mmd` validado con `mmdc`.

## Novedades 9.4.0 (verificado en código)
- **feat(chequera/politicaArancelaria)**: **Sanitización de importes por arancel parcial** en el recálculo de cuota. Nuevo puerto de entrada `SanitizeChequeraCuotaArancelUseCase` (`SanitizeChequeraCuotaArancelUseCaseImpl`): resuelve el `arancelTipoId` (de la cuota o de la serie) y el porcentaje de `arancel_porcentaje` por `(arancelTipoId, productoId)` (sin fila ⇒ factor 100%), sanea `importe1/2/3 = importeN_original × porcentaje / 100` (escala 4, `HALF_UP`) y diagnostica la base contra `lectivo_cuota`. El método de dominio puro `ChequeraCuota.aplicarPorcentajeArancel(BigDecimal)` es idempotente y no toca `importeN_original` ni los vencimientos.
- **changed(chequera/politicaArancelaria)**: el `GET /api/tesoreria/core/politicaArancelaria/recalculate/cuota/...` **ahora sanea y persiste** la cuota en revisión y la de referencia (sólo si el cálculo no correspondía; nunca cuotas `pagado`/`baja`/`compensada`/`manual` ni sintéticas). El recálculo (`importe3`/`vencimiento3`) sigue **sin persistirse** y sólo se devuelve en la respuesta; la URL y el contrato de `PoliticaArancelariaResponse` no cambian. `PoliticaArancelariaService` pasa a `@Transactional`.

> Basado en `git diff HEAD` (10 archivos: 3 modificados + 7 nuevos, +1485 líneas) y el código real: `ChequeraCuota.aplicarPorcentajeArancel`/`calcularImporteArancel`, el puerto `SanitizeChequeraCuotaArancelUseCase.sanitize(ChequeraCuota, Integer, Integer)`, `SanitizeChequeraCuotaArancelUseCaseImpl` (`ArancelPorcentajeService.findByUnique`, diagnóstico `compararBase` contra `LectivoCuotaService.findByUniqueKey`, log `warn` de corrección), `RecalculateCuotaByUniqueIndexUseCaseImpl` (`sanitize`/`persistirSiCorregida`/`esPersistible` con las guardas y composición de `ChequeraSerieService.findByUnique`) y `PoliticaArancelariaService` (`@Transactional`). Composición cross-slice en la capa de aplicación, conforme al patrón del subdominio `chequera`. Cambio de comportamiento de un endpoint público (antes de sólo lectura) ⇒ incremento **minor** de SemVer (`9.3.0` → `9.4.0`, `pom.xml`). Sin dependencias nuevas ni cambios de esquema. Verificación documentada en `docs/plan-sanitizacion-arancel-parcial-v2.md` §15 (`mvn -B verify` verde, 924 tests, 0 fallos + prueba end-to-end: `importe3 = 190000`, cuotas 1 y 8 saneadas, `importeN_original` intactos, recálculo no persistido, idempotente).

## Novedades 9.3.0 (verificado en código)
- **feat(compras/pedidos)**: **Recepción y conformidad (etapa 9) — entrega contra la Orden de Compra**. Nuevo slice `compraRecepcion` bajo `compras/pedidos` en `/api/tesoreria/core/compraRecepcion`: `GET`, `POST /search`, `GET /{id}`, `GET /pendientes` (OCs del ejercicio con saldo pendiente), `GET /por-formalizacion/{compraFormalizacionId}` (recepciones y saldos), `POST` (registra una entrega, número propio `RC-AAAA-NNNNNN`) y `POST /formalizacion/{id}/cerrar` (cierre manual con motivo obligatorio). Cada entrega guarda su **cabecera** (`compra_recepcion`: fecha, remito, resultado, patrimonio, observación, usuario) y su **detalle por ítem** (`compra_recepcion_item`: cantidad recibida y resultado contra `compra_formalizacion_item`); el **saldo es derivado** (contratado − cubierto) y nunca se persiste.
- **feat(compras/pedidos)**: Estados nuevos `CompraPedidoEstado.RECEPCION_PARCIAL` y `RECEPCIONADO`, con las transiciones `CompraPedido.marcarRecepcionParcial`/`marcarRecepcionado` y casos de uso `MarcarRecepcionParcialCompraPedidoUseCase`/`MarcarRecepcionadoCompraPedidoUseCase`. Al registrar una entrega, los pedidos cubiertos avanzan a `RECEPCION_PARCIAL` (queda saldo) o `RECEPCIONADO` (contratado cubierto o cierre manual), con registro en el historial del pedido; ambos son idempotentes y **no retroceden** un pedido ya recepcionado.
- **feat(compras/pedidos)**: El **resultado general** de la recepción se deriva del peor resultado por ítem (`NO_CONFORME` > `CON_OBSERVACIONES` > `CONFORME`) y una cantidad `NO_CONFORME` **no cubre** el saldo contratado (queda pendiente de reposición); la cantidad recibida no puede superar el saldo del ítem. La intervención de Patrimonio (`INTERVENIDO`/`NO_CORRESPONDE`/`PENDIENTE`) es sólo registro, sin bloqueo ni alta patrimonial.
- **docs**: `docs/sql/V413__compras_recepcion.sql` (idempotente) con el DDL de `compra_recepcion_secuencia`/`compra_recepcion`/`compra_recepcion_item` y el seed de la clave `compras.recepcionar`; nuevo diagrama `hexagonal-compraRecepcion.mmd` y `hexagonal-compraPedido` a v9.3.0.

> Basado en `git diff HEAD` (57 archivos: 5 modificados + 52 nuevos, +3146 líneas) del slice `compraRecepcion` y de los casos de uso de recepción de `compraPedido`, y el código real del slice (`CompraRecepcionController`/`CompraRecepcionService`/`CompraRecepcion`/`CompraRecepcionItem`/`CompraRecepcionResultado`/`CompraRecepcionPatrimonio`/`CompraRecepcionPendiente`/`CompraRecepcionPendienteItem`/`CalculadoraSaldosRecepcion`, puertos de entrada `Create`/`GetById`/`List` y de salida `CompraRecepcionRepository`/`CompraRecepcionSecuenciaPort`/`CompraRecepcionPedidoPort`, adaptadores `JpaCompraRecepcionRepositoryAdapter`/`CompraRecepcionSecuenciaJdbcAdapter`/`CompraRecepcionPedidoJdbcAdapter`), los cambios de `compraPedido` (`CompraPedido.marcarRecepcionParcial`/`marcarRecepcionado`, `CompraPedidoEstado.RECEPCION_PARCIAL`/`RECEPCIONADO`, `MarcarRecepcionParcialCompraPedidoUseCase`/`MarcarRecepcionadoCompraPedidoUseCase`, `CompraPedidoService.marcarRecepcionParcial`/`marcarRecepcionado`) y el script `docs/sql/V413__compras_recepcion.sql`. La composición cross-slice se hace en la capa de aplicación (`CompraRecepcionService` compone `CompraFormalizacionService` y `CompraPedidoService`) conforme al patrón del subdominio `pedidos`. Todo es **aditivo** (slice, endpoints, estados, tablas y clave de permiso nuevos; ningún contrato REST, URL ni campo existente modificado: los enums `CompraPedidoEstado` se persisten como texto, así que los valores nuevos no rompen los datos existentes): incremento **minor** de SemVer (`9.2.0` → `9.3.0`, `pom.xml`). Sin dependencias nuevas. Cambios de esquema (`ddl-auto: none`, esquema externo): tablas `compra_recepcion_secuencia`, `compra_recepcion` y `compra_recepcion_item` (`V413`) — **requiere aplicarlas** antes de desplegar. Verificación: `mvn -B verify` **verde** (873 tests, gates JaCoCo) y **prueba en vivo** contra la base de desarrollo (entrega parcial → `RECEPCION_PARCIAL`, exceso rechazado con `400`, entrega complementaria → `RECEPCIONADO`, cierre manual `204` y fachada `200`/`403`/`401`).

## Novedades 9.2.1 (verificado en código)
- **refactor(compras/articulo, ubicacionArticulo)**: acceso a datos en JPA estándar, sin SQL nativo ni `@Query`. Bloqueos con `@Lock(PESSIMISTIC_WRITE)` en métodos derivados; conteos de referencias con entidades de solo lectura del slice; baja de vínculos con `deleteAllByIdInBatch` e id del vínculo por proyección. La traducción de errores usa las excepciones de Spring y el nombre de restricción en lugar de códigos de MySQL (salvo el texto que la columna latin1 no admite, aislado).
- **config**: dialecto `MySQL57Dialect` (subclase de `MySQLDialect`) en `bootstrap.yml`: genera `FOR UPDATE` en lugar de `FOR UPDATE OF <alias>`, que MySQL 5.7 rechaza.

> Basado en `git diff origin/develop` y el código real de los adaptadores de ambos slices y de `MySQL57Dialect`. Sin cambios de API (mismas rutas, campos, códigos y cuerpos de error): incremento **patch** (`9.2.0` → `9.2.1`, `pom.xml`). Sin dependencias nuevas ni cambios de esquema. Verificado con `mvn test` y con IT/E2E corridas a mano contra la base de desarrollo.

## Novedades 9.2.0 (verificado en código)
- **feat(compras/pedidos)**: **Formalización (etapa 8) — Orden de Compra**. Nuevo slice `compraFormalizacion` bajo `compras/pedidos` en `/api/tesoreria/core/compraFormalizacion`: `GET`, `POST /search`, `GET /{id}`, `GET /pendientes` (adjudicaciones sin OC) y `GET /por-cotizacion/{compraCotizacionId}`; el alta `POST` **formaliza** la adjudicación (una sola OC por adjudicación, `UNIQUE compra_adjudicacion_id`, idempotente), snapshoteando proveedor, moneda, monto y condiciones (pago/entrega/garantía) de la oferta adjudicada —editables al formalizar— más su **detalle de ítems** (`compra_formalizacion_item`, con trazabilidad al proceso/ítem del pedido y precio/marca de la oferta). Numeración propia `OC-AAAA-NNNNNN` (`LAST_INSERT_ID`) y `numeroExterno` opcional.
- **feat(compras/pedidos)**: Estados nuevos `CompraCotizacionEstado.FORMALIZADA` y `CompraPedidoEstado.FORMALIZADO` con sus transiciones (`CompraCotizacion.formalizar`, `CompraPedido.marcarFormalizado`) y casos de uso (`FormalizarCompraCotizacionUseCase`, `MarcarFormalizadoCompraPedidoUseCase`). Al formalizar, el proceso pasa a `FORMALIZADA` y los pedidos cubiertos a `FORMALIZADO` (gate de la recepción), con registro en el historial del pedido; `marcarFormalizado` es idempotente y sólo avanza desde `ADJUDICADO`.
- **docs**: `docs/sql/V412__compras_formalizacion.sql` (idempotente) con el DDL de `compra_formalizacion_secuencia`/`compra_formalizacion`/`compra_formalizacion_item` y el seed de la clave `compras.formalizar`; nuevo diagrama `hexagonal-compraFormalizacion.mmd` y `hexagonal-compraCotizacion`/`hexagonal-compraPedido` a v9.2.0.

> Basado en `git diff HEAD` (57 archivos, +2484/−5) y el código real del slice `compraFormalizacion` y de los cambios de `compraCotizacion`/`compraPedido`. Todo es **aditivo** (slice, endpoints, estados, tablas y clave de permiso nuevos; ningún contrato REST, URL ni campo existente modificado: los enums se persisten como texto): incremento **minor** (`9.1.0` → `9.2.0`, `pom.xml`). Sin dependencias nuevas. **Requiere** aplicar `V412` (tablas `compra_formalizacion_secuencia`, `compra_formalizacion` y `compra_formalizacion_item`) antes de desplegar. Verificación sin compilación por indicación del usuario.

## Novedades 9.1.0 (verificado en código)
- **feat(compras/pedidos)**: **Circuito de cotizaciones** (etapas 6 y 7). Dos slices nuevos bajo `compras/pedidos`:
  - `compraCotizacionTramo` (`/api/tesoreria/core/compraCotizacionTramo`): CRUD de tramos de cotizaciones mínimas por monto, con `topeMultiplico` (múltiplo de la referencia del ejercicio; nulo = tramo sin tope), `cantidadMinima`, `GET /minimo?ejercicioId=&monto=` (`409 COTIZACIONES_NO_CONFIGURADAS` si no se puede resolver) y validación de negocio (cantidad 1–10, topes únicos, a lo sumo un tramo abierto).
  - `compraCotizacion` (`/api/tesoreria/core/compraCotizacion`): proceso de cotización con ítems combinados de varios pedidos, documento por proveedor, `POST /search`, `GET /pendientes`, `POST /{id}/enviar` (reserva `SC-AAAA-NNNNNN` y valida el mínimo o la excepción), `POST /{id}/anular`, respuestas por proveedor (`/{id}/proveedores/{cpId}/respuesta` y `.../no-cotiza`), `GET /{id}/comparacion`, `POST /{id}/recomendar`, `POST /{id}/cerrar` y la bandeja transversal `GET /proveedores-pendientes`.
  - **Adjudicación por monto** (etapa 7): `POST /{id}/adjudicar` (decisión `ADJUDICADA`/`DEVUELTA_A_COMPRAS`/`NO_ADJUDICADA`) y `GET /{id}/adjudicacion` (registro histórico con `limiteAplicado`); el límite lo valida la fachada `tesoreria-compras` (fail-closed).
- **feat(compras/pedidos/compraPedido)**: Estados nuevos del pedido `EN_COTIZACION`, `PENDIENTE_ADJUDICACION` y `ADJUDICADO`, campo aditivo `cantidadCotizacionesMinima` (snapshot al estimar) en el dominio, la entidad y `CompraPedidoResponse`, y nuevo `GET /api/tesoreria/core/compraPedido/{id}/cotizaciones-minimas`. Al estimar, el mínimo se resuelve **best-effort** (si falta la configuración, el pedido igual se estima).
- **docs**: Scripts `docs/sql/V409__compras_cotizacion_tramos.sql` (tramos + columna `compra_pedido.cantidad_cotizaciones_minima` + clave `compras.cotizaciones.configurar`), `V410__compras_cotizaciones.sql` (tablas del proceso + claves `compras.cotizaciones.gestionar`/`compras.cotizaciones.excepcion`) y `V411__compras_adjudicacion.sql` (`compra_adjudicacion` + ensanche de `compra_cotizacion.estado` + clave `compras.adjudicacion.autorizar`); nuevos diagramas `hexagonal-compraCotizacion` y `hexagonal-compraCotizacionTramo`, y `hexagonal-compraPedido` a v9.1.0.

> Basado en `git diff HEAD` (137 archivos, +5937/−19) y el código real de los slices `compraCotizacion`/`compraCotizacionTramo` y de `compraPedido`. Todo es **aditivo** (slices, endpoints, estados, tablas, columnas y claves de permiso nuevos; ningún contrato REST, URL ni campo obligatorio existente modificado: `CompraPedidoResponse` sólo suma `cantidadCotizacionesMinima` y los estados del enum se persisten como texto): incremento **minor** (`9.0.0` → `9.1.0`, `pom.xml`). Sin dependencias nuevas. **Requiere** aplicar `V409`/`V410`/`V411` (tablas de tramos, del proceso de cotización y `compra_adjudicacion`, columna `compra_pedido.cantidad_cotizaciones_minima` y ensanche de `compra_cotizacion.estado` a `varchar(100)`) antes de desplegar. Verificación sin compilación por indicación del usuario.

## Novedades 9.0.0 (verificado en código)
- **breaking(compras)**: Se eliminan los `@RequestParam` de los endpoints del proceso de compras: lo requerido pasa a `@PathVariable` y la paginación/opcionales a cuerpo de `POST`. `articulo` `GET /articulo/tipo/{tipo}/page?page&size` → `POST /articulo/tipo/{tipo}/page` (cuerpo `PageRequest`); `proveedor` `GET /proveedor/page?page&size` → `POST /proveedor/page`; `compraPedido` `GET /compraPedido?<filtros>` → `GET /compraPedido` sin parámetros (los filtros viven en `POST /compraPedido/search`) y `POST /{id}/enviar?usuarioId=` → cuerpo `EnviarCompraPedidoRequest`. Además `aprobar` deja el pedido en `EN_REVISION_COMPRAS` (antes `ENVIADO`, conservado como deprecado para leer datos previos). Cambios incompatibles de API pública.
- **feat(compras/pedidos)**: Autorización previa por monto. Nuevos slices `compraReferencia` (`GET`/`PUT /api/tesoreria/core/compraReferencia/{ejercicioId}`), `compraAutoridadPerfil` (CRUD en `/api/tesoreria/core/compraAutoridadPerfil`, `multiplico` nulo = ilimitado) y `compraAutoridadUsuario` (`/api/tesoreria/core/compraAutoridadUsuario`, con `GET /limite/{usuarioId}/{ejercicioId}` que resuelve `MAX(multiplico) × referencia`). Nuevas operaciones de `compraPedido`: `POST /{id}/estimar`, `POST /{id}/autorizarPresupuesto` y `POST /{id}/rechazarPresupuesto`, con los estados `EN_REVISION_COMPRAS`/`PENDIENTE_AUTORIZACION_PRESUPUESTO`/`AUTORIZADO_PRESUPUESTO`. El límite por monto **no** se valida en `core`: lo resuelve la fachada `tesoreria-compras` (fail-closed) contra el perfil de autoridad.
- **feat(usuarios/usuario, auth)**: Administración de usuarios: `GET /usuario/searchTodos[/{texto}]` (padrón con inactivos), `GET /usuario/usuario/id/{userId}`, `PUT /usuario/usuario/{userId}/configuracion` (datos y flags sin tocar login ni clave), `PUT /usuario/usuario/{userId}/activo/{valor}` (habilitar/deshabilitar) y `PUT /usuario/usuario/{userId}/password` (reset de clave de administración). Cambio de clave forzado con la columna `debe_cambiar_clave`: el reset la marca en 1, `UsuarioResponse`/`LoginResponse` la exponen y `change-password` la limpia.
- **docs**: Scripts `docs/sql/V406__compras_gastos_proveedores.sql` (claves de permisos de Gastos/Proveedores), `V407__compras_presupuesto.sql` (DDL de las tres tablas + seed de `compras.estimar`/`compras.presupuesto.autorizar` + migración `ENVIADO → EN_REVISION_COMPRAS` + ensanche de `estado`) y `V408__usuario_debe_cambiar_clave.sql`; nuevos diagramas `hexagonal-compraReferencia`, `hexagonal-compraAutoridadPerfil` y `hexagonal-compraAutoridadUsuario`, y `hexagonal-compraPedido`/`hexagonal-usuario` a v9.0.0.

> Basado en `git diff --cached` (133 archivos, +4247/−35) y el código real de `ArticuloController`, `ProveedorController`, `CompraPedidoController`/`CompraPedidoService`/`CompraPedidoEstado`, los slices `compraReferencia`/`compraAutoridadPerfil`/`compraAutoridadUsuario` y los cambios de `debeCambiarClave`. El cambio de método/URL/parámetros y el nuevo estado de `aprobar` son incompatibles con la API pública: incremento **major** (`8.0.0` → `9.0.0`, `pom.xml`). Sin dependencias nuevas. **Requiere** aplicar `V406`/`V407`/`V408` (tablas `compra_referencia`/`compra_autoridad_perfil`/`compra_autoridad_usuario`, columna `usuario.debe_cambiar_clave` y ensanche de `estado` a `varchar(100)`) antes de desplegar. Verificación sin compilación por indicación del usuario.

## Novedades 8.0.0 (verificado en código)
- **breaking(compras/articulo, ubicacionArticulo)**: Gastos: ubicación y baja segura (#405, sub-issue de #403). Las escrituras de artículo y de su asignación de ubicación y cuenta validan en Java y responden errores `ProblemDetail` con `codigo` y `campo`. El alta nunca sobrescribe (id existente → `409`), el `PUT` trata los campos nulos como "sin cambios", y `DELETE /articulo/{id}` responde `409` con `referencias [{tabla, cantidad}]` si alguna entrega o línea de factura usa el artículo (las facturas no tienen FK) o borra el artículo con sus vínculos si está libre. Cada escritura queda en el historial #404. **Requiere la tabla `gestion_escritura_historial`** (hoy solo en desarrollo). Migración para consumidores en `CHANGELOG.md`; guía en `docs/gestion-articulo-ubicacion.md`.
- **feat(dependencias/ubicacion)**: Nuevo puerto público `GetUbicacionByIdUseCase`.
- **test**: `ArticuloDevDbIT` y `UbicacionArticuloDevDbIT` contra la base de desarrollo con tablas `TEMPORARY`; E2E a pedido contra dev (`GastosDevE2E` por HTTP, `GastosConcurrenciaDevE2E` con dos conexiones reales).

## Novedades 7.0.0 (verificado en código)
- **breaking(compras/pedidos/compraPedido)**: El pedido de compra cambia de contrato público. `POST /{id}/autorizar` pasa a `POST /{id}/aprobar` (la URL vieja responde **404**), `POST /{id}/rechazar` deja de ser un `POST` sin cuerpo y exige `{ autorizanteId, motivo }`, y los estados `PENDIENTE_AUTORIZACION`/`AUTORIZADA`/`RECHAZADA`/`ANULADA` pasan a `PENDIENTE_ENVIO`/`ENVIADO`/`RECHAZADO`/`DESCARTADO`. Nuevo `POST /{id}/descartar` (`{ usuarioId, motivo }`).
- **feat(compras/pedidos/compraPedido)**: Circuito `BORRADOR → PENDIENTE_ENVIO` (presenta, `enviar` con `usuarioId` opcional) → `ENVIADO` (aprueba, fija `autorizanteId` y `fechaEnvio`) o `RECHAZADO` (rechaza con motivo obligatorio); el rechazado se corrige y se vuelve a presentar (**reutiliza el número** `PC-AAAA-NNNNNN`, no consume correlativo) o se descarta. Editable en `BORRADOR`/`RECHAZADO`/`PENDIENTE_ESTIMACION`/`ACLARACION_REQUERIDA`. Nuevos campos `fechaEnvio`, `rechazoMotivo`, `descartadoMotivo`. Nuevo `POST /search` con filtros en el cuerpo y `dependenciaIds` en `GET /` (bandeja del autorizante).
- **feat(compras/pedidos/compraPedidoAutorizante)**: Nuevo slice de dependencias habilitadas por autorizante (`/api/tesoreria/core/compraPedidoAutorizante`): `GET /dependencias/{autorizanteId}`, `POST` idempotente `{ autorizanteId, dependenciaId }` y `DELETE /{autorizanteId}/{dependenciaId}`. Persistencia por SQL directo sobre la tabla puente `compra_pedido_autorizante_dependencia`.
- **feat(compras/pedidos/compraPedidoHistorial)**: Nuevo slice de línea de tiempo: `GET /api/tesoreria/core/compraPedidoHistorial/{compraPedidoId}` (orden por fecha ascendente). `CompraPedidoService` registra el estado en la misma transacción de crear/presentar/aprobar/rechazar/descartar; tabla `compra_pedido_historial`.
- **test**: Suites nuevas de los dos slices (`CompraPedidoAutorizante*`, `CompraPedidoHistorial*`) y ampliación de `CompraPedidoTest`, `CompraPedidoUseCasesTest`, `CompraPedidoServiceTest` y `CompraPedidoMapperTest`.
- **feat(docs)**: Nuevos diagramas `hexagonal-compraPedidoAutorizante.mmd` y `hexagonal-compraPedidoHistorial.mmd`; `hexagonal-compraPedido.mmd` actualizado a v7.0.0.

> Basado en `git diff --cached` (59 archivos, +1484/−102) y el código real de `CompraPedidoController`, `CompraPedido`/`CompraPedidoEstado`, `CompraPedidoService` y los slices `compraPedidoAutorizante`/`compraPedidoHistorial`. El renombre de `POST /autorizar` → `POST /aprobar`, el cuerpo obligatorio de `POST /rechazar` y el renombre de los valores del enum son cambios incompatibles de API/contrato públicos: incremento **major** de SemVer (`6.3.0` → `7.0.0`, `pom.xml`), criterio del repo (`5.0.0`/`6.0.0`). Sin dependencias nuevas. Cambios de esquema (`ddl-auto: none`): columnas `fecha_envio`, `rechazo_motivo`, `descartado_motivo` en `compra_pedido` y tablas nuevas `compra_pedido_historial` y `compra_pedido_autorizante_dependencia` (la base las gestiona fuera de la app, sin `CREATE TABLE` versionado). Verificación sin compilación por indicación del usuario. Fecha: 2026-10-08.

## Novedades 6.3.0 (verificado en código)
- **feat(usuarios/permiso, usuarios/rol, usuarios/rolPermiso, usuarios/usuarioRol, usuarios/usuarioPermiso)**: Sistema de **permisos** por catálogo (claves `modulo.accion`) en `hexagonal/usuarios/`. CRUD del catálogo `permiso` (`/api/tesoreria/core/permiso`) y de roles (`/api/tesoreria/core/rol`), matriz rol×permiso (`/api/tesoreria/core/rolPermiso`, alta idempotente), rol del usuario (`/api/tesoreria/core/usuarioRol`) y override individual (`/api/tesoreria/core/usuarioPermiso`, `{ otorgado: 1|0 }`). La clave no se repite por aplicación; los `DELETE` inexistentes responden `409`.
- **feat(usuarios/permisoEfectivo)**: `GET /api/tesoreria/core/permisoEfectivo/usuario/{userId}` devuelve el bundle de claves efectivas (roles + overrides + **puente** con los flags legacy de `usuario`: `administrador.panel`, `chequeras.imprimir`, `chequeras.numero_manual`, `chequeras.habilitar_eliminacion`, `chequeras.eliminar`, `chequeras.modificar`), ordenado y sin repetir. `404` si el usuario no existe.
- **feat(configuration/security)**: **Gating opt-in** con `@RequierePermiso("<clave>")` + `RequierePermisoInterceptor` + `PermissionWebConfig`. Solo se activa con `app.permissions.enforce=true` (`APP_PERMISSIONS_ENFORCE`) y solo sobre endpoints anotados; la identidad es transitoria por el header `X-User-Id` (spoofable) hasta que exista JWT/M3. **Desactivado por defecto: el legacy no cambia de comportamiento.** Regla en `AGENTS.md` §11.
- **feat(compras/pedidos)**: Nuevos slices del **pedido de compra**: `/api/tesoreria/core/compraPedido` (listar con filtros, por id/número, alta, edición, `enviar`, `autorizar`, `rechazar`), `/api/tesoreria/core/compraPedidoItem/pedido/{compraPedidoId}` y el correlativo anual interno `compraPedidoSecuencia`. Estados `BORRADOR → PENDIENTE_ESTIMACION|PENDIENTE_AUTORIZACION → AUTORIZADA|RECHAZADA`; el número `PC-AAAA-NNNNNN` se reserva atómicamente al enviar (`LAST_INSERT_ID`) y un borrador no consume correlativo; el ejercicio vigente se lee de `ejercicios`. Tablas `compra_pedido`, `compra_pedido_item`, `compra_pedido_secuencia`.
- **feat(usuarios/usuario, auth)**: Campo aditivo `dependenciaId` en `Usuario`/`UsuarioEntity`/`UsuarioRequest`/`UsuarioResponse`/`UsuarioMapper`/`UpdateUsuarioUseCaseImpl` y en `UsuarioAuth`/`LoginResponse`/`AuthDtoMapper`/`UsuarioAuthMapper`.
- **feat(docs)**: `docs/sql/V405__compras_iniciar_pedido.sql` siembra la clave `compras.iniciar_pedido`; `AGENTS.md` reescrito en inglés con la sección §11 de permisos; nuevos diagramas `hexagonal-permiso.mmd`, `hexagonal-rol.mmd`, `hexagonal-rolPermiso.mmd`, `hexagonal-usuarioRol.mmd`, `hexagonal-usuarioPermiso.mmd`, `hexagonal-permisoEfectivo.mmd`, `hexagonal-compraPedido.mmd`, `hexagonal-compraPedidoItem.mmd` y `hexagonal-compraPedidoSecuencia.mmd`; `hexagonal-usuario.mmd` suma `dependenciaId`.
- **test**: 38 suites nuevas: interceptor de permisos, casos de uso CRUD, `@DataJpaTest` de repositorios, `@WebMvcTest` de controladores y mappers; en compras, máquina de estados, casos de uso, servicio, correlativo y mappers.

> Basado en `git diff --cached` (218 archivos, +7021/−124: 206 nuevos y 12 modificados) y el código real de los slices de permisos, `configuration/security`, los slices de pedidos de compra, los campos `dependenciaId` y las 38 pruebas nuevas. Todo es **aditivo** (slices, endpoints, tablas y campos nuevos, gating apagado por defecto; ningún contrato REST modificado): incremento **minor** de SemVer (`6.2.0` → `6.3.0`, `pom.xml`). Sin dependencias nuevas. Las tablas nuevas (permisos y pedidos) no traen `CREATE TABLE` versionado: la base las gestiona fuera de la app (`ddl-auto: none`). Verificación sin compilación por indicación del usuario. Fecha: 2026-10-07.

## Novedades 6.2.0 (verificado en código)
- **feat(gestion/escrituraHistorial)**: Historial transaccional de escrituras de Gestión (#404). `RegistrarEscrituraHistorialUseCase` registra alta, edición y baja (operación, entidad, clave, valores anterior/nuevo en JSON con formato fijo) en la misma transacción de la operación de negocio (`MANDATORY`); si una falla, no queda ninguna. Sin actor verificado ni consulta pública. Tabla `gestion_escritura_historial` (`docs/sql/V404__gestion_escritura_historial.sql`, aplicada en desarrollo); `fecha` la pone MySQL como el `Now()` de VB6. Contrato y guía: `docs/gestion-escritura-historial.md`.
- **test**: `EscrituraHistorialDevDbIT` prueba el historial contra la base de desarrollo real con tablas `TEMPORARY`, sin dejar datos (ver "Pruebas de integración con MySQL").

> Basado en `git diff origin/develop` y en `.conductor/run-it.sh` (219 unitarias + 11 IT en verde contra la base de desarrollo, con `develop` 6.1.0 integrado). Capacidad nueva y aditiva: incremento minor de SemVer (`6.1.0` → `6.2.0`, `pom.xml`). Fecha: 2026-10-05.

## Novedades 6.1.0 (verificado en código)
- feat(umhub/consulta): Nuevo slice hexagonal de **solo lectura** `hexagonal/umhub/consulta/` con los endpoints `GET /api/tesoreria/core/umhub/consulta/persona/{numeroDocumento}` (identidad + tipos de documento registrados + contacto: `emailPersonal`, `emailInstitucional`, `telefono`, `movil` + domicilio con provincia/localidad **con nombres resueltos** vía `ProvinciaService`/`LocalidadService`) y `GET .../persona/{numeroDocumento}/deuda[?extended=true]` (deuda agregada por chequera y, en extendido, vencimientos con `init_point` de MercadoPago). Pensados para `tesoreria-umhub-service`: la consulta usa **sólo el número de documento** (validado `^\d{6,10}$`, 400 si no; 404 si no existe la persona). DTOs filtrados: nunca `password`/`cbu`/`cuit`/`uniqueId`/`hpum`/`guaraniPersona` y nunca `emailPagador`/`laboral` (datos de terceros).
- feat(umhub/consulta): La deuda se agrega sobre **todos los tipos** registrados bajo el mismo número (caso real: LE/LC comparten número con DNI) fusionando los resultados del caso de uso existente `GetDeudaPersonaUseCase.deudaByPersona/Extended` sin modificar su firma. Regla anti-colisión de identidad: filas del mismo número con apellido/nombre divergentes se excluyen (se expone sólo la primaria por `documentoId` menor) con `log.warn`.
- feat(personas/persona): El puerto `PersonaRepository` y `JpaPersonaRepository` ganan `findAllByPersonaId(BigDecimal)` (adapter `JpaPersonaRepositoryAdapter`); nuevo puerto de entrada `GetPersonasByNumeroUseCase` + `GetPersonasByNumeroUseCaseImpl` (orden por `documentoId` ascendente) y método `findAllByNumeroDocumento` en `PersonaService`. Todos los tipos del mismo número quedan resolubles sin exigir el tipo al cliente.
- test: `GetConsultaPersonaUseCaseImplTest` (4 casos: identidad+tipos+contacto, número sin personas, titulares divergentes → sólo primaria, fallo al resolver nombre de tipo no rompe), `GetConsultaDeudaUseCaseImplTest` (3 casos: fusión multi-tipo, extended con `init_point`, persona inexistente → vacío) y `ConsultaPersonaDeudaControllerTest` (5 casos: contrato JSON completo, 404, 400 por número inválido sin tocar el servicio, `extended=true`, default no extendido).
- feat(docs): Nuevo diagrama `hexagonal-consulta.mmd` (v6.1.0) registrado en el visor (`docs/script.js`, `docs/index.html`) y en `docs/README.md`; `hexagonal-persona.mmd` actualizado a v6.1.0 con el nuevo puerto `GetPersonasByNumeroUseCase` y el método `findAllByPersonaId`.

> Basado en el código real de `ConsultaPersonaDeudaController`, `ConsultaPersonaDeudaService`, `GetConsultaPersonaUseCaseImpl`, `GetConsultaDeudaUseCaseImpl`, los modelos `ConsultaPersona`/`ConsultaDomicilio`/`ConsultaDeuda`/`TipoDocumentoConsulta`, los DTOs `ConsultaPersonaResponse`/`ConsultaDeudaResponse`, `ConsultaDtoMapper` y las pruebas nuevas. Todos los cambios son aditivos (slice, puertos y métodos nuevos; ningún contrato REST existente modificado — `PersonaResponse`, `DeudaPersonaDto` y `GetDeudaPersonaUseCase` quedan intactos): corresponde incremento minor de SemVer (`6.0.0` → `6.1.0`, `pom.xml`). Sin cambios de dependencias ni de esquema (`ddl-auto: none`: sólo lecturas sobre `persona`, `domicilio`, `documento`, `provincia`, `localidad` y `chequera_serie`/`chequera_cuota` ya requeridas). El slice `consulta` importa modelos/DTOs del slice `personas` (`Persona`, `Domicilio`, `Documento`, `DeudaChequeraDto`, `VencimientoDto`) y consume los servicios legacy `ProvinciaService`/`LocalidadService` para resolver nombres (precedentes: `ChequeraCuotaController` ya importa `DeudaChequeraDto`; `personas/domicilio` ya importa esos servicios legacy en `CaptureDomicilioUseCaseImpl`). Fecha: día en curso del entorno (2026-10-04).

## Novedades 6.0.0 (verificado en código)
- **breaking(chequera/estadoChequera)**: `GET /api/tesoreria/core/chequera/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}/{debitoTipoId}` pasa a `.../{alternativaId}` (sin `{debitoTipoId}`; `GetEstadoChequeraUseCase`/`EstadoChequeraService` de 5 a 4 argumentos). La URL vieja responde 404: `report-service` debe migrar. `debitos[]` ahora trae los débitos de TODOS los tipos de la chequera (VISA + Directo, vía el nuevo overload `DebitoService.findAllByChequera(3 args)`) y cada uno estrena el campo `tipoDebito` (nombre de `debito_tipo` por el nuevo `DebitoTipoService`/`DebitoTipoRepository`; `null` si el tipo no existe), aditivo en `DebitoEstado`/`DebitoEstadoResponse`. Pruebas actualizadas: `GetEstadoChequeraUseCaseImplTest` (4 argumentos, caso nuevo `tipoDebito=null`) y `EstadoChequeraControllerTest`.
- **remove(auth)**: `POST /api/tesoreria/core/auth/change-password` ya no bloquea el cambio de clave para logins que empiezan con `admin`: se eliminó de `ChangePasswordUseCaseImpl` el guard que devolvía 400 con "ERROR: NO se puede Cambiar ESTA Clave"; las validaciones restantes (clave anterior, coincidencia `newPassword`/`reClaveNueva`, usuario existente, clave nueva no duplicada) siguen intactas. Retirado el test `changePassword_whenUserIsAdmin_throwsException` sin reemplazo.

> Basado en `git diff 04df7cc9..HEAD` (commits incluidos: `84ce8611`, 14 archivos) y `git diff HEAD` (staged: 2 archivos, +3/−22) y el código de `EstadoChequeraController`, `GetEstadoChequeraUseCase(Impl)`, `DebitoEstado`/`DebitoEstadoResponse`, `DebitoService`/`DebitoTipoService`/`DebitoTipoRepository`/`DebitoTipoException`, `ChangePasswordUseCaseImpl` y `AuthController`. La ruta pública pierde un segmento (`404` para clientes viejos): incremento major de SemVer (`5.0.1` → `6.0.0`, `pom.xml`), criterio del `5.0.0` del repo; el retiro del guard `admin` es compatible hacia atrás y viaja en el mismo major. Sin cambios de dependencias ni de esquema. Diagrama `hexagonal-estadoChequera.mmd` y su línea en `docs/README.md` actualizados (ruta/firmas/campos); `hexagonal-auth.mmd` sin cambios (estructura intacta). Fecha: día en curso del entorno (2026-10-03).

## Novedades 5.0.1 (verificado en código)
- **fix(personas/deudaExamen)**: Parche temporal en `GetDeudaExamenUseCaseImpl`: cuando el estado de tesorería de la persona tiene `manual = 1`, `GET /persona/deudaExamen/...` habilita de inmediato (`autorizadoRendir=true`, `matriculaPagada=true`, `cuotasAdeudadas=0`, `importeAdeudado=0`, `habilitadoTesoreria=true`) sin evaluar chequeras ni cuotas y sin exigir el guard previo de `tesoreriaEstadoId > 0`/`fechaTope`; antes del parche, una habilitación manual con `fechaTope` vencido podía responder `habilitadoTesoreria=false` con deuda real. El contrato `DeudaExamenResponse` y el comportamiento para `manual != 1` no cambian; el unboxing `getManual() == 1` es seguro (`manual` es `Byte` con `@Builder.Default = 0` y el mapper sólo lo asigna si no es `nulo`). Sin pruebas nuevas: el caso de uso sigue sin cobertura directa.

> Basado en `git diff HEAD` (staged: 1 archivo, +12/−0 líneas), `git diff 7b33302f..HEAD` vacío (sin commits desde 5.0.0) y el código de `GetDeudaExamenUseCaseImpl`, `TesoreriaEstadoFacultad`, `TesoreriaEstadoFacultadMapper` y `PersonaController`. Fix correctivo sobre un endpoint existente sin cambios de contrato público, dependencias ni esquema: incremento patch de SemVer (`5.0.0` → `5.0.1`, `pom.xml`). Diagrama `hexagonal-deudaExamen.mmd` sin cambios (estructura intacta). Fecha: día en curso del entorno (2026-10-01).

## Novedades 5.0.0 (verificado en código)
- **breaking(chequera)**: Eliminado el endpoint público `GET /chequera/generateEstadoPdf/...` de core junto con `FormulariosToPdfService.generateEstadoChequeraPdf` (≈467 líneas): el dibujo del PDF "Estado de Chequera" pasa a `report-service`. Los demás PDFs (`generateChequeraPdf`, `generateCuotaPdf`, `generateMatriculaPdf`) quedan intactos. `report-service` debe migrar al nuevo endpoint JSON; un consumidor del viejo `generateEstadoPdf` recibirá 404 hasta entonces.
- feat(chequera/estadoChequera): Nuevo slice hexagonal con el endpoint `GET /api/tesoreria/core/chequera/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}/{debitoTipoId}` que arma el estado de la chequera como JSON para `report-service` (contrato `EstadoChequeraResponse`, deserializado por el DTO `EstadoChequeraDto` del report; los nombres de campo deben coincidir): titular, `becaPorcentaje`, `tipoImpresionNombre`, `hpum`, `productos[]` con `tituloCuota`/`totalCuotas` y subtotales oficiales de `chequera_total`, sus `cuotas[]` (primer vencimiento contractual y primer pago) y `debitos[]` (cbu, envío, rechazo). 400 si la chequera no existe. El armado replica las reglas del PDF eliminado (TreeMap por `productoId` con Matrícula primero, fallback de alternativa, fechas de pago/vencimiento en UTC y `primerVencimiento` sin conversión de huso).
- test: Nuevas `GetEstadoChequeraUseCaseImplTest` (11 casos) y `EstadoChequeraControllerTest` (200 verificado campo por campo; 400 por chequera inexistente); cuatro casos nuevos en `JpaChequeraSerieUsuarioQueryTest` y nuevo `JpaTipoChequeraClaseQueryTest` cubren por primera vez a nivel SQL (H2, `@DataJpaTest`) el filtro de chequeras por las tres asignaciones del usuario y la traducción clase → `tipoChequeraId` liberados en `4.8.0`.
- feat(docs): Nuevo diagrama `hexagonal-estadoChequera.mmd` (v5.0.0) registrado en el visor y en `docs/README.md`.

> Basado en `git log 1724829d..HEAD` (commits `1bb9dcce`, `ed593cf2`), `git diff 1724829d..HEAD -- src/main`, `git diff HEAD` (staged: 2 pruebas, +132/−0) y el código real de `GetEstadoChequeraUseCaseImpl`, `EstadoChequeraController`, los records de dominio/DTO, `EstadoChequeraDtoMapper` y las pruebas, verificando que los servicios externos consumidos ya existían en `4.8.0` y que `pom.xml` no cambió (sin cambios de dependencias ni de esquema, `ddl-auto: none`). La eliminación de un endpoint REST público es cambio incompatible de API pública: incremento major de SemVer (`4.8.0` → `5.0.0`), criterio del `4.0.0` del repo. Fecha: día en curso del entorno (2026-09-30).

## Novedades 4.8.0 (verificado en código)
- feat(chequera/chequeraSerie): Nuevo endpoint paginado `GET /chequeraserie/usuario/{userId}/lectivo/{lectivoId}/asignaciones` (alias `/api/tesoreria/core/chequeraSerie/...`) con las chequeras del cruce de las **tres** asignaciones del usuario: facultad (`usuario_chequera_facultad`), sede geográfica (`usuario_chequera_geografica`) y clase de chequera (`usuario_chequera_clase_chequera`, traducida a `tipoChequeraId` vía `tipo_chequera.clase_chequera_id`). Reutiliza el contrato existente `ChequeraEstadoUsuarioPageResponse`/`ChequeraEstadoUsuarioResponse`; responde 400 con parámetros inválidos o filtro de alumno incompleto (`personaId`+`documentoId` juntos), pagina 1..100 (defecto 20) con orden `chequeraId DESC` y calcula la deuda vencida con `CalculateDeudaUseCase`.
- feat(chequera/chequeraSerie): Nuevo servicio de aplicación `ChequerasPorUsuarioAsignadasService`, que a diferencia de `ChequerasPorUsuarioService` (sólo facultad) devuelve `Page.empty()` sin consultar el repositorio si el usuario no tiene asignaciones en CUALQUIER dimensión.
- feat(chequera/chequeraSerie): Nuevas firmas paginadas en el puerto `ChequeraSerieRepository` (`findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdIn` y `...AndPersonaIdAndDocumentoId`), implementadas por `JpaChequeraSerieRepositoryAdapter` (`toEstadoUsuarioDomain`) y `JpaChequeraSerieRepository` con `@EntityGraph({"facultad","persona","tipoChequera"})`. Sin cambios de esquema: solo lectura sobre tablas ya requeridas en `4.7.0`.
- test: Nuevas pruebas `ChequerasPorUsuarioAsignadasServiceTest` (cruce de las tres dimensiones, corto-circuitos por dimensión vacía, validaciones) y `ChequerasPorUsuarioAsignadasIT` (perfil `it`); `ChequeraSerieUsuarioControllerTest` cubre el endpoint `asignaciones` (200 y 400 por `size` excesivo).
- feat(docs): Diagrama `hexagonal-chequeraSerie.mmd` sincronizado con el código (v4.8.0) y su registro en `docs/README.md` actualizado.

> Basado en `git diff HEAD` (staged: 8 archivos, +489/−0 líneas) y el código Java real de `ChequerasPorUsuarioAsignadasService`, `ChequeraSerieController`, `ChequeraSerieRepository`, `JpaChequeraSerieRepositoryAdapter`/`JpaChequeraSerieRepository` y las pruebas nuevas, verificando además que las dependencias consumidas (`UsuarioChequeraFacultadService`/`UsuarioChequeraGeograficaService`/`UsuarioChequeraClaseChequeraService.findAllByUserId` y `TipoChequeraService.findAllByClaseChequeraIds`) ya existían en `4.7.0`, y `pom.xml` (versión `4.7.0` → `4.8.0`). Todos los cambios son aditivos (endpoint, puerto y adaptador nuevos, ningún contrato REST eliminado); corresponde un incremento minor de SemVer.

## Novedades 4.7.0 (verificado en código)
- feat(usuarios/usuarioChequeraClaseChequera): Nuevo slice hexagonal con las clases de chequera habilitadas por usuario (tabla `usuario_chequera_clase_chequera`, única `userId+claseChequeraId`, `claseChequera` enriquecido): `GET /api/tesoreria/core/usuarioChequeraClaseChequera/user/{userId}`, `POST /` idempotente (payload `userId`+`claseChequeraId` `@NotNull`, valida referencias vía `GetUsuarioByIdUseCase`/`GetClaseChequeraByIdUseCase`, 400) y `DELETE /user/{userId}/claseChequera/{claseChequeraId}` (204; 404 si no existía).
- feat(usuarios/usuarioChequeraGeografica): Nuevo slice hexagonal completo de sedes por usuario (tabla `usuario_chequera_geografica`, única `userId+geograficaId`): `GET /api/tesoreria/core/usuarioChequeraGeografica/user/{userId}` con `GeograficaResponse` anidado, `POST /` idempotente (valida `GetUsuarioByIdUseCase`/`GetGeograficaByIdUseCase`) y `DELETE /user/{userId}/geografica/{geograficaId}`.
- feat(usuarios/usuarioChequeraFacultad): Nuevos `POST /api/tesoreria/core/usuarioChequeraFacultad/` (asignación idempotente `userId`+`facultadId` con validación de referencias, 400) y `DELETE /user/{userId}/facultad/{facultadId}` (204; 404); el puerto de salida gana `findByUserIdAndFacultadId`/`save`/`deleteByUserIdAndFacultadId`.
- feat(usuarios/usuario): Nuevo `GET /usuario/search?q=` (alias `/api/tesoreria/core/usuario/search`) con usuarios activos cuyo `login`/`nombre` coincide sin distinguir mayúsculas (texto vacío = padrón completo), vía `FindUsuariosBySearchUseCase` y JPQL en `JpaUsuarioRepository`; nuevo puerto público `GetUsuarioByIdUseCase`/`UsuarioService.findByUserId`; `Usuario`/`UsuarioEntity`/`UsuarioResponse` incorporan `administrador` y `usuarioExterno` (default `0`).
- feat(auth): `LoginResponse` expone los flags de permisos `imprimeChequera`, `numeroOpManual`, `habilitaOpEliminacion`, `eliminaChequera`, `modificaChequera`, `administrador` y `usuarioExterno` (mapeados desde `UsuarioAuth`).
- feat(chequera/claseChequera): Nuevo puerto `GetClaseChequeraByIdUseCase` + `ClaseChequeraService.findById` y alias de ruta `/api/tesoreria/core/clasechequera` en el controller.
- refactor(auth): `UsuarioAuthRepository` reemplaza `save` por updates dirigidos `updateLastLog` y `updateCredentials` (sobre entidad managed, `@Transactional`), evitando el merge de fila completa en login y cambio de clave; sin cambio en los contratos REST.
- fix(usuarios/usuario): `PUT /usuario/{userId}` es ahora estricto (`@Valid` + `@NotNull` en `UsuarioRequest`; payloads parciales responden 400 en lugar de completar flags con `0`/`1`) y el update persiste solo los campos recibidos mediante `UsuarioMapper.updateEntity`.
- test: Nuevas pruebas de adaptadores, mappers, casos de uso y controlador para los slices `usuario`, `usuarioChequeraGeografica` y `auth` (incluida `UsuarioFieldCompletenessTest`); `ChangePasswordUseCaseImplTest` y `AuthDtoMapperTest` adaptados al update dirigido y a los nuevos flags.
- feat(docs): Nuevos diagramas `hexagonal-usuarioChequeraClaseChequera.mmd` y `hexagonal-usuarioChequeraGeografica.mmd` registrados en el visor; `hexagonal-usuario.mmd`, `hexagonal-claseChequera.mmd` y `hexagonal-usuarioChequeraFacultad.mmd` sincronizados (v4.7.0).

> Basado en `git diff HEAD` (staged: 84 archivos, +2057/−55 líneas) y `git diff 8554ba4..HEAD` (commit `af4a00a`, +650 líneas), el código Java de los nuevos slices y puertos, y `pom.xml` (versión `4.6.0` → `4.7.0`). Endpoints y campos JSON aditivos sin eliminación de APIs REST; los cambios de puertos son internos del servicio y el endurecimiento de `UsuarioRequest` sigue el criterio minor de releases anteriores. Nota de despliegue (`ddl-auto: none`): requiere la tabla `usuario_chequera_geografica` y las columnas `administrador`/`usuarioExterno` en `usuario`.

## Novedades 4.6.0 (verificado en código)
- feat(chequera/chequeraSerie): Nuevo endpoint paginado `GET /chequeraserie/usuario/{userId}/lectivo/{lectivoId}` (alias `/api/tesoreria/core/chequeraSerie/...`) con las chequeras de las facultades asignadas al usuario: filtro opcional `personaId`+`documentoId` (400 si viene incompleto), deuda vencida calculada por `CalculateDeudaUseCase`, tamaño de página 1..100 (defecto 20) y contrato estable `ChequeraEstadoUsuarioPageResponse`/`ChequeraEstadoUsuarioResponse` con `titular`, `estadoDeuda` (`CON_DEUDA_VENCIDA`/`SIN_DEUDA_VENCIDA`) y `becaPorcentaje` (fracción: `0.5` = 50 %). Nuevas firmas `Page` en `ChequeraSerieRepository` y `ChequeraSerieMapper.toEstadoUsuarioDomain`.
- feat(chequera): Nuevo endpoint `GET /chequera/generateEstadoPdf/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}/{debitoTipoId}` que descarga el PDF "Estado de Chequera" con primer vencimiento contractual, porcentaje de beca, tipo de impresión (nuevos `TipoImpresion`/`TipoImpresionService`/`TipoImpresionException`), encabezado sin línea de acento y leyenda "NO VALIDO COMO COMPROBANTE DE PAGO".
- feat(personas/persona): Nuevo endpoint `GET /persona/sugerencias/usuario/{userId}?q=&limite=8` de sugerencias de personas con chequeras en las facultades del usuario: `PersonaSugerenciaService` (valida ≥3 caracteres alfanuméricos, `limite` 1..20, términos AND), puerto `PersonaSugerenciaRepository` y `JdbcPersonaSugerenciaRepositoryAdapter` con `EXISTS` sobre `chequera_serie`/`usuario_chequera_facultad`, `LIKE ... ESCAPE '!'` y ranking por prefijo del apellido.
- feat(auth): Nuevo puerto `ChangePasswordUseCase` expuesto en `POST /api/tesoreria/core/auth/change-password` (verifica clave anterior SHA-256, coincidencia de confirmación, bloqueo de cuentas "admin*" y claves duplicadas en otros usuarios) y `GET /api/tesoreria/core/auth/me/{userId}`; `UsuarioAuthRepository` añade `findById` y `LoginResponse` incorpora el campo aditivo `login`.
- test/infra: Perfil Maven `it` (failsafe + `application-it.yml`) para `*IT` contra MySQL de solo lectura con variables `IT_DB_*`; nuevas pruebas unitarias, de controlador y de integración.
- feat(docs): Diagramas `hexagonal-auth.mmd`, `hexagonal-chequeraSerie.mmd` y `hexagonal-persona.mmd` sincronizados con el código (v4.6.0).

> Basado en `git diff b3528dc..HEAD` (PRs #378/#379/#380), `git diff HEAD` (staged: slice `auth`) y `pom.xml` (versión `4.5.0` → `4.6.0`). Endpoints, puertos y contratos JSON aditivos sin ruptura de APIs públicas existentes; corresponde un incremento minor de SemVer.

## Novedades 4.5.0 (verificado en código)
- feat(usuarios/usuarioChequeraFacultad): Nuevo slice hexagonal `usuarioChequeraFacultad` que migra el módulo legacy (`core/model` + `core/repository` + `core/service` + `core/controller`): dominio `UsuarioChequeraFacultad` con `usuario`/`facultad` enriquecidos, puerto de entrada `GetUsuarioChequeraFacultadesByUserIdUseCase`, puerto de salida `UsuarioChequeraFacultadRepository`, adaptador JPA sobre la misma tabla `usuario_chequera_facultad` y controlador REST `GET /api/tesoreria/core/usuarioChequeraFacultad/user/{userId}` (misma URL que el controller legacy eliminado).
- refactor(usuarios/usuario): Reubicación del slice `usuario` de `hexagonal/usuario/` a `hexagonal/usuarios/usuario/` (solo paquete; rutas y contratos REST `/usuario` y `/api/tesoreria/core/usuario` sin cambios) y actualización de imports en `auth` (`UsuarioAuthMapper`, `JpaUsuarioAuthRepositoryAdapter`).
- refactor(usuarioChequeraFacultad): La respuesta del endpoint usa DTO `UsuarioChequeraFacultadResponse`: mismos campos base y `facultad` equivalente, pero `usuario` ya no expone `password`.
- feat(docs): Nuevo diagrama `hexagonal-usuarioChequeraFacultad.mmd` y `hexagonal-usuario.mmd` sincronizado (v4.5.0).

> Basado en `git diff HEAD` (staged: 49 archivos, +367/−168 líneas), el código Java del nuevo slice y `pom.xml` (versión `4.4.1` → `4.5.0`). Migración legacy→hexagonal con slice y capa DTO nuevos, sin endpoints nuevos ni eliminados; corresponde un incremento minor de SemVer.

## Novedades 4.4.1 (verificado en código)
- fix(personas/persona): `numeroPrefijo`/`numeroPosfijo` no admiten `null`; `Persona.numeroOrEmpty` representa el valor ausente como cadena vacía y `SavePersonaUseCaseImpl` aplica la normalización en `create` y `update`, conservando los valores con contenido.
- refactor(personas/persona): `Persona` implementa `Jsonifyable` y elimina su método `jsonify()` local en favor del default de la interfaz.
- test: Nuevas pruebas de normalización de prefijo/posfijo (nulo y con valor) en `SavePersonaUseCaseImplTest`.
- feat(docs): Diagrama `hexagonal-persona.mmd` sincronizado (v4.4.1).

> Basado en `git diff HEAD` (unstaged: `Persona.java`, `SavePersonaUseCaseImpl.java`, `SavePersonaUseCaseImplTest.java`) y `pom.xml` (versión `4.4.0` → `4.4.1`). Sin cambios de contrato REST; corresponde un incremento patch de SemVer.

## Novedades 4.4.0 (verificado en código)
- feat(personas/persona): `Persona`, `PersonaKey`, sus entidades y los DTOs REST (`PersonaRequest`/`PersonaResponse`) incorporan los campos `numeroPrefijo`, `numeroPosfijo` y `guaraniPersona`, propagados por los mappers de persistencia y web.
- feat(personas/persona): Nuevo `PersonaNombresNormalizer` normaliza `apellido` (mayúsculas completas, admite compuestos) y `nombre` (inicial en mayúscula por palabra, Unicode-aware); `SavePersonaUseCaseImpl` lo aplica en `create` y `update`.
- feat(guarani/alumnoGuarani): `CreatePersonalesUseCaseImpl` sincroniza con Guarani los datos pendientes de personas y domicilios existentes, extrae emails por tipo de contacto (`MP`/`MI`), teléfonos por tipo (`C`/`TF`/`TL`) con fallbacks, y persiste prefijo/posfijo e identificador de persona Guarani al crear personales.
- fix(chequera/chequeraSerie): La consulta preuniversitaria por datos de Guarani extrae la parte numérica de `nroDocumento` y responde 404 si no tiene dígitos, en lugar de fallar por prefijos/posfijos incrustados.
- refactor(personas/persona): `PersonaEntity` e `PersonaKeyEntity` implementan `Jsonifyable`; `PersonaEntity` se construye vía `@Builder`.
- test: Nuevas pruebas para `PersonaNombresNormalizer`, `SavePersonaUseCaseImpl`, `CreatePersonalesUseCaseImpl` y `PersonaDtoMapper`.
- feat(docs): Diagramas `hexagonal-persona.mmd` y `hexagonal-alumnoGuarani.mmd` sincronizados (v4.4.0).

> Basado en `git diff HEAD` (20 archivos staged, +892/−39 líneas), el código Java y `pom.xml` (versión `4.3.1` → `4.4.0`). Las adiciones de campos a DTOs y al payload de Guarani son aditivas y backward-compatible; corresponde un incremento minor de SemVer.

## Novedades 4.3.1 (verificado en código)
- fix(chequera/politicaArancelaria): `RecalculateCuotaByUniqueIndexUseCaseImpl.resolveImporteReferencia` toma como importe base `cuotaReferencia.getImporte1()` (importe original) en lugar de `getImporte3()` (importe vigente tras recalculos previos), evitando que ajustes anteriores inflen el importe recalculado de la cuota vencida.

> Basado en `git diff HEAD` (staged: `RecalculateCuotaByUniqueIndexUseCaseImpl.java`) y `pom.xml` (versión `4.3.0` → `4.3.1`). Sin cambios de contrato REST; corresponde un incremento patch de SemVer.

## Novedades 4.3.0 (verificado en código)
- feat(chequera/chequeraSerie): la consulta de chequeras incompletas ahora filtra por clase de chequera. `GET /chequeraserie/incompletas/{lectivoId}/{facultadId}/{geograficaId}` pasa a requerir el segmento `clase/{claseChequeraId}`, con el parámetro propagado por puerto de entrada, caso de uso, servicio y controlador.
  - `ChequeraIncompletaRepository` añade la consulta derivada `findAllByLectivoIdAndFacultadIdAndGeograficaIdAndTipoChequeraClaseChequeraId` sobre la vista `vw_chequera_incompleta`, conservando el ordenamiento por `persona.apellido`/`persona.nombre`.
- feat(docs): actualizado el diagrama `hexagonal-chequeraSerie.mmd` (v4.3.0) con las firmas reales del puerto `ChequeraSerieRepository`, el namespace `view` (`ChequeraIncompletaService`/`ChequeraIncompletaRepository`) y las dependencias correctas de los casos de uso Altas, CbuOrVisa e Incompletas.

> Basado en `git diff HEAD` (staged: `ChequeraSerieService.java`, `GetChequeraSerieIncompletasUseCaseImpl.java`, `GetChequeraSerieIncompletasUseCase.java`, `ChequeraSerieController.java`, `ChequeraIncompleta.java`, `ChequeraIncompletaRepository.java`, `ChequeraIncompletaService.java`) y `pom.xml` (versión `4.2.1` → `4.3.0`). La adición de un segmento de ruta requerido al endpoint GET existente sigue el patrón liberado como minor en `3.38.0`; corresponde un incremento minor de SemVer.

## Novedades 4.2.1 (verificado en código)
- fix(personas/domicilio): `CaptureDomicilioUseCaseImpl` omite las facultades cuyo dato externo no incluye correos (`esCapturable`), evitando persistir domicilios vacíos; el capture continúa con la siguiente facultad y retorna `0` si ninguna devuelve datos capturables.
- fix(personas/domicilio): `DomicilioFacultadConsumer.findByUnique` lee la respuesta como texto crudo y la parsea con `ObjectMapper`; una respuesta no parseable lanza `IllegalStateException`.
- refactor(personas/domicilio): `Domicilio` y `DomicilioEntity` implementan `Jsonifyable`, eliminando sus métodos `jsonify()` locales.
- feat(docs): Actualizado el diagrama `hexagonal-domicilio.mmd` (v4.2.1).

> Basado en `git diff HEAD` (staged: `DomicilioFacultadConsumer.java`, `CaptureDomicilioUseCaseImpl.java`, `Domicilio.java`, `JpaDomicilioRepositoryAdapter.java`, `DomicilioEntity.java`, `DomicilioController.java`) y `pom.xml` (versión `4.2.0` → `4.2.1`). Sin cambios de contrato REST; corresponde un incremento patch de SemVer.

## Novedades 4.2.0 (verificado en código)
- feat(chequera/chequeraSerie): `GET /chequeraserie/{chequeraId}` y `GET /chequeraserie/extended/{chequeraId}` ahora exponen `ultimoEnvio` con la fecha del último envío de impresión (ajustada a UTC-3) obtenida de `ChequeraImpresionCabeceraService`, en paridad con las consultas `unique` y `persona`.
- refactor(chequera/chequeraSerie): `ChequeraSerieEntity` implementa `Jsonifyable`, eliminando su método `jsonify()` local.
- chore(deps): Actualización de Spring Boot 4.1.0 → 4.1.1 y Spring Cloud 2025.1.2 → 2025.1.3.

> Basado en `git diff HEAD` (staged: `pom.xml`, `GetChequeraSerieByIdUseCaseImpl.java`, `ChequeraSerieEntity.java`), el endpoint `ChequeraSerieController` y `pom.xml` (versión `4.1.1` → `4.2.0`). Corresponde un incremento minor de SemVer.

## Novedades 4.1.1 (verificado en código)
- fix(ci): Limitado el despliegue del servicio de develop a eventos `push` sobre la rama `develop`.
- feat(ci): Añadido workflow para verificar, construir, publicar y desplegar la imagen del servicio en staging.

> Basado en los workflows `.github/workflows/deploy-develop.yml` y `.github/workflows/deploy-staging.yml`, `git diff HEAD` y `pom.xml` (versión `4.1.0` → `4.1.1`). Los cambios son internos de CI/CD y corresponden a un incremento patch de SemVer.

## Novedades 4.1.0 (verificado en código)
- feat(guarani/guaraniBeneficio): Añadida la consulta de beneficios por múltiples requisitos mediante `POST /api/tesoreria/core/guaraniBeneficio/requisitos`.
- feat(personas/legajo): Migrado el módulo Legajo a arquitectura hexagonal Java, conservando las rutas REST existentes y sus operaciones de consulta, alta y guardado masivo.
- refactor(chequera/chequeraSerie): Separado el flujo preuniversitario en componentes de resolución de datos, gestión de legajos, creación de detalles y políticas.
- test(chequera/chequeraSerie): Añadida una prueba para referencias requeridas no resolubles.

> Basado en `git diff HEAD` (60 archivos modificados, +1312/-469 líneas), el código Java y los tests modificados, `git log` y `pom.xml` (versión `4.0.0` → `4.1.0`). La incorporación de una consulta REST y los refactors compatibles corresponden a un incremento minor de SemVer.

## Novedades 4.0.0 (verificado en código)
- breaking(guarani/alumno): Eliminado el endpoint `POST /api/tesoreria/core/guarani/alumno/desmarcar/enviadas` y el caso de uso `CheckAllPreuniversitarioWithoutChequera`.
- breaking(guarani/alumno): `POST /api/tesoreria/core/guarani/alumno/create/personales` ahora responde `PersonalesResponse` (antes `Boolean`) con `result`, `persona`, `domicilio` y `alumnoGuarani`.
- feat(guarani/alumno): Nuevos `PersonalesResultado` (dominio) y `PersonalesResponse` (DTO) para el alta de personales.
- refactor(hexagonal): Reorganizados los módulos hexagonales bajo `hexagonal/contratos/` (`contrato`, `cursoCargoContratado`), `hexagonal/dependencias/` (`dependencia`, `facultad`, `geografica`, `ubicacion`) y `hexagonal/personas/` (`domicilio`); sin cambios en las rutas REST.
- feat(docs): Actualizado el diagrama `hexagonal-alumnoGuarani.mmd` a `v4.0.0`.

> Basado en `git diff HEAD` (239 archivos, +715/−759 líneas), `git log`, el código Java/Kotlin modificado y `pom.xml` (versión `3.51.0` → `4.0.0`). No se modificaron dependencias principales; la eliminación de un endpoint y el cambio de contrato de una respuesta existente justifican un incremento major de SemVer.

## Novedades 3.51.0 (verificado en código)
- feat(auth): Añadido `geograficaId` a `LoginResponse` y completado su mapeo desde `UsuarioAuth`, permitiendo a los clientes identificar la geográfica del usuario autenticado.
- test(auth): Añadidas pruebas para el mapeo completo, el dominio nulo y la geográfica no encontrada.

> Basado en `LoginResponse.java`, `AuthDtoMapper.java`, `AuthDtoMapperTest.java` y `pom.xml` (versión `3.50.1` → `3.51.0`). No se modificaron dependencias principales; corresponde un incremento minor de SemVer.

## Novedades 3.50.1 (verificado en código)
- fix(personas/documento): Restaurada la ruta corta `/documento` junto con `/api/tesoreria/core/documento`, manteniendo ambas rutas para compatibilidad de clientes.
- feat(docs): Sincronizado el diagrama de Documento con el caso de uso de búsqueda por `guaraniTipoDocumento`.

> Basado en el cambio local de `DocumentoController.java`, el historial de release `3.50.0` y `pom.xml`. No se modificaron dependencias principales; corresponde un incremento patch de SemVer.

## Novedades 3.50.0 (verificado en código)
- feat(chequera/chequeraSerie): Añadida la consulta de chequera preuniversitaria desde datos de Guaraní mediante `GET /chequeraSerie/preuniversitario/...`.
  - Resuelve documento, ubicación, responsable académica y persona antes de consultar la chequera.
- feat(guarani/alumno): Añadido `POST /api/tesoreria/core/guarani/alumno/create/personales` para crear datos personales de un alumno.
- feat(guarani/guaraniUbicacion): Añadida la consulta por ubicación mediante el caso de uso `GetGuaraniUbicacionByUbicacionUseCase`.
- feat(personas/documento): Añadida la búsqueda por `guaraniTipoDocumento` y migrado el módulo Documento al contexto `personas`.
- refactor(personas): Reubicados Persona, Documento, puertos, adaptadores, DTOs y controladores bajo `hexagonal/personas`, actualizando sus consumidores.
- refactor(chequera): Migrados DTOs de integración relacionados con ChequeraSerie a implementaciones Java.
- feat(docs): Actualizados los diagramas Mermaid de Persona, Documento, Facultad, AlumnoGuarani, GuaraniUbicacion y ChequeraSerie a `v3.50.0`.

> Basado en `git diff HEAD`, `git log`, el código Java modificado y `pom.xml` (versión `3.49.0` → `3.50.0`). No se modificaron dependencias principales. La incorporación de casos de uso y endpoints REST requiere un incremento minor de SemVer.

## Novedades 3.49.0 (verificado en código)
- feat(chequera/tipoChequera): Añadida la búsqueda `POST /tipoChequera/search/{geograficaId}`.
  - Reutiliza las condiciones de búsqueda, filtra por `geograficaId`, ordena por nombre y limita la respuesta a 50 registros.
- feat(guarani/guaraniPropuestaTipoChequera): Enriquecida la respuesta con el objeto `tipoChequera` relacionado, incluyendo su mapeo de persistencia y DTO.
- chore(observability): Añadidos logs de depuración en la consulta de estado de tesorería y en la obtención de deuda de examen.
- feat(docs): Actualizados los diagramas Mermaid de TipoChequera y GuaraniPropuestaTipoChequera a `v3.49.0`.

> Basado en `git diff HEAD`, `git log`, el código Java modificado y `pom.xml` (versión `3.48.0` → `3.49.0`). El cambio es compatible hacia atrás y añade funcionalidad REST, por lo que corresponde un incremento minor de SemVer.

## Novedades 3.48.0 (verificado en código)
- feat(guarani/guaraniPropuestaTipoChequera): Nuevo módulo hexagonal con CRUD REST bajo `/api/tesoreria/core/guaraniPropuestaTipoChequera`
  - Persistencia sobre `guarani_propuesta_tipo_chequera`, con unicidad por propuesta Guarani y lectivo
  - Consulta por `propuestaGuarani` y `lectivoId`, además de creación, actualización y eliminación
- feat(chequera/tipoChequera): Migrada la búsqueda `POST /tipoChequera/search` al caso de uso hexagonal `SearchTipoChequeraUseCase`
  - La búsqueda aplica las condiciones sobre la vista `vw_tipo_chequera_search`, ordena por nombre y limita la respuesta a 50 registros
  - La respuesta REST usa `TipoChequeraSearchResponse` en lugar del tipo de vista legacy
- chore(deps): Actualizado MySQL Connector/J de `9.7.0` a `26.7.0` y Springdoc OpenAPI de `3.0.3` a `3.1.0`
- feat(docs): Añadido el diagrama Mermaid `hexagonal-guaraniPropuestaTipoChequera.mmd` y actualizado el diagrama de TipoChequera

> Basado en `git diff HEAD` (31 archivos modificados, +631/-9 líneas), `git log` y el código de los módulos Guarani/TipoChequera. La versión se actualiza de `3.47.0` a `3.48.0` en `pom.xml` por la incorporación de un módulo REST nuevo y una búsqueda hexagonal expuesta por API.

## Novedades 3.47.0 (verificado en código)
- feat(guarani/guaraniUbicacion): Nuevo módulo hexagonal con CRUD REST bajo `/api/tesoreria/core/guaraniUbicacion`
  - Modelo `GuaraniUbicacion`, entidad JPA sobre `guarani_ubicacion`, repositorio, mappers y excepción propios
  - Endpoints para listar, consultar por ID, crear, actualizar y eliminar ubicaciones Guarani
- feat(guarani/guaraniBeneficio): Añadido listado completo mediante `GET /api/tesoreria/core/guaraniBeneficio/`
- feat(facultad): Añadido `GET /facultad/con-responsable-academica` para listar facultades con responsable académica Guarani
- refactor(persona): Migrado `PersonaKey`, su vista/repositorio y los DTOs asociados desde paquetes legacy/Kotlin a la arquitectura hexagonal Java
  - Añadidos `PersonaKeyService`, adaptadores JPA y tests de mapper y reemplazo de DTOs
- refactor(chequera): Migrados DTOs de integración a Java y actualizadas las firmas de cálculo de deuda y servicios relacionados
- fix(ci): Evitada la terminación prematura del paginado de GitHub cuando la respuesta no incluye cabecera `Link`
- feat(docs): Añadido el diagrama Mermaid `hexagonal-guaraniUbicacion.mmd` y validación de diagramas en el pipeline

> Basado en `git diff HEAD` (106 archivos modificados, +1200/-347 líneas), `git log` y el código fuente de los módulos Guarani, Facultad, Persona y Chequera. La versión se actualiza de `3.46.0` a `3.47.0` en `pom.xml` por la incorporación de funcionalidad compatible y nuevos endpoints.

## Novedades 3.46.0 (verificado en código)
- feat(extern/tesoreriaEstado): Nuevo modulo TesoreriaEstadoFacultad con arquitectura hexagonal completa bajo `hexagonal/extern/facultad/tesoreriaEstado/`
  - Modelo de dominio: `TesoreriaEstadoFacultad` con campos `tesoreriaEstadoId`, `facultadId`, `personaId`, `documentoId`, `deuda`, `manual`, `importado`, `observaciones`, `fechaTope`, `uuid`
  - Puerto de entrada: `FindTesoreriaEstadoByUniqueUseCase`, Puerto de salida: `TesoreriaEstadoRepository`
  - Caso de uso: `FindTesoreriaEstadoByUniqueUseCaseImpl`, Servicio: `TesoreriaEstadoFacultadService`, Excepcion: `TesoreriaEstadoException`
  - Consumer REST: `TesoreriaEstadoFacultadConsumer` (consulta `GET /tesoreriaEstado/unique/{facultadId}/{personaId}/{documentoId}` en el servicio de facultad)
  - DTO: `TesoreriaEstadoFacultadResponse`, Mapper: `TesoreriaEstadoFacultadMapper`
  - Tests: `FindTesoreriaEstadoByUniqueUseCaseImplTest`, `TesoreriaEstadoFacultadConsumerTest`, `TesoreriaEstadoFacultadMapperTest`
- feat(config): Nueva configuracion `RestClientConfig` con bean `RestClient` compartido (read timeout de 15 segundos)
- feat(extern/resolver): Nuevo `FacultadUrlResolver` que resuelve la URL base (`http://apiserver:apiport`) desde `facultadId`
- feat(persona/deudaExamen): `GetDeudaExamenUseCaseImpl` integrado con `TesoreriaEstadoFacultadService` — reemplaza el parche temporal `matriculaPagada = true` por habilitacion manual real (si `manual == 1` y `fechaTope` valido, autoriza rendir)
- refactor(extern): 19 consumers `*FacultadConsumer` migrados a firma `(Integer facultadId, ...)` con `RestClient` inyectado y `FacultadUrlResolver`
- refactor(core): ~80 controladores y ~70 servicios migrados de `@Autowired` a constructor injection con `@RequiredArgsConstructor` y `ResponseEntity.ok()`
- feat(docs): Nuevo diagrama Mermaid `hexagonal-tesoreriaEstado.mmd`; actualizado `hexagonal-deudaExamen.mmd` (v3.46.0)

> Basado en analisis profundo de `git diff --cached HEAD` (168 archivos modificados, +1280/-806 lineas, incluyendo nuevo modulo TesoreriaEstado, RestClientConfig, FacultadUrlResolver, refactor de 19 consumers y migracion a constructor injection) y `pom.xml` (version 3.44.0 → 3.46.0).

## Novedades 3.45.0 (verificado en código)
- feat(guarani/guaraniBeneficio): Nuevo modulo GuaraniBeneficio con arquitectura hexagonal completa bajo `hexagonal/guarani/guaraniBeneficio/`
  - Modelo de dominio: `GuaraniBeneficio` con campos `guaraniBeneficioId`, `requisito`, `porcentajeBeneficio`
  - 3 puertos de entrada: `CreateGuaraniBeneficioUseCase`, `GetGuaraniBeneficioByRequisitoUseCase`, `UpdateGuaraniBeneficioByRequisitoUseCase`
  - Puerto de salida: `GuaraniBeneficioRepository` con `findByRequisito(Integer)` y `save(GuaraniBeneficio)`
  - Servicio de aplicacion: `GuaraniBeneficioService` con delegacion a casos de uso
  - Adaptador JPA: `JpaGuaraniBeneficioRepositoryAdapter` con mapper y entidad
  - Entidad JPA: `GuaraniBeneficioEntity` con `@Table(name = "guarani_beneficio")`
  - Repositorio JPA: `JpaGuaraniBeneficioRepository`
  - Controlador REST: `GuaraniBeneficioController` con 3 endpoints (`GET /requisito/{id}`, `POST /`, `PUT /requisito/{id}`)
  - DTOs: `GuaraniBeneficioRequest`, `GuaraniBeneficioResponse`, `GuaraniBeneficioDtoMapper`
  - Excepcion: `GuaraniBeneficioException`
- feat(persona/deudaExamen): Parche temporal forzando `matriculaPagada = true` en `GetDeudaExamenUseCaseImpl`
- fix(ci): Mejorado manejo de respuestas no-array en pipeline de generacion de docs (`generate-docs.yml`)
- feat(docs): Nuevo diagrama Mermaid `hexagonal-guaraniBeneficio.mmd` registrado en pipeline

> Basado en analisis profundo de `git diff HEAD` (20 archivos modificados, +377/-1 lineas, incluyendo nuevo modulo GuaraniBeneficio, parche en DeudaExamen y mejora CI) y `pom.xml` (version 3.44.0 -> 3.45.0).

## Novedades 3.44.0 (verificado en código)
- feat(persona/deudaExamen): Enriquecimiento del modelo de dominio `DeudaExamen` con nuevos campos `importeAdeudado` y `habilitadoTesoreria`
  - `DeudaExamen.importeAdeudado` (BigDecimal): acumula el total adeudado sumando `importe1` de cuotas no pagadas y matriculas pendientes
  - `DeudaExamen.habilitadoTesoreria` (Boolean): indica si la persona esta habilitada en tesoreria para rendir examen
  - `GetDeudaExamenUseCaseImpl`: nueva logica de acumulacion con Streams (`BigDecimal::add`) para cuotas y matriculas
  - `DeudaExamenResponse`: nuevos campos `importe_adeudado` y `habilitado_tesoreria` con `@JsonProperty`
  - `PersonaDtoMapper.toDeudaExamenResponse()`: mapeo de nuevos campos del dominio al DTO
- refactor(docs): Actualizados diagramas Mermaid `hexagonal-persona.mmd` y `hexagonal-deudaExamen.mmd` con nuevos campos y version v3.44.0

> Basado en análisis profundo de `git diff HEAD` (4 archivos modificados, +29 líneas) y `pom.xml` (versión 3.43.0 → 3.44.0).

## Novedades 3.43.0 (verificado en código)
- feat(setup): Nuevo modulo Setup con arquitectura hexagonal completa bajo `hexagonal/setup/`
  - Modelo de dominio: `Setup` con campos `setupId`, `cuotasPermitidas`, `cuentaHonorariosPagar`
  - Puerto de entrada: `GetLastSetupUseCase` con metodo `getLastSetup()`
  - Puerto de salida: `SetupRepository` con metodo `findLast()`
  - Caso de uso: `GetLastSetupUseCaseImpl` con implementacion completa
  - Servicio de aplicacion: `SetupService` con metodos `findLast()` y `findLastOrFail()`
  - Controlador REST: `SetupController` con endpoint `GET /setup/last`
  - Excepcion: `SetupException` con constructores por defecto y con `setupId`
- feat(deudaExamen): Nuevo modulo DeudaExamen bajo `hexagonal/persona/`
  - Modelo de dominio: `DeudaExamen` con campos `autorizadoRendir`, `matriculaPagada`, `cuotasAdeudadas`
  - Puerto de entrada: `GetDeudaExamenUseCase` con metodo `getDeudaExamenByFacultadAndPersona(...)`
  - Caso de uso: `GetDeudaExamenUseCaseImpl` que valida matricula y cuotas adeudadas contra configuracion de Setup
  - DTOs: `DeudaExamenResponse` con campos del modelo de dominio
  - Nuevo endpoint: `GET /persona/deudaExamen/facultad/{facultadId}/persona/{personaId}/{documentoId}/fecha/{fechaExamen}`
- feat(chequeraCuota): Nuevo caso de uso `FindAllDebidasByProductoUseCase` para filtrar cuotas deudas por producto
  - Nuevo puerto de entrada: `FindAllDebidasByProductoUseCase` con metodo `findAllDebidasByProducto(...)`
  - Nuevo metodo `findAllDebidasByProducto()` en `ChequeraCuotaService`
- refactor(chequeraCuota): Nuevo parametro `OffsetDateTime referencia` en `FindAllDebidasUseCase.findAllDebidas()`
  - Cambio de usar `OffsetDateTime.now()` internamente a recibir la fecha de referencia como parametro
- refactor(chequeraSerie): Nuevo metodo `findAllByFacultadIdAndPersonaIdAndDocumentoId()` en `ChequeraSerieService`
- refactor(mailChequera): Refactorizacion de `MailChequeraService.buildDeudaChequeraTexto()` - cambio de concatenacion a `StringBuilder`
- refactor(persona): Refactorizacion de `FindDeudoresByLectivoUseCaseImpl` - actualizado para usar `OffsetDateTime.now()`
- refactor(docs): Nuevos diagramas Mermaid `hexagonal-setup.mmd` y `hexagonal-deudaExamen.mmd` registrados en pipeline
- refactor(docs): Actualizado diagrama `hexagonal-persona.mmd` con nuevo endpoint DeudaExamen (v3.43.0)
- Eliminacion de archivos legacy: `Setup.kt`, `SetupRepository.java`, `SetupService.java`, `SetupController.java`

> Basado en analisis profundo de `git diff HEAD` (40 archivos modificados, +493/-187 lineas) y `pom.xml` (version 3.42.0 -> 3.43.0).

## Novedades 3.42.1 (verificado en código)
- fix(politicaArancelaria): Corregida lógica de `resolveImporteReferencia` en `RecalculateCuotaByUniqueIndexUseCaseImpl`
  - Antes retornaba `cuotaReferencia.getImporte3()` siempre que la cuota en revisión fuera mayor al importe base
  - Ahora retorna `cuotaEnRevision.getImporte3()` para preservar importes customizados por el usuario
- fix(politicaArancelaria): Nuevo try-catch `LectivoCuotaException` en `resolveCuotaReferencia`
  - Cuando `LectivoCuotaService.findCuotaByFecha()` no encuentra cuota de referencia, crea un `LectivoCuota` con importes en cero
  - Previene `LectivoCuotaException` no controlada al no existir cuota lectiva para la fecha
- chore(politicaArancelaria): Añadidos 3 statements de debug logging en `RecalculateCuotaByUniqueIndexUseCaseImpl`

> Basado en análisis profundo de `git diff HEAD` (1 archivo staged, +13/-3 líneas) y `pom.xml` (versión 3.42.0, cambios de nivel patch sobre v3.42.0).

## Novedades 3.42.0 (verificado en código)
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
- fix(lectivoCuota): Nuevo constructor de `LectivoCuotaException` para 6 parámetros + fecha

> Basado en análisis profundo de `git diff HEAD` (11 archivos modificados, +113/-30 líneas) y `pom.xml` (versión 3.41.0 → 3.42.0).

## Novedades 3.41.0 (verificado en código)
- feat(lectivoCuota): Nuevo módulo LectivoCuota con arquitectura hexagonal completa (3 casos de uso)
  - Modelo de dominio: `LectivoCuota` con campos de cuotas lectivas (facultad, lectivo, tipo, producto, alternativa, cuota, importes, vencimientos, tramo)
  - 3 puertos de entrada: `FindLectivoCuotaByUniqueKeyUseCase`, `GetLectivoCuotasByFacultadLectivoTipoUseCase`, `GetLectivoCuotasByTipoUseCase`
  - Puerto de salida: `LectivoCuotaRepository` con consultas por facultad/lectivo/tipo y unique key
  - Servicio de aplicación: `LectivoCuotaService` con delegación a casos de uso
  - Adaptador JPA: `JpaLectivoCuotaRepositoryAdapter` con mapper y entidad migrada desde `core/model/`
- feat(politicaArancelaria): Fallback a `LectivoCuota` cuando `ChequeraCuota` no existe
  - `RecalculateCuotaByUniqueIndexUseCaseImpl`: si no encuentra cuota en chequera, busca en lectivo actual y construye cuota virtual
- refactor: Eliminación de archivos legacy `LectivoCuota.java`, `LectivoCuotaRepository.java`, `LectivoCuotaService.java`
- refactor: Actualización de imports en `PreuniversitarioChequeraService`, `SpoterService`, `PlantillaArancelService`
- fix: Corregido mensaje de `ChequeraCuotaException` (parámetro sobrante)

> Basado en análisis profundo de `git diff HEAD` (21 archivos modificados, +383/-90 líneas) y `pom.xml` (versión 3.40.0 → 3.41.0).

## Novedades 3.40.0 (verificado en código)
- feat(chequeraPago): Enriquecimiento del modelo de dominio `ChequeraPago` con asociaciones a `TipoPago`, `Producto` y `ChequeraCuota`
  - Nuevos campos `TipoPago tipoPago`, `Producto producto`, `ChequeraCuota chequeraCuota` en el modelo de dominio `ChequeraPago`
  - `ChequeraPagoMapper`: inyecta `ProductoMapper` y `ChequeraCuotaMapper` para mapeo completo desde entidad JPA
  - `ChequeraPagoResponse`: expone los 3 objetos asociados en respuestas REST
  - `ChequeraPagoDtoMapper`: mapea las asociaciones del dominio al DTO

> Basado en análisis profundo de `git diff HEAD` (4 archivos staged, +21/-0 líneas) y `pom.xml` (versión 3.38.0 → 3.40.0).

## Novedades 3.39.0 (verificado en código)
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
- refactor(claseChequeraEntity): `ClaseChequeraEntity` implementa `Jsonifyable` en lugar de definir `jsonify()` manualmente
- fix(docs): Registrado diagrama `hexagonal-politicaArancelaria.mmd` en pipeline `script.js`

> Basado en análisis profundo de `git diff HEAD` (13 archivos staged, +66/-5 líneas) y `pom.xml` (versión 3.38.0 → 3.39.0).

## Novedades 3.38.0 (verificado en código)
- feat(chequeraCuota): Nuevo caso de uso `GetCuotaActualUseCase` para obtener la cuota vigente por fecha
  - Filtra cuotas por `vencimiento1` o `vencimiento2` anterior a `fechaActual`
  - Resuelve `chequeraId` si es null, delegando a `ChequeraSerieService.findByUnique()`
  - Nuevo endpoint: `GET /chequeraCuota/cuotaActual/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{productoId}/{alternativaId}`
- feat(politicaArancelaria): Nuevo parámetro `plazo` (días) en endpoint de recálculo de cuota
  - Endpoint: `GET .../politicaArancelaria/recalculate/cuota/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{productoId}/{alternativaId}/{cuotaId}/plazo/{dias}`
  - Nuevo DTO `PoliticaArancelariaResponse` con 28 campos + `PoliticaArancelariaDtoMapper`
  - `RecalculateCuotaByUniqueIndexUseCaseImpl`: compara importe3 con cuota de referencia, actualiza vencimiento3 con plazo días
- feat(mercadoPago): Nuevos endpoints batch para contextos MercadoPago
  - `GET /mercadoPagoCore/makeContextsChequera/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}`: crea contextos MP para cuotas pendientes
  - `PUT /mercadoPagoCore/updateContexts`: actualiza lista de contextos MP en batch
- feat(chequeraCuota): Enriquecimiento del `@EntityGraph` con 9 asociaciones anidadas adicionales (evita LazyInitializationException)
- fix(docs): Eliminación de namespaces vacíos en 20 diagramas Mermaid + sanitizador en `script.js`

> Basado en análisis profundo de `git diff HEAD` (39 archivos staged, +284/-160 líneas) y `pom.xml` (versión 3.37.0 → 3.38.0).

## Novedades 3.37.0 (verificado en código)
- feat(chequeraPago): Nuevo módulo ChequeraPago con arquitectura hexagonal completa (12 casos de uso)
  - Modelo de dominio: `ChequeraPago` con 22 campos y método `getCuotaKey()`
  - 12 puertos de entrada: CRUD + búsquedas por chequera, cuota, tipo pago/fecha, pendientes factura, ID MercadoPago, orden, pagado
  - Puerto de salida: `ChequeraPagoRepository` con consultas complejas
  - Controlador REST: `ChequeraPagoController` con 8 endpoints bajo `/chequeraPago/`
  - Migración desde `ChequeraPago.kt` (Kotlin legacy) a dominio hexagonal Java puro
- feat(chequeraTotal): Nuevo módulo ChequeraTotal con arquitectura hexagonal completa (5 casos de uso)
  - Modelo de dominio: `ChequeraTotal` con campos `chequeraTotalId`, `facultadId`, `tipoChequeraId`, `chequeraSerieId`, `productoId`, `total`, `pagado`
  - 5 puertos de entrada: Create, Delete, FindAllByChequera, FindByUnique, Update
  - Puerto de salida: `ChequeraTotalRepository` con 6 métodos de CRUD
  - Controlador REST: `ChequeraTotalController` con 1 endpoint de lectura bajo `/chequeratotal/`
  - Migración desde `ChequeraTotal.java` (legacy) a dominio hexagonal
- feat(politicaArancelaria): Nuevo módulo PoliticaArancelaria bajo `/api/tesoreria/core/politicaArancelaria`
  - Puerto de entrada: `RecalculateCuotaByUniqueIndexUseCase` que delega a `ChequeraCuotaService.findByUnique()`
  - Controlador REST: `PoliticaArancelariaController` con endpoint `GET /recalculate/cuota/...`
  - Dependencia cross-module con `chequeraCuota`
- refactor(lectivo): `Lectivo` y `LectivoEntity` implementan `Jsonifyable` en lugar de definir `jsonify()` manualmente
- refactor(lectivo): DTOs migrados de `@Data` a `@Getter`/`@Setter`
- refactor(facade): `ChequeraService`, `PagoService` y `SpoterService` actualizados para usar servicios hexagonales `ChequeraPagoService` y `ChequeraTotalService`
- refactor(chequeraCuota): Eliminación de `ChequeraPago` duplicado, `ChequeraCuotaMapper` legacy, renombrado de caso de uso
- refactor(facturacionElectronica): `FacturacionElectronica.chequeraPago` cambiado a tipo `ChequeraPagoEntity` (hexagonal)
- refactor(docs): Namespace restructuring en 20 diagramas Mermaid existentes
- feat(docs): Nuevos diagramas Mermaid `hexagonal-chequeraPago.mmd`, `hexagonal-chequeraTotal.mmd`, `hexagonal-politicaArancelaria.mmd`

> Basado en análisis profundo de `git diff HEAD` (104 archivos staged, +1927/-859 líneas, incluyendo migración de ChequeraPago y ChequeraTotal a hexagonal + nuevo módulo PoliticaArancelaria) y `pom.xml` (versión 3.36.0 → 3.37.0).

## Novedades 3.36.0 (verificado en código)
- feat(compras/proveedorMovimiento): Nuevo módulo ProveedorMovimiento con arquitectura hexagonal completa (13 casos de uso)
  - Modelo de dominio: `ProveedorMovimiento` con campos para gestión de movimientos de proveedores
  - 13 puertos de entrada: CRUD + búsquedas por orden de pago, proveedor, comprobante, rango de fechas, eliminables, asignables, disponibles, ajuste de costos
  - Puerto de salida: `ProveedorMovimientoRepository` con consultas complejas
  - Controlador REST: `ProveedorMovimientoController` con 6 endpoints bajo `/proveedorMovimiento/`
- feat(compras/comprobante): Nuevo módulo Comprobante con arquitectura hexagonal completa (6 casos de uso)
  - Modelo de dominio: `Comprobante` con campos para tipos de comprobantes (AFIP, punto de venta, letra)
  - 6 puertos de entrada: Consultas por ID, tipo de transacción, orden de pago, y combinaciones
  - Controlador REST: `ComprobanteController` con rutas `/comprobante` y `/api/tesoreria/core/comprobante`
- feat(contable/cuentaMovimiento): Nuevo módulo CuentaMovimiento con arquitectura hexagonal completa (11 casos de uso)
  - Modelo de dominio: `CuentaMovimiento` con campos para asientos contables, implementa `Jsonifyable`
  - 11 puertos de entrada: CRUD + búsquedas por cuenta, asiento, rango de fechas, apertura; eliminación por ID, lista y asiento
  - Controlador REST: `CuentaMovimientoController` con rutas `/cuentaMovimiento` y `/api/tesoreria/core/cuentaMovimiento`
- feat(track): Nuevo módulo Track con arquitectura hexagonal completa (4 casos de uso)
  - Modelo de dominio: `Track` con campos `trackId`, `descripcion`, implementa `Jsonifyable`
  - 4 puertos de entrada: Create, GetAll, GetById, Delete
  - Controlador REST: `TrackController` con rutas `/track` y `/api/tesoreria/core/track`, endpoints CRUD completos
- refactor(compras): Reorganización de módulos Articulo, Proveedor y FacturaPendiente bajo `hexagonal/compras/`
- refactor(chequera): Reorganización del módulo Baja bajo `hexagonal/chequera/baja/`
- refactor(legacy): Eliminación de controllers, servicios, repositorios y modelos Kotlin legacy
- feat(docs): Nuevos diagramas Mermaid para módulos ProveedorMovimiento, Comprobante, CuentaMovimiento y Track; actualizados diagramas de baja, articulo, proveedor y facturaPendiente

> Basado en análisis profundo de `git diff HEAD` (200+ archivos staged, incluyendo reestructuración masiva + 4 nuevos módulos hexagonales) y `pom.xml` (versión 3.35.0 → 3.36.0).

## Novedades 3.35.0 (verificado en código)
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
- feat(docs): Nuevo diagrama Mermaid `hexagonal-usuario.mmd` para el módulo Usuario

> Basado en análisis profundo de `git diff HEAD` (30 archivos staged, +1000/-200 líneas, incluyendo migración completa del módulo Usuario a hexagonal) y `pom.xml` (versión 3.34.0 → 3.35.0).

## Novedades 3.34.0 (verificado en código)
- feat(chequeraCuota): Enriquecimiento del modelo de dominio `ChequeraCuota` con asociaciones a `Facultad` y `TipoChequera`
  - Nuevos campos `Facultad facultad` y `TipoChequera tipoChequera` en dominio, mapper, DTOs y respuesta REST
  - `ChequeraCuotaMapper` inyecta `FacultadMapper` y `TipoChequeraMapper` para mapeo completo
  - Actualización de constructores en `PreuniversitarioChequeraService` y `SpoterService`
- feat(facultad): Nuevo campo `guaraniResponsableAcademica` (Integer) en Facultad (domain, entity, mapper, DTOs)
- feat(util): Nueva interfaz `Jsonifyable` con método `jsonify()` por defecto — `ChequeraCuota` la implementa en lugar de definir `jsonify()` manualmente
- refactor(chequeraCuota): Añadido `@Slf4j` y logging debug en `GetChequeraCuotaByUniqueUseCaseImpl`
- fix(mappers): Null-safety en 16 mappers de persistencia hexagonal — previene `NullPointerException` en campos opcionales

> Basado en análisis profundo de `git diff HEAD` (16 archivos staged, +200/-161 líneas) y `pom.xml` (versión 3.33.0 → 3.34.0).

## Novedades 3.33.1 (verificado en código)
- fix(docs): Corregida sintaxis de genéricos Mermaid en 20 diagramas
  - Cambio de `~` (tilde) a `<>` (angle brackets) en todos los diagramas `hexagonal-*.mmd` y `sequence-consulta-articulos.mmd`
  - Sincroniza con sintaxis estándar Mermaid v10+, mejorando compatibilidad con parsers

> Basado en `git diff HEAD` (20 archivos modificados, +431/-431 líneas, cambios puramente sintácticos en documentación).

## Novedades 3.33.0 (verificado en código)
- feat(documento): Nuevo módulo Documento con arquitectura hexagonal completa
  - Modelo de dominio: `Documento` con campos `documentoId`, `nombre`
  - 2 puertos de entrada (`GetAllDocumentosUseCase`, `GetDocumentoByIdUseCase`), 2 casos de uso
  - Servicio de aplicación: `DocumentoService` con métodos `findAll()`, `findByDocumentoId(Integer)`
  - Adaptador JPA: `JpaDocumentoRepositoryAdapter` con `DocumentoMapper`, `DocumentoEntity` (Java reemplazando `Documento.kt`)
  - Controlador REST: `DocumentoController` con endpoints `GET /documento/` y `GET /documento/{documentoId}`
  - DTOs: `DocumentoRequest`, `DocumentoResponse`, `DocumentoDtoMapper`
  - `DocumentoException` movida a `hexagonal/documento/application/exception/`
- feat(preuniversitario): Integración de `DocumentoService` en `PreuniversitarioChequeraService.create()`
  - Validación de `tipoDocumento` > 1 contra BD con fallback a documentoId=1
  - Previene errores de integridad referencial al crear chequeras desde Guarani
- feat(docs): Nuevo diagrama Mermaid `hexagonal-documento.mmd` para el módulo Documento

> Basado en análisis profundo de `git diff HEAD` (21 archivos, +337/-120 líneas, incluyendo migración completa del módulo Documento a hexagonal + integración en PreuniversitarioChequeraService) y `pom.xml` (versión 3.32.2 → 3.33.0).

## Novedades 3.32.2 (verificado en código)
- fix(domicilio): Null-safety en campos email de `JpaDomicilioRepositoryAdapter` y `DomicilioMapper`
  - `JpaDomicilioRepositoryAdapter.update()`: Asigna string vacío si `emailPersonal` o `emailInstitucional` es null al actualizar domicilio en BD
  - `DomicilioMapper.toEntity()`: Asigna string vacío si `emailPersonal` o `emailInstitucional` es null en el mapeo dominio → entidad
  - Previene `NullPointerException` en persistencia de domicilios cuando los campos email no están informados

> Basado en análisis profundo de `git diff HEAD` (2 archivos modificados, +8/-8 líneas) y `pom.xml` (versión 3.32.1 → 3.32.2).

## Novedades 3.32.1 (verificado en código)
- fix(preuniversitario): Null-safety en creación de persona/domicilio y envío de chequera preuniversitaria
  - `PreuniversitarioChequeraService.create()`: Maneja `PersonaException` y `DomicilioException` con retorno null controlado
  - `CreatePreuniversitarioUseCaseImpl.createPreuniversitario()`: Valida null de `chequeraSerie` antes de enviar mail
  - Evita `NullPointerException` y envío de chequeras incompletas cuando falla la creación de persona o domicilio desde Guarani

> Basado en análisis profundo de `git diff HEAD` (2 archivos modificados, +17/-0 líneas) y `pom.xml` (versión 3.32.0 → 3.32.1).

## Novedades 3.32.0 (verificado en código)
- feat(mercadopagoContext): Integración de pago MercadoPago con ReservaVacante en `ProcessPaymentEventUseCaseImpl`
  - Nuevo flujo condicional: si `MercadoPagoContext.reservaVacanteId != null`, procesa el pago como reserva de vacante en lugar de cuota
  - Al recibir evento `approved`, actualiza el estado de `ReservaVacante` a `"pagado"` vía `ReservaVacanteService`
  - Nuevo campo `reservaVacanteId` (UUID) en `PaymentProcessedEvent`
- feat(reservaVacante): Nuevo `UpdateReservaVacanteUseCase` con implementación y adaptador JPA
  - Nuevo método `updateReservaVacante(ReservaVacante, UUID)` en `ReservaVacanteService`
  - Nuevo método `update(ReservaVacante, UUID)` en `ReservaVacanteRepository` y `JpaReservaVacanteRepositoryAdapter`
- feat(docs): Diagrama hexagonal-reservaVacante.mmd actualizado con UpdateReservaVacanteUseCase

> Basado en análisis profundo de `git diff HEAD` (8 archivos modificados, +68/-15 líneas) y `pom.xml` (versión 3.31.0 → 3.32.0).

## Novedades 3.31.0 (verificado en código)
- feat(lectivoTotalImputacion): Nuevo caso de uso `FindAllByLectivoUseCase` y endpoint `GET /lectivo/{lectivoId}`
  - Nuevo puerto de entrada: `FindAllByLectivoUseCase` con método `findAllByLectivo(Integer lectivoId)`
  - Nueva implementación: `FindAllByLectivoUseCaseImpl`
  - Nuevo método `findAllByLectivo(Integer)` en `LectivoTotalImputacionRepository` y adaptador JPA
  - Nuevo endpoint: `GET /api/tesoreria/core/lectivototalimputacion/lectivo/{lectivoId}`
  - Nueva ruta base alternativa: `/api/tesoreria/core/lectivototalimputacion`
- feat(lectivoTotalImputacion): Enriquecimiento del modelo de dominio con asociaciones a `Facultad`, `Lectivo`, `TipoChequera`, `Producto` y `Cuenta`
  - `LectivoTotalImputacion` domain model: nuevos campos `facultad`, `lectivo`, `tipoChequera`, `producto`, `cuenta`
  - `LectivoTotalImputacionEntity`: corregido `@JoinColumn` de `columnDefinition` a `name` (fix JPA)
  - `LectivoTotalImputacionResponse`: expone objetos completos de asociaciones en respuestas REST
  - `LectivoTotalImputacionMapper`: inyecta 5 mappers de dominio para mapear asociaciones
- feat(lectivoTotalImputacion): Refactorización de controller con `ResponseEntity.ok()` y `ResponseEntity.notFound().build()`
- feat(tests): 8 nuevos tests unitarios y de integración para el módulo LectivoTotalImputacion (controller, service, use cases, mappers, repository)
- feat(deps): Nuevas dependencias `spring-boot-starter-data-jpa-test` y `spring-boot-starter-webmvc-test`
- fix(test): Agregado parámetro H2 `INIT=SET REFERENTIAL_INTEGRITY FALSE` en test application.yml

> Basado en análisis profundo de `git diff HEAD` (25 archivos modificados, +1071/-14 líneas) y `pom.xml` (versión 3.30.0 → 3.31.0).

## Novedades 3.30.0 (verificado en código)
- feat(producto): Nuevo módulo Producto con arquitectura hexagonal completa
  - Modelo de dominio con campos `productoId`, `nombre`
  - 2 puertos de entrada, casos de uso, DTOs, mapper, controlador REST, excepción
  - `ProductoEntity.java` reemplaza `Producto.kt` (Kotlin legacy)
- feat(tipoChequera): Nuevo módulo TipoChequera con arquitectura hexagonal completa
  - Modelo de dominio con 11 campos, relaciones a `Geografica` y `ClaseChequera`
  - 11 puertos de entrada, 11 casos de uso individuales, DTOs, mapper, controlador REST (9 endpoints), excepción
  - `TipoChequeraEntity.java` reemplaza `TipoChequera.kt` (Kotlin legacy)
- feat(lectivo): Nuevo módulo Lectivo con arquitectura hexagonal completa
  - Modelo de dominio con campos `lectivoId`, `nombre`, `fechaInicio`, `fechaFinal`
  - 8 puertos de entrada, 8 casos de uso individuales, DTOs, mapper, controlador REST (7 endpoints), excepción
  - `LectivoEntity.java` reemplaza `Lectivo.kt` (Kotlin legacy)
- feat(lectivoTotalImputacion): Nuevo módulo LectivoTotalImputacion con arquitectura hexagonal completa
  - Modelo de dominio con campos `lectivoTotalImputacionId`, `facultadId`, `lectivoId`, `tipoChequeraId`, `productoId`, `cuenta`
  - 4 puertos de entrada, 4 casos de uso, DTOs, mapper, controlador REST, excepción
- feat(claseChequera): Nuevo módulo ClaseChequera con arquitectura hexagonal completa
  - Modelo de dominio con campos `claseChequeraId`, `nombre`, `preuniversitario`, `grado`, `posgrado`, `curso`, `secundario`, `titulo`
  - 4 puertos de entrada, casos de uso, DTOs, mapper, controlador REST, excepción
  - `ClaseChequeraEntity.java` reemplaza `ClaseChequeraEntity.kt` (Kotlin legacy)
- feat(chequeraCuota): Migración completa a casos de uso individuales (20+)
  - Modelo de dominio enriquecido: nuevos campos `importe1Original`, `importe2/2Original`, `importe3/3Original`, `vencimiento2/3`, `codigoBarras`, `i2Of5`, `manual`, `tramoId`, `arancelTipoId`, relaciones a `Producto` y `ChequeraSerie`
  - Nuevos DTOs (`ChequeraCuotaRequest`/`Response`), `ChequeraCuotaDtoMapper`, `ChequeraCuotaCalculoDeudaService`
  - `ChequeraCuotaDeudaService` simplificado con `@RequiredArgsConstructor` y `.peek()`
- feat(chequeraSerie): Migración completa a casos de uso individuales (15+)
  - Modelo de dominio enriquecido: +20 nuevos campos, relaciones a `ArancelTipo`, `Domicilio`, `Facultad`, `Geografica`, `Lectivo`, `Persona`, `TipoChequera`
  - Nuevos DTOs (`ChequeraSerieRequest`/`Response`), `ChequeraSerieDtoMapper`, `JpaChequeraSerieRepositoryAdapter`
- feat(arancelTipo): Migración a 9 casos de uso individuales con repositorio y mapper propios
- feat(arancelPorcentaje): Migración a 4 casos de uso individuales con repositorio y mapper propios
- refactor(package): Reorganización masiva de módulos bajo `hexagonal/chequera/`
  - `arancelTipo`, `arancelPorcentaje`, `chequeraCuota`, `chequeraSerie`, `producto`, `tipoChequera` movidos a `hexagonal/chequera/`
  - Actualización de imports en +130 archivos del proyecto
- refactor(cuenta): Reorganización de paquete a `hexagonal/contable/cuenta/`
- refactor(exception): 9 excepciones movidas de `core/exception/` a sus respectivos módulos hexagonales
- chore(docs): Nuevos diagramas Mermaid para Producto, TipoChequera, Lectivo; actualizados ChequeraSerie (de flowchart a classDiagram), ChequeraCuota (a classDiagram), ClaseChequera

> Basado en análisis profundo de `git diff HEAD` (146 archivos, +4387/-1264 líneas, incluyendo migración masiva de 6 módulos a hexagonal + paquete contable) y `pom.xml` (versión 3.29.0 → 3.30.0).

## Novedades 3.29.0 (verificado en código)
- feat(Tool): Actualizados mappings de propuesta a facultadId en `Tool.convert2Tesium()`
  - Nuevas propuestas: 70, 111, 125-134 → facultad 1; 72, 121-123 → facultad 2; 74, 120 → facultad 3; 75, 112-118 → facultad 4; 68, 124 → facultad 5
  - Eliminados mappings legacy (109, 73, 108) reemplazados por valores actualizados
  - Amplía cobertura de carreras/sedes del sistema Guarani
- refactor(arancelTipo): Migración completa del módulo ArancelTipo a arquitectura hexagonal
  - Eliminación de `ArancelTipo.kt` (Kotlin) y creación de `ArancelTipoEntity.java` con Lombok
  - `ArancelTipoService` y `ArancelTipoController` movidos a `hexagonal/arancelTipo/`
  - Actualización de referencias en todas las vistas JPA y servicios facade
- refactor(arancelPorcentaje): Migración completa del módulo ArancelPorcentaje a arquitectura hexagonal
  - Eliminación de `ArancelPorcentaje.kt` (Kotlin) y creación de `ArancelPorcentajeEntity.java`
  - Nuevos `ArancelPorcentajeService` y `ArancelPorcentajeController` en `hexagonal/arancelPorcentaje/`
- refactor(asiento): Migración completa del módulo Asiento a arquitectura hexagonal
  - Eliminación de `Asiento.kt` (Kotlin) y creación de `AsientoEntity.java` con Lombok Builder
  - `AsientoService` y `AsientoException` movidos a `hexagonal/asiento/`
  - `ContabilidadService` y `CostoService` actualizados para usar `AsientoEntity`
- refactor(alumnoGuarani): Simplificación del mapper DTO y extracción de lógica de chequera
  - Eliminación de 7 DTOs de infraestructura (ContactoGuarani, DocumentoPrincipalGuarani, PersonaGuarani, PropuestaGuarani, PropuestaTipoGuarani, TipoDocumentoGuarani, UbicacionGuarani)
  - `AlumnoGuaraniDtoMapper` simplificado: eliminados 7 métodos de mapeo recursivo
  - Nueva lógica de creación de chequera extraída a `PreuniversitarioChequeraService`
- refactor(baja): `BajaException` migrado a `hexagonal/baja/application/exception/`
- refactor(chequeraSerie): `ChequeraSerieMapper` movido a `hexagonal/chequeraSerie/infrastructure/web/mapper/`
- chore(docs): Nuevos diagramas Mermaid para módulos ArancelTipo, ArancelPorcentaje y Asiento

> Basado en análisis profundo de `git diff HEAD` (64 archivos modificados, +693/-1075 líneas, incluyendo cambios locales en Tool.java) y `pom.xml` (versión 3.28.0 → 3.29.0).

## Novedades 3.28.0 (verificado en código)
- feat(guarani): Nuevo módulo `alumnoGuarani` con arquitectura hexagonal para integración con sistema Guarani
  - Modelo de dominio `AlumnoGuarani` (aggregate root) con sub-modelos `PersonaGuarani`, `DocumentoPrincipalGuarani`, `TipoDocumentoGuarani`, `ContactoGuarani`, `UbicacionGuarani`, `PropuestaGuarani`, `PropuestaTipoGuarani`
  - Puertos de entrada: `CreatePreuniversitarioUseCase`, `CheckAllPreuniversitarioWithoutChequeraUseCase`
  - Casos de uso: `CreatePreuniversitarioUseCaseImpl` (orquestación completa de creación de chequera preuniversitaria) y `CheckAllPreuniversitarioWithoutChequeraUseCaseImpl` (detección de preuniversitarios sin chequera)
  - Servicio de aplicación: `AlumnoGuaraniService`
  - Controlador REST: `AlumnoGuaraniController` con endpoints `POST /api/tesoreria/core/guarani/alumno/create/preuniversitario` y `POST /api/tesoreria/core/guarani/alumno/desmarcar/enviadas`
  - DTOs: `AlumnoGuaraniRequest`, `AlumnoDeteccionRequest`, `ChequeraContextFromGuaraniInternal`, y DTOs para cada sub-modelo
  - Mapper: `AlumnoGuaraniDtoMapper` con mapeo recursivo del árbol anidado DTO ↔ dominio
- feat(guarani): Nueva utilidad `Tool.convert2Tesium()` para conversión de ubicación/propuesta Guarani a contexto Tesoreria
- chore(deps): Eliminada dependencia explícita `spring-boot-starter-log4j2` (gestionada por Spring Boot parent POM)

> Basado en análisis profundo de `git diff HEAD` (29 archivos modificados, +1205/-12 líneas) y `pom.xml` (versión 3.27.0 → 3.28.0).

## Novedades 3.27.0 (verificado en código)
- feat(reservaVacante): Extendido `vencimiento` de 2 a 60 días en la creación de reserva de vacante
  - Cambio de `plusDays(2)` a `plusDays(60)` en `CreateReservaVacanteUseCaseImpl.createReservaVacante()`
  - Proporciona ventana más flexible para completar el pago de la reserva
- feat(reservaVacante): `importe` personalizable desde `ReservaVacanteRequest`
  - Nuevo campo `BigDecimal importe` en `ReservaVacanteRequest`
  - Si se especifica y es distinto de cero, sobreescribe `Campanha.getValorReserva()`
- feat(reservaVacante): Nuevo método `jsonify()` en `ReservaVacanteRequest` para logging estructurado
- feat(reservaVacante): Nuevo log debug con `jsonify()` de `ReservaVacanteRequest` en `CreateReservaVacanteUseCaseImpl`
- fix(domicilio): Agregado `@JsonFormat` faltante en campo `fecha` de `Domicilio`, `DomicilioRequest` y `DomicilioResponse`
  - Completa la corrección ISO 8601 iniciada en v3.26.1 para el módulo Domicilio

> Basado en análisis profundo de `git diff HEAD --cached` (5 archivos modificados) y `pom.xml` (versión 3.26.1 → 3.27.0).

## Novedades 3.26.1 (verificado en código)
- fix(core): Extendida corrección ISO 8601 a todas las entidades del proyecto (61 archivos)
  - Migración del patrón `@JsonFormat` de `yyyy-MM-dd'T'HH:mm:ssZ` a `yyyy-MM-dd'T'HH:mm:ssXX` en todos los modelos Java y Kotlin
  - Afecta modelos de dominio, entidades JPA, DTOs y vistas en `model/`, `kotlin/model/` y `hexagonal/*/entity/`
  - Garantiza cumplimiento completo con el estándar ISO 8601 en todas las fechas serializadas

> Basado en análisis profundo de `git diff HEAD` (61 archivos modificados, +115/-115 líneas) y `pom.xml` (versión 3.26.0 → 3.26.1).

## Novedades 3.26.0 (verificado en código)
- feat(mercadopagoContext): Nuevo `FindActiveByReservaVacanteIdUseCase` para recuperar contexto MP activo por `reservaVacanteId` (UUID)
  - Nuevo puerto de entrada, implementación, método en repositorio (`findByReservaVacanteIdAndActivo`), método JPA y adaptador
- feat(mercadopagoContext): Nuevo `PreferenceVacanteClient` Feign client para crear preferencias de vacantes
- feat(mercadopagoContext): `MercadoPagoContext` domain model con `jsonify()` para logging estructurado
- feat(reservaVacante): Integración con MercadoPago al crear reserva — nuevo `MercadoPagoCoreService.createContextVacante()` y `PreferenceVacanteClient.createPreference()`
- feat(reservaVacante): Nuevo campo `Campanha campanha` en modelo de dominio `ReservaVacante`
- feat(reservaVacante): `ReservaVacanteResponse` mejorado con `initPoint` desde MercadoPagoContext
  - `ReservaVacanteDtoMapper` ahora inyecta `MercadoPagoContextService` para resolver `initPoint`
- feat(reservaVacante): `FindReservaVacanteUseCaseImpl` ahora enriquece con `Campanha` y logging con `jsonify()`
- fix(chequeraCuota/mercadopagoContext): Formato de fecha ISO 8601 unificado a `yyyy-MM-dd'T'HH:mm:ssXX` en todas las entidades
- fix(mercadopagoContext): Corregida lógica `isCuotaAvailable()` — comparación `!=` → `==` para campos `pagado`, `baja`, `compensada`
- refactor(mercadopagoContext): Renombrado `makeContext()` → `makeContextCuota()` en `MercadoPagoCoreService` y `MercadoPagoCoreController`
- refactor(reservaVacante): Eliminado `@Transactional` de `CreateReservaVacanteUseCaseImpl`
- refactor(dto): `UMPreferenceMPDto` extendido con campo `ReservaVacante`

> Basado en análisis profundo de `git diff HEAD` (21 archivos modificados, +166/-19 líneas) y `pom.xml` (versión 3.25.0 → 3.26.0).

## Novedades 3.25.0 (verificado en código)
- feat(mercadoPagoContext): New `reservaVacanteId` (UUID) field and domain associations `ChequeraCuota`/`ReservaVacante`
  - `MercadoPagoContext.domain.model.MercadoPagoContext`: nuevos campos `reservaVacanteId`, `chequeraCuota`, `reservaVacante`
  - `MercadoPagoContextEntity`: nuevo campo `reservaVacanteId`, relaciones `@OneToOne` a `ChequeraCuotaEntity` y `ReservaVacanteEntity`
  - `MercadoPagoContextMapper`: mapeo bidireccional con inyección de `ChequeraCuotaMapper` y `ReservaVacanteMapper`
  - `MercadoPagoContextRequest`/`MercadoPagoContextResponse`: exponen `reservaVacanteId` en API REST
  - `MercadoPagoContextDtoMapper`: mapeo de `reservaVacanteId` y asociaciones de dominio
- feat(chequeraCuota): Nueva entidad Java `ChequeraCuotaEntity` reemplazando `ChequeraCuotaEntity.kt` (Kotlin)
  - `ChequeraCuotaEntity.java` en `hexagonal/chequeraCuota/infrastructure/persistence/entity/` con Lombok
  - Extiende `Auditable`, mapeo a tabla `chequera_cuota` con `@UniqueConstraint`
  - `ChequeraCuotaMapper.toDomain()` actualizado para usar nueva entidad Java
  - +20 archivos actualizados (servicios, controladores, facade)
- refactor(chequeraSerie): Modelo `ChequeraSerie` movido al módulo hexagonal correcto
  - De `hexagonal/chequeraCuota/domain/model/` a `hexagonal/chequeraSerie/domain/model/`
  - Imports actualizados en `ChequeraCuotaService`, `CalculateDeudaUseCase`, `GetDeudaPersonaUseCaseImpl`, `ChequeraSerieMapper`

> Basado en análisis profundo de `git diff HEAD` (30+ archivos modificados, +410/-230 líneas) y `pom.xml` (versión 3.24.0 → 3.25.0).

## Novedades 3.24.0 (verificado en código)
- feat(reservaVacante): Nuevo `FindReservaVacanteUseCase` con endpoint `GET /{reservaVacanteId}`
  - Nuevo puerto de entrada: `FindReservaVacanteUseCase` con método `findByReservaVacanteId(UUID)`
  - Nuevo caso de uso: `FindReservaVacanteUseCaseImpl` que busca reserva + persona + domicilio
  - Nuevo endpoint en `ReservaVacanteController`: `GET /api/tesoreria/core/umhub/reservaVacante/{reservaVacanteId}`
  - Integración con `PersonaService` y `DomicilioService` para enriquecer respuesta
- feat(reservaVacante): Nuevos campos `importe` (BigDecimal) y `vencimiento` (OffsetDateTime)
  - `CreateReservaVacanteUseCaseImpl`: importe desde `Campanha.getValorReserva()`, vencimiento a 2 días UTC-3
- feat(campanha): Nuevo campo `valorReserva` (BigDecimal) en modelo `Campanha`, entity, mappers, DTOs y adaptador
- refactor(domicilio): Migración completa del módulo Domicilio a arquitectura hexagonal
  - `Domicilio` (Kotlin) → `Domicilio` (dominio Java) en `hexagonal/domicilio/domain/model/`
  - `DomicilioService` movido a `hexagonal/domicilio/application/service/`
  - Método `add(Domicilio, boolean)` → `create(Domicilio)`, `update(Domicilio, Long, boolean)` → `update(Long, Domicilio)`
  - `DomicilioException` movido a `hexagonal/domicilio/application/exception/`
- refactor(persona): Migración del modelo `PersonaEntity` → `Persona` domain model en `hexagonal/persona/`
  - Método `add(PersonaEntity)` → `create(Persona)` con retorno `Persona`
- refactor(mercadoPagoContext): Migración completa a hexagonal
  - `MercadoPagoContext` → `hexagonal/mercadoPagoContext/domain/model/`
  - `MercadoPagoContextService` → `hexagonal/mercadoPagoContext/application/service/`
- refactor(chequeraCuota): Renombrado `ChequeraCuota` (Kotlin) → `ChequeraCuotaEntity` (Java) en servicios
- refactor(logging): Eliminación de 15 métodos privados `log*()` con Jackson manual → `jsonify()` inline
- refactor(payPerTic): `PayPerTicFileService` migrado a `@RequiredArgsConstructor`, tipos `Integer` → `int`
- refactor(sincronize): Actualizado para nueva API `DomicilioService` hexagonal (create/update)
- chore(banner): Simplificación de banner.txt
- chore(deps): Actualización de dependencias: log4j2 4.0.5→4.1.0, mysql-connector 9.6.0→9.7.0, guava 33.5.0→33.6.0-jre, springdoc 3.0.2→3.0.3, openpdf 3.0.3→3.0.5, nueva propiedad lombok.version 1.18.38

> Basado en análisis profundo de `git diff HEAD` (20+ archivos modificados), `pom.xml` y cambios locales no commiteados.

## Novedades 3.23.0 (verificado en código)
- feat(campanha): Nuevo campo `created` (LocalDateTime) en modelo `Campanha`
  - `Campanha.domain.model.Campanha`: nuevo campo `created` para fecha de creación
  - `CampanhaResponse`: expone el campo `created` en respuestas REST
  - `CampanhaMapper` y `CampanhaDtoMapper`: mapeo bidireccional del campo `created`
- refactor(campanha): Actualización parcial (partial update) en `JpaCampanhaRepositoryAdapter.update()`
  - Cambio de reemplazo completo de entidad a carga de entidad existente con actualización selectiva de campos no nulos

> Basado en análisis profundo de `git diff HEAD` (5 archivos modificados, +20/-8 líneas).

## Novedades 3.22.0 (verificado en código)
- feat(campanha): Nuevo módulo Campanha con arquitectura hexagonal completa bajo `hexagonal/umhub/campanha/`
  - Modelo de dominio: `Campanha` con campos `campanhaId` (UUID), `nombre`, `activa`
  - Puertos de entrada: `CreateCampanhaUseCase`, `GetCampanhaByIdUseCase`, `GetAllCampanhasUseCase`, `UpdateCampanhaUseCase`, `DeleteCampanhaUseCase`
  - Puerto de salida: `CampanhaRepository` con métodos CRUD
  - Casos de uso: `CreateCampanhaUseCaseImpl`, `GetCampanhaByIdUseCaseImpl`, `GetAllCampanhasUseCaseImpl`, `UpdateCampanhaUseCaseImpl`, `DeleteCampanhaUseCaseImpl`
  - Servicio de aplicación: `CampanhaService` con delegación a casos de uso
  - Adaptador JPA: `JpaCampanhaRepositoryAdapter` con `CampanhaMapper` para conversión dominio ↔ entidad
  - Entidad JPA: `CampanhaEntity` extends `Auditable`, mapeo a tabla `campanha`
  - Repositorio JPA: `JpaCampanhaRepository` con consultas por ID
  - Controlador REST: `CampanhaController` con endpoints CRUD bajo `GET/POST/PUT/DELETE /api/tesoreria/umhub/campanha/`
  - DTOs: `CampanhaRequest`, `CampanhaResponse`
  - DTO Mapper: `CampanhaDtoMapper` para conversión DTO ↔ dominio
  - Excepción: `CampanhaException`
- chore(deps): Actualización de Spring Boot 4.0.6 → 4.1.0, Kotlin 2.3.21 → 2.4.0, Spring Cloud 2025.1.0 → 2025.1.2
- refactor(service): Migración de `ChequeraIncompletaService` a inyección por constructor con `@RequiredArgsConstructor`

> Basado en análisis profundo de `git diff HEAD` (25 archivos modificados, +488/-6 líneas).

## Novedades 3.21.2 (verificado en código)
- fix(model): Agregada anotación `@Serial` a `serialVersionUID` en clases serializables
  - `PersonaBeneficiario`, `ChequeraIncompleta`, `ChequeraKey`, `ChequeraPreuniv` ahora usan `@Serial` para metadatos de serialización
- refactor(model): Renombrado de campo `personaEntity` a `persona` en clases de modelo para consistencia de nomenclatura
  - `PersonaBeneficiario`, `ChequeraIncompleta`, `ChequeraKey`, `ChequeraPreuniv`: campo `personaEntity` → `persona`
  - `SheetService`: Referencias actualizadas de `getPersonaEntity()` → `getPersona()`
  - Consistencia con la convención de `ContratoEntity` establecida en v3.20.0

> Basado en análisis profundo de `git diff HEAD` (5 archivos modificados, +17/-9 líneas).

## Novedades 3.21.1 (verificado en código)
- fix(tables): Agregadas anotaciones `@Table(name = ...)` faltantes en `BajaEntity` y `ChequeraSerieEntity`
  - `BajaEntity` con `@Table(name = "baja")` para mapeo explícito de tabla
  - `ChequeraSerieEntity` con `@Table(name = "chequera_serie")` para referencia explícita de tabla
- fix(chequeraSerie): Excluidas chequeras "dadas de baja" en consulta `findLastPreuniversitario`
  - Cambio de `findFirstBy...` (resultado único) a `findAllBy...` (lista) con filtro post-query de bajas
  - Nueva dependencia `BajaService` en `ChequeraSerieService` para verificar registros de baja
  - Previene retorno de chequeras con soft-delete como último preuniversitario
- chore(deps): Eliminado versionado explícito de `commons-lang3` (gestionado por Spring Boot parent POM 4.0.6)

> Basado en análisis profundo de `git diff HEAD` (5 archivos modificados, +21/-10 líneas).

## Novedades 3.21.0 (verificado en código)
- refactor(chequeraSerie): Migración completa del módulo ChequeraSerie a arquitectura hexagonal con Java
  - Eliminación de `ChequeraSerie.kt` (Kotlin) y creación de `ChequeraSerieEntity.java` con anotaciones Lombok
  - `ChequeraSerieService` y `ChequeraSerieController` movidos a `hexagonal/chequeraSerie/`
  - Actualización de referencias en +25 archivos (`PersonaService`, `ChequeraCuota`/`ChequeraCuotaReemplazo`/`ChequeraCuotaDeuda` en Kotlin, todos los servicios facade)
  - Eliminación de repositorio legacy `ChequeraSerieRepository.java`
- refactor(baja): Migración completa del módulo Baja a arquitectura hexagonal con Java
  - Eliminación de `Baja.kt` (Kotlin) y creación de `BajaEntity.java` con anotaciones Lombok
  - `BajaService` y `BajaController` movidos a `hexagonal/baja/`
  - Eliminación de repositorio legacy `BajaRepository.java`

> Basado en análisis profundo de `git diff HEAD` (34 archivos modificados, +598/-554 líneas).

## Novedades 3.20.0 (verificado en código)
- refactor(contrato): Renombrado de campo `personaEntity` a `persona` en `ContratoEntity`
  - Campo de relación `@ManyToOne` renombrado para consistencia de nomenclatura
  - `SheetService` actualizado para usar `getPersona()` en generación de hojas de cálculo
- refactor(chequeraSerie): Renombrado de campo `personaEntity` a `persona` en `ChequeraSerieAlta` y `ChequeraSerieAltaFull`
  - Consistencia de nomenclatura con `ContratoEntity`
  - `ChequeraSerieAltaFullService` actualizado con null-safe `Objects.requireNonNull()`

> Basado en análisis profundo de `git diff HEAD` (5 archivos modificados, +8/-7 líneas).

## Novedades 3.19.1 (verificado en código)
- fix(chequeraCuota): Agregado filtro `baja=0` en consulta de cuotas filtradas para excluir registros soft-deleted
  - Nueva query `findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaIdAndBajaAndImporte1GreaterThan` en `ChequeraCuotaRepository`
  - `ChequeraCuotaService` actualizado para usar la nueva query con `baja = (byte) 0`
  - Previene retorno de registros con soft-delete en resultados de cuotas

> Basado en análisis profundo de `git diff HEAD` (2 archivos modificados, +12/-2 líneas).

## Novedades 3.19.0 (verificado en código)
- feat(contrato): Nuevo módulo Contrato con arquitectura hexagonal completa
  - Modelo de dominio: `Contrato` con campos `contratoId`, `personaId`, `documentoId`, `desde`, `facultadId`, `planId`, `materiaId`, `geograficaId`, `cargoMateriaId`, `primerVencimiento`, `cargo`, `montoFijo`, `canonMensual`, `canonMensualSinAjuste`, `hasta`, `canonMensualLetras`, `canonTotal`, `canonTotalLetras`, `meses`, `mesesLetras`, `ajuste`
  - Puertos de entrada (9): `CreateContratoUseCase`, `DeleteContratoUseCase`, `GetAllContratosAjustablesUseCase`, `GetAllContratosByFacultadUseCase`, `GetAllContratosByPersonaUseCase`, `GetAllContratosVigentesUseCase`, `GetContratoByIdUseCase`, `SaveAllContratosUseCase`, `UpdateContratoUseCase`
  - Puerto de salida: `ContratoRepository` con métodos CRUD y búsquedas por facultad, persona, ajustable y vigente
  - Casos de uso: Implementaciones completas en `application/usecases/` con inyección de dependencias
  - Servicio de aplicación: `ContratoService` con delegación a casos de uso y retornos `Optional`
  - Adaptador JPA: `JpaContratoRepositoryAdapter` con mapeo dominio ↔ entidad
  - Repositorio JPA: `JpaContratoRepository` con consultas especializadas
  - Mapper: `ContratoMapper` para conversión entidad ↔ dominio
  - Controlador REST: `ContratoController` con endpoints `GET /contrato/ajustable/{referencia}`, `GET /contrato/vigente/{referencia}`, `GET /contrato/persona/{personaId}/{documentoId}`, `GET /contrato/{contratoId}`, `PUT /contrato/{contratoId}`, `PUT /contrato/`
  - DTOs: `ContratoRequest` y `ContratoResponse`
  - DTO Mapper: `ContratoDtoMapper` para conversión DTO ↔ dominio
- refactor(contrato): Migración completa de módulo Contrato a arquitectura hexagonal
  - Eliminación de `Contrato.java` (modelo legacy) del paquete `core/model/`
  - Eliminación de `ContratoRepository.java` del paquete `core/repository/`
  - Eliminación de `ContratoService.java` del paquete `core/service/`
  - Eliminación de `ContratoController.java` del paquete `core/controller/`
  - Actualización de ~10+ archivos que referenciaban `um.tesoreria.core.model.Contrato` para usar la nueva estructura hexagonal
  - Migración de `ContratoEntity` de `@Data` a `@Getter`/`@Setter`/`@Builder` para consistencia

> Basado en análisis profundo de `git diff HEAD` (39 archivos, +793/-229 líneas).

## Novedades 3.18.0 (verificado en código)
- feat(facultad): Nuevo módulo Facultad con arquitectura hexagonal completa
  - Modelo de dominio: `Facultad` con campos `facultadId`, `nombre`, `codigoempresa`, `server`, `dbadm`, `dsn`, `cuentacontable`, `apiserver`, `apiport`, `fechaAuditoria`, `usuarioAuditoria`
  - Puertos de entrada: `GetAllFacultadesUseCase`, `GetFacultadByIdUseCase`, `GetFacultadesFiltradasUseCase`
  - Puerto de salida: `FacultadRepository` con métodos `findAll()`, `findAllIn(List<Integer>)`, `findById(Integer)`
  - Casos de uso: `GetAllFacultadesUseCaseImpl`, `GetFacultadByIdUseCaseImpl`, `GetFacultadesFiltradasUseCaseImpl`
  - Servicio de aplicación: `FacultadService` con métodos `findAll()`, `findFacultades()`, `findByFacultadId(Integer)`, y métodos legacy `findAllByLectivoId`, `findAllByPersona`, `findAllByDisenho`
  - Adaptador JPA: `JpaFacultadRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `FacultadEntity` con anotaciones Lombok, `@Table(name = "facultad")`, herencia de `Auditable`
  - Repositorio JPA: `JpaFacultadRepository` con `findAllByFacultadIdIn` y `findByFacultadId`
  - Mapper: `FacultadMapper` para conversión entidad → dominio
  - Controlador REST: `FacultadController` con endpoints `GET /facultad/`, `GET /facultad/facultades`, `GET /facultad/{facultadId}`, y legacy `GET /facultad/lectivo/{lectivoId}`, `GET /facultad/bypersona/{personaId}/{documentoId}/{lectivoId}`, `GET /facultad/disenho/{lectivoId}/{geograficaId}`
  - DTO: `FacultadResponse` para respuestas HTTP
  - DTO Mapper: `FacultadDtoMapper` para conversión dominio → DTO
- refactor(facultad): Migración completa de módulo Facultad a arquitectura hexagonal
  - Eliminación de `Facultad.kt` (Kotlin) del paquete `core/kotlin/model/`
  - Eliminación de `FacultadRepository.java` del paquete `core/repository/`
  - Eliminación de `FacultadService.java` del paquete `core/service/`
  - Eliminación de `FacultadController.java` del paquete `core/controller/`
  - Actualización de ~20+ archivos que referenciaban `um.tesoreria.core.kotlin.model.Facultad` para usar `FacultadEntity` del nuevo módulo hexagonal

> Basado en análisis profundo de `git diff HEAD` (nuevos archivos creados y eliminaciones de legacy).

## Novedades 3.17.0 (verificado en código)
- feat(dependencia): Nuevo módulo Dependencia con arquitectura hexagonal completa
  - Modelo de dominio: `Dependencia` con campos `dependenciaId`, `nombre`, `acronimo`, `facultadId`, `geograficaId`, `cuentaHonorariosPagar`, y relaciones a `Facultad`, `Geografica`, `Cuenta`
  - Puertos de entrada: `GetAllDependenciasUseCase`, `GetDependenciaByIdUseCase`, `UpdateDependenciaUseCase`
  - Puerto de salida: `DependenciaRepository` con métodos `findAll()`, `findById(Integer)`, `save(Dependencia)`
  - Casos de uso: `GetAllDependenciasUseCaseImpl`, `GetDependenciaByIdUseCaseImpl`, `UpdateDependenciaUseCaseImpl`
  - Servicio de aplicación: `DependenciaService` con métodos `findAll()`, `findByDependenciaId(Integer)`, `update(Integer, Dependencia)`
  - Adaptador JPA: `JpaDependenciaRepositoryAdapter` con mapeo dominio ↔ entidad y relaciones `@OneToOne`
  - Repositorio JPA: `JpaDependenciaRepository` con `findAllByOrderByNombre()` y `findByDependenciaId(Integer)`
  - Controlador REST: `DependenciaController` con endpoints `GET /dependencia/`, `GET /dependencia/{dependenciaId}`, `PUT /dependencia/{dependenciaId}`
  - DTOs: `DependenciaRequest` y `DependenciaResponse`
  - DTO Mapper: `DependenciaDtoMapper` para conversión DTO ↔ dominio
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

## Novedades 3.16.0 (verificado en código)
- feat(articulo): Enriquecimiento de respuestas con objeto `Cuenta` vía `CuentaService`
  - Nuevo campo `Cuenta cuenta` en `ArticuloSearchResponse` para incluir datos de cuenta asociada
  - Nuevo campo `articuloId` en `ArticuloRequest` para especificar ID en creación
  - Los endpoints `GET /articulo/{id}`, `POST /articulo/search` y `GET /articulo/page` ahora resuelven y adjuntan el objeto `Cuenta` completo
- refactor(articulo): Cambio de `@Data` a `@Getter`/`@Setter` en `Articulo` para mayor control de mutabilidad
- refactor(articulo): Renombrado de campo `cuenta` a `numeroCuenta` en `ArticuloSearch`, `ArticuloKey`, `ArticuloSearchResponse` y mappers
  - Compatibilidad BD asegurada vía `@Column(name = "cuenta")`
- refactor(dto): Uso de importación `OffsetDateTime` en lugar de FQCN en `ArticuloSearch` y `ArticuloSearchResponse`

> Basado en análisis profundo de `git diff HEAD` (8 archivos modificados, +72/-27 líneas).

## Novedades 3.15.0 (verificado en código)
- feat(facturaPendiente): Nuevo módulo FacturaPendiente con arquitectura hexagonal completa
  - Modelo de dominio: `FacturaPendiente` con campos `proveedorMovimientoId`, `razonSocial`, `cuit`, `cbu`, `fechaComprobante`, `fechaVencimiento`, `observaciones`, `comprobante`, `debita`, `prefijo`, `numeroComprobante`, `importeFactura`, `importePagado`
  - Puertos de entrada: `GetFacturasPendientesUseCase` con método `getFacturasPendientes(OffsetDateTime, OffsetDateTime)`
  - Puerto de salida: `FacturaPendienteRepository` con métodos `updateFechaPagoInProveedorPago()`, `findFacturasPendientes(OffsetDateTime, OffsetDateTime)`
  - Caso de uso: `GetFacturasPendientesUseCaseImpl` con lógica de negocio
  - Servicio de aplicación: `FacturaPendienteService` con método `findAllFacturasPendientesBetweenDates`
  - Adaptador JPA: `JpaFacturaPendienteRepositoryAdapter` con mapeo dominio ↔ entidad
  - Entidad JPA: `FacturaPendienteEntity` con anotaciones Lombok e `@Immutable`
  - Repositorio JPA: `JpaFacturaPendienteRepository` con consultas nativas
- feat(sheet): Actualización de `SheetService` para nuevos campos en hojas de cálculo
  - Agregado campo `cbu` en generación de hojas
  - Agregado campo `fechaVencimiento` con formato UTC
  - Agregado campo `observaciones` (concepto de factura)
  - Migración de uso de `jsonify()` a utilitaria `Jsonifier`
- refactor(facturaPendiente): Migración completa a arquitectura hexagonal
  - Eliminación de `FacturaPendiente.kt` (Kotlin) de `core/kotlin/model/view/`
  - Eliminación de `FacturaPendienteService.java` de `core/service/view/`
  - Migración de `FacturaPendienteRepository.kt` a Java en `hexagonal/facturaPendiente/infrastructure/persistence/repository/`
  - Actualización de `SheetService` para usar nuevo servicio hexagonal
- Removed: Eliminación de tests obsoletos `ChequeraCuotaControllerTest.java`, `ProveedorMovimientoControllerTest.java`

> Basado en análisis profundo de `git diff HEAD` (13 archivos modificados, +120/-156 líneas).

## Novedades 3.14.0 (verificado en código)
- feat(ubicacion): Nuevo módulo Ubicacion con arquitectura hexagonal
  - Modelo de dominio: `Ubicacion` con campos `ubicacionId`, `nombre`, `dependenciaId`, `geograficaId`
  - Puertos de entrada: `GetAllUbicacionesUseCase`, `GetUbicacionesBySedeUseCase`
  - Puerto de salida: `UbicacionRepository` con métodos `findAll()`, `findAllByGeograficaId(Integer)`
  - Casos de uso: `GetAllUbicacionesUseCaseImpl`, `GetUbicacionesBySedeUseCaseImpl`
  - Servicio de aplicación: `UbicacionService` con métodos `findAll()`, `findAllBySede(Integer)`
  - Adaptador JPA: `JpaUbicacionRepositoryAdapter` con mapeo a entidad JPA
  - Mapper: `UbicacionMapper` para conversión dominio ↔ entidad
  - Entidad JPA: `UbicacionEntity` con anotaciones Lombok
  - Controlador REST: `UbicacionController` con endpoints GET
  - DTO: `UbicacionResponse` para respuestas HTTP
- feat(ubicacionArticulo): Nuevo módulo UbicacionArticulo con arquitectura hexagonal
  - Modelo de dominio: `UbicacionArticulo` con relaciones a `Ubicacion`, `Articulo`, `Cuenta`
  - Puertos de entrada: `GetAllUbicacionArticulosUseCase`, `GetUbicacionArticuloUseCase`, `GetUbicacionArticulosByArticuloUseCase`, `SaveUbicacionArticuloUseCase`
  - Puerto de salida: `UbicacionArticuloRepository` con métodos CRUD y búsquedas
  - Casos de uso: `GetAllUbicacionArticulosUseCaseImpl`, `GetUbicacionArticuloUseCaseImpl`, `GetUbicacionArticulosByArticuloUseCaseImpl`, `SaveUbicacionArticuloUseCaseImpl`
  - Servicio de aplicación: `UbicacionArticuloService` con métodos `findAll()`, `save()`, `findAllByArticuloId()`, `getByUbicacionAndArticulo()`
  - Adaptador JPA: `JpaUbicacionArticuloRepositoryAdapter` con lógica de upsert
  - Mapper: `UbicacionArticuloMapper` para conversión dominio ↔ entidad
  - Entidad JPA: `UbicacionArticuloEntity` con restricción única `(ubicacionId, articuloId)`
  - Controlador REST: `UbicacionArticuloController` con endpoints CRUD
  - DTOs: `UbicacionArticuloRequest`, `UbicacionArticuloResponse`
- refactor(core): `SheetService` actualizado para usar nuevos modelos de dominio
- refactor(model): `Entrega.kt` actualizado con cambios en modelo
- refactor(model): `FacturaPendiente.kt` actualizado con nuevos campos
- refactor(dto): `AsignacionCostoDto` y `CostoParameterDto` actualizados

> Basado en análisis profundo de `git diff HEAD` (47 archivos modificados, +723/-246 líneas).

## Novedades 3.13.0 (verificado en código)
- feat(articulo): Implementación de paginación y búsqueda en módulo Artículo
  - Nuevo puerto de entrada: `GetPaginatedArticulosUseCase` con método `getPaginated(int page, int size)`
  - Nuevo caso de uso: `GetPaginatedArticulosUseCaseImpl` con implementación de paginación usando `Pageable`
  - Nuevo caso de uso: `SearchArticulosUseCaseImpl` para búsqueda de artículos por criterio
  - Nuevo modelo: `ArticuloSearch` para criterios de búsqueda con campo `search`
  - Nuevos métodos en `ArticuloRepository`: `findPaginated(Pageable)`, `search(String criterio)`
  - Nuevo endpoint en `ArticuloController`: `GET /articulo/page?page=X&size=Y` que retorna `PaginatedResponse<ArticuloResponse>`
  - Nuevo endpoint en `ArticuloController`: `GET /articulo/search?criterio=X` para búsqueda
  - Nuevo DTO: `ArticuloSearchResponse` para respuestas de búsqueda
- feat(proveedor): Mejoras en módulo Proveedor
  - Actualización de `ProveedorSearch` con nuevos campos para búsquedas avanzadas
  - Nuevos endpoints en `ProveedorController` para búsquedas
- feat(articulo): Completitud de migración hexagonal (commit afbeb02)
  - `ArticuloKeyService.java` eliminado (funcionalidad movida a casos de uso específicos)
  - `ArticuloKey.java`, `ArticuloKeyRepository.java`, `ArticuloKeyRepositoryCustom.java` movidos a `persistence/repository/`
  - Mappers actualizados para soportar nuevos modelos

> Basado en análisis profundo de `git diff HEAD` (24 archivos modificados, +160/-45 líneas) y commits afbeb02, 4b9e84e.

## Novedades 3.12.0 (verificado en código)
- feat(articulo): Completitud de migración de módulo Artículo a arquitectura hexagonal
  - Nuevos modelos de dominio: `Articulo` y `ArticuloSearch` con Lombok (`@Data`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`)
  - Puertos de entrada: `CreateArticuloUseCase`, `DeleteArticuloUseCase`, `GetAllArticulosUseCase`, `GetArticuloByIdUseCase`, `GetNewArticuloUseCase`, `SearchArticulosUseCase`, `UpdateArticuloUseCase`
  - Puerto de salida: `ArticuloRepository` con métodos `create`, `findById`, `findAll`, `update`, `deleteById`, `findLast`
  - Casos de uso: Implementaciones completas en `application/usecases/` (`CreateArticuloUseCaseImpl`, `DeleteArticuloUseCaseImpl`, etc.)
  - Servicio de aplicación: `ArticuloService` refactorizado con inyección de casos de uso y `Optional<Articulo>` en retornos
  - Adaptador JPA: `JpaArticuloRepositoryAdapter` con implementación completa de `ArticuloRepository`
  - Mappers: `ArticuloMapper` (dominio ↔ JPA Entity) y `ArticuloDtoMapper` (dominio ↔ DTO)
  - DTOs: `ArticuloRequest`, `ArticuloResponse`, `ArticuloSearchResponse` para entrada/salida
  - Controlador REST: `ArticuloController` migrado con endpoints CRUD y manejo de `ResponseEntity`
  - `JpaArticuloRepository` simplificado a solo consultas específicas
- refactor(core): `CostoParameterDto` y `CostoParameterService` actualizados para usar modelo de dominio `Articulo`

> Basado en análisis profundo de `git diff HEAD` (25 archivos modificados).

## Novedades 3.11.0 (verificado en código)
- feat(articulo): Migración de módulo Artículo a arquitectura hexagonal
  - Nueva entidad JPA: `ArticuloEntity` en `hexagonal/articulo/infrastructure/persistence/entity/` con anotaciones Lombok (`@Getter`, `@Setter`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`)
  - Nuevo repositorio: `JpaArticuloRepository` en `hexagonal/articulo/infrastructure/persistence/repository/` con métodos `findByArticuloId`, `findTopByOrderByArticuloIdDesc`
  - Nuevo servicio de aplicación: `ArticuloService` en `hexagonal/articulo/application/service/` con lógica de negocio
  - Nuevo controlador REST: `ArticuloController` en `hexagonal/articulo/infrastructure/web/controller/` migrado con `@RequiredArgsConstructor`
  - Eliminación de `Articulo.kt` (modelo Kotlin) del paquete `core/kotlin/model/`
  - Eliminación de `ArticuloRepository.java` del paquete `core/repository/`
  - Eliminación de `ArticuloService.java` del paquete `core/service/`
  - Eliminación de `ArticuloController.java` del paquete `core/controller/`
  - Actualización de referencias en `EntregaDetalle.kt`, `ProveedorArticulo.kt`, `UbicacionArticulo.java`, `AsignacionCostoDto.java`, `CostoParameterDto.java`, `CostoParameterService.java`
- fix(auth): Corrección de espacio extra en `ResponseStatusException` en `AuthController`

> Basado en análisis profundo de `git diff HEAD` (14 archivos modificados, +156/-98 líneas).

## Novedades 3.10.0 (verificado en código)
- feat(proveedor): Mejora de modelo de datos y refactorización de DTOs en módulo Proveedor
  - Renombrado de campo `cuenta` a `numeroCuenta` en `ProveedorSearch`, `ProveedorSearchEntity` y `ProveedorSearchResponse` para mayor claridad
  - Nuevo campo `cbu` en `ProveedorSearch`, `ProveedorSearchEntity`, `ProveedorResponse` y `ProveedorSearchResponse`
  - Nuevo campo `Cuenta cuenta` (objeto dominio) en `ProveedorResponse` y `ProveedorSearchResponse`
  - Refactorización de DTOs (`ProveedorResponse`, `ProveedorSearchResponse`) para usar patrón Builder de Lombok (`@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`)
  - Refactorización de `ProveedorDtoMapper` para usar `builder()` en lugar de setters manuales
  - Actualización de `ProveedorMapper` para mapear nuevos campos (`numeroCuenta`, `cbu`)
  - Cambio de anotación en `ProveedorSearchEntity` y DTOs: de `@Data` a `@Getter`/`@Setter` para mayor control

> Basado en análisis profundo de `git diff HEAD` (6 archivos modificados, +67/-44 líneas).

## Novedades 3.9.0 (verificado en código)
- feat(proveedor): Implementación de paginación en módulo Proveedor
  - Nuevo puerto de entrada: `GetPaginatedProveedoresUseCase` con método `getPaginatedProveedores(int page, int size)`
  - Nuevo modelo genérico: `PaginatedResponse<T>` en `core/model/` para respuestas paginadas
  - Nuevo caso de uso: `GetPaginatedProveedoresUseCaseImpl` con implementación de paginación usando `Pageable`
  - Actualización de puerto de salida `ProveedorRepository` con método `findAll(Pageable pageable)`
  - Nuevo endpoint en `ProveedorController`: `GET /proveedor/page?page=X&size=Y` que retorna `PaginatedResponse<ProveedorResponse>`
  - Actualización de `ProveedorService` con método `getPaginated(int page, int size)`

> Basado en análisis profundo de `git diff HEAD` (7 archivos modificados, +101 líneas).

## Novedades 3.8.0 (verificado en código)
- feat(cuenta): Implementación completa de casos de uso CRUD para módulo Cuenta
  - Nuevos casos de uso: `CreateCuentaUseCase`, `DeleteCuentaUseCase`, `GetAllCuentasUseCase`, `GetCuentaByCuentaContableIdUseCase`, `GetCuentaByNumeroCuentaUseCase`, `RecalculaGradosUseCase`, `SaveAllCuentasUseCase`, `SearchCuentasUseCase`, `UpdateCuentaUseCase`
  - Nuevos DTOs: `CuentaRequest`, `CuentaResponse`, `CuentaSearchResponse`
  - Nuevo mapper: `CuentaDtoMapper` para conversión dominio ↔ DTO
  - Controlador `CuentaController` actualizado con todos los endpoints REST
- feat(proveedor): Mejora de módulo Proveedor con búsqueda avanzada
  - Nueva entidad `ProveedorSearchEntity` para búsquedas
  - Nuevo repositorio `JpaProveedorSearchRepository` con consultas personalizadas
  - Refactorización de paquetes: adaptador movido a `infrastructure/persistence/adapter/`
  - Actualización de `ProveedorMapper` y `GetAllProveedoresUseCaseImpl`
- refactor(service): Actualización de `BalanceService`, `ContabilidadService`, `SheetService` para usar nuevas estructuras hexagonales
- refactor(model): Actualización de `Ejercicio.kt` con cambios en modelo

> Basado en análisis profundo de `git diff HEAD` (47 archivos modificados, +894/-447 líneas).

## Novedades 3.7.0 (verificado en código)
- feat(hexagonal): Nuevo módulo Cuenta con arquitectura hexagonal
  - Entidad JPA: `CuentaEntity` con anotaciones Lombok (`@Getter`, `@Setter`, `@Builder`, `@NoArgsConstructor`, `@AllArgsConstructor`)
  - Repositorio: `CuentaRepository` con métodos `findAllByGradoAndNumeroCuentaGreaterThan`, `findAllByNumeroCuentaIn`, `findAllByGradoAndNumeroCuentaBetween`
  - Servicio de aplicación: `CuentaService` con lógica de negocio y método `recalculaGrados()`
  - Controlador REST: `CuentaController` con endpoints CRUD y búsquedas
  - Integración con `CuentaSearchService` para búsquedas avanzadas por condiciones
  - Relación `@OneToOne` con `GeograficaEntity`
- refactor(cuenta): Migración completa de módulo Cuenta a arquitectura hexagonal
  - Eliminación de `Cuenta.kt` (modelo Kotlin) del paquete `core/kotlin/model/`
  - Eliminación de `CuentaRepository.java` del paquete `core/repository/`
  - Eliminación de `CuentaService.java` del paquete `core/service/`
  - Eliminación de `CuentaController.java` del paquete `core/controller/`
  - Nueva estructura en `hexagonal/cuenta/` con capas domain, application, infrastructure
  - Actualización de servicios externos (`BalanceService`, `CompraService`, `ContabilidadService`) para usar nueva estructura
- refactor(model): Migración de modelos Kotlin a Java en paquete `core/kotlin/model/`
  - `Articulo.kt`, `Bancaria.kt`, `BancoMovimiento.kt`, `CuentaMovimiento.kt`, `Dependencia.kt`, `SetupEntity.kt`, `Valor.kt`
  - Actualización de `UbicacionArticulo.java` y `CuentaMovimientoAsiento.java`

> Basado en análisis profundo de `git diff HEAD` (19 archivos modificados, +161/-146 líneas).

## Novedades 3.6.0 (verificado en código)
- feat(hexagonal): Nuevo módulo Auth con arquitectura hexagonal para autenticación
  - Modelo de dominio: `UsuarioAuth` con validación de login y password (SHA-256)
  - Caso de uso: `LoginUseCaseImpl` con lógica de autenticación robusta
  - Servicio de aplicación: `AuthService` como fachada del dominio
  - Adaptador JPA: `JpaUsuarioAuthRepositoryAdapter` con mappers
  - Controlador REST: `AuthController` con endpoints de login
  - DTOs: `LoginRequest` y `LoginResponse` para entrada/salida
- feat(hexagonal): Nuevo módulo Geografica con arquitectura hexagonal
  - Modelo de dominio: `Geografica` para entidades geográficas
  - Casos de uso: `GetAllGeograficasUseCase`, `GetGeograficaByIdUseCase`, `GetGeograficasBySedeUseCase`
  - Servicio de aplicación: `GeograficaService` con integración a servicios existentes
  - Adaptador JPA: `JpaGeograficaRepositoryAdapter` con `GeograficaEntity`
  - Controlador REST: `GeograficaController` migrado a arquitectura hexagonal
  - DTO: `GeograficaResponse` para respuestas HTTP
- feat(hexagonal): Implementación completa del módulo Proveedor con arquitectura hexagonal
  - Modelos de dominio: `Proveedor` y `ProveedorSearch` con Lombok
  - Puertos de entrada: `CreateProveedorUseCase`, `DeleteProveedorUseCase`, `GetAllProveedoresUseCase`, `GetLastProveedorUseCase`, `GetProveedorByCuitUseCase`, `GetProveedorByIdUseCase`, `SearchProveedoresUseCase`, `UpdateProveedorUseCase`
  - Puerto de salida: `ProveedorRepository` con métodos CRUD completos
  - Casos de uso: Implementaciones completas en `application/usecases/`
  - Servicio de aplicación: `ProveedorService` refactorizado con `Optional<Proveedor>` en retornos
  - Adaptador JPA: `JpaProveedorRepositoryAdapter` con implementación completa
  - Mappers: `ProveedorMapper` (dominio ↔ JPA) y `ProveedorDtoMapper` (dominio ↔ DTO)
  - DTOs: `ProveedorRequest`, `ProveedorResponse`, `ProveedorSearchResponse`
  - Controlador REST: `ProveedorController` migrado con manejo de `ResponseEntity` y `Optional`
- refactor(model): Migración de `Geografica.kt` (Kotlin) a `GeograficaEntity.java`
  - Eliminación de modelo Kotlin en paquete `core/kotlin/model/`
  - Creación de entidad JPA en `hexagonal/geografica/infrastructure/persistence/entity/`
  - Actualización de `CursoHaberes.java` para usar `GeograficaEntity` en lugar de `Geografica`
- refactor(proveedor): Reestructuración completa de paquetes de Proveedor a arquitectura hexagonal
  - Migración de servicios y repositorios al paquete `hexagonal/proveedor/`
  - Nuevos modelos de dominio reemplazando entidades en capa de dominio
  - Mappers agregados para conversión entre capas

> Basado en análisis profundo de `git diff HEAD` (55 archivos modificados).

## Novedades 3.5.2 (verificado en código)
- chore(deps): Actualización de Spring Boot de 4.0.2 a 4.0.5
- chore(deps): Actualización de Kotlin de 2.3.10 a 2.3.20
- chore(deps): Actualización de log4j2 de 4.0.2 a 4.0.5
- chore(deps): Actualización de springdoc-openapi de 3.0.1 a 3.0.2
- chore(deps): Actualización de openpdf de 3.0.0 a 3.0.3
- chore(deps): Actualización de json-path de 2.10.0 a 3.0.0
- chore(ci): Actualización de GitHub Actions (checkout v4→v6, setup-java v4→v5, cache v4→v5, login-action v3→v4, metadata-action v5→v6, buildx-action v3→v4, build-push-action v6→v7, deploy-pages v4→v5)
- feat(deps): Nueva dependencia commons-fileupload 1.6.0

## Novedades 3.5.1 (verificado en código)
- refactor(model): Migración de FacturacionElectronica de Kotlin a Java
  - Eliminación de FacturacionElectronica.kt (modelo Kotlin)
  - Creación de FacturacionElectronica.java con anotaciones Lombok (@Getter, @Setter, @Builder, @NoArgsConstructor, @AllArgsConstructor)
  - Nuevo método jsonify() para logging estructurado
- refactor(controller): Uso de ResponseEntity.ok() en lugar de new ResponseEntity<>() en FacturacionElectronicaController
- refactor(service): Uso de utilitaria Jsonifier en lugar de JsonMapper directamente en FacturacionElectronicaService
- refactor(config): Nueva configuración de Jackson en bootstrap.yml (fail-on-null-for-primitives: false)

## Novedades 3.5.0 (verificado en código)
- refactor(deps): Actualización de Kotlin de 2.3.0 a 2.3.10
- refactor(http): Migración masiva de RestTemplate a RestClient en todos los consumers externos (~14 archivos)
- feat(model): Nuevos campos de becario (hpum, becaPorcentaje, becaResolucion, becaFecha, becaUserId) en ChequeraImpresionCabecera y ChequeraSerie
- feat(model): Nuevo campo hpum en PersonaEntity
- feat(hexagonal): Nueva estructura skeleton MatriculacionContext con arquitectura hexagonal
- refactor(controller): Migración de EjercicioController a inyección con @RequiredArgsConstructor
- fix(exception): Renombrado BajaFacultadNotFoundException a BajaFacultadException
- chore(cleanup): Eliminación de MatriculaController, MatriculaRepository y modelo Matricula
- fix(api): Eliminación de endpoint sincronizeMatricula en SincronizeController
- feat(api): Nuevo endpoint `/habilitados` en ArancelTipoController para obtener tipos de arancel habilitados
  - Nuevo método `findAllHabilitados()` en ArancelTipoService
  - Nuevo método `findAllByHabilitado()` en ArancelTipoRepository
  - Retorna solo registros con campo `habilitado = 1`
- refactor: Migración a inyección por constructor con `@RequiredArgsConstructor` en ArancelTipoService
  - Reemplazo de `@Resource` por campos `final` + constructor Lombok
- refactor: Uso de `ResponseEntity.ok()` en lugar de `new ResponseEntity<>()` en CostoController
- fix: Agregado `assert` en CostoService para validación de objeto Entrega

## Novedades 3.3.2 (verificado en código)
- refactor: Migración a inyección por constructor con `@RequiredArgsConstructor` en ArancelTipoController, FacultadController y TipoChequeraSedeController
  - Reemplazo de `@Resource`/`@Autowired` por `final` + constructor Lombok
  - Uso de `ResponseEntity.ok()` en lugar de `new ResponseEntity<>()`
- fix(api): Agregado manejo de excepciones con `ResponseStatusException` en controladores
  - Devolución de HTTP 400 Bad Request para errores de negocio
- fix(transaction): Agregado `@Transactional` en MercadoPagoContextService.processPaymentEvent()

## Novedades 3.3.1 (verificado en código)
- fix(performance): Optimización de rendimiento en actualización de último login
  - Implementación de query directa con `@Modifying` en `UsuarioRepository`
  - Refactorización de `UsuarioService.updateLastLog()` para reducir overhead de persistencia
  - Corrección de manejo transaccional en `MercadoPagoContextService.processPaymentEvent()`

## Novedades 3.3.0 (verificado en código)
- feat: Implementación de batch processing y optimizaciones de rendimiento en PersonaService
  - Nuevos métodos batch en ChequeraCuotaRepository para consultas masivas por IDs
  - Nuevo método `findAllByChequeraCuotaIds()` en MercadoPagoContextService
  - Implementación de "Self-Healing" para corrección automática de chequeraId nulos
  - Reducción de N+1 queries mediante carga masiva de contextos
  - Optimización en creación de preferencias con reutilización de contextos existentes
- refactor: Migración de configuración Kafka a nueva API Jackson (JacksonJsonDeserializer)
  - Actualización de paquetes de `com.fasterxml.jackson` a `tools.jackson`
  - Simplificación de configuración del ObjectMapper
- feat: Nuevo método sobrecargado `makeContext()` en MercadoPagoCoreService
  - Permite reutilizar contextos existentes evitando duplicados

## Novedades 3.2.0 (verificado en código)
- feat: Implementación completa del módulo ChequeraCuota con Arquitectura Hexagonal
  - Nuevos modelos de dominio: `ChequeraCuota`, `ChequeraPagoEntity`, `ChequeraTotalEntity`, `DeudaData`, `ChequeraSerie`
  - Puertos definidos: `CalculateDeudaUseCase`, `ChequeraCuotaRepository`
  - Servicio de aplicación: `ChequeraCuotaService` con cálculo de deudas y extensión
  - Adaptador JPA: `JpaChequeraCuotaRepositoryAdapter` con mappers
- refactor: Migración de lógica de negocio desde servicio tradicional a arquitectura hexagonal
  - Integración en `ChequeraCuotaController`, `PersonaService`, `ChequeraSerieService`, `SheetService`
  - Mejora en separación de concerns y testeabilidad
- fix: Eliminación de dependencia circular en `LectivoService` (uso directo de repository)
- chore: Limpieza de código comentado y optimización de imports

## Novedades 3.1.2 (verificado en código)
- fix: Refinamiento de corrección de timezone en pagos de MercadoPago
  - Simplificación de la lógica de ajuste de timezone en `ChequeraPagoService`
  - Ajuste directo de -3 horas al guardar fechas de pago y acreditación en `PagoService`
  - Eliminación de lógica condicional compleja basada en fechas específicas
- refactor: Uso consistente de `minusHours(3)` para normalización de fechas UTC a Argentina

## Novedades 3.1.1 (verificado en código)
- fix: Corrección de timezone en consultas de pagos de MercadoPago (`findAllByTipoPagoIdAndFechaPago`)
  - Ajuste de +3 horas para fechas posteriores a febrero 2026
  - Ajuste especial para el 31 de enero de 2026 (+2h 59m)
  - Nueva constante `TIPO_MERCADO_PAGO = 18`
- refactor: Uso de `@RequiredArgsConstructor` en lugar de constructor manual
- chore: Eliminación de campo `jsonMapper` no utilizado

## Novedades 3.1.0 (verificado en código)
- Refactorización del módulo Persona a arquitectura hexagonal
- Implementación de Kafka Consumer Config para manejo de eventos de pago
- Mejoras en KafkaProducerConfig usando string serializer class name
- Actualización de PaymentEventListener con containerFactory específico
- Modificación de PreferenceClient para usar MercadoPagoContextDto importado
- Actualización de logging en bootstrap.yml para incluir debug de Kafka

## Novedades 3.0.0 (verificado en código)
- Actualización de Spring Boot de 3.5.8 a 4.0.2
- Actualización de Java de 24 a 25
- Actualización de Kotlin de 2.2.21 a 2.3.0
- Actualización de Spring Cloud de 2025.0.0 a 2025.1.0
- Actualización de mysql-connector-j de 9.4.0 a 9.6.0
- Actualización de springdoc-openapi de 2.8.10 a 3.0.1
- Actualización de Apache POI de 5.4.1 a 5.5.1
- Actualización de guava de 33.4.8-jre a 33.5.0-jre
- Actualización de commons-lang3 de 3.18.0 a 3.20.0
- Actualización de modelmapper de 3.2.4 a 3.2.6
- Actualización de json-path de 2.9.0 a 2.10.0
- Actualización de GitHub Actions para usar JDK 25
- Actualización de Dockerfile para usar JDK 25

## Novedades 2.5.0 (verificado en código)
- Implementación de envío asíncrono de correos de chequeras utilizando Kafka (`SendChequeraEvent`).
- Actualización de Spring Boot a la versión 3.5.8.
- Configuración de `KafkaProducerConfig` para manejo de eventos.

## Novedades 2.4.0 (verificado en código)
- Añadido `@Builder.Default` a varios campos de modelos para mejorar la instanciación de objetos (MercadoPagoContext, Proveedor, TipoChequeraMercadoPagoCreditCard, MercadoPagoContextDto)
- Refactorización: Se extrajo lógica común en métodos auxiliares privados (`setDeuda`, `setUltimoEnvio`) en `ChequeraSerieService` para reducir la duplicación de código y mejorar la legibilidad.
- Refactorización: Se actualizaron los métodos `update` en `ChequeraSerieService`, `DomicilioService` y `TipoChequeraService` para modificar directamente las entidades existentes en lugar de crear nuevas instancias.
- Refactorización: Se simplificaron los métodos `add`, `setPayPerTic`, `setEnviado` en `ChequeraSerieService` devolviendo directamente los resultados de `repository.save()` y eliminando el registro redundante.
- Refactorización: Se reemplazó el constructor manual con `@RequiredArgsConstructor` en `PersonaService`.
- Refactorización: Se mejoró el método `DomicilioService.capture` extrayendo la sincronización de provincia y localidad en un método auxiliar y manejando IDs predeterminados.
- Refactorización: Se eliminó el registro redundante en `MercadoPagoContextService`, `PersonaService`, `TipoChequeraService` y `MercadoPagoCoreService`.
- Corrección: Se excluyeron las cuotas compensadas de la creación de preferencias pendientes de MercadoPago en `PersonaService`.
- Corrección: Se mejoró el registro de errores en `ChequeraSerieService.setUltimoEnvio` de debug a error.

## Novedades 2.3.2 (verificado en código)
- Refactorización para usar @RequiredArgsConstructor en ChequeraController y MercadoPagoCoreController

## Novedades 2.3.1 (verificado en código)
- Añadido filtro de compensada en ChequeraCuotaRepository para excluir cuotas compensadas de consultas pendientes
- Actualizado ChequeraCuotaService.findAllPendientes para incluir parámetro compensada

## Novedades 2.3.0 (verificado en código)
- Añadido módulo MercadoPagoContextHistory para seguimiento del historial de contextos de MercadoPago
- Refactorización para usar @RequiredArgsConstructor en PagarFileController y PagarFileService
- Actualización de Collectors.toList() a .toList() en JpaCursoCargoContratadoRepositoryAdapter
- Integración de MercadoPagoContextHistory en MercadoPagoContextService para creación automática de historial en operaciones add, saveAll y update

## Novedades 2.2.2 (verificado en código)
- Mejora en lógica de fecha de acreditación en PagoService para fechas posteriores al 1 de septiembre 2025
- Actualización de ID de persona en método de test de ChequeraSerieService
- Actualización de versión de Kotlin a 2.2.21
- Corrección de sintaxis de comentarios en diagrama entities.mmd
- Corrección de flechas de flujo en diagrama hexagonal-architecture.mmd

## Novedades 2.2.1 (verificado en código)
- Añadido logging de debug en método findAllByCurso de CursoCargoContratadoService
- Mejoras de formato en anotaciones de CursoCargoContratadoEntity
- Eliminación de imports no utilizados en CursoCargoContratadoResponse
- Mejoras en script.js para mejor manejo de diagramas Mermaid (eliminación de frontmatter y correcciones de validación)

## Novedades 2.1.0 (verificado en código)
- Refactorización para usar `@RequiredArgsConstructor` en CostoController y CostoService
- Añadidos métodos `jsonify()` en modelos Asiento, CuentaMovimiento, Entrega y AsignacionCostoDto para logging estructurado
- Mejoras en logging con serialización JSON en servicios
- Eliminación de modificadores public innecesarios en AsientoRepository
- Mejora en manejo de errores en CostoService al eliminar asiento previo antes de agregar nuevo

## Novedades 2.0.0 (verificado en código)
- Eliminación de ContratadoController y referencias al modelo contratado en servicios y controladores
- Actualización de dependencias principales:
  - Spring Boot: 3.5.6
  - Kotlin: 2.2.20
  - OpenPDF: 3.0.0
- Refactorización para usar `@RequiredArgsConstructor` en lugar de `@Autowired` en múltiples servicios
- Nueva clase utilitaria `Jsonifier` para logging estructurado en JSON
- Actualización de imports para la biblioteca openpdf (cambio de paquete com.lowagie a org.openpdf)
- Eliminación de ContratoAutoFixService y dependencias relacionadas
- Mejoras en logging con métodos `jsonify()` en varios servicios

## Novedades 1.6.0 (verificado en código)
- Nuevo endpoint de resumen por lectivo (`/resumen/lectivo/{lectivoId}`) que devuelve la cantidad de chequeras agrupadas por facultad y sede
- Refactorización de `ChequeraSerieController` y `ChequeraSerieService` para usar `@RequiredArgsConstructor` en lugar de constructores explícitos
- Creación del DTO `FacultadSedeChequeraDto` para representar los datos del resumen

## Novedades 1.5.0 (verificado en código)
- Añadido nuevo endpoint para buscar `ChequeraSerie` por sede (`/sede/facultad/{facultadId}/lectivo/{lectivoId}/geografica/{geograficaId}`).
- Refactorizados `GeograficaController` y `LegajoController` para usar inyección de dependencias por constructor, `ResponseEntity.ok()` y manejo de excepciones mejorado.
- Añadido nuevo alias de endpoint en `GeograficaController` (`/api/tesoreria/core/geografica`).

## Novedades 1.4.0 (verificado en código)
- Nuevos endpoints y refactor en ChequeraSerieController (más métodos REST, simplificación de respuestas).
- Nuevos servicios de búsqueda y consulta (`ProveedorSearchService`, `TipoChequeraSearchService`, etc.).
- Nueva clase utilitaria `Tool` para manejo de fechas, archivos y conversiones.
- Eliminación de campo `productoId` en `CuotaPeriodoDto` y ajuste de queries asociadas.
- Actualización de dependencias principales:
  - Spring Boot: 3.5.5
  - Kotlin: 2.2.10
  - SpringDoc OpenAPI: 2.8.10
  - OpenPDF: 2.4.0

> Versión y dependencias verificadas en `pom.xml` y código fuente.

## Características
- Gestión de chequeras y pagos con optimizaciones de rendimiento
- Cálculo de deudas con computación paralela
- Integración con Mercado Pago para tarjetas de crédito
- Gestión de inscripciones y personas
- Gestión de domicilios y documentos
- Seguridad JWT (Spring Security Resource Server), refresh tokens con rotación y contraseñas Argon2id
- Permisos por endpoint (`@RequierePermiso`) y alcance por sede/facultad
- Documentación OpenAPI/Swagger opcional (deshabilitada por defecto; `APP_SWAGGER_ENABLED=true`)
- CI/CD con GitHub Actions
- Soporte para Docker

## Requisitos
- Java 25 (verificado en pom.xml)
- Maven 3.8.8+ (verificado en pom.xml)
- Docker (opcional)

## Versiones de Dependencias Principales (verificado en `pom.xml`)
- Spring Boot: 4.2.0
- Spring Cloud: 2026.0.0
- MySQL Connector: gestionado por el BOM de Spring Boot 4.2.0
- SpringDoc OpenAPI: 3.3.0
- Apache POI: 6.0.0
- OpenPDF: 4.0.0
- Guava: 33.8.0-jre
- json-path: gestionado por el BOM de Spring Boot 4.2.0

## Novedades 1.1.0 (verificado en código)
- Nuevo endpoint MercadoPago:
  - `GET /api/tesoreria/core/mercadoPagoContext/all/active/to/change`: devuelve `chequeraCuotaId` activos con `fechaVencimiento` en los últimos 90 días (usa `Tool.dateAbsoluteArgentina()`).
- `MercadoPagoContext`:
  - Campo `lastVencimientoUpdated` con formato ISO UTC.
  - Método `jsonify()` para logs estructurados.
- Servicio/Repositorios:
  - `findAllByActivoAndFechaVencimientoBetween(...)` en repositorio.
  - `update(...)` transaccional y actualización sobre entidad gestionada.
- Documentación:
  - Workflow de docs mejorado y diagramas Mermaid en `docs/`.

> Versión y dependencias verificadas en `pom.xml` y código fuente.

## Instalación
```bash
git clone https://github.com/UM-services/um.tesoreria.core-service.git
cd um.tesoreria.core-service
mvn clean install
```

### Pruebas de integración con MySQL

El perfil `it` ejecuta los tests unitarios y los tests de integración (`*IT`) contra una base MySQL existente. Requiere acceso de red a la base; se recomienda usar una cuenta de solo lectura. Los IT actuales buscan una asignación de facultad con al menos una chequera; si no la hay, fallan con un mensaje explícito.

Crear un archivo `.env` en la raíz del proyecto (está ignorado por Git):

```dotenv
IT_DB_HOST=host-de-mysql
IT_DB_PORT=3306
IT_DB_NAME=tesium
IT_DB_USER=usuario-de-solo-lectura
IT_DB_PASSWORD=contraseña
```

Maven no carga `.env` automáticamente. Para ejecutar las pruebas desde una terminal:

```bash
set -a
. ./.env
set +a
mvn -Pit verify
```

El perfil usa `ddl-auto: none` y conexiones de solo lectura; no prepara datos de prueba ni modifica el esquema.

Excepción: `EscrituraHistorialDevDbIT` (historial de escrituras, #404) usa una conexión propia con escritura sobre
tablas `TEMPORARY` de su sesión (la tabla del historial y una copia de `proveedores`), que desaparecen al cerrarse.
Hibernate tiene prohibido escribir en cualquier otra tabla durante el test. Necesita que `IT_DB_USER` tenga el
permiso `CREATE TEMPORARY TABLES`; lo más seguro es un usuario con solo `SELECT` y `CREATE TEMPORARY TABLES`, así
ninguna escritura puede llegar a una tabla real. Sin `IT_DB_HOST` el test se saltea.

`ArticuloDevDbIT` y `UbicacionArticuloDevDbIT` (#405) usan la misma técnica, con copias `TEMPORARY` de `articulos`,
`ubicacion_articulo` y `gestion_escritura_historial`; leen de las tablas reales `plancta`, `ubicacion`,
`entrega_detalle` y `movprov_detallefactura`.

#### Pruebas E2E contra desarrollo (a pedido, escriben en tablas reales)

`GastosDevE2E` (HTTP contra la app levantada) y `GastosConcurrenciaDevE2E` (dos conexiones reales) escriben en
`articulos`, `ubicacion_articulo` y `gestion_escritura_historial` de la base de desarrollo, solo con ids reservados
(999001 a 999404). Al terminar, `DevDbReservas` borra lo propio, restaura los AUTO_INCREMENT y exige que las tablas
queden idénticas (CHECKSUM). No corren solas: hace falta `E2E_DEV_ESCRITURA=si`.

```bash
set -a; . ./.env; set +a
E2E_DEV_ESCRITURA=si E2E_BASE_URL=http://localhost:18092 mvn -Pit -Dit.test='*IT,*E2E' verify
```

Si una corrida se interrumpe, revisar a mano los AUTO_INCREMENT de esas tres tablas: un contador cerca de 999xxx
afectaría las altas de VB6.

## Uso

### Endpoints de Personas

#### Obtener Inscripción Completa
```http
GET /inscripcion/full/{facultadId}/{personaId}/{documentoId}/{lectivoId}
```
Retorna la información completa de una inscripción, incluyendo:
- Datos de la inscripción
- Datos de pago
- Datos de la persona
- Domicilio

### Endpoints de Domicilios

#### Obtener Domicilio con Pagador
```http
GET /domicilio/pagador/{facultadId}/{personaId}/{documentoId}/{lectivoId}
```
Retorna el domicilio con información del pagador, incluyendo:
- Datos del domicilio
- Email del pagador (si está disponible)

#### Obtener Domicilio por ID
```http
GET /domicilio/{domicilioId}
```

#### Obtener Domicilio por Persona y Documento
```http
GET /domicilio/unique/{personaId}/{documentoId}
```

#### Crear Domicilio
```http
POST /domicilio/
```

#### Actualizar Domicilio
```http
PUT /domicilio/{domicilioId}
```

#### Sincronizar Domicilio
```http
POST /domicilio/sincronize
```

#### Capturar Domicilio
```http
GET /domicilio/capture/{personaId}/{documentoId}
```

### Endpoints de Documentos

#### Listar Documentos
```http
GET /documento/
```

#### Obtener Documento por ID
```http
GET /documento/{documentoId}
```

### Endpoints de Tarjetas de Crédito de Mercado Pago

#### Listar Tarjetas Activas
```http
GET /activos
```
Retorna todas las tarjetas de crédito activas.

#### Crear/Actualizar Tarjeta
```http
POST /persist
```
Cuerpo:
```json
{
    "tipoChequeraId": 123,
    "alternativaId": 456,
    "cuotas": 12
}
```

#### Dar de Baja Tarjeta
```http
DELETE /baja/{tipoChequeraId}/{alternativaId}
```

#### Obtener Tarjeta Única
```http
GET /unique/{tipoChequeraId}/{alternativaId}
```

## Modelos de Datos

### Domicilio
```java
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Domicilio {
    private Long domicilioId;
    private BigDecimal personaId;
    private Integer documentoId;
    private String calle;
    private String puerta;
    private String emailPagador;
    // ... resto de campos en hexagonal/personas/domicilio/domain/model/Domicilio.java
}
```

### Documento
```java
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Documento {
    private Integer documentoId;
    private String nombre;
    private Integer guaraniTipoDocumento;
}
```

### TipoChequera
```java
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TipoChequera {
    private Integer tipoChequeraId;
    private String nombre;
    private String prefijo;
    private Integer geograficaId;
    private Integer claseChequeraId;
    private String emailCopia;
    // ... resto de campos en hexagonal/chequera/tipoChequera/domain/model/TipoChequera.java
}
```

### InscripcionFullDto
```java
public class InscripcionFullDto {
    private InscripcionDto inscripcion;
    private InscripcionPagoDto inscripcionPago;
    private PersonaDto personaPago;
    private DomicilioDto domicilioPago;
}
```

## Desarrollo
### Estructura del Proyecto

```
src/main/java/um/tesoreria/core/
├── hexagonal/                  # slices por subdominio (chequera/, personas/, compras/, contable/, contratos/, dependencias/, guarani/, pagos/, usuarios/, umhub/, ...) con domain/application/infrastructure
├── audit/                      # auditoría transversal (listeners JPA, outbox, sender, guards)
├── configuration/              # seguridad JWT, Kafka, RestClient, properties y configuración web
├── client/                     # contratos Feign (haberes, facturador, guaraní, Mercado Pago)
├── event/ listener/            # eventos y listeners Kafka
├── model/                      # sólo Auditable (base JPA activa)
├── util/                       # Tool y utilidades compartidas (sin Jsonifier/Jsonifyable)
└── resources/                  # bootstrap.yml, permisos.yaml, roles.yaml, config/
src/test/java/                  # tests unitarios, de arquitectura y *IT
```

No quedan fuentes Kotlin ni paquetes `legacy/`; las allowlists de arquitectura están en **0/0/0**. Los paquetes raíz `extern/` y `exception/`, los modelos muertos y `ModelMapper` fueron eliminados. Ver `AGENTS.md` y `docs/README.md` para capas, reglas, residuos y rutas.

## Contribución
1. Fork el proyecto
2. Crea una rama para tu feature (`git checkout -b feature/AmazingFeature`)
3. Commit tus cambios (`git commit -m 'Add some AmazingFeature'`)
4. Push a la rama (`git push origin feature/AmazingFeature`)
5. Abre un Pull Request

## Contacto
Daniel Quinteros - daniel.quinterospinto@gmail.com

Link del proyecto: [https://github.com/UM-services/um.tesoreria.core-service](https://github.com/UM-services/um.tesoreria.core-service)

## Documentación
- [Documentación en GitHub Pages](https://um-services.github.io/UM.tesoreria.core-service/)
- [Wiki del Proyecto](https://github.com/UM-services/UM.tesoreria.core-service/wiki)


## Convenciones de Código
- El desarrollo nuevo vive en `hexagonal/`: dominio puro, puertos, casos de uso, gateways outbound y DTOs/mappers web propios.
- Los controllers hablan DTOs/read models, nunca entidades JPA; `application/` no importa otros slices ni `client/`/`configuration/`.
- Sin `@Query`, SQL manual, `@EntityGraph` ni `@RequestParam` nuevos; usar queries derivadas, Criteria API y `@PathVariable`/`@RequestBody`.
- Los tests de persistencia se ejecutan con `-Dspring.jpa.open-in-view=false`; las reglas JPA están en `docs/persistencia-jpa-sin-sesion.md`.

## API Endpoints Principales
La fuente de verdad de rutas es la tabla §5 de `AGENTS.md` y los `@RequestMapping` reales de los controllers. Todos exponen el alias largo `/api/tesoreria/core/...` y, cuando aplica compatibilidad legacy, conservan la ruta corta. Ejemplos vigentes: `POST /api/tesoreria/core/auth/login`, `GET /api/tesoreria/core/legajo/facultad/{facultadId}`, `GET /api/tesoreria/core/chequera/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}` y `POST /api/tesoreria/core/tool/mailvalidate`.

## Configuración
El servicio requiere las siguientes configuraciones:
- Base de datos MySQL 8.0 o superior (`APP_SERVER`, `APP_DATABASE`, `APP_USER`, `APP_PASSWORD`; `APP_SERVER`/`APP_USER`/`APP_PASSWORD` no tienen default desde 17.0.0)
- Apache Kafka (`SPRING_KAFKA_BOOTSTRAP_SERVERS`) y descubrimiento Consul
- Java 25 y Maven 3.8.8 o superior
- Seguridad (17.0.0): JWT de sesión y refresh tokens (tablas `usuario.password` ampliada y `auth_refresh_token`, scripts `docs/sql/V459__auth_password_argon2id.sql` y `docs/sql/V460__auth_refresh_token.sql`). En producción configurar `APP_JWT_PRIVATE_KEY_LOCATION` (PEM PKCS#8) y `APP_JWT_REQUIRE_CONFIGURED_KEY=true`; sin clave se genera un par RSA efímero en memoria (sólo desarrollo/tests). Los clientes de servicio se definen con `app.security.service-clients` y sus secretos `TESORERIA_*_SERVICE_SECRET`.
- Actuator expone sólo `health` e `info` (con probes y sin detalles); OpenAPI/Swagger queda deshabilitado salvo `APP_SWAGGER_ENABLED=true`.
- El correo no se envía por SMTP: se publica por Kafka a través de `CorreoEventPublisher` (`send-correo`/`send-chequera`/`send-cuota`)

## Variables de Entorno
```properties
APP_SERVER=localhost
APP_DATABASE=tesium
APP_USER=root
APP_PASSWORD=root
APP_LOGGING=info
HABERES_SERVICE_TOKEN=your_haberes_service_token
```

Seguridad (17.0.0) — variables principales (todas con default en `bootstrap.yml` salvo los secretos de clientes, que quedan vacíos y deshabilitan la emisión si no se configuran):
```properties
APP_SECURITY_ENABLED=true
APP_JWT_ISSUER=tesoreria-core
APP_JWT_AUDIENCE=tesoreria
APP_JWT_AUDIENCES=tesoreria,tesoreria-core
APP_JWT_TTL_SECONDS=900
APP_JWT_PRIVATE_KEY_LOCATION=/run/secrets/jwt-private.pem
APP_JWT_PUBLIC_KEY_LOCATION=
APP_JWT_PREVIOUS_PUBLIC_KEY_LOCATIONS=
APP_JWT_REQUIRE_CONFIGURED_KEY=true
APP_REFRESH_EXPIRATION_DAYS=7
APP_COOKIE_SECURE=true
APP_LOGIN_MAX_ATTEMPTS=5
APP_LOGIN_LOCK_MINUTES=15
APP_PASSWORD_ARGON2_SALT_LENGTH=16
APP_PASSWORD_ARGON2_HASH_LENGTH=32
APP_PASSWORD_ARGON2_PARALLELISM=1
APP_PASSWORD_ARGON2_MEMORY_KB=65536
APP_PASSWORD_ARGON2_ITERATIONS=3
APP_SERVICE_TOKEN_TTL_SECONDS=300
TESORERIA_CORE_SERVICE_SECRET=
TESORERIA_COMPRAS_SERVICE_SECRET=
TESORERIA_REPORT_SERVICE_SECRET=
TESORERIA_SENDER_SERVICE_SECRET=
TESORERIA_FACTURADOR_SERVICE_SECRET=
TESORERIA_MERCADOPAGO_SERVICE_SECRET=
TESORERIA_AURA_SERVICE_SECRET=
TESORERIA_UMHUB_SERVICE_SECRET=
TESORERIA_GUARANI_SERVICE_SECRET=
TESORERIA_AUDITORIA_SERVICE_SECRET=
APP_SWAGGER_ENABLED=false
```

`HABERES_SERVICE_TOKEN` (12.13.0) es opcional: si queda vacío, `CargoTipoClient` y `CursoClient` llaman a `haberes-core-service` sin `Authorization`, como antes.

La API exige `Authorization: Bearer` salvo `/actuator/health`, `/error` y `/api/tesoreria/core/auth/{login,jwks,refresh,logout,service-token}`. Los servicios internos obtienen un JWT corto con `POST /api/tesoreria/core/auth/service-token` usando su `clientId`/`clientSecret` y la audiencia permitida.

`MERCADO_PAGO_ACCESS_TOKEN` no se lee en este servicio: el token de Mercado Pago vive en `tesoreria-mercadopago-service`; el core integra preferencias por Feign a través de `MercadoPagoPreferenceGatewayAdapter` y eventos Kafka.

Auditoría transversal (11.5.0): requiere `sql/001_audit_outbox.sql` en la base; sin esa tabla usar `TESORERIA_AUDIT_MODE=LOG` (o `OFF`). Lista completa: [guía de auditoría](docs/auditoria.md).
```properties
TESORERIA_AUDIT_MODE=SEND
TESORERIA_AUDIT_URL=http://auditoria:8211
TESORERIA_AUDIT_API_KEY=your_api_key
```

Nuevas variables (13.0.0):
```properties
TESORERIA_MERCADOPAGO_PREFERENCE_ON_DEUDA=true
TESORERIA_CHEQUERA_IMPRESION_MAX_HISTORY=10
TESORERIA_CHEQUERA_CUOTA_BACKFILL_ENABLED=true
TESORERIA_CHEQUERA_CUOTA_BACKFILL_DELAY_MS=600000
TESORERIA_CHEQUERA_CUOTA_BACKFILL_INITIAL_DELAY_MS=60000
TESORERIA_CHEQUERA_CUOTA_BACKFILL_PAGE_SIZE=500
TESORERIA_CHEQUERA_CUOTA_BACKFILL_MAX_PAGES=20
```

El job de generación masiva de chequeras se ajusta por propiedades con default en código (no requieren variable de entorno): `tesoreria.chequeras-generacion.job.delay-ms` (5000), `stale-minutes` (15), `recovery-delay-ms` (300000), `retention-days` (30) y `throttle-ms` (0).

## Licencia
Este proyecto está bajo la Licencia MIT - ver el archivo [LICENSE](LICENSE) para detalles.

### Tarjetas de Crédito de Mercado Pago

El servicio permite gestionar la configuración de tarjetas de crédito de Mercado Pago:

- Configurar parámetros de tarjetas de crédito
- Gestionar límites y restricciones
- Validar configuraciones
- Listar tarjetas de crédito activas

#### Endpoints Disponibles

- `GET /activos`: Lista todas las tarjetas de crédito activas
- `POST /persist/{tipoChequeraId}/{alternativaId}/{cuotas}`: Persiste una nueva configuración de tarjeta de crédito
- `DELETE /baja/{tipoChequeraId}`: Da de baja una configuración de tarjeta de crédito
- `GET /tipoChequera/{tipoChequeraId}`: Consulta la configuración de una tarjeta de crédito
