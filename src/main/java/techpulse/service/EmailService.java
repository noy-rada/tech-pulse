package techpulse.service;

import lombok.RequiredArgsConstructor;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import techpulse.dto.AuthNotificationEvent;
import techpulse.enums.AuthEventType;

import static techpulse.enums.AuthEventType.*;

@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    public void sendAuthNotification(AuthNotificationEvent event) {

        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(event.getEmail());
        message.setSubject(buildSubject(event.getEventType()));
        message.setText(buildBody(event));

    }

    private String buildSubject(AuthEventType type) {
        return switch (type) {
            case REGISTER -> "Welcome to Tech Pulse!";
            case LOGIN -> "New Login Detected";
            case LOGOUT -> "Logout Notification";
        };
    }

    private String buildBody(AuthNotificationEvent event) {
        return """
            Hello,

            Event: %s
            Time: %s
            IP Address: %s
            Device: %s

            If this was not you, please secure your account immediately.
            """.formatted(
                event.getEventType(),
                event.getOccurredAt(),
                event.getIpAddress(),
                event.getUserAgent()
        );
    }


}
