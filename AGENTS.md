# AGENTS.md — Context for AI agents

Operational entry point for working on `UM.tesoreria.core-service`. Dense and navigable: use this file to get oriented and then open the source of truth indicated (§9). Do not duplicate here what already lives in `docs/` or in the `hexagonal-arch` skill.

## 1. What this service is

**Treasury core** microservice of the UM platform (GitHub org `UM-services`, repo `UM.tesoreria.core-service`). It manages: chequeras (serie/cuota/pago/débito/tipo/clase/estado), personas, domicilios, documentos, legajos, facultades/dependencias/geográficas/ubicaciones, lectivos and lective fees, arancelaria policy, AFIP receipts, accounting accounts and movements, contracts and course-cargo, compras (articles, suppliers, pending invoices, purchase requests — pedido de compra), **Guaraní** integration (preuniversitaria/beneficios/ubicaciones), **UM Hub** (campaigns and vacancy reservations), users + authentication, and **Mercado Pago** payment context.

Distributed context — who it talks to:

| Counterpart | Channel | Detail |
|---|---|---|
| Faculty services (multi-tenant) | REST via consumers de los slices (`hexagonal/extern/facultad/*/infrastructure/client`, `tesoreriaEstado` y los clientes de `dependencias/provincia`/`localidad`) | Dynamic base URL per `facultad.apiserver`+`facultad.apiport` (default 80) resolved by `GetFacultadUrlUseCase` (`dependencias/facultad`) |
| `tesoreria-mercadopago-service` | Feign (`core/client/tesoreria/mercadopago/`) | `PreferenceClient`/`PreferenceVacanteClient` create payment preferences; used only by `MercadoPagoPreferenceGatewayAdapter` (`mercadoPagoContext`), never directly by `application/` |
| Mercado Pago → core | Kafka | Consumes topic `payment-processed` (group `tesoreria-core-group`) → `PaymentEventListener` → `MercadoPagoContextService.processPaymentEvent`. Type mapping: `um.tesoreria.mercadopago.service.domain.event.PaymentProcessedEvent` → `um.tesoreria.core.event.PaymentProcessedEvent` |
| Core → correo | Kafka | `CorreoEventPublisher` (`hexagonal/chequera/chequera/application/service/CorreoEventPublisher`) is the only publisher: `send-correo` (envelope `CorreoEvent` + `CorreoPayload`), `send-chequera` (`SendChequeraEvent`, JSON without `__TypeId__`) and `send-cuota` (`SendCuotaEvent` with only `chequeraCuotaId`). `MailChequeraService` (slice `chequera/chequera`) and `NotificacionService` (slice `notificacion`) answer `202 Accepted` and do not open SMTP |
| `haberes-core-service` | Feign (`core/client/haberes/`) | `CargoTipoClient`, `CursoClient`; both declare `configuration = HaberesServiceTokenFeignConfig.class`, which adds `Authorization: Bearer ${HABERES_SERVICE_TOKEN}` when the variable is set (blank ⇒ no header, and an existing `Authorization` is never overwritten) |
| `tesoreria-sender-service` | Kafka | core publishes `send-correo`/`send-chequera`/`send-cuota`; the sender publishes `notificacion-resultado`, which is what marks `persona_suspendido.notificado = 1`. No Feign client any more (11.0.0 removed `ChequeraClient`) |
| `report-service` | HTTP (consumer) | Served the JSON of the `chequera/estadoChequera` slice (field by field: the contract names are NOT changed without breaking the reader) |

- **JWT y perímetro (Spring Security Resource Server, 17.0.0)**: `spring-boot-starter-security` + `spring-boot-starter-oauth2-resource-server` + `spring-security-oauth2-jose` + `spring-security-crypto`. `CoreSecurityConfig` exige JWT en **todas** las rutas salvo la allowlist pública (`/actuator/health`, `/actuator/health/**`, `/error`, `/api/tesoreria/core/auth/{login,jwks,refresh,logout,service-token}`), con `401`/`403` JSON. `JwtConfiguration` soporta claves RSA PEM configurables, `kid` por thumbprint, audiencias y rotación (clave activa + `previous-public-key-locations`); `JwtTokenService` emite access tokens (TTL 900 s por defecto); `PasswordHasher` usa Argon2id con rehash de SHA-256; `RefreshTokenService` rota refresh tokens opacos (v460); `ServiceTokenService`/`ServiceTokenController` emiten JWT de servicio por audiencia para los Feign internos. `JwtIdentityRequestFilter` expone el `sub` como `X-User-Id` y **oculta** los headers de identidad del cliente si no hay JWT válido (sin fallback). `auth` emite tokens y `JwksController` publica `/api/tesoreria/core/auth/jwks`. Ver §11 (permisos, anotaciones y alcance).
- Registers in **Consul** (discovery; application name `tesoreria-core-service`, tags `tesoreria,core`).
- Database: MySQL `tesium` with schema managed **outside** the app (`ddl-auto: none`); almost all tables already exist — a column change requires external manual DDL.

## 2. Stack (verified in `pom.xml`, the source of truth)

- Java **25**, Spring Boot **4.2.0**, Spring Cloud **2026.0.0** (Consul discovery + OpenFeign + hc5)
- Artifact version = service version: **17.1.0** (SemVer; bumped on release, §7)
- Data: `spring-boot-starter-data-jpa` + `mysql-connector-j` (runtime) + `h2` (test) + `spring-boot-starter-jdbc`
- Web: `starter-web` (MVC servlet) + `starter-webflux` (WebClient of the consumers) + `starter-validation` + `springdoc-openapi-starter-webmvc-ui` **3.3.0** (Swagger UI; deshabilitado por defecto en 17.0.0 salvo `APP_SWAGGER_ENABLED=true`)
- Security: `spring-boot-starter-security` + `spring-boot-starter-oauth2-resource-server` + `spring-security-oauth2-jose` + `spring-security-crypto` (JWT RS256, JWKS, Resource Server stateless, Argon2id)
- Docs/exports: Apache POI + `openpdf` (reports), Guava, Caffeine (`starter-cache`)
- `spring-boot-starter-kafka`, `jakarta.mail-api`, `starter-actuator` + `micrometer-registry-prometheus`, `json-path`; Jackson 3 (`tools.jackson`, con jsr310 integrado). Sin fuentes ni dependencias Kotlin (migración completa a Java el 2026-12-19).
- Quality: JaCoCo (report at `target/site/jacoco/jacoco.xml`) → **SonarCloud** (org `um-services`, projectKey `UM-services_UM.tesoreria.core-service`)
- The README §"Versiones de Dependencias" may be outdated vs `pom.xml` (e.g. connector/springdoc): when in doubt, `pom.xml`.

