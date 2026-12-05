package com.autoloc.vehicule.service;

import com.autoloc.vehicule.model.CategorieVehicule;
import com.autoloc.vehicule.model.StatutVehicule;
import com.autoloc.vehicule.web.dto.NbVehiculesAgenceDTO;
import com.autoloc.vehicule.web.dto.VehiculeRequestDTO;
import com.autoloc.vehicule.web.dto.VehiculeResponseDTO;
import com.autoloc.vehicule.web.dto.VehiculeResumeDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface VehiculeService {
    VehiculeResponseDTO findById(Long id);
    List<VehiculeResumeDTO> findAll();
    VehiculeResponseDTO create(VehiculeRequestDTO dto);
    List<VehiculeResumeDTO> findByMarque(String marque);
    List<VehiculeResumeDTO> findByCategorieAndStatut(CategorieVehicule categorie, StatutVehicule statut);
    List<VehiculeResumeDTO> findByTarifBetween(BigDecimal min, BigDecimal max);
    List<VehiculeResumeDTO> findByModeleContaining(String motCle);
    List<VehiculeResumeDTO> findByCategories(List<CategorieVehicule> categories);
    boolean existsByImmatriculation(String immatriculation);
    long countByStatut(StatutVehicule statut);
    List<VehiculeResumeDTO> findTopThreeCheapest();
    List<VehiculeResumeDTO> findByAgence(Long agenceId);
    List<VehiculeResumeDTO> findWithoutAgence();
    List<VehiculeResumeDTO> findByVilleAgence(String ville);
    List<VehiculeResumeDTO> findByEquipement(String libelle);
    List<VehiculeResumeDTO> findWithAtLeastNEquipements(long n);
    List<VehiculeResumeDTO> findReservedByClient(Long clientId);
    List<VehiculeResumeDTO> findNeverReserved();
    List<VehiculeResumeDTO> findInMaintenanceOn(LocalDate date);
    List<NbVehiculesAgenceDTO> countByAgence();
}
