package um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.domain.model.ReciboMessageCheck;
import um.tesoreria.core.hexagonal.chequera.facturacionElectronica.infrastructure.persistence.entity.ReciboMessageCheckEntity;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ReciboMessageCheckMapperTest {

    private final ReciboMessageCheckMapper mapper = new ReciboMessageCheckMapper();

    @Test
    void mapsScalarFields() {
        UUID id = UUID.randomUUID();
        ReciboMessageCheck domain = ReciboMessageCheck.builder()
                .reciboMessageCheckId(id).facturacionElectronicaId(4L).chequeraPagoId(5L)
                .facultadId(1).tipoChequeraId(2).chequeraSerieId(3L).payload("ok").build();

        ReciboMessageCheckEntity entity = mapper.toEntity(domain);
        ReciboMessageCheck result = mapper.toDomain(entity);

        assertThat(entity.getReciboMessageCheckId()).isEqualTo(id);
        assertThat(result.getFacturacionElectronicaId()).isEqualTo(4L);
        assertThat(result.getChequeraPagoId()).isEqualTo(5L);
        assertThat(result.getPayload()).isEqualTo("ok");
        assertThat(mapper.toDomain(null)).isNull();
        assertThat(mapper.toEntity(null)).isNull();
    }
}
