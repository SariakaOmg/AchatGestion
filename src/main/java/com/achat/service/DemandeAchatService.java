package com.achat.service;

import com.achat.model.DemandeAchat;
import com.achat.model.LigneDemandeAchat;
import com.achat.repository.DemandeAchatRepository;
import com.achat.repository.LigneDemandeAchatRepository;
import com.achat.repository.ServiceDeptRepository;
import com.achat.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.List;

@Service
public class DemandeAchatService {

    private final DemandeAchatRepository demandeAchatRepository;
    private final LigneDemandeAchatRepository ligneRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ServiceDeptRepository serviceDeptRepository;

    public DemandeAchatService(DemandeAchatRepository demandeAchatRepository,
                               LigneDemandeAchatRepository ligneRepository,
                               UtilisateurRepository utilisateurRepository,
                               ServiceDeptRepository serviceDeptRepository) {
        this.demandeAchatRepository = demandeAchatRepository;
        this.ligneRepository = ligneRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.serviceDeptRepository = serviceDeptRepository;
    }

    public List<DemandeAchat> getAll() {
        return demandeAchatRepository.findAll();
    }

    public DemandeAchat getById(Long id) {
        return demandeAchatRepository.findById(id).orElse(null);
    }

    public DemandeAchat creerBrouillon(Long demandeurId, Long serviceId) {
        DemandeAchat da = new DemandeAchat();
        da.setNumero(genererNumero());
        da.setDemandeur(utilisateurRepository.findById(demandeurId).orElse(null));
        da.setService(serviceDeptRepository.findById(serviceId).orElse(null));
        da.setStatut("BROUILLON");
        da.setDateCreation(OffsetDateTime.now());
        return demandeAchatRepository.save(da);
    }

    public void ajouterLigne(LigneDemandeAchat ligne) {
        if (ligne.getCentreDeCout() == null || ligne.getCentreDeCout().isBlank()) {
            DemandeAchat da = demandeAchatRepository.findById(ligne.getDemandeAchat().getId()).orElse(null);
            if (da != null && da.getService() != null) {
                ligne.setCentreDeCout(da.getService().getCentreDeCout());
            }
        }
        ligne.setStatut("EN_ATTENTE");
        ligne.setQteServieStock(java.math.BigDecimal.ZERO);
        ligneRepository.save(ligne);
    }

    public List<LigneDemandeAchat> getLignes(Long demandeId) {
        return ligneRepository.findByDemandeAchatId(demandeId);
    }

    public void soumettre(Long id) {
        DemandeAchat da = getById(id);
        if (da == null) return;
        List<LigneDemandeAchat> lignes = getLignes(id);
        if (lignes.isEmpty()) return;
        da.setStatut("SOUMISE");
        demandeAchatRepository.save(da);
    }

    public void supprimerLigne(Long ligneId) {
        ligneRepository.deleteById(ligneId);
    }

    private String genererNumero() {
        long count = demandeAchatRepository.count() + 1;
        String year = String.valueOf(java.time.LocalDate.now().getYear());
        return "DA-" + year + "-" + String.format("%04d", count);
    }
}
