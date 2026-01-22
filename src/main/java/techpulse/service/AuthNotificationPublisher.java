package techpulse.service;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import techpulse.config.RabbitMQConfig;
import techpulse.dto.AuthNotificationEvent;

@Service
@RequiredArgsConstructor
public class AuthNotificationPublisher {

    private final RabbitTemplate rabbitTemplate;

    public void publish(AuthNotificationEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                event
        );
    }

}
