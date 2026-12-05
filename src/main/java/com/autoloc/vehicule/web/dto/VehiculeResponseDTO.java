package com.autoloc.vehicule.web.dto;

import com.autoloc.vehicule.model.CategorieVehicule;
import com.autoloc.vehicule.model.StatutVehicule;

import java.math.BigDecimal;
import java.util.List;

public record VehiculeResponseDTO(
        Long id,
        String immatriculation,
        String marque,
        String modele,
        CategorieVehicule categorie,
        BigDecimal tarifJournalier,
        StatutVehicule statut,
        String agenceNom,
        List<String> equipements
) {
}
