package um.tesoreria.core.hexagonal.chequera.emision.application.usecases;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.chequera.emision.application.service.BorradorEmisionService;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.AlternativaEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorChequera;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorImpresion;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.EstadoBorrador;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionCatalogoGateway;
import um.tesoreria.core.hexagonal.chequera.emision.domain.ports.out.EmisionPersonaGateway;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ObtenerBorradorImpresionUseCaseImplTest {

    @Mock
    private BorradorEmisionService borradorEmisionService;
    @Mock
    private EmisionPersonaGateway personaGateway;
    @Mock
    private EmisionCatalogoGateway catalogoGateway;

    @InjectMocks
    private ObtenerBorradorImpresionUseCaseImpl useCase;

    @Test
    void imprimeSoloLaAlternativaElegidaYSuTotal() {
        BorradorChequera borrador = BorradorChequera.builder()
                .borradorId(1L)
                .estado(EstadoBorrador.ABIERTO)
                .personaId(new BigDecimal("49024730"))
                .documentoId(1)
                .facultadId(2)
                .lectivoId(37)
                .tipoChequeraId(1)
                .arancelTipoId(1)
                .alternativaId(2)
                .cuotas(List.of(
                        cuota(1, BigDecimal.ZERO),
                        cuota(2, new BigDecimal("1500.00"))))
                .alternativas(List.of(
                        alternativa(1, "Arancel"),
                        alternativa(2, "Visa")))
                .build();
        when(borradorEmisionService.obtenerBorrador(1L)).thenReturn(borrador);
        when(personaGateway.findPersona(borrador.getPersonaId(), borrador.getDocumentoId()))
                .thenThrow(new IllegalStateException("sin persona"));
        when(catalogoGateway.lectivoNombre(borrador.getLectivoId()))
                .thenThrow(new IllegalStateException("sin lectivo"));

        BorradorImpresion impresion = useCase.obtener(1L);

        assertThat(impresion.getAlternativaId()).isEqualTo(2);
        assertThat(impresion.getAlternativaTitulo()).isEqualTo("Visa");
        assertThat(impresion.getCuotas()).hasSize(1);
        assertThat(impresion.getCuotas().get(0).getAlternativaId()).isEqualTo(2);
        assertThat(impresion.getTotal()).isEqualByComparingTo("1500");
    }

    private static BorradorCuota cuota(int alternativaId, BigDecimal importe) {
        return BorradorCuota.builder()
                .productoId(1)
                .alternativaId(alternativaId)
                .cuotaId(1)
                .mes(7)
                .anio(2026)
                .importe1Original(importe)
                .importe1Borrador(importe)
                .importe2Borrador(importe)
                .importe3Borrador(importe)
                .build();
    }

    private static AlternativaEmision alternativa(int alternativaId, String titulo) {
        return AlternativaEmision.builder()
                .alternativaId(alternativaId)
                .productoId(1)
                .titulo(titulo)
                .cuotas(1)
                .build();
    }
}
