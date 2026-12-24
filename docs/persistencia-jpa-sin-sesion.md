# Persistencia JPA sin sesión abierta

Guía normativa para evitar `LazyInitializationException` al mapear entidades JPA fuera de la transacción del repositorio. Aplica a todo `tesoreria-core` (slices hexagonales y código legacy).

Referencias:

- [`plan-eliminar-entitygraph.md`](plan-eliminar-entitygraph.md): plan e inventario histórico de la eliminación de `@EntityGraph`.
- `AGENTS.md` §5, §8 y §10: reglas obligatorias para agentes/desarrolladores.
- `CrossSliceArchitectureGuardTest.noSeUsanAnotacionesEntityGraph`: guarda automática que falla el build si se agrega `@EntityGraph`.

## Estado actual

- Producción usa `spring.jpa.open-in-view: false` (`src/main/resources/bootstrap.yml`). **Esta configuración es correcta y no debe cambiarse.**
- En `src/main/java` no quedan anotaciones `@EntityGraph`; la guarda de arquitectura impide reintroducirlas.
- Las consultas de persistencia usan proyecciones escalares/read models (`CriteriaBuilder` + `multiselect(Tuple)` o interface projection) y, cuando un camino de escritura necesita la entidad, el mapeo se hace dentro de la transacción.
- Los tests por defecto (`src/test/resources/application.yml`) todavía tienen `spring.jpa.open-in-view: true`, por lo que pueden **ocultar** accesos a asociaciones fuera de sesión. Para validar un cambio de persistencia, ejecutar al menos las suites afectadas con `open-in-view=false`.

## Por qué ocurre el error

El patrón que produjo el incidente de producción fue:

```
UseCase -> Adapter -> JpaRepository.metodo(...)   // la transacción del repositorio termina y cierra la sesión
                   -> Mapper.toDomain(entity)     // lee entity.getAsociacion().getCampo()
```

Con `open-in-view: false`, cuando el mapper toca una asociación no inicializada (proxy `LAZY`) Hibernate lanza:

```
org.hibernate.LazyInitializationException: Could not initialize proxy
[...Entity#id] - no session
```

El agravante fue el uso de `@EntityGraph`:

- En JPA, `@EntityGraph` define un **fetch graph**: las asociaciones que **no** están listadas en `attributePaths` se tratan como `LAZY`, aunque en la entidad estén declaradas `@OneToOne(optional = true)` (EAGER por defecto) o `@ManyToOne`.
- Por eso un `@EntityGraph(attributePaths = {"producto"})` aparentemente inocente convirtió a `facultad`, `tipoChequera` y `chequeraSerie` en proxies no inicializados; el mapper falló al leer `FacultadEntity.getNombre()` después de cerrada la sesión.
- Los tests con `open-in-view: true` no reprodujeron el fallo en desarrollo.

## Regla de oro

> **Ningún mapper de adaptador puede acceder a una asociación de una entidad JPA después de que retornó el método del repositorio.**

Si el mapper necesita navegar asociaciones (`entity.getAsociacion().getCampo()`), el método del repositorio **no** debe devolver una entidad para mapear después. Debe devolver una proyección/read model o mapear dentro de la misma transacción.

## Patrones permitidos

En orden de preferencia:

1. **Proyección escalar / read model (preferida)**
   - Consulta `CriteriaBuilder` con `multiselect(Tuple)` en un `*RepositoryCustomImpl`, o interface projection derivada.
   - Devuelve sólo las columnas necesarias y arma el read model/dominio con esos escalares.
   - Usar joins por nombre de atributo (`root.join("producto", JoinType.LEFT)`) y `LEFT JOIN` para asociaciones opcionales.
   - Ejemplo implementado: `ChequeraCuotaDeudaPersona` + `FindCuotasDeudaPersonaUseCase` + `JpaChequeraCuotaRepositoryCustomImpl.findCuotasDeudaPersonaByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(...)`; `GetDeudaPersonaUseCaseImpl.deudaByPersonaExtended` lo consume.

2. **Dominio anidado a partir de joins escalares**
   - Si el contrato necesita objetos anidados (por ejemplo `ChequeraCuota` con `facultad`, `tipoChequera` o `chequeraSerie`), hacer los `LEFT JOIN` necesarios y leer las columnas por alias para construir los modelos de dominio a mano.
   - Nunca navegar `entity.getAsociacion()` fuera de la transacción.

