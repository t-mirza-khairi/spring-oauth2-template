package oauth2.oauth2template.security.config;

import lombok.RequiredArgsConstructor;
import oauth2.oauth2template.security.filter.JwtAuthenticationFilter;
import oauth2.oauth2template.security.handler.OnFailureHandler;
import oauth2.oauth2template.security.handler.OnSuccessHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final OnSuccessHandler onSuccessHandler;
    private final OnFailureHandler onFailureHandler;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(
                    "/login/oauth2/**",
                    "/oauth2/**",
                    "/api/v1/auth/**")
                .permitAll()
                .anyRequest()
                .authenticated()
            )
            .oauth2Login(oauth2 -> oauth2
                .successHandler(this.onSuccessHandler)
                .failureHandler(this.onFailureHandler)
            )
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
            .build();
    }
}
