package um.tesoreria.core.hexagonal.comprobante.domain.model;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComprobanteAfip {

    private Integer comprobanteAfipId;
    @Builder.Default
    private String nombre = "";
    @Builder.Default
    private String label = "";

}
