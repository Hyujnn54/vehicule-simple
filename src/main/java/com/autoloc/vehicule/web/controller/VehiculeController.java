package com.autoloc.vehicule.web.controller;

import com.autoloc.vehicule.model.CategorieVehicule;
import com.autoloc.vehicule.model.StatutVehicule;
import com.autoloc.vehicule.service.VehiculeService;
import com.autoloc.vehicule.web.dto.NbVehiculesAgenceDTO;
import com.autoloc.vehicule.web.dto.VehiculeRequestDTO;
import com.autoloc.vehicule.web.dto.VehiculeResponseDTO;
import com.autoloc.vehicule.web.dto.VehiculeResumeDTO;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/vehicules")
public class VehiculeController {

    private final VehiculeService vehiculeService;

    public VehiculeController(VehiculeService vehiculeService) {
        this.vehiculeService = vehiculeService;
    }

    @GetMapping
    public List<VehiculeResumeDTO> findAll() {
        return vehiculeService.findAll();
    }

    @GetMapping("/{id}")
    public VehiculeResponseDTO findById(@PathVariable Long id) {
        return vehiculeService.findById(id);
    }

    @PostMapping
    public ResponseEntity<VehiculeResponseDTO> create(@Valid @RequestBody VehiculeRequestDTO dto) {
        VehiculeResponseDTO created = vehiculeService.create(dto);
        return ResponseEntity.created(URI.create("/api/vehicules/" + created.id())).body(created);
    }

    @GetMapping("/recherche/marque/{marque}")
    public List<VehiculeResumeDTO> findByMarque(@PathVariable String marque) {
        return vehiculeService.findByMarque(marque);
    }

    @GetMapping("/recherche/categorie/{categorie}/statut/{statut}")
    public List<VehiculeResumeDTO> findByCategorieAndStatut(
            @PathVariable CategorieVehicule categorie, @PathVariable StatutVehicule statut) {
        return vehiculeService.findByCategorieAndStatut(categorie, statut);
    }

    @GetMapping("/recherche/tarif/{min}/{max}")
    public List<VehiculeResumeDTO> findByTarif(@PathVariable BigDecimal min, @PathVariable BigDecimal max) {
        return vehiculeService.findByTarifBetween(min, max);
    }

    @GetMapping("/recherche/modele/{motCle}")
    public List<VehiculeResumeDTO> findByModele(@PathVariable String motCle) {
        return vehiculeService.findByModeleContaining(motCle);
    }

    @GetMapping("/recherche/categories/{categories}")
    public List<VehiculeResumeDTO> findByCategories(@PathVariable String categories) {
        List<CategorieVehicule> parsed = Arrays.stream(categories.split(","))
                .map(String::trim)
                .map(CategorieVehicule::valueOf)
                .toList();
        return vehiculeService.findByCategories(parsed);
    }

    @GetMapping("/recherche/immatriculation/{immatriculation}/existe")
    public boolean existsByImmatriculation(@PathVariable String immatriculation) {
        return vehiculeService.existsByImmatriculation(immatriculation);
    }

    @GetMapping("/recherche/statut/{statut}/count")
    public long countByStatut(@PathVariable StatutVehicule statut) {
        return vehiculeService.countByStatut(statut);
    }

    @GetMapping("/recherche/tarif/moins-chers")
    public List<VehiculeResumeDTO> findTopThreeCheapest() {
        return vehiculeService.findTopThreeCheapest();
    }

    @GetMapping("/recherche/agence/{agenceId}")
    public List<VehiculeResumeDTO> findByAgence(@PathVariable Long agenceId) {
        return vehiculeService.findByAgence(agenceId);
    }

    @GetMapping("/recherche/sans-agence")
    public List<VehiculeResumeDTO> findWithoutAgence() {
        return vehiculeService.findWithoutAgence();
    }

    @GetMapping("/ville/{ville}")
    public List<VehiculeResumeDTO> findByVilleAgence(@PathVariable String ville) {
        return vehiculeService.findByVilleAgence(ville);
    }

    @GetMapping("/equipement/{libelle}")
    public List<VehiculeResumeDTO> findByEquipement(@PathVariable String libelle) {
        return vehiculeService.findByEquipement(libelle);
    }

    @GetMapping("/equipements/minimum/{n}")
    public List<VehiculeResumeDTO> findWithAtLeastNEquipements(@PathVariable long n) {
        return vehiculeService.findWithAtLeastNEquipements(n);
    }

    @GetMapping("/client/{clientId}/reservations")
    public List<VehiculeResumeDTO> findReservedByClient(@PathVariable Long clientId) {
        return vehiculeService.findReservedByClient(clientId);
    }

    @GetMapping("/sans-reservation")
    public List<VehiculeResumeDTO> findNeverReserved() {
        return vehiculeService.findNeverReserved();
    }

    @GetMapping("/maintenance/{date}")
    public List<VehiculeResumeDTO> findInMaintenanceOn(@PathVariable LocalDate date) {
        return vehiculeService.findInMaintenanceOn(date);
    }

    @GetMapping("/agences/statistiques")
    public List<NbVehiculesAgenceDTO> countByAgence() {
        return vehiculeService.countByAgence();
    }
}
