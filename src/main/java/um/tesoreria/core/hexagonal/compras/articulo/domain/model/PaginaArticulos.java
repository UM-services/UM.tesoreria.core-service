package um.tesoreria.core.hexagonal.compras.articulo.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaginaArticulos {

    private List<Articulo> data;
    private long totalElements;
    private int totalPages;
    private int currentPage;
    private int pageSize;
}
