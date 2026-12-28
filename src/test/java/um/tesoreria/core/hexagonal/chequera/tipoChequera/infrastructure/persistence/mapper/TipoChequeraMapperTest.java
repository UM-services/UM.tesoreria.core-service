package um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.model.ClaseChequera;
import um.tesoreria.core.hexagonal.chequera.claseChequera.domain.ports.in.GetAllClaseChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.domain.model.TipoChequera;
import um.tesoreria.core.hexagonal.chequera.tipoChequera.infrastructure.persistence.entity.TipoChequeraEntity;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.model.Geografica;
import um.tesoreria.core.hexagonal.dependencias.geografica.domain.ports.in.GetAllGeograficasUseCase;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TipoChequeraMapperTest {

    private final GetAllGeograficasUseCase getGeograficas = mock(GetAllGeograficasUseCase.class);
    private final GetAllClaseChequeraUseCase getClases = mock(GetAllClaseChequeraUseCase.class);
    private final TipoChequeraMapper mapper = new TipoChequeraMapper(getGeograficas, getClases);

    @Test
    void mapeaDatosYEnriqueceGeograficaYClaseConAuditoria() {
        var geografica = new Geografica(1, "Mendoza", (byte) 0);
        geografica.setAudit(LocalDateTime.of(2018, 5, 5, 6, 30, 6), LocalDateTime.of(2019, 8, 25, 22, 44, 44));
        var clase = ClaseChequera.builder().claseChequeraId(2).nombre("Grado").grado((byte) 1).build();
        clase.setAudit(LocalDateTime.of(2018, 5, 5, 6, 56, 18), LocalDateTime.of(2023, 4, 16, 10, 41, 38));
        when(getGeograficas.getAllGeograficas()).thenReturn(List.of(geografica));
        when(getClases.getAllClaseChequera()).thenReturn(List.of(clase));
        var entity = TipoChequeraEntity.builder().tipoChequeraId(608).nombre("Matrícula").prefijo("$")
                .geograficaId(1).claseChequeraId(2).imprimir((byte) 0).contado((byte) 1).multiple((byte) 0)
                .emailCopia("x@y.com").build();
        entity.setCreated(LocalDateTime.of(2020, 1, 1, 0, 0));
        entity.setUpdated(LocalDateTime.of(2021, 1, 1, 0, 0));

        TipoChequera domain = mapper.toDomainModel(entity);

        assertThat(domain.getNombre()).isEqualTo("Matrícula");
        assertThat(domain.getGeografica().getNombre()).isEqualTo("Mendoza");
        assertThat(domain.getGeografica().createdAudit()).isEqualTo(geografica.createdAudit());
        assertThat(domain.getClaseChequera().getNombre()).isEqualTo("Grado");
        assertThat(domain.getClaseChequera().getGrado()).isEqualTo((byte) 1);
        assertThat(domain.getClaseChequera().updatedAudit()).isEqualTo(clase.updatedAudit());
        assertThat(domain.createdAudit()).isEqualTo(entity.getCreated());
        assertThat(domain.updatedAudit()).isEqualTo(entity.getUpdated());
    }

    @Test
    void sinReferenciasExistentesDejaNulos() {
        when(getGeograficas.getAllGeograficas()).thenReturn(List.of());
        when(getClases.getAllClaseChequera()).thenReturn(List.of());
        var entity = TipoChequeraEntity.builder().tipoChequeraId(1).geograficaId(1).claseChequeraId(2).build();

        TipoChequera domain = mapper.toDomainModel(entity);

        assertThat(domain.getGeografica()).isNull();
        assertThat(domain.getClaseChequera()).isNull();
    }

}
