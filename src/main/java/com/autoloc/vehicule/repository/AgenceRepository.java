package com.autoloc.vehicule.repository;

import com.autoloc.vehicule.model.Agence;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AgenceRepository extends JpaRepository<Agence, Long> {
}
