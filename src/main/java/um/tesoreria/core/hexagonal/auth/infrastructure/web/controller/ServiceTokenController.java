package um.tesoreria.core.hexagonal.auth.infrastructure.web.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import um.tesoreria.core.configuration.security.PublicoEndpoint;
import um.tesoreria.core.configuration.security.ServiceTokenService;

@RestController
@RequestMapping("/api/tesoreria/core/auth")
@RequiredArgsConstructor
public class ServiceTokenController {

    private final ServiceTokenService serviceTokenService;

    @PublicoEndpoint
    @PostMapping("/service-token")
    public ResponseEntity<ServiceTokenResponse> issue(@Valid @RequestBody ServiceTokenRequest request) {
        ServiceTokenService.IssuedServiceToken issued = serviceTokenService.issue(
                request.clientId(), request.clientSecret(), request.audience());
        return ResponseEntity.ok(new ServiceTokenResponse(
                issued.accessToken(), "Bearer", issued.expiresIn()));
    }

    public record ServiceTokenRequest(@NotBlank String clientId,
                                      @NotBlank String clientSecret,
                                      @NotBlank String audience) {
    }

    public record ServiceTokenResponse(String accessToken, String tokenType, long expiresIn) {
    }
}
