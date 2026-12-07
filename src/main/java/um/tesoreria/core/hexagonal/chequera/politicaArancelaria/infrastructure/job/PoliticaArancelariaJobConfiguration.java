package um.tesoreria.core.hexagonal.chequera.politicaArancelaria.infrastructure.job;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/** Ejecutor dedicado: el {@code @Scheduled} sólo reclama y despacha. */
@Configuration
public class PoliticaArancelariaJobConfiguration {

    @Bean(name = "politicaArancelariaJobExecutor")
    public TaskExecutor politicaArancelariaJobExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(1);
        executor.setQueueCapacity(4);
        executor.setThreadNamePrefix("politica-arancelaria-job-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }
}
