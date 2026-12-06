package um.tesoreria.core.hexagonal.chequera.emision.infrastructure.web.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorChequera;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.BorradorCuota;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.ContextoEmision;
import um.tesoreria.core.hexagonal.chequera.emision.domain.model.SerieEmision;
import um.tesoreria.core.hexagonal.chequera.emision.infrastructure.web.dto.BorradorResponse;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmisionDtoMapperTest {

    private final EmisionDtoMapper mapper = new EmisionDtoMapper();

    @Test
    void exponeLosNombresDeFacultadYTipoDeChequera() {
        BorradorResponse response = mapper.toResponse(BorradorChequera.builder()
                .borradorId(1L)
                .facultadId(5)
                .facultadNombre("Ingeniería")
                .lectivoId(38)
                .tipoChequeraId(2)
                .tipoChequeraNombre("Cuota")
                .build());

        assertEquals("Ingeniería", response.getFacultadNombre());
        assertEquals("Cuota", response.getTipoChequeraNombre());
    }

    @Test
    void marcaComoNoEditablesLasCuotasPagadasDeBajaCompensadasOBloqueadas() {
        BorradorResponse response = mapper.toResponse(BorradorChequera.builder()
                .borradorId(1L)
                .cuotas(List.of(
                        cuota((byte) 0, (byte) 0, (byte) 0, (byte) 0, (byte) 0),
                        cuota((byte) 1, (byte) 0, (byte) 0, (byte) 0, (byte) 1),
                        cuota((byte) 0, (byte) 1, (byte) 0, (byte) 0, (byte) 1),
                        cuota((byte) 0, (byte) 0, (byte) 0, (byte) 1, (byte) 1),
                        cuota((byte) 0, (byte) 0, (byte) 1, (byte) 0, (byte) 1)))
                .build());

        assertTrue(response.getCuotas().get(0).isEditable());
        assertFalse(response.getCuotas().get(1).isEditable());
        assertFalse(response.getCuotas().get(2).isEditable());
        assertFalse(response.getCuotas().get(3).isEditable());
        assertFalse(response.getCuotas().get(4).isEditable());
    }

    @Test
    void exponeLaBecaDeLaSerieEnElContexto() {
        ContextoEmision contexto = ContextoEmision.builder()
                .lectivoId(37)
                .series(List.of(SerieEmision.builder()
                        .chequeraSerieId(31001L)
                        .becaPorcentaje(new BigDecimal("0.25"))
                        .becaResolucion("Resol 120/26. FAUD")
                        .becaFecha(OffsetDateTime.parse("2026-06-01T00:00:00Z"))
                        .build()))
                .build();

        var serie = mapper.toResponse(contexto).getSeries().get(0);

        assertEquals(new BigDecimal("0.25"), serie.getBecaPorcentaje());
        assertEquals("Resol 120/26. FAUD", serie.getBecaResolucion());
        assertEquals(OffsetDateTime.parse("2026-06-01T00:00:00Z"), serie.getBecaFecha());
    }

    @Test
    void marcaPoliticaAplicableEnManualesYNoEnPagadasBajaOCompensadas() {
        BorradorResponse response = mapper.toResponse(BorradorChequera.builder()
                .borradorId(1L)
                .cuotas(List.of(
                        cuota((byte) 0, (byte) 0, (byte) 0, (byte) 0, (byte) 0),
                        cuota((byte) 0, (byte) 0, (byte) 1, (byte) 0, (byte) 1),
                        cuota((byte) 1, (byte) 0, (byte) 0, (byte) 0, (byte) 1),
                        cuota((byte) 0, (byte) 1, (byte) 0, (byte) 0, (byte) 1),
                        cuota((byte) 0, (byte) 0, (byte) 0, (byte) 1, (byte) 1)))
                .build());

        assertTrue(response.getCuotas().get(0).isPoliticaAplicable());
        assertFalse(response.getCuotas().get(0).isPoliticaRequiereConfirmacion());

        assertTrue(response.getCuotas().get(1).isPoliticaAplicable());
        assertTrue(response.getCuotas().get(1).isPoliticaRequiereConfirmacion());
        assertFalse(response.getCuotas().get(1).isEditable());

        assertFalse(response.getCuotas().get(2).isPoliticaAplicable());
        assertFalse(response.getCuotas().get(3).isPoliticaAplicable());
        assertFalse(response.getCuotas().get(4).isPoliticaAplicable());
    }

    private BorradorCuota cuota(byte pagado, byte baja, byte manual, byte compensada, byte bloqueado) {
        return BorradorCuota.builder()
                .productoId(1).alternativaId(1).cuotaId(1)
                .importe1Original(BigDecimal.TEN).importe1Borrador(BigDecimal.TEN)
                .pagado(pagado).baja(baja).manual(manual).compensada(compensada)
                .modificado((byte) 0).bloqueado(bloqueado)
                .build();
    }
}
