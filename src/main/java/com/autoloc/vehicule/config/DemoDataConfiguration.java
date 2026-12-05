package com.autoloc.vehicule.config;

import com.autoloc.vehicule.model.Agence;
import com.autoloc.vehicule.model.CategorieVehicule;
import com.autoloc.vehicule.model.Client;
import com.autoloc.vehicule.model.Equipement;
import com.autoloc.vehicule.model.Maintenance;
import com.autoloc.vehicule.model.Reservation;
import com.autoloc.vehicule.model.StatutVehicule;
import com.autoloc.vehicule.model.Vehicule;
import com.autoloc.vehicule.repository.AgenceRepository;
import com.autoloc.vehicule.repository.ClientRepository;
import com.autoloc.vehicule.repository.EquipementRepository;
import com.autoloc.vehicule.repository.MaintenanceRepository;
import com.autoloc.vehicule.repository.ReservationRepository;
import com.autoloc.vehicule.repository.VehiculeRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Configuration
@ConditionalOnProperty(name = "app.demo-data.enabled", havingValue = "true")
public class DemoDataConfiguration {

    @Bean
    CommandLineRunner loadDemoData(AgenceRepository agences,
                                   EquipementRepository equipements,
                                   ClientRepository clients,
                                   VehiculeRepository vehicules,
                                   ReservationRepository reservations,
                                   MaintenanceRepository maintenances) {
        return args -> {
            if (vehicules.count() > 0) {
                return;
            }

            Agence tunis = agences.save(new Agence("AutoLoc Tunis Centre", "Tunis"));
            Agence sousse = agences.save(new Agence("AutoLoc Sousse", "Sousse"));
            Equipement climatisation = equipements.save(new Equipement("Climatisation"));
            Equipement gps = equipements.save(new Equipement("GPS"));
            Equipement camera = equipements.save(new Equipement("Caméra de recul"));
            Client client = clients.save(new Client("Client Démo"));

            Vehicule clio = vehicle("120TU1001", "Renault", "Clio", CategorieVehicule.CITADINE,
                    "45.00", StatutVehicule.DISPONIBLE);
            clio.setAgence(tunis);
            clio.addEquipement(climatisation);
            clio.addEquipement(gps);

            Vehicule corolla = vehicle("120TU1002", "Toyota", "Corolla", CategorieVehicule.BERLINE,
                    "65.00", StatutVehicule.LOUE);
            corolla.setAgence(tunis);
            corolla.addEquipement(climatisation);

            Vehicule duster = vehicle("120TU1003", "Dacia", "Duster", CategorieVehicule.SUV,
                    "80.00", StatutVehicule.DISPONIBLE);
            duster.setAgence(sousse);
            duster.addEquipement(climatisation);
            duster.addEquipement(gps);
            duster.addEquipement(camera);

            vehicules.saveAll(List.of(clio, corolla, duster));

            LocalDate today = LocalDate.now();
            reservations.save(new Reservation(clio, client, today.minusDays(10), today.minusDays(8)));
            maintenances.save(new Maintenance(duster, today.minusDays(1), today.plusDays(1)));
        };
    }

    private Vehicule vehicle(String registration, String make, String model, CategorieVehicule category,
                             String dailyRate, StatutVehicule status) {
        return new Vehicule(registration, make, model, category, new BigDecimal(dailyRate), status);
    }
}
