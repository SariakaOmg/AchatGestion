# Gestion des achats (Spring Boot) - Guide

## 1. Ce que fait le projet
Application web simple pour gérer le cycle d'achat :
- Articles / Fournisseurs
- Demande d'achat (DA) + lignes
- Vérification stock / sortie magasin
- Consultation fournisseurs + offres + choix
- Approbation selon seuil
- Bon de commande (BC)
- Réception + entrée en stock
- Facture + contrôle simple
- Paiement (partiel/total)

## 2. Lancer le projet (étape par étape)

### Prérequis
- Java 21
- Maven
- PostgreSQL (service démarré)

### Étape 1 - Ouvrir le projet
```bash
# Linux et Windows
git clone https://github.com/SariakaOmg/AchatGestion.git
cd AchatGestion
```

### Étape 2 - Créer la base de données
Exécuter les scripts SQL dans l'ordre (dossier `src/main/resources/db/migration/`) :

```bash
# 1) créer la base (à exécuter sur la base postgres)
psql -h localhost -U postgres -f src/main/resources/db/migration/01_base.sql

# 2) créer les tables
psql -h localhost -U postgres -d gestion_achat -f src/main/resources/db/migration/02_tables.sql

# 3) créer les fonctions/triggers
psql -h localhost -U postgres -d gestion_achat -f src/main/resources/db/migration/03_fonctions.sql

# 4) insérer les données de départ (paramètres + seuils)
psql -h localhost -U postgres -d gestion_achat -f src/main/resources/db/migration/04_insertions.sql
```

> Si votre utilisateur/mot de passe PostgreSQL est différent, adaptez les commandes.

### Étape 3 - Configurer la connexion PostgreSQL
Fichier : `src/main/resources/application.properties`

