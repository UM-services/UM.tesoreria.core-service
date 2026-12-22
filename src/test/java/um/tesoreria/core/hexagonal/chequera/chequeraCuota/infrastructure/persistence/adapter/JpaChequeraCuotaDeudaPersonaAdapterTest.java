package um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.adapter;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.model.ChequeraCuotaDeudaPersona;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.domain.ports.out.ChequeraCuotaRepository;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.entity.ChequeraCuotaEntity;
import um.tesoreria.core.hexagonal.chequera.chequeraCuota.infrastructure.persistence.repository.JpaChequeraCuotaRepository;
import um.tesoreria.core.hexagonal.chequera.producto.infrastructure.persistence.entity.ProductoEntity;
import um.tesoreria.core.hexagonal.chequera.producto.infrastructure.persistence.repository.JpaProductoRepository;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class JpaChequeraCuotaDeudaPersonaAdapterTest {

    @Autowired
    private ChequeraCuotaRepository chequeraCuotaRepository;
    @Autowired
    private JpaChequeraCuotaRepository jpaChequeraCuotaRepository;
    @Autowired
    private JpaProductoRepository productoRepository;

    @Test
    void proyectaSoloCamposNecesariosYNombreDeProducto() {
        productoRepository.saveAndFlush(ProductoEntity.builder()
                .productoId(9901).nombre("Arancel").build());

        OffsetDateTime vencimiento = OffsetDateTime.parse("2026-03-15T03:00:00Z");
        jpaChequeraCuotaRepository.saveAndFlush(ChequeraCuotaEntity.builder()
                .chequeraId(9901L)
                .facultadId(20).tipoChequeraId(2).chequeraSerieId(777L)
                .productoId(9901).alternativaId(1).cuotaId(1)
                .mes(3).anho(2026).vencimiento1(vencimiento)
                .importe1(new BigDecimal("100.00"))
                .pagado((byte) 0).baja((byte) 0).manual((byte) 0).compensada((byte) 0)
                .build());
        // No debe entrar en el resultado: distinta serie.
        jpaChequeraCuotaRepository.saveAndFlush(ChequeraCuotaEntity.builder()
                .chequeraId(9902L)
                .facultadId(20).tipoChequeraId(2).chequeraSerieId(778L)
                .productoId(9901).alternativaId(1).cuotaId(1)
                .mes(3).anho(2026).vencimiento1(vencimiento)
                .importe1(new BigDecimal("100.00"))
                .pagado((byte) 0).baja((byte) 0).manual((byte) 0).compensada((byte) 0)
                .build());

        List<ChequeraCuotaDeudaPersona> result =
                chequeraCuotaRepository.findCuotasDeudaPersonaByFacultadIdAndTipoChequeraIdAndChequeraSerieIds(
                        20, 2, List.of(777L));

        assertThat(result).singleElement().satisfies(cuota -> {
            assertThat(cuota.getFacultadId()).isEqualTo(20);
            assertThat(cuota.getTipoChequeraId()).isEqualTo(2);
            assertThat(cuota.getChequeraSerieId()).isEqualTo(777L);
            assertThat(cuota.getProductoId()).isEqualTo(9901);
            assertThat(cuota.getAlternativaId()).isEqualTo(1);
            assertThat(cuota.getCuotaId()).isEqualTo(1);
            assertThat(cuota.getMes()).isEqualTo(3);
            assertThat(cuota.getAnho()).isEqualTo(2026);
            assertThat(cuota.getVencimiento1()).isEqualTo(vencimiento);
            assertThat(cuota.getImporte1()).isEqualByComparingTo("100.00");
            assertThat(cuota.getPagado()).isZero();
            assertThat(cuota.getBaja()).isZero();
            assertThat(cuota.getCompensada()).isZero();
            assertThat(cuota.getProductoNombre()).isEqualTo("Arancel");
        });
    }
}
