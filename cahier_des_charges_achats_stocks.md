# Gestion Achats & Stocks – Cahier des charges, conception et plan de tâches

*Document construit à partir des slides du cours (sections 01 Cadrage et 02 Achats). Les modules Ventes, Stocks et Inventaire n'apparaissent que dans la cartographie des flux : ils sont donc traités à un niveau plus général (marqué « à préciser »).*

## 1. Contexte et objectifs

**Problème.** Les échanges se font par Excel et emails dispersés : doublons, erreurs et absence de traçabilité.

**Objectif.** Centraliser les documents et relier chaque mouvement à son origine.

**Exigence.** Toute action sensible doit être autorisée, horodatée et auditée.

**Critère d'acceptation clé.** Une réception validée augmente le stock une seule fois.

**Principe directeur.** Un écran CRUD ne suffit pas : chaque transition de statut doit respecter les règles métier.

## 2. Périmètre

### 2.1 Cartographie des flux

| Domaine | Flux |
|---|---|
| Achats | DA → pro-forma fournisseur → approbation → BC → réception → facture → paiement |
| Ventes | Devis → commande → réservation → livraison → facture → encaissement |
| Stocks | Réception, sortie, transfert, retour, rebut, ajustement |
| Inventaire | Comptage → rapprochement → approbation → mouvement correctif |

DA = demande d'achat. BC = bon de commande.

### 2.2 Priorités de livraison

