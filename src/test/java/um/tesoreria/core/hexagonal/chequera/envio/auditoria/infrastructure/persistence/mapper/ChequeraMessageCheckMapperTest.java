package um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.domain.model.ChequeraMessageCheck;
import um.tesoreria.core.hexagonal.chequera.envio.auditoria.infrastructure.persistence.entity.ChequeraMessageCheckEntity;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class ChequeraMessageCheckMapperTest {

    private final ChequeraMessageCheckMapper mapper = new ChequeraMessageCheckMapper();

    @Test
    void mapsRoundTripIncludingAuditFields() {
        UUID id = UUID.randomUUID();
        LocalDateTime created = LocalDateTime.of(2026, 1, 1, 10, 0);
        ChequeraMessageCheck domain = ChequeraMessageCheck.builder()
                .chequeraMessageCheckId(id).facultadId(1).tipoChequeraId(2).chequeraSerieId(3L)
                .payload("ok").created(created).build();

        ChequeraMessageCheckEntity entity = mapper.toEntity(domain);
        ChequeraMessageCheck result = mapper.toDomain(entity);

        assertThat(entity.getChequeraMessageCheckId()).isEqualTo(id);
        assertThat(entity.getCreated()).isEqualTo(created);
        assertThat(result.getPayload()).isEqualTo("ok");
        assertThat(result.getChequeraSerieId()).isEqualTo(3L);
        assertThat(mapper.toDomain(null)).isNull();
        assertThat(mapper.toEntity(null)).isNull();
    }
}
