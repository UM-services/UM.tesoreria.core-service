# Plan — Eliminar `@EntityGraph` del proyecto sin reintroducir hidratación en sesión cerrada

Fecha: 2026-12-22
Estado: implementado (2026-12-22)

> **Guía normativa:** las reglas permanentes para evitar la reaparición del problema están en [`persistencia-jpa-sin-sesion.md`](persistencia-jpa-sin-sesion.md). Este documento conserva el diagnóstico y el registro del plan de eliminación de `@EntityGraph`.

## 1. Objetivo y alcance

Eliminar las **10 consultas con `@EntityGraph`** distribuidas en 4 repositorios JPA del layer hexagonal, reemplazándolas por consultas que devuelvan **proyecciones escalares / read models** (interface projection o `CriteriaBuilder` + `multiselect(Tuple)`) o por composición vía puertos públicos, de modo que ningún mapper lea asociaciones de una entidad JPA después de que el `EntityManager` se cerró.

Reglas duras que aplican a todo el plan:

- No agregar `@Query` (ni JPQL ni nativo) ni SQL escrito a mano (`JdbcTemplate`, `createNativeQuery`, etc.).
- No agregar `@RequestParam` nuevos.
- No tocar rutas, DTOs de respuesta, permisos ni DDL.
- No agregar imports de entidades/modelos de otro slice fuera de la allowlist actual (`cross-slice-baseline.txt` es shrink-only). Usar joins de Criteria por nombre de atributo (`root.get("chequeraSerie")`) o proyecciones en el propio slice.
- Mantener el contrato JSON de todos los endpoints (incluidos los legacy que consumen los gateways): mismas claves, valores, nulos y orden.

## 2. Diagnóstico: por qué `@EntityGraph` es el problema y qué no repetir

### 2.1 El error a no repetir

Los adaptadores mapean **entidades JPA completas** a dominio fuera de la transacción del repositorio Spring Data:

```
UseCase -> Adapter -> JpaRepository.metodo(...)   // devuelve entidades; aquí se cierra la sesión
                   -> Mapper.toDomain(entity)     // lee entity.getXxx().getYyy()...
```

Con `spring.jpa.open-in-view: false` en producción (`bootstrap.yml`), si el mapper toca una asociación no inicializada (LAZY/proxy) se produce `LazyInitializationException` / "Session/EntityManager is closed". El `@EntityGraph` actual mantiene las asociaciones cargadas y **enmascara el acoplamiento**. Además:

- En tests `src/test/resources/application.yml` tiene `spring.jpa.open-in-view: true`, por lo que los tests tampoco detectan el problema. `application-it.yml` sí lo tiene en `false`.
- `@EntityGraph` con join de muchas asociaciones `@OneToOne` multiplica columnas/joins, impide controlar qué se lee y hace que cualquier consumidor nuevo herede el grafo completo.

### 2.2 Regla de oro para todo el reemplazo

> **Ningún mapper de adaptador puede acceder a una asociación de una entidad JPA después de que regresó el método del repositorio.**

Cada método migrado debe cumplir una de estas formas:

1. **Preferida — proyección plana desde la consulta:** la query devuelve sólo columnas escalares (interface projection o `Tuple`) y el read model/dominio se arma con esos escalares. No hay entidades ni proxies que hidratar.
2. **Dominio anidado desde joins escalares:** si el consumidor necesita un objeto anidado (p. ej. `ChequeraCuota.chequeraSerie.persona`), se hace `LEFT JOIN` en la consulta y se leen las columnas necesarias por alias, construyendo los modelos de dominio a mano. Nunca se navega `entity.getAsociacion()`.
3. **Excepción justificada — fetch explícito + mapeo en la misma transacción:** para caminos de escritura que realmente necesitan la entidad, usar un método `@Transactional(readOnly = true)` que haga el fetch/join dentro de la sesión y mapee antes de salir. No se usa `join fetch` con `Pageable` (Hibernate pagina en memoria). Esta opción requiere justificación en el PR.

## 3. Inventario exacto de `@EntityGraph`

