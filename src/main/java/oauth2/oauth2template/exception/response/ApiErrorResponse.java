package oauth2.oauth2template.exception.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

import java.util.List;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorResponse(
    String status,
    ErrorPayload error
) {
    @Builder
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record ErrorPayload(
        String code,
        String message,
        List<ApiErrorDetail> details
    ) {
    }
}
