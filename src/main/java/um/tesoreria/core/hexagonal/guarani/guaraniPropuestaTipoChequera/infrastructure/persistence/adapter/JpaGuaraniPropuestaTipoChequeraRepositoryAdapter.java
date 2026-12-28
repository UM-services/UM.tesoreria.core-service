package um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.infrastructure.persistence.adapter;

import java.util.Optional;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.ports.in.GetTipoChequeraByIdUseCase;
import um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.domain.model.GuaraniPropuestaTipoChequera;
import um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.domain.model.GuaraniPropuestaTipoChequeraClase;
import um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.domain.model.GuaraniPropuestaTipoChequeraGeografica;
import um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.domain.model.GuaraniPropuestaTipoChequeraTipo;
import um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.domain.ports.out.GuaraniPropuestaTipoChequeraRepository;
import um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.infrastructure.persistence.entity.GuaraniPropuestaTipoChequeraEntity;
import um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.infrastructure.persistence.mapper.GuaraniPropuestaTipoChequeraMapper;
import um.tesoreria.core.hexagonal.guarani.guaraniPropuestaTipoChequera.infrastructure.persistence.repository.JpaGuaraniPropuestaTipoChequeraRepository;

@Component
@RequiredArgsConstructor
public class JpaGuaraniPropuestaTipoChequeraRepositoryAdapter implements GuaraniPropuestaTipoChequeraRepository {
    private final JpaGuaraniPropuestaTipoChequeraRepository repository;
    private final GuaraniPropuestaTipoChequeraMapper mapper;
    private final GetTipoChequeraByIdUseCase getTipoChequeraByIdUseCase;

    @Override
    public Optional<GuaraniPropuestaTipoChequera> findById(Integer id) {
        return repository.findById(id).map(this::map);
    }

    @Override
    public Optional<GuaraniPropuestaTipoChequera> findByPropuestaGuaraniAndLectivoId(
            Integer propuestaGuarani, Integer lectivoId) {
        return repository.findByPropuestaGuaraniAndLectivoId(propuestaGuarani, lectivoId)
                .map(this::map);
    }

    @Override
    public GuaraniPropuestaTipoChequera save(GuaraniPropuestaTipoChequera domain) {
        GuaraniPropuestaTipoChequeraEntity entity = mapper.toEntity(domain);
        return mapper.toDomainModel(repository.save(entity));
    }

    @Override
    public boolean existsById(Integer id) {
        return repository.existsById(id);
    }

    @Override
    public void deleteById(Integer id) {
        repository.deleteById(id);
    }

    private GuaraniPropuestaTipoChequera map(GuaraniPropuestaTipoChequeraEntity entity) {
        GuaraniPropuestaTipoChequera domain = mapper.toDomainModel(entity);
        if (domain == null || domain.getTipoChequeraId() == null) {
            return domain;
        }
        getTipoChequeraByIdUseCase.getTipoChequeraById(domain.getTipoChequeraId())
                .ifPresent(tipo -> {
                    var geografica = tipo.getGeografica();
                    var clase = tipo.getClaseChequera();
                    domain.setTipoChequera(GuaraniPropuestaTipoChequeraTipo.builder()
                            .tipoChequeraId(tipo.getTipoChequeraId())
                            .nombre(tipo.getNombre())
                            .prefijo(tipo.getPrefijo())
                            .geograficaId(tipo.getGeograficaId())
                            .claseChequeraId(tipo.getClaseChequeraId())
                            .imprimir(tipo.getImprimir())
                            .contado(tipo.getContado())
                            .multiple(tipo.getMultiple())
                            .emailCopia(tipo.getEmailCopia())
                            .geografica(geografica == null ? null
                                    : GuaraniPropuestaTipoChequeraGeografica.builder()
                                            .geograficaId(geografica.getGeograficaId())
                                            .nombre(geografica.getNombre())
                                            .sinChequera(geografica.getSinChequera())
                                            .build())
                            .claseChequera(clase == null ? null
                                    : GuaraniPropuestaTipoChequeraClase.builder()
                                            .claseChequeraId(clase.getClaseChequeraId())
                                            .nombre(clase.getNombre())
                                            .preuniversitario(clase.getPreuniversitario())
                                            .grado(clase.getGrado())
                                            .posgrado(clase.getPosgrado())
                                            .curso(clase.getCurso())
                                            .secundario(clase.getSecundario())
                                            .titulo(clase.getTitulo())
                                            .tramite(clase.getTramite())
                                            .build())
                            .build());
                });
        return domain;
    }
}
