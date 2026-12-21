package um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.web.mapper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.DomicilioReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.PersonaReserva;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.model.ReservaVacante;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.domain.ports.out.ReservaVacanteGateway;
import um.tesoreria.core.hexagonal.umhub.reservaVacante.infrastructure.web.dto.ReservaVacanteRequest;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservaVacanteDtoMapperTest {

    private static final UUID RESERVA_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440001");
    private static final UUID CAMPANHA_ID = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

    @Mock ReservaVacanteGateway gateway;
    @InjectMocks ReservaVacanteDtoMapper mapper;

    @Test
    void mapeaSolicitudYRespuestaConElMismoJson() {
        var request = new ReservaVacanteRequest();
        request.setTipoDocumento(1);
        request.setNumeroDocumento("30.712.345");
        request.setNombre("Ana");
        request.setApellido("Pérez");
        request.setEmail("ana@example.com");
        request.setCampanhaId(CAMPANHA_ID);
        request.setImporte(new BigDecimal("12000"));

        var solicitud = mapper.toSolicitud(request);
        var reserva = ReservaVacante.builder()
                .reservaVacanteId(RESERVA_ID)
                .personaUniqueId(10L)
                .campanhaId(CAMPANHA_ID)
                .estado("pendiente")
                .importe(new BigDecimal("12000"))
                .persona(PersonaReserva.builder().personaId(new BigDecimal("30712345")).documentoId(1)
                        .nombre("Ana").apellido("Pérez").build())
                .domicilio(DomicilioReserva.builder().emailPersonal("ana@example.com").build())
                .build();
        when(gateway.findInitPoint(RESERVA_ID)).thenReturn("https://mp.example/init");

        var response = mapper.toResponse(reserva);

        assertThat(solicitud.tipoDocumento()).isEqualTo(1);
        assertThat(solicitud.numeroDocumento()).isEqualTo("30.712.345");
        assertThat(solicitud.importe()).isEqualByComparingTo("12000");
        assertThat(response.getReservaVacanteId()).isEqualTo(RESERVA_ID);
        assertThat(response.getTipoDocumento()).isEqualTo(1);
        assertThat(response.getNumeroDocumento()).isEqualTo("30712345");
        assertThat(response.getNombre()).isEqualTo("Ana");
        assertThat(response.getApellido()).isEqualTo("Pérez");
        assertThat(response.getEmail()).isEqualTo("ana@example.com");
        assertThat(response.getCampanhaId()).isEqualTo(CAMPANHA_ID);
        assertThat(response.getInitPoint()).isEqualTo("https://mp.example/init");
    }
}