| # | Repositorio / método | Grafo actual | Consumidores principales |
|---|---|---|---|
| 1 | `JpaChequeraCuotaRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId` | 16 paths (`producto`, `facultad`, `tipoChequera{geografica,claseChequera}`, `chequeraSerie{facultad,tipoChequera{geografica,claseChequera},persona,domicilio,lectivo,arancelTipo,geografica}`) | `JpaChequeraCuotaRepositoryAdapter.findAllByChequeraAlternativa` → `ChequeraCuotaMapper`; `FindAllByChequeraAlternativaUseCaseImpl`, `GetCuotaActualUseCaseImpl`, `GeneracionBorradoresService`, `CompletarChequerasIncompletasService`, `BorradorEmisionService` (2 llamadas), `CuotaReferenciaService`, `EmisionChequeraService`, `ChequeraGatewayAdapter`, `ChequeraImpresionTrackingGatewayAdapter`, `ChequeraCuotaController` |
| 2 | `JpaChequeraCuotaDeudaRepository.findAllByFacultadIdAndChequeraSerieLectivoIdAndMesAndAnhoAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan` | 6 paths (`chequeraSerie{facultad,persona,tipoChequera,lectivo,geografica}`) | `JpaChequeraCuotaDeudaRepositoryAdapter` → `ChequeraCuotaDeudaMapper`; `ChequeraCuotaDeudaService.findMorosidadMensual` |
| 3 | `JpaChequeraCuotaDeudaRepository.findAllByFacultadIdAndChequeraSerieLectivoIdAndBajaAndPagadoAndVencimiento1LessThanEqualAndImporte1GreaterThan` | idem | `ChequeraCuotaDeudaService.findMorosidadGlobal` |
| 4 | `JpaChequeraCuotaDeudaRepository.findAllByChequeraSerieGeograficaIdAndMesAndAnhoAndBajaAndPagadoAndImporte1GreaterThan` | idem | `ChequeraCuotaDeudaService.findDeudoresPeriodo` |
| 5 | `JpaChequeraPagoRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraCuotaChequeraSerieLectivoId` | 9 paths (`chequeraCuota{facultad,tipoChequera,chequeraSerie{persona,domicilio,lectivo,geografica}}`, `tipoPago`) | `ChequeraPagoService.findAllByFacultadIdAndTipoChequeraIdAndLectivoId` (endpoint `GET /chequeraPago/pagos/...`), `findPlanilla` |
| 6 | `JpaChequeraPagoRepository.findAllByFacultadIdAndTipoChequeraIdAndChequeraCuotaChequeraSerieLectivoIdAndChequeraCuotaChequeraSerieGeograficaId` | idem | `findPlanilla` con geográfica |
| 7 | `JpaChequeraSerieRepository.findAllByLectivoIdAndFacultadIdIn` | 3 paths (`facultad`, `persona`, `tipoChequera`) | `ChequerasPorUsuarioService` |
| 8 | `JpaChequeraSerieRepository.findAllByLectivoIdAndFacultadIdInAndPersonaIdAndDocumentoId` | idem | `ChequerasPorUsuarioService` |
| 9 | `JpaChequeraSerieRepository.findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdIn` | idem | `ChequerasPorUsuarioAsignadasService` |
| 10 | `JpaChequeraSerieRepository.findAllByLectivoIdAndFacultadIdInAndGeograficaIdInAndTipoChequeraIdInAndPersonaIdAndDocumentoId` | idem | `ChequerasPorUsuarioAsignadasService` |

Nota: `JpaChequeraCuotaRepository` tiene además el import duplicado de `EntityGraph` (líneas 15 y 18): se elimina junto con la anotación.

### 3.1 Perímetro contaminado más allá de las 10 anotaciones

Los mismos mappers leen asociaciones de entidades en métodos **sin** `@EntityGraph`. Al retirar el grafo, hay que auditar y migrar también estos caminos para que el resultado sea consistente y no quede deuda lista para explotar cuando una entidad pase a LAZY:

- `JpaChequeraCuotaRepositoryAdapter.findAllByChequeraAlternativaConImporte` (usa `ChequeraCuotaMapper`).
- `JpaChequeraCuotaDeudaRepository` métodos paginados `findAllByVencimiento1Between*` (usan `ChequeraCuotaDeudaMapper`).
- `JpaChequeraPagoRepository` métodos que devuelven entidades mapeadas con `ChequeraPagoMapper` (`findByChequeraPagoId`, `findByIdMercadoPago`, `findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId`, etc.) siempre que el mapper acceda a `getChequeraCuota()/getProducto()/getTipoPago()`.

