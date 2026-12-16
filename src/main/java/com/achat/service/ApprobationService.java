package com.achat.service;

import com.achat.model.*;
import com.achat.repository.*;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class ApprobationService {

    private final DemandeAchatRepository demandeAchatRepository;
    private final ApprovalStepRepository approvalStepRepository;
    private final SeuilApprobationRepository seuilRepository;
    private final UtilisateurRepository utilisateurRepository;

    public ApprobationService(DemandeAchatRepository demandeAchatRepository,
                              ApprovalStepRepository approvalStepRepository,
                              SeuilApprobationRepository seuilRepository,
                              UtilisateurRepository utilisateurRepository) {
        this.demandeAchatRepository = demandeAchatRepository;
        this.approvalStepRepository = approvalStepRepository;
        this.seuilRepository = seuilRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    public List<DemandeAchat> getDemandesAAppouver() {
        return demandeAchatRepository.findAll().stream()
                .filter(d -> "EN_APPROBATION".equals(d.getStatut()))
                .toList();
    }

    public List<ApprovalStep> getHistorique(Long demandeId) {
        return approvalStepRepository.findByDocumentTypeAndDocumentIdOrderByIdDesc("DEMANDE_ACHAT", demandeId);
    }

    public String getRoleRequis(long montant) {
        return seuilRepository.findAll().stream()
                .filter(s -> montant >= s.getMontantMin())
                .max(Comparator.comparingLong(SeuilApprobation::getMontantMin))
                .map(SeuilApprobation::getRole)
                .orElse("CHEF_COMPTABLE");
    }

    public String approuver(Long demandeId, Long approbateurId, String commentaire) {
        DemandeAchat da = demandeAchatRepository.findById(demandeId).orElse(null);
        if (da == null) return "Demande introuvable.";
        if (!"EN_APPROBATION".equals(da.getStatut())) return "La demande n'est pas en attente d'approbation.";
        Utilisateur approbateur = utilisateurRepository.findById(approbateurId).orElse(null);
        if (approbateur == null) return "Approbateur introuvable.";
        if (da.getDemandeur() != null && approbateur.getId().equals(da.getDemandeur().getId())) {
            return "Le créateur ne peut pas approuver sa propre demande.";
        }

        ApprovalStep step = new ApprovalStep();
        step.setDocumentType("DEMANDE_ACHAT");
        step.setDocumentId(da.getId());
        step.setNiveau(1);
        step.setApprobateur(approbateur);
        step.setDecision("APPROUVE");
        step.setCommentaire(commentaire);
        step.setDecidedAt(OffsetDateTime.now());
        approvalStepRepository.save(step);

        da.setStatut("APPROUVEE");
        demandeAchatRepository.save(da);
        return null;
    }

    public String rejeter(Long demandeId, Long approbateurId, String commentaire) {
        DemandeAchat da = demandeAchatRepository.findById(demandeId).orElse(null);
        if (da == null) return "Demande introuvable.";
        if (!"EN_APPROBATION".equals(da.getStatut())) return "La demande n'est pas en attente d'approbation.";
        Utilisateur approbateur = utilisateurRepository.findById(approbateurId).orElse(null);
        if (approbateur == null) return "Approbateur introuvable.";

        ApprovalStep step = new ApprovalStep();
        step.setDocumentType("DEMANDE_ACHAT");
        step.setDocumentId(da.getId());
        step.setNiveau(1);
        step.setApprobateur(approbateur);
        step.setDecision("REJETE");
        step.setCommentaire(commentaire);
        step.setDecidedAt(OffsetDateTime.now());
        approvalStepRepository.save(step);

        da.setStatut("REJETEE");
        demandeAchatRepository.save(da);
        return null;
    }
}
