package com.achat.service;

import com.achat.model.*;
import com.achat.repository.*;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class ConsultationService {

    private final ConsultationRepository consultationRepository;
    private final OffreFournisseurRepository offreRepository;
    private final LigneDemandeAchatRepository ligneRepository;
    private final DemandeAchatRepository demandeAchatRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final FournisseurRepository fournisseurRepository;

    public ConsultationService(ConsultationRepository consultationRepository,
                               OffreFournisseurRepository offreRepository,
                               LigneDemandeAchatRepository ligneRepository,
                               DemandeAchatRepository demandeAchatRepository,
                               UtilisateurRepository utilisateurRepository,
                               FournisseurRepository fournisseurRepository) {
        this.consultationRepository = consultationRepository;
        this.offreRepository = offreRepository;
        this.ligneRepository = ligneRepository;
        this.demandeAchatRepository = demandeAchatRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.fournisseurRepository = fournisseurRepository;
    }

    public List<Consultation> getAll() { return consultationRepository.findAll(); }
    public Consultation getById(Long id) { return consultationRepository.findById(id).orElse(null); }
    public List<OffreFournisseur> getOffres(Long consultationId) { return offreRepository.findByConsultationId(consultationId); }

    public List<LigneDemandeAchat> getLignesAAcheter() {
        return ligneRepository.findAll().stream()
                .filter(l -> l.getDemandeAchat() != null)
                .filter(l -> "SOUMISE".equals(l.getDemandeAchat().getStatut()))
                .filter(l -> !"SERVIE".equals(l.getStatut()))
                .toList();
    }

    public Consultation creerConsultation(Long ligneId, Long acheteurId) {
        LigneDemandeAchat ligne = ligneRepository.findById(ligneId).orElse(null);
        Utilisateur acheteur = utilisateurRepository.findById(acheteurId).orElse(null);
        if (ligne == null || acheteur == null) return null;
        Consultation c = new Consultation();
        c.setLigneDemandeAchat(ligne);
        c.setAcheteur(acheteur);
        c.setStatut("OUVERTE");
        consultationRepository.save(c);

        DemandeAchat da = ligne.getDemandeAchat();
        if (da != null && "SOUMISE".equals(da.getStatut())) {
            da.setStatut("EN_CONSULTATION");
            demandeAchatRepository.save(da);
        }
        if ("EN_ATTENTE".equals(ligne.getStatut()) || "PARTIELLEMENT_SERVIE".equals(ligne.getStatut())) {
            ligne.setStatut("A_ACHETER");
            ligneRepository.save(ligne);
        }
        return c;
    }

    public void ajouterOffre(Long consultationId, Long fournisseurId, OffreFournisseur offre) {
        Consultation c = consultationRepository.findById(consultationId).orElse(null);
        Fournisseur f = fournisseurRepository.findById(fournisseurId).orElse(null);
        if (c == null || f == null) return;
        offre.setConsultation(c);
        offre.setFournisseur(f);
        offreRepository.save(offre);
    }

    public OffreFournisseur proposerMoinsDisant(Long consultationId) {
        List<OffreFournisseur> offres = getOffres(consultationId);
        return offres.stream().min(Comparator.comparingLong(OffreFournisseur::getMontantTotalTtc)).orElse(null);
    }

    public String choisirOffre(Long consultationId, Long offreId, Long choisiParId, String justification) {
        Consultation c = consultationRepository.findById(consultationId).orElse(null);
        OffreFournisseur offre = offreRepository.findById(offreId).orElse(null);
        Utilisateur choisiPar = utilisateurRepository.findById(choisiParId).orElse(null);
        if (c == null || offre == null || choisiPar == null) return "Données introuvables.";
        if (getOffres(consultationId).size() < 3 && (c.getMotifDerogation() == null || c.getMotifDerogation().isBlank())) {
            return "Il faut au moins 3 offres ou une dérogation motivée.";
        }
        c.setFournisseurRetenu(offre.getFournisseur());
        c.setChoisiPar(choisiPar);
        c.setDateChoix(OffsetDateTime.now());
        c.setJustificationChoix(justification);
        c.setStatut("CLOTUREE");
        consultationRepository.save(c);

        LigneDemandeAchat ligne = c.getLigneDemandeAchat();
        if (ligne != null) {
            ligne.setStatut("A_ACHETER");
            ligneRepository.save(ligne);
            mettreAJourMontantDemande(ligne.getDemandeAchat());
        }
        return null;
    }

    public void enregistrerDerogation(Long consultationId, String motif) {
        Consultation c = consultationRepository.findById(consultationId).orElse(null);
        if (c == null) return;
        c.setMotifDerogation(motif);
        consultationRepository.save(c);
    }

    private void mettreAJourMontantDemande(DemandeAchat da) {
        if (da == null) return;
        long total = 0;
        for (Consultation c : consultationRepository.findAll()) {
            if (c.getLigneDemandeAchat() != null && c.getLigneDemandeAchat().getDemandeAchat() != null
                    && da.getId().equals(c.getLigneDemandeAchat().getDemandeAchat().getId())
                    && "CLOTUREE".equals(c.getStatut()) && c.getFournisseurRetenu() != null) {
                OffreFournisseur retenue = getOffres(c.getId()).stream()
                        .filter(o -> o.getFournisseur().getId().equals(c.getFournisseurRetenu().getId()))
                        .findFirst().orElse(null);
                if (retenue != null) total += retenue.getMontantTotalTtc();
            }
        }
        da.setMontantTotal(total);
        if ("EN_CONSULTATION".equals(da.getStatut())) da.setStatut("EN_APPROBATION");
        demandeAchatRepository.save(da);
    }
}
