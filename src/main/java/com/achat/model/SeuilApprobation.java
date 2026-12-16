package com.achat.model;

import jakarta.persistence.*;

@Entity
@Table(name = "seuil_approbation")
public class SeuilApprobation {
    @Id
    @Column(name = "montant_min")
    private Long montantMin;

    @Column(nullable = false)
    private String role;

    public Long getMontantMin() { return montantMin; }
    public void setMontantMin(Long montantMin) { this.montantMin = montantMin; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
