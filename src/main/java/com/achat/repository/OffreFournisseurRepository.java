package com.achat.repository;

import com.achat.model.OffreFournisseur;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OffreFournisseurRepository extends JpaRepository<OffreFournisseur, Long> {
    List<OffreFournisseur> findByConsultationId(Long consultationId);
}