## 4. Estrategia de reemplazo por repositorio

### 4.1 `chequera/chequeraSerie` — 4 métodos paginados (bajo riesgo)

Consumidores: `ChequerasPorUsuarioService` y `ChequerasPorUsuarioAsignadasService`, que sólo necesitan:
- escalares de `ChequeraSerie`,
- `facultad.nombre`, `tipoChequera.nombre`, `persona.nombre`, `persona.apellido` (ver `ChequeraSerieMapper.toEstadoUsuarioDomain`).

Plan:
- Crear una **interface projection** en `infrastructure/persistence/repository` (p. ej. `ChequeraSerieEstadoUsuarioProjection`) con getters escalares y `getFacultadNombre`, `getTipoChequeraNombre`, `getPersonaNombre`, `getPersonaApellido`.
- `JpaChequeraSerieRepository` devuelve `Page<ChequeraSerieEstadoUsuarioProjection>` mediante derived queries (sin `@EntityGraph`), con `LEFT JOIN` implícito por las propiedades anidadas o, si el SQL generado no es el esperado, mover estas 4 consultas a `JpaChequeraSerieRepositoryCustomImpl` con Criteria (`multiselect` + query de conteo y `Pageable`).
- `JpaChequeraSerieRepositoryAdapter` mapea proyección → `ChequeraSerie` reconstruyendo los modelos anidados con los nombres leídos. Mantener `Page` y el orden `Sort.by(DESC, "chequeraId")` que envía el servicio.
- Es importante no usar `join fetch` con `Pageable`; si se usa Criteria, hacer una query de datos y una de count, ambas con `multiselect`.

### 4.2 `chequera/chequeraCuota` — deuda/morosidad (3 métodos + paginados)

Consumidores: `ChequeraCuotaDeudaService`, `ChequeraCuotaDeudaQueryUseCaseImpl`, y `DeudoresPeriodoUseCaseImpl`/`MorosidadUseCaseImpl` de `consultas`.

Plan:
- Crear `JpaChequeraCuotaDeudaRepositoryCustom` + `...CustomImpl` (patrón `JpaChequeraCuotaRepositoryCustomImpl`) con consultas Criteria `multiselect(Tuple)` para los filtros actuales.
- Joins escalares desde `ChequeraCuotaEntity` por nombre de atributo: `chequeraSerie` → `facultad`, `tipoChequera`, `geografica`, `lectivo`, `persona`, y por parte de cuota `producto`. Seleccionar exactamente los campos que consume `ChequeraCuotaDeudaMapper` (incluidos `cuit`, `sexo`, nombres, etc.).
- Usar `LEFT JOIN` para las asociaciones opcionales (`@OneToOne(optional = true)`) y conservar los mismos `null`/valores por defecto que hoy produce el mapper. Verificar que los filtros sobre `chequeraSerie.lectivoId`/`geograficaId` mantengan el mismo conjunto de filas (el mapper actual sólo arma `chequeraSerie` si existe).
- Mapear `Tuple` directamente a `ChequeraCuotaDeuda` (dominio) en el adaptador; eliminar `ChequeraCuotaDeudaMapper` basado en entidad o dejarlo sin acceso a asociaciones.
- Migrar también los métodos paginados `findAllByVencimiento1Between*` al mismo patrón de proyección para no dejar el mapper entidad-dependiente. Respetar `page`/`size` (`Pageable`) sin fetch joins.

### 4.3 `chequera/chequeraPago` — 2 métodos

(a) `findPlanilla(facultadId, tipoChequeraId, lectivoId, geograficaId)`
- Ya devuelve un read model plano `ChequeraPagoPlanilla`; hoy se arma leyendo `pago.getChequeraCuota().getChequeraSerie()...`.
- Crear consulta Criteria `multiselect(Tuple)` que una `ChequeraPagoEntity` con `chequeraCuota` → `chequeraSerie` → `facultad/tipoChequera/geografica/lectivo/persona/domicilio` y `tipoPago`. Seleccionar sólo los 20 campos de la planilla (incluidos `emailInstitucional`/`emailPersonal`).
- Mapear `Tuple` → `ChequeraPagoPlanilla` directo, con los mismos `""`/`null` de hoy cuando una asociación falta. Unificar el branch con/sin `geograficaId` en el custom repository.

