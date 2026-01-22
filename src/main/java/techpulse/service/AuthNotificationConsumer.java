package techpulse.service;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import techpulse.config.RabbitMQConfig;
import techpulse.dto.AuthNotificationEvent;

@Service
@RequiredArgsConstructor
public class AuthNotificationConsumer {

    private final EmailService emailService;

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void consume(AuthNotificationEvent event) {
        emailService.sendAuthNotification(event);
    }

}
