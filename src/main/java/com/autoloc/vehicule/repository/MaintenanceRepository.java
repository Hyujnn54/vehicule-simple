package com.autoloc.vehicule.repository;

import com.autoloc.vehicule.model.Maintenance;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {
}