- **Priorité 1 (cœur du cours) :** module Achats complet + Stocks (mouvements issus des réceptions).
- **Priorité 2 :** Inventaire et mouvements de stock (sortie, transfert, retour, rebut, ajustement).
- **Priorité 3 :** Ventes (à préciser avec l'enseignant).

## 3. Acteurs et rôles

| Rôle | Responsabilités |
|---|---|
| Demandeur | Saisit besoin, quantité, date souhaitée, centre de coût, justification |
| Acheteur | Collecte les pro-forma, compare prix, délais, qualité, conditions |
| Finance | Confirme la disponibilité budgétaire, traite litiges et exceptions, comptabilise et paie |
| Approbateur (N1, N2, N3) | Approuve ou rejette selon le seuil du montant |
| Magasinier | Réceptionne, contrôle la qualité, accepte ou refuse les quantités |
| Administrateur | Configure seuils, taux de TVA, tolérances, droits |

## 4. Cahier des charges fonctionnel

### 4.1 Demande d'achat (DA) et consultation

- **RF-01** Le demandeur crée une DA avec : besoin, quantité, date souhaitée, centre de coût, justification.
- **RF-02** L'acheteur enregistre plusieurs pro-forma fournisseur et compare prix, délais, qualité, conditions. Exemple : 100 unités à 10 000 Ar, ou à 9 500 Ar avec un délai plus long.
- **RF-03** La Finance confirme la disponibilité budgétaire avant engagement, selon la politique en vigueur.
- **RF-04** La DA soumise est approuvée ou rejetée ; le motif et l'historique sont conservés.

### 4.2 Workflow d'approbation

- **RF-05** Statuts : BROUILLON → SOUMIS → APPROUVÉ ou REJETÉ → COMMANDÉ.
- **RF-06** Seuils (exemple pédagogique) : N1 ≤ 1 M Ar ; N2 jusqu'à 5 M Ar ; N3 au-delà.
- **RF-07** Le créateur ne peut pas être l'approbateur du même document. Le contrôle est fait côté serveur.
- **RF-08** Les seuils et le caractère cumulatif des validations (N1 puis N2 puis N3, ou niveau unique) sont configurables.
- **RF-09** Chaque décision est tracée : document, niveau, approbateur, décision, date.

### 4.3 Bon de commande (BC) fournisseur

- **RF-10** Le BC est créé en transformant les lignes de DA approuvées ; l'origine de chaque ligne est conservée.
- **RF-11** Contenu : fournisseur, prix convenu, délai, taxes, quantités, conditions.
- **RF-12** Un BC approuvé ne crée **aucun** stock physique (exemple : BC de 100 unités, stock inchangé tant que la réception n'est pas validée).
- **RF-13** Après approbation, toute modification passe par un avenant ou une nouvelle version, avec nouvelle validation si nécessaire.

### 4.4 Réception partielle et contrôle qualité

- **RF-14** Contrôle : comparaison BC, bon de livraison (BL) fournisseur et quantités réellement reçues.
- **RF-15** Distinguer les quantités **reçue**, **acceptée**, **refusée** ; gérer le reliquat et la clôture.
- **RF-16** Seule la quantité acceptée devient disponible en stock ; une zone de quarantaine séparée est utilisée si nécessaire.
- **RF-17** Chaque ligne de réception référence la ligne de BC ; le cumul des quantités acceptées est contrôlé par rapport au BC.
- **Exemple :** BC de 100 ; reçu 60 dont 5 refusés → 55 disponibles ; reliquat accepté restant 45.

### 4.5 Rapprochement à trois pièces (3-way match)

- **RF-18** Comparer ligne par ligne : BC, réception acceptée et facture fournisseur.
- **RF-19** Tolérances d'écart de prix ou de quantité selon la politique ; hors seuil, la facture est bloquée.
- **RF-20** La Finance résout le litige, peut autoriser une exception motivée, puis comptabilise et paie.
- **RF-21** Suivre les quantités déjà facturées pour éviter un doublon de facture fournisseur.
- **Exemple :** 55 acceptées, facture de 60 → bloquer les 5 excédentaires selon la règle retenue.

### 4.6 Facture et paiement

- **RF-22** Calcul du HT, de la TVA et du TTC ; conservation des taux et prix historiques.
- **RF-23** Un paiement peut être partiel, avec affectations à des factures distinctes.
- **RF-24** Retour fournisseur = sortie de stock tracée ; avoir fournisseur selon la situation.
- **RF-25** Statuts de facture : À payer, Partiellement payée, Soldée. La validation et le règlement sont deux notions distinctes.
- **Exemple :** 55 × 10 000 = 550 000 Ar HT ; TVA illustrative 20 % = 110 000 Ar ; TTC = 660 000 Ar.

### 4.7 Stocks et inventaire (à préciser)

- **RF-26** Mouvements de stock : réception, sortie, transfert, retour, rebut, ajustement. Chacun référence son document d'origine.
- **RF-27** Inventaire : comptage → rapprochement → approbation → mouvement correctif.
- **RF-28** Le stock n'est jamais modifié directement ; il est la somme des mouvements.

## 5. Exigences non fonctionnelles

- **Traçabilité et audit :** toute action sensible est horodatée, attribuée à un utilisateur et non modifiable (journal d'audit).
- **Sécurité :** authentification, droits par rôle, contrôles d'autorisation toujours côté serveur.
- **Intégrité :** transactions atomiques et idempotence (une réception validée augmente le stock une seule fois, même en cas de double clic ou de rejeu de requête).
- **Configurabilité :** seuils d'approbation, tolérances, taux de TVA modifiables sans changer le code.
- **Ergonomie :** interface en français, montants en Ariary, listes filtrables et exportables.
- **Qualité :** tests automatisés sur les règles métier, code versionné sur Git.

## 6. Conception

### 6.1 Architecture proposée

- **Frontend :** application web (framework au choix de l'équipe), écrans par module.
- **Backend :** API REST avec couche « services métier » séparée des contrôleurs ; les règles métier ne vivent jamais dans l'interface.
- **Base de données :** relationnelle (PostgreSQL ou MySQL), contraintes d'intégrité et transactions.
- **Transverse :** authentification/rôles, journal d'audit, configuration.

### 6.2 Modèle de données (entités principales)

| Entité | Champs clés |
|---|---|
| user, role | id, nom, rôle, niveau d'approbation |
| supplier | id, nom, contact, conditions |
| product | id, code, désignation, unité |
| purchase_request (DA) | id, demandeur_id, centre_de_coût, justification, statut, date |
| purchase_request_line | id, request_id, product_id, quantité, date_souhaitée |
| quotation (pro-forma) | id, request_line_id, supplier_id, prix, délai, conditions |
| approval_step | document_id, level, approver_id, decision, decided_at, motif |
| purchase_order (BC) | id, supplier_id, version, statut, total_ht, taxes |
| purchase_order_line | id, order_id, request_line_id, product_id, quantité, prix_unitaire |
| goods_receipt | id, order_id, bl_fournisseur, date, statut |
| receipt_line | id, receipt_id, purchase_order_line_id, qté_reçue, qté_acceptée, qté_refusée |
| supplier_invoice | id, supplier_id, order_id, statut, total_ht, tva, total_ttc |
| invoice_line | id, invoice_id, purchase_order_line_id, quantité, prix, taux_tva |
| payment, payment_allocation | id, montant, date ; payment_id, invoice_id, montant_affecté |
| stock_movement | id, product_id, type, quantité, emplacement, source_type, source_id, date |
| audit_log | id, user_id, action, entité, avant/après, horodatage |

### 6.3 Machines à états

- **DA / BC :** BROUILLON → SOUMIS → APPROUVÉ | REJETÉ ; APPROUVÉ → COMMANDÉ.
- **Réception :** BROUILLON → VALIDÉE (génère les mouvements de stock une seule fois) ; clôture quand le reliquat est nul ou abandonné.
- **Facture :** SAISIE → BLOQUÉE | VALIDÉE → À PAYER → PARTIELLEMENT PAYÉE → SOLDÉE.

Chaque transition est exécutée par un service qui vérifie : droits, statut de départ, règles métier, puis écrit l'audit.

### 6.4 Règles métier à implémenter dans les services

1. Niveau d'approbation requis = fonction du montant et de la configuration des seuils.
2. Approbateur ≠ créateur (vérifié côté serveur).
3. Quantité acceptée cumulée par ligne ≤ quantité du BC (sauf tolérance configurée).
4. Mouvement de stock créé uniquement à la validation de réception, pour la quantité acceptée.
5. Quantité facturée cumulée par ligne ≤ quantité acceptée cumulée (sinon facture bloquée).
6. Tolérance de prix et de quantité configurable ; hors seuil → blocage, exception motivée par la Finance.
7. Taux de TVA et prix figés sur la facture (historisation).
8. Somme des affectations d'un paiement ≤ montant du paiement ; statut de facture dérivé des affectations.

### 6.5 Endpoints API (exemples)

| Méthode | Route | Action |
|---|---|---|
| POST | /purchase-requests | Créer une DA |
| POST | /purchase-requests/{id}/submit | Soumettre |
| POST | /approvals | Approuver ou rejeter (document, niveau, décision) |
| POST | /purchase-orders | Créer un BC à partir de lignes de DA approuvées |
| POST | /purchase-orders/{id}/revisions | Créer un avenant ou une version |
| POST | /goods-receipts | Saisir une réception |
| POST | /goods-receipts/{id}/validate | Valider (génère le stock) |
| POST | /supplier-invoices | Saisir une facture (lance le 3-way match) |
| POST | /supplier-invoices/{id}/override | Exception motivée (Finance) |
| POST | /payments | Enregistrer un paiement et ses affectations |
| GET | /stock | Stock disponible par produit et emplacement |

### 6.6 Scénario de recette de référence

| Étape | Action | Résultat attendu |
|---|---|---|
| 1 | DA de 100 unités ; pro-forma à 10 000 Ar et 9 500 Ar (délai plus long) | Comparatif affiché, choix motivé |
| 2 | Approbation et création du BC de 100 | Stock = 0 |
| 3 | Réception de 60, dont 5 refusés | Stock = 55 ; reliquat = 45 |
| 4 | Facture fournisseur de 60 | Facture bloquée (5 excédentaires) |
| 5 | Facture corrigée à 55 | 550 000 HT ; TVA 110 000 ; TTC 660 000 Ar |
| 6 | Paiement partiel | Statut Partiellement payée |
| 7 | Double clic sur « Valider la réception » | Stock inchangé (idempotence) |
| 8 | Le créateur tente d'approuver sa propre DA | Refusé par le serveur |

## 7. Plan de tâches et assignations

Hypothèse : équipe de 5 personnes (A à E). Adapte les noms et regroupe les tâches si vous êtes moins nombreux.

| Membre | Rôle | Responsabilités principales |
|---|---|---|
| A | Chef de projet / Backend Achats | Planning, revue de code, DA, pro-forma, workflow d'approbation |
| B | Backend Achats/Stock | BC, avenants, réceptions, mouvements de stock |
| C | Backend Finance | Facture, 3-way match, tolérances, paiements, avoirs |
| D | Frontend | Écrans, navigation, formulaires, états et messages d'erreur |
| E | Base de données / Qualité | Modèle de données, migrations, audit, sécurité, tests, documentation |

### Sprint 0 – Cadrage et socle (jours 1 à 3)

| Tâche | Responsable | Livrable |
|---|---|---|
| Valider ce cahier des charges avec l'enseignant | A | Document validé |
| Dépôt Git, conventions, branches | A | Dépôt initialisé |
| Modèle conceptuel et scripts de migration | E | Schéma de base de données |
| Authentification, rôles, journal d'audit | E | Module sécurité |
| Maquettes des écrans clés | D | Maquettes |

### Sprint 1 – Demande d'achat et approbation (jours 4 à 8)

| Tâche | Responsable | Livrable |
|---|---|---|
| CRUD DA + lignes + soumission | A | API DA |
| Pro-forma et comparatif | A | API + écran comparatif |
| Service d'approbation (seuils, créateur ≠ approbateur) | A | approval_step + tests |
| Configuration des seuils | E | Écran admin |
| Écrans DA, validation, historique | D | Interface DA |

### Sprint 2 – Bon de commande et réception (jours 9 à 14)

| Tâche | Responsable | Livrable |
|---|---|---|
| Génération du BC depuis les DA approuvées | B | API BC |
| Avenants et versions | B | Gestion de versions |
| Réception partielle (reçu, accepté, refusé) | B | API réception |
| Mouvements de stock à la validation (idempotent) | B | stock_movement + tests |
| Quarantaine et reliquat | B | Règles de clôture |
| Écrans BC, réception, stock | D | Interface réception |

### Sprint 3 – Facture, rapprochement, paiement (jours 15 à 20)

| Tâche | Responsable | Livrable |
|---|---|---|
| Facture : HT, TVA, TTC, historisation | C | API facture |
| 3-way match + tolérances + blocage | C | Service de rapprochement |
| Exception motivée Finance | C | Endpoint override |
| Paiements partiels et affectations | C | API paiement |
| Retour fournisseur et avoir | C | Mouvement de sortie + avoir |
| Écrans facture, litiges, paiement | D | Interface Finance |

### Sprint 4 – Inventaire, tests et rendu (jours 21 à 25)

| Tâche | Responsable | Livrable |
|---|---|---|
| Inventaire : comptage, rapprochement, correction | B + E | Module inventaire |
| Tests automatisés des règles métier (section 6.4) | E | Suite de tests |
| Recette du scénario de référence (section 6.6) | Tous | PV de recette |
| Documentation, jeu de données de démo | E | Manuel et données |
| Revue finale, correction des anomalies, présentation | A | Version livrée |

## 8. Critères d'acceptation globaux

- Aucun stock n'est créé par un BC, seulement par une réception validée.
- Une réception validée augmente le stock une seule fois (test d'idempotence passé).
- Aucune facture ne dépasse les quantités acceptées sans blocage ou exception tracée.
- Toute décision d'approbation et toute exception apparaissent dans le journal d'audit.
- Les seuils, tolérances et taux de TVA sont modifiables sans toucher au code.
- Le scénario de recette 6.6 passe de bout en bout.

## 9. Points à confirmer avec l'enseignant

1. Les approbations sont-elles cumulatives (N1 puis N2 puis N3) ou à niveau unique selon le montant ?
2. Règle retenue pour la facture excédentaire : blocage total ou blocage des seuls 5 excédentaires ?
3. Périmètre exact des modules Ventes, Stocks et Inventaire pour le rendu.
4. Technologies imposées (langage, framework, base de données) et taille de l'équipe.
5. Gestion multi-entrepôts : nécessaire ou non pour les transferts ?
