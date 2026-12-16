package com.achat.repository;
import com.achat.model.Facture;
import org.springframework.data.jpa.repository.JpaRepository;
public interface FactureRepository extends JpaRepository<Facture, Long> {}
