package um.tesoreria.core.hexagonal.build.infrastructure.web.dto;

import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BuildResponse {
    private Long build;
}
