package um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.adapter;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.model.ChequeraImpresionDetalle;
import um.tesoreria.core.hexagonal.chequera.impresion.domain.ports.out.ChequeraImpresionDetalleRepository;
import um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.mapper.ChequeraImpresionDetalleMapper;
import um.tesoreria.core.hexagonal.chequera.impresion.infrastructure.persistence.repository.JpaChequeraImpresionDetalleRepository;
import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class JpaChequeraImpresionDetalleRepositoryAdapter implements ChequeraImpresionDetalleRepository {

    private final JpaChequeraImpresionDetalleRepository jpaRepository;
    private final ChequeraImpresionDetalleMapper mapper;

    @Override
    public List<ChequeraImpresionDetalle> saveAll(List<ChequeraImpresionDetalle> detalles) {
        return jpaRepository.saveAll(detalles.stream().map(mapper::toEntity).collect(Collectors.toList()))
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<ChequeraImpresionDetalle> findAllByChequeraImpresionCabeceraId(Long chequeraImpresionCabeceraId) {
        return jpaRepository.findAllByChequeraImpresionCabeceraId(chequeraImpresionCabeceraId)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public List<ChequeraImpresionDetalle> findAllByChequeraImpresionCabeceraIdIn(Collection<Long> chequeraImpresionCabeceraIds) {
        return jpaRepository.findAllByChequeraImpresionCabeceraIdIn(chequeraImpresionCabeceraIds)
                .stream().map(mapper::toDomain).collect(Collectors.toList());
    }

    @Override
    public void deleteAllByChequeraImpresionCabeceraIdIn(Collection<Long> chequeraImpresionCabeceraIds) {
        jpaRepository.deleteAllByChequeraImpresionCabeceraIdIn(chequeraImpresionCabeceraIds);
    }
}
