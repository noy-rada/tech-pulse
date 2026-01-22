package techpulse.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;

public class RabbitMQConfig {

    public static final String EXCHANGE = "rabbitmq.internal.exchange";
    public static final String QUEUE = "rabbitmq.notification.queue";
    public static final String ROUTING_KEY = "rabbitmq.internal.notification.routing-key";

    @Bean
    public DirectExchange exchange() {
        return new DirectExchange(EXCHANGE, true, false);
    }

    @Bean
    public Queue queue() {
        return QueueBuilder.durable(QUEUE).build();
    }

    @Bean
    public Binding binding() {
        return BindingBuilder
                .bind(queue())
                .to(exchange())
                .with(ROUTING_KEY);
    }
}
