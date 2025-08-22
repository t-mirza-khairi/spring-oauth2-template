package oauth2.oauth2template.service;

import lombok.RequiredArgsConstructor;
import oauth2.oauth2template.model.entity.User;
import oauth2.oauth2template.repository.UserRepository;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public User processOAuth2User(OAuth2User oAuth2User) {
        var email = oAuth2User.<String>getAttribute("email");
        var name = oAuth2User.<String>getAttribute("name");
        var avatarUrl = oAuth2User.<String>getAttribute("picture");
        var googleId = oAuth2User.<String>getAttribute("sub");

        return userRepository.findByEmail(email)
            .map(user -> {
                    user.setName(name);
                    user.setAvatarUrl(avatarUrl);
                    return userRepository.save(user);
                }
            ).orElseGet(() -> {
                var user = User.builder()
                    .name(name)
                    .email(email)
                    .googleId(googleId)
                    .avatarUrl(avatarUrl)
                    .build();
                return userRepository.save(user);
            });
    }
}
