package oauth2.oauth2template.model.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record TokenRefreshRequest(
    @NotBlank(message = "Refresh Token cannot be blank")
    String refreshToken
) {
}
