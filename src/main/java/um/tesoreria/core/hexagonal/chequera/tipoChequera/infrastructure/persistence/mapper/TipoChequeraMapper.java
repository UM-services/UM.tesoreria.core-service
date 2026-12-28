package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.ports.in.GetAllClaseChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraClase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraGeografica;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequeraSearch;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraEntity;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraSearchEntity;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetAllGeograficasUseCase;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class TipoChequeraMapper {

    private final GetAllGeograficasUseCase getAllGeograficasUseCase;
    private final GetAllClaseChequeraUseCase getAllClaseChequeraUseCase;

    public TipoChequera toDomainModel(TipoChequeraEntity entity) {
        if (entity == null) return null;
        return toDomainModel(entity, geograficas(), clases());
    }

    public List<TipoChequera> toDomainModels(List<TipoChequeraEntity> entities) {
        if (entities == null || entities.isEmpty()) {
            return List.of();
        }
        Map<Integer, TipoChequeraGeografica> geograficas = geograficas();
        Map<Integer, TipoChequeraClase> clases = clases();
        return entities.stream()
                .map(entity -> toDomainModel(entity, geograficas, clases))
                .toList();
    }

    private TipoChequera toDomainModel(TipoChequeraEntity entity,
                                       Map<Integer, TipoChequeraGeografica> geograficas,
                                       Map<Integer, TipoChequeraClase> clases) {
        if (entity == null) return null;
        TipoChequeraGeografica geografica = entity.getGeograficaId() == null ? null
                : geograficas.get(entity.getGeograficaId());
        TipoChequeraClase claseChequera = entity.getClaseChequeraId() == null ? null
                : clases.get(entity.getClaseChequeraId());
        TipoChequera domain = TipoChequera.builder()
                .tipoChequeraId(entity.getTipoChequeraId())
                .nombre(entity.getNombre())
                .prefijo(entity.getPrefijo())
                .geograficaId(entity.getGeograficaId())
                .claseChequeraId(entity.getClaseChequeraId())
                .imprimir(entity.getImprimir())
                .contado(entity.getContado())
                .multiple(entity.getMultiple())
                .emailCopia(entity.getEmailCopia())
                .geografica(geografica)
                .claseChequera(claseChequera)
                .build();
        domain.setAudit(entity.getCreated(), entity.getUpdated());
        return domain;
    }

    private Map<Integer, TipoChequeraGeografica> geograficas() {
        return getAllGeograficasUseCase.getAllGeograficas().stream()
                .map(g -> {
                    TipoChequeraGeografica local = TipoChequeraGeografica.builder()
                            .geograficaId(g.getGeograficaId())
                            .nombre(g.getNombre())
                            .sinChequera(g.getSinChequera())
                            .build();
                    local.setAudit(g.createdAudit(), g.updatedAudit());
                    return local;
                })
                .collect(Collectors.toMap(TipoChequeraGeografica::getGeograficaId, Function.identity(),
                        (a, b) -> a));
    }

    private Map<Integer, TipoChequeraClase> clases() {
        return getAllClaseChequeraUseCase.getAllClaseChequera().stream()
                .map(c -> {
                    TipoChequeraClase local = TipoChequeraClase.builder()
                            .claseChequeraId(c.getClaseChequeraId())
                            .nombre(c.getNombre())
                            .preuniversitario(c.getPreuniversitario())
                            .grado(c.getGrado())
                            .posgrado(c.getPosgrado())
                            .curso(c.getCurso())
                            .secundario(c.getSecundario())
                            .titulo(c.getTitulo())
                            .tramite(c.getTramite())
                            .build();
                    local.setAudit(c.createdAudit(), c.updatedAudit());
                    return local;
                })
                .collect(Collectors.toMap(TipoChequeraClase::getClaseChequeraId, Function.identity(),
                        (a, b) -> a));
    }

    public TipoChequeraEntity toEntity(TipoChequera domain) {
        if (domain == null) return null;
        TipoChequeraEntity.TipoChequeraEntityBuilder builder = TipoChequeraEntity.builder()
                .tipoChequeraId(domain.getTipoChequeraId())
                .emailCopia(domain.getEmailCopia());

        if (domain.getNombre() != null) builder.nombre(domain.getNombre());
        if (domain.getPrefijo() != null) builder.prefijo(domain.getPrefijo());
        if (domain.getGeograficaId() != null) builder.geograficaId(domain.getGeograficaId());
        if (domain.getClaseChequeraId() != null) builder.claseChequeraId(domain.getClaseChequeraId());
        if (domain.getImprimir() != null) builder.imprimir(domain.getImprimir());
        if (domain.getContado() != null) builder.contado(domain.getContado());
        if (domain.getMultiple() != null) builder.multiple(domain.getMultiple());

        return builder.build();
    }

    public TipoChequeraSearch toSearchDomain(TipoChequeraSearchEntity entity) {
        if (entity == null) return null;
        return TipoChequeraSearch.builder()
                .tipoChequeraId(entity.getTipoChequeraId())
                .nombre(entity.getNombre())
                .prefijo(entity.getPrefijo())
                .geograficaId(entity.getGeograficaId())
                .claseChequeraId(entity.getClaseChequeraId())
                .imprimir(entity.getImprimir())
                .contado(entity.getContado())
                .multiple(entity.getMultiple())
                .emailCopia(entity.getEmailCopia())
                .search(entity.getSearch())
                .created(entity.getCreated())
                .updated(entity.getUpdated())
                .build();
    }
}
