package um.tesoreria.core.hexagonal.consultas.infrastructure.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetAllTipoChequeraUseCase;
import um.tesoreria.core.hexagonal.consultas.domain.ports.out.ConsolidadoCatalogoGateway;
import um.tesoreria.core.hexagonal.dependencias.facultad.domain.ports.in.GetAllFacultadesUseCase;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetAllGeograficasUseCase;
import um.tesoreria.core.hexagonal.lectivo.domain.ports.in.GetAllLectivosUseCase;

import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class ConsolidadoCatalogoGatewayAdapter implements ConsolidadoCatalogoGateway {

    private final GetAllFacultadesUseCase getAllFacultadesUseCase;
    private final GetAllLectivosUseCase getAllLectivosUseCase;
    private final GetAllTipoChequeraUseCase getAllTipoChequeraUseCase;
    private final GetAllGeograficasUseCase getAllGeograficasUseCase;

    @Override
    public Map<Integer, String> facultadesNombres() {
        return getAllFacultadesUseCase.getAll().stream()
                .collect(Collectors.toMap(facultad -> facultad.getFacultadId(),
                        facultad -> facultad.getNombre() == null ? "" : facultad.getNombre(),
                        (a, b) -> a));
    }

    @Override
    public Map<Integer, String> lectivosNombres() {
        return getAllLectivosUseCase.getAllLectivos().stream()
                .collect(Collectors.toMap(lectivo -> lectivo.getLectivoId(),
                        lectivo -> lectivo.getNombre() == null ? "" : lectivo.getNombre(),
                        (a, b) -> a));
    }

    @Override
    public Map<Integer, String> tiposChequeraNombres() {
        return getAllTipoChequeraUseCase.getAllTipoChequera().stream()
                .collect(Collectors.toMap(tipo -> tipo.getTipoChequeraId(),
                        tipo -> tipo.getNombre() == null ? "" : tipo.getNombre(),
                        (a, b) -> a));
    }

    @Override
    public Map<Integer, String> geograficasNombres() {
        return getAllGeograficasUseCase.getAllGeograficas().stream()
                .collect(Collectors.toMap(sede -> sede.getGeograficaId(),
                        sede -> sede.getNombre() == null ? "" : sede.getNombre(),
                        (a, b) -> a));
    }

}
