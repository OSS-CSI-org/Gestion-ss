# Gestion OSS — Organisme de Sécurité Sociale
### Application Desktop JavaFX · ENSPY 3GI 2026

---

## Présentation du projet

**Gestion OSS** est une application desktop développée en Java 21 + JavaFX permettant à un organisme de sécurité sociale de gérer :
- Ses **assurés** (bénéficiaires)
- Ses **médecins conventionnés** (généralistes et spécialistes)
- Les **feuilles de maladie** et **consultations**
- Les **prescriptions** (médicaments et orientations spécialiste)
- Les **remboursements** avec génération de factures PDF
- Un **journal d'audit** complet

---

## Acteurs du système

| Acteur | Rôle |
|--------|------|
| **Agent SS** | Administrateur — gère assurés, médecins, remboursements, journal d'audit |
| **Médecin Généraliste** | Crée consultations, prescrit médicaments, oriente vers spécialiste |
| **Médecin Spécialiste** | Consulte ses feuilles reçues, crée ses propres feuilles |

---

## Architecture technique

```
com.securitesociale/
├── App.java                    # Point d'entrée JavaFX
├── config/
│   └── DatabaseManager.java    # Pool HikariCP + init schéma
├── model/                      # Entités métier (POJO + JavaFX Properties)
│   ├── Assure.java
│   ├── Medecin.java
│   ├── Consultation.java
│   ├── FeuilleMaladie.java
│   ├── Prescription.java
│   ├── Remboursement.java
│   └── LogEntry.java
├── dao/                        # Accès base de données
│   ├── AssureDAO.java
│   ├── MedecinDAO.java
│   ├── ConsultationDAO.java
│   ├── FeuilleMaladieDAO.java
│   ├── PrescriptionDAO.java
│   ├── RemboursementDAO.java
│   └── LogDAO.java
├── service/                    # Logique métier
│   ├── AuthService.java
│   ├── RemboursementService.java
│   ├── PdfService.java
│   └── LogService.java
├── controller/                 # Contrôleurs FXML (MVC)
│   ├── LoginController.java
│   ├── AdminDashboardController.java
│   ├── DoctorDashboardController.java
│   ├── RegisterAssureController.java
│   ├── ListeAssuresController.java
│   ├── RegisterMedecinController.java
│   ├── ListeMedecinsController.java
│   ├── NouvelleConsultationController.java
│   ├── MesFeuillesController.java
│   ├── ListeRemboursementsController.java
│   ├── JournalAuditController.java
│   └── ChangePasswordController.java
└── util/
    ├── SessionManager.java     # Gestion session utilisateur
    ├── PasswordUtil.java       # BCrypt + validation force
    ├── AlertUtil.java          # Boîtes de dialogue centralisées
    └── NavigationUtil.java     # Navigation entre vues
```

---

## Stack technique

| Couche | Technologie |
|--------|-------------|
| Vue | JavaFX 21 + FXML |
| Style | CSS JavaFX — charte OSS bleu pétrole/teal |
| Contrôle | Java 21 (MVC) |
| Métier | Services Java |
| Persistance | DAO + PostgreSQL 16 |
| Connexion BD | HikariCP 5 |
| Sécurité | BCrypt (at.favre) |
| PDF | iText 7 |
| Build | Maven 3 |
| IDE | IntelliJ IDEA |

---

## Installation et configuration

### 1. Prérequis

- JDK 21 (Temurin, Oracle ou OpenJDK)
- Maven 3.9+
- PostgreSQL 14+ (pgAdmin ou DBeaver pour administration)
- IntelliJ IDEA (recommandé)

### 2. Base de données

```bash
# Créer la base
psql -U postgres -c "CREATE DATABASE securite_sociale;"

# Exécuter le script d'initialisation (crée tables + données de démo)
psql -U postgres -d securite_sociale -f src/main/resources/db/init.sql
```

### 3. Configuration de la connexion

Éditer `src/main/resources/application.properties` :

