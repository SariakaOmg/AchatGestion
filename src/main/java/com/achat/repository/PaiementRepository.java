package com.achat.repository;
import com.achat.model.Paiement;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PaiementRepository extends JpaRepository<Paiement, Long> {}
