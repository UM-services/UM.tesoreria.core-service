package um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.application.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository.JpaChequeraCuotaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.entity.ChequeraPagoEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.repository.JpaChequeraPagoRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.repository.JpaChequeraSerieRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.entity.TrabajoFacturacionEntity;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.infrastructure.persistence.repository.JpaTrabajoFacturacionRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.ports.out.PagoFacturableRepository;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaEntity;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.persistence.repository.JpaPersonaRepository;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.entity.FacturacionElectronicaEntity;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.repository.JpaFacturacionElectronicaRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class PagoFacturableCriteriaRepositoryImplTest {

    @Autowired PagoFacturableRepository criteria;
    @Autowired JpaChequeraPagoRepository pagoRepository;
    @Autowired JpaChequeraCuotaRepository cuotaRepository;
    @Autowired JpaChequeraSerieRepository serieRepository;
    @Autowired JpaPersonaRepository personaRepository;
    @Autowired JpaTrabajoFacturacionRepository trabajoRepository;
    @Autowired JpaFacturacionElectronicaRepository facturaRepository;

    @Test
    void devuelveSoloPagosElegiblesSinFacturaNiTrabajo() {
        PersonaEntity persona = personaRepository.saveAndFlush(PersonaEntity.builder()
                .personaId(new BigDecimal("49787865")).documentoId(1)
                .apellido("CIVELLI CAMARGO").nombre("Lorenzo Dante").sexo("M").build());
        ChequeraSerieEntity serie = serieRepository.saveAndFlush(ChequeraSerieEntity.builder()
                .facultadId(15).tipoChequeraId(400).chequeraSerieId(1592L)
                .personaId(persona.getPersonaId()).documentoId(persona.getDocumentoId())
                .lectivoId(37).arancelTipoId(1).geograficaId(1).cursoId(0)
                .asentado((byte) 0).cuotasPagadas(0).observaciones("").alternativaId(1)
                .algoPagado((byte) 0).flagPayperTic((byte) 0).enviado((byte) 0).retenida((byte) 0)
                .hpum((byte) 0).becaPorcentaje(BigDecimal.ZERO).build());
        ChequeraCuotaEntity cuota = cuotaRepository.saveAndFlush(ChequeraCuotaEntity.builder()
                .chequeraId(serie.getChequeraId())
                .facultadId(15).tipoChequeraId(400).chequeraSerieId(1592L)
                .productoId(3).alternativaId(1).cuotaId(10).mes(12).anho(2026)
                .pagado((byte) 0).baja((byte) 0).manual((byte) 0).compensada((byte) 0).build());
        ChequeraPagoEntity candidato = pagoRepository.saveAndFlush(ChequeraPagoEntity.builder()
                .chequeraCuotaId(cuota.getChequeraCuotaId())
                .facultadId(15).tipoChequeraId(400).chequeraSerieId(1592L)
                .productoId(3).alternativaId(1).cuotaId(10).orden(1)
                .mes(12).anho(2026)
                .fecha(OffsetDateTime.parse("2026-12-15T12:00:00Z"))
                .importe(new BigDecimal("434660.00"))
                .tipoPagoId(18).idMercadoPago("MP-1").build());
        ChequeraPagoEntity yaFacturado = pagoRepository.saveAndFlush(ChequeraPagoEntity.builder()
                .chequeraCuotaId(cuota.getChequeraCuotaId())
                .facultadId(15).tipoChequeraId(400).chequeraSerieId(1592L)
                .productoId(3).alternativaId(1).cuotaId(9).orden(1)
                .mes(11).anho(2026)
                .fecha(OffsetDateTime.parse("2026-12-14T12:00:00Z"))
                .importe(new BigDecimal("216770.00"))
                .tipoPagoId(18).idMercadoPago("MP-2").build());
        ChequeraPagoEntity enCola = pagoRepository.saveAndFlush(ChequeraPagoEntity.builder()
                .chequeraCuotaId(cuota.getChequeraCuotaId())
                .facultadId(15).tipoChequeraId(400).chequeraSerieId(1592L)
                .productoId(3).alternativaId(1).cuotaId(8).orden(1)
                .mes(10).anho(2026)
                .fecha(OffsetDateTime.parse("2026-12-13T12:00:00Z"))
                .importe(new BigDecimal("100.00"))
                .tipoPagoId(18).idMercadoPago("MP-3").build());
        ChequeraPagoEntity tipoExcluido = pagoRepository.saveAndFlush(ChequeraPagoEntity.builder()
                .chequeraCuotaId(cuota.getChequeraCuotaId())
                .facultadId(15).tipoChequeraId(400).chequeraSerieId(1592L)
                .productoId(3).alternativaId(1).cuotaId(7).orden(1)
                .mes(9).anho(2026)
                .fecha(OffsetDateTime.parse("2026-12-12T12:00:00Z"))
                .importe(new BigDecimal("100.00"))
                .tipoPagoId(2).build());
        facturaRepository.saveAndFlush(FacturacionElectronicaEntity.builder()
                .chequeraPagoId(yaFacturado.getChequeraPagoId()).comprobanteId(14)
                .numeroComprobante(100L).personaId(persona.getPersonaId())
                .tipoDocumento("DU").apellido("CIVELLI CAMARGO").nombre("Lorenzo Dante")
                .cuit("49787865").condicionIva("Consumidor Final")
                .importe(new BigDecimal("216770.00")).cae("123")
                .fechaRecibo(OffsetDateTime.parse("2026-12-15T00:00:00Z")).build());
        trabajoRepository.saveAndFlush(TrabajoFacturacionEntity.builder()
                .chequeraPagoId(enCola.getChequeraPagoId())
                .estado(um.tesoreria.core.hexagonal.chequera.facturacionElectronicaAutomatica.domain.model.EstadoTrabajoFacturacion.PENDIENTE)
                .intentos(0).proximoIntento(OffsetDateTime.parse("2026-12-15T12:00:00Z")).build());

        var ids = criteria.findCandidatos(
                OffsetDateTime.parse("2026-12-01T00:00:00Z"),
                OffsetDateTime.parse("2026-12-16T00:00:00Z"),
                2, null, 50);

        assertThat(ids).containsExactly(candidato.getChequeraPagoId());
        assertThat(ids).doesNotContain(yaFacturado.getChequeraPagoId(),
                enCola.getChequeraPagoId(), tipoExcluido.getChequeraPagoId());
    }
}
