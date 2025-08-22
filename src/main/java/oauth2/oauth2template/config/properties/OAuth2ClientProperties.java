package oauth2.oauth2template.config.properties;

import jakarta.validation.constraints.NotBlank;
import jdk.jfr.StackTrace;
import lombok.Builder;
import org.hibernate.annotations.Struct;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Builder
@Validated
@ConfigurationProperties(prefix = "google-oauth.oauth2")
public record OAuth2ClientProperties(
    @NotBlank
    String frontendRedirectUrl,
    @NotBlank
    String frontendErrorUrl
) {
}
