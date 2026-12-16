package com.achat.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "bon_commande")
public class BonCommande {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false) private String numero;
    @Column(nullable = false) private Integer version = 1;
    @ManyToOne @JoinColumn(name = "fournisseur_id", nullable = false) private Fournisseur fournisseur;
    @ManyToOne @JoinColumn(name = "cree_par_id", nullable = false) private Utilisateur creePar;
    @Column(nullable = false) private String statut = "BROUILLON";
    @Column(name = "date_creation", nullable = false) private OffsetDateTime dateCreation = OffsetDateTime.now();
    @Column(name = "date_livraison_prevue") private LocalDate dateLivraisonPrevue;
    @Column(name = "echeance_paiement") private LocalDate echeancePaiement;
    @Column(name = "conditions_paiement") private String conditionsPaiement;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNumero() { return numero; }
    public void setNumero(String numero) { this.numero = numero; }
    public Integer getVersion() { return version; }
    public void setVersion(Integer version) { this.version = version; }
    public Fournisseur getFournisseur() { return fournisseur; }
    public void setFournisseur(Fournisseur fournisseur) { this.fournisseur = fournisseur; }
    public Utilisateur getCreePar() { return creePar; }
    public void setCreePar(Utilisateur creePar) { this.creePar = creePar; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public OffsetDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(OffsetDateTime dateCreation) { this.dateCreation = dateCreation; }
    public LocalDate getDateLivraisonPrevue() { return dateLivraisonPrevue; }
    public void setDateLivraisonPrevue(LocalDate dateLivraisonPrevue) { this.dateLivraisonPrevue = dateLivraisonPrevue; }
    public LocalDate getEcheancePaiement() { return echeancePaiement; }
    public void setEcheancePaiement(LocalDate echeancePaiement) { this.echeancePaiement = echeancePaiement; }
    public String getConditionsPaiement() { return conditionsPaiement; }
    public void setConditionsPaiement(String conditionsPaiement) { this.conditionsPaiement = conditionsPaiement; }
}
