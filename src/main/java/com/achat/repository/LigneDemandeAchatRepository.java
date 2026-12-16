package com.achat.repository;

import com.achat.model.LigneDemandeAchat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LigneDemandeAchatRepository extends JpaRepository<LigneDemandeAchat, Long> {
    List<LigneDemandeAchat> findByDemandeAchatId(Long demandeAchatId);
}
