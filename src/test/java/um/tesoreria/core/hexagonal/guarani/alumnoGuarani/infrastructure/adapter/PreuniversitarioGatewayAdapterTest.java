package um.tesoreria.core.hexagonal.guarani.alumnoGuarani.infrastructure.adapter;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.chequera.chequera.domain.ports.in.MailChequeraUseCase;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.model.ChequeraSerie;
import um.tesoreria.core.hexagonal.chequera.chequeraSerie.domain.ports.in.CreatePreuniversitarioChequeraUseCase;
import um.tesoreria.core.hexagonal.guarani.alumnoGuarani.domain.model.PreuniversitarioChequera;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PreuniversitarioGatewayAdapterTest {

    private final CreatePreuniversitarioChequeraUseCase crearChequera =
            mock(CreatePreuniversitarioChequeraUseCase.class);
    private final MailChequeraUseCase mail = mock(MailChequeraUseCase.class);

    private final PreuniversitarioGatewayAdapter adapter =
            new PreuniversitarioGatewayAdapter(crearChequera, mail);

    @Test
    void creaLaChequeraYEnviaElCorreo() {
        when(crearChequera.create(any(CreatePreuniversitarioChequeraUseCase.Request.class)))
                .thenReturn(ChequeraSerie.builder()
                        .justCreated(true).facultadId(15).tipoChequeraId(400).chequeraSerieId(1567L)
                        .alternativaId(1).build());
        when(mail.sendChequera(15, 400, 1567L, 1, false, false, false)).thenReturn("OK");

        PreuniversitarioChequera chequera = adapter.crearChequera(9, 2, 37, new BigDecimal("1234567"), 2);

        assertThat(chequera.justCreated()).isTrue();
        assertThat(chequera.facultadId()).isEqualTo(15);
        assertThat(chequera.tipoChequeraId()).isEqualTo(400);
        assertThat(chequera.chequeraSerieId()).isEqualTo(1567L);
        assertThat(chequera.alternativaId()).isEqualTo(1);
        assertThat(adapter.enviarChequera(15, 400, 1567L, 1)).isEqualTo("OK");
        verify(mail).sendChequera(15, 400, 1567L, 1, false, false, false);
    }

}
