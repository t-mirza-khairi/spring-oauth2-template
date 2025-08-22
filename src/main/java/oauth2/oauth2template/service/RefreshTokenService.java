package oauth2.oauth2template.service;

import lombok.RequiredArgsConstructor;
import oauth2.oauth2template.config.properties.JwtProperties;
import oauth2.oauth2template.exception.enums.ErrorCode;
import oauth2.oauth2template.exception.error.ApiException;
import oauth2.oauth2template.model.entity.RefreshToken;
import oauth2.oauth2template.model.entity.User;
import oauth2.oauth2template.model.response.AuthResponse;
import oauth2.oauth2template.repository.RefreshTokenRepository;
import oauth2.oauth2template.security.util.JwtService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final JwtProperties jwtProperties;
    private final JwtService jwtService;

    @Transactional
    public String generateNewRefreshToken(User user){
        refreshTokenRepository.deleteByUser(user);

        var rawToken = UUID.randomUUID().toString();
        var hashedToken = hashToken(rawToken);

        var refreshToken = RefreshToken.builder()
            .user(user)
            .token(hashedToken)
            .expiryDate(Instant.now().plus(jwtProperties.refreshTokenExpiration()))
            .build();

        refreshTokenRepository.save(refreshToken);
        return rawToken;
    }

    @Transactional
    public AuthResponse rotate(String oldRawToken) {
        var oldHashedToken = hashToken(oldRawToken);
        var tokenEntity = refreshTokenRepository.findByToken(oldHashedToken)
            .orElseThrow(() -> new ApiException(ErrorCode.TOKEN_EXPIRED, "Refresh token not found or already used. Please sign in again."));

        verifyExpiration(tokenEntity);
        var user = tokenEntity.getUser();

        refreshTokenRepository.delete(tokenEntity);

        var newAccessToken = jwtService.generateToken(user);
        var newRefreshToken = generateNewRefreshToken(user);

        return AuthResponse.builder()
            .accessToken(newAccessToken)
            .refreshToken(newRefreshToken)
            .build();
    }

    private void verifyExpiration(RefreshToken token) {
        if(token.getExpiryDate().isBefore(Instant.now())) {
            refreshTokenRepository.delete(token);
            throw new ApiException(ErrorCode.TOKEN_EXPIRED, "Refresh token was expired. Please sign in again.");
        }
    }

    private String hashToken(String rawToken){
        try {
            var disgest = MessageDigest.getInstance("SHA-256");
            var hash = disgest.digest(rawToken.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("Fatal error: Could not find SHA-256 algorithm", e);
        }
    }
}
