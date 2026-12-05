package com.autoloc.vehicule.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "agence")
public class Agence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_agence")
    private Long id;

    private String nom;
    private String ville;

    @OneToMany(mappedBy = "agence")
    private List<Vehicule> vehicules = new ArrayList<>();

    protected Agence() {
    }

    public Agence(String nom, String ville) {
        this.nom = nom;
        this.ville = ville;
    }

    public void addVehicule(Vehicule vehicule) {
        vehicule.setAgence(this);
    }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getVille() { return ville; }
    public List<Vehicule> getVehicules() { return vehicules; }
}
