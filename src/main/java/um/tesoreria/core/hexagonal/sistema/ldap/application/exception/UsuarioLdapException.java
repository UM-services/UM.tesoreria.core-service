package um.tesoreria.core.hexagonal.sistema.ldap.application.exception;

import java.math.BigDecimal;

public class UsuarioLdapException extends RuntimeException {

    private static final long serialVersionUID = -3733466295667032382L;

    public UsuarioLdapException(BigDecimal documento) {
        super("Cannot find Usuario " + documento);
    }

}