## 3. Commands

There is no Maven wrapper: use the system `mvn` (JDK 25 via sdkman; in CI: `setup-java` temurin 25 + Maven cache).

```bash
mvn -q -DskipTests compile                 # quick compile check (what most agents need)
mvn test                                   # unit suites + slice tests (in-memory H2, no network/DB/Kafka)
mvn -Dtest=GetEstadoChequeraUseCaseImplTest test     # a single test
mvn -B verify                              # everything + JaCoCo (what CI runs)
mvn -Pit verify                            # + ITs (15 archivos *IT.java) against REAL MySQL (see .env below; needs network to the DB)
mvn spring-boot:run                        # local: starts on :8092 (APP_PORT); needs reachable MySQL; Consul/Kafka may fail → see overrides §8
```

- Integration tests (`it` profile, in-memory: `mvn -Pit verify`): create `.env` at the root (ignored by Git) with `IT_DB_HOST/IT_DB_PORT/IT_DB_NAME/IT_DB_USER/IT_DB_PASSWORD` (read-only account; `application-it.yml` disables Consul, Kafka and mail, uses `ddl-auto: none` and a read-only pool). Maven does not load `.env` by itself: `set -a; . ./.env; set +a`. If the expected data is missing (e.g. faculty assignments with chequeras), the ITs fail with an explicit message. Exception: `EscrituraHistorialDevDbIT` (#404) uses its own connection with writes **only on `TEMPORARY` tables** of the session and a `StatementInspector` that blocks any write to real tables; it also needs the `CREATE TEMPORARY TABLES` privilege (skipped without `IT_DB_HOST`).
- Swagger UI: `/swagger-ui/index.html` · spec: `/v3/api-docs` · actuator/prometheus exposed (`management.endpoints.web.exposure.include: "*"`).
- Docker (imagen runtime-only `temurin:25-jre-alpine`, non-root user; el JAR se compila fuera de Docker y `.dockerignore` lo habilita desde `target/`): `mvn -DskipTests package && docker build -t um-tesoreria-core-service .` — the JAR is named `um.tesoreria.core-service.jar` (`finalName`). En CI el job de verificación sube el JAR como artefacto y el job de imagen lo descarga (no se corren los tests dentro de Docker).

## 4. Code map (`src/main/java/um/tesoreria/core/`)

**Estado actual: los slices hexagonales son el código de producción;** no quedan `controller/`, `service/` ni `repository/` raíz, ni fuentes Kotlin ni paquetes `legacy/`. El desarrollo nuevo va a `hexagonal/`; los residuos raíz (§6) no reciben funcionalidad nueva.

```
TesoreriaCoreApplication.java        # single @SpringBootApplication, no extra profiles
hexagonal/        # 152 slices con capas hexagonales, agrupados por subdominio (chequera/, personas/, compras/, contable/, contratos/, dependencias/, guarani/, pagos/, usuarios/, umhub/, ...)
audit/            # auditoría transversal (listeners JPA, outbox, sender, guards)
configuration/    # security/JWT, Kafka, RestClient, properties, web config
client/           # contratos Feign: haberes/core, tesoreria/facturador, guarani, mercadopago
event/ listener/  # eventos Kafka y listeners (PaymentEventListener, NotificacionResultadoListener)
model/            # sólo Auditable (base JPA activa)
util/             # Tool y utilidades compartidas (sin Jsonifier/Jsonifyable)
resources/        # bootstrap.yml (main config), permisos.yaml, roles.yaml, config/tesoreria.properties, banner.txt
```

## 5. Hexagonal layers: rules and real state

**Formal guide: global `hexagonal-arch` skill** (`/home/daniel/.agents/skills/hexagonal-arch`). Per-slice structure: `domain/{model,ports/in,ports/out}` → `application/{service,usecases,exception}` → `infrastructure/{persistence/{entity,mapper,repository,adapter},web/{controller,dto,mapper}}`. Names: `Find{X}ByIdUseCase`, `Jpa{X}RepositoryAdapter`, `{X}Request/Response`, `{X}DtoMapper`. Hard rules: `domain/` 100% pure (only `java.*`+Lombok); `application/` imports only `domain/`; controllers speak DTOs, never `{X}Entity`; `@Builder.Default` → omit from the builder when the source is null in the mappers; cross-slice need → **stop and ask the user** (do not improvise).

**Hard rule — JPA with closed session (`open-in-view: false`):** repository methods must not return JPA entities to be mapped after the repository transaction closes when the mapper reads associations. New queries must return scalar projections/read models (`CriteriaBuilder` + `multiselect(Tuple)` or interface projection) or map inside `@Transactional(readOnly = true)`. Do **not** use `@EntityGraph` to compensate for a mapper: it is a fetch graph, so associations not listed in `attributePaths` become `LAZY` even when the entity declares `@OneToOne` (EAGER by default). `@EntityGraph` is prohibited in new code and guarded by `CrossSliceArchitectureGuardTest.noSeUsanAnotacionesEntityGraph`. See `docs/persistencia-jpa-sin-sesion.md` and `docs/plan-eliminar-entitygraph.md`.

**Estado real (verificado en código, 2026-12-24):**

- **Guard de capas y allowlists en cero:** `CrossSliceArchitectureGuardTest` exige que todo archivo bajo `hexagonal/` viva en `domain/`, `application/` o `infrastructure/`, que `domain/` sólo importe `java.*`/Lombok, que `application/` sólo use su dominio/puertos propios (sin `client/`, `configuration/` ni otros slices) y que `infrastructure/` sólo importe de otros slices sus `domain.ports.in`. Las allowlists shrink-only `cross-slice-baseline.txt`, `controller-entity-baseline.txt` y `query-annotation-baseline.txt` están en **0/0/0** entradas (`2/1/1` líneas de cabecera; no agregar).
- **Sin deuda legacy en slices:** no quedan paquetes `legacy/` ni fuentes `.kt`; 152 slices con capas están agrupados por subdominio. Los residuos globales están en §6 (`core/model` sólo `Auditable` y `core/util` compartido) y no deben recibir imports nuevos desde slices.
- **Composición entre slices:** cuando un slice necesita datos de otro usa gateways outbound + puertos públicos del slice dueño; ejemplos: `chequera/estadoChequera` (`EstadoChequeraGateway`/`RecalcularPagadoGateway`), `cobranza/importacionPago` (`ImportacionChequeraGateway`/`JpaImportacionChequeraGatewayAdapter`) y `chequera/envio` (`EnvioSedeAccessGateway`, `EnvioChequeraGateway`). Si hace falta una composición nueva, **preguntar antes** (no crear dependencia directa entre slices).
- **Tests alineados a los slices:** el árbol de tests refleja el paquete de producción; se movieron los tests de `core/controller` y `hexagonal/persona` a sus slices (`contable/bancaria`, `contratos/cursoCargoContratado`, `contable/ejercicio`, `academico/plan` y `personas/persona`).

### Slice → REST base route table (reference; verify against controllers/`@RequestMapping`; short + long alias coexist)

| Group | Slice (package under `hexagonal/`) | REST base |
|---|---|---|
| root | `auth` | `/api/tesoreria/core/auth` (`login`, `refresh`, `logout`, `jwks`, `service-token`, `change-password`, `me/{userId}`) |
| root | `comprobante` | `/comprobante` + long alias |
| root | `lectivo` | `/lectivo` + alias |
| root | `matriculacionContext` | `/matriculacionContext` + alias (controller without a `controller/` subpackage) |
| root | `mercadoPagoContext` | `/api/tesoreria/core/mercadoPagoContext` |
| root | `notificacion` | `/notificacion` + alias `/api/tesoreria/core/notificacion` (mail de chequera delegado a `MailChequeraUseCase`, notificaciones de deudor suspendido y pago a proveedor; gateway de notificación y persistencia `notificacion_examen`) |
| root | `sistema/ldap` | `/usuarioldap` + alias `/api/tesoreria/core/usuarioldap` (GET por documento, POST, GET `/add` con `@RequestParam` preexistente; `usuarios_ldap`/`info_ldap`) |
| root | `sistema/tool` | `/tool` + alias `/api/tesoreria/core/tool` (`POST /mailvalidate`); `sistema/tipoImpresion` sin REST (puerto `TipoImpresionNombrePort`) |
| root | `sheet` | `/sheet` + alias `/api/tesoreria/core/sheet` (13 reportes XLSX con POI: ingresos, deuda, ejercicio OP/ingreso, eficiencia/comparativo pre, matriculados, inscriptos, suspendidos, contratados, libro IVA, proveedores y facturas pendientes; `SheetGateway`/`Adapter`, `SheetFacultadClient`; `RecibosEmitidosReportAdapter` consume `SheetUseCase.generarLibroIvaXlsx`) |
| root | `setup` | `/setup` + alias |
| root | `track` | `/track` + alias |
| root | `ubicacionArticulo` | `/ubicacionArticulo` + alias |
| `chequera/` | `arancelPorcentaje` | `/arancelporcentaje` (+ alias) |
| `chequera/` | `arancelTipo` | `/aranceltipo` (+ alias) |
| `chequera/` | `baja` | `/baja` + alias |
| `chequera/` | `chequeraCuota` | `/chequeraCuota` + alias |
| `chequera/` | `chequeraPago` | `/chequeraPago` + alias |
| `chequera/` | `chequeraSerie` | `/chequeraserie` + alias |
| `chequera/` | `chequera` | `/chequera` + alias `/api/tesoreria/core/chequera` (fachada legacy: delete, sendChequera/sendCuota/notificaDeudor, generatePdf/generateCuotaPdf, extendDebito, track, spoter, lastPre, cuotas/pagos, status; `ChequeraGateway`/`ChequeraGatewayAdapter` + `LegacyChequeraGateway`; `LegacyChequeraGatewayAdapter` en `infrastructure/adapter` consume `SpoterUseCase` y `SincronizeUseCase`) |
| `chequera/` | `sincronizacion` | `/sincronize` + alias `/api/tesoreria/core/sincronize` (institucional, carreraalumno, carrera; `SincronizacionGateway`/`SincronizacionFacultadClient`) |
| `chequera/` | `spoter` | — no REST; `SpoterUseCase`/`SpoterService` y `SpoterGateway`/`SpoterGatewayAdapter` consumidos por `LegacyChequeraGatewayAdapter` |
| `chequera/` | `emision` | `/api/tesoreria/core/emision/chequera` + alias `/api/tesoreria/core/emisionChequera` (contexto, borrador, completar, política, emisión e impresión del borrador; `.../incompletas` con `borradores`, `job/{id}/emision`, `job/{id}`, `job/{id}/cancelar` y `job/pendientes`; `.../borradores/resumen/lectivo/{lectivoId}` y `.../borradores/sede/facultad/{facultadId}/lectivo/{lectivoId}/geografica/{geograficaId}` para la exportación de borradores abiertos por facultad y sede; `.../generacion` con `preview`, `borradores`, `emision`, `job/{id}`, `job/{id}/emision`, `job/{id}/cancelar` y `job/pendientes`) |
| `chequera/` | `eliminacion` | `/api/tesoreria/core/chequera` (long only): `DELETE /eliminar/{facultadId}/{tipoChequeraId}/{chequeraSerieId}` (`409` si la chequera tiene pagos, permiso `chequeras.eliminar`) y `POST /desasignar/{facultadId}/{tipoChequeraId}/{chequeraSerieId}` (persona y documento en `0`, permiso `chequeras.modificar`); ambos validan la sede con `SedeAccessValidator` |
| `chequera/` | `reemplazo` | `/api/tesoreria/core/chequera/reemplazo` (long only): `POST /` (mueve la chequera a las tablas `*_reemplazo` y marca `chequera_serie_control`), `POST /deshacer/{chequeraReemplazoId}` y `GET /reemplazadas/{personaId}/{documentoId}/{lectivoId}`; permisos `chequeras.reemplazo.consultar`/`.ejecutar`/`.deshacer` |
| `chequera/` | `proceso` | `/proceso/chequera` + alias `/api/tesoreria/core/proceso/chequera` (proceso encadenado por facultad y sede: EMISIÓN → EXTENDER_DÉBITOS → MAILING; `POST /procesos`, `GET /procesos/pendientes`, `GET /procesos/lectivo/{lectivoId}`, `GET /procesos/{procesoId}`, `POST /procesos/{procesoId}/cancelar` y `POST /procesos/{procesoId}/reanudar`; bloqueo por alcance en `chequera_alcance_lock`; tablas de `docs/sql/V439__chequera_proceso.sql`; permisos `chequeras.proceso.consultar`/`.ejecutar`) |
| `chequera/` | `chequeraTotal` | `/chequeratotal` (+ alias) |
| `chequera/` | `claseChequera` | `/clasechequera` + alias |
| `chequera/` | `estadoChequera` | `/api/tesoreria/core/chequera` → only `/estado/{facultadId}/{tipoChequeraId}/{chequeraSerieId}/{alternativaId}` (`report-service` contract, 6.0.0 removed `{debitoTipoId}`) |
| `chequera/` | `lectivoCuota` | — no REST; internal port (consumed by `politicaArancelaria`) |
| `chequera/` | `politicaArancelaria` | `/api/tesoreria/core/politicaArancelaria` (long only): recálculo legacy por índice único y **P.A. automática** (`POST /persona/{personaId}`, `POST /masiva`, `GET /masiva/{jobId}`, `POST /masiva/{jobId}/detalle`, `POST /masiva/{jobId}/cancelar`, `GET /masiva/pendientes`; permisos `chequeras.politica.consultar`/`.ejecutar`; tablas de `docs/sql/V451__politica_arancelaria_masiva.sql`) |
| `chequera/` | `producto` | `/producto` + alias |
| `chequera/` | `pagarFile` | `/pagarfile` + alias `/api/tesoreria/core/pagarfile` (generación del ZIP PAGAR; `PagarFileUseCase` sobre `ChequeraCuotaDeudaQueryUseCase`) |
| `chequera/` | `plantillaArancel` | `/plantillaarancel` + alias (GET `/plantilla/{facultadId}/{lectivoId}/{tipochequeraId}/{aranceltipoId}`; `PlantillaArancelUseCase`, gateway sobre `lectivoCuota` y `arancelPorcentaje`) |
| `chequera/` | `tipoChequera` | `/tipoChequera` + alias y vistas `/tipochequerasede` + alias (6 GET), `/tipochequeralectivosede` + alias (GET `/disenho/{facultadId}/{lectivoId}/{geograficaId}`); búsqueda y diseños por sede |
| `cobranza/` | `importacionPago` | `/api/tesoreria/core/cobranza/importacion` (long only): `GET /canal`, `POST /{canal}/preview` y `POST /{canal}` (multipart; PMC, PAGAR, Rapipago, Click de Pagos, Débito Directo, Débito VISA y PayPerTIC por período), `POST /pay-per-tic/archivo` (subida del XLSX), `POST /{canal}/{id}/reacreditar` (Rapipago), `POST /buscar`, `GET /{id}`, `GET /{id}/no-registrados`, `GET /{id}/rechazos`, `DELETE /{id}`. Usa `ImportacionChequeraGateway`/`JpaImportacionChequeraGatewayAdapter` sobre puertos públicos de `chequeraSerie`/`chequeraCuota`/`chequeraPago` y `ChequeraDebitoUseCase`; sin cambios de esquema. Handoff: `HANDOFF_PAGOS_CHEQUERAS.md` en el root del workspace |
| `cobranza/` | `generacionArchivo` | `/api/tesoreria/core/cobranza/generacion` (long only): `GET /canal`, `POST /{canal}/preview`, `POST /{canal}`, `POST /debito-directo/anulacion`, `POST /debito-visa/anulacion`, `POST /debito-directo/reprogramacion`. Layouts de PMC, Click de Pagos, Débito Directo y VISA en memoria; PAGAR/PayPerTIC delegados a los generadores existentes. Sin cambios de esquema. Handoff: `HANDOFF_PAGOS_CHEQUERAS.md` |
| `cobranza/` | `payPerTic` | `/paypertic` + alias (GET `/periodo/{desde}/{hasta}`, PUT `/{payperticId}`) y `/payperticfile` + alias (GET `/generate/{filename_return}/{desde}/{hasta}`, POST `/upload`); persistencia `paypertic`/`vw_cuota_deuda_ppt`, `PayPerTicFileGateway` sobre puertos públicos y consumidores de importación/generación adaptados |
| `compras/` | `articulo` | `/articulo` + alias |
| `compras/` | `autorizanteEnvio` | `/api/tesoreria/core/compras/autorizanteEnvio` (long only): `GET /usuario/{usuarioId}`, `PUT /usuario/{usuarioId}` (body `dependenciaIds[]`), `POST`/`DELETE /usuario/{usuarioId}/dependencia/{dependenciaId}`, `GET` (listado). Alias deprecado `/api/tesoreria/core/compraPedidoAutorizante` durante una release |
| `compras/` | `facturaPendiente` | — no REST; exposed by the legacy `FacturacionElectronicaController` (`/api/tesoreria/core/facturacionElectronica`) |
| `compras/` | `proveedor` | `/proveedor` + alias |
| `compras/` | `proveedorMovimiento` | `/proveedorMovimiento` (+ alias) |
| `compras/pedidos/` | `compraPedido` | `/api/tesoreria/core/compraPedido` (long only): `GET /` (`dependenciaIds`), `POST /search`, `GET /{id}`/`/numero/{numero}`, `POST`/`PUT`, `POST /{id}/enviar?usuarioId=`, `POST /{id}/aprobar` (7.0.0: renamed from `autorizar`), `POST /{id}/rechazar` (body `autorizanteId`+`motivo`), `POST /{id}/descartar` |
| `compras/pedidos/` | `compraPedidoItem` | `/api/tesoreria/core/compraPedidoItem` (long only) |
| `compras/pedidos/` | `compraPedidoSecuencia` | — no REST; internal port (correlativo anual) |
| `compras/pedidos/` | `compraPedidoHistorial` | `/api/tesoreria/core/compraPedidoHistorial` (long only) |
| `contable/` | `asiento` | — no REST (empty web/controller) |
| `contable/` | `balance` | `/balance` + alias `/api/tesoreria/core/balance` (Excel de sumas y saldos/mayor y consultas JSON; gateway `ContabilidadReportesGateway`/`ContabilidadReportesGatewayAdapter`) |
| `contable/` | `coeficienteInflacion` | `/coeficienteinflacion` + alias (catálogo de coeficientes; persistencia JPA con `findByAnhoAndMes`) |
| `contable/` | `lectivoTotal` | `/lectivototal` + alias (consulta por tipo y producto; `lectivo_total`) |
| `contable/` | `contabilidad` | `/contabilidad` + alias `/api/tesoreria/core/contabilidad` (ajuste de asiento de costo; base de saldos, asientos y bloqueo por ejercicio) |
| `contable/` | `asientoIngreso` | `/api/tesoreria/core/asientoIngreso` + alias `/asientoIngreso` (consulta, regeneración y job masivo por rango) |
| `contable/` | `asientoInflacion` | `/asientoinflacion` + alias (GET `/resultado/{ejercicioId}` y `/bienesuso/{ejercicioId}`; POST `/{ejercicioId}/{variante}` con `resultado` o `bienes-uso`; `AsientoInflacionUseCase`, `AsientoInflacionGatewayAdapter` y `EjercicioExceptionAdvice` en `ejercicio` cubre ambos controllers) |
| `contable/` | `ingresoPeriodo` | — no REST; vista `vw_ingreso_periodo` (`IngresoPeriodoUseCase`) consumida por `SheetService` |
| `contable/` | `cuenta` | `/cuenta` + alias y `/cuentamensual` + alias (GET ingresos/gastos por mes; vistas `vw_cuenta_search`/`vw_cuentamensual`) |
| `contable/` | `cuentaMovimiento` | `/cuentaMovimiento` + alias (incluye `entregaDetalle` sobre `vw_cuenta_movimiento_asiento`) |
| `contable/` | `lectivoTotalImputacion` | `/lectivototalimputacion` + alias |
| `contratos/` | `contrato` | `/contrato`, `/contratofactura`, `/contratoperiodo`, `/contratoexcluido`, `/contratotool` (+ alias largos `/api/tesoreria/core/...`, y `/api/core/contratotool` legacy) |
| `contratos/` | `cursoCargoContratado` | `/cursocargocontratado` + alias `/api/core/cursocargocontratado` (careful: **without** `/tesoreria`) |
| `dependencias/` | `dependencia`, `facultad`, `geografica`, `ubicacion` | each `/{entidad}` + long alias |
| `extern/facultad/` | `tesoreriaEstado` | — no REST; the adapter is a consumer to the faculty service |
| `guarani/` | `alumnoGuarani` | `/api/tesoreria/core/guarani/alumno` (long only) |
| `guarani/` | `guaraniBeneficio`, `guaraniPropuestaTipoChequera`, `guaraniUbicacion` | each `/api/tesoreria/core/{slice}` (long only) |
| `personas/` | `documento`, `domicilio`, `persona` | each `/{entidad}` + alias; `domicilio` expone `POST /domicilio/unifieds` sobre `vw_domicilio_key` |
| `personas/` | `personaBeneficiario` | `/personaBeneficiario` + alias `/api/tesoreria/core/personaBeneficiario` (GET por personaUniqueId, POST, PUT, DELETE; persona anidada por puerto público) |
| `personas/` | `personaSuspendido` | `/personaSuspendido` + alias `/api/tesoreria/core/personaSuspendido` (listado por sede, GET por id/unique, POST, DELETE; persistencia `persona_suspendido`) |
| `personas/` | `postal` | `/postal` + alias `/api/tesoreria/core/postal` (GET por código postal) |
| `personas/` | `legajo` | `/api/tesoreria/core/legajo` (long only) y puerto interno `LegajoKeyUseCase` sobre `vw_legajo_key` |
| `umhub/` | `campanha`, `reservaVacante`, `consulta` | each `/api/tesoreria/core/umhub/{slice}` (long only) |
| `usuarios/` | `usuario` | `/usuario` + alias |
| `usuarios/` | `solicitudAcceso` | `/api/tesoreria/core/solicitudAcceso` (long only): `POST /` (alta del pedido), `GET /pendiente`, `GET /usuario/{userId}`, `PUT /{id}/resolver`. DDL externo: `docs/sql/V419__solicitud_acceso.sql` (tabla `solicitud_acceso`) |
| `usuarios/` | `usuarioChequeraClaseChequera`, `usuarioChequeraFacultad`, `usuarioChequeraGeografica` | each `/api/tesoreria/core/{slice}` (long only) |

Rules about routes:

- **Every controller exposes the long route** `/api/tesoreria/core/...`, and the controllers inherited from legacy also keep the short one (`/chequeraCuota`), because VB6 calls the service directly on port 8092 without crossing the gateway. The gateway only routes `/api/tesoreria/core/**`: a controller without the long alias exists but is unreachable for frontends (the request falls through to the static-resource handler and returns 404). `ControllerRouteAliasTest` (architecture tests) fails the build if a controller declares only the short mapping. New slices may register the long route only.
- `personas/persona` also exposes exam debt: `GET /persona/deudaExamen/facultad/{facultadId}/persona/{personaId}/{documentoId}/fecha/{fechaExamen}` (with a temporary `manual == 1` patch marked in the code — see CHANGELOG 5.0.1).
- The public route is a contract: removing segments or fields → major SemVer + documented consumer migration (`report-service`, frontends, other services).

## 6. Residual legacy (what remains, what not to do)

**The legacy layer was migrated:** root `controller/`, `service/`, `repository/`, `extern/` and `exception/` directories and all Kotlin sources are gone; no `legacy/` packages remain under `hexagonal/`. Production endpoints live in slice controllers with DTOs/mappers and local exceptions. Residual root packages:

- `core/model/` — only `Auditable` remains an active JPA base; the legacy model DTOs/classes (`CursoFusionContratado`, `DomicilioHistorico`, `PageRequest`, `PaginatedResponse`, `model/dto`) were removed.
- `core/util/` (`Tool`, `Periodo`, `CodigoI2of5`, `CuitTool`, `SantanderContratosLayout`, `FileInfo`) — shared utilities may be used where already established. `Jsonifier`/`Jsonifyable` were removed; JSON serialization belongs to infrastructure with the Spring-injected `ObjectMapper` (see `JsonFacturacionAdapter`), and logs use SLF4J parameterized arguments/`toString`, never manual JSON utilities.
- `ModelMapper` bean and dependency were removed; new code uses explicit DTO/domain/persistence mappers. `ChequeraGatewayAdapter` maps ports to local `*Data` explicitly without Jackson; `AsientoIngresoJobMapper` uses the injected Spring `ObjectMapper`; `KafkaConsumerConfig` shares one `kafkaJsonMapper()` helper; `JacksonEscrituraValorSerializer` keeps its own mapper for the immutable historial format.

Rules:
- A slice must not add dependencies on root residual packages (`model` non-`Auditable`); prefer local read models, DTOs, exceptions and ports. The guard keeps `core.extern`, `core.exception` and non-`Auditable` `core.model` prefixes forbidden.
- Controllers speak DTOs/web models, never JPA entities; cross-slice calls go through outbound gateways and public `domain.ports.in` interfaces (§5).
- If removing or migrating a residual root package, do it slice by slice with explicit request and documented in `CHANGELOG.md` + the affected diagram.

## 7. Workflow and release (Git + docs)

- **Branches:** one branch per GitHub issue, `<number>-<kebab-title>` (e.g. `413-chorerelease-preparar-version-600-...`); PR → `develop`; `main` for release/CI JVM+Sonar; `develop`→deploy-develop, `staging`→deploy-staging. Labels: `feature`, `breaking-change`, `refactoring`, `documentation` (+ milestone).
- **Commits:** Conventional Commits with slice scope: `feat(chequera/estadoChequera): ...`, `fix(personas/deudaExamen): ...`, `chore(release): prepare version X.Y.Z`. For commits use the `git-commit-expert` skill; issues/PRs: `github-issue-creator`/`github-pr-creator`.
- **SemVer (release decision, not arbitrary):** `pom.xml` = service version. Breaking in the public API (URL, contract, exposed schema) → **major** (criterion used in 5.0.0/6.0.0); additive feature → minor; fixes → patch.
- **Release (`release-documentation` skill):** update together `pom.xml`, `CHANGELOG.md` (Keep a Changelog: `## [X.Y.Z] - date` + `### Added/Changed/Fixed/Removed` sections **with a `> Based on git diff …` quote block** verifying each claim against the real code), `README.md` (new `## Novedades X.Y.Z (verificado en código)` section on top of all, and "Versión actual" in the header), `docs/README.md` (version header + line for the touched slice) and the `docs/hexagonal-*.mmd` that changed structure. Date = the environment's current day.
- **Mermaid diagrams (`docs/*.mmd`):** the `generate-docs.yml` workflow validates them with `@mermaid-js/mermaid-cli` (chrome-headless-shell) and publishes to GitHub Pages (`https://um-services.github.io/UM.tesoreria.core-service/`). Mandatory rules (from `docs/README.md`): no empty `namespace`; generics with `~T~`; stereotypes with spaces `<< interface >>` (the compact form breaks the viewer); clean files (do not trust `docs/script.js` runtime sanitize). Local viewer: `docs/index.html`. Use the `mermaid-diagram-generator` skill.
- **README historical sections:** `README.md` retains historical `Novedades` entries (they describe the state at each release); the current overview of structure, routes, exceptions and JPA rules lives in this file, `AGENTS.md` §5 and the diagrams. Always verify against real `@RequestMapping`; the truth of routes is the §5 table.

## 8. Runtime and config (`src/main/resources/bootstrap.yml`)

- Port `${APP_PORT:8092}`; app `tesoreria-core-service` registered in Consul `consul-service:8500` (tags `tesoreria,core`) con `spring.cloud.consul.discovery.query-passing: true` (Feign/LoadBalancer sólo ven instancias con los checks en `passing`; 11.2.1).
- Datasource: `jdbc:mysql://${app.server}/${app.database}` — `app.server`/`app.user`/`app.password` sin default desde 17.0.0 (`APP_SERVER`, `APP_USER`, `APP_PASSWORD`; `APP_DATABASE` default `tesium`). `app.logging` default `info` (`APP_LOGGING`). Hikari: pool 100, leak-detection 60s.
- Seguridad (17.0.0): `APP_SECURITY_ENABLED` (default true) activa `CoreSecurityConfig` y los interceptores; `APP_JWT_*` configuran issuer/audiencia/TTL 900 s/claves PEM/rotación/`require-configured-key`; `APP_REFRESH_EXPIRATION_DAYS`, `APP_COOKIE_SECURE`, `APP_LOGIN_MAX_ATTEMPTS`/`APP_LOGIN_LOCK_MINUTES`, `APP_PASSWORD_ARGON2_*` y `APP_SERVICE_TOKEN_TTL_SECONDS`. Los secretos de clientes de servicio son `TESORERIA_*_SERVICE_SECRET` (`app.security.service-clients`). `actuator` expone sólo `health,info`; `springdoc` queda apagado salvo `APP_SWAGGER_ENABLED=true`. DDL externo: `docs/sql/V459__auth_password_argon2id.sql` y `docs/sql/V460__auth_refresh_token.sql`.
- JPA: `ddl-auto: none`, `open-in-view: false`, MySQLDialect. Kafka: `${SPRING_KAFKA_BOOTSTRAP_SERVERS:kafka:9092}`; `KafkaTopicsConfiguration` declara `send-chequera`/`send-cuota`/`send-correo` y los dos DLT (`payment-processed.DLT`, `notificacion-resultado.DLT`, retención 14 días) y los crea el `KafkaAdmin` auto-configurado de `spring-boot-starter-kafka`, con `spring.kafka.admin.fail-fast: true` y `modify-topic-configs: true` (sin broker o sin permisos de topics el servicio no arranca; 11.6.1). Both consumers (`payment-processed` and `notificacion-resultado`) build their own `ConsumerFactory` in `KafkaConsumerConfig` — that factory also carries `auto.offset.reset` from `spring.kafka.consumer.auto-offset-reset`, because the yml value does not reach a hand-built factory by itself — and deserialize to the target type with `useHeadersIfPresent = false` (they ignore `__TypeId__`, so the producer's Java class name is irrelevant); the generic `spring.kafka.consumer.value-deserializer`/`spring.json.*` keys no longer exist in `bootstrap.yml` (11.0.0) and `key-deserializer` was removed in 11.6.1 (the factories pass the `StringDeserializer` instance). Mail: the core does **not** open SMTP any more (11.0.0): it publishes `send-correo`/`send-chequera`/`send-cuota` through `CorreoEventPublisher`, `spring.mail`/`app.mail` were removed and `jakarta.mail-api` is only there for `ToolService.mailValidate`; the old `app.testing` redirect has no readers. Logging: level `${app.logging}` (default `info` desde 17.0.0; override con `APP_LOGGING`).
- Unit tests (`src/test/resources/application.yml`): in-memory H2 `tesium_test` + `ddl-auto: create-drop` + `allow-circular-references: true` (there are legacy cycles: **do not** add more), Kafka listener `auto-startup: false` and `KafkaAutoConfiguration` excluded (no broker → no topic creation nor admin timeout), `app.security.enabled: false` y las autoconfiguraciones de seguridad/OAuth2 Resource Server excluidas (los tests de seguridad importan la cadena explícitamente). `it` profile: `application-it.yml` with `IT_DB_*` and Kafka excluded. **Note:** the test profile uses `spring.jpa.open-in-view: false`, same as production; run persistence-related suites with `-Dspring.jpa.open-in-view=false` and follow `docs/persistencia-jpa-sin-sesion.md`.
- **`MERCADO_PAGO_ACCESS_TOKEN` (mentioned by the README §Variables de Entorno) is not read in this code.** The Mercado Pago token lives in `tesoreria-mercadopago-service`; core integrates with it only via Feign (through `MercadoPagoPreferenceGatewayAdapter`) + Kafka events. In slices `pagos/pago` and `pagos/tipoPagoFecha`, Mercado Pago is `tipoPagoId = 18` (`TIPO_PAGO_MERCADO_PAGO`).

## 9. Sources of truth (order)

1. **The code** (`src/main/java`) and `pom.xml` — always when in conflict with docs.
2. Global **`hexagonal-arch`** skill — slice rules (structure, naming, purity, cross-slice "ask").
3. `docs/hexagonal-<slice>.mmd` + index `docs/README.md` — structure and endpoints per module (kept release by release; if a slice changes and its diagram does not, fixing it is part of the change).
4. `docs/persistencia-jpa-sin-sesion.md` + `docs/plan-eliminar-entitygraph.md` — mandatory JPA/session rules, projections vs entity mapping and the `@EntityGraph` removal plan/history.
5. `CHANGELOG.md` — what changed and **why** (each release cites the diff and the SemVer criterion).
6. `README.md` — human onboarding; recent "Novedades" on top; beware of old sections (§7).
7. Skills: `java-expert`, `spring-boot-expert`, `github-actions(-expert)`, `mermaid-diagrams`, `report` (opencode issues). There is no agent configuration in the repo (no `opencode.json` and no `.claude/commands`); `.claude/settings.local.json` only has local Bash/Read permissions.

## 10. Checklist when touching code (real anti-patterns of this repo)

- [ ] Modifying a slice? First `hexagonal-arch` (purity, builder-default, naming) and its diagram in `docs/`.
- [ ] Need a type from another slice? **Ask the user** (skill options: own copy / id-only / outbound port to B's public port / shared kernel / merge). Do not silence the problem.
- [ ] Changing a public URL or DTO field? Major + documented consumer migration.
- [ ] Adding or changing a REST handler? Clasificalo con `@RequierePermiso` (clave existente en `permisos.yaml`), `@AutenticadoEndpoint` o `@PublicoEndpoint` (allowlist en `CoreSecurityConfig`); lo exige `SecurityCoverageGuardTest` (§11).
- [ ] Touching legacy and a new feature is needed? Evaluate a slice; do not inflate legacy.
- [ ] Pre-existing violation inside the slice you touch? Clean it in the same change (skill rule).
- [ ] Persistence: repository returns a projection/read model (no entity mapped outside transaction)? No `@EntityGraph` added? Associations are not read from an entity after the repository returns? See `docs/persistencia-jpa-sin-sesion.md`.
- [ ] Persistence tests: run the affected suites with `-Dspring.jpa.open-in-view=false` and validate nulos, orden, filtros y contrato JSON.
- [ ] Test: unit test mirroring the slice structure; `@WebMvcTest` + `@Import(XDtoMapper.class)` + `@MockitoBean` + `MockMvcTester` for controllers; manual Mockito for use cases (see `GetEstadoChequeraUseCaseImplTest`). Sonar measures coverage via JaCoCo.
- [ ] Docs: `mvn -q -DskipTests compile` + `mvn -Dtest=... test` before considering it done; diagrams validated by CI in the PR.
- [ ] Release: full §7 checklist (pom + CHANGELOG + README + docs/README + .mmd) with `> Based on git diff …` blocks.

## 11. Permissions: catalog, assignment and feature gating

The permission system lives in the `hexagonal/usuarios/` subdomain (slices `permiso`, `rol`, `rolPermiso`, `usuarioRol`, `usuarioPermiso`, `permisoEfectivo`). Two-halves model: the **key in the catalog** `permiso` (data, administrable) and the **reference in the code** (behavior). They are linked **only by the key text**, with the `modulo.accion` convention (e.g. `pagos.reembolsos`; the `modulo` groups the UI).

Current state (verified in code):
- **Assignment: complete.** Catalog with CRUD (`POST/PUT/DELETE /api/tesoreria/core/permiso`), roles, role×permission matrix (`rolPermiso`), overrides (`usuarioPermiso`), and effective bundle (`GET /api/tesoreria/core/permisoEfectivo/usuario/{userId}`).
- **Backend gating: obligatorio desde 17.0.0.** `CoreSecurityConfig` (Resource Server JWT stateless) rechaza con `401` toda request sin JWT salvo la allowlist pública. `PermissionWebConfig`, con `ConditionalOnProperty(app.security.enabled=true, matchIfMissing=true)`, registra `RequierePermisoInterceptor` (fail-closed: `@RequierePermiso` toma la `Authentication` de Spring Security y el permiso efectivo; `permitirServicio=true` admite `ROLE_SERVICE`) y `ScopeEnforcementInterceptor`/`ScopeValidator` (valida `geograficaId`/`facultadId` contra la sede/facultad del usuario). `JwtIdentityRequestFilter` expone el `sub` numérico como `X-User-Id` y oculta `X-User-Id`/`X-Usuario-Id` del cliente si no hay JWT válido (sin fallback). Todo handler REST debe estar anotado con `@RequierePermiso`, `@AutenticadoEndpoint` o `@PublicoEndpoint`; `SecurityCoverageGuardTest` falla si falta la clasificación o la clave no existe en `permisos.yaml`. **Los endpoints legacy ya no están abiertos**: clientes/scripts deben autenticarse (JWT de usuario o token de servicio).
- **Auth y sesiones:** `POST /auth/login` valida con `PasswordHasher` (Argon2id; rehash transparente de SHA-256), limita intentos por login (`LoginAttemptService`, `429`) y devuelve access token + cookie `refresh_token` HttpOnly/SameSite=Strict. `POST /auth/refresh` (cookie + `X-Refresh-Request: 1`) rota el refresh y revoca la familia ante reuso; `POST /auth/logout` revoca la familia. `change-password` invalida todas las sesiones del usuario y abre una nueva; `me/{userId}` y `change-password` exigen el JWT del mismo usuario. `GET /permisoEfectivo/usuario/{userId}` exige token propio o rol `ADMIN_TESORERIA`. Los servicios internos obtienen JWT corto en `POST /auth/service-token` (clientId/clientSecret/audiencia configurados en `app.security.service-clients`).
- **Access requests (bandeja):** slice `solicitudAcceso` (also under `usuarios/`) stores "Solicitar acceso" requests from the frontend in `solicitud_acceso` (`docs/sql/V419__solicitud_acceso.sql`, external DDL). `POST /api/tesoreria/core/solicitudAcceso/` is annotated `@AutenticadoEndpoint` (cualquier usuario autenticado); `GET /pendiente`, `GET /usuario/{userId}` and `PUT /{id}/resolver` are annotated `@RequierePermiso("permisos.administrar")`. **Approving does not grant the key**: the administrator still assigns it in the Usuarios screen, so there is a single write path into the permission engine. A 403 must never be translated into a logout on the client.
- **Inventory as code (source of truth):** `src/main/resources/permisos.yaml` declares every key (`version: 1` + list of `aplicacion`, `clave`, `modulo`, `descripcion`, `activo`). `PermisoManifestSyncRunner` reconciles the `permiso` table on startup (`app.permissions.manifest-sync.enabled`, default true; `dry-run` flag) and `POST /api/tesoreria/core/permiso/sync` does the same on demand (`{ "dryRun": true }` shows the diff). Semantics: missing in DB → insert; present in both → update metadata; present in DB but absent from the file → **`activo = 0`** (never hard delete, to preserve `rol_permiso`/`usuario_permiso`). An empty manifest is rejected. The first deploy with a partial manifest would retire everything else, so keep the file complete; `PermisoManifestLoaderTest` validates the real file in CI. Note: the legacy bridge (`addLegacy`) still grants `administrador.panel`/`chequeras.*` from user flags regardless of `activo`.
- **Role seed as code:** `src/main/resources/roles.yaml` declares the seed roles and their matrix (`ADMIN_TESORERIA`, `OPERADOR_CHEQUERAS`, `OPERADOR_COMPRAS_PAGOS`, `OPERADOR_SEDE`, `OPERADOR_CONTRATOS`, `CONSULTA_EXTERNO`, `ADMIN_GUARANI`, `OPERADOR_GUARANI`, `OPERADOR_PREUNIVERSITARIO`, `CONSULTA_GUARANI`, `AUDITORIA_LECTURA`, `OPERADOR_FACTURACION`). `RolesManifestSyncRunner` (`@Order(2)`, after the permission sync) creates missing roles, updates `descripcion`/`activo` and **reconciles `rol_permiso`** for the declared roles only; roles created from the UI are untouched, and per-user exceptions stay in `usuario_permiso`. `permisos` accepts exact keys and wildcards (`*`, `modulo.*`). Empty manifest is rejected; an exact key that does not exist aborts startup; a wildcard with no matches only logs a warning. Offline recovery after a DB restore: `docs/sql/V424__roles_semilla.sql` (same matrix, idempotent, creates the RBAC tables if missing).

### Regla de clasificación de endpoints (desde 17.0.0)
**Todo handler REST debe estar clasificado** con exactamente al menos una de: `@RequierePermiso("<clave>")` (clave existente en `permisos.yaml`, agregar `permitirServicio = true` sólo si lo consumen otros servicios), `@AutenticadoEndpoint` (exige JWT y aplica su propia regla de ownership) o `@PublicoEndpoint` (sólo si coincide con la allowlist de `CoreSecurityConfig`). `SecurityCoverageGuardTest` falla el build si falta la clasificación o la clave no existe. No agregar endpoints públicos ni cambiar la allowlist sin autorización explícita; los clientes legacy ahora deben autenticarse igual que el resto (JWT de usuario o token de servicio).

### How to add a new feature that requires a permission
1. **Choose the key** `modulo.accion` and **register it in the versioned manifest** `src/main/resources/permisos.yaml` in the same PR (the catalog `permiso` table is derived from that file; the Catálogo screen is read-only).
2. **Wire the key into the new code**:
   - **Backend:** `@RequierePermiso("<clave>")` on the endpoint (enabled by default whenever `app.security.enabled` is true; fail-closed); usa `permitirServicio = true` sólo para consumo servicio-a-servicio.
   - **Frontend:** `permisoGuard('<clave>')` on the route, `permiso` on the menu item and `*uiPermiso` on actions.
3. The feature is born **deny-by-default**: it is enabled from the administrador (checking the key on a **role** and assigning it, or with a direct **override** for the user).
4. **Verify** with the Simulator that the user has it and where it comes from.

### Anti-pattern: "phantom permission"
Do not register keys that no code reads. Declaring the key **in the same change** that wires the feature avoids switches with no effect. The key is a **contract**: changing it forces updating code + catalog + migrating the assignments.

## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

When the user types `/graphify`, use the installed graphify skill or instructions before doing anything else.

Rules:
- When graphify-out/graph.json exists, run `graphify query "<question>"` before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. Read raw files only for lines the graph or an earlier read already located. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- Dirty graphify-out/ files are expected after hooks or incremental updates; dirty graph files are not a reason to skip graphify. Only skip graphify if the task is about stale or incorrect graph output, or the user explicitly says not to use it.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.
