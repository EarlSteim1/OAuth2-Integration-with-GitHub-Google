package edu.cit.sagaral.earljericho.OAuth2.Integration.controller;

import edu.cit.sagaral.earljericho.OAuth2.Integration.model.User;
import edu.cit.sagaral.earljericho.OAuth2.Integration.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
public class ProfileController {

    @Autowired
    private UserRepository userRepository;

    @GetMapping("/")
    public String home() {
        return "<h1>Welcome!</h1>"
                + "<a href='/oauth2/authorization/google'>Login with Google</a><br>"
                + "<a href='/oauth2/authorization/github'>Login with GitHub</a>";
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getProfile(OAuth2AuthenticationToken authToken) {
        if (authToken == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        Long id = ((Number) authToken.getPrincipal().getAttributes().get("localUserId")).longValue();
        return userRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/profile")
    public ResponseEntity<?> updateProfile(@RequestBody Map<String, Object> payload,
                                           OAuth2AuthenticationToken authToken) {
        if (authToken == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();

        Long id = ((Number) authToken.getPrincipal().getAttributes().get("localUserId")).longValue();
        Optional<User> optionalUser = userRepository.findById(id);
        if (optionalUser.isEmpty()) return ResponseEntity.notFound().build();

        User user = optionalUser.get();
        user.setDisplayName((String) payload.get("displayName"));
        user.setBio((String) payload.get("bio"));
        userRepository.save(user);

        return ResponseEntity.ok(Map.of("status", "updated"));
    }
}
