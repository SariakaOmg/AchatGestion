package com.achat.model;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="facture")
public class Facture {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne @JoinColumn(name="fournisseur_id", nullable=false) private Fournisseur fournisseur;
    @Column(name="numero_fournisseur", nullable=false) private String numeroFournisseur;
    @Column(name="date_facture", nullable=false) private LocalDate dateFacture;
    @Column(name="date_echeance", nullable=false) private LocalDate dateEcheance;
    @Column(name="total_ht", nullable=false) private Long totalHt = 0L;
    @Column(name="total_tva", nullable=false) private Long totalTva = 0L;
    @Column(name="total_ttc", nullable=false) private Long totalTtc = 0L;
    @Column(nullable=false) private String statut = "SAISIE";
    @ManyToOne @JoinColumn(name="saisie_par_id", nullable=false) private Utilisateur saisiePar;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Fournisseur getFournisseur(){return fournisseur;} public void setFournisseur(Fournisseur f){this.fournisseur=f;}
    public String getNumeroFournisseur(){return numeroFournisseur;} public void setNumeroFournisseur(String n){this.numeroFournisseur=n;}
    public LocalDate getDateFacture(){return dateFacture;} public void setDateFacture(LocalDate d){this.dateFacture=d;}
    public LocalDate getDateEcheance(){return dateEcheance;} public void setDateEcheance(LocalDate d){this.dateEcheance=d;}
    public Long getTotalHt(){return totalHt;} public void setTotalHt(Long v){this.totalHt=v;}
    public Long getTotalTva(){return totalTva;} public void setTotalTva(Long v){this.totalTva=v;}
    public Long getTotalTtc(){return totalTtc;} public void setTotalTtc(Long v){this.totalTtc=v;}
    public String getStatut(){return statut;} public void setStatut(String s){this.statut=s;}
    public Utilisateur getSaisiePar(){return saisiePar;} public void setSaisiePar(Utilisateur u){this.saisiePar=u;}
}
