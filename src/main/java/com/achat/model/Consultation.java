package com.achat.model;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "consultation")
public class Consultation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "ligne_da_id", nullable = false)
    private LigneDemandeAchat ligneDemandeAchat;

    @ManyToOne
    @JoinColumn(name = "acheteur_id", nullable = false)
    private Utilisateur acheteur;

    @Column(nullable = false)
    private String statut = "OUVERTE";

    @Column(name = "motif_derogation")
    private String motifDerogation;

    @ManyToOne
    @JoinColumn(name = "fournisseur_retenu_id")
    private Fournisseur fournisseurRetenu;

    @ManyToOne
    @JoinColumn(name = "choisi_par_id")
    private Utilisateur choisiPar;

    @Column(name = "date_choix")
    private OffsetDateTime dateChoix;

    @Column(name = "justification_choix")
    private String justificationChoix;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LigneDemandeAchat getLigneDemandeAchat() { return ligneDemandeAchat; }
    public void setLigneDemandeAchat(LigneDemandeAchat ligneDemandeAchat) { this.ligneDemandeAchat = ligneDemandeAchat; }
    public Utilisateur getAcheteur() { return acheteur; }
    public void setAcheteur(Utilisateur acheteur) { this.acheteur = acheteur; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public String getMotifDerogation() { return motifDerogation; }
    public void setMotifDerogation(String motifDerogation) { this.motifDerogation = motifDerogation; }
    public Fournisseur getFournisseurRetenu() { return fournisseurRetenu; }
    public void setFournisseurRetenu(Fournisseur fournisseurRetenu) { this.fournisseurRetenu = fournisseurRetenu; }
    public Utilisateur getChoisiPar() { return choisiPar; }
    public void setChoisiPar(Utilisateur choisiPar) { this.choisiPar = choisiPar; }
    public OffsetDateTime getDateChoix() { return dateChoix; }
    public void setDateChoix(OffsetDateTime dateChoix) { this.dateChoix = dateChoix; }
    public String getJustificationChoix() { return justificationChoix; }
    public void setJustificationChoix(String justificationChoix) { this.justificationChoix = justificationChoix; }
}
