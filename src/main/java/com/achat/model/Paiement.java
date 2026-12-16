package com.achat.model;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="paiement")
public class Paiement {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name="date_paiement", nullable=false) private LocalDate datePaiement = LocalDate.now();
    @Column(nullable=false) private Long montant;
    @Column(nullable=false) private String mode;
    private String reference;
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public LocalDate getDatePaiement(){return datePaiement;} public void setDatePaiement(LocalDate d){this.datePaiement=d;}
    public Long getMontant(){return montant;} public void setMontant(Long m){this.montant=m;}
    public String getMode(){return mode;} public void setMode(String m){this.mode=m;}
    public String getReference(){return reference;} public void setReference(String r){this.reference=r;}
}
