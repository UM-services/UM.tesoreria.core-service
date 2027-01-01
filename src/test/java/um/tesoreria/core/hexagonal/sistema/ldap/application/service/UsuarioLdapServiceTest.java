package um.tesoreria.core.hexagonal.sistema.ldap.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import um.tesoreria.core.hexagonal.sistema.ldap.application.exception.UsuarioLdapException;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.model.UsuarioLdap;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.ports.out.UsuarioLdapRepository;

class UsuarioLdapServiceTest {

    @Test
    void buscaPorDocumentoYAltaUsaElRepositorio() {
        UsuarioLdapRepository repository = mock(UsuarioLdapRepository.class);
        var service = new UsuarioLdapService(repository);
        UsuarioLdap usuario = UsuarioLdap.builder().usuarioId(1L).documento(BigDecimal.TEN).evento("ALTA")
                .estado("OK").facultad("ING").build();
        when(repository.findFirstByDocumento(BigDecimal.TEN)).thenReturn(Optional.of(usuario));
        when(repository.save(usuario)).thenReturn(usuario);

        assertThat(service.findByDocumento(BigDecimal.TEN).getEvento()).isEqualTo("ALTA");
        assertThat(service.add(usuario)).isSameAs(usuario);
    }

    @Test
    void documentoInexistenteLanzaExcepcionLegacy() {
        UsuarioLdapRepository repository = mock(UsuarioLdapRepository.class);
        when(repository.findFirstByDocumento(BigDecimal.TEN)).thenReturn(Optional.empty());
        var service = new UsuarioLdapService(repository);

        assertThatThrownBy(() -> service.findByDocumento(BigDecimal.TEN))
                .isInstanceOfSatisfying(UsuarioLdapException.class,
                        e -> assertThat(e.getMessage()).isEqualTo("Cannot find Usuario 10"));
    }

}
