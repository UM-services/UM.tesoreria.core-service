package um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.infrastructure.client;

import java.util.List;

import org.springframework.stereotype.Component;

import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import um.tesoreria.core.client.haberes.core.CargoTipoClient;
import um.tesoreria.core.client.haberes.core.CursoClient;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.application.exception.CatalogoNoDisponibleException;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CargoTipo;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.model.CursoHaberes;
import um.tesoreria.core.hexagonal.contratos.cursoCargoContratado.domain.ports.out.CatalogoHaberesPort;

/**
 * Adaptador del catálogo de cursos y tipos de cargo.
 *
 * <p>Haberes-core tiene su propia autenticación y puede responder 401/403; esos errores se
 * traducen a {@link CatalogoNoDisponibleException} para que el controller devuelva 503 y el
 * navegador de Tesorería no los confunda con una sesión vencida.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class FeignCatalogoHaberesAdapter implements CatalogoHaberesPort {

    private static final String MENSAJE = "No se pudieron cargar los catálogos de cursos. Reintentá en unos minutos.";

    private final CargoTipoClient cargoTipoClient;
    private final CursoClient cursoClient;

    @Override
    public List<CargoTipo> cargos() {
        try {
            return cargoTipoClient.findAll();
        } catch (FeignException e) {
            throw noDisponible("tipos de cargo", e);
        }
    }

    @Override
    public CargoTipo findByCargoTipoId(Integer cargoTipoId) {
        return cargoTipoClient.findByCargoTipoId(cargoTipoId);
    }

    @Override
    public CursoHaberes findByCursoId(Long cursoId) {
        return cursoClient.findByCursoId(cursoId);
    }

    @Override
    public List<CursoHaberes> cursos(Integer facultadId, Integer geograficaId) {
        try {
            return cursoClient.findAllByFacultadIdAndGeograficaId(facultadId, geograficaId);
        } catch (FeignException e) {
            throw noDisponible("cursos", e);
        }
    }

    @Override
    public List<CursoHaberes> buscarCursos(Integer facultadId, Integer geograficaId, List<String> condiciones) {
        try {
            return cursoClient.findAllByGeograficaAndConditions(condiciones, facultadId, geograficaId);
        } catch (FeignException e) {
            throw noDisponible("cursos", e);
        }
    }

    private CatalogoNoDisponibleException noDisponible(String catalogo, FeignException causa) {
        log.warn("No se pudo leer el catálogo de {} desde haberes-core: {}", catalogo, causa.getMessage());
        return new CatalogoNoDisponibleException(MENSAJE, causa);
    }

}
