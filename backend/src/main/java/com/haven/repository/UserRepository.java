package com.haven.repository;

import com.haven.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByUsername(String username);

    Optional<User> findByOauthProviderAndOauthProviderId(String provider, String providerId);

    boolean existsByEmail(String email);

    boolean existsByUsername(String username);
}
