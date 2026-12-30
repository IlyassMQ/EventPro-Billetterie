package org.example.eventpro_billetterie.Repository;

import org.example.eventpro_billetterie.Entity.Client;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ClientRepository extends JpaRepository<Client, UUID> {
}
