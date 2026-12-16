package com.achat.model;

import jakarta.persistence.*;

@Entity
@Table(name = "fournisseur")
public class Fournisseur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(unique = true)
    private String nif;

    private String stat;

    private String contact;

    @Column(name = "conditions_paiement")
    private String conditionsPaiement;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getNif() { return nif; }
    public void setNif(String nif) { this.nif = nif; }

    public String getStat() { return stat; }
    public void setStat(String stat) { this.stat = stat; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getConditionsPaiement() { return conditionsPaiement; }
    public void setConditionsPaiement(String conditionsPaiement) { this.conditionsPaiement = conditionsPaiement; }
}