3. **Fetch explícito + mapeo dentro de la transacción (excepción justificada)**
   - Para caminos de escritura o casos que realmente requieren la entidad completa: anotar el método del adapter/servicio con `@Transactional(readOnly = true)` (o el correspondiente a la escritura) y hacer el fetch/mapeo antes de salir del método.
   - No usar `join fetch` con `Pageable`: Hibernate pagina en memoria. En consultas paginadas usar proyección o Criteria con query de datos + query de count.
   - Debe justificarse en el PR por qué no se usa una proyección.

## Patrones prohibidos

- Agregar `@EntityGraph` a métodos de repositorio que devuelven entidades para mapearlas después fuera de la transacción.
- Agregar una asociación a `attributePaths` “para que no falle”: el mapa de asociaciones que necesita el mapper puede cambiar y el bug vuelve.
- Agregar asociaciones EAGER a entidades para compensar un mapper; empeora el rendimiento y sigue acoplado a la sesión.
- Devolver `*Entity` desde un repositorio hacia un adapter que lo mapea fuera de transacción.
- Exponer entidades JPA en DTOs o controllers.
- Cambiar `spring.jpa.open-in-view` a `true` en producción para “arreglar” el error.
- Agregar `@Query` (JPQL o nativo) o SQL manual nuevo; usar Criteria/derived queries/proyecciones.

## Checklist de PR para cambios de persistencia

- [ ] El método del repositorio devuelve read model/proyección o la entidad se mapea dentro de la misma transacción.
- [ ] Ningún mapper llama `entity.getAsociacion()` sobre una entidad devuelta por un repositorio.
- [ ] Si hay `@EntityGraph`: **no se agrega en código nuevo**; en código legacy existente debe incluir todas las asociaciones que toca el mapper y tener justificación.
- [ ] Se conservan filtros, orden, paginación, nulos y contrato JSON del endpoint/servicio.
- [ ] Se probó con `spring.jpa.open-in-view=false` al menos en las suites del slice afectado.
- [ ] No se agregaron `@Query`, SQL escrito a mano ni `@RequestParam` nuevos.
- [ ] No se agregaron imports de entidades/modelos de otro slice (ver `cross-slice-baseline.txt`, allowlist shrink-only).
- [ ] Si se modifica estructura de un slice, se actualizó su diagrama `docs/hexagonal-<slice>.mmd`.

## Detección y verificación

1. Buscar anotaciones prohibidas:
   ```bash
   grep -rn "@EntityGraph" src/main/java
   ```
   El resultado esperado es vacío; `CrossSliceArchitectureGuardTest.noSeUsanAnotacionesEntityGraph` lo valida en CI.

2. Buscar mappers que naveguen asociaciones de entidades:
   ```bash
   grep -rn "\.get[A-Z][A-Za-z0-9]*()\.get" src/main/java/um/tesoreria/core/hexagonal --include=*Mapper.java
   ```
   Revisar los resultados que provengan de métodos de repositorio que devuelven entidad.

3. Ejecutar tests con la misma semántica de sesión que producción:
   ```bash
   mvn -Dtest=<SuiteDelSlice> -Dspring.jpa.open-in-view=false test
   ```
   Para queries nuevas, agregar un test de integración (`@DataJpaTest` o `@SpringBootTest` con H2) que ejecute la consulta y valide la proyección/read model sin depender de asociaciones EAGER.

4. Para cambios que tocan endpoints existentes, comparar la respuesta JSON antes/después (incluidos `null`, campos opcionales y orden de claves).

## Caso de referencia

El incidente de producción en `deudaByPersonaExtended` (`GET /persona/deudaextended/{personaId}/{documentoId}` y UM Hub `.../persona/{numeroDocumento}/deuda?extended=true`) se originó en `JpaChequeraCuotaRepository` con `@EntityGraph(attributePaths = {"producto"})` y el mapeo posterior con `ChequeraCuotaMapper.toDomain(...)`, que leía `facultad`, `tipoChequera` y `chequeraSerie`.

La solución aplicada reemplazó ese camino por una proyección Criteria (`ChequeraCuotaDeudaPersona`) sin hidratar `ChequeraCuotaEntity`. El resto del inventario de `@EntityGraph` fue migrado en el marco de [`plan-eliminar-entitygraph.md`](plan-eliminar-entitygraph.md).
