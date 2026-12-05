package com.autoloc.vehicule.repository;

import com.autoloc.vehicule.model.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {
}
