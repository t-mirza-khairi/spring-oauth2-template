package oauth2.oauth2template.exception.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;

@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiErrorDetail(
    String field,
    String issue,
    Object rejectedValue
) {
    public ApiErrorDetail(String issue) {
        this(null, issue, null);
    }

    public ApiErrorDetail(String field, String issue) {
        this(field, issue, null);
    }
}
