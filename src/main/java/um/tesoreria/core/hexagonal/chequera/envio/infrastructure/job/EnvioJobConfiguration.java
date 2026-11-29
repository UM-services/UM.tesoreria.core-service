package um.tesoreria.core.hexagonal.chequera.envio.infrastructure.job;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * Ejecutor dedicado del envío masivo: el {@code @Scheduled} sólo reclama y despacha. Hasta dos
 * jobs de alcances distintos en paralelo; cada job procesa una fila a la vez.
 */
@Configuration
public class EnvioJobConfiguration {

    @Bean(name = "chequerasEnvioJobExecutor")
    public TaskExecutor chequerasEnvioJobExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(2);
        executor.setMaxPoolSize(2);
        executor.setQueueCapacity(8);
        executor.setThreadNamePrefix("chequeras-envio-job-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }
}
