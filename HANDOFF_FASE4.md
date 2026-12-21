# Cierre Fase 4 — refactor hexagonal (2026-12-20)

Repo: `/lungoh8Oopeiwahl/workspaces/java/um/um.tesoreria.core-service`  
Rama actual: `develop` (sin ramas nuevas ni commits; cambios en working tree).

## Estado

Fase 4 **completada**.

- Eliminados los 10 archivos `legacy/` de los 6 slices de alto fan-in:
  `contable/ejercicio`, `contable/bancaria`, `contable/bancoMovimiento`,
  `pagos/valorMovimiento`, `pagos/proveedorPago`, `pagos/proveedorValor`.
  `find src/main/java/um/tesoreria/core/hexagonal -type d -name legacy` no devuelve nada.
- Retirados services/repositorios raíz duplicados: `EjercicioService`/`Repository`,
  `BancariaService`, `BancoMovimientoService`, `ValorService`/`Repository`,
  `ValorMovimientoService`, `ProveedorPagoService`/`Repository`,
  `ProveedorValorService`/`Repository`.
- Consumidores legacy/fachadas migrados a slices/puertos públicos: contabilidad, compras,
  balance, sheet, inflación, sumas y saldos, mayor, notificación, orden de pago,
  `PagosValoresController`, sincronización de `ProveedorPago`.
- Dominio y puertos ampliados en los 6 slices (nuevos use cases, repositorios/adapter,
  `ValorMovimiento` con fecha/orden de anulación, `ProveedorValorOrdenPort`,
  `ProveedorValorIdsPort`, `FindAllBancariasUseCase`, etc.).
- `compras/proveedorMovimiento`: read models `PagoAplicado`/`ValorAplicado`; se eliminó la
  relación JPA legacy `ordenPagos` y el adapter la completa por puerto público; detalle e
  impresión migrados a puertos públicos.
- Preservado el JSON legacy de `Ejercicio`, `Bancaria`, `Valor`, `ValorMovimiento`,
  `ProveedorValor` y `ProveedorMovimiento` (incluidos anidamientos, auditoría y campos de
  anulación) mediante `LegacyJsonMapper` + controllers y campos de auditoría en dominio.
- Sin cambios de rutas, permisos, DDL, configuración ni dependencias; sin `@Query`, SQL
  escrito a mano ni `@RequestParam` nuevos.

## Verificación

- `mvn clean test`: **2526 tests, 0 failures, 0 errors, 0 skipped**.
- `CrossSliceArchitectureGuardTest` y `ControllerRouteAliasTest`: verdes.
- Allowlist: `cross-slice-baseline.txt` 411 → **409** líneas (2 entradas obsoletas
  retiradas: `OrdenPagoImpresion` y `ProveedorMovimientoDetalle`);
  `controller-entity-baseline.txt` 12; `query-annotation-baseline.txt` 7.
- 23 tests nuevos de Fase 4 en 8 suites; se retiró 1 test de coexistencia con la entidad
  legacy de `Bancaria` y se recrean en H2 las FK que MySQL declara fuera de la app.
- Documentación actualizada: `docs/plan-refactor-hexagonal-slices.md`, `CHANGELOG.md`,
  `README.md`, `docs/README.md`, `docs/hexagonal-bancaria.mmd`,
  `docs/hexagonal-ejercicio.mmd`.
- Contenedor `um-tesoreria-core-service-1` reconstruido con
  `/lungoh8Oopeiwahl/dropbox/infraestructura/um/docker-compose.yml`
  (`LOCAL_RESOURCE=/lungoh8Oopeiwahl`), healthy y `/actuator/health` 200.
- Verificación manual de contratos JSON en `:8092` (`/valor/`, `/valorMovimiento/1`,
  `/proveedorValor/1`, `/ejercicio/last`, `/bancaria/`).

## Archivos ajenos preexistentes (no tocar)

- `src/main/resources/permisos.yaml` (modificado)
- `docs/sql/V458__guarani_morosidad_permisos.sql` (untracked)

No se hicieron commits, pushes ni ramas nuevas.