Vérifier/modifier :
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/gestion_achat
spring.datasource.username=postgres
spring.datasource.password=
```

### Étape 4 - Lancer l'application
```bash
mvn spring-boot:run
```

### Étape 5 - Ouvrir dans le navigateur
- http://localhost:8080/

## 3. Données minimum pour tester
Avant le premier test complet, créer au moins :
- 1 service
- 1 utilisateur
- 1 article
- 1 fournisseur

Exemple SQL (dans `gestion_achat`) :
```sql
INSERT INTO service(nom, centre_de_cout) VALUES ('Informatique', 'CC-IT');
INSERT INTO utilisateur(nom, login, mot_de_passe, service_id)
VALUES ('Jean Demo', 'jean', '{noop}demo', 1);
```

Vous pouvez aussi créer les articles/fournisseurs via l'interface web.

## 4. Comment ça marche (où trouver les fonctions)

### Structure du code
- `src/main/java/com/achat/controller/` : pages web / routes (reçoit les actions du formulaire)
- `src/main/java/com/achat/service/` : logique métier (fonctions principales)
- `src/main/java/com/achat/repository/` : accès base de données (JPA)
- `src/main/java/com/achat/model/` : entités (tables)
- `src/main/resources/templates/` : interfaces HTML (Thymeleaf)
- `src/main/resources/static/css/style.css` : style
- `src/main/resources/db/migration/` : scripts SQL

### Principe simple
1. L'utilisateur clique sur un bouton/page (template HTML).
2. Le `Controller` reçoit la requête.
3. Le `Controller` appelle une fonction du `Service`.
4. Le `Service` utilise les `Repository` pour lire/enregistrer en base.
5. Le `Controller` renvoie une page HTML avec les données.

## 5. Où trouver les fonctions par module

### Articles
- Page : `/articles`
- Controller : `controller/ArticleController.java`
- Service : `service/ArticleService.java` (`getAll`, `getById`, `save`, `delete`)
- Repository : `repository/ArticleRepository.java`
- Model : `model/Article.java`
- Vues : `templates/articles/list.html`, `templates/articles/form.html`

### Fournisseurs
- Page : `/fournisseurs`
- Controller : `controller/FournisseurController.java`
- Service : `service/FournisseurService.java`
- Model : `model/Fournisseur.java`
- Vues : `templates/fournisseurs/`

### Demandes d'achat (DA)
- Page : `/demandes`
- Controller : `controller/DemandeAchatController.java`
- Service : `service/DemandeAchatService.java`
  - `creerBrouillon(...)` : crée une DA en brouillon
  - `ajouterLigne(...)` : ajoute une ligne
  - `soumettre(...)` : passe la DA en `SOUMISE`
  - `getLignes(...)` : liste les lignes
- Models : `DemandeAchat.java`, `LigneDemandeAchat.java`, `ServiceDept.java`, `Utilisateur.java`
- Vues : `templates/demandes/list.html`, `form.html`, `detail.html`

### Stock / Magasin
- Page : `/stock`
- Controller : `controller/StockController.java`
- Service : `service/StockService.java`
  - `getLignesAServir()` : lignes des DA soumises à traiter
  - `servirDepuisStock(...)` : crée sortie + mouvement stock, met à jour stock/article/ligne
  - `confirmerRemise(...)` : confirmation demandeur
- Models : `SortieStock.java`, `MouvementStock.java`
- Vue : `templates/stock/index.html`

### Consultations (offres fournisseurs)
- Page : `/consultations`
- Controller : `controller/ConsultationController.java`
- Service : `service/ConsultationService.java`
  - `creerConsultation(...)`
  - `ajouterOffre(...)`
  - `proposerMoinsDisant(...)` (proposition simple)
  - `choisirOffre(...)` (vérifie min 3 offres ou dérogation)
  - `enregistrerDerogation(...)`
- Models : `Consultation.java`, `OffreFournisseur.java`
- Vues : `templates/consultations/`

### Approbations
- Page : `/approbations`
- Controller : `controller/ApprobationController.java`
- Service : `service/ApprobationService.java`
  - `getRoleRequis(montant)` : lit le seuil en base (`seuil_approbation`)
  - `approuver(...)` / `rejeter(...)`
  - contrôle : le créateur ne peut pas approuver sa propre DA
- Models : `ApprovalStep.java`, `SeuilApprobation.java`
- Vues : `templates/approbations/`

### Bons de commande (BC)
- Page : `/bons-commande`
- Controller : `controller/BonCommandeController.java`
- Service : `service/BonCommandeService.java`
  - `genererDepuisDemande(...)` : crée le(s) BC à partir des consultations clôturées
- Models : `BonCommande.java`, `LigneBonCommande.java`
- Vues : `templates/bons-commande/`

### Réceptions
- Page : `/receptions`
- Controller : `controller/ReceptionController.java`
- Service : `service/ReceptionService.java`
  - `creerReception(...)`
  - `ajouterLigne(...)`
  - `validerReception(...)` : crée mouvement ENTREE et augmente le stock (transaction)
- Models : `Reception.java`, `LigneReception.java`
- Vues : `templates/receptions/`

### Factures
- Page : `/factures`
- Controller : `controller/FactureController.java`
- Service : `service/FactureService.java`
  - `creerFacture(...)`
  - `ajouterLigne(...)` : contrôle quantité <= quantité acceptée
  - `marquerAPayer(...)`
- Models : `Facture.java`, `LigneFacture.java`
- Vues : `templates/factures/`

### Paiements
- Page : `/paiements`
- Controller : `controller/PaiementController.java`
- Service : `service/PaiementService.java`
  - `getFacturesAPayer()` : tri par échéance
  - `payer(...)` : paiement partiel/total, met à jour statut facture
- Models : `Paiement.java`, `AffectationPaiement.java`
- Vue : `templates/paiements/list.html`

## 6. Flux de test (simple, de bout en bout)
1. Créer un article (`/articles`) avec un stock (ex: 10).
2. Créer un fournisseur (`/fournisseurs`).
3. Créer une demande (`/demandes`) puis ajouter une ligne puis cliquer `Soumettre`.
4. Aller dans `/stock` et servir la ligne (total ou partiel).
5. Aller dans `/consultations`, ouvrir une consultation, ajouter 3 offres, choisir une offre.
6. Aller dans `/approbations`, approuver la demande.
7. Aller dans `/bons-commande`, générer le BC depuis la demande approuvée.
8. Aller dans `/receptions`, créer une réception, ajouter les lignes, valider.
9. Aller dans `/factures`, créer une facture, ajouter les lignes, marquer à payer.
10. Aller dans `/paiements`, payer (partiel ou total).

## 7. Remarques importantes
- Projet de niveau L2 : code volontairement simple (fonctions claires, peu d'abstraction).
- La sécurité est désactivée pour simplifier les tests (`SecurityConfig` autorise tout).
- Les règles métier principales sont implémentées en version simple (pas toutes les variantes avancées du cahier des charges).
- Les scripts SQL du dossier `db/migration` doivent être exécutés manuellement (pas de Flyway configuré).