(b) `findAllByFacultadAndTipoChequeraAndLectivo(facultadId, tipoChequeraId, lectivoId)`
- Endpoint `GET /chequeraPago/pagos/facultad/...` devuelve `List<ChequeraPagoResponse>` que incluye `tipoPago`, `producto` y `chequeraCuota` (con su `chequeraSerie` anidada).
- Definir una proyección escalar equivalente (o reutilizar una consulta Criteria con los joins necesarios) y construir `ChequeraPago` + `ChequeraCuota` + modelos anidados desde columnas. No devolver entidades para mapear después.
- Verificar contrato JSON del endpoint contra una respuesta real antes/después (claves anidadas, nulos, defaults).

Además, auditar los demás métodos que usan `ChequeraPagoMapper.toDomain` (pendientes de factura, por chequera, por cuota, por id, etc.) y migrarlos a proyección o mapear dentro de transacción si el caso lo exige.

### 4.4 `chequera/chequeraCuota` — `findAllByChequeraAlternativa` (16 paths, riesgo alto)

Es el grafo más grande y con más consumidores (emisión, impresión, reemplazo, gateways legacy, controllers). Estrategia:

1. **Inventariar consumidor por consumidor** qué campos del `ChequeraCuota` y de sus anidados realmente usa:
   - Emisión/borradores/reemplazo: probablemente escalares de cuota + serie (`beca`, `chequeraId`, `persona`, etc.).
   - Impresión/PDF y `ChequeraGatewayAdapter`/`ChequeraImpresionTrackingGatewayAdapter`: pueden necesitar el JSON anidado completo.
   - `ChequeraCuotaController`: contrato de respuesta actual.
2. Definir en `domain/model` uno o dos read models planos (p. ej. `ChequeraCuotaDetalle` completo y/o `ChequeraCuotaResumen` para flujos internos), o reutilizar `ChequeraCuota` construyéndolo desde escalares si se decide conservar la firma del puerto.
3. Implementar Criteria `multiselect(Tuple)` en `JpaChequeraCuotaRepositoryCustomImpl` con joins escalares por nombre:
   - `producto`, `facultad`, `tipoChequera` (+ `geografica`, `claseChequera` si el contrato las expone),
   - `chequeraSerie` (+ `facultad`, `tipoChequera` y sus anidados, `persona`, `domicilio`, `lectivo`, `arancelTipo`, `geografica`).
   - Sólo las columnas usadas; `LEFT JOIN` para todo lo opcional; conservar orden `Sort.by("vencimiento1").ascending().and(productoId).and(cuotaId)`.
4. Mantener la firma pública del puerto `ChequeraCuotaRepository.findAllByChequeraAlternativa(...)` devolviendo `ChequeraCuota` si se quiere no tocar a los consumidores, pero armando el dominio desde el `Tuple` sin entidades. Si se introduce un read model nuevo, adaptar consumidores y mappers de a uno con tests.
5. Migrar también `findAllByChequeraAlternativaConImporte` al mismo patrón.
6. Casos especiales a preservar:
   - `FindAllByChequeraAlternativaUseCaseImpl` completa `chequeraId` en memoria;
   - `GetCuotaActualUseCaseImpl` puede persistir una cuota si `chequeraId == null` (camino de escritura: allí sí mapear a entidad dentro de transacción).

## 5. Fases de ejecución (incremental, cada una compilable y verde)

