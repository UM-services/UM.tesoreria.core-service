package um.tesoreria.core.hexagonal.chequera.arancelTipo.application.service;

import java.util.List;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import um.tesoreria.core.hexagonal.chequera.arancelTipo.application.exception.ArancelTipoException;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.model.ArancelTipo;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.CreateArancelTipoUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.DeleteArancelTipoUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetAllArancelTiposUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetAllHabilitadosUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetArancelTipoByIdCompletoUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetArancelTipoByIdUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.GetLastArancelTipoUseCase;
import um.tesoreria.core.hexagonal.chequera.arancelTipo.domain.ports.in.UpdateArancelTipoUseCase;

@Service
@RequiredArgsConstructor
public class ArancelTipoService {

    private final GetAllArancelTiposUseCase getAllArancelTiposUseCase;
    private final GetAllHabilitadosUseCase getAllHabilitadosUseCase;
    private final GetArancelTipoByIdUseCase getArancelTipoByIdUseCase;
    private final GetArancelTipoByIdCompletoUseCase getArancelTipoByIdCompletoUseCase;
    private final GetLastArancelTipoUseCase getLastArancelTipoUseCase;
    private final CreateArancelTipoUseCase createArancelTipoUseCase;
    private final UpdateArancelTipoUseCase updateArancelTipoUseCase;
    private final DeleteArancelTipoUseCase deleteArancelTipoUseCase;

    public List<ArancelTipo> findAll() {
        return getAllArancelTiposUseCase.getAllArancelTipos();
    }

    public List<ArancelTipo> findAllHabilitados() {
        return getAllHabilitadosUseCase.getAllHabilitados();
    }

    public ArancelTipo findByArancelTipoId(Integer arancelTipoId) {
        return getArancelTipoByIdUseCase.getArancelTipoById(arancelTipoId)
                .orElseThrow(() -> new ArancelTipoException(arancelTipoId));
    }

    public ArancelTipo findByArancelTipoIdCompleto(Integer arancelTipoIdCompleto) {
        return getArancelTipoByIdCompletoUseCase.getArancelTipoByIdCompleto(arancelTipoIdCompleto)
                .orElseThrow(() -> new ArancelTipoException(arancelTipoIdCompleto));
    }

    public ArancelTipo findLast() {
        return getLastArancelTipoUseCase.getLastArancelTipo()
                .orElseGet(() -> ArancelTipo.builder()
                        .descripcion("")
                        .medioArancel((byte) 0)
                        .habilitado((byte) 0)
                        .build());
    }

    public void deleteByArancelTipoId(Integer arancelTipoId) {
        deleteArancelTipoUseCase.deleteArancelTipo(arancelTipoId);
    }

    public ArancelTipo add(ArancelTipo arancelTipo) {
        return createArancelTipoUseCase.createArancelTipo(arancelTipo);
    }

    public ArancelTipo update(ArancelTipo newArancelTipo, Integer arancelTipoId) {
        return updateArancelTipoUseCase.updateArancelTipo(arancelTipoId, newArancelTipo)
                .orElseThrow(() -> new ArancelTipoException(arancelTipoId));
    }
}
