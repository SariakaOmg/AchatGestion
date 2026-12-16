package com.achat.model;

import jakarta.persistence.*;

@Entity
@Table(name = "service")
public class ServiceDept {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    @Column(name = "centre_de_cout", nullable = false)
    private String centreDeCout;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getCentreDeCout() { return centreDeCout; }
    public void setCentreDeCout(String centreDeCout) { this.centreDeCout = centreDeCout; }
}
