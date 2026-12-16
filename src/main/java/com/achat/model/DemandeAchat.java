package com.achat.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "demande_achat")
public class DemandeAchat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String numero;

    @ManyToOne
    @JoinColumn(name = "demandeur_id", nullable = false)
    private Utilisateur demandeur;

    @ManyToOne
    @JoinColumn(name = "service_id", nullable = false)
    private ServiceDept service;

    @Column(nullable = false)
    private String statut = "BROUILLON";

    @Column(name = "montant_total")
    private Long montantTotal;

    @Column(name = "date_creation", nullable = false)
    private OffsetDateTime dateCreation = OffsetDateTime.now();

    @OneToMany(mappedBy = "demandeAchat", cascade = CascadeType.ALL)
    private List<LigneDemandeAchat> lignes = new ArrayList<>();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }

    public Utilisateur getDemandeur() { return demandeur; }
    public void setDemandeur(Utilisateur demandeur) { this.demandeur = demandeur; }

    public ServiceDept getService() { return service; }
    public void setService(ServiceDept service) { this.service = service; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public Long getMontantTotal() { return montantTotal; }
    public void setMontantTotal(Long montantTotal) { this.montantTotal = montantTotal; }

    public OffsetDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(OffsetDateTime dateCreation) { this.dateCreation = dateCreation; }

    public List<LigneDemandeAchat> getLignes() { return lignes; }
    public void setLignes(List<LigneDemandeAchat> lignes) { this.lignes = lignes; }
}
