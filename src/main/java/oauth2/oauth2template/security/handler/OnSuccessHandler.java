package oauth2.oauth2template.security.handler;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import oauth2.oauth2template.config.properties.OAuth2ClientProperties;
import oauth2.oauth2template.security.util.JwtService;
import oauth2.oauth2template.service.RefreshTokenService;
import oauth2.oauth2template.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;

@Component
@Slf4j
@RequiredArgsConstructor
public class OnSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final OAuth2ClientProperties oauth2ClientProperties;
    private final RefreshTokenService refreshTokenService;

    private final UserService userService;

    @Override
    @Transactional
    public void onAuthenticationSuccess(
        HttpServletRequest request,
        HttpServletResponse response,
        Authentication authentication
    ) throws IOException, ServletException {
        var oAuth2User = (OAuth2User) authentication.getPrincipal();
        var user = userService.processOAuth2User(oAuth2User);
        var accessToken = jwtService.generateToken(user);
        var refreshToken = refreshTokenService.generateNewRefreshToken(user);

        var targetUrl  = UriComponentsBuilder.fromUriString(oauth2ClientProperties.frontendErrorUrl())
            .queryParam("accessToken", accessToken)
            .queryParam("refreshToken", refreshToken)
            .build()
            .toUriString();

        getRedirectStrategy().sendRedirect(request, response, targetUrl);
    }
}
