package techpulse.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import techpulse.enums.AuthEventType;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthNotificationEvent implements Serializable {

    private UUID eventId;
    private String email;

    // Enums
    private AuthEventType eventType;

    private LocalDateTime occurredAt;
    private String ipAddress;
    private String userAgent;

}
