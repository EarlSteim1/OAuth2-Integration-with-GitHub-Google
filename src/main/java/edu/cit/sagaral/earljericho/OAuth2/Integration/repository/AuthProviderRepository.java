package edu.cit.sagaral.earljericho.OAuth2.Integration.repository;

import edu.cit.sagaral.earljericho.OAuth2.Integration.model.AuthProvider;
import edu.cit.sagaral.earljericho.OAuth2.Integration.model.Provider;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthProviderRepository extends JpaRepository<AuthProvider, Long> {
    Optional<AuthProvider> findByProviderAndProviderUserId(Provider provider, String providerUserId);
}