### Fase 0 — Red de seguridad y guardas
- Ejecutar `mvn test` con `open-in-view=false` (o agregar un perfil/test que lo fuerce) para descubrir accesos a asociaciones fuera de sesión antes de tocar código. Evaluar cambiar `src/test/resources/application.yml` a `open-in-view: false` una vez identificados los failures; si hay demasiados fuera de alcance, crear un test dedicado con `@DataJpaTest`/propiedad override por slice.
- Agregar guarda de arquitectura (patrón de `CrossSliceArchitectureGuardTest` / baseline de `@Query`): detectar `@EntityGraph` en `src/main/java`, inicialmente con allowlist shrink-only de los 4 archivos y finalmente en cero.
- Agregar tests de caracterización/paridad para los endpoints afectados (fixtures H2 + comparación JSON) antes de refactorizar.

### Fase 1 — `chequeraSerie` paginados (métodos 7–10)
- Implementar proyección y cambiar repositorio/adaptador.
- Tests: `JpaChequeraSerieUsuarioQueryTest`, `ChequerasPorUsuarioServiceTest`, `ChequerasPorUsuarioAsignadasServiceTest` + nuevo test con `open-in-view=false` que valide que el mapeo no depende de sesión.
- Verificar orden, count y contenido de `Page`.

### Fase 2 — `chequeraCuota` deuda/morosidad (métodos 2–4 + paginados)
- Criteria custom repo + mapper `Tuple` → `ChequeraCuotaDeuda`.
- Tests: `ChequeraCuotaDeudaQueryUseCaseImplTest`, `DeudoresPeriodoUseCaseImplTest`, `MorosidadUseCaseImplTest`, nuevos tests de paridad de filtros/rangos y nulos de asociaciones.
- Verificar `reduced` en servicio (sigue limpiando `chequeraSerie`/`producto` en dominio) y endpoints de morosidad/deudores.

### Fase 3 — `chequeraPago` (métodos 5–6 + mappers asociados)
- Custom Criteria para planilla y para pagos por facultad/tipo/lectivo; mapeo a `ChequeraPagoPlanilla`/`ChequeraPago`.
- Tests: `JpaChequeraPagoRepositoryAdapterPlanillaTest`, tests de controller de `ChequeraPago`, paridad del JSON de `findAllByFacultadIdAndTipoChequeraIdAndLectivoId` con/sin geográfica.

### Fase 4 — `chequeraCuota` detalle (método 1 + `ConImporte`)
- Implementar proyección(es) e inventario por consumidor; migrar emisión/impresión/gateways/controller.
- Tests de paridad de JSON/serialización en gateways legacy y controller; tests de emisión/reemplazo ya existentes (`GeneracionBorradoresServiceTest`, `CompletarChequerasIncompletasServiceTest`, `CuotaReferenciaServiceTest`) y nuevos tests de query con H2.
- Medir query count antes/después (Hibernate statistics o logs SQL) para confirmar eliminación de N+1 sin degradación.

### Fase 5 — Cierre
- `grep -rn "EntityGraph" src/main/java` = 0; retirar allowlist de la guarda.
- Revisar que no queden mappers leyendo asociaciones fuera de transacción (revisión manual + `open-in-view=false`).
- Actualizar documentación:
  - `docs/hexagonal-chequeraCuota.mmd`, `docs/hexagonal-chequeraPago.mmd`, `docs/hexagonal-chequeraSerie.mmd`, `docs/hexagonal-consultas.mmd` (notas que mencionan `@EntityGraph`),
  - `docs/README.md`, `README.md` (novedades), `CHANGELOG.md` (con bloque `> Based on git diff ...`), y diagramas Mermaid si cambia la estructura.
- Correcciones adicionales de forma: eliminar import duplicado de `EntityGraph`; no dejar `@Query`, SQL manual ni `@RequestParam` nuevos.

## 6. Verificación obligatoria

Por cada fase y al final:

1. `mvn -q -DskipTests compile`
2. Tests focalizados de la fase: `mvn -Dtest=<Suites> test`
3. `mvn clean test` completo (H2) y `CrossSliceArchitectureGuardTest` / `ControllerRouteAliasTest` en verde.
4. Chequeo con `spring.jpa.open-in-view=false` (al menos las suites de los slices tocados): debe pasar sin `LazyInitializationException`.
5. Verificación con datos reales (perfil `it` con MySQL read-only o contenedor local): comparar respuestas de los endpoints afectados antes/después (JSON byte a byte en lo posible, incluyendo `null`s y orden de claves), y contar filas/paginación equivalentes.
6. `grep` de control: sin `@EntityGraph`, sin `@Query` nuevo, sin SQL manual nuevo, sin `@RequestParam` nuevo.

