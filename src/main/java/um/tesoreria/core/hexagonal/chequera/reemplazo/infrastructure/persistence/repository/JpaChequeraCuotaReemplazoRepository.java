package um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import um.tesoreria.core.hexagonal.chequera.reemplazo.infrastructure.persistence.entity.ChequeraCuotaReemplazoEntity;

import java.util.List;
import java.util.Optional;

@Repository
public interface JpaChequeraCuotaReemplazoRepository extends JpaRepository<ChequeraCuotaReemplazoEntity, Long> {
    List<ChequeraCuotaReemplazoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndAlternativaId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer alternativaId);
    List<ChequeraCuotaReemplazoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
    Optional<ChequeraCuotaReemplazoEntity> findByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndAlternativaIdAndCuotaId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer alternativaId, Integer cuotaId);
    List<ChequeraCuotaReemplazoEntity> findAllByFacultadIdAndTipoChequeraIdAndChequeraSerieIdAndProductoIdAndCuotaIdAndMesAndAnho(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId, Integer productoId, Integer cuotaId, int mes, int anho);
    void deleteAllByFacultadIdAndTipoChequeraIdAndChequeraSerieId(
            Integer facultadId, Integer tipoChequeraId, Long chequeraSerieId);
}
