package um.tesoreria.core.hexagonal.sistema.tool.application.service;

import jakarta.mail.internet.AddressException;
import jakarta.mail.internet.InternetAddress;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.sistema.tool.domain.ports.in.ToolUseCase;

@Service
public class ToolService implements ToolUseCase {

    @Override
    public Boolean mailValidate(String mail) {
        if (mail.toLowerCase().contains("ñ")) {
            return false;
        }
        try {
            InternetAddress address = new InternetAddress(mail);
            address.validate();
        } catch (AddressException e) {
            return false;
        }
        return true;
    }

}
