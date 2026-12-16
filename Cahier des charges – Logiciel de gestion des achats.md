# Cahier des charges – Logiciel de gestion des achats

Dec 14, 2026 · @Davida RANDRIANARIVO

## 1. Contexte et objectifs

Le logiciel remplace un suivi des achats dispersé dans Excel et les emails par un circuit unique, tracé de la demande jusqu'au paiement. Toutes les sommes sont en Ariary (Ar).

| Élément | Description |
| --- | --- |
| Problème actuel | Fichiers Excel et emails dispersés : doublons, erreurs, aucune traçabilité. |
| Objectif | Centraliser les documents d'achat et relier chaque mouvement (stock, facture, paiement) à son origine. |
| Exigence clé | Toute action sensible est autorisée, horodatée et auditée. |
| Critère de réussite | Une réception validée augmente le stock une seule fois. |

Un simple écran de saisie (CRUD) ne suffit pas : chaque changement d'état d'un document doit respecter les règles métier décrites plus bas.

## 2. Périmètre et acteurs

Le périmètre couvre le cycle achat complet : demande, vérification du stock, consultation, approbation, bon de commande, réception, facture, paiement, retours et avoirs. Les ventes et l'inventaire physique sont hors périmètre de cette première version.

| Acteur | Rôle dans le système |
| --- | --- |
| Demandeur (utilisateur d'un service) | Saisit le besoin : article, quantité, date souhaitée, centre de coût, justification. Arbitre le critère délai de livraison. Reçoit les articles. |
| Magasinier | Vérifie le stock disponible, effectue les sorties, enregistre les réceptions et le contrôle qualité. |
| Acheteur (service achat) | Consulte au moins 3 fournisseurs, saisit pro-forma et devis, lance la comparaison, prépare le bon de commande. |
| Directeur achat | Pilote le service achat et supervise les consultations. |
| Chef comptable | Approuve les demandes de moins de 100 000 Ar. |
| Directeur de service | Approuve les demandes de 100 000 Ar et plus. |
| Direction financière | Confirme le budget, arbitre le délai de paiement, traite les factures, règle les litiges et paie. |
| Direction générale | Médiateur quand les arbitres ne s'accordent pas sur le choix du fournisseur. |
| Administrateur | Gère les utilisateurs, les rôles, les seuils et les tolérances. |

## 3. Processus métier

Une demande est d'abord servie par le stock ; sinon elle suit le circuit d'achat complet, de la consultation au paiement.

&#91;embedded content: circuit d’achat · 8 étapes, 1 décision\]

Les étapes 4 et 7 portent les deux contrôles clés : le seuil de 100 000 Ar et le rapprochement entre bon de commande, réception et facture. Une ligne servie en partie par le stock envoie son reliquat dans le circuit d'achat.

## 4. Exigences fonctionnelles

Le système comprend neuf modules. Chaque exigence porte un identifiant pour pouvoir la suivre en développement et en recette.

### 4.1 Demande d'achat (DA)

- **F-DA-01** Le demandeur crée une DA avec une ou plusieurs lignes : article, quantité, date souhaitée, centre de coût, justification.
- **F-DA-02** La DA reste en BROUILLON tant qu'elle n'est pas soumise ; seul son créateur peut la modifier.
- **F-DA-03** À la soumission, le système affiche le stock disponible de chaque article.
- **F-DA-04** Le motif de chaque rejet et tout l'historique de la DA sont conservés.

### 4.2 Vérification du stock

- **F-ST-01** Le magasinier voit les DA soumises et le stock disponible ligne par ligne.
- **F-ST-02** Si l'article est en stock, il crée une sortie de stock vers le demandeur ; la ligne passe à SERVIE.
- **F-ST-03** Une ligne partiellement servie génère un reliquat qui suit le circuit d'achat.
- **F-ST-04** Le demandeur confirme la remise des articles.

### 4.3 Consultation des fournisseurs

- **F-CO-01** Pour toute ligne non servie par le stock, l'acheteur ouvre une consultation.
- **F-CO-02** Le système exige au moins 3 offres (pro-forma + devis joints) avant la comparaison.
- **F-CO-03** Chaque offre indique : prix unitaire, quantité, taxes, délai de livraison en jours, délai de paiement en jours, conditions.
- **F-CO-04** Moins de 3 fournisseurs disponibles : l'acheteur saisit une dérogation motivée, approuvée par le directeur achat.

### 4.4 Comparaison et choix du fournisseur

- **F-CP-01** Le système classe les offres et propose un fournisseur selon les règles de la section 5.2.
- **F-CP-02** Le tableau comparatif montre pour chaque offre le montant total, les écarts en Ar et en % par rapport à la meilleure offre, et le critère décisif.
- **F-CP-03** Quand la proposition demande un arbitrage, le système notifie l'arbitre concerné (finance, demandeur ou direction générale).
- **F-CP-04** Le choix final, son auteur et sa justification sont enregistrés.

### 4.5 Approbation

- **F-AP-01** Le circuit d'approbation dépend du montant total de la DA (voir 5.1).
- **F-AP-02** Le créateur d'un document ne peut jamais l'approuver ; ce contrôle est fait côté serveur.
- **F-AP-03** Chaque décision est enregistrée : document, niveau, approbateur, décision, date et heure, commentaire.
- **F-AP-04** La direction financière confirme la disponibilité budgétaire avant engagement.

### 4.6 Bon de commande (BC)

- **F-BC-01** Le BC est créé à partir des lignes de DA approuvées et garde le lien vers elles.
- **F-BC-02** Le BC contient : fournisseur, prix convenu, délai, taxes, quantités, conditions de paiement.
- **F-BC-03** Un BC approuvé ne crée aucun stock.
- **F-BC-04** Toute modification après approbation crée un avenant versionné et, si nécessaire, une nouvelle validation.

### 4.7 Réception et contrôle qualité

- **F-RE-01** Le magasinier compare BC, bon de livraison fournisseur et quantités réellement reçues.
- **F-RE-02** Chaque ligne distingue quantité reçue, acceptée et refusée.
- **F-RE-03** Seule la quantité acceptée entre en stock disponible ; une zone de quarantaine est possible.
- **F-RE-04** Le système gère le reliquat et la clôture de la ligne. Exemple : BC de 100, reçu 60 dont 5 refusés, soit 55 en stock et 45 de reliquat.
- **F-RE-05** Une réception validée ne peut pas augmenter le stock deux fois.
- **F-RE-06** Le demandeur est notifié et confirme la livraison des articles qui lui sont destinés.

### 4.8 Facture et rapprochement

- **F-FA-01** La direction financière saisit la facture fournisseur : HT, TVA, TTC, avec taux et prix historiques conservés.
- **F-FA-02** Le système rapproche ligne par ligne BC, réception acceptée et facture (rapprochement à trois pièces).
- **F-FA-03** Un écart hors tolérance bloque la facture. Exemple : 55 acceptées, 60 facturées, les 5 en trop sont bloquées.
- **F-FA-04** La finance résout le litige ou autorise une exception motivée.
- **F-FA-05** Le système suit les quantités déjà facturées et refuse un doublon de facture (même fournisseur, même numéro).

### 4.9 Paiement, retours et avoirs

- **F-PA-01** Un paiement peut être partiel et réparti sur plusieurs factures.
- **F-PA-02** Statuts de facture : À PAYER, PARTIELLEMENT PAYÉE, SOLDÉE. La validation et le règlement sont deux étapes distinctes.
- **F-PA-03** Les échéances sont triées selon la date limite de paiement négociée.
- **F-PA-04** Un retour fournisseur est une sortie de stock tracée ; il peut donner lieu à un avoir fournisseur.

## 5. Règles de gestion

Les seuils et tolérances ci-dessous sont des paramètres modifiables par l'administrateur, pas des valeurs codées en dur.

### 5.1 Seuils d'approbation

| Montant total TTC de la demande | Approbateur |
| --- | --- |
| Moins de 100 000 Ar | Chef comptable |
| 100 000 Ar et plus | Directeur de service |

- **R-AP-01** Le montant pris en compte est le total TTC de l'offre retenue ; l'approbation intervient après le choix du fournisseur.
- **R-AP-02** Le créateur ne peut pas approuver son propre document.
- **R-AP-03** Un avenant qui fait passer le BC au-dessus d'un seuil relance l'approbation au niveau correspondant.
- **R-AP-04** Le système permet d'ajouter d'autres niveaux plus tard (par exemple direction générale au-delà de 5 000 000 Ar) sans modifier le code.

### 5.2 Comparaison des offres et proposition de choix

Le système compare les offres sur trois critères et propose un fournisseur. Le prix total reste le critère principal ; les délais ne l'emportent que si l'écart de prix est faible.

| Critère | Mesure | Tolérance paramétrable (exemple) | Arbitre si écart |
| --- | --- | --- | --- |
| Prix | Montant total TTC de l'offre, en Ar | Écart ≤ 3 % considéré comme faible | Direction financière |
| Délai de livraison | Jours entre commande et livraison promise | Retard au-delà de la date souhaitée par le demandeur | Demandeur |
| Délai de paiement | Jours de crédit accordés par le fournisseur | Écart ≥ 15 jours considéré comme significatif | Direction financière |
| Désaccord entre arbitres | — | — | Direction générale (médiateur) |

Règles de proposition :

1. Le système écarte les offres incomplètes et celles qui ne livrent pas avant la date souhaitée, sauf si aucune offre ne la respecte.
2. Il classe les offres restantes par montant total, du moins cher au plus cher.
3. Si l'offre la moins chère est aussi la meilleure ou à égalité sur les deux délais, il la propose directement.
4. Si une offre plus chère a un meilleur délai et que l'écart de prix est sous la tolérance, il signale l'arbitrage : le demandeur tranche pour la livraison, la finance pour le paiement.
5. Si l'écart de prix dépasse la tolérance, l'offre la moins chère est proposée, sauf si le demandeur justifie une urgence.
6. Si le demandeur et la finance ne sont pas d'accord, la direction générale tranche.

Exemples :

- 1 000 000 unités à 5 Ar ou à 3 Ar : l'écart est de 2 000 000 Ar (40 %), le système propose l'offre à 3 Ar.
- 100 unités à 10 000 Ar ou à 9 500 Ar avec un délai plus long : l'écart est de 50 000 Ar (5 %). Avec une tolérance de 3 %, le système propose 9 500 Ar ; le demandeur peut demander l'arbitrage si le délai ne convient pas.

### 5.3 Stock et réception

- **R-ST-01** Le stock n'augmente qu'à la validation d'une réception, et uniquement de la quantité acceptée.
- **R-ST-02** Un BC approuvé n'a aucun effet sur le stock.
- **R-ST-03** Toute sortie, retour ou ajustement est un mouvement tracé, relié à son document d'origine.

### 5.4 Facturation et paiement

- **R-FA-01** Tolérance de rapprochement paramétrable sur le prix et la quantité ; hors tolérance, la facture est bloquée.
- **R-FA-02** On ne peut pas facturer plus que la quantité acceptée cumulée.
- **R-FA-03** La TVA est calculée et stockée par ligne, avec le taux en vigueur au moment de la facture. Exemple : 55 × 10 000 Ar = 550 000 Ar HT, TVA 20 % = 110 000 Ar, soit 660 000 Ar TTC.
- **R-PA-01** La priorité de paiement suit la date limite de paiement négociée, la plus proche en premier.

## 6. Statuts et workflow

Chaque document ne change de statut que par une action autorisée, enregistrée dans le journal d'audit. Les statuts en rouge arrêtent le circuit jusqu'à une décision.

&#91;embedded content: statuts · demande, bon de commande, facture\]

Un BC est créé quand la demande passe à COMMANDÉE. Toute modification d'un BC approuvé crée un avenant versionné qui repasse par l'approbation si le montant change de seuil.

## 7. Modèle de données principal

Chaque document garde un lien vers celui qui l'a créé, ce qui permet de remonter de tout paiement ou mouvement de stock jusqu'à la demande d'origine.

| Table | Champs principaux | Lien vers |
| --- | --- | --- |
| utilisateur | id, nom, service, rôle, actif | service |
| service | id, nom, directeur\_id, centre\_de\_cout | utilisateur |
| article | id, code, libellé, unité, stock\_disponible, stock\_quarantaine | — |
| fournisseur | id, nom, NIF, STAT, contact, conditions\_paiement | — |
| demande\_achat | id, numéro, demandeur\_id, service\_id, statut, montant\_total, date\_creation | utilisateur, service |
| ligne\_demande\_achat | id, da\_id, article\_id, quantité, date\_souhaitée, justification, qté\_servie\_stock, statut | demande\_achat, article |
| consultation | id, ligne\_da\_id, acheteur\_id, statut, fournisseur\_retenu\_id, justification\_choix | ligne\_demande\_achat |
| offre\_fournisseur | id, consultation\_id, fournisseur\_id, prix\_unitaire, taxes, délai\_livraison\_j, délai\_paiement\_j, fichier\_proforma, fichier\_devis | consultation, fournisseur |
| arbitrage | id, consultation\_id, critère, arbitre\_id, décision, commentaire, date | consultation, utilisateur |
| approval\_step | id, document\_type, document\_id, niveau, approbateur\_id, décision, commentaire, decided\_at | utilisateur |
| bon\_commande | id, numéro, fournisseur\_id, version, statut, date\_livraison\_prévue, échéance\_paiement | fournisseur |
| ligne\_bon\_commande | id, bc\_id, ligne\_da\_id, article\_id, quantité, prix\_unitaire, taux\_tva | bon\_commande, ligne\_demande\_achat |
| reception | id, bc\_id, magasinier\_id, numéro\_BL, date, statut | bon\_commande |
| ligne\_reception | id, reception\_id, ligne\_bc\_id, qté\_reçue, qté\_acceptée, qté\_refusée | ligne\_bon\_commande |
| mouvement\_stock | id, article\_id, type (entrée, sortie, retour, ajustement), quantité, document\_type, document\_id, date | article |
| facture | id, fournisseur\_id, numéro\_fournisseur, date, total\_HT, total\_TVA, total\_TTC, statut | fournisseur |
| ligne\_facture | id, facture\_id, ligne\_bc\_id, quantité, prix\_unitaire, taux\_tva | ligne\_bon\_commande |
| paiement | id, date, montant, mode, référence | — |
| affectation\_paiement | paiement\_id, facture\_id, montant | paiement, facture |
| avoir | id, fournisseur\_id, facture\_id, montant, motif | facture |
| parametre | clé, valeur (seuils, tolérances, nb min. fournisseurs) | — |
| journal\_audit | id, utilisateur\_id, action, document\_type, document\_id, avant, après, horodatage | utilisateur |

Contraintes d'unicité : (fournisseur\_id, numéro\_fournisseur) sur facture pour bloquer les doublons ; une réception validée ne génère qu'un seul mouvement d'entrée par ligne.

## 8. Exigences non fonctionnelles

| Domaine | Exigence |
| --- | --- |
| Sécurité | Authentification par compte personnel ; droits par rôle ; tous les contrôles métier (seuils, créateur ≠ approbateur) faits côté serveur. |
| Traçabilité | Chaque action sensible enregistre l'auteur, la date et l'heure, l'état avant et après. Le journal d'audit n'est pas modifiable. |
| Intégrité | Les transitions d'état et les mouvements de stock sont transactionnels : tout passe ou rien ne passe. |
| Historique | Prix, taux de TVA et versions de BC sont conservés tels qu'au moment de l'opération. |
| Pièces jointes | Pro-forma, devis, BL et factures en PDF ou image, 10 Mo maximum par fichier. |
| Devise et format | Ariary (Ar), sans décimales, séparateur de milliers par espace ; interface en français. |
| Notifications | Notification dans l'application (et par email si disponible) à chaque action attendue d'un acteur. |
| Rapports | Export Excel et PDF : DA en cours, comparatifs, BC, réceptions, factures bloquées, échéancier de paiement. |
| Disponibilité | Application web accessible depuis un navigateur récent sur ordinateur. |

## 9. Choix retenus

Les points non précisés par le besoin sont tranchés ainsi, avec la règle la plus simple à contrôler et à auditer.

| Sujet | Choix retenu | Justification |
| --- | --- | --- |
| Montant soumis au seuil | Montant TTC de l'offre retenue | C'est le montant réellement engagé ; une estimation peut être fausse. |
| Moment de l'approbation | Après le choix du fournisseur, avant le bon de commande | L'approbateur valide un prix et un fournisseur connus. |
| Validations cumulatives | Non : un seul approbateur selon le montant | Correspond aux deux niveaux donnés et évite une double attente. |
| Sortie de stock | Pas d'approbation, le magasinier sert directement | L'article est déjà payé ; la sortie reste tracée et confirmée par le demandeur. |
| Acheteur et directeur achat | Deux rôles distincts, qu'une même personne peut cumuler | S'adapte à un petit comme à un grand service achat. |
| Moins de 3 fournisseurs | Dérogation motivée, approuvée par le directeur achat | Garde la règle des 3 offres sans bloquer un achat sans alternative. |
| Tolérances de départ (modifiables) | Écart de prix 3 % ; écart de délai de paiement 15 jours ; rapprochement facture : prix 2 %, quantité 0 au-delà de l'accepté | Valeurs prudentes ; on ne paie jamais une quantité non reçue. |
| Critères de comparaison | Prix, délai de livraison, délai de paiement uniquement | Ce sont les critères donnés ; la qualité est gérée au contrôle de réception. |
| TVA | 20 % par défaut, article exonéré paramétrable | Taux standard à Madagascar ; le taux est stocké par ligne. |
| Budget par centre de coût | Confirmé par la direction financière, pas de suivi budgétaire dans cette version | Garde la première version centrée sur le circuit d'achat. |
