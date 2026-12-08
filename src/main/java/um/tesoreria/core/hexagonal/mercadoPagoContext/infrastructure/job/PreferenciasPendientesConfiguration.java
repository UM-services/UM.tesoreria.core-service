package um.tesoreria.core.hexagonal.mercadoPagoContext.infrastructure.job;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.TaskExecutor;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/** Ejecutor dedicado del barrido de preferencias: el {@code @Scheduled} sólo despacha. */
@Configuration
public class PreferenciasPendientesConfiguration {

    @Bean(name = "preferenciasSweepExecutor")
    public TaskExecutor preferenciasSweepExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(1);
        executor.setMaxPoolSize(1);
        executor.setQueueCapacity(1);
        executor.setThreadNamePrefix("preferencias-sweep-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        executor.initialize();
        return executor;
    }

}
