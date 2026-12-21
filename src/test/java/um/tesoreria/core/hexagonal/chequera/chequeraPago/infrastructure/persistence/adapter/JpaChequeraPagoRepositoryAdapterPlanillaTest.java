package um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.application.service.ChequeraCuotaService;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.entity.ChequeraPagoEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.mapper.ChequeraPagoMapper;
import um.tesoreria.core.hexagonal.chequera.chequeraPago.infrastructure.persistence.repository.JpaChequeraPagoRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.infrastructure.persistence.entity.ChequeraSerieEntity;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraEntity;
import um.tesoreria.core.hexagonal.dependencias.facultad.infrastructure.persistence.entity.FacultadEntity;
import um.tesoreria.core.hexagonal.dependencias.geografica.infrastructure.persistence.entity.GeograficaEntity;
import um.tesoreria.core.hexagonal.lectivo.infrastructure.persistence.entity.LectivoEntity;
import um.tesoreria.core.hexagonal.personas.domicilio.infrastructure.persistence.entity.DomicilioEntity;
import um.tesoreria.core.hexagonal.personas.persona.infrastructure.persistence.entity.PersonaEntity;
import um.tesoreria.core.hexagonal.pagos.tipoPago.infrastructure.persistence.entity.TipoPagoEntity;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class JpaChequeraPagoRepositoryAdapterPlanillaTest {

    private final JpaChequeraPagoRepository repository = mock(JpaChequeraPagoRepository.class);
    private final ChequeraPagoMapper mapper = mock(ChequeraPagoMapper.class);
    private final ChequeraCuotaService chequeraCuotaService = mock(ChequeraCuotaService.class);
    private final JpaChequeraPagoRepositoryAdapter adapter =
            new JpaChequeraPagoRepositoryAdapter(repository, mapper, chequeraCuotaService);

    // protects=la planilla aplana el grafo y filtra por sede con un solo método; fails_when=devuelve entidades
    // anidadas, pierde nombres/e-mails o ignora la sede.
    @Test
    void aplanaElPagoConLosDatosDeLaSede() {
        when(repository
                .findAllByFacultadIdAndTipoChequeraIdAndChequeraCuotaChequeraSerieLectivoIdAndChequeraCuotaChequeraSerieGeograficaId(
                        14, 38, 1, 1))
                .thenReturn(List.of(pago()));

        var planilla = adapter.findPlanilla(14, 38, 1, 1);

        assertThat(planilla).hasSize(1);
        var fila = planilla.get(0);
        assertThat(fila.getFacultadNombre()).isEqualTo("Facultad");
        assertThat(fila.getTipoChequeraNombre()).isEqualTo("Tipo");
        assertThat(fila.getLectivoNombre()).isEqualTo("Lectivo");
        assertThat(fila.getGeograficaId()).isEqualTo(1);
        assertThat(fila.getGeograficaNombre()).isEqualTo("Sede 1");
        assertThat(fila.getPersonaId()).isEqualByComparingTo("111");
        assertThat(fila.getDocumentoId()).isEqualTo(111);
        assertThat(fila.getApellido()).isEqualTo("Pérez");
        assertThat(fila.getNombre()).isEqualTo("Ana");
        assertThat(fila.getMes()).isEqualTo(1);
        assertThat(fila.getAnho()).isEqualTo(2026);
        assertThat(fila.getImporte()).isEqualByComparingTo("1000");
        assertThat(fila.getTipoPagoNombre()).isEqualTo("Efectivo");
        assertThat(fila.getEmailInstitucional()).isEqualTo("institucional@um.edu.ar");
        assertThat(fila.getEmailPersonal()).isEqualTo("personal@um.edu.ar");
    }

    @Test
    void sinSedeUsaLaConsultaSinFiltro() {
        when(repository.findAllByFacultadIdAndTipoChequeraIdAndChequeraCuotaChequeraSerieLectivoId(14, 38, 1))
                .thenReturn(List.of());

        adapter.findPlanilla(14, 38, 1, 0);

        verify(repository).findAllByFacultadIdAndTipoChequeraIdAndChequeraCuotaChequeraSerieLectivoId(14, 38, 1);
    }

    private ChequeraPagoEntity pago() {
        var persona = PersonaEntity.builder()
                .personaId(BigDecimal.valueOf(111))
                .documentoId(111)
                .apellido("Pérez")
                .nombre("Ana")
                .build();
        var domicilio = DomicilioEntity.builder()
                .emailInstitucional("institucional@um.edu.ar")
                .emailPersonal("personal@um.edu.ar")
                .build();
        var geografica = new GeograficaEntity();
        geografica.setGeograficaId(1);
        geografica.setNombre("Sede 1");
        var serie = ChequeraSerieEntity.builder()
                .facultadId(14)
                .tipoChequeraId(38)
                .chequeraSerieId(1L)
                .personaId(BigDecimal.valueOf(111))
                .documentoId(111)
                .lectivoId(1)
                .geograficaId(1)
                .persona(persona)
                .domicilio(domicilio)
                .lectivo(LectivoEntity.builder().lectivoId(1).nombre("Lectivo").build())
                .geografica(geografica)
                .build();
        var cuota = ChequeraCuotaEntity.builder()
                .facultadId(14)
                .tipoChequeraId(38)
                .chequeraSerieId(1L)
                .facultad(FacultadEntity.builder().facultadId(14).nombre("Facultad").build())
                .tipoChequera(TipoChequeraEntity.builder().tipoChequeraId(38).nombre("Tipo").build())
                .chequeraSerie(serie)
                .build();
        return ChequeraPagoEntity.builder()
                .chequeraPagoId(1L)
                .facultadId(14)
                .tipoChequeraId(38)
                .chequeraSerieId(1L)
                .mes(1)
                .anho(2026)
                .fecha(OffsetDateTime.parse("2026-03-01T10:00:00-03:00"))
                .importe(BigDecimal.valueOf(1000))
                .tipoPago(new TipoPagoEntity(1, "Efectivo"))
                .chequeraCuota(cuota)
                .build();
    }
}
