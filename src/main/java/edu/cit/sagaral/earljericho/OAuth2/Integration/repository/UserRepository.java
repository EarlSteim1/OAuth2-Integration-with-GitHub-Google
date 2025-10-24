package edu.cit.sagaral.earljericho.OAuth2.Integration.repository;

import edu.cit.sagaral.earljericho.OAuth2.Integration.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
}

