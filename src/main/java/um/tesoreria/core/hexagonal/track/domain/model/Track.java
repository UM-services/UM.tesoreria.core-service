package um.tesoreria.core.hexagonal.track.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Track {
    private Long trackId;
    @Builder.Default
    private String descripcion = "";
}
