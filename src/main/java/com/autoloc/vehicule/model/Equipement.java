package com.autoloc.vehicule.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "equipements")
public class Equipement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String libelle;

    @ManyToMany(mappedBy = "equipements")
    private List<Vehicule> vehicules = new ArrayList<>();

    protected Equipement() {
    }

    public Equipement(String libelle) {
        this.libelle = libelle;
    }

    public Long getId() { return id; }
    public String getLibelle() { return libelle; }
    public List<Vehicule> getVehicules() { return vehicules; }
}
