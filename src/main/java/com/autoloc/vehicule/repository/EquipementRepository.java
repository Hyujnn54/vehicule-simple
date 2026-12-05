package com.autoloc.vehicule.repository;

import com.autoloc.vehicule.model.Equipement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipementRepository extends JpaRepository<Equipement, Long> {
}
