package oauth2.oauth2template.config.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Value;
import org.hibernate.annotations.NotFound;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;
import java.time.Instant;

@ConfigurationProperties(prefix = "google-oauth.jwt")
@Builder
@Validated
public record JwtProperties(
    @NotBlank
    String secretKey,
    @NotBlank
    String issuer,
    @NotNull
    Duration expiration,
    @NotNull
    Duration refreshTokenExpiration
) {
}
