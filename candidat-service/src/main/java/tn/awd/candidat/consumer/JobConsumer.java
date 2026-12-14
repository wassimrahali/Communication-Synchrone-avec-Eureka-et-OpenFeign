package tn.awd.candidat.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.awd.candidat.config.RabbitMQConfig;

@Service
public class JobConsumer {

    @RabbitListener(queues = RabbitMQConfig.JOB_QUEUE)
    public void recevoirNotification(String message) {
        System.out.println("===========================");
        System.out.println("    NOUVELLE NOTIFICATION  ");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");
    }
}
