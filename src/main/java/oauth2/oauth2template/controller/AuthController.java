package oauth2.oauth2template.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import oauth2.oauth2template.model.request.TokenRefreshRequest;
import oauth2.oauth2template.model.response.AuthResponse;
import oauth2.oauth2template.service.RefreshTokenService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RefreshTokenService refreshTokenService;

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refreshTokenAuthentication(
        @Valid @RequestBody TokenRefreshRequest request
    ){
        return ResponseEntity.ok(refreshTokenService.rotate(request.refreshToken()));
    }
}
