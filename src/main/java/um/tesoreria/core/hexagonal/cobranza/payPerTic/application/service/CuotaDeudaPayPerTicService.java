package um.tesoreria.core.hexagonal.cobranza.payPerTic.application.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.model.CuotaDeudaPayPerTic;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.in.CuotaDeudaPayPerTicUseCase;
import um.tesoreria.core.hexagonal.cobranza.payPerTic.domain.ports.out.CuotaDeudaPayPerTicRepository;

import java.time.OffsetDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CuotaDeudaPayPerTicService implements CuotaDeudaPayPerTicUseCase {

    private final CuotaDeudaPayPerTicRepository repository;

    @Override
    public List<CuotaDeudaPayPerTic> findAllByVencimiento1Between(OffsetDateTime desde, OffsetDateTime hasta) {
        return repository.findAllByVencimiento1Between(desde, hasta);
    }

}
