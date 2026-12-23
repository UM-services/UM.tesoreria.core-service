package um.tesoreria.core.hexagonal.sistema.ldap.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.sistema.ldap.application.exception.InfoLdapException;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.model.InfoLdap;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.ports.in.InfoLdapUseCase;
import um.tesoreria.core.hexagonal.sistema.ldap.domain.ports.out.InfoLdapRepository;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class InfoLdapService implements InfoLdapUseCase {

    private final InfoLdapRepository repository;

    @Override
    public InfoLdap findByPersonaId(BigDecimal personaId) {
        return repository.findByPersonaId(personaId).orElseThrow(() -> new InfoLdapException(personaId));
    }

}
