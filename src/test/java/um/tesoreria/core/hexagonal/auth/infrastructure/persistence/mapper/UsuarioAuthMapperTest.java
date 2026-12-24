package um.tesoreria.core.hexagonal.auth.infrastructure.persistence.mapper;

import org.junit.jupiter.api.Test;
import um.tesoreria.core.hexagonal.auth.domain.model.UsuarioAuth;
import um.tesoreria.core.hexagonal.auth.domain.model.UsuarioAuthDatos;

import java.time.OffsetDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class UsuarioAuthMapperTest {

    private final UsuarioAuthMapper mapper = new UsuarioAuthMapper();

    private UsuarioAuthDatos fullDatos() {
        return new UsuarioAuthDatos(1L, "externo", "hash", "Usuario Externo", null, 7,
                (byte) 1, (byte) 0, (byte) 1, (byte) 0, (byte) 1,
                OffsetDateTime.parse("2026-01-01T00:00:00Z"), "externo@um.edu.ar",
                (byte) 1, (byte) 1, (byte) 1, (byte) 0);
    }

    @Test
    void toDomainModel_loadsAllFieldsIncludingFlags() {
        UsuarioAuthDatos datos = fullDatos();

        UsuarioAuth domain = mapper.toDomainModel(datos);

        assertThat(domain).isNotNull();
        assertThat(domain.getUserId()).isEqualTo(datos.userId());
        assertThat(domain.getLogin()).isEqualTo(datos.login());
        assertThat(domain.getPassword()).isEqualTo(datos.password());
        assertThat(domain.getNombre()).isEqualTo(datos.nombre());
        assertThat(domain.getGeograficaId()).isEqualTo(datos.geograficaId());
        assertThat(domain.getImprimeChequera()).isEqualTo(datos.imprimeChequera());
        assertThat(domain.getNumeroOpManual()).isEqualTo(datos.numeroOpManual());
        assertThat(domain.getHabilitaOpEliminacion()).isEqualTo(datos.habilitaOpEliminacion());
        assertThat(domain.getEliminaChequera()).isEqualTo(datos.eliminaChequera());
        assertThat(domain.getModificaChequera()).isEqualTo(datos.modificaChequera());
        assertThat(domain.getLastLog()).isEqualTo(datos.lastLog());
        assertThat(domain.getGoogleMail()).isEqualTo(datos.googleMail());
        assertThat(domain.getActivo()).isEqualTo(datos.activo());
        assertThat(domain.getAdministrador()).isEqualTo(datos.administrador());
        assertThat(domain.getUsuarioExterno()).isEqualTo(datos.usuarioExterno());
        assertThat(domain.getDebeCambiarClave()).isEqualTo(datos.debeCambiarClave());
    }

    @Test
    void toDomainModel_null_returnsNull() {
        assertThat(mapper.toDomainModel(null)).isNull();
    }
}
