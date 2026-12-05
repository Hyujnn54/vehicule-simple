package com.autoloc.vehicule.repository;

import com.autoloc.vehicule.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientRepository extends JpaRepository<Client, Long> {
}
