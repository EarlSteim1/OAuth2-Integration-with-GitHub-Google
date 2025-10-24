package edu.cit.sagaral.earljericho.OAuth2.Integration.service;

import edu.cit.sagaral.earljericho.OAuth2.Integration.model.*;
import edu.cit.sagaral.earljericho.OAuth2.Integration.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.userinfo.*;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.core.user.*;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

@Service
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final UserRepository userRepository;
    private final AuthProviderRepository authProviderRepository;
    private final OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate = new DefaultOAuth2UserService();

    @Autowired
    public CustomOAuth2UserService(UserRepository userRepository, AuthProviderRepository authProviderRepository) {
        this.userRepository = userRepository;
        this.authProviderRepository = authProviderRepository;
    }

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User oauthUser = delegate.loadUser(request);
        String registrationId = request.getClientRegistration().getRegistrationId();
        Provider provider = registrationId.equalsIgnoreCase("google") ? Provider.GOOGLE : Provider.GITHUB;

        Map<String, Object> attributes = oauthUser.getAttributes();
        String providerUserId = getProviderUserId(attributes, registrationId);
        String email = getEmail(attributes, registrationId);
        String name = getName(attributes, registrationId);
        String avatar = getAvatar(attributes, registrationId);

        // Check existing provider
        Optional<AuthProvider> existingAuth = authProviderRepository.findByProviderAndProviderUserId(provider, providerUserId);
        User user;
        if (existingAuth.isPresent()) {
            user = existingAuth.get().getUser();
            user.setDisplayName(name);
            user.setAvatarUrl(avatar);
            userRepository.save(user);
        } else {
            user = userRepository.findByEmail(email).orElseGet(() -> {
                User newUser = new User();
                newUser.setEmail(email);
                newUser.setDisplayName(name);
                newUser.setAvatarUrl(avatar);
                return userRepository.save(newUser);
            });

            AuthProvider auth = new AuthProvider();
            auth.setUser(user);
            auth.setProvider(provider);
            auth.setProviderUserId(providerUserId);
            auth.setProviderEmail(email);
            authProviderRepository.save(auth);
        }

        Map<String, Object> principalAttrs = new HashMap<>(attributes);
        principalAttrs.put("localUserId", user.getId());
        principalAttrs.put("email", user.getEmail());

        return new DefaultOAuth2User(
                Collections.singleton(new SimpleGrantedAuthority("ROLE_USER")),
                principalAttrs,
                "email"
        );
    }

    private String getProviderUserId(Map<String, Object> attr, String reg) {
        return reg.equals("google") ? (String) attr.get("sub") : String.valueOf(attr.get("id"));
    }

    private String getEmail(Map<String, Object> attr, String reg) {
        return (String) attr.get("email");
    }

    private String getName(Map<String, Object> attr, String reg) {
        return reg.equals("google") ? (String) attr.get("name") : (String) attr.getOrDefault("login", "GitHubUser");
    }

    private String getAvatar(Map<String, Object> attr, String reg) {
        return reg.equals("google") ? (String) attr.get("picture") : (String) attr.get("avatar_url");
    }
}

