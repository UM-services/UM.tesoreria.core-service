package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity.ChequeraPagoReemplazoEntity;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface JpaChequeraPagoReemplazoRepository extends JpaRepository<ChequeraPagoReemplazoEntity, Long> {
    List<ChequeraPagoReemplazoEntity> findAllByTipoPagoIdAndAcreditacion(Integer tipoPagoId, OffsetDateTime fecha);
    List<ChequeraPagoReemplazoEntity> findAllByArchivo(String archivo);
    void deleteAllByArchivo(String archivo);
    Optional<ChequeraPagoReemplazoEntity> findTopByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaIdOrderByOrdenDesc(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Integer cuotaId);
    List<ChequeraPagoReemplazoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Integer cuotaId);
    List<ChequeraPagoReemplazoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
}