```properties
db.url=jdbc:postgresql://localhost:5432/securite_sociale
db.username=postgres
db.password=VOTRE_MOT_DE_PASSE
```

> **Sécurité :** Ne jamais committer ce fichier avec vos credentials réels.

### 4. Lancer l'application

```bash
# Avec Maven
mvn clean javafx:run

# Ou depuis IntelliJ : Run → App.java
```

---

## Comptes de démonstration

| Rôle | Login | Mot de passe |
|------|-------|--------------|
| Agent SS | `admin` | `Admin@2026` |
| Dr. MVONDO (Généraliste) | `jmvondo` | `Medecin@2026` |
| Dr. BIYONG (Généraliste) | `mbiyong` | `Medecin@2026` |
| Dr. NKOA (Généraliste) | `snkoa` | `Medecin@2026` |
| Dr. ABENA (Cardiologue) | `habena` | `Medecin@2026` |
| Dr. ONANA (Radiologue) | `ponana` | `Medecin@2026` |
| Dr. MENGUE (Pédiatre) | `imengue` | `Medecin@2026` |

---

## Règles métier importantes

### Calcul des remboursements

| Type de consultation | Tarif de référence | Taux | Montant remboursé |
|---------------------|-------------------|------|-------------------|
| Généraliste | 10 000 FCFA | 100% | **10 000 FCFA** |
| Spécialiste | 12 000 FCFA | 80% | **9 600 FCFA** |

### Workflow de remboursement

1. Médecin crée une consultation → feuille de maladie générée automatiquement (statut `EN_ATTENTE`)
2. Agent SS sélectionne la feuille dans la liste
3. Récapitulatif calculé automatiquement selon le type de médecin
4. Agent SS choisit le mode de règlement (`VIREMENT` ou `CASH`)
5. Simulation du virement en 4 étapes avec barre de progression
6. Remboursement enregistré → feuille marquée `VALIDEE`
7. Facture PDF générée dans le dossier `factures/`

---

## Modules implémentés

✅ Infrastructure (HikariCP, BCrypt, Session, Navigation)  
✅ Authentification différenciée Agent SS / Médecin  
✅ Gestion complète des assurés (CRUD)  
✅ Gestion complète des médecins (CRUD + désactivation)  
✅ Consultation + feuille de maladie + prescriptions  
✅ Calcul automatique des remboursements  
✅ Simulation virement bancaire (4 étapes)  
✅ Génération de facture PDF (iText 7)  
✅ Journal d'audit complet  
✅ Changement de mot de passe + barre de force  
✅ Charte graphique OSS (bleu pétrole + teal)  
✅ Données de démonstration  

---

## Tâches restantes (groupe)

> Ces tâches sont volontairement laissées pour les membres de l'équipe.

| # | Tâche | Difficulté | Membre suggéré |
|---|-------|-----------|----------------|
| 1 | Expiration de session (Timeline JavaFX — 7 jours d'inactivité) | Moyenne | Membre 5 |
| 2 | Historique des versions d'une feuille de maladie (écran dédié) | Moyenne | Membre 5 |
| 3 | Tests de validation fonctionnelle complets | Moyenne | Membre 7 |
| 4 | Vue tableau de bord avec graphiques (BarChart/PieChart JavaFX) | Facile | Membre 6 |
| 5 | Export de la liste des assurés en CSV | Facile | Libre |

---

## Conventions Git

```
main       ← code stable (protégé)
develop    ← intégration continue
feature/xx ← nouvelles fonctionnalités
fix/xx     ← corrections de bugs
```

Format de commit : `type(scope): description courte`  
Exemple : `feat(remboursement): calcul automatique du montant`

---

## Diagrammes PlantUML

Les diagrammes sont disponibles dans `docs/` :
- `use_cases.puml` — Diagramme de cas d'utilisation
- `class_diagram.puml` — Diagramme de classes

---

*Document établi par l'équipe OSS · ENSPY 3GI · Yaoundé, Mai 2026*
