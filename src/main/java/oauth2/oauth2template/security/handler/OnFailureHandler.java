package oauth2.oauth2template.security.handler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import oauth2.oauth2template.config.properties.OAuth2ClientProperties;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationFailureHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import javax.management.StandardEmitterMBean;
import java.io.IOException;

@Component
@Slf4j
@RequiredArgsConstructor
public class OnFailureHandler extends SimpleUrlAuthenticationFailureHandler {

    private final OAuth2ClientProperties oAuth2ClientProperties;

    @Override
    public void onAuthenticationFailure(
        HttpServletRequest request,
        HttpServletResponse response,
        AuthenticationException exception)
        throws IOException, ServletException {
        log.warn("OAuth2 Authentication failed: {}", exception.getMessage());

        String errorCode = "unknown_error";

        if (exception instanceof OAuth2AuthenticationException oauth2Exception) {
            errorCode = oauth2Exception.getError().getErrorCode();
        }

        var targetUrl = UriComponentsBuilder.fromUriString(oAuth2ClientProperties.frontendErrorUrl())
            .queryParam("error", errorCode)
            .build().toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
