package com.achat.repository;

import com.achat.model.DemandeAchat;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DemandeAchatRepository extends JpaRepository<DemandeAchat, Long> {
}
