package tn.awd.candidat.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String JOB_QUEUE = "jobQueue";

    // Queue durable : sa définition survit au redémarrage du broker.
    @Bean
    public Queue jobQueue() {
        return new Queue(JOB_QUEUE, true);
    }
}
