package techpulse.service.auth;

import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;
import techpulse.domain.UserToken;
import techpulse.dto.AuthNotificationEvent;
import techpulse.dto.login.LoginRequest;
import techpulse.dto.login.LoginResponse;
import techpulse.enums.AuthEventType;
import techpulse.repository.UserTokenRepository;
import techpulse.security.JwtUtil;
import techpulse.service.AuthNotificationPublisher;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final TokenBlacklistService tokenBlacklistService;
    private final UserTokenRepository tokenRepository;

    private final AuthNotificationPublisher authNotificationPublisher;

    /**
     * Authenticate the user and generate JWT token
     */
    public LoginResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        try {
            // Authenticate using email
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getEmail(),
                            request.getPassword()
                    )
            );

            // Generate token using email
            String token = jwtUtil.generateToken(request.getEmail());
            Date issuedAt = new Date();
            Date expiresAt = new Date(issuedAt.getTime() + jwtUtil.getExpirationMs());

            // Save token in DB
            UserToken userToken = UserToken.builder()
                    .token(token)
                    .username(request.getEmail()) // use email here
                    .issuedAt(String.valueOf(issuedAt))
                    .expiresAt(expiresAt)
                    .revoked(false)
                    .build();

            tokenRepository.save(userToken);

            // Publish LOGIN notification event
            AuthNotificationEvent event = AuthNotificationEvent.builder()
                    .eventId(UUID.randomUUID())
                    .email(request.getEmail())
                    .eventType(AuthEventType.LOGIN)
                    .occurredAt(LocalDateTime.now())
                    .ipAddress(httpRequest.getRemoteAddr())
                    .userAgent(httpRequest.getHeader("User-Agent"))
                    .build();

            authNotificationPublisher.publish(event);

            return new LoginResponse(request.getEmail(), token, expiresAt);

        } catch (AuthenticationException e) {
            throw new RuntimeException("Invalid username or password");
        }
    }

    /**
     * Logout user by blacklisting token
     */
    public void logout(String token) {
        tokenRepository.findByToken(token).ifPresent(userToken -> {
            userToken.setRevoked(true);
            tokenRepository.save(userToken);
        });
    }

    public boolean isTokenValid(String token) {
        return tokenRepository.findByToken(token)
                .map(userToken -> !userToken.isRevoked() &&
                        userToken.getExpiresAt().after(new Date()))
                .orElse(false);
    }


}
