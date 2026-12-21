package um.tesoreria.core.hexagonal.sistema.ldap.application.exception;

import java.math.BigDecimal;

public class InfoLdapException extends RuntimeException {

    private static final long serialVersionUID = -3294420427153958998L;

    public InfoLdapException(BigDecimal personaId) {
        super("Cannot find InfoLdap " + personaId);
    }

}
