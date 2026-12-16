package com.achat.model;
import jakarta.persistence.*;
import java.time.LocalDate;
@Entity @Table(name="reception")
public class Reception {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @ManyToOne @JoinColumn(name="bc_id", nullable=false) private BonCommande bonCommande;
    @ManyToOne @JoinColumn(name="magasinier_id", nullable=false) private Utilisateur magasinier;
    @Column(name="numero_bl", nullable=false) private String numeroBl;
    @Column(name="date_reception", nullable=false) private LocalDate dateReception = LocalDate.now();
    @Column(nullable=false) private String statut = "BROUILLON";
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public BonCommande getBonCommande(){return bonCommande;} public void setBonCommande(BonCommande bonCommande){this.bonCommande=bonCommande;}
    public Utilisateur getMagasinier(){return magasinier;} public void setMagasinier(Utilisateur magasinier){this.magasinier=magasinier;}
    public String getNumeroBl(){return numeroBl;} public void setNumeroBl(String numeroBl){this.numeroBl=numeroBl;}
    public LocalDate getDateReception(){return dateReception;} public void setDateReception(LocalDate dateReception){this.dateReception=dateReception;}
    public String getStatut(){return statut;} public void setStatut(String statut){this.statut=statut;}
}
