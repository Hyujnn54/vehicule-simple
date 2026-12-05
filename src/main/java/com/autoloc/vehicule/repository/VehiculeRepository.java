package com.autoloc.vehicule.repository;

import com.autoloc.vehicule.model.CategorieVehicule;
import com.autoloc.vehicule.model.StatutVehicule;
import com.autoloc.vehicule.model.Vehicule;
import com.autoloc.vehicule.web.dto.NbVehiculesAgenceDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    List<Vehicule> findByMarqueIgnoreCase(String marque);

    List<Vehicule> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut);

    List<Vehicule> findByTarifJournalierBetweenOrderByTarifJournalierAsc(BigDecimal min, BigDecimal max);

    List<Vehicule> findByModeleContainingIgnoreCase(String motCle);

    List<Vehicule> findByCategorieIn(List<CategorieVehicule> categories);

    boolean existsByImmatriculationIgnoreCase(String immatriculation);

    long countByStatut(StatutVehicule statut);

    List<Vehicule> findTop3ByOrderByTarifJournalierAsc();

    List<Vehicule> findByAgence_Id(Long agenceId);

    List<Vehicule> findByAgenceIsNull();

    @Query("SELECT v FROM Vehicule v JOIN v.agence a WHERE LOWER(a.ville) = LOWER(:ville)")
    List<Vehicule> findByVilleAgence(@Param("ville") String ville);

    @Query("SELECT DISTINCT v FROM Vehicule v JOIN v.equipements e WHERE LOWER(e.libelle) = LOWER(:libelle)")
    List<Vehicule> findByEquipement(@Param("libelle") String libelle);

    @Query("""
            SELECT v FROM Vehicule v JOIN v.equipements e
            GROUP BY v
            HAVING COUNT(DISTINCT e.id) >= :n
            """)
    List<Vehicule> findAvecAuMoinsNEquipements(@Param("n") long n);

    @Query("""
            SELECT DISTINCT v FROM Vehicule v JOIN v.reservations r
            JOIN r.client c WHERE c.id = :clientId
            """)
    List<Vehicule> findReservesParClient(@Param("clientId") Long clientId);

    @Query("SELECT v FROM Vehicule v LEFT JOIN v.reservations r WHERE r.id IS NULL")
    List<Vehicule> findJamaisReserves();

    @Query("""
            SELECT DISTINCT v FROM Vehicule v JOIN v.maintenances m
            WHERE :date BETWEEN m.dateDebut AND m.dateFin
            """)
    List<Vehicule> findEnMaintenanceLe(@Param("date") LocalDate date);

    @Query("""
            SELECT DISTINCT v FROM Vehicule v
            LEFT JOIN FETCH v.agence
            LEFT JOIN FETCH v.equipements
            WHERE v.id = :id
            """)
    Optional<Vehicule> findByIdAvecEquipements(@Param("id") Long id);

    @Query("""
            SELECT new com.autoloc.vehicule.web.dto.NbVehiculesAgenceDTO(a.nom, COUNT(v))
            FROM Agence a LEFT JOIN a.vehicules v
            GROUP BY a.id, a.nom
            """)
    List<NbVehiculesAgenceDTO> compterParAgence();
}