## 7. Riesgos y mitigaciones

| Riesgo | Mitigación |
|---|---|
| `LazyInitializationException` al sacar el grafo | Proyecciones escalares; mapeo dentro de la query o dentro de transacción; correr tests con `open-in-view=false` |
| Cambio de filas/nulos por `LEFT JOIN` vs asociación opcional | Replicar `optional=true` con `LEFT JOIN`; tests con asociaciones inexistentes |
| Paginación incorrecta con joins | Proyección escalar/derived query o Criteria con query de count; nunca `join fetch` + `Pageable` |
| Duplicación de filas por joins | Relaciones `@OneToOne`; validar counts y `distinct` sólo si corresponde |
| Rotura de contrato JSON legacy | DTOs/read models equivalentes + tests de paridad con fixtures y datos reales |
| Nuevo cruce entre slices | Joins por nombre de atributo y proyecciones en el slice; no importar entidades de otros slices |
| N+1 oculto | Eliminar el grafo y medir query count; documentar el antes/después |

## 8. Pendientes que requieren decisión antes de la Fase 4

- Definir si `findAllByChequeraAlternativa` mantiene el retorno `List<ChequeraCuota>` (construido desde proyección) o si se introducen read models nuevos (`ChequeraCuotaDetalle`/`ChequeraCuotaResumen`) y se actualizan los consumidores. Recomendación: mantener la firma pública al principio para reducir el alcance y el riesgo de contrato; optimizar read models específicos sólo donde el inventario muestre que no se usan los anidados.
- Definir si se cambia globalmente `application.yml` de tests a `open-in-view: false` en Fase 0 o se pospone a medida que se migran los slices (impacto en tests fuera del alcance).
- Confirmar alcance de los métodos sin `@EntityGraph` del perímetro contaminado (§3.1): recomendación incluirlos en las mismas fases para no dejar la deuda viva.

## 9. Implementación realizada (2026-12-22)

- **`chequeraSerie`:** las 4 consultas paginadas se resuelven con Criteria en `JpaChequeraSerieRepositoryCustomImpl` devolviendo el read model plano `ChequeraSerieEstadoUsuario`; el adaptador mapea a dominio con `ChequeraSerieMapper.toDomainFromEstadoUsuario`.
- **`chequeraCuota` deuda/morosidad:** los 7 métodos de deuda se movieron a `JpaChequeraCuotaDeudaRepositoryCustomImpl` con Criteria `multiselect(Tuple)` que construyen `ChequeraCuotaDeuda` directamente; se eliminó `ChequeraCuotaDeudaMapper` y el adaptador ya no toca entidades.
- **`chequeraPago`:**
  - `findPlanilla` se resuelve con Criteria y proyección plana `ChequeraPagoPlanilla` en `JpaChequeraPagoRepositoryCustomImpl`.
  - la consulta por facultad/tipo/lectivo usa fetch explícito en Criteria (`findWithGraph...`) y el adaptador mapea dentro de una transacción (`@Transactional`/`@Transactional(readOnly = true)` según corresponda).
- **`chequeraCuota` detalle:** los dos métodos con grafo (`findAllBy...AlternativaId` y `...ConImporte`) usan fetch explícito en Criteria en `JpaChequeraCuotaRepositoryCustomImpl`; los métodos de lectura del adaptador mapean dentro de transacción para no depender de la sesión cerrada. Se eliminó el import duplicado de `EntityGraph`.
- **Guardas y tests:** `CrossSliceArchitectureGuardTest.noSeUsanAnotacionesEntityGraph` falla si reaparece `@EntityGraph`; se agregaron tests `@DataJpaTest` para las nuevas consultas (`JpaChequeraPagoRepositoryQueryTest`, `JpaChequeraCuotaDeudaRepositoryQueryTest`, `JpaChequeraCuotaRepositoryQueryTest`). `mvn clean test`: **2768 tests**, 0 failures/errors/skipped; las suites de `chequeraCuota`, `chequeraPago` y `chequeraSerie` también pasan con `spring.jpa.open-in-view=false`.
