package um.tesoreria.core.hexagonal.sistema.ldap.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.sistema.ldap.application.exception.UsuarioLdapException;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.model.UsuarioLdap;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.ports.in.UsuarioLdapUseCase;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.ports.out.UsuarioLdapRepository;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class UsuarioLdapService implements UsuarioLdapUseCase {

    private final UsuarioLdapRepository repository;

    @Override
    public UsuarioLdap findByDocumento(BigDecimal documento) {
        return repository.findFirstByDocumento(documento)
                .orElseThrow(() -> new UsuarioLdapException(documento));
    }

    @Override
    public UsuarioLdap add(UsuarioLdap usuarioLdap) {
        return repository.save(usuarioLdap);
    }

}
