package org.example.eventpro_billetterie.Repository;

import org.example.eventpro_billetterie.Entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<User, UUID> {

    boolean existsByEmail(String email);

    Optional<User> findByKeycloakId(String keycloakId);
}
